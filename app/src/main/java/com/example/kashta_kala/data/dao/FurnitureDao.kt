package com.example.kashta_kala.data.dao

import androidx.room.*
import com.example.kashta_kala.data.entities.FurnitureItem
import kotlinx.coroutines.flow.Flow

@Dao
interface FurnitureDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFurniture(item: FurnitureItem)

    @Query("SELECT * FROM furniture_catalog")
    fun getAllFurniture(): Flow<List<FurnitureItem>>

    @Query("SELECT * FROM furniture_catalog WHERE isFavorite = 1")
    fun getFavoriteFurniture(): Flow<List<FurnitureItem>>

    @Update
    suspend fun updateFurniture(item: FurnitureItem)

    @Delete
    suspend fun deleteFurniture(item: FurnitureItem)
}
