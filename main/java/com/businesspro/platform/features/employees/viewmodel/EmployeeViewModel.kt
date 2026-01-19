package com.businesspro.platform.features.employees.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businesspro.platform.data.models.Employee
import com.businesspro.platform.data.repositories.EmployeeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val employeeRepository: EmployeeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EmployeeUiState>(EmployeeUiState.Loading)
    val uiState: StateFlow<EmployeeUiState> = _uiState.asStateFlow()

    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    // Используем StateFlow напрямую для списка
    val employees: StateFlow<List<Employee>> = _employees.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // ИСПРАВЛЕНО: Добавлена явная типизация параметров в combine
    val filteredEmployees = combine(_employees, _searchQuery) { employeesList: List<Employee>, query: String ->
        if (query.isBlank()) {
            employeesList
        } else {
            employeesList.filter { employee ->
                employee.name.contains(query, ignoreCase = true) ||
                        (employee.email?.contains(query, ignoreCase = true) ?: false)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun loadEmployees(companyId: String) {
        viewModelScope.launch {
            _uiState.value = EmployeeUiState.Loading
            try {
                // ИСПРАВЛЕНО: вызов корректного имени метода
                employeeRepository.getEmployeesByCompanyId(companyId).collect { list ->
                    _employees.value = list
                    _uiState.value = if (list.isEmpty()) EmployeeUiState.Empty else EmployeeUiState.Success
                }
            } catch (e: Exception) {
                _uiState.value = EmployeeUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getEmployeeById(id: String): Employee? {
        return _employees.value.find { it.id == id }
    }

    // ИСПРАВЛЕНО: Обработка Result из репозитория
    suspend fun createEmployee(employee: Employee): Boolean {
        return employeeRepository.createEmployee(employee).isSuccess
    }

    suspend fun updateEmployee(employee: Employee): Boolean {
        return employeeRepository.updateEmployee(employee).isSuccess
    }

    suspend fun deleteEmployee(employee: Employee): Boolean {
        return employeeRepository.deleteEmployee(employee).isSuccess
    }
}

sealed class EmployeeUiState {
    object Loading : EmployeeUiState()
    object Success : EmployeeUiState()
    object Empty : EmployeeUiState()
    data class Error(val message: String) : EmployeeUiState()
}