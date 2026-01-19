package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.CustomerDao
import com.businesspro.platform.core.database.entities.CustomerEntity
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
        return customerDao.getByCompanyId(companyId).map { entities: List<CustomerEntity> ->
            entities.map { it.toModel() }
        }
    }

    fun getActiveCustomersByCompanyId(companyId: String): Flow<List<Customer>> {
        return customerDao.getByCompanyIdAndStatus(companyId, true).map { entities: List<CustomerEntity> ->
            entities.map { it.toModel() }
        }
    }

    fun searchCustomers(searchQuery: String): Flow<List<Customer>> {
        val query = "%$searchQuery%"
        return customerDao.searchCustomers(query).map { entities: List<CustomerEntity> ->
            entities.map { it.toModel() }
        }
    }

    fun searchCustomersByCompanyId(companyId: String, searchQuery: String): Flow<List<Customer>> {
        val query = "%$searchQuery%"
        return customerDao.searchByCompanyId(companyId, query).map { entities: List<CustomerEntity> ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getCustomerCountByCompanyId(companyId: String): Int {
        return customerDao.getCountByCompanyId(companyId)
    }

    suspend fun getActiveCustomerCountByCompanyId(companyId: String): Int {
        return customerDao.getCountByCompanyIdAndStatus(companyId, true)
    }

    // Mapper функции исправлены под структуру CustomerEntity (2).kt
    private fun Customer.toEntity(): CustomerEntity {
        return CustomerEntity(
            id = id,
            companyId = companyId,
            name = name,
            // Превращаем String? в String, так как в Entity поле обязательно
            phone = phone ?: "",
            email = email,
            address = address,
            notes = notes ?: "",
            isActive = isActive,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    private fun CustomerEntity.toModel(): Customer {
        return Customer(
            id = id,
            companyId = companyId,
            name = name,
            email = email,
            phone = if (phone.isEmpty()) null else phone,
            address = address,
            // Поля ниже отсутствуют в Entity, используем значения по умолчанию из модели
            companyName = null,
            contactPerson = null,
            taxId = null,
            notes = notes,
            category = Customer.Category.REGULAR,
            rating = null,
            lastContactDate = null,
            isActive = isActive,
            createdAt = createdAt,
            updatedAt = updatedAt,
            githubSyncStatus = Customer.SyncStatus.PENDING
        )
    }
}