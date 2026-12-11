package com.example.mpti_mobile_point_of_sale.ui.screens.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.data.local.Barang
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.ui.components.DrawerMenuItem
import com.example.mpti_mobile_point_of_sale.ui.components.MptiTopAppBar
import com.example.mpti_mobile_point_of_sale.ui.components.PosNavigationDrawer
import com.example.mpti_mobile_point_of_sale.ui.components.SectionDivider
import com.example.mpti_mobile_point_of_sale.ui.components.SatuanHargaCard
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreItemsReadScreen(
    barangId: String,
    barangInstance: Barang? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { PosDatabase.getDatabase(context) }

    var barang by remember(barangInstance) { mutableStateOf(barangInstance) }
    val satuanList by remember(barangId) {
        db.satuanHargaDao().daftarByBarang(barangId)
    }.collectAsState(initial = emptyList())

    LaunchedEffect(barangId) {
        if (barang == null) {
            barang = db.barangDao().getById(barangId)
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // Dummy menu items to ensure PosNavigationDrawer is accessible
    val menuItems = listOf(
        DrawerMenuItem("Dashboard", "dashboard"),
        DrawerMenuItem("Items", "items")
    )

    PosNavigationDrawer(
        drawerState = drawerState,
        menuItems = menuItems,
        onItemClick = { /* TODO Handle navigation */ }
    ) {
        Scaffold(
            topBar = {
                MptiTopAppBar(
                    title = "Item Details",
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
            modifier = modifier.fillMaxSize()
        ) { paddingValues ->
            if (barang == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val currentBarang = barang!!

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Image holder
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(Color.LightGray, shape = MaterialTheme.shapes.medium),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Item Image Placeholder",
                                tint = Color.Gray,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    // Name and Actions Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentBarang.nama,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(onClick = { /* Non-functional for now */ }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Item")
                                }
                                IconButton(onClick = { /* Non-functional for now */ }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Item", tint = Color.Red)
                                }
                            }
                        }
                    }

                    // Stock Info
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Stock: ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = "${currentBarang.stok}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Minimum: ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = "${currentBarang.stokMinimum ?: 0}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Listed Toggle
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Listed",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Normal
                            )
                            Switch(
                                checked = currentBarang.aktif,
                                onCheckedChange = { /* Non-functional for now */ }
                            )
                        }
                    }

                    // Divider
                    item {
                        SectionDivider(title = "Item Units", modifier = Modifier.padding(vertical = 8.dp))
                    }

                    // SatuanHarga Cards
                    if (satuanList.isEmpty()) {
                        item {
                            Text(
                                text = "No units listed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(satuanList) { satuan ->
                            SatuanHargaCard(
                                satuanHarga = satuan,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
