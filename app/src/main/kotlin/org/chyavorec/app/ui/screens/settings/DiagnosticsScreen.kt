package org.chyavorec.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.chyavorec.app.R
import org.chyavorec.app.diagnostics.AppDiagnostics
import org.chyavorec.app.diagnostics.AppPerf
import org.chyavorec.app.diagnostics.PerfData
import org.chyavorec.app.diagnostics.ProfileState
import org.chyavorec.app.diagnostics.PerfStats
import org.chyavorec.app.diagnostics.PerfSummary
import org.chyavorec.app.diagnostics.StartStats
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppOutlinedButton
import org.chyavorec.app.ui.components.PageEndMark
import org.chyavorec.app.ui.components.SectionLabel
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.EmptyView
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.util.Intents
import org.chyavorec.core.DiagnosticEntry
import org.chyavorec.core.logFailure
import org.chyavorec.app.push.PushState
import org.chyavorec.app.push.PushTopicSync
import org.chyavorec.domain.model.PushTopic
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
 * „Диагностика“: последните записи от локалния дневник на грешките. „Сподели“ праща
 * обикновен текст през системното меню — само по избор на читателя; „Изчисти“ ги изтрива.
 * Дневникът не съдържа лични данни (виж DiagnosticSanitizer). Още „Бързодействие“
 * (стартове и плавност, виж diagnostics/AppPerf) — над записите, също само на устройството.
 */
@Composable
fun DiagnosticsScreen(onBack: () -> Unit) {
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val log = remember { AppDiagnostics.log(context) }
    // Най-новият запис отгоре.
    var entries by remember { mutableStateOf(log.entries().asReversed()) }
    // „Бързодействие“: стартовете и плавността (малък файл, вече в паметта след първия път).
    var perf by remember { mutableStateOf(PerfStats.summary(AppPerf.store(context).read(), AppPerf.versionCode, AppPerf.versionName)) }
    // Профилът за бърз старт: компилиран ли е вече (null — още се чете, във фонова нишка).
    var profile by remember { mutableStateOf<ProfileState?>(null) }
    LaunchedEffect(Unit) { profile = withContext(Dispatchers.IO) { AppPerf.profileState() } }
    val hasData = entries.isNotEmpty() || !perf.isEmpty
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clearedMsg = stringResource(R.string.diagnostics_cleared)
    val subject = stringResource(R.string.diagnostics_share_subject)

    Scaffold(
        topBar = { BackTopBar(stringResource(R.string.settings_diagnostics), onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium),
        ) {
            item {
                Text(
                    stringResource(R.string.diagnostics_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppOutlinedButton(
                        enabled = hasData,
                        onClick = {
                            val text = log.export(AppDiagnostics.header(c.config.versionName, c.config.versionCode), c.clock.zone()) +
                                PerfStats.export(perf, profile)
                            Intents.share(context, subject, text)
                        },
                    ) {
                        Icon(Icons.Outlined.Share, null, Modifier.padding(end = ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.action_share))
                    }
                    AppOutlinedButton(
                        enabled = hasData,
                        onClick = {
                            log.clear()
                            entries = emptyList()
                            // И времената на стартиране, и плавността.
                            AppPerf.clear(context)
                            perf = PerfStats.summary(PerfData(), AppPerf.versionCode, AppPerf.versionName)
                            scope.launch { snackbar.showSnackbar(clearedMsg) }
                        },
                    ) {
                        Icon(Icons.Outlined.DeleteSweep, null, Modifier.padding(end = ButtonDefaults.IconSpacing))
                        Text(stringResource(R.string.action_clear))
                    }
                }
            }
            item { PerfSection(perf, profile) }
            if (c.push.available) item { PushSection() }
            if (entries.isEmpty()) {
                // Празното състояние — като на всички екрани (илюстрация + заглавие).
                item { EmptyView(stringResource(R.string.diagnostics_empty), icon = Icons.Outlined.TaskAlt) }
            } else {
                // Записите — под стебния етикет като разделите навсякъде; в края — тихият знак.
                item {
                    SectionLabel(
                        stringResource(R.string.diagnostics_count, entries.size),
                        Modifier.padding(top = 10.dp).semantics { heading() },
                    )
                }
                items(entries) { e -> EntryCard(e, c.clock.zone()) }
                // При празен дневник лентата е под илюстрацията — втора не слагаме.
                item { PageEndMark() }
            }
        }
    }
}

/**
 * „Известия от читалището“: за кои теми е абониран телефонът и „Тестово устройство“ — получава и
 * пробните известия от админ панела на сайта (темата „test“), преди да се пратят на всички.
 */
@Composable
internal fun PushSection(modifier: Modifier = Modifier) {
    val c = LocalAppContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val test by c.settings.pushTestFlow.collectAsStateWithLifecycle(initialValue = false)
    var busy by remember { mutableStateOf(false) }
    var state by remember { mutableStateOf<PushState?>(null) }
    LaunchedEffect(busy, test) { state = c.settings.pushTopics() }
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.push_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            val names = state?.topics.orEmpty().map {
                when (it) {
                    PushTopic.NEWS -> stringResource(R.string.channel_news)
                    PushTopic.EVENTS -> stringResource(R.string.channel_events)
                    PushTopic.ANNOUNCEMENTS -> stringResource(R.string.channel_messages)
                    PushTopic.TEST -> stringResource(R.string.push_topic_test)
                }
            }
            Text(
                if (names.isEmpty()) stringResource(R.string.push_none) else stringResource(R.string.push_topics, names.joinToString(", ")),
                style = MaterialTheme.typography.bodyMedium,
            )
            SwitchItem(stringResource(R.string.push_test_device), stringResource(R.string.push_test_device_desc), test, enabled = !busy) { on ->
                busy = true
                scope.launch {
                    c.settings.setPushTest(on)
                    runCatching { PushTopicSync.syncOrSchedule(context.applicationContext, c) }.logFailure("diagnostics.push-topics")
                    busy = false
                }
            }
        }
    }
}

