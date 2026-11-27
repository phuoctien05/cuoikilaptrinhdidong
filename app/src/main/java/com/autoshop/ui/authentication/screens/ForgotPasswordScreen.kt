package com.autoshop.ui.authentication.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autoshop.repository.AuthError
import com.autoshop.ui.authentication.viewmodel.AuthSuccessMessage
import com.autoshop.ui.authentication.viewmodel.AuthUiState
import com.autoshop.ui.components.AutoShopCard
import com.autoshop.ui.components.AutoShopPrimaryButton
import com.autoshop.ui.components.AutoShopSuccessMessage
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun ForgotPasswordScreen(
    uiState: AuthUiState,
    onSendResetEmail: (String) -> Unit,
    onBackToLogin: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val emailIsValid = remember(email) {
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val emailError = hasSubmitted && !emailIsValid
    val globalError = when (uiState.error) {
        AuthError.NETWORK,
        AuthError.PERMISSION_DENIED,
        AuthError.UNKNOWN -> uiState.error
        else -> null
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.large)
        ) {
            AuthScreenHeader(
                title = "Khôi phục mật khẩu",
                description = "Nhập email tài khoản. Nếu email đã đăng ký, Firebase sẽ gửi " +
                    "hướng dẫn đặt lại mật khẩu."
            )

            AutoShopCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    supportingText = if (emailError) {
                        { Text("Vui lòng nhập email hợp lệ.") }
                    } else {
                        null
                    },
                    isError = emailError,
                    enabled = !uiState.isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            hasSubmitted = true
                            onSendResetEmail(email)
                        }
                    )
                )

                if (
                    uiState.successMessage ==
                    AuthSuccessMessage.PASSWORD_RESET_EMAIL_SENT
                ) {
                    AutoShopSuccessMessage(
                        message = "Nếu email đã đăng ký, hướng dẫn đặt lại mật khẩu sẽ được gửi."
                    )
                }
                if (hasSubmitted && !uiState.error.isInlineAuthValidationError()) {
                    AuthErrorText(globalError)
                }

                AutoShopPrimaryButton(
                    text = "Gửi email đặt lại mật khẩu",
                    onClick = {
                        focusManager.clearFocus()
                        hasSubmitted = true
                        onSendResetEmail(email)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AutoShopSpacing.small),
                    enabled = !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting
                )
                TextButton(
                    onClick = onBackToLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Quay lại đăng nhập")
                }
            }
        }
    }
}
