package org.chyavorec.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import coil3.BitmapImage
import coil3.PlatformContext
import coil3.compose.AsyncImage
import coil3.network.HttpException
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.bitmapConfig
import org.chyavorec.app.network.ConnectivityObserver
import org.chyavorec.core.TextScripts
import org.chyavorec.app.network.CoverNetworkPolicy
import org.chyavorec.app.ui.theme.Brand
import org.chyavorec.app.ui.theme.Cormorant
import org.chyavorec.app.ui.theme.GeneratedCover
import org.chyavorec.app.ui.theme.LocalCoverColorSink
import org.chyavorec.app.ui.theme.LocalExtendedColors
import org.chyavorec.app.ui.theme.LocalThemeStyle
import org.chyavorec.app.ui.theme.SofiaSans
import org.chyavorec.app.ui.theme.UdcCoverColors
import org.chyavorec.app.ui.theme.paletteFallbackGradient
import org.chyavorec.domain.model.BookStatus
import org.chyavorec.domain.model.CatalogBook

/**
 * Изображение от мрежата с кеш, плавно появяване и неутрален фон при грешка.
 * [cover] = корица на книга: важи „Корици само по Wi-Fi“ ([LocalCoverNetwork]), а без
 * [LocalOnlineCovers] (личен екран или изключена настройка) — без никаква заявка.
 */
@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackUrl: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    /** Не се зареди (и резервният адрес): с грешката от Coil — напр. HTTP 404 или без връзка. */
    onFailure: ((Throwable?) -> Unit)? = null,
    cover: Boolean = false,
    /**
     * Ключът в кеша в паметта е самият адрес (без размера) — за да може прегледът на цял
     * екран да покаже веднага миниатюрата като заместител ([sitePhotoPlaceholderKey]).
     */
    urlMemoryKey: Boolean = false,
    /** Непрозрачна миниатюра в списък или мрежа — в RGB_565 ([listThumbnail]). */
    thumbnail: Boolean = false,
) {
    var failed by remember(url) { mutableStateOf(false) }
    val coversAllowed = !cover || LocalOnlineCovers.current
    Box(modifier.background(containerColor)) {
        val target = (if (failed) fallbackUrl else url)?.takeIf { coversAllowed }
        if (target != null) {
            val context = LocalContext.current
            // Заявката се създава веднъж за адрес (не при всяка рекомпозиция); crossfade идва от ImageLoader-а.
            val network = !cover || LocalCoverNetwork.current
            val request = remember(context, target, network, urlMemoryKey, thumbnail) {
                remoteImageRequest(context, target, network, urlMemoryKey, thumbnail)
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = contentScale,
                onError = {
                    if (!failed && fallbackUrl != null) failed = true else onFailure?.invoke(it.result.throwable)
                },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                Icons.Outlined.Image, contentDescription = null,
                tint = MaterialTheme.colorScheme.outline, modifier = Modifier.align(Alignment.Center).size(32.dp),
            )
        }
    }
}

/**
 * Фирмен фон вместо липсваща снимка: диагонален градиент бордо → мастило (в „Нощ“ — виолетово →
 * тъмносиньо) и едва забележим воден знак с логото, изместен надясно. Текст върху него —
 * в Parchment/GoldLight (контраст над 4.5:1).
 */
@Composable
fun BrandedImageFallback(modifier: Modifier = Modifier) {
    val gradient = paletteFallbackGradient(LocalThemeStyle.current.palette)
    Box(modifier.background(Brush.linearGradient(gradient))) {
        // Воден знак с 9% непрозрачност — малкият вариант (256 px) е достатъчен.
        androidx.compose.foundation.Image(
            painter = smallLogoPainter(),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alpha = 0.09f,
            colorFilter = ColorFilter.tint(Brand.Parchment),
            modifier = Modifier.align(Alignment.CenterEnd)
                .fillMaxHeight()
                .aspectRatio(1f, matchHeightConstraintsFirst = true)
                .graphicsLayer {
                    translationX = size.width * 0.22f
                    scaleX = 1.15f
                    scaleY = 1.15f
                },
        )
    }
}

