package com.example.kashta_kala.data.repository

import com.example.kashta_kala.data.dao.FurnitureDao
import com.example.kashta_kala.data.dao.PortfolioDao
import com.example.kashta_kala.data.dao.QuoteDao
import com.example.kashta_kala.data.dao.UserDao
import com.example.kashta_kala.data.entities.FurnitureItem
import com.example.kashta_kala.data.entities.Portfolio
import com.example.kashta_kala.data.entities.Quote
import com.example.kashta_kala.data.entities.User
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val userDao: UserDao,
    private val quoteDao: QuoteDao,
    private val portfolioDao: PortfolioDao,
    private val furnitureDao: FurnitureDao
) {
    // User functions
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    suspend fun getUserByEmail(email: String) = userDao.getUserByEmail(email)
    fun getUserById(userId: Int): Flow<User?> = userDao.getUserById(userId)

    // Quote functions
    val allQuotes: Flow<List<Quote>> = quoteDao.getAllQuotes()
    suspend fun insertQuote(quote: Quote) = quoteDao.insertQuote(quote)
    suspend fun deleteQuote(quote: Quote) = quoteDao.deleteQuote(quote)

    // Portfolio functions
    val allPortfolioItems: Flow<List<Portfolio>> = portfolioDao.getAllPortfolioItems()
    suspend fun insertPortfolio(portfolio: Portfolio) = portfolioDao.insertPortfolio(portfolio)
    suspend fun deletePortfolio(portfolio: Portfolio) = portfolioDao.deletePortfolio(portfolio)

    // Furniture Catalog functions
    val allFurniture: Flow<List<FurnitureItem>> = furnitureDao.getAllFurniture()
    val favoriteFurniture: Flow<List<FurnitureItem>> = furnitureDao.getFavoriteFurniture()
    suspend fun insertFurniture(item: FurnitureItem) = furnitureDao.insertFurniture(item)
    suspend fun updateFurniture(item: FurnitureItem) = furnitureDao.updateFurniture(item)
}
