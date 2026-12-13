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
import com.example.mpti_mobile_point_of_sale.ui.screens.browse.StoreItemsBrowseScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.BarcodeScannerScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierCheckoutScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierPaymentMethod
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierPaymentScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierPaymentResultScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.cashier.CashierViewModel
import com.example.mpti_mobile_point_of_sale.ui.screens.createkasir.CreateKasirScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.login.LoginScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard.OwnerDashboardScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterScreen
import com.example.mpti_mobile_point_of_sale.ui.screens.register.RegisterState
import com.example.mpti_mobile_point_of_sale.ui.screens.shop_employees.ShopEmployeesScreen
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import kotlinx.coroutines.launch

enum class ScreenState {
    LOGIN, REGISTER, PIN_CREATION, DASHBOARD, STORE_ITEMS, SHOP_EMPLOYEES, CREATE_KASIR, CASHIER, CASHIER_BARCODE_SCANNER, CASHIER_CHECKOUT, CASHIER_PAYMENT, CASHIER_PAYMENT_RESULT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mpti_mobile_point_of_saleTheme {
                val context = LocalContext.current
                val sessionManager = remember { SessionManager(context) }
                val coroutineScope = rememberCoroutineScope()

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
                        if (sessionManager.getAccountType() == JenisAkun.KASIR) ScreenState.CASHIER
                        else ScreenState.DASHBOARD
                    } else {
                        ScreenState.LOGIN
                    }
                }
                var currentScreen by remember { mutableStateOf(startScreen) }
                var registerState by remember { mutableStateOf(RegisterState()) }
                var userRole by remember { mutableStateOf<JenisAkun?>(null) }
                val cashierViewModel = remember { CashierViewModel() }
                var cashierPaymentMethod by remember { mutableStateOf(CashierPaymentMethod.CASH) }
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

                LaunchedEffect(currentScreen) {
                    if (currentScreen in listOf(
                            ScreenState.DASHBOARD,
                            ScreenState.STORE_ITEMS,
                            ScreenState.SHOP_EMPLOYEES,
                            ScreenState.CREATE_KASIR,
                            ScreenState.CASHIER,
                            ScreenState.CASHIER_BARCODE_SCANNER,
                            ScreenState.CASHIER_CHECKOUT,
                            ScreenState.CASHIER_PAYMENT,
                            ScreenState.CASHIER_PAYMENT_RESULT
                        )
                    ) {
                        val accountId = sessionManager.getAccountId()
                        val db = PosDatabase.getDatabase(context)
                        val role = when (sessionManager.getAccountType()) {
                            JenisAkun.PEMILIK -> if (accountId != null && db.pemilikDao().getById(accountId) != null) JenisAkun.PEMILIK else null
                            JenisAkun.KASIR -> if (accountId != null && db.kasirDao().getById(accountId) != null) JenisAkun.KASIR else null
                            null -> null
                        }
                        userRole = role
                        when {
                            role == null -> {
                                sessionManager.clearSession()
                                currentScreen = ScreenState.LOGIN
                            }
                            role == JenisAkun.KASIR && currentScreen !in listOf(ScreenState.CASHIER, ScreenState.CASHIER_BARCODE_SCANNER, ScreenState.CASHIER_CHECKOUT, ScreenState.CASHIER_PAYMENT, ScreenState.CASHIER_PAYMENT_RESULT) -> currentScreen = ScreenState.CASHIER
                            role == JenisAkun.PEMILIK && currentScreen in listOf(ScreenState.CASHIER, ScreenState.CASHIER_BARCODE_SCANNER, ScreenState.CASHIER_CHECKOUT, ScreenState.CASHIER_PAYMENT, ScreenState.CASHIER_PAYMENT_RESULT) -> currentScreen = ScreenState.DASHBOARD
                        }
                    } else {
                        userRole = null
                    }
                }

                val menuItems = remember(userRole) {
                    when (userRole) {
                        JenisAkun.PEMILIK -> listOf(
                            DrawerMenuItem("Dashboard", "Dashboard"),
                            DrawerMenuItem("Store profile", "Store profile"),
                            DrawerMenuItem("Employees", "Employees"),
                            DrawerMenuItem("Store items", "Store items"),
                            DrawerMenuItem("Finance report", "Finance report"),
                            DrawerMenuItem("Settings", "Settings")
                        )
                        JenisAkun.KASIR -> listOf(DrawerMenuItem("Kasir", "Kasir"))
                        null -> emptyList()
                    }
                }

                PosNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = (userRole == JenisAkun.PEMILIK && currentScreen in listOf(ScreenState.DASHBOARD, ScreenState.STORE_ITEMS, ScreenState.SHOP_EMPLOYEES)) ||
                        (userRole == JenisAkun.KASIR && currentScreen == ScreenState.CASHIER),
                    menuItems = menuItems,
                    onItemClick = { route ->
                        coroutineScope.launch { drawerState.close() }
                        if (userRole == JenisAkun.PEMILIK) {
                            when (route) {
                                "Dashboard" -> currentScreen = ScreenState.DASHBOARD
                                "Employees" -> currentScreen = ScreenState.SHOP_EMPLOYEES
                                "Store items" -> currentScreen = ScreenState.STORE_ITEMS
                                // TODO: Connect drawer routes when the destination screens are available.
                            }
                        } else if (userRole == JenisAkun.KASIR && route == "Kasir") {
                            currentScreen = ScreenState.CASHIER
                        }
                    },
                    onLogout = if (userRole == JenisAkun.KASIR) {
                        {
                            coroutineScope.launch { drawerState.close() }
                            sessionManager.clearSession()
                            cashierViewModel.resetSession()
                            currentScreen = ScreenState.LOGIN
                        }
                    } else null
                ) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        when (currentScreen) {
                            ScreenState.LOGIN -> {
                                LoginScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onLoginSuccess = {
                                        currentScreen = if (sessionManager.getAccountType() == JenisAkun.KASIR) {
                                            ScreenState.CASHIER
                                        } else {
                                            ScreenState.DASHBOARD
                                        }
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
                                com.example.mpti_mobile_point_of_sale.ui.screens.createpin.CreatePinScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    registerState = registerState,
                                    onPinCreated = {
                                        currentScreen = ScreenState.DASHBOARD
                                    }
                                )
                            }
                            ScreenState.CASHIER -> {
                                CashierScreen(
                                    viewModel = cashierViewModel,
                                    onOpenCheckout = { currentScreen = ScreenState.CASHIER_CHECKOUT },
                                    onScanBarcode = { currentScreen = ScreenState.CASHIER_BARCODE_SCANNER },
                                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.CASHIER_BARCODE_SCANNER -> {
                                BarcodeScannerScreen(
                                    onClose = { currentScreen = ScreenState.CASHIER },
                                    onBarcodeDetected = { barcode ->
                                        val added = cashierViewModel.addScannedBarcode(barcode)
                                        if (added) currentScreen = ScreenState.CASHIER
                                        added
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.CASHIER_CHECKOUT -> {
                                CashierCheckoutScreen(
                                    viewModel = cashierViewModel,
                                    onBack = { currentScreen = ScreenState.CASHIER },
                                    onPay = { method ->
                                        cashierViewModel.clearPaymentResult()
                                        cashierPaymentMethod = method
                                        currentScreen = ScreenState.CASHIER_PAYMENT
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.CASHIER_PAYMENT -> {
                                CashierPaymentScreen(
                                    method = cashierPaymentMethod,
                                    viewModel = cashierViewModel,
                                    onBack = { currentScreen = ScreenState.CASHIER_CHECKOUT },
                                    onPaymentSuccess = { currentScreen = ScreenState.CASHIER_PAYMENT_RESULT },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.CASHIER_PAYMENT_RESULT -> {
                                CashierPaymentResultScreen(
                                    viewModel = cashierViewModel,
                                    onBackToCashier = {
                                        cashierViewModel.clearPaymentResult()
                                        currentScreen = ScreenState.CASHIER
                                    },
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.DASHBOARD -> {
                                OwnerDashboardScreen(
                                    onOpenDrawer = {
                                        coroutineScope.launch { drawerState.open() }
                                    },
                                    onSignOut = {
                                        sessionManager.clearSession()
                                        cashierViewModel.resetSession()
                                        viewModelStore.clear() // Clears all cached ViewModels to prevent state bleeding into new sessions
                                        currentScreen = ScreenState.LOGIN
                                    }
                                )
                            }
                            ScreenState.STORE_ITEMS -> {
                                StoreItemsBrowseScreen(
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                            ScreenState.SHOP_EMPLOYEES -> {
                                ShopEmployeesScreen(
                                    onOpenDrawer = {
                                        coroutineScope.launch { drawerState.open() }
                                    },
                                    onNavigateToCreateKasir = {
                                        currentScreen = ScreenState.CREATE_KASIR
                                    }
                                )
                            }
                            ScreenState.CREATE_KASIR -> {
                                CreateKasirScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onNavigateBack = {
                                        currentScreen = ScreenState.SHOP_EMPLOYEES
                                    },
                                    onSubmitSuccess = {
                                        currentScreen = ScreenState.SHOP_EMPLOYEES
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