/**
 * Дали кориците може да се теглят от мрежата — от covers.openlibrary.org и сканираните от
 * каталога (настройка „Корици от интернет“). Подава се от корена; по подразбиране включено.
 * Личните екрани го изключват ([PersonalCovers]) — тогава корицата е само генерираната.
 */
val LocalOnlineCovers = staticCompositionLocalOf { true }

/**
 * Дали кориците (от Open Library и сканираните на библиотеката) може да се теглят от мрежата
 * сега — false при „Корици само по Wi-Fi“ и мрежа с отчитане на трафика
 * ([org.chyavorec.app.network.CoverNetworkPolicy]). Тогава Coil чете само от своя кеш
 * (без заявка), а книгите без кеширана корица остават с генерираната.
 */
val LocalCoverNetwork = staticCompositionLocalOf { true }

/**
 * Стойността за [LocalCoverNetwork] — веднъж в корена. Мрежата се наблюдава само докато
 * настройката е включена (смяната Wi-Fi ↔ мобилни данни важи веднага).
 */
@Composable
fun observeCoverNetwork(connectivity: ConnectivityObserver, wifiOnly: Boolean): Boolean {
    if (!wifiOnly) return true
    val metered by connectivity.metered.collectAsStateWithLifecycle(initialValue = remember(connectivity) { connectivity.isMetered() })
    return CoverNetworkPolicy.networkAllowed(wifiOnly, metered)
}

/** Заявката на [RemoteImage]: [urlMemoryKey] — ключът в паметта е самият адрес. */
internal fun remoteImageRequest(context: PlatformContext, url: String, network: Boolean, urlMemoryKey: Boolean, thumbnail: Boolean): ImageRequest =
    ImageRequest.Builder(context).data(url).coverNetwork(network)
        .apply {
            if (urlMemoryKey) memoryCacheKey(url)
            if (thumbnail) listThumbnail()
        }
        .build()

/**
 * Заявката на [BookCover]. [large] (детайлите на книгата) остава в ARGB_8888, а [wantsBitmap]
 * (цветовете на екрана) — и без хардуерен bitmap: Palette чете пикселите. Малките корици в
 * списъците — в RGB_565 ([listThumbnail]).
 */
internal fun coverRequest(
    context: PlatformContext,
    url: String,
    network: Boolean,
    large: Boolean,
    wantsBitmap: Boolean,
    placeholderKey: String? = null,
): ImageRequest = ImageRequest.Builder(context).data(url).coverNetwork(network).apply {
    // В детайлите: докато се тегли голямата корица, се показва вече заредената средна от списъка.
    placeholderKey?.let { placeholderMemoryCacheKey(it) }
    when {
        wantsBitmap -> allowHardware(false)
        !large -> listThumbnail()
    }
}.build()

/**
 * Непрозрачна миниатюра в списък или мрежа (корица, снимка на новина, плочка от албум): RGB_565 —
 * 2 байта на пиксел вместо 4, т.е. наполовина памет в кеша. Снимка с прозрачност (PNG, WebP с
 * алфа) BitmapFactory все пак декодира в ARGB_8888. Прегледът на цял екран и голямата корица
 * не го ползват (ARGB_8888 за качество).
 */
internal fun ImageRequest.Builder.listThumbnail(): ImageRequest.Builder = bitmapConfig(Bitmap.Config.RGB_565)

/** Заявка за корица: без мрежа, ако [network] е false — само от кеша в паметта/на диска. */
private fun ImageRequest.Builder.coverNetwork(network: Boolean): ImageRequest.Builder =
    if (network) this else networkCachePolicy(CachePolicy.DISABLED)

/**
 * Личен екран (история, заемания, „За теб“, „Моето четене“, картата и книгата, отворена от
 * тях): корици само генерирани, без нито една заявка за корица — нито до Open Library (по
 * ISBN), нито до адреса на сканираната корица — иначе външен сървър би видял какво чете
 * читателят. Важи независимо от настройката; публичният каталог не се променя.
 */
