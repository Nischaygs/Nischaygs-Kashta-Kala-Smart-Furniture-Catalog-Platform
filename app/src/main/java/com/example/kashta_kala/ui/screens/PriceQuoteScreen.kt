package com.example.kashta_kala.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PriceQuoteScreen(viewModel: MainViewModel = viewModel()) {
    val woodTypes = listOf("Teak Wood", "Sheesham", "Oak")
    
    val itemsList = listOf(
        "Hand-Carved Royal Sofa" to ("Sofa" to 5000.0),
        "Teak Wood Double Bed" to ("Bed" to 8000.0),
        "Royal Sheesham Dining Table" to ("Table" to 3000.0),
        "Classic Wooden Rocking Chair" to ("Chair" to 2000.0),
        "Wooden Wardrobe Cabinet" to ("Cabinet" to 6000.0),
        "Traditional Wooden Jhula" to ("Jhula" to 6500.0)
    )

    var customerName by remember { mutableStateOf("") }
    var selectedItemIndex by remember { mutableIntStateOf(0) }
    var selectedWood by remember { mutableStateOf("Teak Wood") }
    
    val selectedCategory = itemsList[selectedItemIndex].second.first
    val laborCostBase = itemsList[selectedItemIndex].second.second

    // Get dynamic sizes based on category to match estimator
    val sizes = when(selectedCategory) {
        "Bed" -> listOf("Single Bed", "Double Bed", "King Size")
        "Sofa" -> listOf("1 Seater", "3 Seater", "5 Seater")
        "Table" -> listOf("Standard", "Large", "6-Seater")
        else -> listOf("Standard", "Custom")
    }
    var selectedSize by remember(selectedCategory) { mutableStateOf(sizes.first()) }

    // SYNCED CALCULATION - Always matches Material Estimator
    val materialCostValue = viewModel.getCalculatedMaterialPrice(
        category = selectedCategory,
        woodType = selectedWood,
        size = selectedSize
    )

    var materialCostOverride by remember(materialCostValue) { mutableStateOf(materialCostValue.toString()) }
    var laborCostOverride by remember(laborCostBase) { mutableStateOf(laborCostBase.toString()) }
    
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val totalCost = (materialCostOverride.toDoubleOrNull() ?: 0.0) + (laborCostOverride.toDoubleOrNull() ?: 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quotation Generator", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).background(
                brush = Brush.verticalGradient(
                    colors = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background)
                )
            )
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Customer Information
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Customer Information", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Customer Full Name") }, leadingIcon = { Icon(Icons.Default.Person, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Item Selection & Sync Logic
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Item Selection & Charges", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))

                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(value = itemsList[selectedItemIndex].first, onValueChange = {}, readOnly = true, label = { Text("Select Design Item") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                itemsList.forEachIndexed { index, pair -> DropdownMenuItem(text = { Text(pair.first) }, onClick = { selectedItemIndex = index; expanded = false }) }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Wood Selection
                        Text("Wood Type", style = MaterialTheme.typography.labelMedium)
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            woodTypes.forEach { wood ->
                                FilterChip(selected = selectedWood == wood, onClick = { selectedWood = wood }, label = { Text(wood) })
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Size Selection
                        Text("Configuration / Size", style = MaterialTheme.typography.labelMedium)
                        FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sizes.forEach { size ->
                                FilterChip(selected = selectedSize == size, onClick = { selectedSize = size }, label = { Text(size) })
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(value = laborCostOverride, onValueChange = { laborCostOverride = it }, label = { Text("Labor Charges (₹)") }, leadingIcon = { Icon(Icons.Default.Engineering, null) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(12.dp), supportingText = { Text("Standard labor rate") })

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(value = materialCostOverride, onValueChange = { materialCostOverride = it }, label = { Text("Material Cost (₹)") }, leadingIcon = { Icon(Icons.Default.Inventory2, null) }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(12.dp), supportingText = { Text("Auto-synced with Material Estimator") })
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary), shape = RoundedCornerShape(20.dp)) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Estimated Price", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        Text("₹${"%.2f".format(totalCost)}", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (customerName.isNotBlank()) {
                            viewModel.saveQuote(customerName, itemsList[selectedItemIndex].first, materialCostOverride.toDoubleOrNull() ?: 0.0, laborCostOverride.toDoubleOrNull() ?: 0.0)
                            Toast.makeText(context, "Quotation Saved!", Toast.LENGTH_SHORT).show()
                            customerName = ""
                        } else {
                            Toast.makeText(context, "Enter Customer Name", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Default.AssignmentTurnedIn, null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Finalize & Save Quotation", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
