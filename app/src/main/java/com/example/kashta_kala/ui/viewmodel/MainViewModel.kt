package com.example.kashta_kala.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kashta_kala.R
import com.example.kashta_kala.data.AppDatabase
import com.example.kashta_kala.data.entities.*
import com.example.kashta_kala.data.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FurnitureDesign(
    val id: Int,
    val name: String,
    val category: String,
    val imageUrls: List<Any>,
    val isFavorite: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository
    val allQuotes: Flow<List<Quote>>
    val allPortfolioItems: Flow<List<Portfolio>>
    
    val catalogItems: StateFlow<List<FurnitureItem>>
    val favoriteFurniture: StateFlow<List<FurnitureItem>>

    // Global Price Settings (Live State)
    private val _sofaPrice = MutableStateFlow(20000.0)
    val sofaPrice: StateFlow<Double> = _sofaPrice.asStateFlow()
    
    private val _bedPrice = MutableStateFlow(25000.0)
    val bedPrice: StateFlow<Double> = _bedPrice.asStateFlow()
    
    private val _tablePrice = MutableStateFlow(10000.0)
    val tablePrice: StateFlow<Double> = _tablePrice.asStateFlow()
    
    private val _chairPrice = MutableStateFlow(4000.0)
    val chairPrice: StateFlow<Double> = _chairPrice.asStateFlow()

    // Access the shared global list for the Design Catalog
    val designs: SnapshotStateList<FurnitureDesign> = globalDesigns

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(
            database.userDao(),
            database.quoteDao(),
            database.portfolioDao(),
            database.furnitureDao()
        )
        allQuotes = repository.allQuotes
        allPortfolioItems = repository.allPortfolioItems
        
        catalogItems = repository.allFurniture.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        favoriteFurniture = repository.favoriteFurniture.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
    }

    // SHARED CALCULATION LOGIC - Ensures 100% consistency across all screens
    fun getCalculatedMaterialPrice(category: String, woodType: String = "Teak Wood", size: String = "Standard"): Double {
        val base = when(category) {
            "Sofa" -> _sofaPrice.value
            "Bed" -> _bedPrice.value
            "Table" -> _tablePrice.value
            "Chair" -> _chairPrice.value
            else -> 8000.0
        }
        
        val woodMultiplier = when(woodType) {
            "Teak Wood" -> 1.8
            "Oak Wood", "Oak" -> 1.6
            "Sheesham" -> 1.4
            else -> 1.0
        }

        val sizeMultiplier = when(size) {
            "King Size", "5 Seater" -> 2.0
            "Double Bed", "Large", "6-Seater" -> 1.6
            "3 Seater" -> 1.2
            else -> 1.0
        }
        
        return base * woodMultiplier * sizeMultiplier
    }

    fun updateBasePrices(sofa: Double, bed: Double, table: Double, chair: Double) {
        _sofaPrice.value = sofa
        _bedPrice.value = bed
        _tablePrice.value = table
        _chairPrice.value = chair
    }

    fun toggleFavorite(item: FurnitureDesign) {
        val index = designs.indexOfFirst { it.id == item.id }
        if (index != -1) {
            designs[index] = designs[index].copy(isFavorite = !designs[index].isFavorite)
        }
    }

    fun toggleFavorite(item: FurnitureItem) {
        viewModelScope.launch {
            repository.updateFurniture(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun uploadFurniture(name: String, category: String, imageUri: String, description: String) {
        val newItem = FurnitureDesign(
            id = (designs.maxOfOrNull { it.id } ?: 0) + 1,
            name = name,
            category = category,
            imageUrls = listOf(imageUri)
        )
        designs.add(newItem)
    }

    fun addPortfolioItem(imagePath: String, description: String) {
        viewModelScope.launch {
            repository.insertPortfolio(Portfolio(imagePath = imagePath, description = description))
        }
    }

    fun saveQuote(customerName: String, itemName: String, materialCost: Double, laborCost: Double) {
        viewModelScope.launch {
            repository.insertQuote(Quote(
                customerName = customerName,
                itemName = itemName,
                materialCost = materialCost,
                laborCost = laborCost,
                totalCost = materialCost + laborCost
            ))
        }
    }

    fun deleteQuote(quote: Quote) {
        viewModelScope.launch {
            repository.deleteQuote(quote)
        }
    }

    suspend fun loginUser(email: String): User? = repository.getUserByEmail(email)
    suspend fun registerUser(user: User) = repository.insertUser(user)

    companion object {
        // Shared list to persist designs during the session
        private val globalDesigns = mutableStateListOf(
            FurnitureDesign(1, "Traditional L-Shaped", "Sofa", listOf("https://www.bizkl.com/galleryimgs/10_shop4588.jpg",
                "https://images.jdmagicbox.com/quickquotes/images_main/l-shaped-wooden-sofa-set-2216992766-84vj70mb.jpg",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQJ0ilqofudfecA5xIhI5WlRqKXZnE51YkADQ&s")),
            FurnitureDesign(2, "Teak Wood Double", "Bed", listOf(
                "https://m.media-amazon.com/images/I/819tCi3bJ3L._AC_UF894,1000_QL80_.jpg",
                "https://5.imimg.com/data5/SELLER/Default/2024/8/447252050/IL/KR/QL/8496326/school-interior-design.png")),
            FurnitureDesign(3, "Royal Sheesham", "Dining Table", listOf(
                "https://5.imimg.com/data5/BN/QV/HC/SELLER-46938661/exterior-dining-table.jpg",
                "https://5.imimg.com/data5/SELLER/Default/2024/8/446316305/GE/FC/KT/157826790/whatsapp-image-2024-08-28-at-10-47-50-70fa0ede-500x500.png")),
            FurnitureDesign(4, "Classic Wooden", "Chair", listOf("https://www.squaro.in/cdn/shop/files/IMG_20230528_220010.jpg?v=1685291988&width=1445","https://5.imimg.com/data5/SELLER/Default/2023/7/329798379/OQ/HN/IC/62445958/royal-chair.jpg",

                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR4cOnNCbWTkF1xFkguU0PyRJYlqLycv8wdJA&s")),
            FurnitureDesign(5, "Wooden Wardrobe", "Cabinet", listOf("https://m.media-amazon.com/images/I/51Uhj4eHmxL._AC_UF894,1000_QL80_.jpg",
                "https://5.imimg.com/data5/ANDROID/Default/2024/3/396445506/FG/JW/AV/137736964/product-jpeg-500x500.jpeg",
                "https://i.pinimg.com/236x/d0/0a/a4/d00aa437d493e0115f1b69993cf24b33.jpg")),
            FurnitureDesign(6, "TV Unit Showcase", "Cabinet", listOf("https://i.pinimg.com/736x/77/37/25/773725b666904bdd4fa09ac3ff0ca5b5.jpg",
                "https://i.pinimg.com/236x/3f/b3/c4/3fb3c4014f38c9bd062023278ba05832.jpg",
                "https://5.imimg.com/data5/SELLER/Default/2022/12/SF/UN/WN/16203512/plywood-tv-unit.jpg")),
            FurnitureDesign(7, "Wooden Coffee Table", "Table", listOf("https://5.imimg.com/data5/SELLER/Default/2023/8/334739423/PA/YW/VE/114248123/stylish-high-design-premium-rectangular-glass-top-wooden-center-table-with-storage-711-250x250.jpg",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRxIxu2iO54WEZjgKJpEZtRW9YU0vuHRVamzA&s",
                "https://m.media-amazon.com/images/I/31jm6Dd62+L._AC_UF894,1000_QL80_.jpg")),
            FurnitureDesign(8, "Office Work Desk", "Table", listOf("https://naturallytimber.com.au/wp-content/uploads/2025/01/Custom-Classical-Desk-in-Tasmanian-Blackwood.jpg",
                "https://5.imimg.com/data5/WHATSAPP/Default/2023/12/369181495/SU/ZN/WI/2707807/new-product-500x500.jpeg",
                "https://tiimg.tistatic.com/fp/1/002/242/executive-tables-234.jpg")),
            FurnitureDesign(9, "Wooden jhula", "Jhula", listOf("https://tiimg.tistatic.com/fp/1/007/170/wooden-swing-jhoola-527.jpg",
                "https://antiquehomedecors.com/wp-content/uploads/2025/06/download-35.jpg"))
        )
    }
}
