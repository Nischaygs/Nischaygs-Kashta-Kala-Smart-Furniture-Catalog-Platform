package com.example.kashta_kala.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.kashta_kala.ui.navigation.Screen

data class DashboardItem(val title: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController) {
    val items = listOf(
        DashboardItem("Design Catalog", Icons.Default.MenuBook, Screen.DesignCatalog.route),
        DashboardItem("Material Estimator", Icons.Default.Calculate, Screen.MaterialEstimator.route),
        DashboardItem("Price Quote", Icons.Default.RequestQuote, Screen.PriceQuote.route),
        DashboardItem("Portfolio", Icons.Default.PhotoLibrary, Screen.Portfolio.route),
        DashboardItem("Saved Quotes", Icons.Default.History, Screen.SavedQuotes.route),
        DashboardItem("Profile", Icons.Default.Person, Screen.Profile.route)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kashta-Kala Dashboard", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { 
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) // Clears the backstack so user can't go back after logout
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout, 
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(8.dp),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(items) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable { navController.navigate(item.route) },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = item.title, style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}
