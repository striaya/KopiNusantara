package com.lks.kopinusantara.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── ENTITY ────────────────────────────────────────────────────────────────────

@Entity(tableName = "cart")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productId: Int,
    val name: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String
)

// ── DAO ───────────────────────────────────────────────────────────────────────

@Dao
interface CartDao {

    @Query("SELECT * FROM cart ORDER BY id ASC")
    fun getAllCart(): Flow<List<CartEntity>>

    @Query("SELECT * FROM cart WHERE productId = :productId LIMIT 1")
    suspend fun getCartItemByProductId(productId: Int): CartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: CartEntity)

    @Update
    suspend fun update(item: CartEntity)

    @Delete
    suspend fun delete(item: CartEntity)

    @Query("DELETE FROM cart WHERE productId = :productId")
    suspend fun deleteByProductId(productId: Int)

    @Query("DELETE FROM cart")
    suspend fun clearCart()
}

// ── DATABASE ──────────────────────────────────────────────────────────────────

@Database(entities = [CartEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kopi_nusantara_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
