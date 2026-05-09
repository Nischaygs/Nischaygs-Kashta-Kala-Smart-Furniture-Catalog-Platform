package com.example.kashta_kala.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kashta_kala.data.dao.FurnitureDao
import com.example.kashta_kala.data.dao.PortfolioDao
import com.example.kashta_kala.data.dao.QuoteDao
import com.example.kashta_kala.data.dao.UserDao
import com.example.kashta_kala.data.entities.FurnitureItem
import com.example.kashta_kala.data.entities.Portfolio
import com.example.kashta_kala.data.entities.Quote
import com.example.kashta_kala.data.entities.User

@Database(entities = [User::class, Quote::class, Portfolio::class, FurnitureItem::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun quoteDao(): QuoteDao
    abstract fun portfolioDao(): PortfolioDao
    abstract fun furnitureDao(): FurnitureDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kashta_kala_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
