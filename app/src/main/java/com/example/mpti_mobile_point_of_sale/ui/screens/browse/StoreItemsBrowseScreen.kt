package com.example.mpti_mobile_point_of_sale.ui.screens.browse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.Barang
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.ui.components.LargeItemCard
import com.example.mpti_mobile_point_of_sale.ui.components.SearchBar
import com.example.mpti_mobile_point_of_sale.ui.components.SmallItemCard
import kotlinx.coroutines.flow.flowOf

@Composable
fun StoreItemsBrowseScreen(modifier: Modifier = Modifier) {
    var selectedBarang by remember { mutableStateOf<Barang?>(null) }
    var showCreateScreen by remember { mutableStateOf(false) }

    if (showCreateScreen) {
        StoreItemsCreateScreen(
            onBack = { showCreateScreen = false },
            modifier = modifier
        )
    } else if (selectedBarang != null) {
        StoreItemsReadScreen(
            barangId = selectedBarang!!.barangId,
            barangInstance = selectedBarang,
            onBack = { selectedBarang = null },
            modifier = modifier
        )
    } else {
        val context = LocalContext.current
        val db = remember { PosDatabase.getDatabase(context) }
        val sessionManager = remember { SessionManager(context) }
        val tokoId = remember { sessionManager.getTokoId() }

        var searchQuery by remember { mutableStateOf("") }

        // Fetch all active items matching the search query for the current store
        val allItems by remember(tokoId, searchQuery) {
            if (tokoId != null) {
                db.barangDao().cariAktifByNama(tokoId, searchQuery)
            } else {
                flowOf(emptyList())
            }
        }.collectAsState(initial = emptyList())

        // Derived collections for different sections
        val recentlyAdded = remember(allItems) { allItems.take(5) } // Mocking recently added using the first 5 items
        val popularItems = remember { emptyList<Barang>() } // Intentionally left empty as requested

        // Use a single LazyColumn for the entire screen to allow smooth scrolling
        // containing both horizontally scrollable sections (LazyRow) and vertical list items.
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    androidx.compose.material3.Button(
                        onClick = { showCreateScreen = true },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                        )
                    ) {
                        Text("+ Add")
                    }
                }
            }

            // Search Bar Section (Max Width)
            item {
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
            }

            // Recently Added Section (Horizontally scrollable row)
            item {
                Column {
                    Text(
                        text = "Recently Added",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    if (recentlyAdded.isEmpty()) {
                        Text(
                            text = "Items are unavailable at this time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(recentlyAdded) { item ->
                                SmallItemCard(
                                    item = item,
                                    onClick = { selectedBarang = item }
                                )
                            }
                        }
                    }
                }
            }

            // Popular Items Section (Horizontally scrollable row)
            item {
                Column {
                    Text(
                        text = "Popular",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    if (popularItems.isEmpty()) {
                        Text(
                            text = "Items are unavailable at this time",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(popularItems) { item ->
                                SmallItemCard(
                                    item = item,
                                    onClick = { selectedBarang = item }
                                )
                            }
                        }
                    }
                }
            }

            // All Items Header
            item {
                Text(
                    text = "All Items",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // All Items Section (Displays items vertically taking max width)
            if (allItems.isEmpty()) {
                item {
                    Text(
                        text = "Items are unavailable at this time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            } else {
                items(allItems) { item ->
                    LargeItemCard(
                        item = item,
                        onClick = { selectedBarang = item },
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}
