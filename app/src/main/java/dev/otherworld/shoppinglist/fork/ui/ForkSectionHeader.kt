package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import dev.otherworld.shoppinglist.fork.rememberFork
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.fork.theme.LocalForkPalette

/** An area's heading: a coloured dot and its name in small capitals. Tapping folds the area. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ForkSectionHeader(
    name: String,
    color: Color?,
    count: Int,
    collapsed: Boolean,
    onToggle: (() -> Unit)?,
    collapseLabel: Int,
    expandLabel: Int,
    /** Whether a long press may pick the area's pictogram (not for the "Checked" heading). */
    iconEditable: Boolean = true,
) {
    val palette = LocalForkPalette.current
    var pickIcon by remember { mutableStateOf(false) }
    val pickLabel = stringResource(R.string.fork_area_icon_pick)
    Row(
        Modifier
            .fillMaxWidth()
            // Opaque, so the pinned copy can sit over the tiles scrolling under it.
            .background(MaterialTheme.colorScheme.background)
            .heightIn(min = 44.dp)
            .combinedClickable(
                enabled = onToggle != null || iconEditable,
                onClickLabel = if (onToggle != null) stringResource(if (collapsed) expandLabel else collapseLabel) else null,
                onLongClickLabel = if (iconEditable) pickLabel else null,
                onLongClick = if (iconEditable) ({ pickIcon = true }) else null,
                onClick = { onToggle?.invoke() },
            )
            .padding(start = 4.dp, end = 6.dp, top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AreaGlyph(name, color ?: palette.textMuted, 26.dp, MaterialTheme.colorScheme.background)
        Spacer(Modifier.width(8.dp))
        Text(
            name.uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            color = palette.textMuted,
            style = MaterialTheme.typography.labelMedium,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            count.toString(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textMuted.copy(alpha = 0.6f),
            style = MaterialTheme.typography.labelMedium,
        )
        if (onToggle != null && collapsed) {
            Spacer(Modifier.width(2.dp))
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
    if (pickIcon) AreaIconDialog(name, color ?: palette.textMuted, onDismiss = { pickIcon = false })
}

/** Picks the pictogram for an area, by its name; kept on this phone. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AreaIconDialog(name: String, color: Color, onDismiss: () -> Unit) {
    val prefs = rememberFork().forkPrefs()
    val key = areaKey(name)
    // Opaque, so the pictograms' cut-outs match what's behind them.
    val chipBg = lerp(MaterialTheme.colorScheme.surfaceContainerHigh, color, 0.12f)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(name) },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AreaIcon.entries.forEach { icon ->
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(chipBg)
                            .clickable(role = Role.Button) { prefs.setAreaIcon(key, icon.id); onDismiss() },
                        contentAlignment = Alignment.Center,
                    ) {
                        AreaPictogram(icon, color, 34.dp, chipBg)
                    }
                }
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(chipBg)
                        .clickable(role = Role.Button) { prefs.setAreaIcon(key, AreaIcon.NONE); onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(14.dp).background(color, CircleShape))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
        dismissButton = {
            TextButton(onClick = { prefs.setAreaIcon(key, null); onDismiss() }) {
                Text(stringResource(R.string.fork_list_color_auto))
            }
        },
    )
}

/**
 * Stands in for the "Checked" heading when ticked items are hidden: one quiet button at the
 * bottom of the list, "3 done – show", or "Hide done" while they're shown below it.
 */
@Composable
internal fun ForkCheckedToggle(count: Int, hidden: Boolean, onToggle: () -> Unit) {
    val palette = LocalForkPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .height(40.dp)
                .background(palette.pill, RoundedCornerShape(50))
                .clickable(onClick = onToggle)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (hidden) {
                    pluralStringResource(R.plurals.fork_checked_show, count, count)
                } else {
                    stringResource(R.string.fork_checked_hide)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.pillText,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
