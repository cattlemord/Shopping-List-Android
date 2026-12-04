package dev.otherworld.shoppinglist.fork

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.otherworld.shoppinglist.data.prefs.DisplayPrefs
import dev.otherworld.shoppinglist.domain.sort.CollapsedAreas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The fork's own settings, on this phone only. Kept apart from the original's DisplayPrefs so
 * upstream changes there never clash with ours.
 */
@Singleton
class ForkPrefs @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // On until turned off: ticked items leave the list, with a button at the bottom to show them.
    private val _hideChecked = MutableStateFlow(prefs.getBoolean(KEY_HIDE_CHECKED, true))
    val hideChecked: StateFlow<Boolean> = _hideChecked.asStateFlow()

    private val colorFlows = mutableMapOf<Long, MutableStateFlow<Int?>>()

    /**
     * The list's folded sections as the original screen reads them, with ticked items folded
     * away by default while [hideChecked] is on. The original toggle still flips the stored
     * "checked" key, so "show" sticks per list just as folding does.
     */
    fun collapsedAreas(display: DisplayPrefs, listId: Long): Flow<Set<String>> =
        combine(display.collapsedAreas(listId), hideChecked) { stored, hide -> effectiveCollapsed(stored, hide) }

    fun setHideChecked(hide: Boolean) {
        _hideChecked.value = hide
        prefs.edit().putBoolean(KEY_HIDE_CHECKED, hide).apply()
    }

    /** The colour picked for [listId] (an index into [dev.otherworld.shoppinglist.fork.theme.ListPalette]), or null for the automatic one. */
    fun listColor(listId: Long): StateFlow<Int?> = colorFlow(listId).asStateFlow()

    fun setListColor(listId: Long, index: Int?) {
        colorFlow(listId).value = index
        prefs.edit().apply {
            if (index == null) remove(colorKey(listId)) else putInt(colorKey(listId), index)
        }.apply()
    }

    @Synchronized
    private fun colorFlow(listId: Long): MutableStateFlow<Int?> =
        colorFlows.getOrPut(listId) {
            MutableStateFlow(if (prefs.contains(colorKey(listId))) prefs.getInt(colorKey(listId), 0) else null)
        }

    private fun colorKey(listId: Long) = "list_color.$listId"

    companion object {
        /** Hiding ticked items inverts the meaning of the stored "checked" key: present = shown. */
        fun effectiveCollapsed(stored: Set<String>, hideChecked: Boolean): Set<String> = when {
            !hideChecked -> stored
            CollapsedAreas.CHECKED_KEY in stored -> stored - CollapsedAreas.CHECKED_KEY
            else -> stored + CollapsedAreas.CHECKED_KEY
        }

        private const val PREFS_NAME = "fork_prefs"
        private const val KEY_HIDE_CHECKED = "hide_checked"
    }
}
