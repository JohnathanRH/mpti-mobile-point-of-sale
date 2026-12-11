package com.example.mpti_mobile_point_of_sale.ui.screens.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.data.local.BarangKasir
import com.example.mpti_mobile_point_of_sale.ui.components.SearchBar
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CashierScreen(
    viewModel: CashierViewModel,
    onOpenCheckout: () -> Unit,
    onScanBarcode: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(viewModel) { viewModel.start(context) }
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.message) {
        state.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }
    var query by remember { mutableStateOf("") }
    val products = remember(state.products, query) {
        val q = query.trim()
        if (q.isBlank()) {
            state.products
        } else {
            state.products.filter { product ->
                product.nama.contains(q, ignoreCase = true) ||
                    (!product.barcode.isNullOrBlank() && product.barcode.contains(q, ignoreCase = true))
            }
        }
    }
    val cartCount = state.quantities.values.sum()

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Buka menu kasir")
                    }
                    Text("Kasir", style = MaterialTheme.typography.titleLarge)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchBar(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "Cari nama atau barcode barang..."
                    )
                    IconButton(
                        onClick = onScanBarcode,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = "Pindai barcode barang"
                        )
                    }
                }
            }
            if (products.isEmpty() && state.isReady) {
                item {
                    Text(
                        if (query.isBlank()) "Belum ada barang aktif" else "Barang tidak ditemukan",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            items(products, key = { it.satuanId }) { product ->
                CashierProductRow(
                    product = product,
                    quantity = state.quantities[product.satuanId] ?: 0L,
                    onMinus = { viewModel.changeQuantity(product, -1) },
                    onPlus = { viewModel.changeQuantity(product, 1) }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 84.dp)
        )
        FloatingActionButton(
            onClick = onOpenCheckout,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        ) {
            BadgedBox(badge = {
                if (cartCount > 0) Badge { Text(cartCount.toString()) }
            }) {
                Icon(Icons.Default.ShoppingCart, contentDescription = "Buka checkout")
            }
        }
    }
}

@Composable
private fun CashierProductRow(
    product: BarangKasir,
    quantity: Long,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(product.nama, style = MaterialTheme.typography.titleMedium)
                Text(formatRupiah(product.hargaJual), style = MaterialTheme.typography.bodyMedium)
                val detailText = buildString {
                    append("Stok: ${product.stok} ${product.namaSatuan}")
                    if (!product.barcode.isNullOrBlank()) {
                        append(" • Barcode: ${product.barcode}")
                    }
                }
                Text(detailText, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onMinus, enabled = quantity > 0) {
                Icon(Icons.Default.Remove, contentDescription = "Kurangi ${product.nama}")
            }
            if (quantity > 0) {
                Text(quantity.toString(), style = MaterialTheme.typography.titleMedium)
            }
            IconButton(
                onClick = onPlus,
                enabled = product.isi > 0 && (quantity + 1) * product.isi <= product.stok
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah ${product.nama}")
            }
        }
    }
}

internal fun formatRupiah(amount: Long): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(amount)
