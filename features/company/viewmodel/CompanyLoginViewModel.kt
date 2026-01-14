package com.businesspro.platform.features.company.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.businesspro.platform.data.repositories.CompanyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompanyLoginViewModel @Inject constructor(
    private val companyRepository: CompanyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyLoginUiState())
    val uiState: StateFlow<CompanyLoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            // TODO: Реализовать реальную логику аутентификации
            // Временная имитация входа
            kotlinx.coroutines.delay(1500)

            // Проверка "заглушка" - любой email и пароль "admin123"
            if (email.isNotEmpty() && password == "admin123") {
                // Получаем компанию по email владельца
                val company = companyRepository.getCompanyByOwnerEmail(email)

                if (company != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = true,
                            loggedInCompanyId = company.id,
                            successMessage = "Вход выполнен успешно"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = false,
                            error = "Компания с таким email не найдена"
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoginSuccessful = false,
                        error = "Неверный email или пароль"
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

data class CompanyLoginUiState(
    val isLoading: Boolean = false,
    val isLoginSuccessful: Boolean = false,
    val loggedInCompanyId: String? = null,
    val error: String? = null,
    val successMessage: String? = null
)