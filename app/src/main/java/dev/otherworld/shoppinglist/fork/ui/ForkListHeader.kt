package dev.otherworld.shoppinglist.fork.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.fork.rememberFork
import dev.otherworld.shoppinglist.fork.theme.ListPalette
import dev.otherworld.shoppinglist.fork.theme.LocalForkListId
import dev.otherworld.shoppinglist.fork.theme.LocalForkListTitle
import dev.otherworld.shoppinglist.fork.theme.LocalListColor
import dev.otherworld.shoppinglist.ui.theme.LocalDarkTheme

/** How far the header's colour runs on under the add card. */
internal val HeaderOverlap = 30.dp

/**
 * The list's header: its strong colour, rounded at the bottom, running edge to edge and up
 * behind the status bar. [actions] holds the original overflow menu, unchanged.
 */
@Composable
internal fun ForkListHeader(
    title: String,
    openCount: Int,
    onBack: () -> Unit,
    /** Whether the add card sits on the header's lower edge (lists that can be written to). */
    underCard: Boolean = true,
    sidePadding: Dp = 16.dp,
    actions: @Composable RowScope.() -> Unit,
) {
    val color = LocalListColor.current
    val density = LocalDensity.current
    val statusTop = WindowInsets.statusBars.getTop(density)
    val below = if (underCard) with(density) { HeaderOverlap.roundToPx() } else 0
    var pickColor by remember { mutableStateOf(false) }
    LightStatusIcons()
    Column(
        Modifier
            .bleed(sidePadding, statusTop, below)
            .background(color, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .padding(top = with(density) { statusTop.toDp() })
            .padding(start = 20.dp, end = 12.dp, top = 10.dp, bottom = if (underCard) 18.dp + HeaderOverlap else 22.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeaderButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    pluralStringResource(R.plurals.fork_open_count, openCount, openCount),
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.9f),
                )
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = { pickColor = true }) {
                    Icon(Icons.Outlined.Palette, contentDescription = stringResource(R.string.fork_list_color))
                }
                actions()
            }
            Spacer(Modifier.height(10.dp))
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
    }
    if (pickColor) ListColorDialog(onDismiss = { pickColor = false })
}

/** White status bar icons over the coloured header; the theme's own choice comes back on leaving. */
@Composable
private fun LightStatusIcons() {
    val view = LocalView.current
    val dark = LocalDarkTheme.current
    if (view.isInEditMode) return
    DisposableEffect(view, dark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose { controller?.isAppearanceLightStatusBars = !dark }
    }
}

@Composable
private fun HeaderButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/**
 * Widens the header past the screen's side padding, lifts it under the status bar and lets its
 * colour run [below] its layout height, under the add card that follows. The layout keeps its
 * original place, so the original screen code around it stays untouched. (The card can't reach
 * up instead: the list's Surface clips what it holds.)
 */
private fun Modifier.bleed(side: Dp, top: Int, below: Int): Modifier = layout { measurable, constraints ->
    val extra = side.roundToPx()
    val width = if (constraints.hasBoundedWidth) constraints.maxWidth + 2 * extra else constraints.maxWidth
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    val ownWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
    layout(ownWidth, (placeable.height - top - below).coerceAtLeast(0)) {
        placeable.place(-extra, -top)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ListColorDialog(onDismiss: () -> Unit) {
    val listId = LocalForkListId.current
    val prefs = rememberFork().forkPrefs()
    val picked by prefs.listColor(listId).collectAsState()
    val current = ListPalette.indexFor(listId, LocalForkListTitle.current, picked)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.fork_list_color)) },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ListPalette.colors.forEachIndexed { index, c ->
                    val selected = index == current
                    val colorName = stringResource(ListPalette.names[index])
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(c, CircleShape)
                            .then(if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                            .clickable(role = Role.RadioButton) { prefs.setListColor(listId, index); onDismiss() }
                            .semantics {
                                this.selected = selected
                                contentDescription = colorName
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) } },
        dismissButton = {
            TextButton(onClick = { prefs.setListColor(listId, null); onDismiss() }) {
                Text(stringResource(R.string.fork_list_color_auto))
            }
        },
    )
}
