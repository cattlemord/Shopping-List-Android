package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.otherworld.shoppinglist.domain.text.fold
import dev.otherworld.shoppinglist.fork.rememberFork

/**
 * Pictograms for shop areas. The server knows no icons, so the area's name picks one;
 * a long press on an area heading can choose another (kept on this phone, by name).
 */
enum class AreaIcon(val id: String) {
    COOL_MEAT("cool_meat"),
    PRODUCE("produce"),
    BAKERY("bakery"),
    CANNED("canned"),
    DRUGSTORE("drugstore"),
    DRINKS("drinks"),
    FROZEN("frozen"),
    SNACKS("snacks"),
    ;

    val vector: ImageVector
        get() = when (this) {
            COOL_MEAT -> CoolMeat
            PRODUCE -> Produce
            BAKERY -> Bakery
            CANNED -> Canned
            DRUGSTORE -> Drugstore
            DRINKS -> Drinks
            FROZEN -> Frozen
            SNACKS -> Snacks
        }

    companion object {
        /** Stored for "no pictogram, just the dot". */
        const val NONE = "none"

        fun byId(id: String?): AreaIcon? = entries.firstOrNull { it.id == id }

        /** The pictogram an area's name suggests, German and English; null for the dot. */
        fun forName(name: String?): AreaIcon? {
            val n = fold(name ?: return null)
            fun has(vararg words: String) = words.any { it in n }
            return when {
                // Frozen first: "Tiefkühl" also contains "kühl".
                has("tiefkuhl", "tk-", "frozen", "freezer", "gefrier") -> FROZEN
                has("kuhl", "wurst", "fleisch", "metzger", "milch", "molkerei", "kase", "aufschnitt", "dairy", "chill", "fridge", "meat", "deli") -> COOL_MEAT
                has("obst", "gemuse", "frucht", "fruit", "veg", "produce") -> PRODUCE
                has("back", "brot", "brotchen", "bakery", "bread") -> BAKERY
                has("konserv", "vorrat", "nudel", "pasta", "trocken", "dose", "canned", "pantry", "tins") -> CANNED
                has("drogerie", "hygiene", "kosmetik", "pflege", "bad", "putz", "haushalt", "drugstore", "toiletr", "household", "cleaning") -> DRUGSTORE
                has("snack", "sußig", "sussig", "suß", "nasch", "knabber", "chips", "schoko", "sweets", "candy") -> SNACKS
                has("getrank", "trinken", "wasser", "bier", "wein", "saft", "drink", "beverage") -> DRINKS
                else -> null
            }
        }
    }
}

/** The area's pictogram in its colour, or a coloured dot when none fits. */
@Composable
internal fun AreaGlyph(name: String?, color: Color, size: Dp) {
    val overrides by rememberFork().forkPrefs().areaIcons.collectAsState()
    val override = name?.let { overrides[areaKey(it)] }
    val icon = if (override != null) AreaIcon.byId(override) else AreaIcon.forName(name)
    if (icon != null) {
        Icon(icon.vector, contentDescription = null, tint = color, modifier = Modifier.size(size))
    } else {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Box(Modifier.size(size * 0.5f).background(color, CircleShape))
        }
    }
}

/** How a pictogram choice is stored: by the area's folded name, so it survives id changes. */
internal fun areaKey(name: String): String = fold(name).trim()

// ---- Pictograms: own drawings, 24×24 thin outlines, tinted like any icon ----

