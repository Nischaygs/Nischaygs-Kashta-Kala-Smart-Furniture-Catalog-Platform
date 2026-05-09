package com.example.kashta_kala.data.dao

import androidx.room.*
import com.example.kashta_kala.data.entities.Portfolio
import kotlinx.coroutines.flow.Flow

@Dao
interface PortfolioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolio(portfolio: Portfolio)

    @Query("SELECT * FROM portfolio")
    fun getAllPortfolioItems(): Flow<List<Portfolio>>

    @Delete
    suspend fun deletePortfolio(portfolio: Portfolio)
}
