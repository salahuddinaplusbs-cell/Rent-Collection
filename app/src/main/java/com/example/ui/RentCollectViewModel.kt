package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class RentReceipt(
    val receiptNumber: String,
    val tenantName: String,
    val propertyNumber: String,
    val monthAndYear: String,
    val rentAmount: Double,
    val lateFee: Double,
    val discount: Double,
    val totalPaid: Double,
    val paymentMethod: String,
    val dateString: String
)

class RentCollectViewModel(
    private val application: Application,
    private val repository: RentCollectRepository
) : AndroidViewModel(application) {

    // --- Database Streams ---
    val properties: StateFlow<List<Property>> = repository.allProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tenants: StateFlow<List<Tenant>> = repository.allTenants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rentCollections: StateFlow<List<RentCollection>> = repository.allRentCollections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Last Generated Receipt State ---
    var lastGeneratedReceipt by mutableStateOf<RentReceipt?>(null)
        private set

    fun clearReceipt() {
        lastGeneratedReceipt = null
    }

    // --- Mock UI Settings & Tools States ---
    var reminder3DaysBefore by mutableStateOf(true)
    var reminderOnDueDate by mutableStateOf(true)
    var reminderAfterDueDate by mutableStateOf(false)

    // --- Initial Seeding ---
    init {
        viewModelScope.launch {
            // Wait briefly for flows to collect, then check if we should seed mock data
            properties.take(1).collect { existingProperties ->
                tenants.take(1).collect { existingTenants ->
                    if (existingProperties.isEmpty() && existingTenants.isEmpty()) {
                        seedMockData()
                    }
                }
            }
        }
    }

    private suspend fun seedMockData() {
        // 1. Seed Tenants
        val t1 = Tenant(tenantName = "Ali Ahmed", phoneNumber = "+92 300 1234567", cnic = "35201-1234567-1", emergencyContact = "0300-9876543")
        val t2 = Tenant(tenantName = "Ayesha Khan", phoneNumber = "+92 312 7654321", cnic = "35201-7654321-2", emergencyContact = "0312-1112223")
        val t3 = Tenant(tenantName = "Muhammad Bilal", phoneNumber = "+92 321 4455667", cnic = "35201-4455667-3", emergencyContact = "0321-9988776")
        val t4 = Tenant(tenantName = "Sana Fatima", phoneNumber = "+92 333 5556667", cnic = "35201-5556667-4", emergencyContact = "0333-8889990")

        repository.insertTenant(t1)
        repository.insertTenant(t2)
        repository.insertTenant(t3)
        repository.insertTenant(t4)

        // Give a tiny moment for DB indices or just query
        // Normally Room assigns IDs sequentially 1, 2, 3, 4.
        
        // 2. Seed Properties
        val p1 = Property(propertyType = "Shop", propertyNumber = "Shop 101", address = "Anarkali Bazar, Lahore", monthlyRentAmount = 25000.0, securityDepositAmount = 50000.0, notes = "Prime corner commercial location", tenantId = 1)
        val p2 = Property(propertyType = "House", propertyNumber = "House A-45", address = "DHA Phase 5, Lahore", monthlyRentAmount = 75000.0, securityDepositAmount = 150000.0, notes = "3 bedroom modern luxury house", tenantId = 2)
        val p3 = Property(propertyType = "Shop", propertyNumber = "Shop 102", address = "Anarkali Bazar, Lahore", monthlyRentAmount = 22000.0, securityDepositAmount = 44000.0, notes = "Ground floor corner shop", tenantId = 3)
        val p4 = Property(propertyType = "House", propertyNumber = "House B-12", address = "Gulberg III, Lahore", monthlyRentAmount = 55000.0, securityDepositAmount = 110000.0, notes = "2 bedroom luxury apartment", tenantId = 4)
        val p5 = Property(propertyType = "Shop", propertyNumber = "Shop 204", address = "Liberty Market, Lahore", monthlyRentAmount = 35000.0, securityDepositAmount = 70000.0, notes = "Vacant commercial space", tenantId = null)

        repository.insertProperty(p1)
        repository.insertProperty(p2)
        repository.insertProperty(p3)
        repository.insertProperty(p4)
        repository.insertProperty(p5)

        // 3. Seed Rent Collections (Preceding 3 months: May 2026, June 2026, July 2026)
        // May 2026 (All paid)
        repository.insertRentCollection(RentCollection(propertyId = 1, tenantId = 1, monthAndYear = "May 2026", rentAmount = 25000.0, lateFee = 0.0, discount = 1000.0, paymentMethod = "Cash", paymentDate = createTime(2026, 4, 5)))
        repository.insertRentCollection(RentCollection(propertyId = 2, tenantId = 2, monthAndYear = "May 2026", rentAmount = 75000.0, lateFee = 1500.0, discount = 0.0, paymentMethod = "Bank", paymentDate = createTime(2026, 4, 10)))
        repository.insertRentCollection(RentCollection(propertyId = 3, tenantId = 3, monthAndYear = "May 2026", rentAmount = 22000.0, lateFee = 0.0, discount = 0.0, paymentMethod = "Easypaisa", paymentDate = createTime(2026, 4, 4)))
        repository.insertRentCollection(RentCollection(propertyId = 4, tenantId = 4, monthAndYear = "May 2026", rentAmount = 55000.0, lateFee = 0.0, discount = 0.0, paymentMethod = "JazzCash", paymentDate = createTime(2026, 4, 5)))

        // June 2026 (t1, t2, t4 paid. t3 pending)
        repository.insertRentCollection(RentCollection(propertyId = 1, tenantId = 1, monthAndYear = "June 2026", rentAmount = 25000.0, lateFee = 500.0, discount = 0.0, paymentMethod = "Cash", paymentDate = createTime(2026, 5, 8)))
        repository.insertRentCollection(RentCollection(propertyId = 2, tenantId = 2, monthAndYear = "June 2026", rentAmount = 75000.0, lateFee = 0.0, discount = 0.0, paymentMethod = "Bank", paymentDate = createTime(2026, 5, 3)))
        repository.insertRentCollection(RentCollection(propertyId = 4, tenantId = 4, monthAndYear = "June 2026", rentAmount = 55000.0, lateFee = 1000.0, discount = 500.0, paymentMethod = "Easypaisa", paymentDate = createTime(2026, 5, 12)))

        // July 2026 (t2 paid. t1, t3, t4 pending)
        repository.insertRentCollection(RentCollection(propertyId = 2, tenantId = 2, monthAndYear = "July 2026", rentAmount = 75000.0, lateFee = 0.0, discount = 0.0, paymentMethod = "Bank", paymentDate = createTime(2026, 6, 2)))
    }

    private fun createTime(year: Int, monthIndex: Int, day: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(year, monthIndex, day)
        return cal.timeInMillis
    }

    // --- Property CRUD Operations ---
    fun addProperty(
        type: String,
        number: String,
        address: String,
        rentAmount: Double,
        depositAmount: Double,
        notes: String,
        tenantId: Int?
    ) {
        viewModelScope.launch {
            val property = Property(
                propertyType = type,
                propertyNumber = number,
                address = address,
                monthlyRentAmount = rentAmount,
                securityDepositAmount = depositAmount,
                notes = notes,
                tenantId = tenantId
            )
            repository.insertProperty(property)
            showToast("Property '$number' saved successfully")
        }
    }

    fun updateProperty(property: Property) {
        viewModelScope.launch {
            repository.insertProperty(property)
            showToast("Property '${property.propertyNumber}' updated successfully")
        }
    }

    fun deleteProperty(property: Property) {
        viewModelScope.launch {
            repository.deleteProperty(property)
            showToast("Property '${property.propertyNumber}' deleted")
        }
    }

    // --- Tenant CRUD Operations ---
    fun addTenant(
        name: String,
        phone: String,
        cnic: String?,
        photoUri: String?,
        emergencyContact: String
    ) {
        viewModelScope.launch {
            val tenant = Tenant(
                tenantName = name,
                phoneNumber = phone,
                cnic = cnic,
                photoUri = photoUri,
                emergencyContact = emergencyContact
            )
            repository.insertTenant(tenant)
            showToast("Tenant '$name' added successfully")
        }
    }

    fun updateTenant(tenant: Tenant) {
        viewModelScope.launch {
            repository.insertTenant(tenant)
            showToast("Tenant '${tenant.tenantName}' updated")
        }
    }

    fun deleteTenant(tenant: Tenant) {
        viewModelScope.launch {
            // First unlink this tenant from any properties
            val props = properties.value
            props.forEach { p ->
                if (p.tenantId == tenant.id) {
                    repository.insertProperty(p.copy(tenantId = null))
                }
            }
            repository.deleteTenant(tenant)
            showToast("Tenant '${tenant.tenantName}' deleted and properties unlinked")
        }
    }

    // --- Rent Collection Action ---
    fun recordRentPayment(
        property: Property,
        tenant: Tenant,
        monthAndYear: String,
        rentAmount: Double,
        lateFee: Double,
        discount: Double,
        paymentMethod: String,
        remarks: String
    ) {
        viewModelScope.launch {
            val collection = RentCollection(
                propertyId = property.id,
                tenantId = tenant.id,
                monthAndYear = monthAndYear,
                rentAmount = rentAmount,
                lateFee = lateFee,
                discount = discount,
                paymentMethod = paymentMethod,
                paymentDate = System.currentTimeMillis(),
                remarks = remarks
            )
            repository.insertRentCollection(collection)

            // Auto-generate structured Receipt
            val receiptNo = "RC-${System.currentTimeMillis().toString().takeLast(6)}"
            val totalPaid = rentAmount + lateFee - discount
            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

            lastGeneratedReceipt = RentReceipt(
                receiptNumber = receiptNo,
                tenantName = tenant.tenantName,
                propertyNumber = property.propertyNumber,
                monthAndYear = monthAndYear,
                rentAmount = rentAmount,
                lateFee = lateFee,
                discount = discount,
                totalPaid = totalPaid,
                paymentMethod = paymentMethod,
                dateString = dateStr
            )

            showToast("Rent recorded & receipt generated!")
        }
    }

    fun deleteCollection(collection: RentCollection) {
        viewModelScope.launch {
            repository.deleteRentCollection(collection)
            showToast("Payment transaction deleted")
        }
    }

    // --- Backup & Restore UI Simulation ---
    fun triggerBackup(type: String) { // "Local" or "Cloud"
        viewModelScope.launch {
            showToast("$type Backup started...")
            kotlinx.coroutines.delay(1000)
            showToast("$type Backup completed successfully!")
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(application, msg, Toast.LENGTH_SHORT).show()
    }
}

class RentCollectViewModelFactory(
    private val application: Application,
    private val repository: RentCollectRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RentCollectViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RentCollectViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
