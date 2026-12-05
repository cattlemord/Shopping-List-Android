package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.rememberVectorPainter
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

    internal val drawing: Drawing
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

/**
 * The area's pictogram in its colour, or a coloured dot when none fits. [background] is what it
 * sits on: overlapping parts are filled with it, so the one in front hides the one behind.
 */
@Composable
internal fun AreaGlyph(name: String?, color: Color, size: Dp, background: Color) {
    val overrides by rememberFork().forkPrefs().areaIcons.collectAsState()
    val override = name?.let { overrides[areaKey(it)] }
    val icon = if (override != null) AreaIcon.byId(override) else AreaIcon.forName(name)
    if (icon != null) {
        AreaPictogram(icon, color, size, background)
    } else {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            Box(Modifier.size(size * 0.5f).background(color, CircleShape))
        }
    }
}

/** One pictogram, drawn in [color] on [background]. */
@Composable
internal fun AreaPictogram(icon: AreaIcon, color: Color, size: Dp, background: Color) {
    val vector = remember(icon, color, background) { icon.drawing.toVector(color, background) }
    Image(rememberVectorPainter(vector), contentDescription = null, modifier = Modifier.size(size))
}

/** How a pictogram choice is stored: by the area's folded name, so it survives id changes. */
internal fun areaKey(name: String): String = fold(name).trim()

// ---- Pictograms: own drawings, 24×24 thin outlines ----

/**
 * One motif of a pictogram, turned by [rotation] degrees around its pivot. [fills] are its
 * silhouettes, filled with the background so it covers what lies behind; [strokes] its lines.
 */
internal class Layer(
    val rotation: Float,
    val pivotX: Float,
    val pivotY: Float,
    val fills: List<String>,
    val strokes: List<String>,
)

/** A pictogram as layers, back to front. */
internal class Drawing(val name: String, val layers: List<Layer>) {
    fun toVector(color: Color, background: Color): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            layers.forEach { layer ->
                group(rotate = layer.rotation, pivotX = layer.pivotX, pivotY = layer.pivotY) {
                    layer.fills.forEach { d ->
                        addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = SolidColor(background))
                    }
                    layer.strokes.forEach { d ->
                        addPath(
                            pathData = PathParser().parsePathString(d).toNodes(),
                            fill = null,
                            stroke = SolidColor(color),
                            strokeLineWidth = 1.5f,
                            strokeLineCap = StrokeCap.Round,
                            strokeLineJoin = StrokeJoin.Round,
                        )
                    }
                }
            }
        }.build()
}

/** A flat pictogram: thin, even outlines with round ends, like a line-icon set. */
private fun outline(name: String, vararg paths: String) = Drawing(name, listOf(Layer(0f, 12f, 12f, emptyList(), paths.toList())))

private val CoolMeat: Drawing by lazy {
    outline(
        "fork.CoolMeat",
        "M4 12.5 C5.5 17.6 10 19.9 15 18.9 A1.9 1.9 0 0 0 14.6 15.1 C11 15.8 8.2 14 7.4 11.3 A1.75 1.75 0 0 0 4 12.5 Z",
        "M4.4 10.9 L3.4 9.5 M16.9 17.4 L18.4 17.8",
        "M8.6 14.6 Q9.4 15.6 10.6 16",
        "M17.50 11.00 L17.50 2.20 M13.69 8.80 L21.31 4.40 M13.69 4.40 L21.31 8.80",
    )
}

private val Produce: Drawing by lazy {
    outline(
        "fork.Produce",
        "M4.8 4.2 C2.6 10 4.3 16.8 10.6 19.9 L11.6 19 C8.4 15.6 7.6 10.4 8.6 4.6 Z",
        "M4.8 4.2 L5.3 2.4 L8 2.6 L8.6 4.6",
        "M6.4 7 C5.8 11.6 7.2 15.6 10.2 18.4",
        "M16 8.6 C20 8.6 22 11 21.6 14.2 C21.2 17.5 18.8 19.5 16 19.5 C13.2 19.5 10.8 17.5 10.4 14.2 C10 11 12 8.6 16 8.6 Z",
        "M16 8.8 V6.2 M13.6 10 L16 8.9 L18.4 10 M14.8 11 L16 9 L17.2 11",
    )
}

private val Bakery: Drawing by lazy {
    outline(
        "fork.Bakery",
        "M3 15.5 C3 9.6 7.5 7 12 7 C16.5 7 21 9.6 21 15.5 V16.4 C21 17.3 20.3 18 19.4 18 H4.6 C3.7 18 3 17.3 3 16.4 Z",
        "M7.4 9.8 L8.9 12 M11.3 8.8 L12.8 11.2 M15.2 9.4 L16.6 11.6",
    )
}

