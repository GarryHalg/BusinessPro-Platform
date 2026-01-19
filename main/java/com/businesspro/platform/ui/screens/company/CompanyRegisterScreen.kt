package com.businesspro.platform.ui.screens.company

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.businesspro.platform.data.models.Company
import com.businesspro.platform.ui.components.buttons.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyRegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    var selectedIndustry by remember { mutableStateOf(Company.IndustryType.OTHER) }
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Регистрация компании") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = getIndustryName(selectedIndustry),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Сфера деятельности") },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    Company.IndustryType.values().forEach { type ->
                        DropdownMenuItem(
                            text = { Text(getIndustryName(type)) },
                            onClick = {
                                selectedIndustry = type
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(text = "Зарегистрироваться", onClick = onRegisterSuccess)
        }
    }
}

// Вспомогательная функция вне Composable (чтобы не было Unresolved reference 'displayName')
fun getIndustryName(type: Company.IndustryType): String = when(type) {
    Company.IndustryType.CONSTRUCTION -> "Строительство"
    Company.IndustryType.RETAIL -> "Торговля"
    Company.IndustryType.MANUFACTURING -> "Производство"
    Company.IndustryType.SERVICE -> "Услуги"
    Company.IndustryType.TECHNOLOGY -> "IT / Технологии"
    Company.IndustryType.OTHER -> "Другое"
}