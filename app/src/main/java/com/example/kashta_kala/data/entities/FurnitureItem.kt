package com.example.kashta_kala.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "furniture_catalog")
data class FurnitureItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val imageUrl: String,
    val description: String = "",
    val isFavorite: Boolean = false
)
