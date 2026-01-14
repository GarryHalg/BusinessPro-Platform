package com.businesspro.platform.core.database.dao

import androidx.room.*
import com.businesspro.platform.core.database.entities.AttachmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attachment: AttachmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attachments: List<AttachmentEntity>)

    @Update
    suspend fun update(attachment: AttachmentEntity)

    @Delete
    suspend fun delete(attachment: AttachmentEntity)

    @Query("DELETE FROM attachments WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM attachments WHERE task_id = :taskId")
    suspend fun deleteByTaskId(taskId: String)

    @Query("SELECT * FROM attachments WHERE id = :id")
    suspend fun getById(id: String): AttachmentEntity?

    @Query("SELECT * FROM attachments WHERE task_id = :taskId")
    fun getByTaskId(taskId: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE company_id = :companyId")
    fun getByCompanyId(companyId: String): Flow<List<AttachmentEntity>>

    @Query("SELECT * FROM attachments WHERE task_id = :taskId AND type = :type")
    fun getByTaskIdAndType(taskId: String, type: String): Flow<List<AttachmentEntity>>

    @Query("SELECT COUNT(*) FROM attachments WHERE task_id = :taskId")
    suspend fun getCountByTaskId(taskId: String): Int

    @Query("SELECT * FROM attachments WHERE date_created >= :startDate AND date_created <= :endDate")
    fun getByDateRange(startDate: Long, endDate: Long): Flow<List<AttachmentEntity>>
}