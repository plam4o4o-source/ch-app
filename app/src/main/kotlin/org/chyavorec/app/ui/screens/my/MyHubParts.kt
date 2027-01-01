package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.FolkIcons
import org.chyavorec.app.ui.components.AppButton
import org.chyavorec.app.ui.components.AppCard
import org.chyavorec.app.ui.components.AppIconButton
import org.chyavorec.app.ui.components.Barcodes
import org.chyavorec.app.ui.components.ButtonIcon
import org.chyavorec.app.ui.components.Emblem
import org.chyavorec.app.ui.components.FolkListPlate
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.FolkPressPlate
import org.chyavorec.app.ui.components.GroupRow
import org.chyavorec.app.ui.components.InlineNotice
import org.chyavorec.app.ui.components.LimitFontScale
import org.chyavorec.app.ui.components.LinearBarcode
import org.chyavorec.app.ui.components.ListGroup
import org.chyavorec.app.ui.components.OrnamentFrame
import org.chyavorec.app.ui.components.ScreenGutter
import org.chyavorec.app.ui.components.cardBorder
import org.chyavorec.app.ui.components.darkTopHighlight
import org.chyavorec.app.ui.components.nightCloth
import org.chyavorec.app.ui.components.rememberUnlock
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.theme.AppSpacing
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.data.catalog.ReadingYear
import org.chyavorec.data.repository.CapabilitiesStatus

/*
 * Частите на новото „Моето“: читателската карта в заглавката, трите бързи действия, групите
 * редове, поканата за вход (с въведена карта) и тясната лента на годината. Портфейлът с двете
 * карти и членската част — в MyWallet.kt, трите врати за гост — в MyDoors.kt.
 */

/**
 * Заглавката на влезлия читател — като истинска читателска карта: мастило към бордо, златен кант
 * и шевица по ъглите ([OrnamentFrame]), емблемата, името, номерът и малък баркод (валидността е в
 * етикета под картата — [LibraryValidityLabel], с едно изречение вместо отделно „Активно“). Цялата
 * е бутон към картата с баркода (Routes.CARD) и „прелита“ в нея ([sharedKey] = [LIBRARY_CARD_KEY]).
 * [name] — `null`, докато профилът се зарежда ([loading]) или ако не се е заредил ([onRetry]). [locked] — личните
 * екрани са заключени: на мястото на името, номера и баркода е [HiddenDetails].
 * Мащабът на шрифта вътре е до 1.3× (като на картата) — по-нататък текстът се пренася.
 */
@Composable
internal fun ReaderHeaderCard(
    name: String?,
    number: String?,
    barcode: String?,
    loading: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    sharedKey: String? = LIBRARY_CARD_KEY,
    locked: Boolean = false,
) {
    val shape = MaterialTheme.shapes.medium
    val openLabel = stringResource(R.string.card_show)
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenGutter)
            .then(if (sharedKey != null) Modifier.sharedBoundsKey(sharedKey) else Modifier)
            .shadow(HeaderElevation, shape)
            .clip(shape)
            .background(LibraryCardBrush)
            .border(FolkTokens.BorderWidth, Brand.Gold.copy(alpha = FolkTokens.GOLD_BORDER_ALPHA), shape)
            .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen)
            .semantics(mergeDescendants = true) {},
    ) {
        OrnamentFrame(Modifier.matchParentSize().padding(4.dp), alpha = 0.4f)
        LimitFontScale(1.3f) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Emblem(36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.my_card).uppercase(), color = Brand.GoldLight,
                            style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            stringResource(R.string.org_short), color = Brand.Parchment.copy(alpha = 0.85f),
                            fontFamily = Cormorant, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f)) {
                        when {
                            locked -> HiddenDetails(Brand.Parchment)
                            name != null -> Text(
                                name.ifBlank { "—" }, color = Brand.Parchment, fontFamily = Cormorant, fontSize = 26.sp,
                                lineHeight = 28.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            )
                            onRetry != null -> TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text(stringResource(R.string.action_retry), color = Brand.GoldLight)
                            }
                            loading -> Text(stringResource(R.string.loading), color = Brand.Parchment.copy(alpha = 0.8f), style = MaterialTheme.typography.titleMedium)
                        }
                        number?.takeIf { !locked }?.let {
                            Text(
                                stringResource(R.string.reader_number, it), color = Brand.GoldLight,
                                style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    // Малкият баркод — като на истинската карта (само рисунка: картата с баркода е отвътре).
                    val code = remember(barcode, locked) { barcode?.takeIf { !locked && Barcodes.code39(it) != null } }
                    if (code != null) {
                        Spacer(Modifier.width(12.dp))
                        Surface(color = Color.White, shape = MaterialTheme.shapes.extraSmall, modifier = Modifier.clearAndSetSemantics { }) {
                            LinearBarcode(code, description = "", height = 30.dp, modifier = Modifier.width(MiniBarcodeWidth).padding(vertical = 5.dp))
                        }
                    }
                }
            }
        }
    }
}

