package com.example.mpti_mobile_point_of_sale.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class JenisAkun { PEMILIK, KASIR }
enum class Paket { GRATIS, PREMIUM }
enum class StatusTransaksi { SELESAI, BATAL }
enum class MetodeBayar { TUNAI, QRIS, TRANSFER }
enum class JenisMutasi { AWAL, MASUK, JUAL, BATAL_JUAL, RUSAK, PENYESUAIAN, OPNAME }
enum class StatusCadangan { BERHASIL, GAGAL }

class PosConverters {
    @TypeConverter fun fromJenisAkun(v: JenisAkun) = v.name
    @TypeConverter fun toJenisAkun(v: String) = JenisAkun.valueOf(v)
    @TypeConverter fun fromPaket(v: Paket) = v.name
    @TypeConverter fun toPaket(v: String) = Paket.valueOf(v)
    @TypeConverter fun fromStatus(v: StatusTransaksi) = v.name
    @TypeConverter fun toStatus(v: String) = StatusTransaksi.valueOf(v)
    @TypeConverter fun fromMetode(v: MetodeBayar) = v.name
    @TypeConverter fun toMetode(v: String) = MetodeBayar.valueOf(v)
    @TypeConverter fun fromJenis(v: JenisMutasi) = v.name
    @TypeConverter fun toJenis(v: String) = JenisMutasi.valueOf(v)
    @TypeConverter fun fromCadangan(v: StatusCadangan) = v.name
    @TypeConverter fun toCadangan(v: String) = StatusCadangan.valueOf(v)
}

// =============================================================================
// ENTITIES
// =============================================================================

@Entity(tableName = "toko")
data class Toko(
    @PrimaryKey
    @ColumnInfo(name = "toko_id")
    val tokoId: String = "",

    @ColumnInfo(name = "nama_toko")
    val namaToko: String,

    val alamat: String,
    val dibuat: Long
)

