package com.example.kashta_kala.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MaterialEstimatorScreen(
    designName: String, 
    category: String,
    viewModel: MainViewModel = viewModel()
) {
    val itemsMap = mapOf(
        "Sofa" to listOf("Hand-Carved Royal Sofa", "Modern Chesterfield", "L-Shaped Sectional"),
        "Bed" to listOf("Antique Teak Poster Bed", "Modern Platform Bed", "Storage Box Bed"),
        "Table" to listOf("Sheesham Dining Table", "Coffee Table", "Study Desk"),
        "Chair" to listOf("Vintage Rocking Chair", "Dining Chair", "Office Chair"),
        "Cabinet" to listOf("Carved Rosewood Almirah", "Kitchen Cabinet", "Bookshelf")
    )

    var currentCategory by remember { mutableStateOf(category) }
    var selectedItem by remember { mutableStateOf(designName) }
    var woodType by remember { mutableStateOf("Teak Wood") }
    
    // Dynamic sizes based on category
    val sizes = when(currentCategory) {
        "Bed" -> listOf("Single Bed", "Double Bed", "King Size")
        "Sofa" -> listOf("1 Seater", "3 Seater", "5 Seater")
        "Table" -> listOf("Standard", "Large", "6-Seater")
        else -> listOf("Standard", "Custom")
    }
    
    var sizeType by remember(currentCategory) { mutableStateOf(sizes.first()) }
    var quantity by remember { mutableIntStateOf(1) }

    // Collect prices to trigger recomposition when global settings change
    val sofaPrice by viewModel.sofaPrice.collectAsState()
    val bedPrice by viewModel.bedPrice.collectAsState()
    val tablePrice by viewModel.tablePrice.collectAsState()
    val chairPrice by viewModel.chairPrice.collectAsState()

    // Use the SHARED calculation logic from ViewModel
    val totalEstimate = viewModel.getCalculatedMaterialPrice(
        category = currentCategory,
        woodType = woodType,
        size = sizeType
    ) * quantity

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cost Estimator", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background)
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Item Selection Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Furniture Item", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Category Selection
                        Text("Category", style = MaterialTheme.typography.labelMedium)
                        FlowRow(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsMap.keys.forEach { cat ->
                                FilterChip(
                                    selected = currentCategory == cat,
                                    onClick = { 
                                        currentCategory = cat
                                        selectedItem = itemsMap[cat]?.firstOrNull() ?: ""
                                    },
                                    label = { Text(cat) }
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Item Selection (based on category)
                        Text("Specific Design", style = MaterialTheme.typography.labelMedium)
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedItem,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                itemsMap[currentCategory]?.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item) },
                                        onClick = {
                                            selectedItem = item
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Wood Type Selection
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Wood Type", fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.padding(top = 8.dp)) {
                            listOf("Teak Wood", "Sheesham", "Oak").forEach { wood ->
                                FilterChip(
                                    selected = woodType == wood,
                                    onClick = { woodType = wood },
                                    label = { Text(wood) },
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Select Size / Configuration", fontWeight = FontWeight.SemiBold)
                        FlowRow(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sizes.forEach { size ->
                                FilterChip(
                                    selected = sizeType == size,
                                    onClick = { sizeType = size },
                                    label = { Text(size) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // AI Analysis Result
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Estimated Investment",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            "₹${totalEstimate.toInt()}",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "Calculated using global price settings",
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { /* Save Quote logic */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Quote to Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
