package com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.Barang
import com.example.mpti_mobile_point_of_sale.data.local.BarangTerlarisDenganNama
import com.example.mpti_mobile_point_of_sale.data.local.BatchSegeraExpired
import com.example.mpti_mobile_point_of_sale.data.local.MetodeBayar
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.StatusTransaksi
import com.example.mpti_mobile_point_of_sale.data.local.Transaksi
import java.util.Calendar
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class ProfitPeriod(val label: String) {
    DAILY("Hari Ini"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan")
}

enum class SalesDateFilter(val label: String) {
    TODAY("Hari Ini"),
    THIS_WEEK("Minggu Ini"),
    THIS_MONTH("Bulan Ini")
}

data class ProfitOverviewUiState(
    val omzet: Long = 0L,
    val totalHpp: Long = 0L,
    val labaKotor: Long = 0L,
    val pengeluaran: Long = 0L,
    val labaBersih: Long = 0L
)

data class SalesReportUiState(
    val selectedDateFilter: SalesDateFilter = SalesDateFilter.TODAY,
    val selectedPaymentMethod: MetodeBayar? = null,
    val transactions: List<Transaksi> = emptyList(),
    val totalOmzet: Long = 0L,
    val totalTransactions: Int = 0
)

data class OwnerDashboardUiState(
    val isLoading: Boolean = true,
    val storeName: String = "Dashboard Toko",
    val todayRevenue: Long = 0L,
    val todayTransactions: Long = 0L,
    val selectedProfitPeriod: ProfitPeriod = ProfitPeriod.DAILY,
    val profitOverview: ProfitOverviewUiState = ProfitOverviewUiState(),
    val bestSellingItems: List<BarangTerlarisDenganNama> = emptyList(),
    val lowStockItems: List<Barang> = emptyList(),
    val expiringItems: List<BatchSegeraExpired> = emptyList(),
    val salesReport: SalesReportUiState = SalesReportUiState(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val db = PosDatabase.getDatabase(application)

    private val _selectedProfitPeriod = MutableStateFlow(ProfitPeriod.DAILY)
    private val _selectedSalesDateFilter = MutableStateFlow(SalesDateFilter.TODAY)
    private val _selectedPaymentMethod = MutableStateFlow<MetodeBayar?>(null)

    private val _uiState = MutableStateFlow(OwnerDashboardUiState())
    val uiState: StateFlow<OwnerDashboardUiState> = _uiState.asStateFlow()

    private var dashboardJob: Job? = null

    init {
        loadDashboardData()
    }

    fun selectProfitPeriod(period: ProfitPeriod) {
        _selectedProfitPeriod.value = period
    }

    fun selectSalesDateFilter(filter: SalesDateFilter) {
        _selectedSalesDateFilter.value = filter
    }

    fun selectPaymentMethod(method: MetodeBayar?) {
        _selectedPaymentMethod.value = method
    }

    fun refresh() {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        dashboardJob?.cancel()
        val tokoId = sessionManager.getTokoId()
        if (tokoId.isNullOrBlank()) {
            _uiState.value = OwnerDashboardUiState(
                isLoading = false,
                errorMessage = "Sesi toko aktif tidak ditemukan. Silakan masuk kembali."
            )
            return
        }

        dashboardJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val (todayStart, todayEnd) = getTodayRange()
            val expiryThreshold = getExpiryThresholdMillis()

            val storeNameFlow = db.tokoDao().amati(tokoId).map { toko ->
                toko?.namaToko ?: "Dashboard Toko"
            }

            val todaySummaryFlow = combine(
                db.transaksiDao().amatiTotalByToko(tokoId, todayStart, todayEnd),
                db.transaksiDao().amatiJumlahNotaByToko(tokoId, todayStart, todayEnd)
            ) { revenue, transactionCount ->
                revenue to transactionCount
            }

            val profitFlow = _selectedProfitPeriod.flatMapLatest { period ->
                val (startMillis, endMillis) = getDateRangeForProfitPeriod(period)
                combine(
                    db.transaksiDao().amatiTotalByToko(tokoId, startMillis, endMillis),
                    db.detailTransaksiDao().amatiTotalHppByToko(tokoId, startMillis, endMillis),
                    db.pengeluaranDao().amatiTotalRentang(tokoId, startMillis, endMillis)
                ) { omzet, totalHpp, pengeluaran ->
                    val labaKotor = omzet - totalHpp
                    val labaBersih = labaKotor - pengeluaran
                    period to ProfitOverviewUiState(
                        omzet = omzet,
                        totalHpp = totalHpp,
                        labaKotor = labaKotor,
                        pengeluaran = pengeluaran,
                        labaBersih = labaBersih
                    )
                }
            }

            val inventoryFlow = combine(
                db.detailTransaksiDao().barangTerlarisByToko(tokoId, limit = 5),
                db.barangDao().stokMenipis(tokoId),
                db.batchStokDao().segeraExpiredByToko(tokoId, expiryThreshold)
            ) { bestSelling, lowStock, expiring ->
                Triple(bestSelling, lowStock, expiring)
            }

            val salesReportFlow = combine(
                _selectedSalesDateFilter,
                _selectedPaymentMethod
            ) { dateFilter, paymentMethod ->
                dateFilter to paymentMethod
            }.flatMapLatest { (dateFilter, paymentMethod) ->
                val (startMillis, endMillis) = getDateRangeForSalesFilter(dateFilter)
                db.transaksiDao()
                    .daftar(
                        mulai = startMillis,
                        sampai = endMillis,
                        status = StatusTransaksi.SELESAI,
                        metode = paymentMethod
                    )
                    .map { transactions ->
                        val storeTransactions = transactions.filter { it.tokoId == tokoId }
                        SalesReportUiState(
                            selectedDateFilter = dateFilter,
                            selectedPaymentMethod = paymentMethod,
                            transactions = storeTransactions,
                            totalOmzet = storeTransactions.sumOf { it.total },
                            totalTransactions = storeTransactions.size
                        )
                    }
            }

            combine(
                storeNameFlow,
                todaySummaryFlow,
                profitFlow,
                inventoryFlow,
                salesReportFlow
            ) { storeName, todaySummary, profitData, inventoryData, salesReport ->
                OwnerDashboardUiState(
                    isLoading = false,
                    storeName = storeName,
                    todayRevenue = todaySummary.first,
                    todayTransactions = todaySummary.second,
                    selectedProfitPeriod = profitData.first,
                    profitOverview = profitData.second,
                    bestSellingItems = inventoryData.first,
                    lowStockItems = inventoryData.second,
                    expiringItems = inventoryData.third,
                    salesReport = salesReport,
                    errorMessage = null
                )
            }
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Gagal memuat data dashboard."
                    )
                }
                .collectLatest { state ->
                    _uiState.value = state
                }
        }
    }

    private fun getDateRangeForProfitPeriod(period: ProfitPeriod): Pair<Long, Long> =
        when (period) {
            ProfitPeriod.DAILY -> getTodayRange()
            ProfitPeriod.WEEKLY -> getThisWeekRange()
            ProfitPeriod.MONTHLY -> getThisMonthRange()
        }

    private fun getDateRangeForSalesFilter(filter: SalesDateFilter): Pair<Long, Long> =
        when (filter) {
            SalesDateFilter.TODAY -> getTodayRange()
            SalesDateFilter.THIS_WEEK -> getThisWeekRange()
            SalesDateFilter.THIS_MONTH -> getThisMonthRange()
        }

    private fun getTodayRange(): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return start.timeInMillis to end.timeInMillis
    }

    private fun getThisWeekRange(): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysSinceMonday = (dayOfWeek - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 7)
        }
        return start.timeInMillis to end.timeInMillis
    }

    private fun getThisMonthRange(): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }
        return start.timeInMillis to end.timeInMillis
    }

    private fun getExpiryThresholdMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
            add(Calendar.DAY_OF_YEAR, EXPIRY_WARNING_DAYS)
        }.timeInMillis
    }

    companion object {
        private const val EXPIRY_WARNING_DAYS = 7
    }
}
