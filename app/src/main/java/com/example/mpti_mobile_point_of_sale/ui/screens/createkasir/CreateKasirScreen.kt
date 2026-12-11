package com.example.mpti_mobile_point_of_sale.ui.screens.createkasir

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mpti_mobile_point_of_sale.ui.components.CustomTextField
import com.example.mpti_mobile_point_of_sale.ui.components.InfoRowItem
import com.example.mpti_mobile_point_of_sale.ui.components.MptiTopAppBar
import com.example.mpti_mobile_point_of_sale.ui.components.PrimaryButton
import com.example.mpti_mobile_point_of_sale.ui.components.SectionDivider
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import kotlinx.coroutines.launch

@Composable
fun CreateKasirScreen(
    modifier: Modifier = Modifier,
    viewModel: CreateNewKasirViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }
    var pinVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.resetFormAndGenerateCode(context)
    }

    Scaffold(
        topBar = {
            MptiTopAppBar(
                title = "Create New Kasir",
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            InfoRowItem(
                label = "Cashier Code",
                value = state.kodeReferalKasir,
                isCopyable = true,
                modifier = Modifier.padding(vertical = 8.dp),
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
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                },
            )

            CustomTextField(
                value = state.pin,
                onValueChange = { viewModel.onPinChange(it) },
                label = "6-Digit PIN",
                keyboardType = KeyboardType.NumberPassword,
                visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = state.pinError != null,
                errorMessage = state.pinError,
                trailingIcon = {
                    val image = if (pinVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    val description = if (pinVisible) "Hide PIN" else "Show PIN"
                    IconButton(onClick = { pinVisible = !pinVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                },
            )

            SectionDivider(title = "Optional")

            CustomTextField(
                value = state.nama,
                onValueChange = { viewModel.onNamaChange(it) },
                label = "Full Name",
            )

            CustomTextField(
                value = state.alamat,
                onValueChange = { viewModel.onAlamatChange(it) },
                label = "Address",
            )

            CustomTextField(
                value = state.email,
                onValueChange = { viewModel.onEmailChange(it) },
                label = "Email Address",
                keyboardType = KeyboardType.Email,
            )

            CustomTextField(
                value = state.nomorTelephone,
                onValueChange = { viewModel.onNomorTelephoneChange(it) },
                label = "Phone Number",
                keyboardType = KeyboardType.Phone,
            )

            if (state.submitError != null) {
                Text(
                    text = state.submitError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = if (state.isLoading) "Submitting..." else "Submit",
                enabled = !state.isLoading,
                onClick = {
                    coroutineScope.launch {
                        if (viewModel.validateAndSubmit(context)) {
                            Toast.makeText(context, "Kasir baru berhasil dibuat!", Toast.LENGTH_SHORT).show()
                            onSubmitSuccess()
                        }
                    }
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateKasirScreenPreview() {
    Mpti_mobile_point_of_saleTheme {
        CreateKasirScreen()
    }
}
