package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.CompanyEntity
import kotlinx.coroutines.flow.Flow
import java.util.*

@Dao
interface CompanyDao {

    // ========== CREATE ==========
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCompanies(companies: List<CompanyEntity>): List<Long>

    // ========== READ ==========
    @Query("SELECT * FROM companies WHERE id = :companyId LIMIT 1")
    suspend fun getCompanyById(companyId: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE id = :companyId LIMIT 1")
    fun getCompanyByIdFlow(companyId: String): Flow<CompanyEntity?>

    @Query("SELECT * FROM companies WHERE invite_code = :inviteCode LIMIT 1")
    suspend fun getCompanyByInviteCode(inviteCode: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE owner_email = :email LIMIT 1")
    suspend fun getCompanyByOwnerEmail(email: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE github_repo_name = :repoName LIMIT 1")
    suspend fun getCompanyByRepoName(repoName: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE is_active = 1 ORDER BY updated_at DESC")
    fun getAllActiveCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT * FROM companies ORDER BY name ASC")
    fun getAllCompaniesSorted(): Flow<List<CompanyEntity>>

    @Query("SELECT COUNT(*) FROM companies WHERE is_active = 1")
    fun getActiveCompanyCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM companies WHERE industry = :industry")
    suspend fun getCompanyCountByIndustry(industry: String): Int

    @Query("SELECT * FROM companies WHERE subscription_plan = :plan")
    fun getCompaniesBySubscriptionPlan(plan: String): Flow<List<CompanyEntity>>

    @Query("SELECT * FROM companies WHERE created_at >= :dateFrom AND created_at <= :dateTo")
    fun getCompaniesCreatedBetween(dateFrom: Date, dateTo: Date): Flow<List<CompanyEntity>>

    @Query("SELECT COUNT(*) FROM employees WHERE company_id = :companyId AND is_active = 1")
    suspend fun getActiveEmployeeCount(companyId: String): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE company_id = :companyId AND status NOT IN ('COMPLETED', 'CANCELLED')")
    suspend fun getActiveTaskCount(companyId: String): Int

    @Query("SELECT SUM(total_revenue) FROM companies WHERE is_active = 1")
    fun getTotalRevenue(): Flow<Double>

    // ========== UPDATE ==========
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateCompany(company: CompanyEntity): Int

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateCompanies(companies: List<CompanyEntity>): Int

    @Query("UPDATE companies SET name = :name, updated_at = :updatedAt WHERE id = :companyId")
    suspend fun updateCompanyName(companyId: String, name: String, updatedAt: Date = Date()): Int

    @Query("UPDATE companies SET github_token = :token, updated_at = :updatedAt WHERE id = :companyId")
    suspend fun updateGitHubToken(companyId: String, token: String, updatedAt: Date = Date()): Int

    @Query("UPDATE companies SET last_sync_at = :syncTime, sync_status = :status WHERE id = :companyId")
    suspend fun updateSyncStatus(companyId: String, syncTime: Date, status: String): Int

    @Query("UPDATE companies SET is_active = :isActive, updated_at = :updatedAt WHERE id = :companyId")
    suspend fun updateCompanyStatus(companyId: String, isActive: Boolean, updatedAt: Date = Date()): Int

    @Query("UPDATE companies SET total_revenue = total_revenue + :amount WHERE id = :companyId")
    suspend fun incrementRevenue(companyId: String, amount: Double): Int

    @Query("UPDATE companies SET employee_count = :count WHERE id = :companyId")
    suspend fun updateEmployeeCount(companyId: String, count: Int): Int

    // ========== DELETE ==========
    @Delete
    suspend fun deleteCompany(company: CompanyEntity): Int

    @Query("DELETE FROM companies WHERE id = :companyId")
    suspend fun deleteCompanyById(companyId: String): Int

    @Query("DELETE FROM companies WHERE is_active = 0 AND updated_at < :thresholdDate")
    suspend fun deleteInactiveCompaniesOlderThan(thresholdDate: Date): Int

    @Query("UPDATE companies SET deleted_at = :deletedAt WHERE id = :companyId")
    suspend fun softDeleteCompany(companyId: String, deletedAt: Date = Date()): Int

    // ========== SEARCH ==========
    @Query("SELECT * FROM companies WHERE name LIKE '%' || :query || '%' OR owner_name LIKE '%' || :query || '%'")
    fun searchCompanies(query: String): Flow<List<CompanyEntity>>

    @Query("""
        SELECT c.* FROM companies c
        WHERE c.is_active = 1 
        AND (c.name LIKE '%' || :query || '%' 
        OR c.industry LIKE '%' || :query || '%'
        OR c.owner_name LIKE '%' || :query || '%')
        ORDER BY 
        CASE WHEN c.name LIKE :query || '%' THEN 1
             WHEN c.owner_name LIKE :query || '%' THEN 2
             ELSE 3
        END
    """)
    fun searchCompaniesWithRanking(query: String): Flow<List<CompanyEntity>>
}