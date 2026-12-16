package org.chyavorec.data.site

import org.chyavorec.domain.model.PageStory
import org.chyavorec.domain.model.StoryCard
import org.chyavorec.domain.model.StoryImage
import org.chyavorec.domain.model.StoryMoment
import org.jsoup.nodes.Element

/**
 * Разчита от страница на сайта частите, от които „За читалището“ подрежда разказа си ([PageStory]).
 *
 * Страниците на chyavorec.org следват едно и също именуване на класовете `<представка>-<част>`
 * („folk-hero-desc“, „club-card-title“, „hist-tl-year“), затова тук се търси по края на името на
 * класа, а не по конкретна страница:
 * - увод — `…hero-desc` (иначе първият по-дълъг абзац);
 * - снимка — първата от съдържанието, без лога, портрети на ръководители и списъци с хора;
 * - вехи — `…-tl-item` с `…-tl-year`, `…-tl-event`, `…-tl-desc`;
 * - карти — `…-card`/`…-block` със заглавие `<същия клас>-title` (клубове, проекти);
 * - постижения — `…-achieve`, `…-achieve-item`, `…-ach-item` с дете `…-title`/`…-text`.
 * Каквото не е намерено, остава празно — по-добре пропусната част, отколкото боклук на екрана.
 */
class PageStoryExtractor(baseUrl: String, private val html: HtmlContentExtractor = HtmlContentExtractor(baseUrl)) {

    /** [container] — съдържанието на страницата ([HtmlContentExtractor.findContainer]); не се променя. */
    fun extract(container: Element): PageStory {
        val root = container.clone()
        root.select(JUNK).remove()
        return PageStory(
            heading = root.selectFirst("h1")?.let { clean(it) }?.takeIf { it.length in 2..MAX_TITLE },
            lead = lead(root),
            image = cover(root),
            moments = moments(root),
            cards = cards(root),
            achievements = achievements(root),
        )
    }

    private fun lead(root: Element): String? {
        val hero = root.getAllElements().firstOrNull { el -> el.hasClassEnding("hero-desc") && clean(el).length >= MIN_LEAD }
        val text = hero?.let { clean(it) } ?: root.select("p").map { clean(it) }.firstOrNull { it.length >= MIN_PARAGRAPH }
        return text?.takeIf { it.length <= MAX_LEAD }
    }

    private fun cover(root: Element): StoryImage? =
        root.select("img").firstNotNullOfOrNull { img -> if (img.parents().any { it.isPeopleOrChrome() }) null else image(img) }

    /** Снимка от съдържанието (адресът — както за статиите), без лога; описанието — alt или надписът под нея. */
    private fun image(img: Element): StoryImage? {
        val url = html.imageUrl(img) ?: return null
        if (LOGO in url.substringAfterLast('/').lowercase()) return null
        val alt = img.attr("alt").let { cleanText(it) }.takeIf { it.isNotEmpty() }
            ?: img.parent()?.selectFirst("figcaption, [class*=cap]")?.let { clean(it) }?.takeIf { it.isNotEmpty() }
        return StoryImage(url, alt)
    }

    private fun moments(root: Element): List<StoryMoment> = root.getAllElements()
        .filter { it.hasClassEnding("-tl-item") }
        .mapNotNull { item ->
            val label = item.childEnding("-tl-year")?.let { clean(it) }.orEmpty()
            val title = item.childEnding("-tl-event")?.let { clean(it) }.orEmpty()
            if (label.isEmpty() || title.isEmpty() || label.length > MAX_LABEL || title.length > MAX_TITLE) return@mapNotNull null
            val text = item.childEnding("-tl-desc")?.let { clean(it) }?.takeIf { it.isNotEmpty() }
            StoryMoment(label, title, text, item.select("img").firstNotNullOfOrNull { image(it) })
        }

    private fun cards(root: Element): List<StoryCard> {
        val out = ArrayList<StoryCard>()
        val taken = ArrayList<Element>()
        for (el in root.getAllElements()) {
            val cls = el.classNames().firstOrNull { CARD_CLASS.matches(it) } ?: continue
            val titleEl = el.selectFirst(".$cls-title") ?: continue
            if (taken.any { el in it.parents() }) continue
            val title = clean(titleEl)
            if (title.length !in 2..MAX_TITLE) continue
            val text = (el.selectFirst(".$cls-desc") ?: el.selectFirst(".$cls-text"))?.let { clean(it) }
                ?: el.select("p").map { clean(it) }.firstOrNull { it.length >= MIN_PARAGRAPH }
            val card = StoryCard(
                title = title,
                text = text?.takeIf { it.isNotEmpty() },
                label = (el.selectFirst(".$cls-tag") ?: el.selectFirst(".$cls-label"))?.let { clean(it) }?.takeIf { it.length in 1..MAX_LABEL },
                note = el.selectFirst(".$cls-funder")?.let { clean(it) }?.takeIf { it.length in 1..MAX_TITLE },
                status = el.getAllElements().firstOrNull { it.hasClassEnding("status-text") }?.let { clean(it) }?.takeIf { it.length in 1..MAX_LABEL },
                image = el.select("img").firstNotNullOfOrNull { image(it) },
            )
            out.add(card)
            taken.add(el)
        }
        return out
    }

    private fun achievements(root: Element): List<StoryCard> = root.getAllElements()
        .filter { el -> el.classNames().any { ACHIEVEMENT_CLASS.matches(it) } }
        .mapNotNull { item ->
            val kids = item.children()
            val title = kids.firstOrNull { it.hasClassEnding("-title") || it.hasClassEnding("-text") }?.let { clean(it) }
            if (title == null || title.length !in 2..MAX_TITLE) return@mapNotNull null
            StoryCard(
                title = title,
                text = kids.firstOrNull { it.hasClassEnding("-desc") }?.let { clean(it) }?.takeIf { it.isNotEmpty() },
                note = kids.firstOrNull { it.hasClassEnding("-year") }?.let { clean(it) }?.takeIf { it.length in 1..MAX_LABEL },
            )
        }

    private fun Element.hasClassEnding(suffix: String) = classNames().any { it.endsWith(suffix) }

    private fun Element.childEnding(suffix: String): Element? = children().firstOrNull { it.hasClassEnding(suffix) }

    /** Ръководители, участници и рамките около страницата — снимките там не са „снимката на страницата“. */
    private fun Element.isPeopleOrChrome() = classNames().any { c -> PEOPLE.any { it in c } }

    private fun clean(el: Element): String = cleanText(el.text())

    private fun cleanText(s: String): String = s.replace(' ', ' ').replace(WS, " ").trim()

    private companion object {
        /** Не е съдържание: скриптове, прегледът на снимка на цял екран, скритото. */
        const val JUNK = "script, style, noscript, template, form, nav, [aria-hidden=true], .exh-lightbox"
        const val LOGO = "logo"
        val PEOPLE = listOf("leader", "member", "chairman", "secretary", "lightbox", "figure")
        val CARD_CLASS = Regex("^[a-z]+(?:-[a-z]+)*-(?:card|block)$")
        val ACHIEVEMENT_CLASS = Regex("^[a-z]+-(?:achieve|achieve-item|ach-item)$")
        val WS = Regex("\\s+")
        const val MIN_LEAD = 40
        const val MIN_PARAGRAPH = 60
        const val MAX_LEAD = 1200
        const val MAX_TITLE = 140
        const val MAX_LABEL = 80
    }
}