@Entity(
    tableName = "pemilik",
    foreignKeys = [ForeignKey(entity = Toko::class, parentColumns = ["toko_id"], childColumns = ["toko_id"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["toko_id"], unique = true)]
)
data class Pemilik(
    @PrimaryKey @ColumnInfo(name = "pemilik_id") val pemilikId: String = "",
    @ColumnInfo(name = "toko_id") val tokoId: String,
    val nama: String,
    val email: String?,
    @ColumnInfo(name = "nomor_telephone") val nomorTelephone: String?,
    val password: String?,
    val pin: String?
)

@Entity(
    tableName = "kasir",
    foreignKeys = [ForeignKey(entity = Toko::class, parentColumns = ["toko_id"], childColumns = ["toko_id"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["toko_id"]), Index(value = ["kode_referal_kasir"], unique = true)]
)
data class Kasir(
    @PrimaryKey @ColumnInfo(name = "kasir_id") val kasirId: String = "",
    @ColumnInfo(name = "toko_id") val tokoId: String,
    @ColumnInfo(name = "kode_referal_kasir") val kodeReferalKasir: String,
    val password: String?,
    val pin: String?
)

@Entity(
    tableName = "profile",
    foreignKeys = [ForeignKey(entity = Kasir::class, parentColumns = ["kasir_id"], childColumns = ["kasir_id"], onDelete = ForeignKey.RESTRICT)]
)
data class Profile(
    @PrimaryKey @ColumnInfo(name = "kasir_id") val kasirId: String,
    val nama: String,
    val alamat: String,
    val email: String?,
    @ColumnInfo(name = "nomor_telephone") val nomorTelephone: String?
)

@Entity(
    tableName = "langganan",
    foreignKeys = [
        ForeignKey(
            entity = Toko::class,
            parentColumns = ["toko_id"],
            childColumns = ["toko_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class Langganan(
    @PrimaryKey
    @ColumnInfo(name = "toko_id")
    val tokoId: String,

    val paket: Paket = Paket.GRATIS,

    @ColumnInfo(name = "berlaku_sampai")
    val berlakuSampai: Long?,

    @ColumnInfo(name = "diverifikasi_pada")
    val diverifikasiPada: Long?
)

@Entity(
    tableName = "barang",
    foreignKeys = [
        ForeignKey(
            entity = Toko::class,
            parentColumns = ["toko_id"],
            childColumns = ["toko_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["toko_id", "aktif", "nama"])
    ]
)
data class Barang(
    @PrimaryKey
    @ColumnInfo(name = "barang_id")
    val barangId: String = "",

    @ColumnInfo(name = "toko_id")
    val tokoId: String,

    val nama: String,

    @ColumnInfo(name = "satuan_dasar")
    val satuanDasar: String,

    val stok: Long = 0,

    @ColumnInfo(name = "stok_diverifikasi_pada")
    val stokDiverifikasiPada: Long?,

    @ColumnInfo(name = "stok_minimum")
    val stokMinimum: Long?,

    @ColumnInfo(name = "stok_menipis_diberitahu")
    val stokMenipisDiberitahu: Boolean = false,

    val aktif: Boolean = true
)

@Entity(
    tableName = "satuan_harga",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["barang_id"]),
        Index(value = ["barcode"], unique = true),
        Index(value = ["barang_id", "nama_satuan"], unique = true)
    ]
)
data class SatuanHarga(
    @PrimaryKey
    @ColumnInfo(name = "satuan_id")
    val satuanId: String = "",

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    val barcode: String?,

    @ColumnInfo(name = "nama_satuan")
    val namaSatuan: String,

    val isi: Long,

    @ColumnInfo(name = "harga_jual")
    val hargaJual: Long,

    @ColumnInfo(name = "harga_grosir")
    val hargaGrosir: Long?,

    @ColumnInfo(name = "min_qty_grosir")
    val minQtyGrosir: Long?,

    @ColumnInfo(name = "is_dasar")
    val isDasar: Boolean,

    val aktif: Boolean = true
)

@Entity(
    tableName = "riwayat_harga",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(entity = Pemilik::class, parentColumns = ["pemilik_id"], childColumns = ["pemilik_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["barang_id", "berlaku_sejak"]),
        Index(value = ["pemilik_id"])
    ]
)
data class RiwayatHarga(
    @PrimaryKey
    @ColumnInfo(name = "riwayat_id")
    val riwayatId: String = "",

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "pemilik_id")
    val pemilikId: String,

    @ColumnInfo(name = "modal_rupiah")
    val modalRupiah: Long,

    @ColumnInfo(name = "modal_isi")
    val modalIsi: Long,

    @ColumnInfo(name = "berlaku_sejak")
    val berlakuSejak: Long,

    val dibuat: Long
)

@Entity(
    tableName = "keranjang",
    foreignKeys = [
        ForeignKey(entity = Kasir::class, parentColumns = ["kasir_id"], childColumns = ["kasir_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["kasir_id"], unique = true)
    ]
)
data class Keranjang(
    @PrimaryKey
    @ColumnInfo(name = "keranjang_id")
    val keranjangId: String = "",

    @ColumnInfo(name = "kasir_id")
    val kasirId: String,

    val dibuat: Long,
    val diperbarui: Long
)

@Entity(
    tableName = "keranjang_item",
    foreignKeys = [
        ForeignKey(
            entity = Keranjang::class,
            parentColumns = ["keranjang_id"],
            childColumns = ["keranjang_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SatuanHarga::class,
            parentColumns = ["satuan_id"],
            childColumns = ["satuan_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["keranjang_id", "satuan_id"], unique = true),
        Index(value = ["barang_id"]),
        Index(value = ["satuan_id"])
    ]
)
data class KeranjangItem(
    @PrimaryKey
    @ColumnInfo(name = "item_id")
    val itemId: String = "",

    @ColumnInfo(name = "keranjang_id")
    val keranjangId: String,

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "satuan_id")
    val satuanId: String,

    val qty: Long,
    val harga: Long
)

@Entity(
    tableName = "transaksi",
    foreignKeys = [
        ForeignKey(
            entity = Toko::class,
            parentColumns = ["toko_id"],
            childColumns = ["toko_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(entity = Kasir::class, parentColumns = ["kasir_id"], childColumns = ["kasir_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["no_nota"], unique = true),
        Index(value = ["status", "selesai_pada"]),
        Index(value = ["toko_id"]),
        Index(value = ["kasir_id"])
    ]
)
data class Transaksi(
    @PrimaryKey
    @ColumnInfo(name = "transaksi_id")
    val transaksiId: String = "",

    @ColumnInfo(name = "toko_id")
    val tokoId: String,

    @ColumnInfo(name = "kasir_id")
    val kasirId: String,

    @ColumnInfo(name = "no_nota")
    val noNota: String,

    val status: StatusTransaksi,
    val total: Long,
    val bayar: Long,

    @ColumnInfo(name = "metode_bayar")
    val metodeBayar: MetodeBayar,

    @ColumnInfo(name = "nama_toko")
    val namaToko: String,

    @ColumnInfo(name = "alamat_toko")
    val alamatToko: String,

    @ColumnInfo(name = "nama_kasir")
    val namaKasir: String,

    @ColumnInfo(name = "selesai_pada")
    val selesaiPada: Long
)

@Entity(
    tableName = "detail_transaksi",
    foreignKeys = [
        ForeignKey(
            entity = Transaksi::class,
            parentColumns = ["transaksi_id"],
            childColumns = ["transaksi_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SatuanHarga::class,
            parentColumns = ["satuan_id"],
            childColumns = ["satuan_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaksi_id"]),
        Index(value = ["barang_id"]),
        Index(value = ["satuan_id"])
    ]
)
data class DetailTransaksi(
    @PrimaryKey
    @ColumnInfo(name = "detail_id")
    val detailId: String = "",

    @ColumnInfo(name = "transaksi_id")
    val transaksiId: String,

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "satuan_id")
    val satuanId: String,

    @ColumnInfo(name = "nama_barang")
    val namaBarang: String,

    @ColumnInfo(name = "nama_satuan")
    val namaSatuan: String,

    val isi: Long,
    val qty: Long,
    val harga: Long,
    val subtotal: Long,
    val hpp: Long?
)

@Entity(tableName = "nomor_nota")
data class NomorNota(
    @PrimaryKey
    @ColumnInfo(name = "kode_perangkat")
    val kodePerangkat: String,

    @ColumnInfo(name = "nomor_terakhir")
    val nomorTerakhir: Long = 0
)

@Entity(
    tableName = "batch_stok",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["barang_id", "tgl_expired"]),
        Index(value = ["tgl_expired"])
    ]
)
data class BatchStok(
    @PrimaryKey
    @ColumnInfo(name = "batch_id")
    val batchId: String = "",

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "jumlah_sisa")
    val jumlahSisa: Long,

    @ColumnInfo(name = "tgl_expired")
    val tglExpired: Long,

    val dibuat: Long
)

@Entity(
    tableName = "mutasi_stok",
    foreignKeys = [
        ForeignKey(
            entity = Barang::class,
            parentColumns = ["barang_id"],
            childColumns = ["barang_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = BatchStok::class,
            parentColumns = ["batch_id"],
            childColumns = ["batch_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Transaksi::class,
            parentColumns = ["transaksi_id"],
            childColumns = ["transaksi_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(entity = Kasir::class, parentColumns = ["kasir_id"], childColumns = ["kasir_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["barang_id", "dibuat"]),
        Index(value = ["batch_id"]),
        Index(value = ["transaksi_id"]),
        Index(value = ["kasir_id"])
    ]
)
data class MutasiStok(
    @PrimaryKey
    @ColumnInfo(name = "mutasi_id")
    val mutasiId: String = "",

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "batch_id")
    val batchId: String?,

    @ColumnInfo(name = "transaksi_id")
    val transaksiId: String?,

    @ColumnInfo(name = "kasir_id")
    val kasirId: String,

    val jenis: JenisMutasi,
    val jumlah: Long,

    @ColumnInfo(name = "nilai_modal")
    val nilaiModal: Long?,

    val alasan: String?,
    val dibuat: Long
)

@Entity(
    tableName = "pengeluaran",
    foreignKeys = [
        ForeignKey(
            entity = Toko::class,
            parentColumns = ["toko_id"],
            childColumns = ["toko_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(entity = Pemilik::class, parentColumns = ["pemilik_id"], childColumns = ["pemilik_id"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [
        Index(value = ["toko_id", "tanggal"]),
        Index(value = ["pemilik_id"])
    ]
)
data class Pengeluaran(
    @PrimaryKey
    @ColumnInfo(name = "pengeluaran_id")
    val pengeluaranId: String = "",

    @ColumnInfo(name = "toko_id")
    val tokoId: String,

    @ColumnInfo(name = "pemilik_id")
    val pemilikId: String,

    val tanggal: Long,
    val kategori: String,
    val nominal: Long,
    val catatan: String?,
    val dihapus: Boolean = false
)

@Entity(
    tableName = "log_cadangan",
    indices = [
        Index(value = ["status", "waktu"])
    ]
)
data class LogCadangan(
    @PrimaryKey
    @ColumnInfo(name = "cadangan_id")
    val cadanganId: String = "",

    val waktu: Long,
    val status: StatusCadangan,

    @ColumnInfo(name = "ukuran_byte")
    val ukuranByte: Long?,

    @ColumnInfo(name = "pesan_error")
    val pesanError: String?
)

// =============================================================================
// RELATIONS & POJOS
// =============================================================================

data class KeranjangDenganItem(
    @Embedded
    val keranjang: Keranjang,

    @Relation(
        parentColumn = "keranjang_id",
        entityColumn = "keranjang_id"
    )
    val items: List<KeranjangItem>
)

data class TransaksiDenganDetail(
    @Embedded
    val transaksi: Transaksi,

    @Relation(
        parentColumn = "transaksi_id",
        entityColumn = "transaksi_id"
    )
    val detail: List<DetailTransaksi>
)

data class BarangTerlaris(
    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "jumlah_terjual")
    val jumlahTerjual: Long
)

data class BarangTerlarisDenganNama(
    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "nama_barang")
    val namaBarang: String,

    @ColumnInfo(name = "satuan_dasar")
    val satuanDasar: String,

    @ColumnInfo(name = "jumlah_terjual")
    val jumlahTerjual: Long,

    @ColumnInfo(name = "total_pendapatan")
    val totalPendapatan: Long
)

data class BatchSegeraExpired(
    @ColumnInfo(name = "batch_id")
    val batchId: String,

    @ColumnInfo(name = "barang_id")
    val barangId: String,

    @ColumnInfo(name = "nama_barang")
    val namaBarang: String,

    @ColumnInfo(name = "satuan_dasar")
    val satuanDasar: String,

    @ColumnInfo(name = "jumlah_sisa")
    val jumlahSisa: Long,

    @ColumnInfo(name = "tgl_expired")
    val tglExpired: Long
)

data class BarangKasir(
    val barangId: String,
    val nama: String,
    val stok: Long,
    val satuanId: String,
    val namaSatuan: String,
    val isi: Long,
    val hargaJual: Long,
    val barcode: String? = null
)

data class TokoDenganPemilik(
    @Embedded val toko: Toko,
    @Relation(parentColumn = "toko_id", entityColumn = "toko_id")
    val pemilik: Pemilik?
)

data class TokoDenganKasir(
    @Embedded val toko: Toko,
    @Relation(parentColumn = "toko_id", entityColumn = "toko_id")
    val kasir: List<Kasir>
)

data class KasirDenganProfile(
    @Embedded val kasir: Kasir,
    @Relation(parentColumn = "kasir_id", entityColumn = "kasir_id")
    val profile: Profile?
)

// =============================================================================
// DATA ACCESS OBJECTS (DAOs)
// =============================================================================

@Dao
interface TokoDao {
    @Insert
    suspend fun _insert(value: Toko)

    suspend fun insert(value: Toko): String {
        val id = value.tokoId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(tokoId = id))
        return id
    }

    @Query("SELECT * FROM toko WHERE toko_id = :id")
    suspend fun getById(id: String): Toko?

    @Update
    suspend fun update(value: Toko)

    @Query("SELECT * FROM toko WHERE toko_id = :id")
    fun amati(id: String): Flow<Toko?>

    @Transaction
    @Query("SELECT * FROM toko WHERE toko_id = :id")
    fun amatiDenganPemilik(id: String): Flow<TokoDenganPemilik?>

    @Transaction
    @Query("SELECT * FROM toko WHERE toko_id = :id")
    fun amatiDenganKasir(id: String): Flow<TokoDenganKasir?>
}

@Dao
interface PemilikDao {
    @Insert suspend fun _insert(value: Pemilik)
    suspend fun insert(value: Pemilik): String {
        val id = value.pemilikId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(pemilikId = id))
        return id
    }
    @Query("SELECT * FROM pemilik WHERE pemilik_id = :id") suspend fun getById(id: String): Pemilik?
    @Update suspend fun update(value: Pemilik)
    @Query("SELECT * FROM pemilik WHERE toko_id = :tokoId LIMIT 1") suspend fun getByTokoId(tokoId: String): Pemilik?
    @Query("SELECT * FROM pemilik WHERE email = :email LIMIT 1") suspend fun findByEmail(email: String): Pemilik?
    @Query("SELECT * FROM pemilik WHERE nomor_telephone = :nomor LIMIT 1") suspend fun findByNomorTelephone(nomor: String): Pemilik?
}

@Dao
interface KasirDao {
    @Insert suspend fun _insert(value: Kasir)
    suspend fun insert(value: Kasir): String {
        val id = value.kasirId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(kasirId = id))
        return id
    }
    @Query("SELECT * FROM kasir WHERE kasir_id = :id") suspend fun getById(id: String): Kasir?
    @Update suspend fun update(value: Kasir)
    @Query("SELECT * FROM kasir WHERE toko_id = :tokoId ORDER BY kode_referal_kasir") fun amatiByToko(tokoId: String): Flow<List<Kasir>>
    @Query("SELECT * FROM kasir WHERE kode_referal_kasir = :kode LIMIT 1") suspend fun findByKodeReferal(kode: String): Kasir?
    @Transaction
    @Query("SELECT * FROM kasir WHERE kasir_id = :kasirId")
    fun amatiDenganProfile(kasirId: String): Flow<KasirDenganProfile?>

    @Transaction
    @Query("SELECT * FROM kasir WHERE toko_id = :tokoId ORDER BY kode_referal_kasir")
    fun amatiDenganProfileByToko(tokoId: String): Flow<List<KasirDenganProfile>>
}

@Dao
interface ProfileDao {
    @Insert suspend fun insert(value: Profile)
    @Query("SELECT * FROM profile WHERE kasir_id = :kasirId") suspend fun getByKasirId(kasirId: String): Profile?
    @Update suspend fun update(value: Profile)
    @Query("SELECT * FROM profile WHERE kasir_id = :kasirId") fun amatiByKasirId(kasirId: String): Flow<Profile?>
}

@Dao
interface LanggananDao {
    @Insert
    suspend fun insert(value: Langganan)

    @Upsert
    suspend fun upsert(value: Langganan)

    @Query("SELECT * FROM langganan WHERE toko_id = :id")
    suspend fun getById(id: String): Langganan?

    @Query("SELECT * FROM langganan WHERE toko_id = :tokoId")
    fun amati(tokoId: String): Flow<Langganan?>
}

@Dao
interface BarangDao {
    @Insert
    suspend fun _insert(value: Barang)

    suspend fun insert(value: Barang): String {
        val id = value.barangId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(barangId = id))
        return id
    }

    @Query("SELECT * FROM barang WHERE barang_id = :id")
    suspend fun getById(id: String): Barang?

    @Update
    suspend fun update(value: Barang)

    @Query("DELETE FROM barang WHERE barang_id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM barang WHERE toko_id = :tokoId AND aktif = 1 AND nama LIKE '%' || :nama || '%' ORDER BY nama")
    fun cariAktifByNama(tokoId: String, nama: String): Flow<List<Barang>>

    @Query("""
        SELECT barang.barang_id AS barangId, barang.nama AS nama, barang.stok AS stok,
               satuan_harga.satuan_id AS satuanId, satuan_harga.nama_satuan AS namaSatuan,
               satuan_harga.isi AS isi, satuan_harga.harga_jual AS hargaJual,
               satuan_harga.barcode AS barcode
        FROM barang
        JOIN satuan_harga ON satuan_harga.barang_id = barang.barang_id
        WHERE barang.toko_id = :tokoId AND barang.aktif = 1
          AND satuan_harga.aktif = 1 AND satuan_harga.is_dasar = 1
        ORDER BY barang.nama COLLATE NOCASE ASC
    """)
    fun daftarUntukKasir(tokoId: String): Flow<List<BarangKasir>>

    @Query(
        """
        SELECT barang.* FROM barang 
        JOIN satuan_harga ON barang.barang_id = satuan_harga.barang_id 
        WHERE barang.toko_id = :tokoId AND barang.aktif = 1 AND satuan_harga.barcode = :barcode 
        LIMIT 1
        """
    )
    fun cariAktifByBarcode(tokoId: String, barcode: String): Flow<Barang?>

    @Query("UPDATE barang SET stok = stok + :selisih WHERE barang_id = :id")
    suspend fun ubahStokDenganSelisih(id: String, selisih: Long)

    @Query("SELECT * FROM barang WHERE toko_id = :tokoId AND stok_diverifikasi_pada IS NOT NULL AND stok_minimum IS NOT NULL AND stok <= stok_minimum ORDER BY nama")
    fun stokMenipis(tokoId: String): Flow<List<Barang>>
}

@Dao
interface SatuanHargaDao {
    @Insert
    suspend fun _insert(value: SatuanHarga)

    suspend fun insert(value: SatuanHarga): String {
        val id = value.satuanId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(satuanId = id))
        return id
    }

    @Query("SELECT * FROM satuan_harga WHERE satuan_id = :id")
    suspend fun getById(id: String): SatuanHarga?

    @Update
    suspend fun update(value: SatuanHarga)

    @Query("DELETE FROM satuan_harga WHERE barang_id = :barangId")
    suspend fun deleteByBarang(barangId: String)

    @Query("SELECT * FROM satuan_harga WHERE barang_id = :barangId ORDER BY nama_satuan")
    fun daftarByBarang(barangId: String): Flow<List<SatuanHarga>>

    @Query("SELECT * FROM satuan_harga WHERE barcode = :barcode LIMIT 1")
    suspend fun cariByBarcode(barcode: String): SatuanHarga?
}

@Dao
interface RiwayatHargaDao {
    @Insert
    suspend fun _insert(value: RiwayatHarga)

    suspend fun insert(value: RiwayatHarga): String {
        val id = value.riwayatId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(riwayatId = id))
        return id
    }

    @Query("SELECT * FROM riwayat_harga WHERE riwayat_id = :id")
    suspend fun getById(id: String): RiwayatHarga?

    @Query("DELETE FROM riwayat_harga WHERE barang_id = :id")
    suspend fun deleteByBarang(id: String)

    @Query("SELECT * FROM riwayat_harga WHERE barang_id = :id ORDER BY berlaku_sejak DESC, dibuat DESC")
    fun daftarByBarang(id: String): Flow<List<RiwayatHarga>>

    @Query("SELECT * FROM riwayat_harga WHERE barang_id = :id AND berlaku_sejak <= :waktu ORDER BY berlaku_sejak DESC, dibuat DESC LIMIT 1")
    suspend fun modalBerlaku(id: String, waktu: Long): RiwayatHarga?
}

@Dao
interface KeranjangDao {
    @Insert
    suspend fun _insert(value: Keranjang)

    suspend fun insert(value: Keranjang): String {
        val id = value.keranjangId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(keranjangId = id))
        return id
    }

    @Query("SELECT * FROM keranjang WHERE keranjang_id = :id")
    suspend fun getById(id: String): Keranjang?

    @Query("SELECT * FROM keranjang WHERE kasir_id = :kasirId LIMIT 1")
    suspend fun getByKasir(kasirId: String): Keranjang?

    @Update
    suspend fun update(value: Keranjang)

    @Query("DELETE FROM keranjang WHERE keranjang_id = :id")
    suspend fun delete(id: String)

    @androidx.room.Transaction
    @Query("SELECT * FROM keranjang WHERE kasir_id = :kasirId")
    fun amatiDenganItem(kasirId: String): Flow<KeranjangDenganItem?>
}

@Dao
interface KeranjangItemDao {
    @Insert
    suspend fun _insert(value: KeranjangItem)

    suspend fun insert(value: KeranjangItem): String {
        val id = value.itemId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(itemId = id))
        return id
    }

    @Query("SELECT * FROM keranjang_item WHERE item_id = :id")
    suspend fun getById(id: String): KeranjangItem?

    @Update
    suspend fun update(value: KeranjangItem)

    @Query("DELETE FROM keranjang_item WHERE item_id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM keranjang_item WHERE keranjang_id = :keranjangId AND satuan_id = :satuanId LIMIT 1")
    suspend fun cari(keranjangId: String, satuanId: String): KeranjangItem?

    @Query("SELECT * FROM keranjang_item WHERE keranjang_id = :keranjangId")
    suspend fun daftarByKeranjang(keranjangId: String): List<KeranjangItem>
}

@Dao
interface TransaksiDao {
    @Insert
    suspend fun _insert(value: Transaksi)

    suspend fun insert(value: Transaksi): String {
        val id = value.transaksiId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(transaksiId = id))
        return id
    }

    @Query("SELECT * FROM transaksi WHERE transaksi_id = :id")
    suspend fun getById(id: String): Transaksi?

    @Query("UPDATE transaksi SET status = :status WHERE transaksi_id = :id")
    suspend fun ubahStatus(id: String, status: StatusTransaksi)

    @androidx.room.Transaction
    @Query("SELECT * FROM transaksi WHERE transaksi_id = :id")
    suspend fun ambilNotaDenganDetail(id: String): TransaksiDenganDetail?

    @Query(
        """
        SELECT * FROM transaksi 
        WHERE selesai_pada >= :mulai 
          AND selesai_pada < :sampai 
          AND (:status IS NULL OR status = :status) 
          AND (:metode IS NULL OR metode_bayar = :metode) 
        ORDER BY selesai_pada DESC
        """
    )
    fun daftar(
        mulai: Long,
        sampai: Long,
        status: StatusTransaksi?,
        metode: MetodeBayar?
    ): Flow<List<Transaksi>>

    @Query(
        """
        SELECT COALESCE(SUM(total), 0) FROM transaksi 
        WHERE status = 'SELESAI' 
          AND selesai_pada >= :mulai 
          AND selesai_pada < :sampai 
          AND (:metode IS NULL OR metode_bayar = :metode)
        """
    )
    suspend fun total(mulai: Long, sampai: Long, metode: MetodeBayar? = null): Long

    @Query(
        """
        SELECT COUNT(*) FROM transaksi 
        WHERE status = 'SELESAI' 
          AND selesai_pada >= :mulai 
          AND selesai_pada < :sampai 
          AND (:metode IS NULL OR metode_bayar = :metode)
        """
    )
    suspend fun jumlahNota(mulai: Long, sampai: Long, metode: MetodeBayar? = null): Long

    @Query(
        """
        SELECT COALESCE(SUM(total), 0) FROM transaksi
        WHERE toko_id = :tokoId
          AND status = 'SELESAI'
          AND selesai_pada >= :mulai
          AND selesai_pada < :sampai
          AND (:metode IS NULL OR metode_bayar = :metode)
        """
    )
    fun amatiTotalByToko(
        tokoId: String,
        mulai: Long,
        sampai: Long,
        metode: MetodeBayar? = null
    ): Flow<Long>

    @Query(
        """
        SELECT COUNT(*) FROM transaksi
        WHERE toko_id = :tokoId
          AND status = 'SELESAI'
          AND selesai_pada >= :mulai
          AND selesai_pada < :sampai
          AND (:metode IS NULL OR metode_bayar = :metode)
        """
    )
    fun amatiJumlahNotaByToko(
        tokoId: String,
        mulai: Long,
        sampai: Long,
        metode: MetodeBayar? = null
    ): Flow<Long>
}

