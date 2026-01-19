package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskById(taskId: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE company_id = :companyId ORDER BY created_at DESC")
    fun getAllTasks(companyId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE company_id = :companyId AND assigned_to LIKE :employeeIdPattern")
    suspend fun getTasksAssignedToEmployee(companyId: String, employeeIdPattern: String): List<TaskEntity>

    // --- Методы для статистики и CompanyRepository ---

    // ИСПРАВЛЕНО: Имя метода теперь совпадает с вызовом в репозитории
    @Query("SELECT COUNT(*) FROM tasks WHERE company_id = :companyId AND status != 'COMPLETED'")
    suspend fun getActiveTaskCount(companyId: String): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE company_id = :companyId AND status = 'COMPLETED'")
    suspend fun getCompletedTaskCountByCompanyId(companyId: String): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE company_id = :companyId AND deadline < :now AND status != 'COMPLETED'")
    suspend fun getOverdueCountByCompanyId(companyId: String, now: Long): Int

    // --- Аналитика для сотрудников ---

    @Query("SELECT COUNT(*) FROM tasks WHERE assigned_to LIKE :empPattern")
    suspend fun getCountByEmployeeId(empPattern: String): Int

    @Query("SELECT COUNT(*) FROM tasks WHERE assigned_to LIKE :empPattern AND status = 'COMPLETED'")
    suspend fun getCompletedCountByEmployeeId(empPattern: String): Int

    // ИСПРАВЛЕНО: AVG может вернуть null, если нет завершенных задач. Используем Double?
    @Query("SELECT AVG(deadline - created_at) FROM tasks WHERE company_id = :companyId AND status = 'COMPLETED'")
    suspend fun getAverageCompletionTimeByCompanyId(companyId: String): Double?

    @Query("SELECT AVG(deadline - created_at) FROM tasks WHERE assigned_to LIKE :empPattern AND status = 'COMPLETED'")
    suspend fun getAverageCompletionTimeByEmployeeId(empPattern: String): Double?

    // --- Дополнительные полезные методы ---

    @Query("DELETE FROM tasks WHERE company_id = :companyId")
    suspend fun deleteAllTasks(companyId: String)

    @Query("UPDATE tasks SET status = :newStatus WHERE id = :taskId")
    suspend fun updateTaskStatus(taskId: String, newStatus: String)
}
