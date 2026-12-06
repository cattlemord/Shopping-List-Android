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

    // Pictograms picked by hand for areas, by folded area name; "none" keeps the plain dot.
    private val _areaIcons = MutableStateFlow(
        prefs.all.mapNotNull { (key, value) ->
            if (key.startsWith(AREA_ICON_PREFIX) && value is String) key.removePrefix(AREA_ICON_PREFIX) to value else null
        }.toMap(),
    )
    val areaIcons: StateFlow<Map<String, String>> = _areaIcons.asStateFlow()

    /** [iconId] null goes back to the pictogram the name suggests. */
    @Synchronized
    fun setAreaIcon(areaKey: String, iconId: String?) {
        _areaIcons.value = if (iconId == null) _areaIcons.value - areaKey else _areaIcons.value + (areaKey to iconId)
        prefs.edit().apply {
            if (iconId == null) remove(AREA_ICON_PREFIX + areaKey) else putString(AREA_ICON_PREFIX + areaKey, iconId)
        }.apply()
    }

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

    private fun colorKey(listId: Long) = "$COLOR_PREFIX$listId"

    /** List ids that have a picked colour, for following a list to its server id. */
    @Synchronized
    fun listsWithColor(): Set<Long> =
        prefs.all.keys.mapNotNull { it.removePrefix(COLOR_PREFIX).takeIf { _ -> it.startsWith(COLOR_PREFIX) }?.toLongOrNull() }.toSet()

    /** Moves a picked colour from a list's temporary (offline) id to its server id. */
    @Synchronized
    fun moveListColor(oldId: Long, newId: Long) {
        val picked = listColor(oldId).value ?: return
        setListColor(newId, picked)
        setListColor(oldId, null)
    }

    /** A fingerprint of the signed-in account (no name or password stored), null for none. */
    var accountFingerprint: String?
        get() = prefs.getString(KEY_ACCOUNT, null)
        set(value) {
            prefs.edit().apply { if (value == null) remove(KEY_ACCOUNT) else putString(KEY_ACCOUNT, value) }.apply()
        }

    /** Forgets everything tied to an account: list colours and pictogram choices. */
    @Synchronized
    fun clearAccountData() {
        prefs.edit().apply {
            prefs.all.keys.filter { it.startsWith(COLOR_PREFIX) || it.startsWith(AREA_ICON_PREFIX) }.forEach { remove(it) }
        }.apply()
        colorFlows.values.forEach { it.value = null }
        _areaIcons.value = emptyMap()
    }

    companion object {
        /** Hiding ticked items inverts the meaning of the stored "checked" key: present = shown. */
        fun effectiveCollapsed(stored: Set<String>, hideChecked: Boolean): Set<String> = when {
            !hideChecked -> stored
            CollapsedAreas.CHECKED_KEY in stored -> stored - CollapsedAreas.CHECKED_KEY
            else -> stored + CollapsedAreas.CHECKED_KEY
        }

        private const val PREFS_NAME = "fork_prefs"
        private const val KEY_HIDE_CHECKED = "hide_checked"
        private const val AREA_ICON_PREFIX = "area_icon."
        private const val COLOR_PREFIX = "list_color."
        private const val KEY_ACCOUNT = "account_fingerprint"
    }
}
