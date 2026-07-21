package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Property
import com.example.data.Tenant
import com.example.ui.RentCollectViewModel

@Composable
fun PropertiesScreen(viewModel: RentCollectViewModel) {
    val properties by viewModel.properties.collectAsState()
    val tenants by viewModel.tenants.collectAsState()

    var showFormDialog by remember { mutableStateOf(false) }
    var editingProperty by remember { mutableStateOf<Property?>(null) }

    // Form states
    var propType by remember { mutableStateOf("House") } // "Shop" or "House"
    var propNumber by remember { mutableStateOf("") }
    var propAddress by remember { mutableStateOf("") }
    var monthlyRent by remember { mutableStateOf("") }
    var securityDeposit by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedTenantId by remember { mutableStateOf<Int?>(null) }

    // Reset Form fields
    fun resetForm(property: Property? = null) {
        if (property != null) {
            propType = property.propertyType
            propNumber = property.propertyNumber
            propAddress = property.address
            monthlyRent = property.monthlyRentAmount.toInt().toString()
            securityDeposit = property.securityDepositAmount.toInt().toString()
            notes = property.notes
            selectedTenantId = property.tenantId
        } else {
            propType = "House"
            propNumber = ""
            propAddress = ""
            monthlyRent = ""
            securityDeposit = ""
            notes = ""
            selectedTenantId = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (properties.isEmpty()) {
            // Empty State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.HomeWork,
                    contentDescription = "No properties",
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No properties added yet",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Tap the '+' button below to add your first property (House or Shop).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Properties Catalog (${properties.size})",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                items(properties) { property ->
                    PropertyCard(
                        property = property,
                        tenantName = tenants.find { it.id == property.tenantId }?.tenantName,
                        onEdit = {
                            editingProperty = property
                            resetForm(property)
                            showFormDialog = true
                        },
                        onDelete = {
                            viewModel.deleteProperty(property)
                        }
                    )
                }
                
                // Add padding item at the end to make sure we don't get blocked by FAB
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // FAB to add property
        FloatingActionButton(
            onClick = {
                editingProperty = null
                resetForm()
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_property_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Property")
        }

        // Add/Edit Dialog
        if (showFormDialog) {
            AlertDialog(
                onDismissRequest = { showFormDialog = false },
                title = {
                    Text(
                        text = if (editingProperty == null) "Add Property" else "Edit Property",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Property Type Selection Segmented
                        Text("Property Type", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { propType = "House" }
                            ) {
                                RadioButton(selected = (propType == "House"), onClick = { propType = "House" })
                                Text("House", modifier = Modifier.padding(start = 4.dp))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { propType = "Shop" }
                            ) {
                                RadioButton(selected = (propType == "Shop"), onClick = { propType = "Shop" })
                                Text("Shop", modifier = Modifier.padding(start = 4.dp))
                            }
                        }

                        // Property Number
                        OutlinedTextField(
                            value = propNumber,
                            onValueChange = { propNumber = it },
                            label = { Text("Property Name/Number") },
                            placeholder = { Text("e.g. House A-45, Shop 101") },
                            modifier = Modifier.fillMaxWidth().testTag("property_number_input"),
                            singleLine = true
                        )

                        // Address
                        OutlinedTextField(
                            value = propAddress,
                            onValueChange = { propAddress = it },
                            label = { Text("Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 3
                        )

                        // Monthly Rent Amount
                        OutlinedTextField(
                            value = monthlyRent,
                            onValueChange = { monthlyRent = it },
                            label = { Text("Monthly Rent Amount (Rs.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Security Deposit Amount
                        OutlinedTextField(
                            value = securityDeposit,
                            onValueChange = { securityDeposit = it },
                            label = { Text("Security Deposit (Rs.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Notes
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 2
                        )

                        // Optional Tenant Assignment Dropdown
                        Text("Assign Tenant (optional)", style = MaterialTheme.typography.labelMedium)
                        var expandedTenantDropdown by remember { mutableStateOf(false) }
                        val selectedTenant = tenants.find { it.id == selectedTenantId }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedTenantDropdown = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedTenant?.tenantName ?: "No assigned tenant (Vacant)",
                                    color = if (selectedTenant != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedTenantDropdown,
                                onDismissRequest = { expandedTenantDropdown = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("No tenant (Vacant)") },
                                    onClick = {
                                        selectedTenantId = null
                                        expandedTenantDropdown = false
                                    }
                                )
                                tenants.forEach { tenant ->
                                    DropdownMenuItem(
                                        text = { Text(tenant.tenantName) },
                                        onClick = {
                                            selectedTenantId = tenant.id
                                            expandedTenantDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        modifier = Modifier.testTag("save_property_button"),
                        onClick = {
                            val rent = monthlyRent.toDoubleOrNull() ?: 0.0
                            val deposit = securityDeposit.toDoubleOrNull() ?: 0.0

                            if (propNumber.isBlank()) {
                                // Basic validation
                                return@Button
                            }

                            if (editingProperty == null) {
                                viewModel.addProperty(
                                    type = propType,
                                    number = propNumber,
                                    address = propAddress,
                                    rentAmount = rent,
                                    depositAmount = deposit,
                                    notes = notes,
                                    tenantId = selectedTenantId
                                )
                            } else {
                                val updated = editingProperty!!.copy(
                                    propertyType = propType,
                                    propertyNumber = propNumber,
                                    address = propAddress,
                                    monthlyRentAmount = rent,
                                    securityDepositAmount = deposit,
                                    notes = notes,
                                    tenantId = selectedTenantId
                                )
                                viewModel.updateProperty(updated)
                            }
                            showFormDialog = false
                        }
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFormDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun PropertyCard(
    property: Property,
    tenantName: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (property.propertyType == "Shop") Icons.Default.Storefront else Icons.Default.Home,
                        contentDescription = property.propertyType,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = property.propertyNumber,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                // Type Badge
                Surface(
                    color = if (property.propertyType == "Shop") Color(0xFFE3F2FD) else Color(0xFFF3E5F5),
                    contentColor = if (property.propertyType == "Shop") Color(0xFF0D47A1) else Color(0xFF4A148C),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = property.propertyType,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Address: ${property.address}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Monthly Rent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Rs. ${property.monthlyRentAmount.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Column {
                    Text("Security Deposit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Rs. ${property.securityDepositAmount.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                }
            }

            if (tenantName != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Tenant",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Rented to: $tenantName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = "Vacant",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Vacant (No active tenant)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (property.notes.isNotBlank()) {
                Text(
                    text = "Notes: ${property.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }

            // Edit / Delete Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Property",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Property",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
