package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.CompanyDao
import com.businesspro.platform.core.database.entities.CompanyEntity
import com.businesspro.platform.core.networking.MultiTenantGitHubManager
import com.businesspro.platform.data.models.Company
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompanyRepository @Inject constructor(
    private val companyDao: CompanyDao,
    private val gitHubManager: MultiTenantGitHubManager
) {

    suspend fun createCompany(company: Company, githubAdminToken: String): Result<String> {
        return try {
            companyDao.insertCompany(company.toEntity())
            Result.success(company.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCompanyById(companyId: String): Flow<Company?> {
        return flow {
            val entity = companyDao.getCompanyById(companyId)
            emit(entity?.let { Company.fromEntity(it) })
        }
    }

    // Этот метод теперь исправляет ошибку в CompanyLoginViewModel
    suspend fun getCompanyByOwnerEmail(email: String): Company? {
        val entity = companyDao.getCompanyByOwnerEmail(email)
        return entity?.let { Company.fromEntity(it) }
    }

    suspend fun getCompanyByInviteCode(inviteCode: String): Company? {
        val entity = companyDao.getCompanyByInviteCode(inviteCode)
        return entity?.let { Company.fromEntity(it) }
    }

    fun getAllActiveCompanies(): Flow<List<Company>> {
        return companyDao.getActiveCompanies().map { entities ->
            entities.map { Company.fromEntity(it) }
        }
    }

    suspend fun updateCompany(company: Company): Result<Unit> {
        return try {
            companyDao.updateCompany(company.toEntity())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCompany(companyId: String): Result<Unit> {
        return try {
            companyDao.deleteCompanyById(companyId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun searchCompanies(query: String): Flow<List<Company>> {
        val searchQuery = "%$query%"
        return companyDao.searchActiveCompanies(searchQuery)
            .map { entities: List<CompanyEntity> ->
                entities.map { Company.fromEntity(it) }
            }
    }

    // Заглушка для статистики, пока не реализованы EmployeeDao и TaskDao
    suspend fun getCompanyStats(companyId: String): CompanyStats {
        return CompanyStats(
            activeEmployees = 0,
            activeTasks = 0,
            totalRevenue = 0.0
        )
    }

    data class CompanyStats(
        val activeEmployees: Int,
        val activeTasks: Int,
        val totalRevenue: Double
    )
}