package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class Property(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val propertyType: String, // "Shop" or "House"
    val propertyNumber: String,
    val address: String,
    val monthlyRentAmount: Double,
    val securityDepositAmount: Double,
    val notes: String = "",
    val tenantId: Int? = null // Linked Tenant ID
)

@Entity(tableName = "tenants")
data class Tenant(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tenantName: String,
    val phoneNumber: String,
    val cnic: String? = null,
    val photoUri: String? = null, // Path/URI for photo
    val emergencyContact: String
)

@Entity(tableName = "rent_collections")
data class RentCollection(
    @PrimaryKey(autoGenerate = true) val transactionId: Int = 0,
    val propertyId: Int,
    val tenantId: Int, // Linked tenant ID
    val monthAndYear: String, // e.g., "July 2026"
    val rentAmount: Double,
    val lateFee: Double = 0.0,
    val discount: Double = 0.0,
    val paymentMethod: String, // "Cash", "Bank", "Easypaisa", "JazzCash"
    val paymentDate: Long = System.currentTimeMillis(),
    val remarks: String = ""
)
