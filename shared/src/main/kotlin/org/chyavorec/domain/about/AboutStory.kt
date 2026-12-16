package org.chyavorec.domain.about

import org.chyavorec.domain.model.ContentBlock
import org.chyavorec.domain.model.PageStory
import org.chyavorec.domain.model.SitePage
import org.chyavorec.domain.model.Stat
import org.chyavorec.domain.model.StoryCard
import org.chyavorec.domain.model.StoryImage
import org.chyavorec.domain.model.StoryMoment

/** Страниците на сайта, от които се подрежда „За читалището“ (пътищата — както в SiteLinkClassifier). */
enum class StoryPage(val path: String) {
    ABOUT("/about"),
    HISTORY("/history"),
    EXHIBITION("/fotodokumentalna-izlozhba"),
    FOLKLORE("/folklorna-grupa"),
    ENSEMBLE("/yavorski-hlapeta"),
    DANCE("/tancov-klub"),
    CLUBS("/klubove-i-krzhoci"),
    PROJECTS("/proekti"),
    ;

    fun url(baseUrl: String) = baseUrl.trimEnd('/') + path

    companion object {
        /** Групите и съставите — в този ред (живите първо, после спомените). */
        val GROUPS = listOf(FOLKLORE, DANCE, ENSEMBLE)
    }
}

/** Отделна страница в разказа (група, изложбата): снимка, заглавие и увод — докосването я отваря. */
data class StoryEntry(val page: StoryPage, val url: String, val title: String, val text: String?, val image: StoryImage?)

/** Раздел от разказа със собствена страница в сайта ([url] — „Прочети цялата страница“). */
data class StorySection(
    val url: String,
    val title: String,
    val lead: String? = null,
    val cards: List<StoryCard> = emptyList(),
    val moments: List<StoryMoment> = emptyList(),
)

/**
 * „За читалището“ като един разказ — само от съдържанието на страниците на сайта. Всяка част е
 * `null`/празна, когато страницата ѝ липсва, спряна е („в ремонт“) или сайтът е сменил вида ѝ —
 * екранът тогава просто я пропуска (и предлага „Отвори в сайта“).
 */
