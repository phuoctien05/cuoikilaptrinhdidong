package com.autoshop.ui.authentication.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoshop.model.UserProfile
import com.autoshop.model.Address
import com.autoshop.repository.AuthError
import com.autoshop.repository.AuthOperationResult
import com.autoshop.repository.AuthRepository
import com.autoshop.repository.isValidPhoneNumber
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    fun restoreSession() {
        _uiState.update {
            it.copy(session = AuthSessionState.Loading, isSubmitting = true, error = null)
        }
        viewModelScope.launch {
            when (val result = authRepository.restoreSession()) {
                is AuthOperationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            session = result.data.toSessionState(),
                            isSubmitting = false,
                            error = null
                        )
                    }
                }
                is AuthOperationResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            session = AuthSessionState.Error(result.error),
                            isSubmitting = false,
                            error = result.error
                        )
                    }
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        val normalizedEmail = email.trim()
        val validationError = when {
            !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() ->
                AuthError.INVALID_EMAIL
            password.isBlank() -> AuthError.PASSWORD_REQUIRED
            else -> null
        }
        if (validationError != null) {
            setError(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, error = null, successMessage = null)
            }
            when (val result = authRepository.signIn(normalizedEmail, password)) {
                is AuthOperationResult.Success -> setAuthenticated(result.data)
                is AuthOperationResult.Failure -> setError(result.error)
            }
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ) {
        val normalizedEmail = email.trim()
        val validationError = when {
            fullName.isBlank() -> AuthError.NAME_REQUIRED
            !Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() ->
                AuthError.INVALID_EMAIL
            phone.isBlank() -> AuthError.PHONE_REQUIRED
            !isValidPhoneNumber(phone) ->
                AuthError.INVALID_PHONE
            password.length < MIN_PASSWORD_LENGTH -> AuthError.WEAK_PASSWORD
            password != confirmPassword -> AuthError.PASSWORDS_DO_NOT_MATCH
            else -> null
        }
        if (validationError != null) {
            setError(validationError)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, error = null, successMessage = null)
            }
            when (
                val result = authRepository.register(
                    fullName = fullName.trim(),
                    email = normalizedEmail,
                    phone = phone.trim(),
                    password = password
                )
            ) {
                is AuthOperationResult.Success -> setAuthenticated(result.data)
                is AuthOperationResult.Failure -> setError(result.error)
            }
        }
    }

    fun sendPasswordResetEmail(email: String) {
        val normalizedEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
            setError(AuthError.INVALID_EMAIL)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, error = null, successMessage = null)
            }
            when (val result = authRepository.sendPasswordResetEmail(normalizedEmail)) {
                is AuthOperationResult.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        error = null,
                        successMessage = AuthSuccessMessage.PASSWORD_RESET_EMAIL_SENT
                    )
                }
                is AuthOperationResult.Failure -> setError(result.error)
            }
        }
    }

    fun updateProfile(
        fullName: String,
        phone: String,
        line: String,
        ward: String,
        district: String,
        city: String
    ) {
        val currentProfile = (_uiState.value.session as? AuthSessionState.Authenticated)
            ?.profile
        if (currentProfile == null) {
            setError(AuthError.AUTH_REQUIRED)
            return
        }
        if (fullName.isBlank()) {
            setError(AuthError.NAME_REQUIRED)
            return
        }

        val updatedProfile = currentProfile.copy(
            fullName = fullName.trim(),
            phone = phone.trim(),
            address = Address(
                line = line.trim(),
                ward = ward.trim(),
                district = district.trim(),
                city = city.trim()
            )
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, error = null, successMessage = null)
            }
            when (val result = authRepository.updateProfile(updatedProfile)) {
                is AuthOperationResult.Success -> _uiState.update {
                    it.copy(
                        session = AuthSessionState.Authenticated(result.data),
                        isSubmitting = false,
                        error = null,
                        successMessage = AuthSuccessMessage.PROFILE_UPDATED
                    )
                }
                is AuthOperationResult.Failure -> setError(result.error)
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update {
            AuthUiState(session = AuthSessionState.SignedOut)
        }
    }

    private fun setAuthenticated(profile: UserProfile) {
        _uiState.update {
            it.copy(
                session = AuthSessionState.Authenticated(profile),
                isSubmitting = false,
                error = null,
                successMessage = null
            )
        }
    }

    private fun setError(error: AuthError) {
        _uiState.update {
            it.copy(isSubmitting = false, error = error, successMessage = null)
        }
    }

    private fun UserProfile?.toSessionState(): AuthSessionState =
        this?.let(AuthSessionState::Authenticated) ?: AuthSessionState.SignedOut

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
