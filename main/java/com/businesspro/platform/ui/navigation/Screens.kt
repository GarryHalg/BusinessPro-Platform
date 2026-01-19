package com.businesspro.platform.ui.navigation

sealed class Screens(val route: String) {
    object Welcome : Screens("welcome")
    object CompanyLogin : Screens("company_login")
    object CompanyRegister : Screens("company_register")
    object WorkerLogin : Screens("worker_login")
    object WorkerMain : Screens("worker_main")

    object CompanyMain : Screens("company_main") {
        const val routeWithArgs = "company_main/{companyId}"
        fun createRoute(companyId: String) = "company_main/$companyId"
    }
}