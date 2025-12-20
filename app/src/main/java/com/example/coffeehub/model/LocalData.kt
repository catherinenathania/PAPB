package com.example.coffeehub.model

import android.content.Context
import androidx.room.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow

// 1. ENTITY: Tabel Struk Belanja
@Entity(tableName = "receipts")
data class ReceiptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val shopName: String,
    val totalPrice: Int,
    val date: Long,
    val itemsJson: String // Item disimpan sebagai JSON string
)

// 2. CONVERTER: Mengubah List ke String JSON dan sebaliknya
class Converters {
    @TypeConverter
    fun fromString(value: String): List<CartItem> {
        val listType = object : TypeToken<List<CartItem>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromList(list: List<CartItem>): String {
        return Gson().toJson(list)
    }
}

// 3. DAO: Interface akses database
@Dao
interface ReceiptDao {
    @Query("SELECT * FROM receipts ORDER BY date DESC")
    fun getAllReceipts(): Flow<List<ReceiptEntity>>

    @Insert
    suspend fun insertReceipt(receipt: ReceiptEntity)
}

// 4. DATABASE: Konfigurasi utama Room
@Database(entities = [ReceiptEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun receiptDao(): ReceiptDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "coffee_hub_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}