package com.example.kashta_kala.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kashta_kala.ui.screens.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val viewModel: MainViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onTimeout = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    if (role == "CARPENTER") {
                        navController.navigate(Screen.AdminDashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(Screen.Login.route) },
                onLoginClick = { navController.navigate(Screen.Login.route) }
            )
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(navController = navController)
        }
        composable(Screen.PriceSettings.route) {
            PriceSettingsScreen(navController = navController)
        }
        composable(Screen.WorkerWages.route) {
            WorkerWagesScreen(navController = navController)
        }
        composable(Screen.UploadDesign.route) {
            UploadDesignScreen(navController = navController)
        }
        composable(Screen.DesignCatalog.route) {
            DesignCatalogScreen(
                onDesignSelect = { designName, category ->
                    navController.navigate(Screen.MaterialEstimator.createRoute(designName, category))
                },
                viewModel = viewModel
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                navController = navController,
                onDesignSelect = { designName, category ->
                    navController.navigate(Screen.MaterialEstimator.createRoute(designName, category))
                },
                viewModel = viewModel
            )
        }
        composable(
            route = Screen.MaterialEstimator.route,
            arguments = listOf(
                navArgument("designName") { type = NavType.StringType },
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val designName = backStackEntry.arguments?.getString("designName") ?: ""
            val category = backStackEntry.arguments?.getString("category") ?: ""
            MaterialEstimatorScreen(designName = designName, category = category)
        }
        composable(Screen.PriceQuote.route) {
            PriceQuoteScreen()
        }
        composable(Screen.Portfolio.route) {
            PortfolioScreen()
        }
        composable(Screen.SavedQuotes.route) {
            SavedQuotesScreen()
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0)
                    }
                }
            )
        }
    }
}
