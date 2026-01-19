package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.EmployeeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity)

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Delete
    suspend fun deleteEmployee(employee: EmployeeEntity)

    @Query("SELECT * FROM employees WHERE id = :employeeId")
    suspend fun getEmployeeById(employeeId: String): EmployeeEntity?

    @Query("SELECT * FROM employees WHERE company_id = :companyId ORDER BY name")
    fun getEmployeesByCompanyFlow(companyId: String): Flow<List<EmployeeEntity>>

    // МЕТОДЫ ДЛЯ СТАТИСТИКИ
    @Query("SELECT COUNT(*) FROM employees WHERE company_id = :companyId")
    suspend fun getCountByCompanyId(companyId: String): Int

    @Query("SELECT COUNT(*) FROM employees WHERE company_id = :companyId AND is_active = 1")
    suspend fun getActiveEmployeeCount(companyId: String): Int
}