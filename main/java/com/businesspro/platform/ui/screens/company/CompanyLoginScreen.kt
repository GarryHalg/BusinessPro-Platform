package com.businesspro.platform.ui.screens.company

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.businesspro.platform.features.company.viewmodel.CompanyLoginViewModel
import com.businesspro.platform.ui.components.buttons.PrimaryButton
import com.businesspro.platform.ui.components.buttons.SecondaryButton

@Composable
fun CompanyLoginScreen(
    onLoginSuccess: (String) -> Unit, // Параметр 1
    onRegisterClick: () -> Unit,    // Параметр 2
    onBackClick: () -> Unit,        // Параметр 3
    viewModel: CompanyLoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Логика перехода при успехе
    LaunchedEffect(uiState.isLoginSuccessful) {
        if (uiState.isLoginSuccessful) {
            uiState.loggedInCompanyId?.let { onLoginSuccess(it) }
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Вход для компаний", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Пароль") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Войти",
                onClick = { viewModel.login(email, password) },
                modifier = Modifier.fillMaxWidth(),
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))

            SecondaryButton(
                text = "Регистрация",
                onClick = onRegisterClick
            )

            TextButton(onClick = onBackClick) {
                Text("Назад")
            }
        }
    }
}