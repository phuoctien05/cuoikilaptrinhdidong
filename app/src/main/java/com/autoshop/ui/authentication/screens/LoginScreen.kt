package com.autoshop.ui.authentication.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autoshop.repository.AuthError
import com.autoshop.ui.authentication.viewmodel.AuthUiState
import com.autoshop.ui.components.AutoShopCard
import com.autoshop.ui.components.AutoShopPrimaryButton
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onSignIn: (String, String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToForgotPassword: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val emailIsValid = remember(email) {
        email.isBlank() || Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val emailError = !emailIsValid &&
        (email.isNotBlank() || uiState.error == AuthError.INVALID_EMAIL)
    val passwordError = password.isBlank() &&
        uiState.error == AuthError.PASSWORD_REQUIRED
    val globalError = uiState.error?.takeUnless {
        it == AuthError.INVALID_EMAIL || it == AuthError.PASSWORD_REQUIRED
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
                title = "Chào mừng trở lại",
                description = "Đăng nhập để tiếp tục mua sắm phụ tùng và phụ kiện ô tô."
            )

            AutoShopCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    leadingIcon = {
                        androidx.compose.material3.Icon(
                            Icons.Outlined.Email,
                            contentDescription = null
                        )
                    },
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
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )
                AuthPasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Mật khẩu",
                    isError = passwordError,
                    supportingText = if (passwordError) {
                        "Vui lòng nhập mật khẩu."
                    } else {
                        null
                    },
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onSignIn(email, password)
                        }
                    ),
                    enabled = !uiState.isSubmitting
                )

                if (!uiState.error.isInlineAuthValidationError()) {
                    AuthErrorText(globalError)
                }

                AutoShopPrimaryButton(
                    text = "Đăng nhập",
                    onClick = {
                        focusManager.clearFocus()
                        onSignIn(email, password)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AutoShopSpacing.small),
                    enabled = !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting
                )

                TextButton(
                    onClick = onNavigateToForgotPassword,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Quên mật khẩu?")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Chưa có tài khoản?",
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Đăng ký")
                }
            }
        }
    }
}
