package com.example.kashta_kala.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kashta_kala.data.entities.Quote
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedQuotesScreen(viewModel: MainViewModel = viewModel()) {
    val quotes by viewModel.allQuotes.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Saved Quotations") }) }
    ) { padding ->
        if (quotes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No saved quotations found.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quotes) { quote ->
                    QuoteItem(quote = quote, onDelete = { viewModel.deleteQuote(quote) })
                }
            }
        }
    }
}

@Composable
fun QuoteItem(quote: Quote, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Customer: ${quote.customerName}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Item: ${quote.itemName}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "Total Price: ₹${"%.2f".format(quote.totalCost)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Quote", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
