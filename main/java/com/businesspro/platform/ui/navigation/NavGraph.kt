package com.businesspro.platform.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

// Импорты ваших экранов. Убедитесь, что пути соответствуют структуре папок проекта.
import com.businesspro.platform.ui.screens.onboarding.WelcomeScreen
import com.businesspro.platform.ui.screens.company.CompanyLoginScreen
import com.businesspro.platform.ui.screens.company.CompanyRegisterScreen
import com.businesspro.platform.ui.screens.company.CompanyMainScreen
import com.businesspro.platform.ui.screens.worker.WorkerMainScreen

@Composable
fun BusinessProNavGraph(
    navController: NavHostController,
    startDestination: String = Screens.Welcome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Экран приветствия (Welcome)
        composable(Screens.Welcome.route) {
            WelcomeScreen(
                onCompanySelected = {
                    navController.navigate(Screens.CompanyLogin.route)
                },
                onWorkerSelected = {
                    navController.navigate(Screens.WorkerMain.route)
                }
            )
        }

        // 2. Вход для компаний (Login)
        composable(Screens.CompanyLogin.route) {
            CompanyLoginScreen(
                onLoginSuccess = { companyId: String ->
                    // Переходим на главный экран и очищаем стек до Welcome,
                    // чтобы пользователь не вернулся на логин кнопкой "Назад"
                    navController.navigate(Screens.CompanyMain.createRoute(companyId)) {
                        popUpTo(Screens.Welcome.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screens.CompanyRegister.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // 3. Регистрация компании (Register)
        composable(Screens.CompanyRegister.route) {
            CompanyRegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screens.CompanyLogin.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // 4. Главный экран компании (Company Main) с передачей ID
        composable(
            route = Screens.CompanyMain.routeWithArgs,
            arguments = listOf(
                navArgument("companyId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            CompanyMainScreen(companyId = companyId)
        }

        // 5. Главный экран сотрудника (Worker Main)
        composable(Screens.WorkerMain.route) {
            WorkerMainScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}