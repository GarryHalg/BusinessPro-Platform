package com.businesspro.platform.ui.screens.company

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyMainScreen(
    companyId: String // ИСПРАВЛЕНО: Теперь этот параметр точно есть
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Панель управления") },
                actions = {
                    IconButton(onClick = { /* TODO: Профиль */ }) {
                        Icon(Icons.Default.Business, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Создать задачу */ }) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Компания ID:",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = companyId, // Используем переданный ID
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Здесь будет список задач и сотрудников вашей компании.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}