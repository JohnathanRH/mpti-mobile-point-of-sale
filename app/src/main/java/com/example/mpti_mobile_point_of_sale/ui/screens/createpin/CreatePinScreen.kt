package com.example.mpti_mobile_point_of_sale.ui.screens.createpin

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.data.local.Pengguna
import com.example.mpti_mobile_point_of_sale.data.local.Peran
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.Toko
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.ui.components.NumberPad
import com.example.mpti_mobile_point_of_sale.ui.components.PinDisplay
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterState
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun CreatePinScreen(
    registerState: RegisterState,
    modifier: Modifier = Modifier,
    onPinCreated: () -> Unit = {}
) {
    var step by remember { mutableIntStateOf(1) } // 1 = Create PIN, 2 = Confirm PIN
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val currentPin = if (step == 1) pin else confirmPin
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            // Can add a top bar if needed
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                Text(
                    text = if (step == 1) "Create a 6-digit PIN" else "Confirm your PIN",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (step == 1) "This PIN will be used to access the POS." else "Please re-enter your PIN to confirm.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp))

                PinDisplay(pin = currentPin, pinLength = 6)

                Spacer(modifier = Modifier.height(16.dp))

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            NumberPad(
                onNumberClick = { number ->
                    if (errorMessage != null) errorMessage = null

                    if (step == 1) {
                        if (pin.length < 6) {
                            pin += number
                            if (pin.length == 6) {
                                // Automatically move to confirm step once 6 digits are entered
                                step = 2
                            }
                        }
                    } else {
                        if (confirmPin.length < 6) {
                            confirmPin += number
                            if (confirmPin.length == 6) {
                                // Validate
                                if (pin == confirmPin) {
                                    coroutineScope.launch {
                                        // 1. Delete Cache
                                        val prefs = context.getSharedPreferences("register_cache", Context.MODE_PRIVATE)
                                        prefs.edit().clear().apply()
                                        
                                        // 2. Create account in DB
                                        val db = PosDatabase.getDatabase(context)
                                        val tokoId = UUID.randomUUID().toString()
                                        val penggunaId = UUID.randomUUID().toString()
                                        
                                        val mockSalt = "random_salt"
                                        val mockHash = pin
                
                                        val toko = Toko(
                                            tokoId = tokoId,
                                            namaToko = registerState.shopName.ifBlank { "Toko ${registerState.name}" },
                                            alamat = "Belum diatur",
                                            dibuat = System.currentTimeMillis()
                                        )
                                        
                                        val pengguna = Pengguna(
                                            penggunaId = penggunaId,
                                            tokoId = tokoId,
                                            nama = registerState.name,
                                            password = registerState.password,
                                            email = registerState.email,
                                            nomorTelepon = registerState.phoneNumber,
                                            peran = Peran.PEMILIK,
                                            googleUid = null,
                                            pinHash = mockHash,
                                            pinSalt = mockSalt,
                                            pinDibuatPada = System.currentTimeMillis()
                                        )
                                        
                                        db.tokoDao().insert(toko)
                                        db.penggunaDao().insert(pengguna)
                                        
                                        SessionManager(context).saveSession(penggunaId, tokoId)
                                        
                                        onPinCreated()
                                    }
                                } else {
                                    errorMessage = "PINs do not match. Please try again."
                                    confirmPin = ""
                                }
                            }
                        }
                    }
                },
                onDeleteClick = {
                    if (errorMessage != null) errorMessage = null

                    if (step == 1) {
                        if (pin.isNotEmpty()) {
                            pin = pin.dropLast(1)
                        }
                    } else {
                        if (confirmPin.isNotEmpty()) {
                            confirmPin = confirmPin.dropLast(1)
                        } else {
                            // If confirming and empty, go back to step 1
                            step = 1
                            pin = ""
                        }
                    }
                },
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreatePinScreenPreview() {
    MaterialTheme {
        CreatePinScreen(
            registerState = RegisterState(
                name = "John Doe",
                shopName = "John's Shop",
                email = "john@example.com",
                phoneNumber = "081234567890",
                password = "password123"
            )
        )
    }
}