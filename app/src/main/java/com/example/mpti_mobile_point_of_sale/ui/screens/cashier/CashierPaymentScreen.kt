package com.example.mpti_mobile_point_of_sale.ui.screens.cashier

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mpti_mobile_point_of_sale.data.local.MetodeBayar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierPaymentScreen(
    method: CashierPaymentMethod,
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (method) {
        CashierPaymentMethod.QRIS -> QrisSimulationScreen(
            viewModel = viewModel,
            onBack = onBack,
            onPaymentSuccess = onPaymentSuccess,
            modifier = modifier
        )
        CashierPaymentMethod.CASH -> CashPaymentScreen(
            viewModel = viewModel,
            onBack = onBack,
            onPaymentSuccess = onPaymentSuccess,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QrisSimulationScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit,
    modifier: Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val total = currentCartTotal(state)
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi QRIS") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke checkout")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Pembayaran QRIS (Simulasi)", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Text("Total: ${formatRupiah(total)}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Text(
                "Ini hanya simulasi. Pembayaran QRIS sungguhan belum diverifikasi.",
                style = MaterialTheme.typography.bodyMedium
            )
            if (state.message != null) {
                Spacer(Modifier.height(8.dp))
                Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    scope.launch {
                        if (viewModel.pay(MetodeBayar.QRIS, total)) onPaymentSuccess()
                    }
                },
                enabled = total > 0L && !state.isPaying && state.paymentResult == null
            ) {
                Text(if (state.isPaying) "Menyimpan transaksi…" else "Konfirmasi simulasi pembayaran")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CashPaymentScreen(
    viewModel: CashierViewModel,
    onBack: () -> Unit,
    onPaymentSuccess: () -> Unit,
    modifier: Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val total = currentCartTotal(state)
    val denominations = remember {
        listOf(100L, 200L, 500L, 1_000L, 2_000L, 5_000L, 10_000L, 20_000L, 50_000L, 100_000L)
    }
    var selectedAmounts by remember { mutableStateOf(emptyList<Long>()) }
    var manualAmount by remember { mutableStateOf("") }
    val amountPaid = selectedAmounts.sum()
    val difference = amountPaid - total
    val denominationRows = denominations.chunked(2)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Pembayaran Tunai") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke checkout")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentSummaryRow("Total belanja", total)
                    PaymentSummaryRow("Uang diberikan", amountPaid)
                    if (difference >= 0L) {
                        PaymentSummaryRow("Kembalian", difference)
                    } else {
                        PaymentSummaryRow("Kekurangan", -difference, isError = true)
                    }
                    if (state.message != null) {
                        Text(state.message.orEmpty(), color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                if (viewModel.pay(MetodeBayar.TUNAI, amountPaid)) onPaymentSuccess()
                            }
                        },
                        enabled = amountPaid >= total && total > 0L &&
                            !state.isPaying && state.paymentResult == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isPaying) "Menyimpan transaksi…" else "Bayar")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Pilih nominal uang", style = MaterialTheme.typography.titleMedium) }
            items(denominationRows) { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { denomination ->
                        OutlinedButton(
                            onClick = { selectedAmounts = selectedAmounts + denomination },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(formatRupiah(denomination))
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item {
                OutlinedTextField(
                    value = manualAmount,
                    onValueChange = { input -> manualAmount = input.filter(Char::isDigit) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nominal manual (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
            item {
                OutlinedButton(
                    onClick = {
                        manualAmount.toLongOrNull()
                            ?.takeIf { it > 0L }
                            ?.let { selectedAmounts = selectedAmounts + it }
                        manualAmount = ""
                    },
                    enabled = manualAmount.toLongOrNull() != null &&
                        (manualAmount.toLongOrNull() ?: 0L) > 0L,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tambah nominal manual")
                }
            }
            if (selectedAmounts.isNotEmpty()) {
                item { Text("Nominal yang dipilih (tekan untuk membatalkan)") }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedAmounts.forEachIndexed { index, amount ->
                            FilterChip(
                                selected = true,
                                onClick = {
                                    selectedAmounts = selectedAmounts.toMutableList().also { it.removeAt(index) }
                                },
                                label = { Text("${formatRupiah(amount)} ×") }
                            )
                        }
                    }
                }
                item {
                    TextButton(onClick = { selectedAmounts = emptyList() }) {
                        Text("Batalkan semua nominal")
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentSummaryRow(label: String, amount: Long, isError: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
        Text(
            formatRupiah(amount),
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun currentCartTotal(state: CashierState): Long =
    state.products.sumOf { product ->
        (state.quantities[product.satuanId] ?: 0L) *
            (state.cartPrices[product.satuanId] ?: product.hargaJual)
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierPaymentResultScreen(
    viewModel: CashierViewModel,
    onBackToCashier: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.paymentResult

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Hasil Pembayaran") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (result == null) {
                Text("Data hasil pembayaran tidak tersedia")
            } else {
                Text("Transaksi berhasil", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text("Barang telah di-checkout")
                Spacer(Modifier.height(16.dp))
                PaymentSummaryRow("Total belanja", result.total)
                PaymentSummaryRow("Uang dibayarkan", result.amountPaid)
                PaymentSummaryRow("Kembalian", result.change)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Metode")
                    Text(if (result.method == MetodeBayar.QRIS) "QRIS (simulasi)" else "Cash")
                }
                Spacer(Modifier.height(12.dp))
                Text("Nomor nota: ${result.noNota}", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = onBackToCashier, modifier = Modifier.fillMaxWidth()) {
                Text("Kembali ke halaman kasir")
            }
        }
    }
}
