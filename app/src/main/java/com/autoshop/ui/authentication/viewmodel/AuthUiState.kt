package com.autoshop.ui.authentication.viewmodel

import com.autoshop.model.UserProfile
import com.autoshop.repository.AuthError

data class AuthUiState(
    val session: AuthSessionState = AuthSessionState.Loading,
    val isSubmitting: Boolean = false,
    val error: AuthError? = null,
    val successMessage: AuthSuccessMessage? = null
)

enum class AuthSuccessMessage {
    PASSWORD_RESET_EMAIL_SENT,
    PROFILE_UPDATED
}

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object SignedOut : AuthSessionState
    data class Authenticated(val profile: UserProfile) : AuthSessionState
    data class Error(val error: AuthError) : AuthSessionState
}
