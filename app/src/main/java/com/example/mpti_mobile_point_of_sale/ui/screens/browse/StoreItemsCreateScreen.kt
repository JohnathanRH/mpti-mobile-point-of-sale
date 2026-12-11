package com.example.mpti_mobile_point_of_sale.ui.screens.browse

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.Barang
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.SatuanHarga
import com.example.mpti_mobile_point_of_sale.ui.components.*
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreItemsCreateScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val db = remember { PosDatabase.getDatabase(context) }
    val sessionManager = remember { SessionManager(context) }
    val scope = rememberCoroutineScope()
    
    val tokoId = sessionManager.getTokoId()

    var nama by remember { mutableStateOf("") }
    var satuanDasar by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var isAktif by remember { mutableStateOf(true) }
    
    var satuanHargaForms by remember { mutableStateOf(listOf<SatuanHargaFormData>()) }

    // Drawer state
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val menuItems = listOf(
        DrawerMenuItem("Dashboard", "dashboard"),
        DrawerMenuItem("Items", "items")
    )

    PosNavigationDrawer(
        drawerState = drawerState,
        menuItems = menuItems,
        onItemClick = { /* Handle navigation if needed */ }
    ) {
        Scaffold(
            topBar = {
                MptiTopAppBar(
                    title = "Add Store Item",
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Create New Item",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Button(onClick = onBack) {
                            Text("Back")
                        }
                    }
                }

                item {
                    // Picture upload button (Non functional)
                    OutlinedButton(
                        onClick = { /* Non functional */ },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Upload Picture")
                    }
                }

                item {
                    CustomTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = "Nama *"
                    )
                }

                item {
                    CustomTextField(
                        value = satuanDasar,
                        onValueChange = { satuanDasar = it },
                        label = "Satuan Dasar (Non functional) *",
                        keyboardType = KeyboardType.Number
                    )
                }

                item {
                    CustomTextField(
                        value = stok,
                        onValueChange = { stok = it },
                        label = "Stok (Defaults to 0)",
                        keyboardType = KeyboardType.Number
                    )
                }

                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Aktif Status")
                        Switch(
                            checked = isAktif,
                            onCheckedChange = { isAktif = it }
                        )
                    }
                }

                item {
                    SectionDivider(title = "Units (optional)")
                }

                item {
                    Button(
                        onClick = {
                            satuanHargaForms = satuanHargaForms + SatuanHargaFormData()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Satuan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Satuan Harga")
                    }
                }

                itemsIndexed(satuanHargaForms) { index, formData ->
                    SatuanHargaFormCard(
                        formData = formData,
                        onDataChange = { updated ->
                            val newList = satuanHargaForms.toMutableList()
                            newList[index] = updated
                            satuanHargaForms = newList
                        },
                        onDelete = {
                            val newList = satuanHargaForms.toMutableList()
                            newList.removeAt(index)
                            satuanHargaForms = newList
                        }
                    )
                }

                item {
                    PrimaryButton(
                        text = "Submit",
                        onClick = {
                            if (nama.isBlank() || satuanDasar.isBlank()) {
                                Toast.makeText(context, "Please fill in all mandatory fields.", Toast.LENGTH_SHORT).show()
                                return@PrimaryButton
                            }

                            // Check all satuanHarga forms
                            for (form in satuanHargaForms) {
                                if (form.namaSatuan.isBlank() || form.isi.isBlank() || form.hargaJual.isBlank()) {
                                    Toast.makeText(context, "Please fill in all mandatory fields in Satuan Harga.", Toast.LENGTH_SHORT).show()
                                    return@PrimaryButton
                                }
                                if (form.isi.toLongOrNull() == null || form.hargaJual.toLongOrNull() == null) {
                                    Toast.makeText(context, "Isi and Harga Jual must be numbers.", Toast.LENGTH_SHORT).show()
                                    return@PrimaryButton
                                }
                                if (form.hargaGrosir.isNotBlank() && form.hargaGrosir.toLongOrNull() == null) {
                                    Toast.makeText(context, "Harga Grosir must be a number.", Toast.LENGTH_SHORT).show()
                                    return@PrimaryButton
                                }
                            }

                            if (tokoId == null) {
                                Toast.makeText(context, "Toko ID not found", Toast.LENGTH_SHORT).show()
                                return@PrimaryButton
                            }

                            scope.launch {
                                val barangId = UUID.randomUUID().toString()
                                val currentTime = System.currentTimeMillis()
                                val parsedStok = stok.toLongOrNull() ?: 0L

                                val hardCodedSatuanDasar = "Dinar's Note: change this to a satuan_harga id"

                                val newBarang = Barang(
                                    barangId = barangId,
                                    tokoId = tokoId,
                                    nama = nama,
                                    satuanDasar = hardCodedSatuanDasar,
                                    stok = parsedStok,
                                    stokDiverifikasiPada = currentTime,
                                    stokMinimum = null,
                                    stokMenipisDiberitahu = false,
                                    aktif = isAktif
                                )

                                val satuanHargaEntities = satuanHargaForms.map { form ->
                                    SatuanHarga(
                                        satuanId = UUID.randomUUID().toString(),
                                        barangId = barangId,
                                        barcode = null, // Optional for now
                                        namaSatuan = form.namaSatuan,
                                        isi = form.isi.toLong(),
                                        hargaJual = form.hargaJual.toLong(),
                                        hargaGrosir = form.hargaGrosir.toLongOrNull(),
                                        minQtyGrosir = null,
                                        isDasar = form.isDasar,
                                        aktif = form.isAktif
                                    )
                                }

                                db.barangDao().insert(newBarang)
                                for (satuan in satuanHargaEntities) {
                                    db.satuanHargaDao().insert(satuan)
                                }

                                Toast.makeText(context, "Barang created successfully", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                        }
                    )
                }
            }
        }
    }
}
