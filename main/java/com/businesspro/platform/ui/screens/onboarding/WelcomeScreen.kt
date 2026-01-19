package com.businesspro.platform.ui.screens.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.businesspro.platform.ui.components.buttons.PrimaryButton
import com.businesspro.platform.ui.components.buttons.SecondaryButton

@Composable
fun WelcomeScreen(
    onCompanySelected: () -> Unit,
    onWorkerSelected: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Добро пожаловать в\nBusinessPro",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Кнопка для компании
            PrimaryButton(
                text = "Я владелец компании",
                icon = Icons.Default.Business,
                onClick = onCompanySelected,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка для сотрудника
            SecondaryButton(
                text = "Я сотрудник",
                icon = Icons.Default.Work,
                onClick = onWorkerSelected,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}