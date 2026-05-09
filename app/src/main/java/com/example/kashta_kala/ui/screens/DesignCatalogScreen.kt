package com.example.kashta_kala.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.kashta_kala.ui.viewmodel.FurnitureDesign
import com.example.kashta_kala.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignCatalogScreen(
    onDesignSelect: (String, String) -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val categories = listOf("All", "Sofa", "Bed", "Table", "Chair", "Cabinet", "Jhula")
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedItemForZoom by remember { mutableStateOf<FurnitureDesign?>(null) }
    
    // Now using the unified list from ViewModel so uploaded items show up!
    val filteredList = if (selectedCategory == "All") {
        viewModel.designs
    } else {
        viewModel.designs.filter { it.category == selectedCategory }
    }

    val selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kashta Kala Catalog", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF5D4037)) },
                actions = { IconButton(onClick = {}) { Icon(Icons.Default.Search, null, tint = Color(0xFF5D4037), modifier = Modifier.size(28.dp)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF3F2DE))
            )
        },
        containerColor = Color(0xFFF3F2DE)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            ScrollableTabRow(
                selectedTabIndex = selectedIndex,
                edgePadding = 12.dp,
                containerColor = Color(0xFFF3F2DE),
                contentColor = Color(0xFF5D4037),
                divider = {},
                indicator = { positions ->
                    if (selectedIndex < positions.size) {
                        TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[selectedIndex]), color = Color(0xFF5D4037))
                    }
                }
            ) {
                categories.forEach { title ->
                    Tab(
                        selected = selectedCategory == title,
                        onClick = { selectedCategory = title },
                        text = { Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF5D4037).copy(alpha = 0.2f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

            LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxSize()) {
                items(filteredList, key = { it.id }) { item ->
                    DesignCard(
                        item = item,
                        onZoomClick = { selectedItemForZoom = item },
                        onFavoriteClick = { viewModel.toggleFavorite(item) },
                        onViewDetails = { onDesignSelect(item.name, item.category) }
                    )
                }
            }
        }

        if (selectedItemForZoom != null) {
            val design = selectedItemForZoom!!
            val pagerState = rememberPagerState(pageCount = { design.imageUrls.size })
            Dialog(onDismissRequest = { selectedItemForZoom = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color.Black.copy(alpha = 0.95f)) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(text = design.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            IconButton(onClick = { selectedItemForZoom = null }) { Icon(Icons.Default.Close, "Close", tint = Color.White) }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                                AsyncImage(model = design.imageUrls[page], null, modifier = Modifier.fillMaxSize().padding(16.dp), contentScale = ContentScale.Fit)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesignCard(item: FurnitureDesign, onZoomClick: () -> Unit, onFavoriteClick: () -> Unit, onViewDetails: () -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(8.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column {
            Box {
                AsyncImage(model = item.imageUrls.first(), null, modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).clickable { onZoomClick() }, contentScale = ContentScale.Crop)
                IconButton(onClick = onFavoriteClick, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).background(Color.White.copy(alpha = 0.7f), CircleShape).size(36.dp)) {
                    Icon(imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, null, tint = if (item.isFavorite) Color.Red else Color.Gray, modifier = Modifier.size(20.dp))
                }
                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(42.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)).clickable { onZoomClick() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.ZoomIn, "Zoom", tint = Color.White)
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = item.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4E342E), maxLines = 1)
                Text(text = item.category, fontSize = 14.sp, color = Color(0xFF4E342E))
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onViewDetails, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41))) {
                    Text("View Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
