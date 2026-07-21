package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Property
import com.example.data.Tenant
import com.example.ui.RentCollectViewModel

private val PAYMENT_METHODS = listOf("Cash", "Bank", "Easypaisa", "JazzCash")
private val MONTHS_PRESETS = listOf(
    "January 2026", "February 2026", "March 2026", "April 2026",
    "May 2026", "June 2026", "July 2026", "August 2026",
    "September 2026", "October 2026", "November 2026", "December 2026"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentCollectionScreen(viewModel: RentCollectViewModel) {
    val properties by viewModel.properties.collectAsState()
    val tenants by viewModel.tenants.collectAsState()
    val lastReceipt = viewModel.lastGeneratedReceipt

    // Only rented properties can have rent collected
    val rentedProperties = properties.filter { it.tenantId != null }

    // Form inputs
    var selectedProperty by remember { mutableStateOf<Property?>(null) }
    var selectedMonth by remember { mutableStateOf("July 2026") }
    var rentAmountInput by remember { mutableStateOf("") }
    var lateFeeInput by remember { mutableStateOf("") }
    var discountInput by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Cash") }
    var remarksInput by remember { mutableStateOf("") }

    var propDropdownExpanded by remember { mutableStateOf(false) }
    var monthDropdownExpanded by remember { mutableStateOf(false) }
    var paymentDropdownExpanded by remember { mutableStateOf(false) }

    // Validation error state
    var validationError by remember { mutableStateOf<String?>(null) }

    // Auto-fill rent when property is selected
    LaunchedEffect(selectedProperty) {
        selectedProperty?.let {
            rentAmountInput = it.monthlyRentAmount.toInt().toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Record Rent Payment",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Property Dropdown Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Select Property *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { propDropdownExpanded = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("select_property_dropdown"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            val activeTenant = tenants.find { it.id == selectedProperty?.tenantId }
                            val displayText = if (selectedProperty != null) {
                                "${selectedProperty!!.propertyNumber} (${activeTenant?.tenantName ?: "Vacant"})"
                            } else {
                                "Select a Property"
                            }
                            Text(displayText, textAlign = TextAlign.Start, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = propDropdownExpanded,
                            onDismissRequest = { propDropdownExpanded = false }
                        ) {
                            if (rentedProperties.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No rented properties available") },
                                    onClick = { propDropdownExpanded = false }
                                )
                            } else {
                                rentedProperties.forEach { prop ->
                                    val tenant = tenants.find { it.id == prop.tenantId }
                                    DropdownMenuItem(
                                        text = { Text("${prop.propertyNumber} - ${tenant?.tenantName ?: "No Tenant"}") },
                                        onClick = {
                                            selectedProperty = prop
                                            propDropdownExpanded = false
                                            validationError = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Month Dropdown Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rent Month & Year *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { monthDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(selectedMonth, textAlign = TextAlign.Start, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = monthDropdownExpanded,
                            onDismissRequest = { monthDropdownExpanded = false }
                        ) {
                            MONTHS_PRESETS.forEach { month ->
                                DropdownMenuItem(
                                    text = { Text(month) },
                                    onClick = {
                                        selectedMonth = month
                                        monthDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Rent Amount (Auto-filled but editable if custom adjustments are needed)
                OutlinedTextField(
                    value = rentAmountInput,
                    onValueChange = { rentAmountInput = it },
                    label = { Text("Rent Amount (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rent_amount_input"),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) }
                )

                // Late Fee
                OutlinedTextField(
                    value = lateFeeInput,
                    onValueChange = { lateFeeInput = it },
                    label = { Text("Late Fee (Rs.) (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("0") }
                )

                // Discount
                OutlinedTextField(
                    value = discountInput,
                    onValueChange = { discountInput = it },
                    label = { Text("Discount / Rebate (Rs.) (optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("0") }
                )

                // Payment Method dropdown
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Payment Method *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { paymentDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(selectedPaymentMethod, textAlign = TextAlign.Start, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = paymentDropdownExpanded,
                            onDismissRequest = { paymentDropdownExpanded = false }
                        ) {
                            PAYMENT_METHODS.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method) },
                                    onClick = {
                                        selectedPaymentMethod = method
                                        paymentDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Remarks
                OutlinedTextField(
                    value = remarksInput,
                    onValueChange = { remarksInput = it },
                    label = { Text("Remarks / Extra Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 2
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Save Collection button
                Button(
                    onClick = {
                        val prop = selectedProperty
                        if (prop == null) {
                            validationError = "Please select a property first."
                            return@Button
                        }
                        val rent = rentAmountInput.toDoubleOrNull() ?: 0.0
                        if (rent <= 0) {
                            validationError = "Please enter a valid rent amount."
                            return@Button
                        }

                        val activeTenant = tenants.find { it.id == prop.tenantId }
                        if (activeTenant == null) {
                            validationError = "No tenant is linked to this property."
                            return@Button
                        }

                        val lateFee = lateFeeInput.toDoubleOrNull() ?: 0.0
                        val discount = discountInput.toDoubleOrNull() ?: 0.0

                        viewModel.recordRentPayment(
                            property = prop,
                            tenant = activeTenant,
                            monthAndYear = selectedMonth,
                            rentAmount = rent,
                            lateFee = lateFee,
                            discount = discount,
                            paymentMethod = selectedPaymentMethod,
                            remarks = remarksInput
                        )

                        // Clear fields on success
                        selectedProperty = null
                        lateFeeInput = ""
                        discountInput = ""
                        remarksInput = ""
                        validationError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_rent_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save & Generate Receipt", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Rent Receipt Modal Dialog
    if (lastReceipt != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearReceipt() },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32)
                    )
                    Text("Digital Rent Receipt", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                // Styled physical thermal receipt mockup
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .background(Color(0xFFFAFAFA))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "RENTCOLLECT SERVICES",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp)
                        )
                        Text(
                            text = "OFFICIAL CASH RECEIPT",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "--------------------------------------",
                            fontFamily = FontFamily.Monospace,
                            color = Color.LightGray
                        )
                    }

                    // Key fields
                    ReceiptRow(label = "Receipt No:", value = lastReceipt.receiptNumber)
                    ReceiptRow(label = "Date & Time:", value = lastReceipt.dateString)
                    ReceiptRow(label = "Tenant Name:", value = lastReceipt.tenantName, highlight = true)
                    ReceiptRow(label = "Property No:", value = lastReceipt.propertyNumber)
                    ReceiptRow(label = "Rent Month:", value = lastReceipt.monthAndYear)

                    Text(
                        text = "--------------------------------------",
                        fontFamily = FontFamily.Monospace,
                        color = Color.LightGray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Financial ledger Breakdown
                    ReceiptRow(label = "Rent Amount:", value = "Rs. ${lastReceipt.rentAmount.toInt()}")
                    if (lastReceipt.lateFee > 0) {
                        ReceiptRow(label = "Late Fee (+):", value = "Rs. ${lastReceipt.lateFee.toInt()}", valueColor = Color(0xFFC62828))
                    }
                    if (lastReceipt.discount > 0) {
                        ReceiptRow(label = "Discount (-):", value = "Rs. ${lastReceipt.discount.toInt()}", valueColor = Color(0xFF2E7D32))
                    }

                    Text(
                        text = "--------------------------------------",
                        fontFamily = FontFamily.Monospace,
                        color = Color.LightGray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Net Paid Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOTAL PAID:",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Rs. ${lastReceipt.totalPaid.toInt()}",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    ReceiptRow(label = "Paid via:", value = lastReceipt.paymentMethod)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Thank you for prompt payment!",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    modifier = Modifier.testTag("close_receipt_button"),
                    onClick = { viewModel.clearReceipt() }
                ) {
                    Text("Close Receipt")
                }
            }
        )
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    valueColor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = Color.DarkGray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