data class AboutStory(
    /** Страницата „За нас“ в сайта (за „Отвори в сайта“) — винаги, дори да не е заредена. */
    val aboutUrl: String,
    val intro: String? = null,
    val foundedYear: Int? = null,
    val heroImage: StoryImage? = null,
    val stats: List<Stat> = emptyList(),
    val history: StorySection? = null,
    /** Фотодокументалната изложба — „из архива“ под историята. */
    val archive: StoryEntry? = null,
    val groups: List<StoryEntry> = emptyList(),
    val clubs: StorySection? = null,
    /** Постиженията: [StoryCard.label] — групата, от чиято страница са (`null` — на читалището). */
    val achievements: List<StoryCard> = emptyList(),
    val projects: StorySection? = null,
) {
    /** Нищо от сайта (само името, логото и бутоните) — напр. всички страници са сменили вида си. */
    val isBare: Boolean
        get() = intro == null && history == null && archive == null && groups.isEmpty() && clubs == null &&
            achievements.isEmpty() && projects == null

    companion object {
        const val MAX_MOMENTS = 6
        const val MAX_CLUBS = 8
        const val MAX_PROJECTS = 6
        const val MAX_ACHIEVEMENTS = 9

        /** Колко дълъг може да е текстът на карта — по-дългият се съкращава до края на изречение. */
        const val EXCERPT = 240

        private const val MIN_TEXT = 20
        private val YEAR = Regex("(?<!\\d)(1[89]\\d\\d|20\\d\\d)(?!\\d)")

        /** Веха с ден и месец („17 дек. 1922“, „17 март 1958“). */
        private val DATED = Regex("\\d{1,2}\\s*[\\p{L}]+\\.?\\s+\\d{4}")

        /**
         * Подрежда разказа от заредените страници [pages] (липсващите — без ключ). [baseUrl] — за
         * адресите на страниците, които не са заредени (напр. „Отвори в сайта“ на „За нас“).
         */
        fun compose(baseUrl: String, pages: Map<StoryPage, SitePage>): AboutStory {
            fun story(p: StoryPage): PageStory? = pages[p]?.story
            fun url(p: StoryPage): String = pages[p]?.url ?: p.url(baseUrl)
            fun title(p: StoryPage): String? = (story(p)?.heading ?: pages[p]?.title)?.takeIf { it.isNotBlank() }

            val about = pages[StoryPage.ABOUT]
            val stats = about?.blocks?.firstNotNullOfOrNull { (it as? ContentBlock.Stats)?.items }.orEmpty()
            val intro = story(StoryPage.ABOUT)?.lead?.let { text(it) }

            val history = story(StoryPage.HISTORY)?.let { h ->
                val moments = keyMoments(h.moments)
                val lead = h.lead?.let { text(it) }
                if (lead == null && moments.isEmpty()) null
                else StorySection(url(StoryPage.HISTORY), title(StoryPage.HISTORY).orEmpty(), lead, moments = moments)
            }

            val groups = StoryPage.GROUPS.mapNotNull { entry(it, story(it), url(it), title(it)) }
            val archive = entry(StoryPage.EXHIBITION, story(StoryPage.EXHIBITION), url(StoryPage.EXHIBITION), title(StoryPage.EXHIBITION))

            val clubs = story(StoryPage.CLUBS)?.let { c ->
                val cards = c.cards.mapNotNull { card(it) }.take(MAX_CLUBS)
                if (cards.isEmpty()) null else StorySection(url(StoryPage.CLUBS), title(StoryPage.CLUBS).orEmpty(), c.lead?.let { text(it) }, cards)
            }
            val projects = story(StoryPage.PROJECTS)?.let { p ->
                val cards = p.cards.mapNotNull { card(it) }.take(MAX_PROJECTS)
                if (cards.isEmpty()) null else StorySection(url(StoryPage.PROJECTS), title(StoryPage.PROJECTS).orEmpty(), p.lead?.let { text(it) }, cards)
            }

            // Постиженията на читалището, после — на групите (с името на групата).
            val achievements = buildList {
                story(StoryPage.ABOUT)?.achievements?.forEach { a -> card(a)?.let { add(it.copy(label = null)) } }
                for (g in StoryPage.GROUPS) {
                    val name = title(g) ?: continue
                    story(g)?.achievements?.forEach { a -> card(a)?.let { add(it.copy(label = name)) } }
                }
            }.distinctBy { it.title }.take(MAX_ACHIEVEMENTS)

            return AboutStory(
                aboutUrl = url(StoryPage.ABOUT),
                intro = intro,
                foundedYear = foundedYear(stats, intro),
                // Сградата: снимката от „История“, иначе от изложбата.
                heroImage = story(StoryPage.HISTORY)?.image ?: story(StoryPage.EXHIBITION)?.image,
                stats = stats.filter { it.value.any(Char::isDigit) && it.label.isNotBlank() }.take(4),
                history = history,
                archive = archive,
                groups = groups,
                clubs = clubs,
                achievements = achievements,
                projects = projects,
            )
        }

        private fun entry(page: StoryPage, s: PageStory?, url: String, title: String?): StoryEntry? {
            if (s == null || title == null || title.length > 140) return null
            val text = s.lead?.let { excerpt(it) }
            // Само заглавие, без увод и без снимка — не е карта, а празно място.
            if (text == null && s.image == null) return null
            return StoryEntry(page, url, title, text, s.image)
        }

        private fun card(c: StoryCard): StoryCard? {
            if (c.title.isBlank() || c.title.none { it.isLetter() }) return null
            return c.copy(text = c.text?.let { excerpt(it) })
        }

        /**
         * Ключовите вехи: първата, тези с дата (основаването, първата копка), тези със снимка и
         * последната — в реда на сайта, най-много [MAX_MOMENTS].
         */
        internal fun keyMoments(all: List<StoryMoment>): List<StoryMoment> {
            fun short(m: StoryMoment) = m.copy(text = m.text?.let { excerpt(it) })
            if (all.size <= MAX_MOMENTS) return all.map { short(it) }
            val picked = all.indices.filter { i ->
                i == 0 || i == all.lastIndex || DATED.containsMatchIn(all[i].label) || all[i].image != null
            }.toMutableList()
            // Много вехи с дата/снимка — първата и последната остават, от средата — колкото се събират.
            while (picked.size > MAX_MOMENTS) picked.removeAt(picked.size - 2)
            return picked.map { short(all[it]) }
        }

        /** Годината на основаване: броячът „Година на основаване“, иначе първата година в увода. */
        internal fun foundedYear(stats: List<Stat>, intro: String?): Int? {
            val fromStat = stats.firstOrNull { "основаван" in it.label.lowercase() }?.value?.let { YEAR.find(it)?.value?.toInt() }
            return fromStat ?: intro?.let { YEAR.find(it)?.value?.toInt() }
        }

        private fun text(s: String): String? = s.trim().takeIf { it.length >= MIN_TEXT && it.any(Char::isLetter) }

        /** До [max] знака: до края на последното цяло изречение, иначе до цяла дума с „…“. */
        fun excerpt(s: String, max: Int = EXCERPT): String? {
            val t = text(s) ?: return null
            if (t.length <= max) return t
            val head = t.substring(0, max)
            val sentence = Regex("[.!?…](?=\\s)").findAll(head).lastOrNull()?.range?.last
            if (sentence != null && sentence >= max / 2) return head.substring(0, sentence + 1)
            return head.substringBeforeLast(' ').trimEnd(',', ';', ':', ' ', '—', '–') + "…"
        }
    }
}
