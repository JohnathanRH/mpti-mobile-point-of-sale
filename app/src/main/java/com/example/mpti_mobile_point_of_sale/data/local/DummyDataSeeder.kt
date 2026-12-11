package com.example.mpti_mobile_point_of_sale.data.local

import android.content.Context
import androidx.room.withTransaction
import java.util.concurrent.TimeUnit

/**
 * DUMMY DATA ONLY.
 * Remove this seeder and its startup call before deploying the app.
 *
 * Seed account password: 123456
 */
private data class DemoProductItem(
    val name: String,
    val unitName: String,
    val price: Long,
    val barcode: String?
)

object DummyDataSeeder {
    private const val PREFS_NAME = "dummy_data_seed"
    private const val KEY_SEEDED = "seeded_v2"

    private const val SHOP_ID = "dummy-toko-001"
    private const val OWNER_ID = "dummy-pemilik-001"
    private const val CASHIER_ID = "dummy-kasir-001"
    private const val PRODUCT_COFFEE_ID = "dummy-barang-kopi"
    private const val PRODUCT_TEA_ID = "dummy-barang-teh"
    private const val UNIT_COFFEE_ID = "dummy-satuan-kopi"
    private const val UNIT_TEA_ID = "dummy-satuan-teh"
    private const val CART_ID = "dummy-keranjang-001"
    private const val TRANSACTION_ID = "dummy-transaksi-001"
    private const val BATCH_ID = "dummy-batch-001"

