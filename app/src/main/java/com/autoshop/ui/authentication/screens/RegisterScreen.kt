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
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autoshop.repository.AuthError
import com.autoshop.repository.isValidPhoneNumber
import com.autoshop.ui.authentication.viewmodel.AuthUiState
import com.autoshop.ui.components.AutoShopCard
import com.autoshop.ui.components.AutoShopPrimaryButton
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun RegisterScreen(
    uiState: AuthUiState,
    onRegister: (String, String, String, String, String) -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var hasSubmitted by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val emailIsValid = remember(email) {
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    }
    val phoneIsValid = remember(phone) { isValidPhoneNumber(phone) }
    val emailError = hasSubmitted && !emailIsValid
    val phoneError = hasSubmitted && !phoneIsValid
    val nameError = hasSubmitted && fullName.isBlank()
    val passwordError = hasSubmitted && password.length < MIN_PASSWORD_LENGTH
    val confirmPasswordError = hasSubmitted &&
        (confirmPassword.isBlank() || confirmPassword != password)

    val inlineError = uiState.error.isInlineAuthValidationError()
    val relevantError = when (uiState.error) {
        AuthError.EMAIL_ALREADY_IN_USE,
        AuthError.NETWORK,
        AuthError.PROFILE_SAVE_FAILED,
        AuthError.PROFILE_SAVE_FAILED_ACCOUNT_REMAINS,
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
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.large)
        ) {
            AuthScreenHeader(
                title = "Tạo tài khoản",
                description = "Tạo tài khoản Customer để lưu giỏ hàng và theo dõi đơn."
            )

            AutoShopCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Họ và tên") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    supportingText = if (nameError) {
                        { Text("Vui lòng nhập họ tên.") }
                    } else {
                        null
                    },
                    isError = nameError,
                    enabled = !uiState.isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )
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
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Số điện thoại") },
                    leadingIcon = { Icon(Icons.Outlined.Call, contentDescription = null) },
                    supportingText = if (phoneError) {
                        { Text("Nhập số điện thoại hợp lệ, ví dụ 0912345678.") }
                    } else {
                        null
                    },
                    isError = phoneError,
                    enabled = !uiState.isSubmitting,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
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
                        "Mật khẩu cần có ít nhất $MIN_PASSWORD_LENGTH ký tự."
                    } else {
                        null
                    },
                    imeAction = ImeAction.Next,
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    enabled = !uiState.isSubmitting
                )
                AuthPasswordField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = "Xác nhận mật khẩu",
                    isError = confirmPasswordError,
                    supportingText = if (confirmPasswordError) {
                        "Mật khẩu xác nhận chưa khớp."
                    } else {
                        null
                    },
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            hasSubmitted = true
                            onRegister(fullName, email, phone, password, confirmPassword)
                        }
                    ),
                    enabled = !uiState.isSubmitting
                )

                if (!inlineError && hasSubmitted) {
                    AuthErrorText(relevantError)
                }

                AutoShopPrimaryButton(
                    text = "Tạo tài khoản",
                    onClick = {
                        focusManager.clearFocus()
                        hasSubmitted = true
                        onRegister(fullName, email, phone, password, confirmPassword)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AutoShopSpacing.small),
                    enabled = !uiState.isSubmitting,
                    isLoading = uiState.isSubmitting
                )
                TextButton(
                    onClick = onNavigateToLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Đã có tài khoản? Đăng nhập")
                }
            }
        }
    }
}

private const val MIN_PASSWORD_LENGTH = 6
