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

    suspend fun createEmployee(employee: Employee): Result<String> {
        return try {
            // TODO: Реализовать создание сотрудника
            Result.success("employee_id")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getEmployeesByCompany(companyId: String): Flow<List<Employee>> {
        return employeeDao.getEmployeesByCompanyFlow(companyId)
            .map { entities -> entities.map { Employee.fromEntity(it) } }
    }
}