@Composable
fun PersonalCovers(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOnlineCovers provides false, content = content)
}

/** ISBN само с цифри (и X) или `null`, ако не е 10- или 13-знаков. */
private fun cleanIsbn(isbn: String): String? {
    val clean = isbn.filter { it.isDigit() || it == 'X' || it == 'x' }.uppercase()
    return clean.takeIf { it.length == 10 || it.length == 13 }
}

/**
 * Дали [BookCover] изобщо ще опита истинска корица (сканирана или от Open Library по ISBN):
 * без такава остава генерираната — със заглавието и автора върху нея.
 */
fun mayHaveRealCover(book: CatalogBook, onlineCovers: Boolean): Boolean =
    onlineCovers && (book.coverUrl.isNotBlank() || cleanIsbn(book.isbn) != null)

/** Адрес на корица в Open Library по ISBN (само HTTPS; `default=false` → 404 вместо празен GIF, когато липсва). */
fun openLibraryCoverUrl(isbn: String, large: Boolean): String? {
    val clean = cleanIsbn(isbn) ?: return null
    return "https://covers.openlibrary.org/b/isbn/$clean-${if (large) "L" else "M"}.jpg?default=false"
}

/** Под тази ширина генерираната корица е знак (буква и шевица), а не заглавие и автор. */
private val MonogramMaxWidth = 56.dp

/**
 * Знакът на малката генерирана корица: числото в началото на заглавието (до 4 цифри — „12 -те
 * вятъра“ → „12“) или първата буква, главна („„Ох…““ → „О“); без букви и цифри — празно.
 */
internal fun coverMonogram(title: String): String {
    val start = title.indexOfFirst { it.isLetterOrDigit() }
    if (start < 0) return ""
    if (title[start].isDigit()) {
        // Цялото число (до 4 цифри — „1984“); по-дълго не се събира — само първата цифра, без да се реже числото.
        val number = title.substring(start).takeWhile { it.isDigit() }
        return if (number.length <= 4) number else number.take(1)
    }
    return title[start].uppercaseChar().toString()
}

/** Голяма (-L) корица само за детайлите на книгата; списъците и редовете ползват една и съща -M. */
private val LargeCoverWidth = 120.dp

/** Потъмняване към долния край на корицата — еднакво за всички, създава се веднъж. */
private val CoverBottomShade = Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.35f))

/** Цветът на „издателската“ корица — по раздела по УДК със засенчване според заглавието (общ за корици и гръбчета). */
fun coverColor(book: CatalogBook): Color = coverShade(UdcCoverColors[book.udcSection] ?: Color(0xFF5A4D3D), book.title)

/**
 * Корица на книга. Почти няма сканирани корици в каталога, затова се рисува
 * генерирана „типографска“ корица: фон по автора (стабилен хеш → тон от палитрата
 * на темата), заглавие с Cormorant Garamond, автор със Sofia Sans, тънка лента шевица с
 * мотив според раздела/вида документ и ленена тъкан (една плочка 64 px за процеса). Сканираната корица, ако има, ляга отгоре. Ако книгата има ISBN и
 * настройката позволява, се опитва корица от Open Library (кешира се от Coil на
 * диска); при липса/грешка остава генерираната.
 *
 * На екрана с детайлите ([LocalCoverColorSink]) заредената корица се подава за
 * цветовете на екрана — само тази заявка е без хардуерен bitmap (Palette чете пикселите).
 */
