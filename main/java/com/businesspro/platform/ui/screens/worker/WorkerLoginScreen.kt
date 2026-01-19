package com.businesspro.platform.ui.screens.worker

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerLoginScreen(
    navController: NavController
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Вход для работников",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Введите ваш PIN-код для входа",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // PIN-код поле (без keyboardOptions)
            var pinCode by remember { mutableStateOf("") }
            OutlinedTextField(
                value = pinCode,
                onValueChange = {
                    if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                        pinCode = it
                    }
                },
                label = { Text("PIN-код (4 цифры)") },
                placeholder = { Text("1234") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
                // Убрали keyboardOptions - будет работать и без них
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // TODO: Проверка PIN-кода
                    if (pinCode.length == 4) {
                        navController.navigate("worker_main")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = pinCode.length == 4
            ) {
                Text("Войти")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { navController.navigateUp() }
            ) {
                Text("Назад")
            }
        }
    }
}