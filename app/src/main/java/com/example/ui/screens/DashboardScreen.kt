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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Property
import com.example.data.RentCollection
import com.example.data.Tenant
import com.example.ui.RentCollectViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: RentCollectViewModel,
    onNavigateToSection: (String) -> Unit
) {
    val properties by viewModel.properties.collectAsState()
    val tenants by viewModel.tenants.collectAsState()
    val collections by viewModel.rentCollections.collectAsState()

    // Active tracking month as per user context
    val currentMonthYear = "July 2026"
    val last3Months = listOf("May 2026", "June 2026", "July 2026")

    // --- Dynamic Metrics ---
    val totalProperties = properties.size
    val totalShops = properties.count { it.propertyType == "Shop" }
    val totalHouses = properties.count { it.propertyType == "House" }

    // Collected this month (July 2026)
    val collectedThisMonth = collections
        .filter { it.monthAndYear.equals(currentMonthYear, ignoreCase = true) }
        .sumOf { it.rentAmount + it.lateFee - it.discount }

    // Pending Rent (July 2026) - sum of rent for occupied properties not yet paid for July 2026
    val pendingThisMonth = properties
        .filter { it.tenantId != null }
        .filter { prop ->
            collections.none { col ->
                col.propertyId == prop.id && col.monthAndYear.equals(currentMonthYear, ignoreCase = true)
            }
        }
        .sumOf { it.monthlyRentAmount }

    val totalIncome = collections.sumOf { it.rentAmount + it.lateFee - it.discount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "RentCollect Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Status for $currentMonthYear",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Summary Cards Grid (2-column flow row)
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                maxItemsInEachRow = 2,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()

                SummaryCard(
                    title = "Total Properties",
                    value = "$totalProperties",
                    icon = Icons.Default.HomeWork,
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = modifier
                )
                SummaryCard(
                    title = "Shops / Houses",
                    value = "$totalShops / $totalHouses",
                    icon = Icons.Default.Storefront,
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = modifier
                )
                SummaryCard(
                    title = "Collected (Month)",
                    value = "Rs. ${collectedThisMonth.toInt()}",
                    icon = Icons.Default.CheckCircle,
                    valueColor = Color(0xFF2E7D32), // Custom green
                    backgroundColor = Color(0xFFE8F5E9),
                    modifier = modifier
                )
                SummaryCard(
                    title = "Pending (Month)",
                    value = "Rs. ${pendingThisMonth.toInt()}",
                    icon = Icons.Default.Pending,
                    valueColor = Color(0xFFC62828), // Custom red
                    backgroundColor = Color(0xFFFFEBEE),
                    modifier = modifier
                )
                SummaryCard(
                    title = "Total Lifetime Income",
                    value = "Rs. ${totalIncome.toInt()}",
                    icon = Icons.Default.AccountBalanceWallet,
                    valueColor = Color(0xFF1565C0), // Royal Blue
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Monthly Status Grid Header
        item {
            Text(
                text = "3-Month Collection Status",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Grid Rows
        if (properties.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No properties configured yet.\nGo to 'Properties' to add some!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(properties) { property ->
                val tenant = tenants.find { it.id == property.tenantId }
                val tenantName = tenant?.tenantName ?: "Vacant"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (property.tenantId == null) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left Info
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                text = property.propertyNumber,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Tenant: $tenantName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Rent: Rs. ${property.monthlyRentAmount.toInt()}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Right Statuses (Last 3 Months)
                        Row(
                            modifier = Modifier.weight(1.8f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            last3Months.forEach { month ->
                                val isPaid = collections.any { col ->
                                    col.propertyId == property.id && col.monthAndYear.equals(month, ignoreCase = true)
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    // Short month name e.g., "Jul"
                                    val shortMonth = month.substringBefore(" ")
                                    Text(
                                        text = shortMonth,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (property.tenantId == null) {
                                        // Vacant property
                                        Text(
                                            text = "—",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                    } else {
                                        if (isPaid) {
                                            Text(
                                                text = "✅",
                                                style = MaterialTheme.typography.bodyLarge,
                                                modifier = Modifier.testTag("status_paid_${property.id}_$shortMonth")
                                            )
                                        } else {
                                            Text(
                                                text = "❌",
                                                style = MaterialTheme.typography.bodyLarge,
                                                modifier = Modifier.testTag("status_pending_${property.id}_$shortMonth")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(
    title: String,
    value: String,
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = valueColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = valueColor
            )
        }
    }
}
