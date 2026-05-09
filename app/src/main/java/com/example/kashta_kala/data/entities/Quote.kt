package com.example.kashta_kala.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quotes")
data class Quote(
    @PrimaryKey(autoGenerate = true) val quoteId: Int = 0,
    val customerName: String,
    val itemName: String,
    val materialCost: Double,
    val laborCost: Double,
    val totalCost: Double,
    val timestamp: Long = System.currentTimeMillis()
)
