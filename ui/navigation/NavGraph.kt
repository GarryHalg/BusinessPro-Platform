// ui/navigation/NavGraph.kt
@Composable
fun BusinessProNavGraph(
    navController: NavHostController,
    startDestination: String = Screens.Welcome.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding flow
        composable(Screens.Welcome.route) {
            WelcomeScreen(
                onCompanySelected = {
                    navController.navigate(Screens.CompanyLogin.route)
                },
                onWorkerSelected = {
                    navController.navigate(Screens.WorkerLogin.route)
                }
            )
        }

        // Company flow
        composable(Screens.CompanyLogin.route) {
            CompanyLoginScreen(
                onLoginSuccess = { companyId ->
                    navController.navigate("${Screens.CompanyMain.route}/$companyId")
                },
                onRegisterClick = {
                    navController.navigate(Screens.CompanyRegister.route)
                }
            )
        }

        composable(
            route = Screens.CompanyMain.routeWithArgs,
            arguments = listOf(navArgument("companyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val companyId = backStackEntry.arguments?.getString("companyId") ?: ""
            CompanyMainScreen(companyId = companyId)
        }

        // ... остальные экраны
    }
}

// Определение экранов
sealed class Screens(val route: String) {
    object Welcome : Screens("welcome")
    object CompanyLogin : Screens("company_login")
    object CompanyRegister : Screens("company_register")
    object CompanyMain : Screens("company_main") {
        const val routeWithArgs = "company_main/{companyId}"
        fun createRoute(companyId: String) = "company_main/$companyId"
    }
    // ... остальные экраны
}