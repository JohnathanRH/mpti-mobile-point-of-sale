package com.example.mpti_mobile_point_of_sale.ui.screens.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class CashierPaymentMethod {
    QRIS, CASH
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierCheckoutScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onPay: (CashierPaymentMethod) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val cartProducts = state.products.filter { (state.quantities[it.satuanId] ?: 0L) > 0L }
    val itemCount = cartProducts.sumOf { state.quantities[it.satuanId] ?: 0L }
    val total = cartProducts.sumOf { product ->
        (state.quantities[product.satuanId] ?: 0L) *
            (state.cartPrices[product.satuanId] ?: product.hargaJual)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke kasir")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total barang")
                        Text(itemCount.toString())
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total harga", style = MaterialTheme.typography.titleMedium)
                        Text(formatRupiah(total), style = MaterialTheme.typography.titleMedium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { onPay(CashierPaymentMethod.QRIS) },
                            enabled = itemCount > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("QRIS")
                        }
                        Button(
                            onClick = { onPay(CashierPaymentMethod.CASH) },
                            enabled = itemCount > 0,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cash")
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (cartProducts.isEmpty()) {
                item { Text("Keranjang masih kosong") }
            }
            if (state.message != null) {
                item { Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error) }
            }
            items(cartProducts, key = { it.satuanId }) { product ->
                val quantity = state.quantities[product.satuanId] ?: 0L
                val unitPrice = state.cartPrices[product.satuanId] ?: product.hargaJual
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(product.nama, style = MaterialTheme.typography.titleMedium)
                            Text("Harga satuan: ${formatRupiah(unitPrice)}")
                            Text("Kuantitas: $quantity")
                            Text("Subtotal: ${formatRupiah(quantity * unitPrice)}")
                        }
                        IconButton(
                            onClick = { viewModel.changeQuantity(product, -1) },
                            enabled = quantity > 0
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Kurangi ${product.nama}")
                        }
                        Text(quantity.toString(), style = MaterialTheme.typography.titleMedium)
                        IconButton(
                            onClick = { viewModel.changeQuantity(product, 1) },
                            enabled = product.isi > 0 && (quantity + 1) * product.isi <= product.stok
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tambah ${product.nama}")
                        }
                    }
                }
            }
        }
    }
}