/** На мястото на името и номера върху картата, докато личните екрани са заключени. */
@Composable
internal fun HiddenDetails(color: Color, modifier: Modifier = Modifier) {
    Row(modifier.heightIn(min = 30.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Lock, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.unlock_hidden), color = color, style = MaterialTheme.typography.titleSmall)
    }
}

/**
 * „Моето“ при заключени лични екрани: вместо трите раздела — какво е скрито и „Отключи“. Проверката не
 * излиза сама: разделът се отваря и само на минаване, а отказът пак би довел тук.
 */
@Composable
internal fun HubLocked(modifier: Modifier = Modifier) {
    val unlock = rememberUnlock()
    AppCard(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            Text(
                stringResource(R.string.unlock_hub_title), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.unlock_hub_desc), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
            )
            AppButton(onClick = unlock, modifier = Modifier.padding(top = 4.dp)) { Text(stringResource(R.string.action_unlock)) }
        }
    }
}

private val HeaderElevation = 6.dp
private val MiniBarcodeWidth = 92.dp

/** Мастило → бордо (както картата, но без пластмасовия среден тон — той е само на истинската); и на малката карта. */
internal val LibraryCardBrush = Brush.linearGradient(listOf(Brand.Ink, lerp(Brand.Ink, Brand.Burgundy, 0.55f), Brand.Burgundy))

/** Бързо действие: голяма плочка с иконата в ромб и надпис; [badge] — малко число върху иконата. */
@Immutable
internal data class QuickAction(
    val icon: ImageVector,
    val label: String,
    val badge: Int? = null,
    /** Какво казва числото на екранния четец („3 заети книги“). */
    val badgeDescription: String? = null,
    val onClick: () -> Unit,
)

/**
 * Трите (за гост — две) големи бързи действия в един ред с еднаква височина. При тясно място или
 * много едър шрифт — редове един под друг (иконата вляво), за да не се пренасят думите по букви.
 */
@Composable
internal fun QuickActions(actions: List<QuickAction>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = ScreenGutter)) {
        val textWidth = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f)
        if (textWidth < QuickCellMinWidth * actions.size) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach { QuickActionCell(it, wide = true, modifier = Modifier.fillMaxWidth()) }
            }
        } else {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                actions.forEach { QuickActionCell(it, wide = false, modifier = Modifier.weight(1f).fillMaxHeight()) }
            }
        }
    }
}

/** Под тази ширина (на клетка, спрямо шрифта) действията са редове. */
private val QuickCellMinWidth = 100.dp

@Composable
private fun QuickActionCell(action: QuickAction, wide: Boolean, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    // Натиснатото действие „разцъфва“: ромбът на плочката става розетка и се връща с пружина.
    val interactions = remember { MutableInteractionSource() }
    val plate: @Composable () -> Unit = {
        BadgedBox(
            badge = {
                val n = action.badge
                if (n != null && n > 0) {
                    // Значката не расте повече от плочката под нея — иначе ръбът на реда я реже.
                    LimitFontScale(1.3f) {
                        Badge(containerColor = cs.primary, contentColor = cs.onPrimary) {
                            Text(if (n > 99) "99+" else n.toString(), modifier = Modifier.clearAndSetSemantics { })
                        }
                    }
                }
            },
        ) { FolkPressPlate(action.icon, interactions, size = if (wide) 44.dp else 52.dp) }
    }
    // Както AppCard, но без колоната ѝ: съдържанието е в средата и когато съседната плочка е по-висока.
    val shape = MaterialTheme.shapes.medium
    Surface(
        onClick = action.onClick,
        shape = shape,
        color = cs.surfaceContainerLow,
        border = cardBorder(),
        interactionSource = interactions,
        modifier = modifier.darkTopHighlight(shape).nightCloth(shape).semantics {
            role = Role.Button
            action.badgeDescription?.let { stateDescription = it }
        },
    ) {
        if (wide) {
            Row(Modifier.heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                plate()
                Spacer(Modifier.width(14.dp))
                Text(action.label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSurfaceVariant)
            }
        } else {
            Column(
                Modifier.heightIn(min = 108.dp).padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                plate()
                Spacer(Modifier.height(10.dp))
                Text(
                    action.label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center,
                    maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Ред от група в „Моето“ (профил, известия, прочетени, членски внос). */
@Immutable
internal data class HubRow(
    val icon: ImageVector,
    val title: String,
    val subtitle: String?,
    val motif: FolkMotif = FolkMotif.RHOMBUS,
    val onClick: () -> Unit,
)

/** Група редове (както в „Още“ — [ListGroup]). Нов ред — само още един [HubRow] в списъка. */
@Composable
internal fun HubRowGroup(rows: List<HubRow>, modifier: Modifier = Modifier) = ListGroup(rows.size, modifier) { i, shape ->
    val row = rows[i]
    GroupRow(row.title, row.subtitle, shape, onClick = row.onClick) { FolkListPlate(row.icon, row.motif) }
}

/**
 * Читател без вход: примерната карта ([SampleCardPreview], „Така ще изглежда картата ти“; с вече
 * въведена карта — без нея, картата е в заглавката), трите ползи от входа и един бутон „Вход“
 * (с „Добави читателска карта“ отдолу). Ползите — само когато входът е включен: иначе обещават
 * нещо, което още го няма. Без връзка / входът не е включен — както досега: добавяне на карта и
 * кратката бележка (с „Опитай отново“).
 */
@Composable
internal fun GuestHero(
    caps: CapabilitiesStatus,
    hasCard: Boolean,
    onLogin: () -> Unit,
    onAddCard: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canLogin = caps is CapabilitiesStatus.Known && caps.caps.login
    Column(
        modifier.fillMaxWidth().padding(start = ScreenGutter, end = ScreenGutter, top = 12.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!hasCard) {
            SampleCardPreview(maxWidth = 300.dp)
            Spacer(Modifier.height(16.dp))
        }
        if (canLogin) {
            GuestBenefits(Modifier.widthIn(max = GuestMaxWidth))
            Spacer(Modifier.height(16.dp))
        }
        when {
            canLogin -> Column(Modifier.widthIn(max = GuestMaxWidth).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                AppButton(onClick = onLogin, modifier = Modifier.fillMaxWidth(), prominent = true) {
                    ButtonIcon(Icons.AutoMirrored.Outlined.Login); Text(stringResource(R.string.action_login))
                }
                Text(
                    stringResource(R.string.guest_pin_note), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp),
                )
                // Картата се въвежда и без онлайн вход.
                if (!hasCard) {
                    TextButton(onClick = onAddCard, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.action_add_card)) }
                }
            }
            // Без връзка не знаем дали входът е включен — не казваме „не е включен“.
            caps is CapabilitiesStatus.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!hasCard) GuestAddCardButton(onAddCard)
                InlineNotice(
                    FolkIcons.Offline, stringResource(R.string.login_caps_failed_short),
                    actionLabel = stringResource(R.string.action_retry), onAction = onRetry,
                )
            }
            // Входът не е включен: вместо вход — дигиталната карта (ако още не е въведена).
            caps is CapabilitiesStatus.Known -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!hasCard) GuestAddCardButton(onAddCard)
                InlineNotice(Icons.Outlined.Info, stringResource(R.string.na_login))
            }
            // Още се пита (обикновено от кеша — за миг): без съобщение.
            else -> Unit
        }
    }
}

