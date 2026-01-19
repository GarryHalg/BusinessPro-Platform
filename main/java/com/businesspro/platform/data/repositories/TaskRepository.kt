package com.businesspro.platform.data.repository

import com.businesspro.platform.core.database.dao.TaskDao
import com.businesspro.platform.core.database.entities.toDomain
import com.businesspro.platform.core.database.entities.toEntity
import com.businesspro.platform.data.models.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    fun getAllTasks(companyId: String): Flow<List<Task>> {
        return taskDao.getAllTasks(companyId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getTasksForEmployee(companyId: String, employeeId: String): List<Task> {
        return taskDao.getTasksAssignedToEmployee(companyId, employeeId).map { it.toDomain() }
    }

    suspend fun saveTask(task: Task) {
        taskDao.insertTask(task.toEntity())
    }
}