    suspend fun seedIfMissing(context: Context, database: PosDatabase) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED, false)) return

        database.withTransaction {
            // DUMMY TABLE: toko
            database.tokoDao().insert(
                Toko(SHOP_ID, "Toko Contoh (DUMMY)", "Jl. Contoh No. 123", System.currentTimeMillis())
            )

            // DUMMY TABLE: pemilik
            database.pemilikDao().insert(
                Pemilik(
                    pemilikId = OWNER_ID,
                    tokoId = SHOP_ID,
                    nama = "Pemilik Dummy",
                    email = "pemilik.dummy@example.test",
                    nomorTelephone = "080000000001",
                    password = "123456",
                    pin = "123456"
                )
            )

            // DUMMY TABLES: kasir dan profile
            database.kasirDao().insert(
                Kasir(
                    kasirId = CASHIER_ID,
                    tokoId = SHOP_ID,
                    kodeReferalKasir = "DUMMY-REF-001",
                    password = "654321",
                    pin = "654321"
                )
            )
            database.profileDao().insert(
                Profile(
                    kasirId = CASHIER_ID,
                    nama = "Kasir Dummy",
                    alamat = "Jl. Contoh No. 123",
                    email = "kasir.dummy@example.test",
                    nomorTelephone = "080000000002"
                )
            )

            // DUMMY TABLE: langganan
            database.langgananDao().insert(
                Langganan(
                    tokoId = SHOP_ID,
                    paket = Paket.GRATIS,
                    berlakuSampai = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30),
                    diverifikasiPada = System.currentTimeMillis()
                )
            )

            // DUMMY TABLE: barang
            database.barangDao().insert(
                Barang(
                    barangId = PRODUCT_COFFEE_ID,
                    tokoId = SHOP_ID,
                    nama = "Kopi Contoh (DUMMY)",
                    satuanDasar = "pcs",
                    stok = 48,
                    stokDiverifikasiPada = System.currentTimeMillis(),
                    stokMinimum = 5
                )
            )
            database.barangDao().insert(
                Barang(
                    barangId = PRODUCT_TEA_ID,
                    tokoId = SHOP_ID,
                    nama = "Teh Contoh (DUMMY)",
                    satuanDasar = "pcs",
                    stok = 30,
                    stokDiverifikasiPada = System.currentTimeMillis(),
                    stokMinimum = 5
                )
            )

            // DUMMY TABLE: satuan_harga
            database.satuanHargaDao().insert(
                SatuanHarga(
                    satuanId = UNIT_COFFEE_ID,
                    barangId = PRODUCT_COFFEE_ID,
                    barcode = "DUMMY00000001",
                    namaSatuan = "Satuan",
                    isi = 1,
                    hargaJual = 12000,
                    hargaGrosir = 10000,
                    minQtyGrosir = 6,
                    isDasar = true
                )
            )
            database.satuanHargaDao().insert(
                SatuanHarga(
                    satuanId = UNIT_TEA_ID,
                    barangId = PRODUCT_TEA_ID,
                    barcode = "DUMMY00000002",
                    namaSatuan = "Satuan",
                    isi = 1,
                    hargaJual = 7000,
                    hargaGrosir = null,
                    minQtyGrosir = null,
                    isDasar = true
                )
            )

            // DUMMY TABLE: riwayat_harga
            database.riwayatHargaDao().insert(
                RiwayatHarga(
                    riwayatId = "dummy-riwayat-harga-001",
                    barangId = PRODUCT_COFFEE_ID,
                    pemilikId = OWNER_ID,
                    modalRupiah = 8000,
                    modalIsi = 1,
                    berlakuSejak = System.currentTimeMillis(),
                    dibuat = System.currentTimeMillis()
                )
            )

            // DUMMY TABLE: keranjang
            database.keranjangDao().insert(
                Keranjang(CART_ID, CASHIER_ID, System.currentTimeMillis(), System.currentTimeMillis())
            )

            // DUMMY TABLE: keranjang_item
            database.keranjangItemDao().insert(
                KeranjangItem(
                    itemId = "dummy-keranjang-item-001",
                    keranjangId = CART_ID,
                    barangId = PRODUCT_COFFEE_ID,
                    satuanId = UNIT_COFFEE_ID,
                    qty = 2,
                    harga = 12000
                )
            )

            // DUMMY TABLE: transaksi
            database.transaksiDao().insert(
                Transaksi(
                    transaksiId = TRANSACTION_ID,
                    tokoId = SHOP_ID,
                    kasirId = CASHIER_ID,
                    noNota = "DUMMY-0001",
                    status = StatusTransaksi.SELESAI,
                    total = 24000,
                    bayar = 25000,
                    metodeBayar = MetodeBayar.TUNAI,
                    namaToko = "Toko Contoh (DUMMY)",
                    alamatToko = "Jl. Contoh No. 123",
                    namaKasir = "Kasir Dummy",
                    selesaiPada = System.currentTimeMillis()
                )
            )

            // DUMMY TABLE: detail_transaksi
            database.detailTransaksiDao().insert(
                DetailTransaksi(
                    detailId = "dummy-detail-transaksi-001",
                    transaksiId = TRANSACTION_ID,
                    barangId = PRODUCT_COFFEE_ID,
                    satuanId = UNIT_COFFEE_ID,
                    namaBarang = "Kopi Contoh (DUMMY)",
                    namaSatuan = "Satuan",
                    isi = 1,
                    qty = 2,
                    harga = 12000,
                    subtotal = 24000,
                    hpp = 16000
                )
            )

            // DUMMY TABLE: nomor_nota
            database.nomorNotaDao().insert(
                NomorNota(kodePerangkat = "DUMMY-DEVICE-001", nomorTerakhir = 1)
            )

            // DUMMY TABLE: batch_stok
            database.batchStokDao().insert(
                BatchStok(
                    batchId = BATCH_ID,
                    barangId = PRODUCT_COFFEE_ID,
                    jumlahSisa = 48,
                    tglExpired = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(180),
                    dibuat = System.currentTimeMillis()
                )
            )

            // DUMMY TABLE: mutasi_stok
            database.mutasiStokDao().insert(
                MutasiStok(
                    mutasiId = "dummy-mutasi-stok-001",
                    barangId = PRODUCT_COFFEE_ID,
                    batchId = BATCH_ID,
                    transaksiId = TRANSACTION_ID,
                    kasirId = CASHIER_ID,
                    jenis = JenisMutasi.JUAL,
                    jumlah = -2,
                    nilaiModal = 16000,
                    alasan = "Penjualan contoh (DUMMY)",
                    dibuat = System.currentTimeMillis()
                )
            )

            // DUMMY TABLE: pengeluaran
            database.pengeluaranDao().insert(
                Pengeluaran(
                    pengeluaranId = "dummy-pengeluaran-001",
                    tokoId = SHOP_ID,
                    pemilikId = OWNER_ID,
                    tanggal = System.currentTimeMillis(),
                    kategori = "Operasional (DUMMY)",
                    nominal = 50000,
                    catatan = "Pengeluaran contoh untuk pengujian"
                )
            )

            // DUMMY TABLE: log_cadangan
            database.logCadanganDao().insert(
                LogCadangan(
                    cadanganId = "dummy-log-cadangan-001",
                    waktu = System.currentTimeMillis(),
                    status = StatusCadangan.BERHASIL,
                    ukuranByte = 1024,
                    pesanError = null
                )
            )
        }

        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    /**
     * DUMMY VISIBILITY ONLY: remove this function before deployment.
     * Adds visible demo products for the current cashier's shop in debug builds
     * when that shop has no products eligible for the cashier list.
     */
    suspend fun seedCashierProductsIfMissing(context: Context, database: PosDatabase, tokoId: String) {
        // DUMMY VISIBILITY ONLY: debug guard; remove with this helper before deployment.
        if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE == 0) return
        if (database.tokoDao().getById(tokoId) == null) return

        database.withTransaction {
            val now = System.currentTimeMillis()
            val demoProducts = listOf(
                DemoProductItem("TORA SUSU FULL CREAM 31G", "pcs", 1500L, "8996001402023"),
                DemoProductItem("INDOMIE GORENG 85G", "pcs", 3500L, "8994963003876"),
                DemoProductItem("OMBE AIR 600ML", "pcs", 2500L, "8997234230049"),
                DemoProductItem("KECAP SEDAP 275ML", "pcs", 8000L, "8998866608015"),
                DemoProductItem("TEH POCI VANILLA 25'S", "pcs", 6000L, "8886007811113")
            )
            demoProducts.forEach { item ->
                if (item.barcode != null &&
                    database.satuanHargaDao().cariByBarcode(item.barcode) != null
                ) {
                    return@forEach
                }
                val productId = java.util.UUID.randomUUID().toString()
                val unitId = java.util.UUID.randomUUID().toString()
                database.barangDao().insert(
                    Barang(
                        barangId = productId,
                        tokoId = tokoId,
                        nama = item.name,
                        satuanDasar = item.unitName,
                        stok = 20,
                        stokDiverifikasiPada = now,
                        stokMinimum = 3
                    )
                )
                database.satuanHargaDao().insert(
                    SatuanHarga(
                        satuanId = unitId,
                        barangId = productId,
                        barcode = item.barcode,
                        namaSatuan = item.unitName,
                        isi = 1,
                        hargaJual = item.price,
                        hargaGrosir = null,
                        minQtyGrosir = null,
                        isDasar = true,
                        aktif = true
                    )
                )
            }
        }
    }
}
