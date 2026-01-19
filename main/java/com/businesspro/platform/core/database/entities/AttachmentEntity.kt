package com.businesspro.platform.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.*

@Entity(tableName = "attachments")
data class AttachmentEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "company_id")
    val companyId: String,

    @ColumnInfo(name = "task_id")
    val taskId: String,

    val url: String,
    val type: String,
    val name: String,
    val size: Long? = null,

    @ColumnInfo(name = "local_path")
    val localPath: String? = null,

    @ColumnInfo(name = "uploaded_by")
    val uploadedBy: String,

    @ColumnInfo(name = "uploaded_at")
    val uploadedAt: Date = Date(),

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = false
)