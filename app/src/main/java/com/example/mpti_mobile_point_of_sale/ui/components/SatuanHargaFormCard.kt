package com.example.mpti_mobile_point_of_sale.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

data class SatuanHargaFormData(
    val namaSatuan: String = "",
    val isi: String = "",
    val hargaJual: String = "",
    val hargaGrosir: String = "",
    val isDasar: Boolean = false,
    val isAktif: Boolean = true
)

@Composable
fun SatuanHargaFormCard(
    formData: SatuanHargaFormData,
    onDataChange: (SatuanHargaFormData) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Satuan Harga",
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Form",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = formData.namaSatuan,
                onValueChange = { onDataChange(formData.copy(namaSatuan = it)) },
                label = "Nama Satuan *"
            )

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = formData.isi,
                onValueChange = { onDataChange(formData.copy(isi = it)) },
                label = "Isi *",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = formData.hargaJual,
                onValueChange = { onDataChange(formData.copy(hargaJual = it)) },
                label = "Harga Jual *",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(8.dp))

            CustomTextField(
                value = formData.hargaGrosir,
                onValueChange = { onDataChange(formData.copy(hargaGrosir = it)) },
                label = "Harga Grosir (Optional)",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = formData.isDasar,
                    onCheckedChange = { onDataChange(formData.copy(isDasar = it)) }
                )
                Text(text = "Is Dasar?")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = formData.isAktif,
                    onCheckedChange = { onDataChange(formData.copy(isAktif = it)) }
                )
                Text(text = "Is Aktif?")
            }
        }
    }
}
