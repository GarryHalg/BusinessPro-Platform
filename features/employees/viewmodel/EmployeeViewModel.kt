package com.businesspro.platform.features.employees.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businesspro.platform.data.models.Employee
import com.businesspro.platform.data.repositories.EmployeeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val employeeRepository: EmployeeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EmployeeUiState>(EmployeeUiState.Loading)
    val uiState: StateFlow<EmployeeUiState> = _uiState.asStateFlow()

    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees: StateFlow<List<Employee>> = _employees.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredEmployees = combine(_employees, _searchQuery) { employees, query ->
        if (query.isBlank()) {
            employees
        } else {
            employees.filter { employee ->
                employee.name.contains(query, ignoreCase = true) ||
                        employee.email?.contains(query, ignoreCase = true) == true ||
                        employee.position?.contains(query, ignoreCase = true) == true ||
                        employee.phone?.contains(query, ignoreCase = true) == true
            }
        }
    }

    fun loadEmployeesByCompanyId(companyId: String) {
        viewModelScope.launch {
            _uiState.value = EmployeeUiState.Loading
            try {
                employeeRepository.getEmployeesByCompanyId(companyId).collect { employeesList ->
                    _employees.value = employeesList
                    _uiState.value = if (employeesList.isEmpty()) {
                        EmployeeUiState.Empty
                    } else {
                        EmployeeUiState.Success
                    }
                }
            } catch (e: Exception) {
                _uiState.value = EmployeeUiState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getEmployeeById(id: String): Employee? {
        return employees.value.find { it.id == id }
    }

    suspend fun createEmployee(employee: Employee): Boolean {
        return try {
            employeeRepository.createEmployee(employee)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateEmployee(employee: Employee): Boolean {
        return try {
            employeeRepository.updateEmployee(employee)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteEmployee(employee: Employee): Boolean {
        return try {
            employeeRepository.deleteEmployee(employee)
            true
        } catch (e: Exception) {
            false
        }
    }
}

sealed class EmployeeUiState {
    object Loading : EmployeeUiState()
    object Success : EmployeeUiState()
    object Empty : EmployeeUiState()
    data class Error(val message: String) : EmployeeUiState()
}