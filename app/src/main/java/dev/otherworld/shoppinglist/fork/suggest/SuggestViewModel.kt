package dev.otherworld.shoppinglist.fork.suggest

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.otherworld.shoppinglist.data.repo.ItemRepository
import dev.otherworld.shoppinglist.domain.text.SmartInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * Suggestions for the add card. Sits on the same navigation entry as the list's own
 * ItemsViewModel and reads the list id from the same arguments, so the original view model
 * needs no change for this.
 */
@HiltViewModel
class SuggestViewModel @Inject constructor(
    items: ItemRepository,
    history: PurchaseHistory,
    private val smartInput: SmartInput,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val listId: Long = savedStateHandle.get<Long>("listId") ?: 0L
    private val query = MutableStateFlow("")

    val suggestions: StateFlow<List<Suggestion>> = combine(
        query,
        items.observeItems(listId),
        items.observeAreas(listId),
        history.observe(),
    ) { typed, listItems, areas, purchases ->
        val key = smartInput.searchKey(typed)
        if (key.isEmpty()) return@combine emptyList<Suggestion>()
        val open = listItems.filterNot { it.checked }.map { PurchaseHistory.keyOf(it.name) }.toSet()
        Suggestions.forQuery(
            query = key,
            history = purchases,
            areas = areas,
            openNames = open,
            areaFor = { name -> smartInput.detectArea(name, areas)?.let { id -> areas.firstOrNull { it.id == id } } },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setQuery(text: String) {
        query.value = text
    }

    /** What to add for a picked suggestion: an amount typed before the name stays ("2 mi" → "2 Milch"). */
    fun lineFor(typed: String, suggestion: Suggestion): String {
        val quantity = smartInput.parseIngredient(typed).quantity
        return if (quantity.isNullOrBlank() || smartInput.searchKey(typed).isEmpty()) suggestion.name else "$quantity ${suggestion.name}"
    }
}
