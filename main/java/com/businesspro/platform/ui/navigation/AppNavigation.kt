package com.businesspro.platform.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // Передаем контроллер в основной граф навигации
    BusinessProNavGraph(navController = navController)
}