package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.WorkSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workSession: WorkSessionEntity)

    @Update
    suspend fun update(workSession: WorkSessionEntity)

    @Delete
    suspend fun delete(workSession: WorkSessionEntity)

    @Query("SELECT * FROM work_sessions WHERE id = :id")
    suspend fun getById(id: String): WorkSessionEntity?

    // Flow методы (без suspend)
    @Query("SELECT * FROM work_sessions WHERE employee_id = :employeeId ORDER BY start_time DESC")
    fun getByEmployeeIdFlow(employeeId: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE task_id = :taskId ORDER BY start_time DESC")
    fun getByTaskIdFlow(taskId: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE company_id = :companyId ORDER BY start_time DESC")
    fun getByCompanyIdFlow(companyId: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE start_time BETWEEN :startDate AND :endDate ORDER BY start_time DESC")
    fun getByDateRangeFlow(startDate: Long, endDate: Long): Flow<List<WorkSessionEntity>>

    @Query("SELECT SUM(duration) FROM work_sessions WHERE employee_id = :employeeId AND start_time >= :date")
    suspend fun getTotalHoursByEmployeeAndDate(employeeId: String, date: Long): Double?

    // Оставляем остальные методы из вашего файла (completeSession, hasActiveSession и т.д.) без изменений
}