@Dao
interface DetailTransaksiDao {
    @Insert
    suspend fun _insert(value: DetailTransaksi)

    suspend fun insert(value: DetailTransaksi): String {
        val id = value.detailId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(detailId = id))
        return id
    }

    @Insert
    suspend fun _insertBanyak(values: List<DetailTransaksi>)

    suspend fun insertBanyak(values: List<DetailTransaksi>): List<String> {
        val updatedList = values.map {
            it.copy(detailId = it.detailId.ifBlank { java.util.UUID.randomUUID().toString() })
        }
        _insertBanyak(updatedList)
        return updatedList.map { it.detailId }
    }

    @Query("SELECT * FROM detail_transaksi WHERE detail_id = :id")
    suspend fun getById(id: String): DetailTransaksi?

    @Query("SELECT * FROM detail_transaksi WHERE transaksi_id = :id")
    suspend fun daftarByTransaksi(id: String): List<DetailTransaksi>

    @Query(
        """
        SELECT detail_transaksi.barang_id, SUM(qty * isi) AS jumlah_terjual 
        FROM detail_transaksi 
        JOIN transaksi ON transaksi.transaksi_id = detail_transaksi.transaksi_id 
        WHERE transaksi.status = 'SELESAI' 
        GROUP BY detail_transaksi.barang_id 
        ORDER BY jumlah_terjual DESC
        """
    )
    fun barangTerlaris(): Flow<List<BarangTerlaris>>

    @Query(
        """
        SELECT COALESCE(SUM(detail_transaksi.hpp), 0) 
        FROM detail_transaksi 
        JOIN transaksi ON transaksi.transaksi_id = detail_transaksi.transaksi_id 
        WHERE transaksi.status = 'SELESAI' 
          AND selesai_pada >= :mulai 
          AND selesai_pada < :sampai
        """
    )
    suspend fun totalHpp(mulai: Long, sampai: Long): Long

    @Query(
        """
        SELECT COUNT(*) 
        FROM detail_transaksi 
        JOIN transaksi ON transaksi.transaksi_id = detail_transaksi.transaksi_id 
        WHERE hpp IS NULL 
          AND selesai_pada >= :mulai 
          AND selesai_pada < :sampai
        """
    )
    suspend fun jumlahTanpaHpp(mulai: Long, sampai: Long): Long

    @Query(
        """
        SELECT detail_transaksi.barang_id AS barang_id,
               COALESCE(MAX(barang.nama), MAX(detail_transaksi.nama_barang)) AS nama_barang,
               COALESCE(MAX(barang.satuan_dasar), MAX(detail_transaksi.nama_satuan)) AS satuan_dasar,
               SUM(detail_transaksi.qty * detail_transaksi.isi) AS jumlah_terjual,
               SUM(detail_transaksi.subtotal) AS total_pendapatan
        FROM detail_transaksi
        JOIN transaksi ON transaksi.transaksi_id = detail_transaksi.transaksi_id
        LEFT JOIN barang ON barang.barang_id = detail_transaksi.barang_id
        WHERE transaksi.toko_id = :tokoId
          AND transaksi.status = 'SELESAI'
        GROUP BY detail_transaksi.barang_id
        ORDER BY jumlah_terjual DESC
        LIMIT :limit
        """
    )
    fun barangTerlarisByToko(tokoId: String, limit: Int = 5): Flow<List<BarangTerlarisDenganNama>>

    @Query(
        """
        SELECT COALESCE(SUM(detail_transaksi.hpp), 0)
        FROM detail_transaksi
        JOIN transaksi ON transaksi.transaksi_id = detail_transaksi.transaksi_id
        WHERE transaksi.toko_id = :tokoId
          AND transaksi.status = 'SELESAI'
          AND transaksi.selesai_pada >= :mulai
          AND transaksi.selesai_pada < :sampai
        """
    )
    fun amatiTotalHppByToko(tokoId: String, mulai: Long, sampai: Long): Flow<Long>
}

