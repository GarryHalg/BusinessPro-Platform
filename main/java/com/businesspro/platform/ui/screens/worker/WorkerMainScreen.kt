package com.businesspro.platform.ui.screens.worker

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerMainScreen(
    onBackClick: () -> Unit // ИСПРАВЛЕНО: заменено с navController на колбэк
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Рабочая панель") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { // Используем колбэк
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Приветствие
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Добро пожаловать!",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "У вас 3 активные задачи на сегодня",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Кнопки действий
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionCard(
                    title = "Начать работу",
                    icon = Icons.Default.PlayArrow,
                    onClick = { /* TODO */ }
                )

                ActionCard(
                    title = "Мои задачи",
                    icon = Icons.Default.ListAlt,
                    onClick = { /* TODO */ }
                )

                ActionCard(
                    title = "Выйти",
                    icon = Icons.Default.ExitToApp,
                    onClick = onBackClick // Используем колбэк для выхода
                )
            }
        }
    }
}

@Composable
fun ActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = title)
            Text(title, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