private val GuestMaxWidth = 420.dp

@Composable
private fun GuestAddCardButton(onClick: () -> Unit) {
    AppButton(onClick = onClick) {
        ButtonIcon(Icons.Outlined.Badge); Text(stringResource(R.string.action_add_card))
    }
    Spacer(Modifier.height(12.dp))
}

/** Трите ползи от входа — кратко, с иконка в златото на темата. */
@Composable
private fun GuestBenefits(modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppSpacing.Large), verticalArrangement = Arrangement.spacedBy(AppSpacing.Medium)) {
            Text(stringResource(R.string.my35_guest_title), style = MaterialTheme.typography.titleMedium)
            Benefit(Icons.Outlined.EventAvailable, stringResource(R.string.my35_guest_benefit_due))
            Benefit(Icons.Outlined.NotificationsActive, stringResource(R.string.my35_guest_benefit_remind))
            Benefit(FolkIcons.ReadingYear, stringResource(R.string.my35_guest_benefit_year))
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = LocalExtendedColors.current.gold, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

/**
 * „Моята читателска година“ извън декември и януари — тясна лента: знакът ѝ в малка тъмна плочка (годината е в заглавието),
 * колко книги, „Сподели“ (картинката с числата на годината, [onShare]) и стрелка към историята.
 */
@Composable
internal fun YearBand(summary: ReadingYear.Summary, onOpen: () -> Unit, onShare: () -> Unit, shareEnabled: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    AppCard(modifier.fillMaxWidth().padding(horizontal = ScreenGutter), onClick = onOpen) {
        Row(Modifier.heightIn(min = 64.dp).padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(48.dp).clip(MaterialTheme.shapes.small).background(Brush.linearGradient(listOf(Brand.Burgundy, Brand.Ink))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(FolkIcons.ReadingYear, contentDescription = null, tint = Brand.Gold, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.year_title_with, summary.year), style = MaterialTheme.typography.titleSmall)
                Text(
                    pluralStringResource(R.plurals.year_card_books, summary.books, summary.books),
                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                )
            }
            YearShareButton(onShare, shareEnabled, tint = cs.onSurfaceVariant)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = cs.onSurfaceVariant, modifier = Modifier.padding(end = 8.dp))
        }
    }
}

/** „Сподели годината“ — иконата (картинката е на YearStory, [org.chyavorec.app.ui.share.ShareCard.Year]). */
@Composable
internal fun YearShareButton(onShare: () -> Unit, enabled: Boolean, tint: Color, modifier: Modifier = Modifier) {
    AppIconButton(
        Icons.Outlined.Share, stringResource(R.string.my35_year_share),
        onClick = onShare, enabled = enabled, modifier = modifier, tint = tint,
    )
}
