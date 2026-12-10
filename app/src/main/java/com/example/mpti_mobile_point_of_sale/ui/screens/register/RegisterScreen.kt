package com.example.mpti_mobile_point_of_sale.ui.screens.register

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mpti_mobile_point_of_sale.ui.components.CustomTextField
import com.example.mpti_mobile_point_of_sale.ui.components.PrimaryButton
import com.example.mpti_mobile_point_of_sale.ui.components.SocialSignInButton
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import kotlinx.coroutines.launch

import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.room.withTransaction
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.JenisAkun
import com.example.mpti_mobile_point_of_sale.data.local.Pemilik
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.data.local.Toko
import java.util.UUID
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import android.content.Context

@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    onRegisterSuccess: (RegisterState) -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val viewModel = remember { RegisterViewModel() }
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCache(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        CustomTextField(
            value = state.name,
            onValueChange = { viewModel.onNameChange(it, context) },
            label = "Full Name",
            isError = state.nameError != null,
            errorMessage = state.nameError
        )

        CustomTextField(
            value = state.shopName,
            onValueChange = { viewModel.onShopNameChange(it, context) },
            label = "Shop Name"
        )

        CustomTextField(
            value = state.email,
            onValueChange = { viewModel.onEmailChange(it, context) },
            label = "Email Address",
            keyboardType = KeyboardType.Email,
            isError = state.emailError != null,
            errorMessage = state.emailError
        )

        CustomTextField(
            value = state.phoneNumber,
            onValueChange = { viewModel.onPhoneChange(it, context) },
            label = "Phone Number",
            keyboardType = KeyboardType.Phone,
            isError = state.phoneError != null,
            errorMessage = state.phoneError
        )

        CustomTextField(
            value = state.password,
            onValueChange = { viewModel.onPasswordChange(it) },
            label = "Password",
            keyboardType = KeyboardType.Password,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = state.passwordError != null,
            errorMessage = state.passwordError,
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (passwordVisible) "Hide password" else "Show password"

                androidx.compose.material3.IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    androidx.compose.material3.Icon(imageVector = image, contentDescription = description)
                }
            }
        )

        CustomTextField(
            value = state.confirmPassword,
            onValueChange = { viewModel.onConfirmPasswordChange(it) },
            label = "Confirm Password",
            keyboardType = KeyboardType.Password,
            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = state.confirmPasswordError != null,
            errorMessage = state.confirmPasswordError,
            trailingIcon = {
                val image = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                val description = if (confirmPasswordVisible) "Hide password" else "Show password"

                androidx.compose.material3.IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                    androidx.compose.material3.Icon(imageVector = image, contentDescription = description)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
        
        PrimaryButton(
            text = "Register",
            onClick = {
                coroutineScope.launch {
                    if (viewModel.validateAndSubmit(context)) {
                        val db = PosDatabase.getDatabase(context)
                        val tokoId = UUID.randomUUID().toString()
                        val pemilikId = UUID.randomUUID().toString()
                        val now = System.currentTimeMillis()

                        db.withTransaction {
                            db.tokoDao().insert(
                                Toko(
                                    tokoId = tokoId,
                                    namaToko = state.shopName.ifBlank { "Toko ${state.name}" },
                                    alamat = "Belum diatur",
                                    dibuat = now
                                )
                            )
                            db.pemilikDao().insert(
                                Pemilik(
                                    pemilikId = pemilikId,
                                    tokoId = tokoId,
                                    nama = state.name,
                                    email = state.email,
                                    nomorTelephone = state.phoneNumber,
                                    password = state.password
                                )
                            )
                        }
                        SessionManager(context).saveSession(pemilikId, tokoId, JenisAkun.PEMILIK)
                        context.getSharedPreferences("register_cache", Context.MODE_PRIVATE).edit().clear().apply()
                        onRegisterSuccess(state)
                    }
                }
            }
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
                text = "OR",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(8.dp))

        SocialSignInButton(
            text = "Login with Google",
            onClick = {
                Log.d("RegisterScreen", "Login with Google clicked")
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        androidx.compose.material3.TextButton(onClick = onNavigateToLogin) {
            Text("Already have an account? Login")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    Mpti_mobile_point_of_saleTheme {
        RegisterScreen()
    }
}
