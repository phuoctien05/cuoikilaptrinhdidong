package com.autoshop.ui.customer.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.autoshop.model.UserProfile
import com.autoshop.ui.authentication.screens.AuthErrorText
import com.autoshop.ui.authentication.viewmodel.AuthSuccessMessage
import com.autoshop.ui.authentication.viewmodel.AuthUiState
import com.autoshop.ui.components.AutoShopBrandLogo
import com.autoshop.ui.components.CustomerBottomNavigation
import com.autoshop.ui.components.CustomerTab
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun ProfileScreen(
    profile: UserProfile,
    uiState: AuthUiState,
    onSave: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    var isEditing by rememberSaveable(profile.uid) { mutableStateOf(false) }
    var showLogoutConfirmation by rememberSaveable(profile.uid) { mutableStateOf(false) }
    var fullName by rememberSaveable(profile.uid) { mutableStateOf(profile.fullName) }
    var phone by rememberSaveable(profile.uid) { mutableStateOf(profile.phone) }
    var line by rememberSaveable(profile.uid) { mutableStateOf(profile.address.line) }
    var ward by rememberSaveable(profile.uid) { mutableStateOf(profile.address.ward) }
    var district by rememberSaveable(profile.uid) { mutableStateOf(profile.address.district) }
    var city by rememberSaveable(profile.uid) { mutableStateOf(profile.address.city) }

    fun resetForm() {
        fullName = profile.fullName
        phone = profile.phone
        line = profile.address.line
        ward = profile.address.ward
        district = profile.address.district
        city = profile.address.city
    }

    LaunchedEffect(profile) {
        if (!isEditing) resetForm()
    }
    LaunchedEffect(uiState.successMessage, profile) {
        if (uiState.successMessage == AuthSuccessMessage.PROFILE_UPDATED) {
            resetForm()
            isEditing = false
        }
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Đăng xuất khỏi AutoShop?") },
            text = { Text("Bạn sẽ cần đăng nhập lại để xem tài khoản và đơn hàng.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirmation = false
                        onSignOut()
                    },
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Đăng xuất")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            CustomerBottomNavigation(
                selectedTab = CustomerTab.ACCOUNT,
                onHomeClick = onOpenHome,
                onCatalogClick = onOpenCatalog,
                onCartClick = onOpenCart,
                onOrdersClick = onOpenOrders,
                onAccountClick = onOpenAccount
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AutoShopSpacing.large, vertical = AutoShopSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Quay lại"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    AutoShopBrandLogo(compact = true)
                    Text(
                        "Tài khoản khách hàng",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            ProfileHeader(profile)

            if (isEditing) {
                ProfileEditor(
                    fullName = fullName,
                    onFullNameChange = { fullName = it },
                    email = profile.email,
                    phone = phone,
                    onPhoneChange = { phone = it },
                    line = line,
                    onLineChange = { line = it },
                    ward = ward,
                    onWardChange = { ward = it },
                    district = district,
                    onDistrictChange = { district = it },
                    city = city,
                    onCityChange = { city = it }
                )
                AuthErrorText(error = uiState.error)
                Button(
                    onClick = {
                        onSave(
                            fullName.trim(),
                            phone.trim(),
                            line.trim(),
                            ward.trim(),
                            district.trim(),
                            city.trim()
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Text("  Đang lưu...")
                    } else {
                        Text("Lưu hồ sơ")
                    }
                }
                TextButton(
                    onClick = {
                        resetForm()
                        isEditing = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    Text("Hủy chỉnh sửa")
                }
            } else {
                if (uiState.successMessage == AuthSuccessMessage.PROFILE_UPDATED) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            "Hồ sơ đã được cập nhật.",
                            modifier = Modifier.padding(AutoShopSpacing.medium),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                ProfileReadOnlySection(
                    phone = profile.phone,
                    line = profile.address.line,
                    ward = profile.address.ward,
                    district = profile.address.district,
                    city = profile.address.city
                )
                Button(
                    onClick = {
                        resetForm()
                        isEditing = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = null)
                    Text("  Chỉnh sửa hồ sơ")
                }
                TextButton(
                    onClick = onOpenOrders,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.History, contentDescription = null)
                    Text("  Lịch sử đơn hàng")
                }
                TextButton(
                    onClick = { showLogoutConfirmation = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSubmitting
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "  Đăng xuất",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(profile: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AutoShopSpacing.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            val initial = profile.fullName.trim().firstOrNull()?.uppercase()
            Surface(
                modifier = Modifier.size(64.dp),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                if (initial == null) {
                    Icon(
                        Icons.Outlined.AccountCircle,
                        contentDescription = "Ảnh đại diện",
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    androidx.compose.foundation.layout.Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            initial,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    profile.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    profile.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                )
                Text(
                    profile.phone.ifBlank { "Chưa thêm số điện thoại" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun ProfileReadOnlySection(
    phone: String,
    line: String,
    ward: String,
    district: String,
    city: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Text("Thông tin cá nhân", style = MaterialTheme.typography.titleMedium)
            ProfileValue("Số điện thoại", phone.ifBlank { "Chưa cập nhật" })
            ProfileValue("Địa chỉ cụ thể", line.ifBlank { "Chưa cập nhật" })
            ProfileValue("Phường/Xã", ward.ifBlank { "Chưa cập nhật" })
            ProfileValue("Quận/Huyện", district.ifBlank { "Chưa cập nhật" })
            ProfileValue("Tỉnh/Thành phố", city.ifBlank { "Chưa cập nhật" })
        }
    }
}

@Composable
private fun ProfileValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ProfileEditor(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    email: String,
    phone: String,
    onPhoneChange: (String) -> Unit,
    line: String,
    onLineChange: (String) -> Unit,
    ward: String,
    onWardChange: (String) -> Unit,
    district: String,
    onDistrictChange: (String) -> Unit,
    city: String,
    onCityChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Text("Chỉnh sửa hồ sơ", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Họ và tên") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = email,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                readOnly = true,
                singleLine = true,
                supportingText = { Text("Email tài khoản không thể thay đổi tại đây.") }
            )
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Số điện thoại") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )
            Text(
                "Địa chỉ nhận hàng",
                style = MaterialTheme.typography.titleSmall
            )
            OutlinedTextField(
                value = line,
                onValueChange = onLineChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Địa chỉ cụ thể") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = ward,
                onValueChange = onWardChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phường/Xã") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = district,
                onValueChange = onDistrictChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Quận/Huyện") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )
            OutlinedTextField(
                value = city,
                onValueChange = onCityChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tỉnh/Thành phố") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
            )
        }
    }
}
