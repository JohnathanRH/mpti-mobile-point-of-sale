package com.example.mpti_mobile_point_of_sale.ui.screens.browse

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.ui.components.LargeItemCard
import com.example.mpti_mobile_point_of_sale.ui.components.SearchBar
import com.example.mpti_mobile_point_of_sale.ui.components.SmallItemCard

// --- Fake data models for mockup purposes ---
data class MockItem(
    val id: String,
    val name: String,
    val description: String
)

// Fake data indicating some recently added items
private val MOCK_RECENTLY_ADDED = listOf(
    MockItem("1", "Kopi Susu Gula Aren", "Kopi dengan susu segar dan gula aren asli yang manis dan legit, cocok untuk teman nongkrong di sore hari yang santai."),
    MockItem("2", "Teh Tarik", "Teh hitam dicampur susu kental manis, ditarik hingga berbusa tebal."),
    MockItem("3", "Roti Bakar Coklat", "Roti bakar dengan selai coklat lumer dan taburan keju yang melimpah.")
)

// Fake data indicating popular items
private val MOCK_POPULAR_ITEMS = listOf(
    MockItem("4", "Nasi Goreng Spesial", "Nasi goreng lezat dengan porsi besar dilengkapi telur, sosis, bakso, dan sayuran lengkap."),
    MockItem("5", "Mie Kuah Pedas", "Mie kuah dengan tingkat kepedasan sesuai selera, ekstra telur dan sayuran hijau."),
    MockItem("6", "Es Jeruk Peras", "Es jeruk segar dari jeruk murni pilihan terbaik tanpa pemanis buatan sama sekali.")
)

// Combines all items to represent the entire store inventory
private val MOCK_ALL_ITEMS = MOCK_RECENTLY_ADDED + MOCK_POPULAR_ITEMS + listOf(
    MockItem("7", "Ayam Penyet", "Ayam goreng yang dipenyet dengan sambal terasi super pedas dan gurih, disajikan dengan nasi hangat."),
    MockItem("8", "Sate Ayam", "Sate ayam 10 tusuk dengan bumbu kacang khas madura, kecap manis, dan irisan bawang merah segar."),
    MockItem("9", "Jus Alpukat", "Jus alpukat mentega kental dan manis dengan taburan coklat kental manis di pinggiran gelas besar.")
)

@Composable
fun StoreItemsBrowseScreen(modifier: Modifier = Modifier) {
    var searchQuery by remember { mutableStateOf("") }

    // Use a single LazyColumn for the entire screen to allow smooth scrolling
    // containing both horizontally scrollable sections (LazyRow) and vertical list items.
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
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
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(MOCK_RECENTLY_ADDED) { item ->
                        SmallItemCard(
                            name = item.name,
                            description = item.description,
                            onClick = { println("Clicked Recently Added: ${item.name}") }
                        )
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
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(MOCK_POPULAR_ITEMS) { item ->
                        SmallItemCard(
                            name = item.name,
                            description = item.description,
                            onClick = { println("Clicked Popular: ${item.name}") }
                        )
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
        // We filter items by name if there is a search query present.
        val displayedItems = MOCK_ALL_ITEMS.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        items(displayedItems) { item ->
            LargeItemCard(
                name = item.name,
                description = item.description,
                onClick = { println("Clicked from All Items: ${item.name}") },
                modifier = Modifier.padding(bottom = 12.dp) // Spacing between vertical cards
            )
        }
    }
}
