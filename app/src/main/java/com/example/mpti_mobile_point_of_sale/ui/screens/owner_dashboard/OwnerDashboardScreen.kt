package com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mpti_mobile_point_of_sale.data.local.Barang
import com.example.mpti_mobile_point_of_sale.data.local.BarangTerlarisDenganNama
import com.example.mpti_mobile_point_of_sale.data.local.BatchSegeraExpired
import com.example.mpti_mobile_point_of_sale.data.local.MetodeBayar
import com.example.mpti_mobile_point_of_sale.data.local.StatusTransaksi
import com.example.mpti_mobile_point_of_sale.data.local.Transaksi
import com.example.mpti_mobile_point_of_sale.ui.components.AlertListCard
import com.example.mpti_mobile_point_of_sale.ui.components.DashboardSectionCard
import com.example.mpti_mobile_point_of_sale.ui.components.MptiTopAppBar
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlinx.coroutines.launch

private val ProfitPositiveGreen = Color(0xFF2E7D32)

@Composable
fun OwnerDashboardScreen(
    viewModel: OwnerDashboardViewModel = viewModel(),
    onOpenDrawer: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    OwnerDashboardContent(
        uiState = uiState,
        onOpenDrawer = onOpenDrawer,
        onSignOut = onSignOut,
        onSelectProfitPeriod = viewModel::selectProfitPeriod,
        onSelectSalesDateFilter = viewModel::selectSalesDateFilter,
        onSelectPaymentMethod = viewModel::selectPaymentMethod,
        onRetry = viewModel::refresh
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OwnerDashboardContent(
    uiState: OwnerDashboardUiState,
    onOpenDrawer: () -> Unit,
    onSignOut: () -> Unit,
    onSelectProfitPeriod: (ProfitPeriod) -> Unit,
    onSelectSalesDateFilter: (SalesDateFilter) -> Unit,
    onSelectPaymentMethod: (MetodeBayar?) -> Unit,
    onRetry: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showInfoMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            MptiTopAppBar(
                title = uiState.storeName,
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Buka menu navigasi"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu lainnya"
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Profil Toko") },
                            onClick = {
                                showMenu = false
                                showInfoMessage("Halaman Profil Toko belum tersedia")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Pengaturan") },
                            onClick = {
                                showMenu = false
                                showInfoMessage("Halaman Pengaturan belum tersedia")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Keluar") },
                            onClick = {
                                showMenu = false
                                onSignOut()
                            }
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRetry) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item(key = "today_summary") {
                        TodaySalesSummary(
                            todayRevenue = uiState.todayRevenue,
                            todayTransactions = uiState.todayTransactions
                        )
                    }
                    item(key = "profit_loss") {
                        ProfitAndLossSection(
                            selectedPeriod = uiState.selectedProfitPeriod,
                            profitOverview = uiState.profitOverview,
                            onSelectPeriod = onSelectProfitPeriod,
                            onViewFinanceDetail = {
                                showInfoMessage("Halaman Detail Keuangan belum tersedia")
                            },
                            onExportPdf = {
                                showInfoMessage("Fitur Export PDF menunggu modul export")
                            }
                        )
                    }
                    item(key = "best_selling") {
                        BestSellingSection(items = uiState.bestSellingItems)
                    }
                    item(key = "sales_report") {
                        SalesReportsSection(
                            salesReport = uiState.salesReport,
                            onSelectDateFilter = onSelectSalesDateFilter,
                            onSelectPaymentMethod = onSelectPaymentMethod
                        )
                    }
                    item(key = "stock_alerts") {
                        StockAlertsSection(lowStockItems = uiState.lowStockItems)
                    }
                    item(key = "expiring_items") {
                        ExpiringItemsSection(expiringItems = uiState.expiringItems)
                    }
                }
            }
        }
    }
}

