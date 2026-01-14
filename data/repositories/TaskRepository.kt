package com.businesspro.platform.data.repositories

import com.businesspro.platform.core.database.dao.TaskDao
import com.businesspro.platform.core.database.entities.AttachmentEntity
import com.businesspro.platform.core.database.entities.CustomerEntity
import com.businesspro.platform.core.database.entities.TaskEntity
import com.businesspro.platform.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {

    // Task operations
    suspend fun createTask(task: Task): Result<Task> {
        return try {
            // Generate task number if not provided
            val taskNumber = if (task.number == 0) {
                (taskDao.getMaxTaskNumber(task.companyId) ?: 0) + 1
            } else {
                task.number
            }

            val taskWithNumber = task.copy(number = taskNumber)

            // Save customer if provided
            task.customer?.let { customer ->
                taskDao.insertCustomer(customer.toEntity())
            }

            // Save task
            taskDao.insertTask(taskWithNumber.toEntity())

            // Save attachments
            task.attachments.forEach { attachment ->
                taskDao.insertAttachment(attachment.toEntity())
            }

            Result.success(taskWithNumber)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTask(task: Task): Result<Task> {
        return try {
            // Update customer
            task.customer?.let { customer ->
                taskDao.insertCustomer(customer.toEntity())
            }

            // Update task
            taskDao.updateTask(task.toEntity())

            Result.success(task)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTaskById(taskId: String): Task? {
        val taskEntity = taskDao.getTaskById(taskId) ?: return null
        val customer = taskEntity.customerId?.let {
            taskDao.getCustomerById(it)?.let { customerEntity ->
                CustomerInfo.fromEntity(customerEntity)
            }
        }
        val attachments = taskDao.getAttachmentsByTask(taskId).map {
            Attachment.fromEntity(it)
        }

        return Task.fromEntity(taskEntity, customer, attachments)
    }

    suspend fun getTaskByNumber(companyId: String, taskNumber: Int): Task? {
        val taskEntity = taskDao.getTaskByNumber(companyId, taskNumber) ?: return null
        val customer = taskEntity.customerId?.let {
            taskDao.getCustomerById(it)?.let { customerEntity ->
                CustomerInfo.fromEntity(customerEntity)
            }
        }
        val attachments = taskDao.getAttachmentsByTask(taskEntity.id).map {
            Attachment.fromEntity(it)
        }

        return Task.fromEntity(taskEntity, customer, attachments)
    }

    fun getAllTasksFlow(companyId: String): Flow<List<Task>> {
        return taskDao.getAllTasksFlow(companyId).map { entities ->
            entities.map { entity ->
                val customer = entity.customerId?.let { customerId ->
                    taskDao.getCustomerById(customerId)?.let { customerEntity ->
                        CustomerInfo.fromEntity(customerEntity)
                    }
                }
                val attachments = taskDao.getAttachmentsByTask(entity.id).map {
                    Attachment.fromEntity(it)
                }
                Task.fromEntity(entity, customer, attachments)
            }
        }
    }

    suspend fun getAllTasks(companyId: String): List<Task> {
        return taskDao.getAllTasks(companyId).map { entity ->
            val customer = entity.customerId?.let { customerId ->
                taskDao.getCustomerById(customerId)?.let { customerEntity ->
                    CustomerInfo.fromEntity(customerEntity)
                }
            }
            val attachments = taskDao.getAttachmentsByTask(entity.id).map {
                Attachment.fromEntity(it)
            }
            Task.fromEntity(entity, customer, attachments)
        }
    }

    suspend fun getTasksByStatus(companyId: String, status: Task.TaskStatus): List<Task> {
        return taskDao.getTasksByStatus(companyId, status.name).map { entity ->
            val customer = entity.customerId?.let { customerId ->
                taskDao.getCustomerById(customerId)?.let { customerEntity ->
                    CustomerInfo.fromEntity(customerEntity)
                }
            }
            val attachments = taskDao.getAttachmentsByTask(entity.id).map {
                Attachment.fromEntity(it)
            }
            Task.fromEntity(entity, customer, attachments)
        }
    }

    suspend fun getTasksAssignedToEmployee(companyId: String, employeeId: String): List<Task> {
        // Получаем все задачи компании
        val allTasks = getAllTasks(companyId)

        // Фильтруем задачи, где employeeId есть в списке assignedTo
        return allTasks.filter { task ->
            task.assignedTo.contains(employeeId)
        }
    }

    suspend fun getUnsyncedTasks(): List<Task> {
        return taskDao.getUnsyncedTasks().map { entity ->
            val customer = entity.customerId?.let { customerId ->
                taskDao.getCustomerById(customerId)?.let { customerEntity ->
                    CustomerInfo.fromEntity(customerEntity)
                }
            }
            val attachments = taskDao.getAttachmentsByTask(entity.id).map {
                Attachment.fromEntity(it)
            }
            Task.fromEntity(entity, customer, attachments)
        }
    }

    suspend fun markTaskSynced(taskId: String) {
        taskDao.markTaskSynced(taskId)
    }

    suspend fun markTaskSyncError(taskId: String, error: String) {
        taskDao.markTaskSyncError(taskId, error)
    }

    // Customer operations
    suspend fun createCustomer(customer: CustomerInfo): Result<CustomerInfo> {
        return try {
            taskDao.insertCustomer(customer.toEntity())
            Result.success(customer)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomerById(customerId: String): CustomerInfo? {
        return taskDao.getCustomerById(customerId)?.let { CustomerInfo.fromEntity(it) }
    }

    suspend fun getCustomersByCompany(companyId: String): List<CustomerInfo> {
        return taskDao.getCustomersByCompany(companyId).map { CustomerInfo.fromEntity(it) }
    }

    suspend fun getCustomerByPhone(companyId: String, phone: String): CustomerInfo? {
        return taskDao.getCustomerByPhone(companyId, phone)?.let { CustomerInfo.fromEntity(it) }
    }

    // Attachment operations
    suspend fun createAttachment(attachment: Attachment): Result<Attachment> {
        return try {
            taskDao.insertAttachment(attachment.toEntity())
            Result.success(attachment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAttachmentById(attachmentId: String): Attachment? {
        return taskDao.getAttachmentById(attachmentId)?.let { Attachment.fromEntity(it) }
    }

    suspend fun getAttachmentsByTask(taskId: String): List<Attachment> {
        return taskDao.getAttachmentsByTask(taskId).map { Attachment.fromEntity(it) }
    }

    suspend fun getUnsyncedAttachments(): List<Attachment> {
        return taskDao.getUnsyncedAttachments().map { Attachment.fromEntity(it) }
    }

    suspend fun markAttachmentSynced(attachmentId: String) {
        taskDao.markAttachmentSynced(attachmentId)
    }

    // Helper methods
    suspend fun addTaskEvent(taskId: String, event: TaskEvent): Result<Task> {
        return try {
            val task = getTaskById(taskId) ?: return Result.failure(Exception("Задача не найдена"))
            val updatedHistory = task.history + event
            val updatedTask = task.copy(history = updatedHistory)

            updateTask(updatedTask)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changeTaskStatus(taskId: String, newStatus: Task.TaskStatus, userId: String, userName: String): Result<Task> {
        return try {
            val task = getTaskById(taskId) ?: return Result.failure(Exception("Задача не найдена"))

            val event = TaskEvent(
                type = TaskEvent.EventType.STATUS_CHANGED,
                userId = userId,
                userName = userName,
                oldStatus = task.status,
                newStatus = newStatus,
                details = "Статус изменен с ${task.status.displayName} на ${newStatus.displayName}"
            )

            val updatedTask = when (newStatus) {
                Task.TaskStatus.IN_PROGRESS -> task.copy(
                    status = newStatus,
                    startedAt = Date(),
                    history = task.history + event
                )
                Task.TaskStatus.COMPLETED -> task.copy(
                    status = newStatus,
                    completedAt = Date(),
                    history = task.history + event
                )
                Task.TaskStatus.VERIFIED -> task.copy(
                    status = newStatus,
                    verifiedAt = Date(),
                    history = task.history + event
                )
                else -> task.copy(
                    status = newStatus,
                    history = task.history + event
                )
            }

            updateTask(updatedTask)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Оптимизированный метод для получения задач сотрудника (если нужно)
    suspend fun getTasksAssignedToEmployeeOptimized(companyId: String, employeeId: String): List<Task> {
        // Получаем только нужные задачи
        val taskEntities = taskDao.getTasksForEmployeeFilter(companyId)

        // Фильтруем и преобразуем
        return taskEntities
            .filter { taskEntity ->
                taskEntity.assignedTo.contains(employeeId)
            }
            .map { taskEntity ->
                val customer = taskEntity.customerId?.let { customerId ->
                    taskDao.getCustomerById(customerId)?.let { customerEntity ->
                        CustomerInfo.fromEntity(customerEntity)
                    }
                }
                val attachments = taskDao.getAttachmentsByTask(taskEntity.id).map {
                    Attachment.fromEntity(it)
                }
                Task.fromEntity(taskEntity, customer, attachments)
            }
    }
}