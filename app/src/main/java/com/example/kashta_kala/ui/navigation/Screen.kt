package com.example.kashta_kala.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object AdminDashboard : Screen("admin_dashboard")
    object DesignCatalog : Screen("design_catalog")
    object MaterialEstimator : Screen("material_estimator/{designName}/{category}") {
        fun createRoute(designName: String, category: String) = "material_estimator/$designName/$category"
    }
    object PriceQuote : Screen("price_quote")
    object Portfolio : Screen("portfolio")
    object SavedQuotes : Screen("saved_quotes")
    object Profile : Screen("profile")
    object Favorites : Screen("favorites")
    
    // Admin specific screens
    object PriceSettings : Screen("price_settings")
    object WorkerWages : Screen("worker_wages")
    object UploadDesign : Screen("upload_design")
}
