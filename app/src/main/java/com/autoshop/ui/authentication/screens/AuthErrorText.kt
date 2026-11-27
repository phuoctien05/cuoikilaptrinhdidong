package com.autoshop.ui.authentication.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autoshop.repository.AuthError

@Composable
fun AuthErrorText(error: AuthError?) {
    val message = when (error) {
        null -> return
        AuthError.NAME_REQUIRED -> "Vui lòng nhập họ tên."
        AuthError.PHONE_REQUIRED -> "Vui lòng nhập số điện thoại."
        AuthError.INVALID_PHONE -> "Số điện thoại chưa đúng định dạng."
        AuthError.INVALID_EMAIL -> "Email không đúng định dạng."
        AuthError.PASSWORD_REQUIRED -> "Vui lòng nhập mật khẩu."
        AuthError.WEAK_PASSWORD -> "Mật khẩu phải có ít nhất 6 ký tự."
        AuthError.PASSWORDS_DO_NOT_MATCH -> "Mật khẩu xác nhận không khớp."
        AuthError.EMAIL_ALREADY_IN_USE -> "Email này đã được đăng ký."
        AuthError.INVALID_CREDENTIALS,
        AuthError.USER_NOT_FOUND -> "Email hoặc mật khẩu không chính xác."
        AuthError.NETWORK -> "Không thể kết nối. Hãy kiểm tra Internet và thử lại."
        AuthError.PROFILE_NOT_FOUND ->
            "Tài khoản chưa có hồ sơ AutoShop. Vui lòng liên hệ quản trị viên."
        AuthError.PROFILE_INVALID ->
            "Hồ sơ tài khoản không hợp lệ. Vui lòng liên hệ quản trị viên."
        AuthError.PROFILE_SAVE_FAILED ->
            "Không lưu được hồ sơ. Tài khoản vừa tạo đã được hoàn tác; hãy thử lại."
        AuthError.PROFILE_SAVE_FAILED_ACCOUNT_REMAINS ->
            "Không lưu được hồ sơ và chưa thể hoàn tác tài khoản. Hãy liên hệ quản trị viên."
        AuthError.AUTH_REQUIRED -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
        AuthError.PERMISSION_DENIED ->
            "Firebase từ chối quyền truy cập. Hãy kiểm tra Firestore Security Rules."
        AuthError.UNKNOWN -> "Đã xảy ra lỗi. Vui lòng thử lại."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

fun AuthError?.isInlineAuthValidationError(): Boolean =
    this in setOf(
        AuthError.NAME_REQUIRED,
        AuthError.PHONE_REQUIRED,
        AuthError.INVALID_PHONE,
        AuthError.INVALID_EMAIL,
        AuthError.PASSWORD_REQUIRED,
        AuthError.WEAK_PASSWORD,
        AuthError.PASSWORDS_DO_NOT_MATCH
    )
