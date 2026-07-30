package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Database
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_machines")
data class MachineEntity(
    @PrimaryKey val id: String,
    val title: String,
    val categoryName: String,
    val brand: String,
    val model: String,
    val year: Int,
    val workingHours: Int,
    val listingType: String,
    val dailyRate: Double,
    val salePrice: Double,
    val currency: String,
    val countryCode: String,
    val city: String,
    val isAvailable: Boolean,
    val ownerName: String,
    val isFavorite: Boolean = false
)

@Dao
interface MachineDao {
    @Query("SELECT * FROM cached_machines ORDER BY id DESC")
    fun getAllCachedMachines(): Flow<List<MachineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMachines(machines: List<MachineEntity>)

    @Query("UPDATE cached_machines SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavorite(id: String, isFav: Boolean)

    @Query("DELETE FROM cached_machines")
    suspend fun clearAll()
}

@Database(entities = [MachineEntity::class], version = 1, exportSchema = false)
abstract class RoadRentDatabase : RoomDatabase() {
    abstract fun machineDao(): MachineDao
}
