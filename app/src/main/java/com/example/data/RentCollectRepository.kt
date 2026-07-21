package com.example.data

import kotlinx.coroutines.flow.Flow

class RentCollectRepository(private val appDao: AppDao) {
    val allProperties: Flow<List<Property>> = appDao.getAllProperties()
    val allTenants: Flow<List<Tenant>> = appDao.getAllTenants()
    val allRentCollections: Flow<List<RentCollection>> = appDao.getAllRentCollections()

    suspend fun getPropertyById(id: Int): Property? = appDao.getPropertyById(id)
    suspend fun getTenantById(id: Int): Tenant? = appDao.getTenantById(id)

    suspend fun insertProperty(property: Property) = appDao.insertProperty(property)
    suspend fun deleteProperty(property: Property) = appDao.deleteProperty(property)

    suspend fun insertTenant(tenant: Tenant) = appDao.insertTenant(tenant)
    suspend fun deleteTenant(tenant: Tenant) = appDao.deleteTenant(tenant)

    suspend fun insertRentCollection(rentCollection: RentCollection) = appDao.insertRentCollection(rentCollection)
    suspend fun deleteRentCollection(rentCollection: RentCollection) = appDao.deleteRentCollection(rentCollection)
}
