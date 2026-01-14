package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.WorkSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkSessionDao {

    // ========== CREATE ==========
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkSession(session: WorkSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkSessions(sessions: List<WorkSessionEntity>): List<Long>

    // ========== READ ==========
    @Query("SELECT * FROM work_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getWorkSessionById(sessionId: String): WorkSessionEntity?

    @Query("SELECT * FROM work_sessions WHERE id = :sessionId LIMIT 1")
    fun getWorkSessionByIdFlow(sessionId: String): Flow<WorkSessionEntity?>

    @Query("SELECT * FROM work_sessions WHERE employee_id = :employeeId ORDER BY start_time DESC")
    suspend fun getWorkSessionsByEmployee(employeeId: String): List<WorkSessionEntity>

    @Query("SELECT * FROM work_sessions WHERE employee_id = :employeeId ORDER BY start_time DESC")
    fun getWorkSessionsByEmployeeFlow(employeeId: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE task_id = :taskId ORDER BY start_time DESC")
    suspend fun getWorkSessionsByTask(taskId: String): List<WorkSessionEntity>

    @Query("SELECT * FROM work_sessions WHERE task_id = :taskId ORDER BY start_time DESC")
    fun getWorkSessionsByTaskFlow(taskId: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE employee_id = :employeeId AND status = 'IN_PROGRESS' LIMIT 1")
    suspend fun getActiveWorkSession(employeeId: String): WorkSessionEntity?

    @Query("SELECT * FROM work_sessions WHERE status = :status ORDER BY start_time DESC")
    fun getWorkSessionsByStatus(status: String): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE start_time >= :startDate AND start_time <= :endDate")
    fun getWorkSessionsByDateRange(startDate: Long, endDate: Long): Flow<List<WorkSessionEntity>>

    @Query("SELECT * FROM work_sessions WHERE employee_id = :employeeId AND start_time >= :startDate AND start_time <= :endDate")
    fun getEmployeeWorkSessionsByDateRange(employeeId: String, startDate: Long, endDate: Long): Flow<List<WorkSessionEntity>>

    @Query("SELECT COUNT(*) FROM work_sessions WHERE employee_id = :employeeId AND status = 'COMPLETED'")
    suspend fun getCompletedWorkSessionsCount(employeeId: String): Int

    @Query("SELECT SUM(duration_minutes) FROM work_sessions WHERE employee_id = :employeeId AND status = 'COMPLETED' AND start_time >= :startDate AND start_time <= :endDate")
    suspend fun getTotalWorkMinutes(employeeId: String, startDate: Long, endDate: Long): Int?

    @Query("SELECT * FROM work_sessions WHERE is_synced = 0")
    suspend fun getUnsyncedWorkSessions(): List<WorkSessionEntity>

    @Query("SELECT COUNT(*) FROM work_sessions WHERE is_synced = 0")
    suspend fun getUnsyncedWorkSessionsCount(): Int

    // ========== UPDATE ==========
    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateWorkSession(session: WorkSessionEntity): Int

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateWorkSessions(sessions: List<WorkSessionEntity>): Int

    @Query("UPDATE work_sessions SET end_time = :endTime, duration_minutes = :durationMinutes, status = :status, updated_at = :updatedAt WHERE id = :sessionId")
    suspend fun completeWorkSession(
        sessionId: String,
        endTime: Long,
        durationMinutes: Int,
        status: String,
        updatedAt: Long = System.currentTimeMillis()
    ): Int

    @Query("UPDATE work_sessions SET status = :status, updated_at = :updatedAt WHERE id = :sessionId")
    suspend fun updateWorkSessionStatus(sessionId: String, status: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("UPDATE work_sessions SET is_synced = 1 WHERE id = :sessionId")
    suspend fun markWorkSessionSynced(sessionId: String): Int

    @Query("UPDATE work_sessions SET is_synced = 1 WHERE id IN (:sessionIds)")
    suspend fun markWorkSessionsSynced(sessionIds: List<String>): Int

    @Query("UPDATE work_sessions SET kpi_score = :score, updated_at = :updatedAt WHERE id = :sessionId")
    suspend fun updateKpiScore(sessionId: String, score: Double?, updatedAt: Long = System.currentTimeMillis()): Int

    // ========== DELETE ==========
    @Delete
    suspend fun deleteWorkSession(session: WorkSessionEntity): Int

    @Query("DELETE FROM work_sessions WHERE id = :sessionId")
    suspend fun deleteWorkSessionById(sessionId: String): Int

    @Query("DELETE FROM work_sessions WHERE employee_id = :employeeId")
    suspend fun deleteWorkSessionsByEmployee(employeeId: String): Int

    @Query("DELETE FROM work_sessions WHERE task_id = :taskId")
    suspend fun deleteWorkSessionsByTask(taskId: String): Int

    @Query("DELETE FROM work_sessions WHERE is_synced = 1 AND start_time < :thresholdDate")
    suspend fun deleteSyncedWorkSessionsOlderThan(thresholdDate: Long): Int

    // ========== COMPLEX QUERIES ==========
    @Query("""
        SELECT ws.* FROM work_sessions ws
        JOIN tasks t ON ws.task_id = t.id
        WHERE t.company_id = :companyId 
        AND ws.start_time >= :startDate 
        AND ws.start_time <= :endDate
        ORDER BY ws.start_time DESC
    """)
    fun getCompanyWorkSessionsByDateRange(companyId: String, startDate: Long, endDate: Long): Flow<List<WorkSessionEntity>>

    @Query("""
        SELECT employee_id, SUM(duration_minutes) as total_minutes
        FROM work_sessions
        WHERE start_time >= :startDate AND start_time <= :endDate
        AND status = 'COMPLETED'
        GROUP BY employee_id
        ORDER BY total_minutes DESC
    """)
    suspend fun getEmployeeWorkTimeRanking(startDate: Long, endDate: Long): List<EmployeeWorkTime>

    @Query("""
        SELECT 
            strftime('%Y-%m-%d', start_time / 1000, 'unixepoch') as work_date,
            SUM(duration_minutes) as total_minutes
        FROM work_sessions
        WHERE employee_id = :employeeId
        AND start_time >= :startDate
        AND start_time <= :endDate
        AND status = 'COMPLETED'
        GROUP BY work_date
        ORDER BY work_date
    """)
    suspend fun getEmployeeDailyWorkTime(employeeId: String, startDate: Long, endDate: Long): List<DailyWorkTime>
}

data class EmployeeWorkTime(
    val employee_id: String,
    val total_minutes: Int
)

data class DailyWorkTime(
    val work_date: String,
    val total_minutes: Int
)