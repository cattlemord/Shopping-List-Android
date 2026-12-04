package dev.otherworld.shoppinglist.fork.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.domain.text.SmartInput
import dev.otherworld.shoppinglist.fork.suggest.Suggestion
import dev.otherworld.shoppinglist.fork.suggest.SuggestViewModel
import dev.otherworld.shoppinglist.fork.theme.LocalForkPalette
import dev.otherworld.shoppinglist.fork.theme.LocalListColor
import dev.otherworld.shoppinglist.ui.common.parseHexColor
import dev.otherworld.shoppinglist.ui.items.pastedText

/**
 * The add box as a floating card on the header's lower edge, with suggestions under it while
 * typing. Keeps the original's behaviour: what's typed also searches the list, and a pasted
 * multi-line text adds one item per line.
 */
@Composable
internal fun ForkAddCard(text: String, onTextChange: (String) -> Unit, onAdd: (String) -> Unit) {
    val suggest: SuggestViewModel = hiltViewModel()
    LaunchedEffect(text) { suggest.setQuery(text) }
    val suggestions by suggest.suggestions.collectAsStateWithLifecycle()
    val palette = LocalForkPalette.current
    val accent = LocalListColor.current
    val canAdd = text.isNotBlank()
    val submit = {
        if (canAdd) {
            onAdd(text)
            onTextChange("")
        }
    }
    val cardShape = RoundedCornerShape(20.dp)

    Column(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, bottom = 6.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .shadow(8.dp, cardShape, ambientColor = palette.shadow.copy(alpha = 0.3f), spotColor = palette.shadow.copy(alpha = 0.3f))
                .clip(cardShape)
                .background(palette.tile)
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = text,
                onValueChange = { new ->
                    // As in the original add row: a multi-line paste is a whole list, added at once.
                    if (new.contains('\n')) {
                        val pasted = pastedText(text, new)
                        val lines = SmartInput.splitLines(pasted)
                        if (lines.size > 1) {
                            onAdd(pasted)
                            onTextChange("")
                        } else {
                            onTextChange(SmartInput.splitLines(new).firstOrNull().orEmpty())
                        }
                    } else {
                        onTextChange(new)
                    }
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
                ),
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                decorationBox = { inner ->
                    if (text.isEmpty()) {
                        Text(
                            stringResource(R.string.fork_add_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                },
            )
            if (text.isNotEmpty()) {
                IconButton(onClick = { onTextChange("") }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_input), tint = palette.textMuted)
                }
            }
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (canAdd) accent else accent.copy(alpha = 0.45f))
                    .clickable(enabled = canAdd, role = Role.Button, onClick = submit),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_item), tint = Color.White)
            }
        }

        if (suggestions.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            val listShape = RoundedCornerShape(18.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, listShape, ambientColor = palette.shadow.copy(alpha = 0.3f), spotColor = palette.shadow.copy(alpha = 0.3f))
                    .clip(listShape)
                    .background(palette.tile)
                    .padding(6.dp),
            ) {
                suggestions.forEach { s ->
                    SuggestionRow(s) {
                        onAdd(suggest.lineFor(text, s))
                        onTextChange("")
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(s: Suggestion, onPick: () -> Unit) {
    val palette = LocalForkPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onPick, role = Role.Button)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(parseHexColor(s.area?.color) ?: palette.textMuted, CircleShape))
        Spacer(Modifier.width(12.dp))
        Text(
            s.name,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        val origin = if (s.boughtCount > 0) {
            pluralStringResource(R.plurals.fork_bought_times, s.boughtCount, s.boughtCount)
        } else {
            s.area?.name
        }
        if (origin != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                origin,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .background(palette.chip, RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
    }
}
