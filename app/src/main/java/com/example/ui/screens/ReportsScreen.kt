package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Property
import com.example.data.RentCollection
import com.example.data.Tenant
import com.example.ui.RentCollectViewModel

@Composable
fun ReportsScreen(viewModel: RentCollectViewModel) {
    val properties by viewModel.properties.collectAsState()
    val tenants by viewModel.tenants.collectAsState()
    val collections by viewModel.rentCollections.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Monthly Totals", "Pending Rent", "History", "Yearly Summary")

    val currentMonthYear = "July 2026"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Financial Reports",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        // Scrollable Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth().testTag("reports_tab_row")
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = (selectedTab == index),
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) }
                )
            }
        }

        // Active Tab Display
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> MonthlyTotalsTab(collections)
                1 -> PendingRentTab(properties, tenants, collections, currentMonthYear)
                2 -> HistoryTab(collections, properties, tenants, viewModel)
                3 -> YearlySummaryTab(collections)
            }
        }
    }
}

@Composable
fun MonthlyTotalsTab(collections: List<RentCollection>) {
    // Group payments by Month & Year, and sum total revenues
    val monthlyGroups = collections.groupBy { it.monthAndYear }
        .mapValues { entry ->
            entry.value.sumOf { it.rentAmount + it.lateFee - it.discount }
        }
        .toList()
        .sortedByDescending { it.first } // Quick sort by month name

    if (monthlyGroups.isEmpty()) {
        EmptyReportState("No payments recorded yet to group.")
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(monthlyGroups) { (month, total) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = month,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Rs. ${total.toInt()}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PendingRentTab(
    properties: List<Property>,
    tenants: List<Tenant>,
    collections: List<RentCollection>,
    currentMonthYear: String
) {
    // Find all occupied properties that DO NOT have a rent collection for currentMonthYear
    val pendingProperties = properties
        .filter { it.tenantId != null }
        .filter { prop ->
            collections.none { col ->
                col.propertyId == prop.id && col.monthAndYear.equals(currentMonthYear, ignoreCase = true)
            }
        }

    if (pendingProperties.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text("All properties paid for $currentMonthYear!", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("No pending rent due this month.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Unpaid Rent List for $currentMonthYear",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC62828)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(pendingProperties) { prop ->
                    val tenantName = tenants.find { it.id == prop.tenantId }?.tenantName ?: "Unknown"
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = prop.propertyNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tenant: $tenantName",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Rs. ${prop.monthlyRentAmount.toInt()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFC62828)
                                )
                                Text(
                                    text = "Pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryTab(
    collections: List<RentCollection>,
    properties: List<Property>,
    tenants: List<Tenant>,
    viewModel: RentCollectViewModel
) {
    if (collections.isEmpty()) {
        EmptyReportState("No payment transactions recorded yet.")
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(collections) { col ->
                val prop = properties.find { it.id == col.propertyId }
                val tenant = tenants.find { it.id == col.tenantId }
                val totalAmount = col.rentAmount + col.lateFee - col.discount

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prop?.propertyNumber ?: "Unknown Property",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { viewModel.deleteCollection(col) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete transaction", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Tenant: ${tenant?.tenantName ?: "Unknown"}", style = MaterialTheme.typography.bodySmall)
                                Text("Month: ${col.monthAndYear}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Rs. ${totalAmount.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF2E7D32)
                                )
                                Text(
                                    text = "via ${col.paymentMethod}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearlySummaryTab(collections: List<RentCollection>) {
    val totalIncome = collections.sumOf { it.rentAmount + it.lateFee - it.discount }
    
    // Group by Payment Method
    val cashTotal = collections.filter { it.paymentMethod == "Cash" }.sumOf { it.rentAmount + it.lateFee - it.discount }
    val bankTotal = collections.filter { it.paymentMethod == "Bank" }.sumOf { it.rentAmount + it.lateFee - it.discount }
    val easypaisaTotal = collections.filter { it.paymentMethod == "Easypaisa" }.sumOf { it.rentAmount + it.lateFee - it.discount }
    val jazzcashTotal = collections.filter { it.paymentMethod == "JazzCash" }.sumOf { it.rentAmount + it.lateFee - it.discount }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("YEARLY SUMMARY (2026)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rs. ${totalIncome.toInt()}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1565C0)
                    )
                    Text("Total Income", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Text("Revenue Breakdown by Payment Method", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PaymentMethodSummaryRow(methodName = "Cash", amount = cashTotal, color = Color(0xFF4CAF50))
                PaymentMethodSummaryRow(methodName = "Bank / Wire Transfer", amount = bankTotal, color = Color(0xFF2196F3))
                PaymentMethodSummaryRow(methodName = "Easypaisa Mobile Wallet", amount = easypaisaTotal, color = Color(0xFFFF9800))
                PaymentMethodSummaryRow(methodName = "JazzCash Mobile Wallet", amount = jazzcashTotal, color = Color(0xFFE91E63))
            }
        }
    }
}

@Composable
fun PaymentMethodSummaryRow(methodName: String, amount: Double, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(color, RoundedCornerShape(2.dp))
                )
                Text(methodName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                text = "Rs. ${amount.toInt()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EmptyReportState(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
