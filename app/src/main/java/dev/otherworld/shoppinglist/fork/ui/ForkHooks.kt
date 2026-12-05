package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.domain.guest.Byline
import dev.otherworld.shoppinglist.domain.model.ItemModel
import dev.otherworld.shoppinglist.domain.model.ShopAreaModel
import dev.otherworld.shoppinglist.fork.rememberFork
import dev.otherworld.shoppinglist.ui.theme.AppSwitch

/*
 * The few entry points the original screens call, one line each (marked "// fork" there).
 * Everything else of the fork look lives in this package.
 */

/** Stands in for the original ItemRow: a tile, and a tick that counts as a purchase with Undo. */
@Composable
internal fun ForkItemRow(
    item: ItemModel,
    area: ShopAreaModel?,
    showAreaName: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    compact: Boolean,
    handleModifier: Modifier,
    photoUrl: String?,
    onPhotoClick: () -> Unit,
    byline: Byline?,
) {
    val undo = rememberFork().checkUndo()
    ForkItemTile(
        item = item,
        area = area,
        showAreaName = showAreaName,
        enabled = enabled,
        onToggle = {
            undo.toggled(item)
            onToggle()
        },
        onClick = onClick,
        compact = compact,
        handleModifier = handleModifier,
        photoUrl = photoUrl,
        onPhotoClick = onPhotoClick,
        byline = byline,
    )
}

/** Whether ticked items leave the list (the fork's default), with a button at the bottom instead. */
@Composable
internal fun forkHidesChecked(): Boolean {
    val hide by rememberFork().forkPrefs().hideChecked.collectAsState()
    return hide
}

/**
 * Stands in for the original SectionHeader. The "Checked" heading is told apart by its labels;
 * with ticked items hidden it becomes the "3 done – show" button.
 */
@Composable
internal fun ForkSectionHeaderHook(
    name: String,
    color: Color?,
    count: Int,
    collapsed: Boolean,
    onToggle: (() -> Unit)?,
    collapseLabel: Int,
    expandLabel: Int,
) {
    val isChecked = collapseLabel == R.string.a11y_collapse_checked
    if (isChecked && onToggle != null && forkHidesChecked()) {
        ForkCheckedToggle(count = count, hidden = collapsed, onToggle = onToggle)
    } else {
        ForkSectionHeader(name, color, count, collapsed, onToggle, collapseLabel, expandLabel, iconEditable = !isChecked)
    }
}

/** The fork's switch in the Display sheet. */
@Composable
internal fun ForkDisplayOptions() {
    val prefs = rememberFork().forkPrefs()
    val hide by prefs.hideChecked.collectAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = hide, onValueChange = prefs::setHideChecked, role = Role.Switch)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.fork_hide_checked), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        AppSwitch(checked = hide, onCheckedChange = null)
    }
    Text(
        stringResource(R.string.fork_hide_checked_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}
