package com.example.mpti_mobile_point_of_sale.ui.screens.owner_dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.unit.sp
import com.example.mpti_mobile_point_of_sale.ui.components.AlertListCard
import com.example.mpti_mobile_point_of_sale.ui.components.DashboardSectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    viewModel: OwnerDashboardViewModel = viewModel(),
    onSignOut: () -> Unit = {}
) {
    val storeName by viewModel.storeName.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(storeName) },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Text("⋮", fontSize = 24.sp)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Store Profile") },
                            onClick = { 
                                showMenu = false
                                // TODO: Navigate to Store Profile
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            onClick = { 
                                showMenu = false
                                // TODO: Navigate to Settings
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Sign Out") },
                            onClick = {
                                showMenu = false
                                onSignOut()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { TodaySalesSummary() }
            item { ProfitAndLossSection() }
            item { SalesReportsSection() }
            item { StockAlertsSection() }
            item { ExpiringItemsSection() }
        }
    }
}

@Composable
fun TodaySalesSummary() {
    DashboardSectionCard(title = "Today's Sales Summary") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // FAKE DATA: Today's Revenue
            Column {
                Text("Revenue", style = MaterialTheme.typography.labelMedium)
                Text(
                    "$1,245.50",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // FAKE DATA: Today's Transactions
            Column(horizontalAlignment = Alignment.End) {
                Text("Transactions", style = MaterialTheme.typography.labelMedium)
                Text(
                    "42",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfitAndLossSection() {
    // FAKE DATA: Selected tab index representing Daily, Weekly, or Monthly
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily", "Weekly", "Monthly")

    DashboardSectionCard(title = "Profit & Loss") {
        PrimaryTabRow(selectedTabIndex = selectedTab, modifier = Modifier.padding(bottom = 12.dp)) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
                )
            }
        }

        // FAKE DATA: Profit & Loss based on selected tab
        val profitOrLoss = when(selectedTab) {
            0 -> "+$320.00"    // Daily
            1 -> "+$2,100.00"  // Weekly
            else -> "+$8,450.00" // Monthly
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Net Profit:", style = MaterialTheme.typography.bodyLarge)
            Text(profitOrLoss, style = MaterialTheme.typography.headlineSmall, color = Color(0xFF4CAF50))
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // FAKE ACTION: Print statement for PDF export
                println("Exporting Profit & Loss Statement to PDF...")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Export to PDF")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesReportsSection() {
    DashboardSectionCard(title = "Sales Reports") {
        Text(
            "Filter by date and payment method to monitor sales performance.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = false,
                onClick = { println("Opening Date Filter...") },
                label = { Text("Date Range") }
            )
            FilterChip(
                selected = false,
                onClick = { println("Opening Payment Method Filter...") },
                label = { Text("Payment Method") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { println("Generating Sales Report...") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Detailed Sales Report")
        }
    }
}

@Composable
fun StockAlertsSection() {
    val lowStockItems = listOf(
        "Whole Milk - 2 left",
        "Whole Wheat Bread - Out of Stock",
        "Coffee Beans - 1 bag left"
    )
    AlertListCard(
        title = "⚠️ Stock Alerts",
        items = lowStockItems,
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    )
}

@Composable
fun ExpiringItemsSection() {
    val expiringItems = listOf(
        "Greek Yogurt - Expiring Today",
        "Cheddar Cheese - Expiring in 2 Days",
        "Orange Juice - Expiring in 3 Days"
    )
    AlertListCard(
        title = "ℹ️ Expiring Soon",
        items = expiringItems,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(showBackground = true)
@Composable
fun OwnerDashboardScreenPreview() {
    MaterialTheme {
        OwnerDashboardScreen()
    }
}