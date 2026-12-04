package dev.otherworld.shoppinglist.fork.suggest

import dev.otherworld.shoppinglist.domain.model.ShopAreaModel
import dev.otherworld.shoppinglist.domain.text.fold
import java.util.Locale

/** A name offered while typing. [boughtCount] > 0: from the history; else from [area]'s keywords. */
data class Suggestion(
    val name: String,
    val boughtCount: Int,
    val area: ShopAreaModel?,
)

/**
 * Picks what to offer for what's typed, from two sources: the phone's own purchase history,
 * most bought first, then the keywords the server keeps for the list's areas. Nothing that is
 * already open on the list is offered. Pure, so it's tested without Android.
 */
object Suggestions {

    /**
     * @param query what's typed, already reduced to the name and folded (SmartInput.searchKey).
     * @param openNames the open items' names, folded the same way.
     * @param areaFor the area a name would go to, for the coloured dot.
     */
    fun forQuery(
        query: String,
        history: List<Purchase>,
        areas: List<ShopAreaModel>,
        openNames: Set<String>,
        areaFor: (String) -> ShopAreaModel? = { null },
        locale: Locale = Locale.getDefault(),
        limit: Int = 5,
    ): List<Suggestion> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        val out = mutableListOf<Suggestion>()

        // History: most often bought first; among equals, the order the history came in (latest first).
        history
            .filter { it.count > 0 }
            .sortedByDescending { it.count }
            .forEach { p ->
                val key = PurchaseHistory.keyOf(p.name)
                if (key in openNames || !seen.add(key)) return@forEach
                if (matches(key, q)) out += Suggestion(p.name, p.count, areaFor(p.name))
            }

        // Keywords: those starting with what's typed first, then shorter ones.
        areas
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
            .flatMap { area -> area.keywords.map { it.trim() to area } }
            .filter { (kw, _) -> kw.isNotEmpty() }
            .map { (kw, area) -> Triple(kw, area, PurchaseHistory.keyOf(kw)) }
            .filter { (_, _, key) -> matches(key, q) && key !in openNames }
            .sortedWith(compareBy({ !it.third.startsWith(q) }, { it.third.length }, { it.third }))
            .forEach { (kw, area, key) ->
                if (seen.add(key)) out += Suggestion(kw.replaceFirstChar { it.titlecase(locale) }, 0, area)
            }

        return out.take(limit)
    }

    /** Starts with the query, has a word starting with it, or (from 3 letters) contains it. */
    internal fun matches(name: String, query: String): Boolean {
        val n = fold(name)
        val q = fold(query)
        return n.startsWith(q) ||
            n.contains(" $q") ||
            n.contains("-$q") ||
            (q.length >= 3 && n.contains(q))
    }
}
