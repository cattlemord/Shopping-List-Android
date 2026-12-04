package dev.otherworld.shoppinglist.fork

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.otherworld.shoppinglist.R
import dev.otherworld.shoppinglist.data.repo.ItemRepository
import dev.otherworld.shoppinglist.data.repo.PendingChanges
import dev.otherworld.shoppinglist.domain.model.ItemModel
import dev.otherworld.shoppinglist.fork.suggest.PurchaseHistory
import dev.otherworld.shoppinglist.fork.theme.LocalForkListId
import dev.otherworld.shoppinglist.fork.theme.LocalForkPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/** An item just ticked, for the "Undo" toast. */
data class CheckedOffer(val id: Long, val item: ItemModel)

/**
 * After an item is ticked: counts it in the purchase history and offers to take the tick back
 * for a few seconds. The tick itself goes out at once, as in the original; Undo unticks it.
 */
@Singleton
class CheckUndo @Inject constructor(
    private val items: ItemRepository,
    private val pending: PendingChanges,
    private val history: PurchaseHistory,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val ids = AtomicLong()
    private val _offer = MutableStateFlow<CheckedOffer?>(null)
    val offer: StateFlow<CheckedOffer?> = _offer.asStateFlow()

    /** Call just before the original toggle; [item] is the row as it was (unticked when ticking). */
    fun toggled(item: ItemModel) {
        if (item.checked) {
            // Unticked by hand: the toast for it, if any, has nothing left to undo.
            _offer.update { if (it?.item?.id == item.id) null else it }
            return
        }
        _offer.value = CheckedOffer(ids.incrementAndGet(), item)
        scope.launch { history.bought(item.name) }
    }

    fun undo(offer: CheckedOffer) {
        dismiss(offer)
        scope.launch {
            pending.flush(offer.item.listId)
            items.check(offer.item, false)
            history.unbought(offer.item.name)
        }
    }

    fun dismiss(offer: CheckedOffer) {
        _offer.update { if (it?.id == offer.id) null else it }
    }
}

/** The dark toast at the bottom: "Milk done  ·  Undo", gone after four seconds. */
@Composable
fun ForkCheckUndoHost(modifier: Modifier = Modifier) {
    val undo = rememberFork().checkUndo()
    val offer by undo.offer.collectAsState()
    val listId = LocalForkListId.current
    // Leaving the list ends the offer: the tick is already sent.
    DisposableEffect(undo) { onDispose { undo.offer.value?.let(undo::dismiss) } }
    val current = offer?.takeIf { it.item.listId == listId } ?: return
    LaunchedEffect(current.id) {
        delay(4_000)
        undo.dismiss(current)
    }
    val palette = LocalForkPalette.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .shadow(10.dp, shape)
            .background(palette.toast, shape)
            .padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.fork_item_done, current.item.name),
            color = palette.onToast,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.padding(4.dp))
        TextButton(onClick = { undo.undo(current) }) {
            Text(
                stringResource(R.string.action_undo),
                color = palette.toastAction,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