@Dao
interface NomorNotaDao {
    @Insert
    suspend fun insert(value: NomorNota)

    @Query("SELECT * FROM nomor_nota WHERE kode_perangkat = :id")
    suspend fun getById(id: String): NomorNota?

    @Query("SELECT * FROM nomor_nota WHERE kode_perangkat = :kode")
    suspend fun ambil(kode: String): NomorNota?

    @Query("UPDATE nomor_nota SET nomor_terakhir = nomor_terakhir + 1 WHERE kode_perangkat = :kode")
    suspend fun naikkan(kode: String)
}

@Dao
interface BatchStokDao {
    @Insert
    suspend fun _insert(value: BatchStok)

    suspend fun insert(value: BatchStok): String {
        val id = value.batchId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(batchId = id))
        return id
    }

    @Query("SELECT * FROM batch_stok WHERE batch_id = :id")
    suspend fun getById(id: String): BatchStok?

    @Update
    suspend fun update(value: BatchStok)

    @Query("DELETE FROM batch_stok WHERE barang_id = :id")
    suspend fun deleteByBarang(id: String)

    @Query("SELECT * FROM batch_stok WHERE barang_id = :id AND jumlah_sisa > 0 ORDER BY tgl_expired")
    fun bersisaByBarang(id: String): Flow<List<BatchStok>>

    @Query("SELECT * FROM batch_stok WHERE jumlah_sisa > 0 AND tgl_expired <= :tanggal ORDER BY tgl_expired")
    fun bersisaSampai(tanggal: Long): Flow<List<BatchStok>>

    @Query(
        """
        SELECT batch_stok.batch_id AS batch_id,
               batch_stok.barang_id AS barang_id,
               barang.nama AS nama_barang,
               barang.satuan_dasar AS satuan_dasar,
               batch_stok.jumlah_sisa AS jumlah_sisa,
               batch_stok.tgl_expired AS tgl_expired
        FROM batch_stok
        JOIN barang ON barang.barang_id = batch_stok.barang_id
        WHERE barang.toko_id = :tokoId
          AND barang.aktif = 1
          AND batch_stok.jumlah_sisa > 0
          AND batch_stok.tgl_expired <= :batasTanggal
        ORDER BY batch_stok.tgl_expired ASC
        """
    )
    fun segeraExpiredByToko(tokoId: String, batasTanggal: Long): Flow<List<BatchSegeraExpired>>
}