/** Thin, even outlines with round ends, like a line-icon set. */
private fun outline(name: String, vararg paths: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        paths.forEach { d ->
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.5f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

private val CoolMeat: ImageVector by lazy {
    outline(
        "fork.CoolMeat",
        "M4 12.5 C5.5 17.6 10 19.9 15 18.9 A1.9 1.9 0 0 0 14.6 15.1 C11 15.8 8.2 14 7.4 11.3 A1.75 1.75 0 0 0 4 12.5 Z",
        "M4.4 10.9 L3.4 9.5 M16.9 17.4 L18.4 17.8",
        "M8.6 14.6 Q9.4 15.6 10.6 16",
        "M17.50 11.00 L17.50 2.20 M13.69 8.80 L21.31 4.40 M13.69 4.40 L21.31 8.80",
    )
}

private val Produce: ImageVector by lazy {
    outline(
        "fork.Produce",
        "M4.8 4.2 C2.6 10 4.3 16.8 10.6 19.9 L11.6 19 C8.4 15.6 7.6 10.4 8.6 4.6 Z",
        "M4.8 4.2 L5.3 2.4 L8 2.6 L8.6 4.6",
        "M6.4 7 C5.8 11.6 7.2 15.6 10.2 18.4",
        "M16 8.6 C20 8.6 22 11 21.6 14.2 C21.2 17.5 18.8 19.5 16 19.5 C13.2 19.5 10.8 17.5 10.4 14.2 C10 11 12 8.6 16 8.6 Z",
        "M16 8.8 V6.2 M13.6 10 L16 8.9 L18.4 10 M14.8 11 L16 9 L17.2 11",
    )
}

private val Bakery: ImageVector by lazy {
    outline(
        "fork.Bakery",
        "M3 15.5 C3 9.6 7.5 7 12 7 C16.5 7 21 9.6 21 15.5 V16.4 C21 17.3 20.3 18 19.4 18 H4.6 C3.7 18 3 17.3 3 16.4 Z",
        "M7.4 9.8 L8.9 12 M11.3 8.8 L12.8 11.2 M15.2 9.4 L16.6 11.6",
    )
}

private val Canned: ImageVector by lazy {
    outline(
        "fork.Canned",
        "M3 6.5 A5 1.8 0 1 0 13 6.5 A5 1.8 0 1 0 3 6.5 Z",
        "M4.6 6.5 A3.4 1.05 0 1 0 11.4 6.5 A3.4 1.05 0 1 0 4.6 6.5 Z",
        "M3 6.5 V18.7 A5 1.8 0 0 0 13 18.7 V6.5",
        "M3 10.4 A5 1.8 0 0 0 13 10.4 M3 15 A5 1.8 0 0 0 13 15",
        "M19 21.5 V12.6 M17.2 3 V7.2 M19 2.8 V7.2 M20.8 3 V7.2 M17.2 7.2 Q17.2 9.6 19 9.6 Q20.8 9.6 20.8 7.2",
        "M15.9 8.2 A3.1 1.1 0 1 0 22.1 8.2 A3.1 1.1 0 1 0 15.9 8.2 Z",
        "M16.4 10.3 A2.6 0.95 0 1 0 21.6 10.3 A2.6 0.95 0 1 0 16.4 10.3 Z",
    )
}

private val Drugstore: ImageVector by lazy {
    outline(
        "fork.Drugstore",
        "M7 12 C7 10.9 7.9 10 9 10 H15 C16.1 10 17 10.9 17 12 V19.5 C17 20.6 16.1 21.5 15 21.5 H9 C7.9 21.5 7 20.6 7 19.5 Z",
        "M10.5 10 V7.5 H13.5 V10 M12 7.5 V5 M9.5 5 H15.5 L17 6.2",
        "M9.8 14.5 H14.2",
        "M2.9 5.5 A1.6 1.6 0 1 0 6.1 5.5 A1.6 1.6 0 1 0 2.9 5.5 Z",
        "M18.6 12.5 A1.2 1.2 0 1 0 21.0 12.5 A1.2 1.2 0 1 0 18.6 12.5 Z",
        "M3.3000000000000003 10.2 A0.9 0.9 0 1 0 5.1000000000000005 10.2 A0.9 0.9 0 1 0 3.3000000000000003 10.2 Z",
    )
}

private val Drinks: ImageVector by lazy {
    outline(
        "fork.Drinks",
        "M10 2.5 H14 V5 C14 6 17 7 17 10 V19.5 C17 20.6 16.1 21.5 15 21.5 H9 C7.9 21.5 7 20.6 7 19.5 V10 C7 7 10 6 10 5 Z",
        "M10 4.6 H14 M7 12.5 H17 M7 17 H17",
    )
}

private val Frozen: ImageVector by lazy {
    outline(
        "fork.Frozen",
        "M12.00 21.00 L12.00 3.00 M4.21 16.50 L19.79 7.50 M4.21 7.50 L19.79 16.50 M12.00 6.42 L10.33 4.43 M12.00 6.42 L13.67 4.43 M7.17 9.21 L4.61 9.66 M7.17 9.21 L6.28 6.77 M7.17 14.79 L6.28 17.23 M7.17 14.79 L4.61 14.34 M12.00 17.58 L13.67 19.57 M12.00 17.58 L10.33 19.57 M16.83 14.79 L19.39 14.34 M16.83 14.79 L17.72 17.23 M16.83 9.21 L17.72 6.77 M16.83 9.21 L19.39 9.66",
    )
}

/** A crisp packet, a popcorn tub and a gummy bear: snacks and sweets. */
private val Snacks: ImageVector by lazy {
    outline(
        "fork.Snacks",
        "M2.40 4.40 L3.70 3.30 L5.00 4.40 L6.30 3.30 L7.60 4.40 L8.90 3.30 L10.20 4.40 C9.4 8 9.4 16 10.2 19.8 L8.90 20.90 L7.60 19.80 L6.30 20.90 L5.00 19.80 L3.70 20.90 L2.40 19.80 C3.2 16 3.2 8 2.4 4.4 Z",
        "M4.4 12 A1.9 1.4 0 1 0 8.2 12 A1.9 1.4 0 1 0 4.4 12 Z",
        "M12.4 6.2 L13.4 9.8 H17.8 L18.8 6.2 Z",
        "M14.6 6.2 L14.9 9.8 M16.6 6.2 L16.3 9.8",
        "M12.4 6.2 A0.95 0.95 0 0 1 13.6 4.8 A1.05 1.05 0 0 1 15.4 4 A1.05 1.05 0 0 1 17.4 4.3 A0.95 0.95 0 0 1 18.8 6.2",
        "M14.4 4.3 A1 1 0 0 1 15.6 2.5 A1 1 0 0 1 17.6 3.1 A0.8 0.8 0 0 1 17.5 4.3",
        "M15.3 13.6 A2.3 2.0 0 1 0 19.900000000000002 13.6 A2.3 2.0 0 1 0 15.3 13.6 Z",
        "M14.75 11.7 A0.85 0.85 0 1 0 16.45 11.7 A0.85 0.85 0 1 0 14.75 11.7 Z",
        "M18.75 11.7 A0.85 0.85 0 1 0 20.450000000000003 11.7 A0.85 0.85 0 1 0 18.75 11.7 Z",
        "M15.5 15.4 C13.8 15.8 13.6 17.7 15 17.9 C13.9 19.1 14.2 21.4 16 21.2 C16.8 21.1 17.1 20.6 17.6 20.6 C18.1 20.6 18.4 21.1 19.2 21.2 C21 21.4 21.3 19.1 20.2 17.9 C21.6 17.7 21.4 15.8 19.7 15.4",
    )
}
