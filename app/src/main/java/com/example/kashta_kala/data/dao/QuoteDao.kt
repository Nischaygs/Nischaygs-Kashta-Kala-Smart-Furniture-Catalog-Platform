package com.example.kashta_kala.data.dao

import androidx.room.*
import com.example.kashta_kala.data.entities.Quote
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: Quote)

    @Query("SELECT * FROM quotes ORDER BY timestamp DESC")
    fun getAllQuotes(): Flow<List<Quote>>

    @Delete
    suspend fun deleteQuote(quote: Quote)
}
