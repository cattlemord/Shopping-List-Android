package dev.otherworld.shoppinglist.fork

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.otherworld.shoppinglist.data.repo.ItemRepository
import dev.otherworld.shoppinglist.data.repo.ListRepository
import dev.otherworld.shoppinglist.data.repo.PendingChanges
import dev.otherworld.shoppinglist.fork.suggest.PurchaseHistory

/**
 * How the fork's composables reach the app's singletons without new parameters on the
 * original screens: fewer changes in upstream files, fewer merge conflicts.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ForkEntryPoint {
    fun forkPrefs(): ForkPrefs
    fun purchaseHistory(): PurchaseHistory
    fun itemRepository(): ItemRepository
    fun pendingChanges(): PendingChanges
    fun checkUndo(): CheckUndo
    fun housekeeping(): ForkHousekeeping
    fun listRepository(): ListRepository
}

fun forkEntryPoint(context: Context): ForkEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, ForkEntryPoint::class.java)

@Composable
fun rememberFork(): ForkEntryPoint {
    val context = LocalContext.current
    return remember(context) { forkEntryPoint(context) }
}
