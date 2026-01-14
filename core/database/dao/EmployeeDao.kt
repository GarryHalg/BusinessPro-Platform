package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.EmployeeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity): Long

    @Query("SELECT * FROM employees WHERE id = :employeeId")
    suspend fun getEmployeeById(employeeId: String): EmployeeEntity?

    @Query("SELECT * FROM employees WHERE company_id = :companyId")
    fun getEmployeesByCompanyFlow(companyId: String): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees WHERE phone = :phone")
    suspend fun getEmployeeByPhone(phone: String): EmployeeEntity?

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity): Int

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity): Int
}