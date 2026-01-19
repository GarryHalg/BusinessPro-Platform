package com.businesspro.platform.data.models

data class CompanyCardData(
    val company: Company,
    val stats: CompanyStats
)

data class CompanyStats(
    val activeEmployees: Int = 0,
    val activeTasks: Int = 0,
    val totalRevenue: Double = 0.0
)