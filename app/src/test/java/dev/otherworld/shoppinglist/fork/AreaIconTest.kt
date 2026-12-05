package dev.otherworld.shoppinglist.fork

import dev.otherworld.shoppinglist.fork.ui.AreaIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AreaIconTest {
    @Test
    fun `German area names pick their pictogram`() {
        assertEquals(AreaIcon.COOL_MEAT, AreaIcon.forName("Kühlung"))
        assertEquals(AreaIcon.COOL_MEAT, AreaIcon.forName("Wurst & Käse"))
        assertEquals(AreaIcon.COOL_MEAT, AreaIcon.forName("Kühlregal"))
        assertEquals(AreaIcon.FROZEN, AreaIcon.forName("Tiefkühl"))
        assertEquals(AreaIcon.PRODUCE, AreaIcon.forName("Obst und Gemüse"))
        assertEquals(AreaIcon.BAKERY, AreaIcon.forName("Backwaren"))
        assertEquals(AreaIcon.CANNED, AreaIcon.forName("Konserven"))
        assertEquals(AreaIcon.DRUGSTORE, AreaIcon.forName("Drogerie"))
        assertEquals(AreaIcon.DRINKS, AreaIcon.forName("Getränke"))
        assertEquals(AreaIcon.SNACKS, AreaIcon.forName("Snacks"))
        assertEquals(AreaIcon.SNACKS, AreaIcon.forName("Süßigkeiten"))
        assertEquals(AreaIcon.SNACKS, AreaIcon.forName("Chips & Knabberzeug"))
    }

    @Test
    fun `English names work too, unknown ones keep the dot`() {
        assertEquals(AreaIcon.PRODUCE, AreaIcon.forName("Fruit & Veg"))
        assertEquals(AreaIcon.COOL_MEAT, AreaIcon.forName("Dairy"))
        assertNull(AreaIcon.forName("Sonstiges"))
        assertNull(AreaIcon.forName(null))
    }
}
