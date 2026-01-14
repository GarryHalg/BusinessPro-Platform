package com.businesspro.platform.ui.screens.company

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.businesspro.platform.features.company.viewmodel.CompanyMainViewModel
import com.businesspro.platform.ui.components.buttons.PrimaryButton
import com.businesspro.platform.ui.theme.BusinessProTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyMainScreen(
    navController: NavController,
    companyId: String
) {
    val viewModel: CompanyMainViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(companyId) {
        viewModel.loadCompany(companyId)
    }

    BusinessProTheme {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = uiState.company?.name ?: "BusinessPro",
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Назад"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* TODO: Открыть настройки */ }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Настройки"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { /* TODO: Добавить новую задачу */ }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить"
                    )
                }
            }
        ) { paddingValues ->
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Приветствие
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Добро пожаловать!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Управляйте вашей компанией эффективно",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Статистика
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatCard(
                            title = "Работники",
                            value = uiState.stats.activeEmployees.toString(),
                            icon = Icons.Default.People,
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            title = "Активные задачи",
                            value = uiState.stats.activeTasks.toString(),
                            icon = Icons.Default.ListAlt,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Быстрые действия
                    Text(
                        text = "Быстрые действия",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ActionButton(
                            text = "Управление работниками",
                            icon = Icons.Default.People,
                            onClick = { /* TODO */ }
                        )

                        ActionButton(
                            text = "Создать задачу",
                            icon = Icons.Default.AddTask,
                            onClick = { /* TODO */ }
                        )

                        ActionButton(
                            text = "Аналитика",
                            icon = Icons.Default.Analytics,
                            onClick = { /* TODO */ }
                        )

                        ActionButton(
                            text = "Настройки компании",
                            icon = Icons.Default.Settings,
                            onClick = { /* TODO */ }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Кнопка синхронизации
                    PrimaryButton(
                        text = "Синхронизировать с GitHub",
                        onClick = {
                            // TODO: Вызвать синхронизацию
                            viewModel.syncWithGitHub()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.Sync
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector, // ← ПАРАМЕТР ДОБАВЛЕН
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Перейти",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CompanyMainScreenPreview() {
    BusinessProTheme {
        CompanyMainScreen(
            navController = rememberNavController(),
            companyId = "test-company-id"
        )
    }
}