package com.example.mpti_mobile_point_of_sale.ui.screens.shop_employees

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mpti_mobile_point_of_sale.ui.components.DrawerMenuItem
import com.example.mpti_mobile_point_of_sale.ui.components.EmployeeProfileCard
import com.example.mpti_mobile_point_of_sale.ui.components.MptiTopAppBar
import com.example.mpti_mobile_point_of_sale.ui.components.PosNavigationDrawer
import com.example.mpti_mobile_point_of_sale.ui.components.PrimaryButton
import com.example.mpti_mobile_point_of_sale.ui.theme.Mpti_mobile_point_of_saleTheme
import kotlinx.coroutines.launch

@Composable
fun ShopEmployeesScreen(
    modifier: Modifier = Modifier,
    viewModel: ShopEmployeesViewModel = viewModel(),
    onOpenDrawer: (() -> Unit)? = null,
    onNavigateToCreateKasir: () -> Unit = {},
    menuItems: List<DrawerMenuItem> = emptyList(),
    onDrawerItemClick: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val internalDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val handleOpenDrawer: () -> Unit = onOpenDrawer ?: {
        coroutineScope.launch { internalDrawerState.open() }
    }

    val screenContent = @Composable {
        Scaffold(
            topBar = {
                MptiTopAppBar(
                    title = uiState.toko?.namaToko ?: "Shop Employees",
                    navigationIcon = {
                        IconButton(onClick = { handleOpenDrawer() }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Navigation Drawer",
                            )
                        }
                    },
                )
            },
            modifier = modifier,
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Max width button to add an employee -> navigates to CreateKasirScreen
                PrimaryButton(
                    text = "Add Employee",
                    onClick = onNavigateToCreateKasir,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Employees List (${uiState.employees.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.errorMessage != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                } else if (uiState.employees.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No employees found. Click 'Add Employee' to register one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(
                            items = uiState.employees,
                            key = { it.kasir.kasirId },
                        ) { kasirDenganProfile ->
                            val profile = kasirDenganProfile.profile
                            EmployeeProfileCard(
                                name = profile?.nama,
                                email = profile?.email,
                                phoneNumber = profile?.nomorTelephone,
                                kodeReferal = kasirDenganProfile.kasir.kodeReferalKasir,
                                address = profile?.alamat,
                            )
                        }
                    }
                }
            }
        }
    }

    if (onOpenDrawer == null) {
        PosNavigationDrawer(
            drawerState = internalDrawerState,
            menuItems = menuItems,
            onItemClick = { route ->
                coroutineScope.launch { internalDrawerState.close() }
                onDrawerItemClick(route)
            },
            content = screenContent,
        )
    } else {
        screenContent()
    }
}

@Preview(showBackground = true)
@Composable
fun ShopEmployeesScreenPreview() {
    Mpti_mobile_point_of_saleTheme {
        ShopEmployeesScreen()
    }
}
