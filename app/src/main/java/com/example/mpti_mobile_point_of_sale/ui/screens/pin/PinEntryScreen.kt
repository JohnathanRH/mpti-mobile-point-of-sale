package com.example.mpti_mobile_point_of_sale.ui.screens.pin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.ui.components.NumberPad
import com.example.mpti_mobile_point_of_sale.ui.components.PinDisplay

@Composable
fun PinEntryScreen(
    onPinComplete: (String, (Boolean) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Masukkan PIN",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Masukkan PIN untuk mengakses POS.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(48.dp))
            PinDisplay(pin = pin, pinLength = 6)
            Spacer(modifier = Modifier.height(16.dp))
            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        NumberPad(
            onNumberClick = { number ->
                errorMessage = null
                if (pin.length < 6) {
                    pin += number
                    if (pin.length == 6) {
                        onPinComplete(pin) { isValid ->
                            errorMessage = if (isValid) null else "PIN salah. Silakan coba lagi."
                        }
                        pin = ""
                    }
                }
            },
            onDeleteClick = {
                errorMessage = null
                if (pin.isNotEmpty()) pin = pin.dropLast(1)
            },
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}
