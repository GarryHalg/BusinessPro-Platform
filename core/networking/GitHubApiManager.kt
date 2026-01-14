package com.businesspro.platform.core.networking

import retrofit2.Retrofit
import retrofit2.http.*
import javax.inject.Inject
import javax.inject.Singleton

interface GitHubApiService {
    @POST("user/repos")
    suspend fun createRepository(
        @Header("Authorization") token: String,
        @Body request: CreateRepositoryRequest
    ): RepositoryResponse

    @POST("authorizations")
    suspend fun createPersonalAccessToken(
        @Header("Authorization") token: String,
        @Body request: CreateTokenRequest
    ): TokenResponse

    @PUT("repos/{owner}/{repo}/contents/{path}")
    suspend fun createOrUpdateFile(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body request: CreateFileRequest
    ): FileResponse

    @GET("repos/{owner}/{repo}/commits")
    suspend fun getCommits(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("path") path: String? = null,
        @Query("per_page") perPage: Int = 30
    ): List<CommitResponse>
}

data class CreateRepositoryRequest(
    val name: String,
    val description: String? = null,
    val `private`: Boolean = true,
    val auto_init: Boolean = true
)

data class RepositoryResponse(
    val id: Int,
    val name: String,
    val full_name: String,
    val html_url: String,
    val private: Boolean
)

data class CreateTokenRequest(
    val scopes: List<String>,
    val note: String
)

data class TokenResponse(
    val id: Int,
    val token: String,
    val note: String
)

data class CreateFileRequest(
    val message: String,
    val content: String,
    val branch: String = "main"
)

data class FileResponse(
    val content: Content
) {
    data class Content(
        val name: String,
        val path: String,
        val sha: String,
        val download_url: String
    )
}

data class CommitResponse(
    val sha: String,
    val commit: Commit
) {
    data class Commit(
        val message: String,
        val author: Author
    ) {
        data class Author(
            val name: String,
            val date: String
        )
    }
}

@Singleton
class GitHubApiManager @Inject constructor(
    private val retrofit: Retrofit
) {
    private val service by lazy { retrofit.create(GitHubApiService::class.java) }

    suspend fun createRepository(
        token: String,
        name: String,
        description: String = "",
        isPrivate: Boolean = true,
        autoInit: Boolean = true
    ): String {
        val request = CreateRepositoryRequest(
            name = name,
            description = description,
            `private` = isPrivate,
            auto_init = autoInit
        )

        val response = service.createRepository("token $token", request)
        return response.name
    }

    suspend fun createPersonalAccessToken(
        adminToken: String,
        tokenName: String,
        scopes: List<String>
    ): String {
        val request = CreateTokenRequest(
            scopes = scopes,
            note = tokenName
        )

        val response = service.createPersonalAccessToken("token $adminToken", request)
        return response.token
    }

    suspend fun createOrUpdateFile(
        token: String,
        repoName: String,
        path: String,
        content: String,
        message: String
    ): Boolean {
        try {
            val encodedContent = android.util.Base64.encodeToString(
                content.toByteArray(),
                android.util.Base64.DEFAULT
            ).trim()

            val request = CreateFileRequest(
                message = message,
                content = encodedContent
            )

            // Разделяем repoName на owner и repo
            val parts = repoName.split("/")
            val owner = parts.getOrElse(0) { "user" }
            val repo = parts.getOrElse(1) { repoName }

            service.createOrUpdateFile(
                token = "token $token",
                owner = owner,
                repo = repo,
                path = path,
                request = request
            )

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    suspend fun getCommits(
        token: String,
        repoName: String,
        path: String? = null,
        limit: Int = 30
    ): List<CommitInfo> {
        val parts = repoName.split("/")
        val owner = parts.getOrElse(0) { "user" }
        val repo = parts.getOrElse(1) { repoName }

        val response = service.getCommits(
            token = "token $token",
            owner = owner,
            repo = repo,
            path = path,
            perPage = limit
        )

        return response.map {
            CommitInfo(
                id = it.sha,
                message = it.commit.message,
                timestamp = it.commit.author.date,
                author = it.commit.author.name
            )
        }
    }

    data class CommitInfo(
        val id: String,
        val message: String,
        val timestamp: String,
        val author: String
    )
}