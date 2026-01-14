package com.businesspro.platform.features.onboarding.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businesspro.platform.data.models.Company
import com.businesspro.platform.data.repositories.CompanyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    private val _inviteValidationState = MutableStateFlow<InviteValidationState>(InviteValidationState.Idle)
    val inviteValidationState: StateFlow<InviteValidationState> = _inviteValidationState.asStateFlow()

    init {
        checkRegisteredCompanies()
    }

    fun checkRegisteredCompanies() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Получаем активные компании
                val companies = companyRepository.getAllActiveCompanies()
                    .firstOrNull() ?: emptyList()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        hasCompanies = companies.isNotEmpty(),
                        companies = companies
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка при проверке компаний"
                    )
                }
            }
        }
    }

    fun validateInviteCode(inviteCode: String) {
        _inviteValidationState.value = InviteValidationState.Loading

        viewModelScope.launch {
            try {
                // Проверяем инвайт-код
                val company = companyRepository.getCompanyByInviteCode(inviteCode).firstOrNull()

                if (company != null) {
                    _inviteValidationState.value = InviteValidationState.Invalid("Компания с таким кодом уже существует")
                } else {
                    // TODO: Проверка инвайт-кода через API или локально
                    kotlinx.coroutines.delay(1000) // Имитация проверки

                    if (inviteCode.startsWith("BP-")) {
                        _inviteValidationState.value = InviteValidationState.Valid
                    } else {
                        _inviteValidationState.value = InviteValidationState.Invalid("Неверный формат инвайт-кода")
                    }
                }
            } catch (e: Exception) {
                _inviteValidationState.value = InviteValidationState.Error(e.message ?: "Ошибка проверки")
            }
        }
    }

    fun createCompany(
        inviteCode: String,
        name: String,
        industry: Company.IndustryType,
        ownerName: String,
        ownerEmail: String,
        ownerPhone: String
    ) {
        // Эта функция теперь в CompanyViewModel
        // Оставляем для совместимости, но перенаправляем
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Создаем компанию
                val company = Company(
                    inviteCode = inviteCode,
                    name = name,
                    industry = industry,
                    ownerName = ownerName,
                    ownerEmail = ownerEmail,
                    ownerPhone = ownerPhone
                )

                // TODO: Реальная регистрация через CompanyRepository
                kotlinx.coroutines.delay(2000)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        createdCompany = company,
                        hasCompanies = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка при создании компании"
                    )
                }
            }
        }
    }
}

sealed class OnboardingUiState {
    data object Loading : OnboardingUiState()
    data object NoCompanies : OnboardingUiState()
    data class HasCompanies(val companies: List<Company>) : OnboardingUiState()
    data class CompanyCreated(val company: Company) : OnboardingUiState()
    data class Error(val message: String) : OnboardingUiState()
}

sealed class InviteValidationState {
    data object Idle : InviteValidationState()
    data object Loading : InviteValidationState()
    data object Valid : InviteValidationState()
    data class Invalid(val message: String) : InviteValidationState()
    data class Error(val message: String) : InviteValidationState()
}