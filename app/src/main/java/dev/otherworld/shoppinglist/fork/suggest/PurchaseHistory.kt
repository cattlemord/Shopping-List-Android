package dev.otherworld.shoppinglist.fork.suggest

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.otherworld.shoppinglist.domain.text.fold
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** How often something was ticked off as bought, on this phone. */
@Entity(tableName = "purchases")
data class PurchaseEntity(
    /** The name folded (lower case, no accents), so "Milch" and "milch" count together. */
    @PrimaryKey val nameKey: String,
    /** The name as last written, for showing. */
    val name: String,
    val count: Int,
    val lastBoughtAt: Long,
)

@Dao
interface PurchaseDao {
    @Query("SELECT * FROM purchases ORDER BY count DESC, lastBoughtAt DESC LIMIT 1000")
    fun observeTop(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE nameKey = :key")
    suspend fun get(key: String): PurchaseEntity?

    @Upsert
    suspend fun upsert(entity: PurchaseEntity)

    @Query("DELETE FROM purchases WHERE nameKey = :key")
    suspend fun delete(key: String)

    @Query("DELETE FROM purchases")
    suspend fun clear()
}

/**
 * The fork's own database, apart from the original AppDatabase: upstream can add tables and
 * migrations there without our schema getting in the way, and the other way round.
 */
@Database(entities = [PurchaseEntity::class], version = 1, exportSchema = false)
abstract class ForkDatabase : RoomDatabase() {
    abstract fun purchaseDao(): PurchaseDao
}

@Module
@InstallIn(SingletonComponent::class)
object ForkDatabaseModule {
    @Provides
    @Singleton
    fun provideForkDatabase(@ApplicationContext context: Context): ForkDatabase =
        Room.databaseBuilder(context, ForkDatabase::class.java, "fork.db")
            // Only a cache of habits: if a future version can't migrate it, starting over is fine.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePurchaseDao(db: ForkDatabase): PurchaseDao = db.purchaseDao()
}

/** One remembered purchase, for the suggestions. */
data class Purchase(val name: String, val count: Int)

@Singleton
class PurchaseHistory @Inject constructor(private val dao: PurchaseDao) {

    fun observe(): Flow<List<Purchase>> = dao.observeTop().map { rows -> rows.map { Purchase(it.name, it.count) } }

    /** Counts [name] as bought once more. */
    suspend fun bought(name: String) {
        val key = keyOf(name)
        if (key.isEmpty()) return
        val old = dao.get(key)
        dao.upsert(PurchaseEntity(key, name.trim(), (old?.count ?: 0) + 1, System.currentTimeMillis()))
    }

    /** Takes back one [bought], after Undo. */
    suspend fun unbought(name: String) {
        val key = keyOf(name)
        val old = dao.get(key) ?: return
        if (old.count <= 1) dao.delete(key) else dao.upsert(old.copy(count = old.count - 1))
    }

    suspend fun clear() = dao.clear()

    companion object {
        fun keyOf(name: String): String = fold(name).trim().replace(Regex("\\s+"), " ")
    }
}
