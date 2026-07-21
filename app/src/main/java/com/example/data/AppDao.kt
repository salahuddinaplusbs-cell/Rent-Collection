package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Properties ---
    @Query("SELECT * FROM properties ORDER BY id DESC")
    fun getAllProperties(): Flow<List<Property>>

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Int): Property?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: Property)

    @Delete
    suspend fun deleteProperty(property: Property)

    // --- Tenants ---
    @Query("SELECT * FROM tenants ORDER BY id DESC")
    fun getAllTenants(): Flow<List<Tenant>>

    @Query("SELECT * FROM tenants WHERE id = :id")
    suspend fun getTenantById(id: Int): Tenant?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenant(tenant: Tenant)

    @Delete
    suspend fun deleteTenant(tenant: Tenant)

    // --- Rent Collections ---
    @Query("SELECT * FROM rent_collections ORDER BY transactionId DESC")
    fun getAllRentCollections(): Flow<List<RentCollection>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRentCollection(rentCollection: RentCollection)

    @Delete
    suspend fun deleteRentCollection(rentCollection: RentCollection)
}
