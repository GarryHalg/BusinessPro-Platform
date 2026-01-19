package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.CustomerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: String): CustomerEntity?

    @Query("SELECT * FROM customers WHERE company_id = :companyId")
    fun getByCompanyId(companyId: String): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE company_id = :companyId AND is_active = :isActive")
    fun getByCompanyIdAndStatus(companyId: String, isActive: Boolean): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE name LIKE :searchQuery OR phone LIKE :searchQuery")
    fun searchCustomers(searchQuery: String): Flow<List<CustomerEntity>>

    // Добавлена поддержка поиска по конкретной компании
    @Query("SELECT * FROM customers WHERE company_id = :companyId AND (name LIKE :searchQuery OR phone LIKE :searchQuery)")
    fun searchByCompanyId(companyId: String, searchQuery: String): Flow<List<CustomerEntity>>

    @Query("SELECT COUNT(*) FROM customers WHERE company_id = :companyId")
    suspend fun getCountByCompanyId(companyId: String): Int

    // Добавлен подсчет по статусу
    @Query("SELECT COUNT(*) FROM customers WHERE company_id = :companyId AND is_active = :isActive")
    suspend fun getCountByCompanyIdAndStatus(companyId: String, isActive: Boolean): Int

    @Query("SELECT * FROM customers ORDER BY created_at DESC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>
}