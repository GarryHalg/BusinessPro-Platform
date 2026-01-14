package com.businesspro.platform.core.networking

sealed class ApiResponse<out T> {
    data class Success<out T>(val data: T) : ApiResponse<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResponse<Nothing>()
    object Loading : ApiResponse<Nothing>()
    object Empty : ApiResponse<Nothing>()

    fun isSuccess(): Boolean = this is Success
    fun isError(): Boolean = this is Error
    fun isLoading(): Boolean = this is Loading
    fun isEmpty(): Boolean = this is Empty

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw Exception(message)
        else -> throw Exception("Response is not success")
    }

    companion object {
        fun <T> success(data: T): ApiResponse<T> = Success(data)
        fun error(message: String, code: Int? = null): ApiResponse<Nothing> = Error(message, code)
        fun loading(): ApiResponse<Nothing> = Loading
        fun empty(): ApiResponse<Nothing> = Empty

        suspend fun <T> from(call: suspend () -> Result<T>): ApiResponse<T> {
            return try {
                val result = call()
                if (result.isSuccess) {
                    success(result.getOrNull()!!)
                } else {
                    error(result.exceptionOrNull()?.message ?: "Unknown error")
                }
            } catch (e: Exception) {
                error(e.message ?: "Network error")
            }
        }
    }
}