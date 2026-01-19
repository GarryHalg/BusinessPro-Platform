package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.CompanyDao
import com.businesspro.platform.core.database.dao.EmployeeDao
import com.businesspro.platform.data.models.Employee
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmployeeRepository @Inject constructor(
    private val employeeDao: EmployeeDao,
    private val companyDao: CompanyDao
) {

    // Исправлено название для ViewModel
    fun getEmployeesByCompanyId(companyId: String): Flow<List<Employee>> {
        return employeeDao.getEmployeesByCompanyFlow(companyId)
            .map { entities ->
                entities.map { Employee.fromEntity(it) }
            }
    }

    suspend fun createEmployee(employee: Employee): Result<Unit> {
        return try {
            employeeDao.insertEmployee(employee.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEmployee(employee: Employee): Result<Unit> {
        return try {
            employeeDao.updateEmployee(employee.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEmployee(employee: Employee): Result<Unit> {
        return try {
            employeeDao.deleteEmployee(employee.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}