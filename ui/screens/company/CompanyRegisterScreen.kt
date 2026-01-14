package com.businesspro.platform.ui.screens.company

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.businesspro.platform.data.models.Company
import com.businesspro.platform.features.company.viewmodel.CompanyViewModel
import com.businesspro.platform.ui.components.buttons.PrimaryButton
import com.businesspro.platform.ui.components.buttons.SecondaryButton
import com.businesspro.platform.ui.components.dialogs.LoadingDialog
import com.businesspro.platform.ui.theme.BusinessProTheme
import com.businesspro.platform.utils.ValidationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyRegisterScreen(
    navController: NavController
) {
    val viewModel: CompanyViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Используем remember для сохранения состояния между рекомпозициями
    var inviteCode by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }
    var selectedIndustry by remember { mutableStateOf(Company.IndustryType.OTHER) }
    var isIndustryDropdownExpanded by remember { mutableStateOf(false) }

    // Ошибки валидации
    var inviteCodeError by remember { mutableStateOf<String?>(null) }
    var companyNameError by remember { mutableStateOf<String?>(null) }
    var ownerNameError by remember { mutableStateOf<String?>(null) }
    var ownerEmailError by remember { mutableStateOf<String?>(null) }
    var ownerPhoneError by remember { mutableStateOf<String?>(null) }

    // Обработка успешного создания компании
    LaunchedEffect(uiState.createdCompanyId) {
        uiState.createdCompanyId?.let { companyId ->
            navController.navigate("company_main/$companyId") {
                popUpTo("company_register") { inclusive = true }
            }
        }
    }

    // Очистка ошибки при изменении полей
    LaunchedEffect(inviteCode) {
        if (inviteCode.isNotEmpty()) {
            inviteCodeError = null
            viewModel.clearError()
        }
    }

    LaunchedEffect(companyName) {
        if (companyName.isNotEmpty()) {
            companyNameError = null
        }
    }

    BusinessProTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (uiState.isLoading) {
                LoadingDialog(
                    message = "Регистрация компании..."
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Заголовок
                    Text(
                        text = "Регистрация компании",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Заполните данные для регистрации вашей компании в системе",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Поле инвайт-кода
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = {
                            inviteCode = it
                            inviteCodeError = null
                            viewModel.clearError()
                        },
                        label = { Text("Инвайт-код *") },
                        placeholder = { Text("BP-XXXX-XXXX") },
                        isError = inviteCodeError != null || uiState.error != null,
                        supportingText = {
                            if (inviteCodeError != null) {
                                Text(text = inviteCodeError!!, color = MaterialTheme.colorScheme.error)
                            } else if (uiState.error != null && uiState.isInviteValid == false) {
                                Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text("Введите инвайт-код, полученный от администратора")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        )
                    )

                    // Статус проверки инвайт-кода
                    uiState.isInviteValid?.let { isValid ->
                        if (isValid) {
                            Text(
                                text = "✓ Инвайт-код проверен и действителен",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    // Кнопка проверки инвайт-кода
                    PrimaryButton(
                        text = "Проверить код",
                        onClick = {
                            if (inviteCode.isBlank()) {
                                inviteCodeError = "Введите инвайт-код"
                            } else {
                                viewModel.validateInviteCode(inviteCode)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isLoading && uiState.isInviteValid != true
                    )

                    // Название компании
                    OutlinedTextField(
                        value = companyName,
                        onValueChange = {
                            companyName = it
                            companyNameError = null
                        },
                        label = { Text("Название компании *") },
                        placeholder = { Text("ООО \"Рога и копыта\"") },
                        isError = companyNameError != null,
                        supportingText = {
                            if (companyNameError != null) {
                                Text(text = companyNameError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        )
                    )

                    // Отрасль (выпадающий список)
                    ExposedDropdownMenuBox(
                        expanded = isIndustryDropdownExpanded,
                        onExpandedChange = { isIndustryDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedIndustry.displayName,
                            onValueChange = {},
                            label = { Text("Отрасль *") },
                            readOnly = true,
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = isIndustryDropdownExpanded
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = isIndustryDropdownExpanded,
                            onDismissRequest = { isIndustryDropdownExpanded = false }
                        ) {
                            Company.IndustryType.values().forEach { industry ->
                                DropdownMenuItem(
                                    text = { Text(industry.displayName) },
                                    onClick = {
                                        selectedIndustry = industry
                                        isIndustryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // ФИО руководителя
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = {
                            ownerName = it
                            ownerNameError = null
                        },
                        label = { Text("ФИО руководителя *") },
                        placeholder = { Text("Иванов Иван Иванович") },
                        isError = ownerNameError != null,
                        supportingText = {
                            if (ownerNameError != null) {
                                Text(text = ownerNameError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        )
                    )

                    // Email
                    OutlinedTextField(
                        value = ownerEmail,
                        onValueChange = {
                            ownerEmail = it
                            ownerEmailError = null
                        },
                        label = { Text("Email *") },
                        placeholder = { Text("ivanov@example.com") },
                        isError = ownerEmailError != null,
                        supportingText = {
                            if (ownerEmailError != null) {
                                Text(text = ownerEmailError!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text("На этот email будут приходить уведомления")
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    // Телефон
                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = {
                            ownerPhone = it
                            ownerPhoneError = null
                        },
                        label = { Text("Телефон *") },
                        placeholder = { Text("+79991234567") },
                        isError = ownerPhoneError != null,
                        supportingText = {
                            if (ownerPhoneError != null) {
                                Text(text = ownerPhoneError!!, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        )
                    )

                    // Общая ошибка (из ViewModel)
                    uiState.error?.let { error ->
                        if (uiState.isInviteValid != false) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    // Сообщение об успехе
                    uiState.successMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Кнопки действий
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrimaryButton(
                            text = "Зарегистрировать компанию",
                            onClick = {
                                if (validateInputs(
                                        inviteCode,
                                        companyName,
                                        ownerName,
                                        ownerEmail,
                                        ownerPhone
                                    ) && uiState.isInviteValid == true) {
                                    viewModel.createCompany(
                                        inviteCode = inviteCode,
                                        name = companyName,
                                        industry = selectedIndustry,
                                        ownerName = ownerName,
                                        ownerEmail = ownerEmail,
                                        ownerPhone = ownerPhone
                                    )
                                } else {
                                    // Показать ошибки валидации
                                    validateInputsWithErrors(
                                        inviteCode,
                                        companyName,
                                        ownerName,
                                        ownerEmail,
                                        ownerPhone,
                                        onInviteError = { inviteCodeError = it },
                                        onCompanyNameError = { companyNameError = it },
                                        onOwnerNameError = { ownerNameError = it },
                                        onOwnerEmailError = { ownerEmailError = it },
                                        onOwnerPhoneError = { ownerPhoneError = it }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading && uiState.isInviteValid == true
                        )

                        SecondaryButton(
                            text = "Назад",
                            onClick = {
                                navController.popBackStack()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !uiState.isLoading
                        )
                    }
                }
            }
        }
    }
}

// Функция валидации полей
private fun validateInputs(
    inviteCode: String,
    companyName: String,
    ownerName: String,
    ownerEmail: String,
    ownerPhone: String
): Boolean {
    var isValid = true

    if (inviteCode.isBlank()) {
        isValid = false
    }

    if (companyName.isBlank()) {
        isValid = false
    }

    if (ownerName.isBlank()) {
        isValid = false
    }

    if (ownerEmail.isBlank() || !ValidationUtils.validateEmail(ownerEmail)) {
        isValid = false
    }

    if (ownerPhone.isBlank() || !ValidationUtils.validatePhone(ownerPhone)) {
        isValid = false
    }

    return isValid
}

// Функция валидации с выводом ошибок
private fun validateInputsWithErrors(
    inviteCode: String,
    companyName: String,
    ownerName: String,
    ownerEmail: String,
    ownerPhone: String,
    onInviteError: (String) -> Unit,
    onCompanyNameError: (String) -> Unit,
    onOwnerNameError: (String) -> Unit,
    onOwnerEmailError: (String) -> Unit,
    onOwnerPhoneError: (String) -> Unit
) {
    if (inviteCode.isBlank()) {
        onInviteError("Введите инвайт-код")
    }

    if (companyName.isBlank()) {
        onCompanyNameError("Введите название компании")
    }

    if (ownerName.isBlank()) {
        onOwnerNameError("Введите ФИО руководителя")
    }

    if (ownerEmail.isBlank()) {
        onOwnerEmailError("Введите email")
    } else if (!ValidationUtils.validateEmail(ownerEmail)) {
        onOwnerEmailError("Некорректный формат email")
    }

    if (ownerPhone.isBlank()) {
        onOwnerPhoneError("Введите телефон")
    } else if (!ValidationUtils.validatePhone(ownerPhone)) {
        onOwnerPhoneError("Некорректный формат телефона")
    }
}

// Предпросмотр экрана
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Preview(showBackground = true)
@Composable
fun CompanyRegisterScreenPreview() {
    BusinessProTheme {
        CompanyRegisterScreen(
            navController = rememberNavController()
        )
    }
}