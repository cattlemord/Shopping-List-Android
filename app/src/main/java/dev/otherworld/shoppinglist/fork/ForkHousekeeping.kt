package dev.otherworld.shoppinglist.fork

import dev.otherworld.shoppinglist.data.auth.Account
import dev.otherworld.shoppinglist.data.auth.CredentialStore
import dev.otherworld.shoppinglist.data.repo.ListRepository
import dev.otherworld.shoppinglist.fork.suggest.PurchaseHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the fork's own data in step with the original's, without hooks in its code:
 * - signing out, or in with another account, forgets the purchase history, list colours and
 *   pictogram choices, as the original forgets its own per-account data;
 * - a list made offline keeps its picked colour when it gets its server id.
 * Started once from the fork theme.
 */
@Singleton
class ForkHousekeeping @Inject constructor(
    private val credentials: CredentialStore,
    private val lists: ListRepository,
    private val prefs: ForkPrefs,
    private val history: PurchaseHistory,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val started = AtomicBoolean(false)
    private val _titles = MutableStateFlow<Map<Long, String>>(emptyMap())

    /** Every list's title by id, known from app start, for the lists' automatic colours. */
    val titles: StateFlow<Map<Long, String>> = _titles.asStateFlow()

    fun start() {
        if (!started.compareAndSet(false, true)) return
        credentials.accountFlow.onEach(::onAccount).launchIn(scope)
        lists.observeLists().onEach { current -> followRemappedLists(current.map { it.id to it.title }) }.launchIn(scope)
    }

    private fun onAccount(account: Account?) {
        val now = account?.let(::fingerprint)
        val before = prefs.accountFingerprint
        if (before != null && before != now) {
            prefs.clearAccountData()
            scope.launch { history.clear() }
        }
        prefs.accountFingerprint = now
    }

    /** A picked colour on a temporary id whose list is gone moves to the new list of the same title. */
    private var lastTitles: Map<Long, String> = emptyMap()

    @Synchronized
    private fun followRemappedLists(current: List<Pair<Long, String>>) {
        val ids = current.map { it.first }.toSet()
        prefs.listsWithColor().filter { it < 0 && it !in ids }.forEach { oldId ->
            val title = lastTitles[oldId] ?: return@forEach
            val candidates = current.filter { (id, t) -> id > 0 && t == title && prefs.listColor(id).value == null }
            candidates.singleOrNull()?.let { (newId, _) -> prefs.moveListColor(oldId, newId) }
        }
        lastTitles = current.toMap()
        _titles.value = lastTitles
    }

    companion object {
        fun fingerprint(account: Account): String =
            MessageDigest.getInstance("SHA-256")
                .digest("${account.server.trimEnd('/')}\n${account.loginName}".toByteArray())
                .joinToString("") { "%02x".format(it) }
    }
}
