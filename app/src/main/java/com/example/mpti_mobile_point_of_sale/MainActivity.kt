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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.mpti_mobile_point_of_sale.core.auth.SessionManager
import com.example.mpti_mobile_point_of_sale.data.local.DummyDataSeeder
import com.example.mpti_mobile_point_of_sale.data.local.JenisAkun
import com.example.mpti_mobile_point_of_sale.data.local.PosDatabase
import com.example.mpti_mobile_point_of_sale.ui.components.DrawerMenuItem
import com.example.mpti_mobile_point_of_sale.ui.components.PosNavigationDrawer
import com.example.mpti_mobile_point_of_sale.ui.screens.createpin.CreatePinScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.login.LoginScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard.OwnerDashboardScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.pin.PinEntryScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterState
import com.example.mpti_mobile_point_of_sale.ui.screens.browse.StoreItemsBrowseScreen
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import kotlinx.coroutines.launch

enum class ScreenState {
    LOGIN, REGISTER, PIN_CREATION, PIN_ENTRY, DASHBOARD, STORE_ITEMS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mpti_mobile_point_of_saleTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }

                LaunchedEffect(Unit) {
                    // DUMMY DATA ONLY: remove this call before deploying the app.
                    if (
                        context.applicationInfo.flags and
                        android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0
                    ) {
                        DummyDataSeeder.seedIfMissing(context, PosDatabase.getDatabase(context))
                    }
                }

                val startScreen = remember {
                    if (sessionManager.isSessionValid()) {
                        ScreenState.PIN_ENTRY
                    } else {
                        ScreenState.LOGIN
                    }
                }
                var currentScreen by remember { mutableStateOf(startScreen) }
                var registerState by remember { mutableStateOf(RegisterState()) }
                var userRole by remember { mutableStateOf<JenisAkun?>(null) }
                val coroutineScope = rememberCoroutineScope()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

                LaunchedEffect(currentScreen) {
                    if (currentScreen == ScreenState.DASHBOARD) {
                        val accountId = sessionManager.getAccountId()
                        val db = PosDatabase.getDatabase(context)
                        userRole = when (sessionManager.getAccountType()) {
                            JenisAkun.PEMILIK -> if (accountId != null && db.pemilikDao().getById(accountId) != null) JenisAkun.PEMILIK else null
                            JenisAkun.KASIR -> if (accountId != null && db.kasirDao().getById(accountId) != null) JenisAkun.KASIR else null
                            null -> null
                        }
                    } else {
                        userRole = null
                    }
                }

                val menuItems = remember(userRole) {
                    when (userRole) {
                        JenisAkun.PEMILIK -> listOf(
                            DrawerMenuItem("Store profile", "Store profile"),
                            DrawerMenuItem("Add cashiers", "Add cashiers"),
                            DrawerMenuItem("Store items", "Store items"),
                            DrawerMenuItem("Finance report", "Finance report"),
                            DrawerMenuItem("Settings", "Settings")
                        )
                        JenisAkun.KASIR -> listOf(
                            DrawerMenuItem("Placeholder Nav 1", "Placeholder Nav 1"),
                            DrawerMenuItem("Placeholder Nav 2", "Placeholder Nav 2"),
                            DrawerMenuItem("Placeholder Nav 3", "Placeholder Nav 3")
                        )
                        null -> emptyList()
                    }
                }

                PosNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = currentScreen == ScreenState.DASHBOARD || currentScreen == ScreenState.STORE_ITEMS,
                    menuItems = menuItems,
                    onItemClick = { route ->
                        when (route) {
                            "Store items" -> currentScreen = ScreenState.STORE_ITEMS
                            // TODO: Connect drawer routes when the destination screens are available.
                        }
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
                            ScreenState.PIN_ENTRY -> {
                                PinEntryScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onPinComplete = { enteredPin, reportResult ->
                                        val accountId = sessionManager.getAccountId()
                                        if (accountId == null) {
                                            sessionManager.clearSession()
                                            currentScreen = ScreenState.LOGIN
                                            reportResult(false)
                                        } else {
                                            coroutineScope.launch {
                                                val db = PosDatabase.getDatabase(context)
                                                val isValid = when (sessionManager.getAccountType()) {
                                                    JenisAkun.PEMILIK -> db.pemilikDao().getById(accountId)?.pinHash == enteredPin
                                                    JenisAkun.KASIR -> db.kasirDao().getById(accountId)?.pinHash == enteredPin
                                                    null -> false
                                                }
                                                reportResult(isValid)
                                                if (isValid) currentScreen = ScreenState.DASHBOARD
                                            }
                                        }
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
                            ScreenState.STORE_ITEMS -> {
                                StoreItemsBrowseScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
