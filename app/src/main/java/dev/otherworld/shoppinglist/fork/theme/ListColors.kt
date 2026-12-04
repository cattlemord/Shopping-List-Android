package dev.otherworld.shoppinglist.fork.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import dev.otherworld.shoppinglist.fork.rememberFork
import dev.otherworld.shoppinglist.ui.theme.LocalDarkTheme

/** Strong colours for the list header. Each keeps white text readable (contrast 4.5:1 or more). */
object ListPalette {
    val colors = listOf(
        Color(0xFF0B7285), // petrol
        Color(0xFF1864AB), // blue
        Color(0xFF6741D9), // violet
        Color(0xFF862E9C), // grape
        Color(0xFFC2255C), // raspberry
        Color(0xFFC2410C), // orange
        Color(0xFF2B8A3E), // green
        Color(0xFF8D5524), // brown
    )

    /** The list's own pick, else one chosen from its id so each list keeps the same colour. */
    fun indexFor(listId: Long, picked: Int?): Int =
        picked?.takeIf { it in colors.indices } ?: Math.floorMod(listId, colors.size.toLong()).toInt()
}

/** The open list's strong colour, for the header and the add button. */
val LocalListColor = staticCompositionLocalOf { ListPalette.colors[0] }

/** The open list's id, so the header can change the list's colour. */
val LocalForkListId = staticCompositionLocalOf { 0L }

/** The list colour as a text or outline colour on tiles: lighter in the dark theme to stay readable. */
@Composable
fun listInk(): Color {
    val c = LocalListColor.current
    return if (LocalDarkTheme.current) lerp(c, Color.White, 0.38f) else c
}

/** Gives everything on a list's screen that list's colour as the primary colour. */
@Composable
fun ForkListTheme(listId: Long, content: @Composable () -> Unit) {
    val prefs = rememberFork().forkPrefs()
    val picked by prefs.listColor(listId).collectAsState()
    val color = ListPalette.colors[ListPalette.indexFor(listId, picked)]
    val dark = LocalDarkTheme.current
    val ink = if (dark) lerp(color, Color.White, 0.38f) else color
    val base = MaterialTheme.colorScheme
    MaterialTheme(
        colorScheme = base.copy(
            primary = ink,
            onPrimary = if (dark) Color(0xFF101114) else Color.White,
            primaryContainer = color,
            onPrimaryContainer = Color.White,
            secondary = ink,
            tertiary = ink,
            surfaceTint = ink,
        ),
    ) {
        CompositionLocalProvider(
            LocalListColor provides color,
            LocalForkListId provides listId,
            content = content,
        )
    }
}
