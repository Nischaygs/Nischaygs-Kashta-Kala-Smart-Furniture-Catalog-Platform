package com.example.kashta_kala.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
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
import androidx.navigation.NavHostController
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceSettingsScreen(navController: NavHostController, viewModel: MainViewModel = viewModel()) {
    // Collect global prices from ViewModel
    val vSofa by viewModel.sofaPrice.collectAsState()
    val vBed by viewModel.bedPrice.collectAsState()
    val vTable by viewModel.tablePrice.collectAsState()
    val vChair by viewModel.chairPrice.collectAsState()

    // Local state for text fields
    var sofaPrice by remember(vSofa) { mutableStateOf(vSofa.toString()) }
    var bedPrice by remember(vBed) { mutableStateOf(vBed.toString()) }
    var tablePrice by remember(vTable) { mutableStateOf(vTable.toString()) }
    var chairPrice by remember(vChair) { mutableStateOf(vChair.toString()) }

    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Global Price Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background)
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PriceInputCard("Sofa Base Material Price", sofaPrice) { sofaPrice = it }
            PriceInputCard("Bed Base Material Price", bedPrice) { bedPrice = it }
            PriceInputCard("Table Base Material Price", tablePrice) { tablePrice = it }
            PriceInputCard("Chair Base Material Price", chairPrice) { chairPrice = it }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.updateBasePrices(
                        sofa = sofaPrice.toDoubleOrNull() ?: 0.0,
                        bed = bedPrice.toDoubleOrNull() ?: 0.0,
                        table = tablePrice.toDoubleOrNull() ?: 0.0,
                        chair = chairPrice.toDoubleOrNull() ?: 0.0
                    )
                    Toast.makeText(context, "Prices updated globally!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save All Prices", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PriceInputCard(label: String, value: String, onValueChange: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                prefix = { Text("₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}
