package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_kundlis")
data class SavedKundliEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val day: Int,
    val month: Int,
    val year: Int,
    val hour: Int,
    val minute: Int,
    val cityNameHindi: String,
    val cityNameEnglish: String,
    val stateOrArea: String = "",
    val countryHindi: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double,
    val lagnaRashiIndex: Int,
    val lagnaDegree: Float,
    val moonRashiIndex: Int,
    val moonNakshatra: String,
    val manglikLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    fun toWorldCity(): WorldCity = WorldCity(
        nameHindi = cityNameHindi,
        nameEnglish = cityNameEnglish,
        countryHindi = countryHindi,
        stateOrArea = stateOrArea,
        latitude = latitude,
        longitude = longitude,
        utcOffsetHours = utcOffsetHours,
        region = if (countryHindi.contains("भारत")) CityRegion.INDIA else CityRegion.ALL,
    )

    fun toComputedChart(): CustomKundliChart = KundliMakerEngine.computeApproxChart(
        personName = personName,
        day = day,
        month = month,
        year = year,
        hour = hour,
        minute = minute,
        city = toWorldCity(),
    )

    fun formattedDate(): String = String.format("%02d/%02d/%04d", day, month, year)
    fun formattedTime(): String = String.format("%02d:%02d", hour, minute)
}

@Dao
interface SavedKundliDao {
    @Query("SELECT * FROM saved_kundlis ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<SavedKundliEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedKundliEntity): Long

    @Delete
    suspend fun delete(entity: SavedKundliEntity)

    @Query("DELETE FROM saved_kundlis WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [SavedKundliEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MahadevJyotishDatabase : RoomDatabase() {
    abstract fun savedKundliDao(): SavedKundliDao

    companion object {
        @Volatile
        private var INSTANCE: MahadevJyotishDatabase? = null

        fun getInstance(context: Context): MahadevJyotishDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MahadevJyotishDatabase::class.java,
                    "mahadev_jyotish_kender.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class SavedKundliRepository(private val dao: SavedKundliDao) {
    val allSavedKundlis: Flow<List<SavedKundliEntity>> = dao.observeAll()

    suspend fun saveKundli(entity: SavedKundliEntity): Long = dao.insert(entity)

    suspend fun deleteKundliById(id: Long) = dao.deleteById(id)
}
