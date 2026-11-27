package com.autoshop.repository

import com.autoshop.model.UserProfile

interface AuthRepository {
    suspend fun restoreSession(): AuthOperationResult<UserProfile?>

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): AuthOperationResult<UserProfile>

    suspend fun signIn(
        email: String,
        password: String
    ): AuthOperationResult<UserProfile>

    suspend fun sendPasswordResetEmail(email: String): AuthOperationResult<Unit>

    suspend fun updateProfile(profile: UserProfile): AuthOperationResult<UserProfile>

    fun signOut()
}
