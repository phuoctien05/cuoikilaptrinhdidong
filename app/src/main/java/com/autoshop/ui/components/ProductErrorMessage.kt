package com.autoshop.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.autoshop.repository.ProductError

@Composable
fun ProductErrorMessage(error: ProductError?) {
    val message = when (error) {
        null -> return
        ProductError.INVALID_PRODUCT_DATA ->
            "Dữ liệu sản phẩm không hợp lệ. Hãy kiểm tra document trong Firestore."
        ProductError.INVALID_CATEGORY_DATA ->
            "Dữ liệu danh mục không hợp lệ."
        ProductError.INVALID_CATEGORY_NAME -> "Vui lòng nhập tên danh mục hợp lệ."
        ProductError.INVALID_NAME -> "Vui lòng nhập tên sản phẩm."
        ProductError.INVALID_PRICE -> "Giá phải là số nguyên không âm."
        ProductError.INVALID_STOCK -> "Tồn kho phải là số nguyên không âm."
        ProductError.INVALID_VEHICLE_FITMENT ->
            "Thông tin tương thích xe không hợp lệ."
        ProductError.CATEGORY_REQUIRED -> "Vui lòng chọn danh mục."
        ProductError.CATEGORIES_NOT_FOUND ->
            "Chưa có danh mục hoạt động. Hãy tạo document trong collection categories."
        ProductError.IMAGE_REQUIRED -> "Vui lòng tải ảnh sản phẩm lên."
        ProductError.INVALID_IMAGE_URL ->
            "Ảnh phải là URL HTTPS được tải lên Cloudinary."
        ProductError.CLOUDINARY_NOT_CONFIGURED ->
            "Chưa cấu hình Cloudinary cloud name và unsigned upload preset."
        ProductError.INVALID_IMAGE_TYPE -> "Chỉ hỗ trợ ảnh JPG, PNG hoặc WebP."
        ProductError.IMAGE_TOO_LARGE -> "Ảnh vượt quá giới hạn 5 MB."
        ProductError.IMAGE_UPLOAD_FAILED -> "Không tải được ảnh lên Cloudinary."
        ProductError.NETWORK -> "Lỗi kết nối mạng. Hãy thử lại."
        ProductError.PERMISSION_DENIED ->
            "Firebase từ chối thao tác. Kiểm tra tài khoản Admin và Firestore Rules."
        ProductError.UNKNOWN -> "Đã xảy ra lỗi. Hãy thử lại."
    }

    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
    )
}
