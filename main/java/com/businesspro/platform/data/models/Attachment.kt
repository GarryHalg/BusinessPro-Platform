package com.businesspro.platform.data.models

import java.util.*

data class Attachment(
    val id: String = UUID.randomUUID().toString(),
    val companyId: String,
    val taskId: String? = null,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    val mimeType: String,
    val type: Type,
    val description: String? = null,
    val uploadedBy: String,
    val uploadedByName: String,
    val dateCreated: Date = Date(),
    val isSynced: Boolean = false,
    val githubUrl: String? = null
) {
    enum class Type {
        IMAGE,
        DOCUMENT,
        VIDEO,
        AUDIO,
        OTHER;

        companion object {
            fun fromString(value: String): Type {
                return values().find { it.name == value } ?: OTHER
            }

            fun fromMimeType(mimeType: String): Type {
                return when {
                    mimeType.startsWith("image/") -> IMAGE
                    mimeType.startsWith("video/") -> VIDEO
                    mimeType.startsWith("audio/") -> AUDIO
                    mimeType.contains("pdf") ||
                            mimeType.contains("document") ||
                            mimeType.contains("text/") -> DOCUMENT
                    else -> OTHER
                }
            }
        }
    }

    fun getFileExtension(): String {
        return fileName.substringAfterLast(".", "")
    }

    fun isImage(): Boolean = type == Type.IMAGE
    fun isDocument(): Boolean = type == Type.DOCUMENT
    fun isVideo(): Boolean = type == Type.VIDEO
    fun isAudio(): Boolean = type == Type.AUDIO

    fun getFormattedSize(): String {
        return when {
            fileSize < 1024 -> "$fileSize B"
            fileSize < 1024 * 1024 -> "${String.format("%.1f", fileSize / 1024.0)} KB"
            else -> "${String.format("%.1f", fileSize / (1024 * 1024.0))} MB"
        }
    }
}