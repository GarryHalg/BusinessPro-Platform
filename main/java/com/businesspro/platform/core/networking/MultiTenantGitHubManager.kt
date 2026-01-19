package com.businesspro.platform.core.networking

import android.util.Log
import com.businesspro.platform.core.security.EncryptionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MultiTenantGitHubManager @Inject constructor(
    private val gitHubApiManager: GitHubApiManager,
    private val encryptionManager: EncryptionManager
) {
    private val tag = "MultiTenantGitHubManager"

    suspend fun createCompanyRepository(
        companyName: String,
        adminToken: String
    ): String = withContext(Dispatchers.IO) {
        try {
            // Генерируем уникальное имя репозитория
            val repoName = "businesspro-${
                companyName.lowercase(Locale.ROOT)
                    .replace(" ", "-")
            }-${UUID.randomUUID().toString().substring(0, 8)}"

            // Создаем репозиторий
            gitHubApiManager.createRepository(
                token = adminToken,
                name = repoName,
                description = "BusinessPro Platform repository for $companyName",
                isPrivate = true,
                autoInit = true
            )

            Log.i(tag, "Repository created: $repoName")
            return@withContext repoName
        } catch (e: Exception) {
            Log.e(tag, "Failed to create repository: ${e.message}")
            throw GitHubException("Failed to create repository: ${e.message}")
        }
    }

    suspend fun syncCompanyData(
        companyId: String,
        dataType: String,
        data: String,
        commitMessage: String = "Auto-sync from BusinessPro Platform"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Временная заглушка - в реальности нужно получать токен компании
            val companyToken = "temp_token"
            val repoName = "temp_repo"

            val fileName = "$dataType/${System.currentTimeMillis()}.json"
            val filePath = "data/$fileName"

            val success = gitHubApiManager.createOrUpdateFile(
                token = companyToken,
                repoName = repoName,
                path = filePath,
                content = data,
                message = commitMessage
            )

            Log.i(tag, "Data synced: $filePath - success: $success")
            return@withContext success
        } catch (e: Exception) {
            Log.e(tag, "Sync failed: ${e.message}")
            return@withContext false
        }
    }

    suspend fun getSyncHistory(
        companyId: String,
        dataType: String? = null,
        limit: Int = 50
    ): List<SyncHistoryItem> = withContext(Dispatchers.IO) {
        try {
            val companyToken = "temp_token"
            val repoName = "temp_repo"

            val path = if (dataType != null) "data/$dataType/" else "data/"

            val commits = gitHubApiManager.getCommits(
                token = companyToken,
                repoName = repoName,
                path = path,
                limit = limit
            )

            return@withContext commits.map { commit ->
                SyncHistoryItem(
                    commitId = commit.id,
                    message = commit.message,
                    timestamp = commit.timestamp,
                    author = commit.author
                )
            }
        } catch (e: Exception) {
            Log.e(tag, "Failed to get sync history: ${e.message}")
            return@withContext emptyList()
        }
    }

    data class SyncHistoryItem(
        val commitId: String,
        val message: String,
        val timestamp: String,
        val author: String
    )

    class GitHubException(message: String) : Exception(message)
}