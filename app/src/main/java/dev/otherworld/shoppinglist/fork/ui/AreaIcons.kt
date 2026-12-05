package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Soap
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
    ;

    val vector: ImageVector
        get() = when (this) {
            COOL_MEAT -> CoolMeat
            PRODUCE -> Produce
            BAKERY -> Icons.Outlined.BakeryDining
            CANNED -> Canned
            DRUGSTORE -> Icons.Outlined.Soap
            DRINKS -> Icons.Outlined.LocalDrink
            FROZEN -> Icons.Outlined.AcUnit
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

// ---- Hand-drawn pictograms (24×24, outlines, tinted like any icon) ----

private fun outline(name: String, vararg paths: Pair<String, Float>): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        paths.forEach { (d, width) ->
            addPath(
                pathData = PathParser().parsePathString(d).toNodes(),
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${cx - rx} $cy A$rx $ry 0 1 0 ${cx + rx} $cy A$rx $ry 0 1 0 ${cx - rx} $cy Z"

/** A sausage and a snowflake: chilled goods, cold cuts, dairy. */
private val CoolMeat: ImageVector by lazy {
    outline(
        "fork.CoolMeat",
        "M3.5 13.5 Q7.5 20.5 15 18.6" to 4.4f,
        "M2.2 12.2 l-0.8 -1.2 M16.6 19.6 l1.2 0.9" to 1.8f,
        "M18 2 v9 M14.1 4.25 l7.8 4.5 M14.1 8.75 l7.8 -4.5" to 1.8f,
    )
}

/** A banana and a tomato: fruit and vegetables. */
private val Produce: ImageVector by lazy {
    outline(
        "fork.Produce",
        "M3 9.5 C3.5 16.5 9 20.5 16 19.6 C10.8 18 7.2 14.5 6.3 9.2 Z" to 1.8f,
        "M3 9.5 l-0.3 -1.8 l2.6 -0.2 l1 1.7" to 1.8f,
        "M16.6 4.4 C21.2 4.4 22.2 8.5 21 10.8 C19.8 13 13.4 13 12.2 10.8 C11 8.5 12 4.4 16.6 4.4 Z" to 1.8f,
        "M16.6 4.4 V2 M14.6 5.6 L16.6 4.3 L18.6 5.6" to 1.8f,
    )
}

/** A tin and a fork wound with spaghetti: tins, pasta, the pantry. */
private val Canned: ImageVector by lazy {
    outline(
        "fork.Canned",
        ellipse(7f, 9.5f, 4.8f, 1.7f) to 1.8f,
        "M2.2 9.5 V18.8 A4.8 1.7 0 0 0 11.8 18.8 V9.5" to 1.8f,
        "M5 9.2 h3.2 M4.6 13.4 h4.8 v3.4 h-4.8 z" to 1.8f,
        "M18.5 22 V13.2 M16.3 2.5 V6.8 M18.5 2.2 V6.8 M20.7 2.5 V6.8 M16.3 6.8 Q16.3 9.4 18.5 9.4 Q20.7 9.4 20.7 6.8" to 1.8f,
        "M14.6 7.4 C16.5 6.2 21.6 6.8 22.3 8.2 C22.8 9.6 14 10 14.4 11.6 C14.8 13 21.6 12.6 22.2 11.4" to 1.8f,
    )
}