@Composable
private fun TodaySalesSummary(
    todayRevenue: Long,
    todayTransactions: Long
) {
    DashboardSectionCard(title = "Ringkasan Penjualan Hari Ini") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Omzet Hari Ini",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatRupiah(todayRevenue),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Transaksi",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$todayTransactions",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (todayTransactions == 0L) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Belum ada transaksi selesai hari ini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfitAndLossSection(
    selectedPeriod: ProfitPeriod,
    profitOverview: ProfitOverviewUiState,
    onSelectPeriod: (ProfitPeriod) -> Unit,
    onViewFinanceDetail: () -> Unit,
    onExportPdf: () -> Unit
) {
    val periods = ProfitPeriod.entries
    val selectedTabIndex = periods.indexOf(selectedPeriod).coerceAtLeast(0)

    DashboardSectionCard(title = "Overview Keuntungan (Laba & Rugi)") {
        PrimaryTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            periods.forEach { period ->
                Tab(
                    selected = period == selectedPeriod,
                    onClick = { onSelectPeriod(period) },
                    text = {
                        Text(
                            text = period.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }

        MetricRow(
            label = "Omzet",
            value = formatRupiah(profitOverview.omzet),
            valueColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        MetricRow(
            label = "Total HPP",
            value = formatRupiah(profitOverview.totalHpp),
            valueColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

        MetricRow(
            label = "Laba Kotor",
            value = formatRupiah(profitOverview.labaKotor),
            fontWeight = FontWeight.SemiBold,
            valueColor = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        MetricRow(
            label = "Pengeluaran",
            value = formatRupiah(profitOverview.pengeluaran),
            fontWeight = FontWeight.SemiBold,
            valueColor = if (profitOverview.pengeluaran > 0L) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Laba Bersih",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatRupiah(profitOverview.labaBersih),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (profitOverview.labaBersih >= 0L) {
                    ProfitPositiveGreen
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }

        if (profitOverview.omzet == 0L && profitOverview.pengeluaran == 0L) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Belum ada transaksi atau pengeluaran pada periode ${selectedPeriod.label.lowercase(Locale.forLanguageTag("id-ID"))}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onViewFinanceDetail,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Detail Keuangan")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onExportPdf,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export PDF")
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String,
    valueColor: Color,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = fontWeight
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = fontWeight,
            color = valueColor
        )
    }
}

@Composable
private fun BestSellingSection(
    items: List<BarangTerlarisDenganNama>
) {
    DashboardSectionCard(title = "Barang Terlaris (Top 5)") {
        if (items.isEmpty()) {
            Text(
                text = "Belum ada data penjualan barang.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "#${index + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.namaBarang,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Terjual ${item.jumlahTerjual} ${item.satuanDasar}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatRupiah(item.totalPendapatan),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SalesReportsSection(
    salesReport: SalesReportUiState,
    onSelectDateFilter: (SalesDateFilter) -> Unit,
    onSelectPaymentMethod: (MetodeBayar?) -> Unit
) {
    var showAllTransactions by remember(
        salesReport.selectedDateFilter,
        salesReport.selectedPaymentMethod
    ) { mutableStateOf(false) }

    val paymentMethodOptions: List<Pair<String, MetodeBayar?>> = remember {
        listOf(
            "Semua" to null,
            "Tunai" to MetodeBayar.TUNAI,
            "QRIS" to MetodeBayar.QRIS,
            "Transfer" to MetodeBayar.TRANSFER
        )
    }

    DashboardSectionCard(title = "Laporan Penjualan") {
        Text(
            text = "Rentang Tanggal",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SalesDateFilter.entries.forEach { filter ->
                FilterChip(
                    selected = salesReport.selectedDateFilter == filter,
                    onClick = { onSelectDateFilter(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Metode Pembayaran",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            paymentMethodOptions.forEach { (label, method) ->
                FilterChip(
                    selected = salesReport.selectedPaymentMethod == method,
                    onClick = { onSelectPaymentMethod(method) },
                    label = { Text(label) }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Total Penjualan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRupiah(salesReport.totalOmzet),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Jumlah Nota",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${salesReport.totalTransactions} transaksi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (salesReport.transactions.isEmpty()) {
            Text(
                text = "Belum ada transaksi selesai untuk filter yang dipilih.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val visibleTransactions = if (showAllTransactions) {
                salesReport.transactions
            } else {
                salesReport.transactions.take(5)
            }

            visibleTransactions.forEachIndexed { index, transaksi ->
                TransactionSummaryRow(transaksi = transaksi)
                if (index < visibleTransactions.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                }
            }

            if (salesReport.transactions.size > 5) {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = { showAllTransactions = !showAllTransactions },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        if (showAllTransactions) {
                            "Tampilkan lebih sedikit"
                        } else {
                            "Lihat semua (${salesReport.transactions.size})"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionSummaryRow(transaksi: Transaksi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaksi.noNota,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${formatDateTime(transaksi.selesaiPada)} • ${transaksi.metodeBayar.name} • ${transaksi.namaKasir}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = formatRupiah(transaksi.total),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StockAlertsSection(lowStockItems: List<Barang>) {
    if (lowStockItems.isEmpty()) {
        EmptyStatusCard(
            title = "Peringatan Stok Menipis",
            message = "Semua stok barang terpantau aman."
        )
    } else {
        val alertLines = lowStockItems.map { barang ->
            val minStock = barang.stokMinimum ?: 0L
            if (barang.stok <= 0L) {
                "${barang.nama} - Stok habis (Min: $minStock ${barang.satuanDasar})"
            } else {
                "${barang.nama} - Sisa ${barang.stok} ${barang.satuanDasar} (Min: $minStock)"
            }
        }
        AlertListCard(
            title = "Peringatan Stok Menipis (${lowStockItems.size})",
            items = alertLines,
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

@Composable
private fun ExpiringItemsSection(expiringItems: List<BatchSegeraExpired>) {
    if (expiringItems.isEmpty()) {
        EmptyStatusCard(
            title = "Barang Segera Expired",
            message = "Tidak ada batch barang yang kadaluarsa dalam 7 hari ke depan."
        )
    } else {
        val alertLines = expiringItems.map { batch ->
            val statusText = formatExpiryStatus(batch.tglExpired)
            "${batch.namaBarang} - Sisa ${batch.jumlahSisa} ${batch.satuanDasar} ($statusText)"
        }
        AlertListCard(
            title = "Barang Segera Expired (${expiringItems.size})",
            items = alertLines,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun EmptyStatusCard(
    title: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

internal fun formatRupiah(amount: Long): String {
    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("id-ID")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    val absFormatted = formatter.format(abs(amount))
    return if (amount < 0L) "-Rp $absFormatted" else "Rp $absFormatted"
}

private fun formatDate(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(timestampMillis))
}

private fun formatDateTime(timestampMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(Date(timestampMillis))
}

private fun formatExpiryStatus(tglExpiredMillis: Long): String {
    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val expiryDayStart = Calendar.getInstance().apply {
        timeInMillis = tglExpiredMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val daysDiff = TimeUnit.MILLISECONDS.toDays(expiryDayStart - startOfToday)
    val dateStr = formatDate(tglExpiredMillis)

    return when {
        daysDiff < 0L -> "Sudah expired $dateStr"
        daysDiff == 0L -> "Expired hari ini"
        else -> "Expired $daysDiff hari lagi ($dateStr)"
    }
}

@Preview(showBackground = true)
@Composable
private fun OwnerDashboardScreenPreview() {
    val now = System.currentTimeMillis()
    Mpti_mobile_point_of_saleTheme {
        OwnerDashboardContent(
            uiState = OwnerDashboardUiState(
                isLoading = false,
                storeName = "Toko Maju Jaya",
                todayRevenue = 125000L,
                todayTransactions = 4L,
                selectedProfitPeriod = ProfitPeriod.DAILY,
                profitOverview = ProfitOverviewUiState(
                    omzet = 125000L,
                    totalHpp = 80000L,
                    labaKotor = 45000L,
                    pengeluaran = 15000L,
                    labaBersih = 30000L
                ),
                bestSellingItems = listOf(
                    BarangTerlarisDenganNama(
                        barangId = "1",
                        namaBarang = "Kopi Arabika 250g",
                        satuanDasar = "pcs",
                        jumlahTerjual = 12L,
                        totalPendapatan = 144000L
                    )
                ),
                lowStockItems = listOf(
                    Barang(
                        barangId = "1",
                        tokoId = "toko-1",
                        nama = "Gula Pasir 1kg",
                        satuanDasar = "pcs",
                        stok = 2L,
                        stokDiverifikasiPada = now,
                        stokMinimum = 5L
                    )
                ),
                expiringItems = listOf(
                    BatchSegeraExpired(
                        batchId = "b-1",
                        barangId = "2",
                        namaBarang = "Susu UHT 1L",
                        satuanDasar = "pcs",
                        jumlahSisa = 4L,
                        tglExpired = now + TimeUnit.DAYS.toMillis(2)
                    )
                ),
                salesReport = SalesReportUiState(
                    selectedDateFilter = SalesDateFilter.TODAY,
                    selectedPaymentMethod = null,
                    transactions = listOf(
                        Transaksi(
                            transaksiId = "tx-1",
                            tokoId = "toko-1",
                            kasirId = "k-1",
                            noNota = "INV-0001",
                            status = StatusTransaksi.SELESAI,
                            total = 24000L,
                            bayar = 25000L,
                            metodeBayar = MetodeBayar.TUNAI,
                            namaToko = "Toko Maju Jaya",
                            alamatToko = "Jl. Merdeka 1",
                            namaKasir = "Andi",
                            selesaiPada = now
                        )
                    ),
                    totalOmzet = 24000L,
                    totalTransactions = 1
                )
            ),
            onOpenDrawer = {},
            onSignOut = {},
            onSelectProfitPeriod = {},
            onSelectSalesDateFilter = {},
            onSelectPaymentMethod = {},
            onRetry = {}
        )
    }
}
