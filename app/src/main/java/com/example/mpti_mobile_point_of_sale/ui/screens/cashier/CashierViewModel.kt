package com.example.mpti_mobile_point_of_sale.ui.screens.cashier

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class CashierPaymentResult(
    val noNota: String,
    val total: Long,
    val amountPaid: Long,
    val change: Long,
    val method: MetodeBayar
)

data class CashierState(
    val products: List<BarangKasir> = emptyList(),
    val quantities: Map<String, Long> = emptyMap(),
    val cartPrices: Map<String, Long> = emptyMap(),
    val isReady: Boolean = false,
    val isPaying: Boolean = false,
    val paymentResult: CashierPaymentResult? = null,
    val message: String? = null
)

class CashierViewModel : ViewModel() {
    private val _state = MutableStateFlow(CashierState())
    val state: StateFlow<CashierState> = _state.asStateFlow()
    private val cartMutex = Mutex()
    private var database: PosDatabase? = null
    private var cashierId: String? = null
    private var tokoId: String? = null
    private var observeJob: Job? = null

    fun resetSession() {
        observeJob?.cancel()
        observeJob = null
        database = null
        cashierId = null
        tokoId = null
        _state.value = CashierState()
    }

    fun start(context: Context) {
        if (database != null) return
        val session = SessionManager(context)
        val activeCashierId = session.getAccountId() ?: return
        val activeTokoId = session.getTokoId() ?: return
        if (session.getAccountType() != JenisAkun.KASIR) return

        val db = PosDatabase.getDatabase(context)
        database = db
        cashierId = activeCashierId
        tokoId = activeTokoId

        observeJob = viewModelScope.launch {
            withContext(Dispatchers.IO) {
                // DUMMY VISIBILITY ONLY: remove this debug seed call before deployment.
                if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
                    DummyDataSeeder.seedCashierProductsIfMissing(context, db, activeTokoId)
                }
                if (db.keranjangDao().getByKasir(activeCashierId) == null) {
                    db.keranjangDao().insert(Keranjang(
                        kasirId = activeCashierId,
                        dibuat = System.currentTimeMillis(),
                        diperbarui = System.currentTimeMillis()
                    ))
                }
            }
            combine(
                db.barangDao().daftarUntukKasir(activeTokoId),
                db.keranjangDao().amatiDenganItem(activeCashierId)
            ) { products, cart ->
                val cartItems = cart?.items.orEmpty()
                val quantities = cartItems.associate { it.satuanId to it.qty }
                val prices = cartItems.associate { it.satuanId to it.harga }
                Triple(products, quantities, prices)
            }.collect { (products, quantities, prices) ->
                _state.update {
                    it.copy(products = products, quantities = quantities, cartPrices = prices, isReady = true)
                }
            }
        }
    }

    suspend fun addScannedBarcode(barcode: String): Boolean {
        val db = database ?: return false
        val activeCashierId = cashierId ?: return false

        return cartMutex.withLock {
            try {
                withContext(Dispatchers.IO) {
                    db.withTransaction {
                        val unit = db.satuanHargaDao().cariByBarcode(barcode)
                            ?: error("Barang tidak ditemukan")
                        val product = db.barangDao().getById(unit.barangId)
                            ?: error("Barang tidak ditemukan")

                        if (!product.aktif || !unit.aktif) error("Barang tidak dapat dijual")
                        if (unit.hargaJual <= 0L) error("Harga barang tidak valid")
                        if (unit.isi <= 0L) error("Satuan barang tidak valid")
                        if (product.stok <= 0L) error("Stok barang habis")

                        val cart = db.keranjangDao().getByKasir(activeCashierId)
                            ?: error("Keranjang tidak tersedia")
                        val existing = db.keranjangItemDao().cari(cart.keranjangId, unit.satuanId)
                        val nextQty = (existing?.qty ?: 0L) + 1L
                        val requiredStock = Math.multiplyExact(nextQty, unit.isi)
                        if (requiredStock > product.stok) {
                            error("Stok ${product.nama} tidak mencukupi untuk penambahan berikutnya")
                        }

                        if (existing == null) {
                            db.keranjangItemDao().insert(
                                KeranjangItem(
                                    keranjangId = cart.keranjangId,
                                    barangId = product.barangId,
                                    satuanId = unit.satuanId,
                                    qty = 1L,
                                    harga = unit.hargaJual
                                )
                            )
                        } else {
                            db.keranjangItemDao().update(
                                existing.copy(qty = nextQty, harga = unit.hargaJual)
                            )
                        }
                        db.keranjangDao().update(cart.copy(diperbarui = System.currentTimeMillis()))
                        product.nama to nextQty
                    }
                }.also { (name, quantity) ->
                    _state.update {
                        it.copy(message = "$name berhasil ditambahkan. Jumlah: $quantity")
                    }
                }
                true
            } catch (e: Exception) {
                _state.update {
                    it.copy(message = e.localizedMessage ?: "Barang tidak dapat ditambahkan")
                }
                false
            }
        }
    }

    fun changeQuantity(product: BarangKasir, delta: Long) {
        val db = database ?: return
        val activeCashierId = cashierId ?: return
        viewModelScope.launch {
            cartMutex.withLock {
                try {
                    withContext(Dispatchers.IO) {
                        db.withTransaction {
                            val currentProduct = db.barangDao().getById(product.barangId)
                                ?: error("Barang sudah tidak tersedia")
                            val cart = db.keranjangDao().getByKasir(activeCashierId)
                                ?: error("Keranjang tidak tersedia")
                            val existing = db.keranjangItemDao().cari(cart.keranjangId, product.satuanId)
                            val oldQty = existing?.qty ?: 0L
                            val nextQty = (oldQty + delta).coerceAtLeast(0L)
                            if (nextQty * product.isi > currentProduct.stok) {
                                error("Jumlah melebihi stok yang tersedia")
                            }
                            when {
                                nextQty == 0L && existing != null -> db.keranjangItemDao().delete(existing.itemId)
                                existing != null -> db.keranjangItemDao().update(existing.copy(qty = nextQty))
                                nextQty > 0 -> db.keranjangItemDao().insert(
                                    KeranjangItem(
                                        keranjangId = cart.keranjangId,
                                        barangId = product.barangId,
                                        satuanId = product.satuanId,
                                        qty = nextQty,
                                        harga = product.hargaJual
                                    )
                                )
                            }
                            db.keranjangDao().update(cart.copy(diperbarui = System.currentTimeMillis()))
                        }
                    }
                    _state.update { it.copy(message = null) }
                } catch (e: Exception) {
                    _state.update { it.copy(message = e.localizedMessage ?: "Tidak dapat mengubah jumlah") }
                }
            }
        }
    }

    suspend fun pay(method: MetodeBayar, amountPaid: Long): Boolean {
        val db = database ?: return false
        val activeCashierId = cashierId ?: return false
        val activeTokoId = tokoId ?: return false

        return cartMutex.withLock {
            if (_state.value.isPaying || _state.value.paymentResult != null) return@withLock false
            _state.update { it.copy(isPaying = true, message = null) }

            try {
                val result = withContext(Dispatchers.IO) {
                    db.withTransaction {
                        val cart = db.keranjangDao().getByKasir(activeCashierId)
                            ?: error("Keranjang tidak tersedia")
                        val items = db.keranjangItemDao().daftarByKeranjang(cart.keranjangId)
                        if (items.isEmpty()) error("Keranjang masih kosong")

                        val total = items.sumOf { it.qty * it.harga }
                        if (amountPaid < total) error("Uang pembayaran belum mencukupi")
                        if (amountPaid < 0L) error("Nominal pembayaran tidak valid")

                        val now = System.currentTimeMillis()
                        val transactionId = java.util.UUID.randomUUID().toString()
                        val shop = db.tokoDao().getById(activeTokoId)
                            ?: error("Data toko tidak ditemukan")
                        val profile = db.profileDao().getByKasirId(activeCashierId)
                        val checkedItems = items.map { item ->
                            val product = db.barangDao().getById(item.barangId)
                                ?: error("Barang tidak ditemukan")
                            val unit = db.satuanHargaDao().getById(item.satuanId)
                                ?: error("Satuan harga tidak ditemukan")
                            if (!product.aktif || item.qty * unit.isi > product.stok) {
                                error("Stok ${product.nama} tidak mencukupi")
                            }
                            Triple(item, product, unit)
                        }

                        db.transaksiDao().insert(
                            Transaksi(
                                transaksiId = transactionId,
                                tokoId = activeTokoId,
                                kasirId = activeCashierId,
                                noNota = "POS-$now-${transactionId.take(8)}",
                                status = StatusTransaksi.SELESAI,
                                total = total,
                                bayar = amountPaid,
                                metodeBayar = method,
                                namaToko = shop.namaToko,
                                alamatToko = shop.alamat,
                                namaKasir = profile?.nama ?: "Kasir",
                                selesaiPada = now
                            )
                        )
                        db.detailTransaksiDao().insertBanyak(
                            checkedItems.map { (item, product, unit) ->
                                DetailTransaksi(
                                    transaksiId = transactionId,
                                    barangId = product.barangId,
                                    satuanId = unit.satuanId,
                                    namaBarang = product.nama,
                                    namaSatuan = unit.namaSatuan,
                                    isi = unit.isi,
                                    qty = item.qty,
                                    harga = item.harga,
                                    subtotal = item.qty * item.harga,
                                    hpp = null
                                )
                            }
                        )
                        checkedItems.forEach { (item, product, unit) ->
                            val soldBaseUnits = item.qty * unit.isi
                            db.barangDao().ubahStokDenganSelisih(product.barangId, -soldBaseUnits)
                            db.mutasiStokDao().insert(
                                MutasiStok(
                                    barangId = product.barangId,
                                    batchId = null,
                                    transaksiId = transactionId,
                                    kasirId = activeCashierId,
                                    jenis = JenisMutasi.JUAL,
                                    jumlah = -soldBaseUnits,
                                    nilaiModal = null,
                                    alasan = "Penjualan POS",
                                    dibuat = now
                                )
                            )
                            db.keranjangItemDao().delete(item.itemId)
                        }
                        db.keranjangDao().update(cart.copy(diperbarui = now))

                        CashierPaymentResult(
                            noNota = "POS-$now-${transactionId.take(8)}",
                            total = total,
                            amountPaid = amountPaid,
                            change = amountPaid - total,
                            method = method
                        )
                    }
                }
                _state.update { it.copy(isPaying = false, paymentResult = result, message = null) }
                true
            } catch (e: Exception) {
                _state.update {
                    it.copy(isPaying = false, message = e.localizedMessage ?: "Pembayaran gagal")
                }
                false
            }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(message = null) }
    }

    fun clearPaymentResult() {
        _state.update { it.copy(paymentResult = null, message = null, isPaying = false) }
    }
}