/**
 * „Бързодействие“ за текущата версия: профилът, първият старт след обновяването, медианата и
 * последният старт (студен/топъл), най-насечените екрани и — за сравнение — предишната версия.
 */
@Composable
internal fun PerfSection(summary: PerfSummary, profile: ProfileState? = null, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.perf_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.perf_intro),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (summary.isEmpty) {
                Text(stringResource(R.string.perf_empty), style = MaterialTheme.typography.bodyMedium)
            }
            if (summary.versionCode != 0 || !summary.isEmpty) {
                Text(versionTitle(summary), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
            }
            profile?.let {
                Text(stringResource(R.string.perf_profile, profileText(it)), style = MaterialTheme.typography.bodyMedium)
            }
            VersionLines(summary, locale)
            if (summary.currentEmpty && !summary.isEmpty) {
                Text(stringResource(R.string.perf_no_current), style = MaterialTheme.typography.bodyMedium)
            }
            summary.earlier?.takeUnless { it.currentEmpty }?.let { e ->
                Text(
                    stringResource(R.string.perf_earlier, versionTitle(e)),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 12.dp),
                )
                VersionLines(e, locale)
            }
        }
    }
}

@Composable
private fun versionTitle(s: PerfSummary): String = when {
    s.versionCode == 0 -> stringResource(R.string.perf_version_unknown)
    s.versionName.isBlank() -> stringResource(R.string.perf_version_code, s.versionCode)
    else -> stringResource(R.string.perf_version, s.versionName, s.versionCode)
}

@Composable
private fun profileText(p: ProfileState): String = stringResource(
    when (p.kind) {
        ProfileState.Kind.COMPILED -> R.string.perf_profile_compiled
        ProfileState.Kind.PENDING -> R.string.perf_profile_pending
        ProfileState.Kind.NONE -> R.string.perf_profile_none
        ProfileState.Kind.UNKNOWN -> R.string.perf_profile_unknown
    },
)

/** Стартовете и най-насечените екрани на една версия. */
@Composable
private fun VersionLines(summary: PerfSummary, locale: java.util.Locale) {
    summary.afterUpdate?.let { a ->
        Text(
            stringResource(R.string.perf_after_update),
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp),
        )
        val first = stringResource(R.string.perf_ms, a.firstFrameMs)
        Text(
            a.fullyDrawnMs?.let { stringResource(R.string.perf_one_start, first, stringResource(R.string.perf_ms, it)) }
                ?: stringResource(R.string.perf_one_start_first, first),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    summary.cold?.let { StartLines(stringResource(R.string.perf_cold, it.count), it) }
    summary.warm?.let { StartLines(stringResource(R.string.perf_warm, it.count), it) }
    if (summary.topRoutes.isNotEmpty()) {
        Text(
            stringResource(R.string.perf_frames),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
        )
        for (r in summary.topRoutes) {
            Text(
                stringResource(
                    R.string.perf_route, r.route, String.format(locale, "%.1f %%", r.jankyPercent), r.frames,
                    stringResource(R.string.perf_ms, r.worstMs),
                ),
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            )
            // CPU времето на кадъра — интерфейс и нишка за рендериране (там работи и ShaderWarmup), без видеокартата.
            if (r.hasTotal) {
                Text(
                    stringResource(R.string.perf_route_total, stringResource(R.string.perf_ms, r.meanTotalMs), stringResource(R.string.perf_ms, r.worstTotalMs)),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun StartLines(title: String, s: StartStats) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
    Text(
        stringResource(R.string.perf_first_frame, stringResource(R.string.perf_ms, s.firstFrame.median), stringResource(R.string.perf_ms, s.firstFrame.last)),
        style = MaterialTheme.typography.bodyMedium,
    )
    s.fullyDrawn?.let {
        Text(
            stringResource(R.string.perf_fully_drawn, stringResource(R.string.perf_ms, it.median), stringResource(R.string.perf_ms, it.last)),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private val TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")

@Composable
private fun EntryCard(e: DiagnosticEntry, zone: java.time.ZoneId) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val repeated = if (e.count > 1) "  ×${e.count}" else ""
            Text(
                TIME.format(Instant.ofEpochMilli(e.at).atZone(zone)) + "  ·  " + e.tag + repeated,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(e.error, style = MaterialTheme.typography.bodyMedium)
            if (e.stack.isNotEmpty()) {
                Text(
                    e.stack.take(STACK_LINES).joinToString("\n"),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = STACK_LINES,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** На екрана — само началото на стека (целият е в споделения текст). */
private const val STACK_LINES = 3
