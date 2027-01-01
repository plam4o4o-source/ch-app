package org.chyavorec.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.chyavorec.app.AppConfig
import org.chyavorec.app.R
import org.chyavorec.app.data.local.AppSettings
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.util.Formatters
import org.chyavorec.app.util.Intents
import org.chyavorec.core.TrustedLinks
import org.chyavorec.domain.model.RemoteNotice
import java.time.Instant

/** Ред от дистанционните настройки на „Начало“; [hideKey] — `null`: не се скрива (профилактиката си отива сама). */
internal data class HomeNotice(val kind: Kind, val notice: RemoteNotice?, val hideKey: String?) {
    enum class Kind { MAINTENANCE, BANNER, UPDATE }
}

/** Кои съобщения важат сега: профилактика, банер, препоръчана версия — в този ред, без вече скритите. */
internal fun homeNotices(s: AppSettings, config: AppConfig, now: Instant): List<HomeNotice> = buildList {
    s.remote.maintenanceAt(now)?.let { add(HomeNotice(HomeNotice.Kind.MAINTENANCE, it, null)) }
    s.remote.bannerAt(now)?.let { add(HomeNotice(HomeNotice.Kind.BANNER, it, "banner:${it.id}")) }
    // Само версията от Google Play: другата се обновява сама (SelfUpdate) и си има свое съобщение.
    if (config.buildType == "play" && s.remote.updateRecommended(config.versionCode)) {
        add(HomeNotice(HomeNotice.Kind.UPDATE, null, "update:${s.remote.recommendedVersion}"))
    }
}.filter { it.hideKey == null || it.hideKey !in s.hiddenNotices }

@Composable
internal fun rememberRemoteNotices(): List<HomeNotice> {
    val c = LocalAppContainer.current
    val owner = LocalLifecycleOwner.current
    val notices by produceState(emptyList<HomeNotice>(), c, owner) {
        // При всяко връщане на преден план — наново спрямо часа: докато телефонът спи, delay не тече.
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            c.settings.settings.map { it.remote to it.hiddenNotices }.distinctUntilChanged().collectLatest {
                val s = c.settings.current()
                while (true) {
                    val now = c.clock.now()
                    value = homeNotices(s, c.config, now)
                    // Съобщение със срок изчезва само, и при отворен екран.
                    val end = value.mapNotNull { it.notice?.until }.minOrNull() ?: break
                    delay((end.toEpochMilli() - now.toEpochMilli()).coerceAtLeast(0) + 1_000)
                }
            }
        }
    }
    return notices
}

@Composable
internal fun RemoteNoticeList(notices: List<HomeNotice>, openLink: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bulgarian = Formatters.isBulgarian(context)
    Column(modifier.padding(horizontal = ScreenGutter, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        notices.forEach { n ->
            val hide = n.hideKey?.let { key -> { scope.launch { c.settings.hideNotice(key) }; Unit } }
            when (n.kind) {
                HomeNotice.Kind.UPDATE -> NoticeCard(
                    Icons.Outlined.SystemUpdate, stringResource(R.string.notice_update), stringResource(R.string.notice_update_action),
                    { Intents.openUrl(context, Intents.PLAY_URL) }, hide,
                )
                else -> {
                    // Само страници на читалището — чужд адрес от настройките не се отваря.
                    val url = n.notice?.url?.takeIf { TrustedLinks.isSiteUrl(it, c.config.siteBaseUrl) }
                    NoticeCard(
                        if (n.kind == HomeNotice.Kind.MAINTENANCE) Icons.Outlined.Build else Icons.Outlined.Campaign,
                        n.notice?.text(bulgarian).orEmpty(), stringResource(R.string.notice_more).takeIf { url != null }, { url?.let(openLink) }, hide,
                    )
                }
            }
        }
    }
}

/** Както [org.chyavorec.app.ui.components.InlineNotice], но и с „×“. */
@Composable
private fun NoticeCard(icon: ImageVector, text: String, action: String?, onAction: () -> Unit, onHide: (() -> Unit)?) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(start = 16.dp, end = if (onHide == null) 16.dp else 4.dp)) {
            Icon(icon, contentDescription = null, tint = LocalExtendedColors.current.gold, modifier = Modifier.padding(top = 14.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).padding(top = 14.dp, bottom = if (action == null) 14.dp else 2.dp)) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
                if (action != null) TextButton(onClick = onAction, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text(action) }
            }
            if (onHide != null) {
                val label = stringResource(R.string.notice_hide)
                AppIconButton(label, onClick = onHide) { Icon(Icons.Outlined.Close, contentDescription = label) }
            }
        }
    }
}
