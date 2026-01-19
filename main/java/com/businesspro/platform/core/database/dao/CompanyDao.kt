package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.CompanyEntity
import kotlinx.coroutines.flow.Flow
import java.util.*

@Dao
interface CompanyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(company: CompanyEntity): Long

    @Query("SELECT * FROM companies WHERE id = :companyId LIMIT 1")
    suspend fun getCompanyById(companyId: String): CompanyEntity?

    // Добавлен метод для ViewModel
    @Query("SELECT * FROM companies WHERE owner_email = :email LIMIT 1")
    suspend fun getCompanyByOwnerEmail(email: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE invite_code = :inviteCode LIMIT 1")
    suspend fun getCompanyByInviteCode(inviteCode: String): CompanyEntity?

    @Query("SELECT * FROM companies WHERE is_active = 1")
    fun getActiveCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT * FROM companies WHERE subscription_plan = :plan")
    fun getCompaniesByPlan(plan: String): Flow<List<CompanyEntity>>

    @Query("SELECT SUM(total_revenue) FROM companies WHERE is_active = 1")
    fun getTotalRevenue(): Flow<Double?>

    @Query("SELECT * FROM companies ORDER BY created_at DESC")
    fun getAllCompanies(): Flow<List<CompanyEntity>>

    @Update
    suspend fun updateCompany(company: CompanyEntity): Int

    @Query("DELETE FROM companies WHERE id = :companyId")
    suspend fun deleteCompanyById(companyId: String): Int

    // Исправлено название для соответствия репозиторию
    @Query("""
        SELECT * FROM companies 
        WHERE (name LIKE :searchQuery OR owner_name LIKE :searchQuery OR industry LIKE :searchQuery)
        AND is_active = 1 AND deleted_at IS NULL
    """)
    fun searchActiveCompanies(searchQuery: String): Flow<List<CompanyEntity>>
}