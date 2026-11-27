package com.autoshop.repository

sealed interface AuthOperationResult<out T> {
    data class Success<T>(val data: T) : AuthOperationResult<T>
    data class Failure(val error: AuthError) : AuthOperationResult<Nothing>
}