@Composable
fun BookCover(
    book: CatalogBook,
    modifier: Modifier = Modifier,
    width: Dp = 72.dp,
    showStatusDot: Boolean = true,
    /** Дали се вижда истинска корица (а не генерираната със заглавието и автора). */
    onRealCover: ((Boolean) -> Unit)? = null,
    /**
     * Заглавието (и наличността, ако е отбелязана) се виждат като текст до корицата —
     * екранният четец не чете корицата, за да не ги каже два пъти.
     */
    decorative: Boolean = false,
    /**
     * false — само основата на корицата (размер, цвят, рамка, сянка), без заглавието, автора, лентата и
     * истинската корица: първият кадър на нов ред в списъка, който се пълни в следващия (виж
     * org.chyavorec.app.ui.screens.catalog.ArrivingRows). Семантиката е същата.
     */
    filled: Boolean = true,
    /** Върху заглавието, лентата и автора на генерираната корица (подаващата се във въртележката ги разтваря към ръба). */
    textModifier: Modifier = Modifier,
    /**
     * Нарисуваната корица (без сянката) се пази като картинка: в екран, който се превърта като едно цяло, голямата
     * корица (преливки, шарка, текст) само се мести, вместо да се рисува наново на всеки кадър. Не за списъци с
     * много малки корици — всяка пази свой слой.
     */
    cached: Boolean = false,
) {
    val style = LocalThemeStyle.current
    val ext = LocalExtendedColors.current
    val coverKey = book.author.ifBlank { book.title }
    val base = remember(coverKey, style.palette, ext.isDark) {
        Color(GeneratedCover.backgroundArgb(coverKey, style.palette.coverAnchors, ext.isDark))
    }
    val motif = remember(book.udcSection, book.docType) { GeneratedCover.motifFor(book.udcSection, book.docType) }
    val height = width * 1.42f
    // Цветната лента сама не е достъпна за екранни четци и при цветна слепота —
    // наличността се казва и с текст.
    val statusText = if (showStatusDot && !decorative) bookStatusText(book.status) else null
    // Градиентът зависи само от цвета — не се създава наново при всяка рекомпозиция.
    val background = remember(base) {
        Brush.linearGradient(listOf(lerp(base, Color.White, 0.08f), base, base.darken()), Offset.Zero, Offset(0f, Float.POSITIVE_INFINITY))
    }
    val clothTint = remember(base) { linenTintFilter(base) }

    val context = LocalContext.current
    val online = LocalOnlineCovers.current
    val sink = LocalCoverColorSink.current?.takeIf { it.inv == book.inv }
    val large = width >= LargeCoverWidth
    val isbn = remember(book.isbn) { cleanIsbn(book.isbn) }
    // Без онлайн корици — и сканираната от каталога не се тегли (адресът ѝ може да е на всеки сървър).
    val scannedUrl = book.coverUrl.takeIf { online && it.isNotBlank() }
    val wantsOnline = online && book.coverUrl.isBlank() && isbn != null
    // ISBN без корица в Open Library (запомнени за 30 дни) не се питат отново.
    if (wantsOnline) CoverMisses.ensureLoaded(context)
    val missesReady = wantsOnline && CoverMisses.ready.value
    // Open Library е ограничил заявките (403/429) — до края на паузата само генерирани корици.
    val rateLimited = wantsOnline && CoverMisses.rateLimited()
    val onlineUrl = remember(isbn, wantsOnline, missesReady, large, rateLimited) {
        if (isbn != null && missesReady && !rateLimited && !CoverMisses.isMiss(isbn)) openLibraryCoverUrl(isbn, large) else null
    }
    val network = LocalCoverNetwork.current
    // При смяна на мрежата (мобилни данни → Wi-Fi) корицата се опитва отново.
    var onlineFailed by remember(onlineUrl, network) { mutableStateOf(false) }
    val url = when {
        scannedUrl != null -> scannedUrl
        onlineUrl != null && !onlineFailed -> onlineUrl
        else -> null
    }
    // Истинската корица е заредена → генерираната под нея не се изчертава.
    var imageShown by remember(url, network) { mutableStateOf(false) }
    if (onRealCover != null) {
        val shown = imageShown
        LaunchedEffect(shown) { onRealCover(shown) }
    }

    Box(
        modifier
            .size(width, height)
            .shadow(6.dp, CoverShape)
            // Като clip(CoverShape); сянката е извън запазения слой — иначе той би я отрязал.
            .graphicsLayer(clip = true, shape = CoverShape, compositingStrategy = if (cached) CompositingStrategy.Offscreen else CompositingStrategy.Auto)
            .background(background)
            .drawWithCache {
                // „подвързия“: мека светлина горе вляво + ленена тъкан (платно бод, плочка 64 px от
                // общия кеш — сянката на лена, обикновено наслагване като Overlay, но без четене от
                // екрана, без слой и без bitmap на корица; еднаква на всички версии); гръбче отляво.
                val glow = Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.3f, size.height * 0.22f),
                    radius = size.maxDimension * 0.8f,
                )
                val cloth = linenBrush()
                val spineWidth = 7.dp.toPx()
                val spine = Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent), 0f, spineWidth)
                onDrawWithContent {
                    drawRect(glow)
                    drawRect(cloth, alpha = GeneratedCover.CLOTH_ALPHA, colorFilter = clothTint)
                    drawContent()
                    drawRect(spine, size = size.copy(width = spineWidth))
                }
            }
            .clearAndSetSemantics {
                if (!decorative) contentDescription = book.title
                if (statusText != null) stateDescription = statusText
            },
    ) {
        val scale = (width.value / 72f).coerceIn(0.6f, 3f)
        if (!imageShown) {
            // вътрешна „релефна“ рамка като на твърда корица
            Box(
                Modifier.fillMaxSize().padding(start = (9 * scale).dp, end = (4 * scale).dp, top = (4 * scale).dp, bottom = (4 * scale).dp)
                    .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(2.dp)),
            )
            // по-тъмно дъно — авторът се чете и върху по-светлите тонове
            Box(Modifier.fillMaxSize().background(CoverBottomShade))
            // Малката корица (миниатюра в списък, до 56 dp) е знак: едра буква и лента шевица — заглавието
            // в нея е нечетимо дребно и без това стои до нея. Рисунка с твърд размер — шрифтът не расте.
            if (filled && width < MonogramMaxWidth) LimitFontScale(1f) {
                val monogram = remember(book.title) { coverMonogram(book.title) }
                Column(Modifier.fillMaxSize().padding(start = (12 * scale).dp, end = (7 * scale).dp, top = (5 * scale).dp, bottom = (9 * scale).dp)) {
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        // Една буква — едра; числото в началото („12“, „1984“) — по-дребно, за да се събере.
                        val monoSize = width.value * when (monogram.length) { 1 -> 0.62f; 2 -> 0.5f; 3 -> 0.38f; else -> 0.3f }
                        Text(
                            monogram,
                            color = CoverInk,
                            fontFamily = Cormorant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = monoSize.sp,
                            lineHeight = (monoSize * 1.1f).sp,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    ShevitsaStrip(motif, CoverStrip, Modifier.fillMaxWidth().height((6 * scale).coerceAtLeast(4f).dp))
                }
            }
            // Корицата е рисунка с твърд размер: шрифтът ѝ расте най-много до 1.15× (иначе заглавието е „Ар-ме…“).
            else if (filled) LimitFontScale(1.15f) {
                // Заглавието горе, лентата и авторът долу ([CoverText]): авторът винаги се вижда
                // поне на един ред; заглавието взема останалото място (с многоточие при едър шрифт),
                // а вторият ред на автора — само ако остане място.
                // Малките корици (в списъци) получават по-дребен шрифт. Сричкопренасяне — и в малките:
                // без него тясната колона къса думите насред („Армени|я“) без тире. Правилата са по
                // писмеността на заглавието, не по езика на интерфейса: българско заглавие и при
                // английски интерфейс се пренася по българските („Забра-веният“, не „Забрав|еният“).
                val titleLocales = remember(book.title) { TextScripts.hyphenationLanguage(book.title)?.let { LocaleList(it) } }
                val base = LocalTextStyle.current
                val authorLineHeight = maxOf(11f, 10f * scale).sp
                CoverText(
                    authorLineHeight = authorLineHeight,
                    modifier = Modifier.fillMaxSize().then(textModifier)
                        .padding(start = (12 * scale).dp, end = (7 * scale).dp, top = (9 * scale).dp, bottom = (10 * scale).dp),
                    title = {
                        Text(
                            book.title,
                            color = CoverInk,
                            fontFamily = Cormorant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (13.5f * scale).coerceAtLeast(10.5f).sp,
                            lineHeight = (14.5f * scale).coerceAtLeast(11.5f).sp,
                            maxLines = if (width < 72.dp) 3 else 4,
                            overflow = TextOverflow.Ellipsis,
                            style = base.copy(
                                hyphens = Hyphens.Auto,
                                lineBreak = LineBreak.Heading,
                                localeList = titleLocales ?: base.localeList,
                            ),
                        )
                    },
                    strip = {
                        ShevitsaStrip(
                            motif,
                            CoverStrip,
                            Modifier.padding(top = (2 * scale).dp, bottom = (5 * scale).dp).fillMaxWidth().height((6 * scale).coerceAtLeast(4f).dp),
                        )
                    },
                    author = {
                        Text(
                            book.author,
                            color = CoverInk.copy(alpha = 0.92f),
                            fontFamily = SofiaSans,
                            fontSize = maxOf(9f, 8.5f * scale).sp,
                            lineHeight = authorLineHeight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
        if (url != null && filled) {
            val wantsBitmap = sink != null
            val request = remember(context, url, wantsBitmap, network, large) {
                val placeholder = if (url == onlineUrl && large && isbn != null) openLibraryCoverUrl(isbn, large = false) else null
                coverRequest(context, url, network, large, wantsBitmap, placeholder)
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onError = { state ->
                    if (url == onlineUrl) {
                        onlineFailed = true
                        // „Няма такава корица“ се помни за ISBN-а; 403/429 (ограничение на заявките) — пауза
                        // за всички корици. Без мрежа/друга грешка (вкл. 504 от „само от кеша“ при
                        // „Корици само по Wi-Fi“) — нов опит следващия път.
                        val error = state.result.throwable
                        if (error is HttpException) {
                            val code = error.response.code
                            if (isbn != null && code == 404) CoverMisses.record(isbn) else CoverMisses.onHttpError(code)
                        }
                    }
                },
                onSuccess = { state ->
                    // Open Library връща 1×1 GIF за липсваща корица (ако `default=false` бъде подминато).
                    val s = state.painter.intrinsicSize
                    if (url == onlineUrl && s.isSpecified && (s.width < 10f || s.height < 10f)) {
                        onlineFailed = true
                        if (isbn != null) CoverMisses.record(isbn)
                    } else {
                        imageShown = true
                        (state.result.image as? BitmapImage)?.bitmap?.let { sink?.offer(it) }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (showStatusDot) {
            // лента в долния край: зелено — налична, жълто — не е на рафта, червено — недостъпна
            val color = when (book.status) {
                BookStatus.AVAILABLE -> ext.ok
                BookStatus.ON_LOAN, BookStatus.NOT_ON_SHELF -> ext.warn
                BookStatus.UNAVAILABLE -> ext.bad
            }
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height((4 * scale).dp).background(color))
        }
    }
}

/**
 * Текстът на генерираната корица в твърдия ѝ размер: [title] горе, [strip] и [author] долу.
 * Първо се пази един ред за автора ([authorLineHeight]) — той никога не излиза под долния ръб;
 * заглавието се мери в останалото (Text съкращава с многоточие по височината), а авторът
 * получава каквото остане — втори ред, ако има място, иначе един с многоточие.
 */
@Composable
private fun CoverText(
    authorLineHeight: TextUnit,
    modifier: Modifier,
    title: @Composable () -> Unit,
    strip: @Composable () -> Unit,
    author: @Composable () -> Unit,
) {
    Layout(contents = listOf(title, strip, author), modifier = modifier) { (t, s, a), constraints ->
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        val stripP = s.first().measure(Constraints(minWidth = w, maxWidth = w))
        val oneLine = authorLineHeight.roundToPx()
        val titleP = t.first().measure(Constraints(maxWidth = w, maxHeight = (h - stripP.height - oneLine).coerceAtLeast(0)))
        val authorP = a.first().measure(Constraints(maxWidth = w, maxHeight = (h - stripP.height - titleP.height).coerceAtLeast(oneLine)))
        layout(w, h) {
            titleP.placeRelative(0, 0)
            authorP.placeRelative(0, h - authorP.height)
            stripP.placeRelative(0, h - authorP.height - stripP.height)
        }
    }
}

internal val CoverShape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 8.dp, bottomEnd = 8.dp)

/** Текстът на генерираната корица — слонова кост (контраст ≥ 4.5:1 върху всеки фон от [GeneratedCover]). */
private val CoverInk = Color(GeneratedCover.INK)

/** Лентата шевица — светло злато, полупрозрачно. */
private val CoverStrip = Brand.GoldLight.copy(alpha = 0.78f)

private fun Color.darken(f: Float = 0.78f) = Color(red * f, green * f, blue * f, alpha)

/**
 * Вариация в рамките на цвета на раздела по УДК според заглавието, за да не е
 * списък от еднакви корици. Само затъмнява (контрастът на белия текст не пада)
 * и леко „затопля“ или „охлажда“ тона.
 */
private fun coverShade(base: Color, title: String): Color {
    val h = title.hashCode() and Int.MAX_VALUE
    val darkened = base.darken(floatArrayOf(1f, 0.92f, 0.85f, 0.78f)[h % 4])
    return when ((h / 4) % 3) {
        0 -> lerp(darkened, Brand.Burgundy, 0.12f)
        1 -> lerp(darkened, Brand.Ink, 0.12f)
        else -> darkened
    }
}

/**
 * Логото на НЧ „Васил Левски – 1922“ върху бял кръг — четимо и в тъмна тема
 * (самото лого е в сиви тонове върху прозрачен фон). До 64dp (заглавни ленти,
 * карта, меню) се ползва малкият вариант (256 px) — по-малко памет и по-бързо
 * декодиране; пълният (679×720) — само за големите емблеми.
 */
@Composable
fun Emblem(size: Dp, modifier: Modifier = Modifier, description: String? = null) {
    Box(
        modifier.size(size).shadow(size * 0.08f, CircleShape).background(Color.White, CircleShape).padding(size * 0.06f),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.foundation.Image(
            painter = if (size <= 64.dp) smallLogoPainter() else androidx.compose.ui.res.painterResource(org.chyavorec.app.R.drawable.logo_chitalishte),
            contentDescription = description,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Малкото лого (256 px), декодирано веднъж за процеса. painterResource го декодира наново при
 * всяко влизане в екран (емблемата е в лентата на всеки раздел) — 3–9 ms в кадъра на влизането.
 * Ресурсът е в drawable-nodpi: не зависи от плътността и темата, затова кешът не се обезсилва.
 */
@Volatile private var smallLogo: androidx.compose.ui.graphics.ImageBitmap? = null

@Composable
private fun smallLogoPainter(): androidx.compose.ui.graphics.painter.Painter {
    val res = androidx.compose.ui.platform.LocalResources.current
    return remember { androidx.compose.ui.graphics.painter.BitmapPainter(smallLogoBitmap(res)) }
}

/**
 * Малкото лого — същият декодиран bitmap като в [Emblem]. Ползва го и преходът от splash екрана
 * (ui/splash/SplashHandoff): летящото лого е същото изображение като това в заглавката.
 */
internal fun smallLogoBitmap(res: android.content.res.Resources): androidx.compose.ui.graphics.ImageBitmap =
    smallLogo ?: androidx.compose.ui.graphics.ImageBitmap.imageResource(res, org.chyavorec.app.R.drawable.logo_chitalishte_small)
        .also { smallLogo = it }

/** Произволно лого от ресурсите (каталог, InvLib, създател) със запазени пропорции. */
@Composable
fun BrandImage(res: Int, description: String?, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(res),
        contentDescription = description,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
