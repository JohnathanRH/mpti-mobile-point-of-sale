package com.example.mpti_mobile_point_of_sale

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard.OwnerDashboardScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.createpin.CreatePinScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterState
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme

enum class ScreenState {
    REGISTER, PIN_CREATION, DASHBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mpti_mobile_point_of_saleTheme {
                val sessionManager = remember { SessionManager(this@MainActivity) }
                val startScreen = if (sessionManager.isSessionValid()) ScreenState.DASHBOARD else ScreenState.REGISTER
                var currentScreen by remember { mutableStateOf(startScreen) }
                var registerState by remember { mutableStateOf(RegisterState()) }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        ScreenState.REGISTER -> {
                            RegisterScreen(
                                modifier = Modifier.padding(innerPadding),
                                onRegisterSuccess = { state ->
                                    registerState = state
                                    currentScreen = ScreenState.PIN_CREATION
                                }
                            )
                        }
                        ScreenState.PIN_CREATION -> {
                            CreatePinScreen(
                                modifier = Modifier.padding(innerPadding),
                                registerState = registerState,
                                onPinCreated = {
                                    currentScreen = ScreenState.DASHBOARD
                                }
                            )
                        }
                        ScreenState.DASHBOARD -> {
                            OwnerDashboardScreen()
                        }
                    }
                }
            }
        }
    }
}
