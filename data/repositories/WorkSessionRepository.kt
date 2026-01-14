package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.WorkSessionDao
import com.businesspro.platform.core.database.dao.EmployeeDao
import com.businesspro.platform.data.models.WorkSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkSessionRepository @Inject constructor(
    private val workSessionDao: WorkSessionDao,
    //private val employeeDao: EmployeeDao
) {

    suspend fun createWorkSession(workSession: WorkSession) {
        workSessionDao.insert(workSession.toEntity())
    }

    suspend fun updateWorkSession(workSession: WorkSession) {
        workSessionDao.update(workSession.toEntity())
    }

    suspend fun deleteWorkSession(workSession: WorkSession) {
        workSessionDao.delete(workSession.toEntity())
    }

    suspend fun getWorkSessionById(id: String): WorkSession? {
        return workSessionDao.getById(id)?.toModel()
    }

    fun getWorkSessionsByEmployeeId(employeeId: String): Flow<List<WorkSession>> {
        return workSessionDao.getByEmployeeId(employeeId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getWorkSessionsByTaskId(taskId: String): Flow<List<WorkSession>> {
        return workSessionDao.getByTaskId(taskId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getWorkSessionsByCompanyId(companyId: String): Flow<List<WorkSession>> {
        return workSessionDao.getByCompanyId(companyId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getWorkSessionsByDateRange(startDate: Date, endDate: Date): Flow<List<WorkSession>> {
        return workSessionDao.getByDateRange(startDate.time, endDate.time).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun getTotalHoursByEmployeeAndDate(
        employeeId: String,
        date: Date
    ): Double {
        return workSessionDao.getTotalHoursByEmployeeAndDate(employeeId, date.time) ?: 0.0
    }

    // Mapper функции
    private fun WorkSession.toEntity(): com.businesspro.platform.core.database.entities.WorkSessionEntity {
        return com.businesspro.platform.core.database.entities.WorkSessionEntity(
            id = id,
            companyId = companyId,
            employeeId = employeeId,
            taskId = taskId,
            startTime = startTime.time,
            endTime = endTime?.time,
            duration = duration,
            location = location,
            description = description,
            status = status.name,
            createdAt = createdAt.time,
            updatedAt = updatedAt.time
        )
    }

    private fun com.businesspro.platform.core.database.entities.WorkSessionEntity.toModel(): WorkSession {
        return WorkSession(
            id = id,
            companyId = companyId,
            employeeId = employeeId,
            taskId = taskId,
            startTime = Date(startTime),
            endTime = endTime?.let { Date(it) },
            duration = duration,
            location = location,
            description = description,
            status = WorkSession.Status.fromString(status),
            createdAt = Date(createdAt),
            updatedAt = Date(updatedAt)
        )
    }
}