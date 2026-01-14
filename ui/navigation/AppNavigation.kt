package com.businesspro.platform.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.businesspro.platform.ui.screens.company.CompanyLoginScreen
import com.businesspro.platform.ui.screens.company.CompanyMainScreen
import com.businesspro.platform.ui.screens.company.CompanyRegisterScreen
import com.businesspro.platform.ui.screens.onboarding.WelcomeScreen
import com.businesspro.platform.ui.screens.worker.WorkerLoginScreen
import com.businesspro.platform.ui.screens.worker.WorkerMainScreen

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screens.Welcome.route
    ) {
        composable(Screens.Welcome.route) {
            WelcomeScreen(navController = navController)
        }

        composable(Screens.CompanyRegister.route) {
            CompanyRegisterScreen(navController = navController)
        }

        composable(Screens.CompanyLogin.route) {
            CompanyLoginScreen(navController = navController)
        }

        composable(
            route = Screens.CompanyMain.routeWithArgs,
            arguments = Screens.CompanyMain.navArguments
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            CompanyMainScreen(
                navController = navController,
                companyId = companyId
            )
        }

        composable(Screens.WorkerLogin.route) {
            WorkerLoginScreen(navController = navController)
        }

        composable(Screens.WorkerMain.route) {
            WorkerMainScreen(navController = navController)
        }
    }
}

sealed class Screens(val route: String) {
    object Welcome : Screens("welcome")
    object CompanyRegister : Screens("company_register")
    object CompanyLogin : Screens("company_login")
    object CompanyMain : Screens("company_main/{companyId}") {
        val routeWithArgs = "company_main/{companyId}"
        val navArguments = listOf(
            navArgument("companyId") { type = NavType.StringType }
        )

        fun createRoute(companyId: String) = "company_main/$companyId"
    }
    object WorkerLogin : Screens("worker_login")
    object WorkerMain : Screens("worker_main")
}