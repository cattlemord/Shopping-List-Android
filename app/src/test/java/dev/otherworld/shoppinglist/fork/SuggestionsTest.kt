package dev.otherworld.shoppinglist.fork

import dev.otherworld.shoppinglist.domain.model.ShopAreaModel
import dev.otherworld.shoppinglist.domain.sort.CollapsedAreas
import dev.otherworld.shoppinglist.fork.suggest.Purchase
import dev.otherworld.shoppinglist.fork.suggest.PurchaseHistory
import dev.otherworld.shoppinglist.fork.suggest.Suggestions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class SuggestionsTest {

    private val dairy = ShopAreaModel(1, 10, "Kühlregal", 0, "#1C7ED6", listOf("milch", "butter", "Hafermilch"))
    private val fruit = ShopAreaModel(2, 10, "Obst & Gemüse", 1, "#2F9E44", listOf("Äpfel", "Mandarinen"))
    private val history = listOf(Purchase("Milch", 14), Purchase("Mini-Salami", 4), Purchase("Hafermilch", 5))

    private fun names(query: String, open: Set<String> = emptySet()) =
        Suggestions.forQuery(query, history, listOf(dairy, fruit), open, locale = Locale.GERMAN).map { it.name }

    @Test
    fun `history comes first, most bought first, then keywords`() {
        assertEquals(listOf("Milch", "Mini-Salami"), names("mi"))
        assertEquals(listOf("Mandarinen"), names("ma"))
    }

    @Test
    fun `three letters also match inside a word`() {
        assertEquals(listOf("Milch", "Hafermilch"), names("mil"))
    }

    @Test
    fun `what is open on the list is not offered`() {
        assertEquals(listOf("Mini-Salami"), names("mi", open = setOf("milch")))
    }

    @Test
    fun `a keyword already in the history shows once, with its count`() {
        val s = Suggestions.forQuery("haf", history, listOf(dairy), emptySet())
        assertEquals(1, s.size)
        assertEquals(5, s[0].boughtCount)
    }

    @Test
    fun `keywords are capitalised and carry their area`() {
        val s = Suggestions.forQuery("but", emptyList(), listOf(dairy), emptySet(), locale = Locale.GERMAN)
        assertEquals("Butter", s.single().name)
        assertEquals(dairy, s.single().area)
        assertEquals(0, s.single().boughtCount)
    }

    @Test
    fun `accents and case are ignored`() {
        assertEquals(listOf("Äpfel"), Suggestions.forQuery("apf", emptyList(), listOf(fruit), emptySet()).map { it.name })
    }

    @Test
    fun `nothing typed, nothing offered`() {
        assertTrue(names("").isEmpty())
    }

    @Test
    fun `short queries match word starts only`() {
        assertFalse(Suggestions.matches("hafermilch", "mi"))
        assertTrue(Suggestions.matches("mini-salami", "sa"))
    }

    @Test
    fun `history keys fold case, accents and spaces`() {
        assertEquals("apfel saft", PurchaseHistory.keyOf(" Äpfel  Saft "))
        assertEquals(PurchaseHistory.keyOf("Äpfel"), PurchaseHistory.keyOf("äpfel"))
    }

    @Test
    fun `hiding ticked items folds them unless shown`() {
        val key = CollapsedAreas.CHECKED_KEY
        assertEquals(setOf(key), ForkPrefs.effectiveCollapsed(emptySet(), hideChecked = true))
        assertEquals(emptySet<String>(), ForkPrefs.effectiveCollapsed(setOf(key), hideChecked = true))
        assertEquals(setOf("a:1"), ForkPrefs.effectiveCollapsed(setOf("a:1"), hideChecked = false))
    }
}
