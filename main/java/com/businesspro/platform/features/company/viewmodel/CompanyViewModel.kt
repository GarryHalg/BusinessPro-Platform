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
class CompanyViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyRegistrationUiState())
    val uiState: StateFlow<CompanyRegistrationUiState> = _uiState.asStateFlow()

    fun validateInviteCode(inviteCode: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            // Имитация проверки инвайт-кода
            kotlinx.coroutines.delay(1000)

            if (inviteCode.startsWith("BP-") && inviteCode.length >= 8) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isInviteValid = true,
                        successMessage = "Инвайт-код действителен"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isInviteValid = false,
                        error = "Неверный формат инвайт-кода. Пример: BP-1234-ABCD"
                    )
                }
            }
        }
    }

    fun createCompany(
        inviteCode: String,
        name: String,
        industry: Company.IndustryType,
        ownerName: String,
        ownerEmail: String,
        ownerPhone: String,
        githubToken: String = "" // Временное значение - нужно будет получать из настроек
    ) {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val company = Company(
                inviteCode = inviteCode,
                name = name,
                industry = industry,
                ownerName = ownerName,
                ownerEmail = ownerEmail,
                ownerPhone = ownerPhone
            )

            val result = companyRepository.createCompany(company, githubToken)

            result.onSuccess { companyId ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        createdCompanyId = companyId,
                        successMessage = "Компания успешно создана!"
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message ?: "Ошибка при создании компании",
                        isInviteValid = null
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }
}

data class CompanyRegistrationUiState(
    val isLoading: Boolean = false,
    val isInviteValid: Boolean? = null,
    val createdCompanyId: String? = null,
    val error: String? = null,
    val successMessage: String? = null
)