@Dao
interface MutasiStokDao {
    @Insert
    suspend fun _insert(value: MutasiStok)

    suspend fun insert(value: MutasiStok): String {
        val id = value.mutasiId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(mutasiId = id))
        return id
    }

    @Query("SELECT * FROM mutasi_stok WHERE mutasi_id = :id")
    suspend fun getById(id: String): MutasiStok?

    @Query("DELETE FROM mutasi_stok WHERE barang_id = :id")
    suspend fun deleteByBarang(id: String)

    @Query("SELECT * FROM mutasi_stok WHERE barang_id = :id ORDER BY dibuat DESC")
    fun riwayatByBarang(id: String): Flow<List<MutasiStok>>

    @Query("SELECT * FROM mutasi_stok WHERE transaksi_id = :id ORDER BY dibuat")
    suspend fun daftarByTransaksi(id: String): List<MutasiStok>

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM mutasi_stok WHERE barang_id = :id")
    suspend fun totalJumlahByBarang(id: String): Long

    @Query("SELECT COALESCE(SUM(nilai_modal), 0) FROM mutasi_stok WHERE jenis = :jenis AND dibuat >= :mulai AND dibuat < :sampai")
    suspend fun totalModal(jenis: JenisMutasi, mulai: Long, sampai: Long): Long
}

