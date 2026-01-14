package com.businesspro.platform.features.company.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businesspro.platform.data.models.Company
import com.businesspro.platform.data.repositories.CompanyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanyMainViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyMainUiState())
    val uiState: StateFlow<CompanyMainUiState> = _uiState.asStateFlow()

    fun loadCompany(companyId: String) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Загружаем компанию
                companyRepository.getCompanyById(companyId).collect { company ->
                    company?.let {
                        // Получаем статистику
                        val stats = companyRepository.getCompanyStats(companyId)

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                company = company,
                                stats = stats
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки компании"
                    )
                }
            }
        }
    }

    fun syncWithGitHub() {
        _uiState.update { it.copy(isSyncing = true) }

        viewModelScope.launch {
            try {
                // TODO: Реализовать синхронизацию
                kotlinx.coroutines.delay(2000)

                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncMessage = "Синхронизация завершена"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        error = "Ошибка синхронизации: ${e.message}"
                    )
                }
            }
        }
    }
}

data class CompanyMainUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val company: Company? = null,
    val stats: CompanyStats = CompanyStats(0, 0, 0.0),
    val error: String? = null,
    val syncMessage: String? = null
)

data class CompanyStats(
    val activeEmployees: Int,
    val activeTasks: Int,
    val totalRevenue: Double
)
