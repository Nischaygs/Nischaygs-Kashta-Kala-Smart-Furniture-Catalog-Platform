package com.example.kashta_kala.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio")
data class Portfolio(
    @PrimaryKey(autoGenerate = true) val imageId: Int = 0,
    val imagePath: String,
    val description: String
)
