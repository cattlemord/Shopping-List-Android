package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.domain.guest.Byline
import dev.otherworld.shoppinglist.domain.model.ItemModel
import dev.otherworld.shoppinglist.domain.model.ShopAreaModel
import dev.otherworld.shoppinglist.fork.theme.LocalForkPalette
import dev.otherworld.shoppinglist.fork.theme.LocalListColor
import dev.otherworld.shoppinglist.fork.theme.listInk
import dev.otherworld.shoppinglist.ui.common.parseHexColor
import dev.otherworld.shoppinglist.ui.items.PhotoThumb
import dev.otherworld.shoppinglist.ui.theme.LocalDarkTheme

/**
 * One item as a rounded tile: a round tick in the list's colour, the name big and bold, and the
 * amount as a coloured label. Tapping the tile edits it, as in the original row; the circle ticks.
 */
@Composable
internal fun ForkItemTile(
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
    val palette = LocalForkPalette.current
    val accent = LocalListColor.current
    val ink = listInk()
    val checked = item.checked
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 4.dp)
            .then(
                if (checked) {
                    Modifier
                } else {
                    Modifier.shadow(2.dp, shape, ambientColor = palette.shadow.copy(alpha = 0.25f), spotColor = palette.shadow.copy(alpha = 0.25f))
                },
            )
            .clip(shape)
            .background(if (checked) palette.tileDone else palette.tile)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = if (compact) 48.dp else 58.dp)
            .padding(start = 4.dp, end = 12.dp, top = if (compact) 0.dp else 4.dp, bottom = if (compact) 0.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // A full 48dp touch target around the 26dp circle.
        Box(
            Modifier
                .size(if (compact) 44.dp else 48.dp)
                .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
                .semantics { contentDescription = item.name },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(26.dp)
                    .then(
                        if (checked) Modifier.background(accent, CircleShape) else Modifier.border(2.5.dp, ink, CircleShape),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (checked) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        if (photoUrl != null) {
            PhotoThumb(photoUrl, if (compact) 30.dp else 36.dp, onClick = onPhotoClick)
            Spacer(Modifier.width(10.dp))
        } else {
            Spacer(Modifier.width(4.dp))
        }
        Column(Modifier.weight(1f).then(handleModifier).padding(vertical = 6.dp)) {
            Text(
                item.name,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = if (compact) 16.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = if (checked) TextDecoration.LineThrough else null,
                color = if (checked) palette.textMuted else palette.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            byline?.let { ForkByline(it) }
        }
        val quantity = item.quantity?.trim().orEmpty()
        if (quantity.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
            Text(
                quantity,
                style = MaterialTheme.typography.labelLarge,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (checked) palette.textMuted else ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .widthIn(max = 120.dp)
                    .background(
                        if (checked) palette.chip else accent.copy(alpha = if (LocalDarkTheme.current) 0.28f else 0.10f),
                        RoundedCornerShape(50),
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        if (showAreaName) {
            Spacer(Modifier.width(10.dp))
            ForkAreaTag(area, if (checked) palette.tileDone else palette.tile)
        }
    }
}

@Composable
private fun ForkByline(byline: Byline) {
    val palette = LocalForkPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            byline.name,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (byline.guest) {
            Spacer(Modifier.width(4.dp))
            Text(
                stringResource(R.string.item_by_guest),
                style = MaterialTheme.typography.labelSmall,
                color = palette.text,
                maxLines = 1,
                modifier = Modifier
                    .background(palette.chip, RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

/** The area's dot and name, for lists sorted A to Z or without headings. */
@Composable
private fun ForkAreaTag(area: ShopAreaModel?, background: Color) {
    val palette = LocalForkPalette.current
    val color = parseHexColor(area?.color) ?: palette.textMuted
    val name = area?.name ?: stringResource(R.string.section_other)
    Row(verticalAlignment = Alignment.CenterVertically) {
        AreaGlyph(area?.name, color, 16.dp, background)
        Spacer(Modifier.width(5.dp))
        Text(
            name,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 96.dp),
        )
    }
}
