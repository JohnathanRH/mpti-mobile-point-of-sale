package com.example.mpti_mobile_point_of_sale.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.data.local.SatuanHarga

@Composable
fun SatuanHargaCard(
    satuanHarga: SatuanHarga,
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
                    text = satuanHarga.namaSatuan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (satuanHarga.isDasar) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "Dasar",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Isi: ${satuanHarga.isi}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Harga Jual: Rp ${satuanHarga.hargaJual}", style = MaterialTheme.typography.bodyMedium)
            if (satuanHarga.hargaGrosir != null) {
                Text(text = "Harga Grosir: Rp ${satuanHarga.hargaGrosir}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
