package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Tenant
import com.example.ui.RentCollectViewModel

// A preset of beautiful, friendly avatar emojis to mock photo upload.
private val AVATAR_PRESETS = listOf("👨‍💼", "👩‍💼", "👨‍🎓", "👩‍🎓", "👨‍💻", "👩‍💻", "👨‍🎨", "👩‍🎨", "👴", "👵", "🧔", "👱‍♀️")

@Composable
fun TenantsScreen(viewModel: RentCollectViewModel) {
    val tenants by viewModel.tenants.collectAsState()
    val properties by viewModel.properties.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingTenant by remember { mutableStateOf<Tenant?>(null) }

    // Form states
    var tenantName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var cnic by remember { mutableStateOf("") }
    var selectedAvatar by remember { mutableStateOf("👨‍💼") }
    var emergencyContact by remember { mutableStateOf("") }

    // Reset Form fields
    fun resetForm(tenant: Tenant? = null) {
        if (tenant != null) {
            tenantName = tenant.tenantName
            phoneNumber = tenant.phoneNumber
            cnic = tenant.cnic ?: ""
            selectedAvatar = tenant.photoUri ?: "👨‍💼"
            emergencyContact = tenant.emergencyContact
        } else {
            tenantName = ""
            phoneNumber = ""
            cnic = ""
            selectedAvatar = "👨‍💼"
            emergencyContact = ""
        }
    }

    // Filter tenants by search query
    val filteredTenants = tenants.filter {
        it.tenantName.contains(searchQuery, ignoreCase = true) ||
        it.phoneNumber.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Tenants Directory",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by Name or Phone") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tenant_search_bar"),
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                }
            )

            if (filteredTenants.isEmpty()) {
                // Empty state or search no results
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if (searchQuery.isEmpty()) Icons.Default.People else Icons.Default.PersonSearch,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "No tenants found" else "No matching results",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (searchQuery.isEmpty()) "Tap the '+' button below to add your first tenant." else "Try adjusting your search keywords.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTenants) { tenant ->
                        val rentedProperties = properties.filter { it.tenantId == tenant.id }
                        TenantCard(
                            tenant = tenant,
                            assignedProperties = rentedProperties,
                            onEdit = {
                                editingTenant = tenant
                                resetForm(tenant)
                                showFormDialog = true
                            },
                            onDelete = {
                                viewModel.deleteTenant(tenant)
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }

        // FAB to add tenant
        FloatingActionButton(
            onClick = {
                editingTenant = null
                resetForm()
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_tenant_fab"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Tenant")
        }

        // Add/Edit Tenant Dialog
        if (showFormDialog) {
            AlertDialog(
                onDismissRequest = { showFormDialog = false },
                title = {
                    Text(
                        text = if (editingTenant == null) "Add Tenant" else "Edit Tenant",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tenant Name
                        OutlinedTextField(
                            value = tenantName,
                            onValueChange = { tenantName = it },
                            label = { Text("Tenant Full Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tenant_name_input"),
                            singleLine = true
                        )

                        // Phone Number
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Phone Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // CNIC
                        OutlinedTextField(
                            value = cnic,
                            onValueChange = { cnic = it },
                            label = { Text("CNIC Number (optional)") },
                            placeholder = { Text("e.g. 35201-XXXXXXX-X") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Emergency Contact Name/Phone
                        OutlinedTextField(
                            value = emergencyContact,
                            onValueChange = { emergencyContact = it },
                            label = { Text("Emergency Contact (Name/Phone)") },
                            placeholder = { Text("e.g. Spouse / Brother - 0300-XXXXXXX") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Mock Photo Upload / Avatar Presets selection
                        Text("Select Tenant Profile Photo / Avatar", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AVATAR_PRESETS.take(6).forEach { avatar ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedAvatar == avatar) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable { selectedAvatar = avatar },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = avatar, fontSize = 24.sp)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AVATAR_PRESETS.takeLast(6).forEach { avatar ->
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedAvatar == avatar) MaterialTheme.colorScheme.primaryContainer
                                            else Color.Transparent
                                        )
                                        .clickable { selectedAvatar = avatar },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = avatar, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        modifier = Modifier.testTag("save_tenant_button"),
                        onClick = {
                            if (tenantName.isBlank() || phoneNumber.isBlank()) {
                                // Simple validation
                                return@Button
                            }

                            if (editingTenant == null) {
                                viewModel.addTenant(
                                    name = tenantName,
                                    phone = phoneNumber,
                                    cnic = if (cnic.isBlank()) null else cnic,
                                    photoUri = selectedAvatar,
                                    emergencyContact = emergencyContact
                                )
                            } else {
                                val updated = editingTenant!!.copy(
                                    tenantName = tenantName,
                                    phoneNumber = phoneNumber,
                                    cnic = if (cnic.isBlank()) null else cnic,
                                    photoUri = selectedAvatar,
                                    emergencyContact = emergencyContact
                                )
                                viewModel.updateTenant(updated)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TenantCard(
    tenant: Tenant,
    assignedProperties: List<com.example.data.Property>,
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Profile Photo Avatar
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tenant.photoUri ?: "👨‍💼",
                                fontSize = 28.sp
                            )
                        }
                    }

                    Column {
                        Text(
                            text = tenant.tenantName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = tenant.phoneNumber,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Edit/Delete actions
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Tenant", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Tenant", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

            // Details Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!tenant.cnic.isNullOrBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("CNIC:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(tenant.cnic, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Emergency Contact:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFC62828))
                    Text(tenant.emergencyContact, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Assigned Properties
            if (assignedProperties.isNotEmpty()) {
                Text(
                    text = "Occupying:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    assignedProperties.forEach { property ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "${property.propertyNumber} (${property.propertyType})",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No active property assigned. Links can be created in the Properties screen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