private val Canned: Drawing by lazy {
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

private val Drugstore: Drawing by lazy {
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

private val Drinks: Drawing by lazy {
    outline(
        "fork.Drinks",
        "M10 2.5 H14 V5 C14 6 17 7 17 10 V19.5 C17 20.6 16.1 21.5 15 21.5 H9 C7.9 21.5 7 20.6 7 19.5 V10 C7 7 10 6 10 5 Z",
        "M10 4.6 H14 M7 12.5 H17 M7 17 H17",
    )
}

private val Frozen: Drawing by lazy {
    outline(
        "fork.Frozen",
        "M12.00 21.00 L12.00 3.00 M4.21 16.50 L19.79 7.50 M4.21 7.50 L19.79 16.50 M12.00 6.42 L10.33 4.43 M12.00 6.42 L13.67 4.43 M7.17 9.21 L4.61 9.66 M7.17 9.21 L6.28 6.77 M7.17 14.79 L6.28 17.23 M7.17 14.79 L4.61 14.34 M12.00 17.58 L13.67 19.57 M12.00 17.58 L10.33 19.57 M16.83 14.79 L19.39 14.34 M16.83 14.79 L17.72 17.23 M16.83 9.21 L17.72 6.77 M16.83 9.21 L19.39 9.66",
    )
}

/** A crisp packet, a popcorn tub and a gummy bear, tilted and overlapping: snacks and sweets. */
private val Snacks: Drawing by lazy {
    Drawing(
        "fork.Snacks",
        listOf(
        Layer(
            16.0f, 16.2f, 7.0f,
            fills = listOf(
                "M12.2 6.4 A0.95 0.95 0 0 1 13.4 5 A1.05 1.05 0 0 1 15.2 4.2 A1.05 1.05 0 0 1 17.2 4.5 A0.95 0.95 0 0 1 18.6 6.4 L17.6 10.6 H13.2 Z",
                "M14.2 4.5 A1 1 0 0 1 15.4 2.7 A1 1 0 0 1 17.4 3.3 A0.8 0.8 0 0 1 17.3 4.5 Z",
            ),
            strokes = listOf(
                "M12.2 6.4 L13.2 10.6 H17.6 L18.6 6.4 Z",
                "M14.4 6.4 L14.8 10.6 M16.4 6.4 L16.1 10.6",
                "M12.2 6.4 A0.95 0.95 0 0 1 13.4 5 A1.05 1.05 0 0 1 15.2 4.2 A1.05 1.05 0 0 1 17.2 4.5 A0.95 0.95 0 0 1 18.6 6.4",
                "M14.2 4.5 A1 1 0 0 1 15.4 2.7 A1 1 0 0 1 17.4 3.3 A0.8 0.8 0 0 1 17.3 4.5",
            ),
        ),
        Layer(
            -14.0f, 7.5f, 12.2f,
            fills = listOf(
                "M3.40 4.20 L4.77 3.10 L6.13 4.20 L7.50 3.10 L8.87 4.20 L10.23 3.10 L11.60 4.20 C10.7 8.1 10.7 16.3 11.6 20.2 L10.23 21.30 L8.87 20.20 L7.50 21.30 L6.13 20.20 L4.77 21.30 L3.40 20.20 C4.3 16.3 4.3 8.1 3.4 4.2 Z",
            ),
            strokes = listOf(
                "M3.40 4.20 L4.77 3.10 L6.13 4.20 L7.50 3.10 L8.87 4.20 L10.23 3.10 L11.60 4.20 C10.7 8.1 10.7 16.3 11.6 20.2 L10.23 21.30 L8.87 20.20 L7.50 21.30 L6.13 20.20 L4.77 21.30 L3.40 20.20 C4.3 16.3 4.3 8.1 3.4 4.2 Z",
                "M5.5 12.4 A2 1.45 0 1 0 9.5 12.4 A2 1.45 0 1 0 5.5 12.4 Z",
                "M5.3 7.2 H9.7",
            ),
        ),
        Layer(
            -12.0f, 16.8f, 16.6f,
            fills = listOf(
                "M14.4 14.2 A2.4 2.1 0 1 0 19.2 14.2 A2.4 2.1 0 1 0 14.4 14.2 Z",
                "M13.799999999999999 12.2 A0.9 0.9 0 1 0 15.6 12.2 A0.9 0.9 0 1 0 13.799999999999999 12.2 Z",
                "M18.0 12.2 A0.9 0.9 0 1 0 19.799999999999997 12.2 A0.9 0.9 0 1 0 18.0 12.2 Z",
                "M14.6 16 C12.8 16.4 12.6 18.4 14.1 18.6 C12.9 19.9 13.2 22.3 15.1 22.1 C15.9 22 16.3 21.5 16.8 21.5 C17.3 21.5 17.7 22 18.5 22.1 C20.4 22.3 20.7 19.9 19.5 18.6 C21 18.4 20.8 16.4 19 16 Z",
            ),
            strokes = listOf(
                "M14.4 14.2 A2.4 2.1 0 1 0 19.2 14.2 A2.4 2.1 0 1 0 14.4 14.2 Z",
                "M13.799999999999999 12.2 A0.9 0.9 0 1 0 15.6 12.2 A0.9 0.9 0 1 0 13.799999999999999 12.2 Z",
                "M18.0 12.2 A0.9 0.9 0 1 0 19.799999999999997 12.2 A0.9 0.9 0 1 0 18.0 12.2 Z",
                "M14.6 16 C12.8 16.4 12.6 18.4 14.1 18.6 C12.9 19.9 13.2 22.3 15.1 22.1 C15.9 22 16.3 21.5 16.8 21.5 C17.3 21.5 17.7 22 18.5 22.1 C20.4 22.3 20.7 19.9 19.5 18.6 C21 18.4 20.8 16.4 19 16",
            ),
        ),
        ),
    )
}