@Dao
interface PengeluaranDao {
    @Insert
    suspend fun _insert(value: Pengeluaran)

    suspend fun insert(value: Pengeluaran): String {
        val id = value.pengeluaranId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(pengeluaranId = id))
        return id
    }

    @Query("SELECT * FROM pengeluaran WHERE pengeluaran_id = :id")
    suspend fun getById(id: String): Pengeluaran?

    @Update
    suspend fun update(value: Pengeluaran)

    @Query("SELECT * FROM pengeluaran WHERE toko_id = :toko AND tanggal >= :mulai AND tanggal <= :sampai AND dihapus = 0 ORDER BY tanggal DESC")
    fun daftarRentang(toko: String, mulai: Long, sampai: Long): Flow<List<Pengeluaran>>

    @Query("SELECT COALESCE(SUM(nominal), 0) FROM pengeluaran WHERE toko_id = :toko AND tanggal >= :mulai AND tanggal <= :sampai AND dihapus = 0")
    suspend fun totalRentang(toko: String, mulai: Long, sampai: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(nominal), 0) FROM pengeluaran
        WHERE toko_id = :tokoId
          AND tanggal >= :mulai
          AND tanggal < :sampai
          AND dihapus = 0
        """
    )
    fun amatiTotalRentang(tokoId: String, mulai: Long, sampai: Long): Flow<Long>
}

@Dao
interface LogCadanganDao {
    @Insert
    suspend fun _insert(value: LogCadangan)

    suspend fun insert(value: LogCadangan): String {
        val id = value.cadanganId.ifBlank { java.util.UUID.randomUUID().toString() }
        _insert(value.copy(cadanganId = id))
        return id
    }

    @Query("SELECT * FROM log_cadangan WHERE cadangan_id = :id")
    suspend fun getById(id: String): LogCadangan?

    @Query("SELECT * FROM log_cadangan WHERE status = 'BERHASIL' ORDER BY waktu DESC LIMIT 1")
    suspend fun terakhirBerhasil(): LogCadangan?
}

// =============================================================================
// DATABASE DEFINITION
// =============================================================================

@Database(
    entities = [
        Toko::class,
        Pemilik::class,
        Kasir::class,
        Profile::class,
        Langganan::class,
        Barang::class,
        SatuanHarga::class,
        RiwayatHarga::class,
        Keranjang::class,
        KeranjangItem::class,
        Transaksi::class,
        DetailTransaksi::class,
        NomorNota::class,
        BatchStok::class,
        MutasiStok::class,
        Pengeluaran::class,
        LogCadangan::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(PosConverters::class)
abstract class PosDatabase : RoomDatabase() {
    abstract fun tokoDao(): TokoDao
    abstract fun pemilikDao(): PemilikDao
    abstract fun kasirDao(): KasirDao
    abstract fun profileDao(): ProfileDao
    abstract fun langgananDao(): LanggananDao
    abstract fun barangDao(): BarangDao
    abstract fun satuanHargaDao(): SatuanHargaDao
    abstract fun riwayatHargaDao(): RiwayatHargaDao
    abstract fun keranjangDao(): KeranjangDao
    abstract fun keranjangItemDao(): KeranjangItemDao
    abstract fun transaksiDao(): TransaksiDao
    abstract fun detailTransaksiDao(): DetailTransaksiDao
    abstract fun nomorNotaDao(): NomorNotaDao
    abstract fun batchStokDao(): BatchStokDao
    abstract fun mutasiStokDao(): MutasiStokDao
    abstract fun pengeluaranDao(): PengeluaranDao
    abstract fun logCadanganDao(): LogCadanganDao

    companion object {
        @Volatile
        private var INSTANCE: PosDatabase? = null

        fun getDatabase(context: android.content.Context): PosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PosDatabase::class.java,
                    "pos_database"
                )
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
