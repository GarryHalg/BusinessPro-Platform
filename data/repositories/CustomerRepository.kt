package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.CustomerDao
import com.businesspro.platform.data.models.Customer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository @Inject constructor(
    private val customerDao: CustomerDao
) {

    suspend fun createCustomer(customer: Customer) {
        customerDao.insert(customer.toEntity())
    }

    suspend fun updateCustomer(customer: Customer) {
        customerDao.update(customer.toEntity())
    }

    suspend fun deleteCustomer(customer: Customer) {
        customerDao.delete(customer.toEntity())
    }

    suspend fun getCustomerById(id: String): Customer? {
        return customerDao.getById(id)?.toModel()
    }

    fun getCustomersByCompanyId(companyId: String): Flow<List<Customer>> {
        return customerDao.getByCompanyId(companyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getActiveCustomersByCompanyId(companyId: String): Flow<List<Customer>> {
        return customerDao.getByCompanyIdAndStatus(companyId, true).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun searchCustomers(searchQuery: String): Flow<List<Customer>> {
        return customerDao.searchCustomers(searchQuery).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun searchCustomersByCompanyId(companyId: String, searchQuery: String): Flow<List<Customer>> {
        return customerDao.searchByCompanyId(companyId, searchQuery).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getCustomerCountByCompanyId(companyId: String): Int {
        return customerDao.getCountByCompanyId(companyId)
    }

    suspend fun getActiveCustomerCountByCompanyId(companyId: String): Int {
        return customerDao.getCountByCompanyIdAndStatus(companyId, true)
    }

    // Mapper функции
    private fun Customer.toEntity(): com.businesspro.platform.core.database.entities.CustomerEntity {
        return com.businesspro.platform.core.database.entities.CustomerEntity(
            id = id,
            companyId = companyId,
            name = name,
            email = email,
            phone = phone,
            address = address,
            companyName = companyName,
            contactPerson = contactPerson,
            taxId = taxId,
            notes = notes,
            category = category?.name,
            rating = rating,
            lastContactDate = lastContactDate?.time,
            isActive = isActive,
            createdAt = createdAt.time,
            updatedAt = updatedAt.time,
            githubSyncStatus = githubSyncStatus.name
        )
    }

    private fun com.businesspro.platform.core.database.entities.CustomerEntity.toModel(): Customer {
        return Customer(
            id = id,
            companyId = companyId,
            name = name,
            email = email,
            phone = phone,
            address = address,
            companyName = companyName,
            contactPerson = contactPerson,
            taxId = taxId,
            notes = notes,
            category = Customer.Category.fromString(category ?: "REGULAR"),
            rating = rating,
            lastContactDate = lastContactDate?.let { Date(it) },
            isActive = isActive,
            createdAt = Date(createdAt),
            updatedAt = Date(updatedAt),
            githubSyncStatus = Customer.SyncStatus.fromString(githubSyncStatus)
        )
    }
}