package com.example.mpti_mobile_point_of_sale

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.mpti_mobile_point_of_sale.data.local.Peran
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.ui.components.PosNavigationDrawer
import com.example.mpti_mobile_point_of_sale.ui.components.DrawerMenuItem
import com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard.OwnerDashboardScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.createpin.CreatePinScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.login.LoginScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterState
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme

enum class ScreenState {
    LOGIN, REGISTER, PIN_CREATION, DASHBOARD
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mpti_mobile_point_of_saleTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(this@MainActivity) }
                val startScreen = if (sessionManager.isSessionValid()) ScreenState.DASHBOARD else ScreenState.LOGIN
                var currentScreen by remember { mutableStateOf(startScreen) }
                var registerState by remember { mutableStateOf(RegisterState()) }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                var userRole by remember { mutableStateOf<Peran?>(null) }
                
                LaunchedEffect(currentScreen) {
                    if (currentScreen == ScreenState.DASHBOARD) {
                        val penggunaId = sessionManager.getPenggunaId()
                        if (penggunaId != null) {
                            val db = PosDatabase.getDatabase(context)
                            val pengguna = db.penggunaDao().getById(penggunaId)
                            userRole = pengguna?.peran
                        }
                    } else {
                        userRole = null
                    }
                }

                val menuItems = remember(userRole) {
                    when (userRole) {
                        Peran.PEMILIK -> listOf(
                            DrawerMenuItem("Store profile", "Store profile"),
                            DrawerMenuItem("Add cashiers", "Add cashiers"),
                            DrawerMenuItem("Store items", "Store items"),
                            DrawerMenuItem("Finance report", "Finance report"),
                            DrawerMenuItem("Settings", "Settings")
                        )
                        Peran.KASIR -> listOf(
                            DrawerMenuItem("Placeholder Nav 1", "Placeholder Nav 1"),
                            DrawerMenuItem("Placeholder Nav 2", "Placeholder Nav 2"),
                            DrawerMenuItem("Placeholder Nav 3", "Placeholder Nav 3")
                        )
                        null -> emptyList()
                    }
                }

                PosNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = currentScreen == ScreenState.DASHBOARD,
                    menuItems = menuItems,
                    onItemClick = { route ->
                        // Handle navigation clicks here in the future
                    }
                ) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        when (currentScreen) {
                            ScreenState.LOGIN -> {
                                LoginScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onLoginSuccess = {
                                        currentScreen = ScreenState.DASHBOARD
                                    },
                                    onNavigateToRegister = {
                                        currentScreen = ScreenState.REGISTER
                                    }
                                )
                            }
                            ScreenState.REGISTER -> {
                                RegisterScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onRegisterSuccess = { state ->
                                        registerState = state
                                        currentScreen = ScreenState.PIN_CREATION
                                    },
                                    onNavigateToLogin = {
                                        currentScreen = ScreenState.LOGIN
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
                                OwnerDashboardScreen(
                                    onSignOut = {
                                        sessionManager.clearSession()
                                        currentScreen = ScreenState.LOGIN
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
