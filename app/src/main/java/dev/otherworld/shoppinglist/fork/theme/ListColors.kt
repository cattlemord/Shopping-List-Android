package dev.otherworld.shoppinglist.fork.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.domain.text.fold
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

    /** Names for TalkBack, in the order of [colors]. */
    val names = listOf(
        R.string.fork_color_petrol, R.string.fork_color_blue, R.string.fork_color_violet, R.string.fork_color_grape,
        R.string.fork_color_raspberry, R.string.fork_color_orange, R.string.fork_color_green, R.string.fork_color_brown,
    )

    /**
     * The list's own pick, else one chosen from its title, so a list keeps its colour when a
     * list made offline gets its server id (and on every phone of the family alike).
     */
    fun indexFor(listId: Long, title: String?, picked: Int?): Int =
        picked?.takeIf { it in colors.indices }
            ?: if (!title.isNullOrBlank()) Math.floorMod(fold(title).trim().hashCode(), colors.size)
            else Math.floorMod(listId, colors.size.toLong()).toInt()
}

/** The open list's strong colour, for the header and the add button. */
val LocalListColor = staticCompositionLocalOf { ListPalette.colors[0] }

/** The open list's id, so the header can change the list's colour. */
val LocalForkListId = staticCompositionLocalOf { 0L }

/** The open list's title, for its automatic colour. */
val LocalForkListTitle = staticCompositionLocalOf<String?> { null }

/** The list colour as a text or outline colour on tiles: lighter in the dark theme to stay readable. */
@Composable
fun listInk(): Color {
    val c = LocalListColor.current
    return if (LocalDarkTheme.current) lerp(c, Color.White, 0.38f) else c
}

/** Gives everything on a list's screen that list's colour as the primary colour. */
@Composable
fun ForkListTheme(listId: Long, content: @Composable () -> Unit) {
    val fork = rememberFork()
    val picked by fork.forkPrefs().listColor(listId).collectAsState()
    val titles by fork.housekeeping().titles.collectAsState()
    val title = titles[listId]
    val color = ListPalette.colors[ListPalette.indexFor(listId, title, picked)]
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
            LocalForkListTitle provides title,
            content = content,
        )
    }
}
