package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.CompanyDao
import com.businesspro.platform.core.networking.MultiTenantGitHubManager
import com.businesspro.platform.data.models.Company
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepository @Inject constructor(
    private val companyDao: CompanyDao,
    private val gitHubManager: MultiTenantGitHubManager
) {

    suspend fun createCompany(company: Company, githubAdminToken: String): Result<String> {
        return try {
            // 1. Создаем репозиторий на GitHub
            val repoName = gitHubManager.createCompanyRepository(
                companyName = company.name,
                adminToken = githubAdminToken
            )

            // 2. Обновляем компанию с GitHub данными
            val updatedCompany = company.copy(
                githubRepoName = repoName,
                githubToken = "temp_token_placeholder" // В реальности нужно создавать токен
            )

            // 3. Сохраняем в базу данных
            companyDao.insertCompany(updatedCompany.toEntity())

            // 4. Синхронизируем начальные данные
            gitHubManager.syncCompanyData(
                companyId = company.id,
                dataType = "company",
                data = "{\"id\": \"${company.id}\", \"name\": \"${company.name}\"}",
                commitMessage = "Initial company setup"
            )

            Result.success(company.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCompanyById(companyId: String): Flow<Company?> {
        return companyDao.getCompanyByIdFlow(companyId)
            .map { entity -> entity?.let { Company.fromEntity(it) } }
    }

    suspend fun getCompanyByInviteCode(inviteCode: String): Company? {
        val entity = companyDao.getCompanyByInviteCode(inviteCode)
        return entity?.let { Company.fromEntity(it) }
    }

    suspend fun getCompanyByOwnerEmail(email: String): Company? {
        val entity = companyDao.getCompanyByOwnerEmail(email)
        return entity?.let { Company.fromEntity(it) }
    }

    fun getAllActiveCompanies(): Flow<List<Company>> {
        return companyDao.getAllActiveCompanies()
            .map { entities -> entities.map { Company.fromEntity(it) } }
    }

    suspend fun updateCompany(company: Company): Result<Unit> {
        return try {
            companyDao.updateCompany(company.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCompany(companyId: String, softDelete: Boolean = true): Result<Unit> {
        return try {
            if (softDelete) {
                companyDao.softDeleteCompany(companyId, java.util.Date())
            } else {
                companyDao.deleteCompanyById(companyId)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun searchCompanies(query: String): Flow<List<Company>> {
        return companyDao.searchCompaniesWithRanking(query)
            .map { entities -> entities.map { Company.fromEntity(it) } }
    }

    suspend fun getCompanyStats(companyId: String): CompanyStats {
        return try {
            val activeEmployees = companyDao.getActiveEmployeeCount(companyId)
            val activeTasks = companyDao.getActiveTaskCount(companyId)

            CompanyStats(
                activeEmployees = activeEmployees,
                activeTasks = activeTasks,
                totalRevenue = 0.0
            )
        } catch (e: Exception) {
            CompanyStats(0, 0, 0.0)
        }
    }

    data class CompanyStats(
        val activeEmployees: Int,
        val activeTasks: Int,
        val totalRevenue: Double
    )
}