package com.autoshop.ui.admin.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoshop.model.AdminDashboardMetrics
import com.autoshop.model.PurchaseOrder
import com.autoshop.model.UserProfile
import com.autoshop.model.calculateAdminDashboardMetrics
import com.autoshop.repository.OrderFeedState
import com.autoshop.repository.ProductError
import com.autoshop.repository.ProductFeedState
import com.autoshop.ui.admin.viewmodel.AdminDashboardViewModel
import com.autoshop.ui.components.AutoShopBrandLogo
import com.autoshop.ui.components.formatPrice
import com.autoshop.ui.orders.OrderStatusBadge
import com.autoshop.ui.orders.formatOrderTime
import com.autoshop.ui.orders.orderReadErrorMessage
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun AdminDashboardScreen(
    profile: UserProfile,
    viewModel: AdminDashboardViewModel,
    onSignOut: () -> Unit,
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    onManageCustomers: () -> Unit,
    onOrderClick: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSignOutConfirmation by rememberSaveable { mutableStateOf(false) }
    val products = state.products as? ProductFeedState.Success
    val orders = state.orders as? OrderFeedState.Success
    val errors = buildList {
        (state.products as? ProductFeedState.Failure)?.let {
            add(productErrorMessage(it.error))
        }
        (state.orders as? OrderFeedState.Failure)?.let {
            add(orderReadErrorMessage(it.error))
        }
    }

    if (showSignOutConfirmation) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirmation = false },
            title = { Text("Đăng xuất khỏi AutoShop Admin?") },
            text = { Text("Bạn sẽ cần đăng nhập lại để tiếp tục quản trị.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirmation = false
                        onSignOut()
                    }
                ) {
                    Text("Đăng xuất")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirmation = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = AutoShopSpacing.large,
                vertical = AutoShopSpacing.medium
            ),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.large)
        ) {
            item {
                DashboardHeader(
                    profile = profile,
                    onSignOut = { showSignOutConfirmation = true }
                )
            }

            if (errors.isNotEmpty()) {
                item {
                    DashboardError(
                        messages = errors,
                        onRetry = viewModel::retry
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
                    DashboardSectionTitle("Thống kê")
                    when (val productFeed = state.products) {
                        ProductFeedState.Loading -> MetricSkeletonRow("Đang tải sản phẩm")
                        is ProductFeedState.Failure -> MetricUnavailableRow("Không tải được dữ liệu sản phẩm")
                        is ProductFeedState.Success -> {
                            val metrics = calculateAdminDashboardMetrics(
                                productFeed.products,
                                orders?.orders.orEmpty()
                            )
                            MetricRow(
                                firstLabel = "Tổng sản phẩm",
                                firstValue = metrics.totalProducts.toString(),
                                firstIcon = Icons.Outlined.Inventory2,
                                secondLabel = "Đang kinh doanh",
                                secondValue = metrics.activeProducts.toString(),
                                secondIcon = Icons.Outlined.Storefront
                            )
                            MetricRow(
                                firstLabel = "Sắp hết hàng (≤5)",
                                firstValue = metrics.lowStockProducts.toString(),
                                firstIcon = Icons.Outlined.Schedule,
                                secondLabel = "Hết hàng",
                                secondValue = metrics.outOfStockProducts.toString(),
                                secondIcon = Icons.Outlined.Inventory2
                            )
                        }
                    }
                    when (val orderFeed = state.orders) {
                        OrderFeedState.Loading -> MetricSkeletonRow("Đang tải đơn hàng")
                        is OrderFeedState.Failure -> MetricUnavailableRow("Không tải được dữ liệu đơn hàng")
                        is OrderFeedState.Success -> {
                            val metrics = calculateAdminDashboardMetrics(
                                products?.products.orEmpty(),
                                orderFeed.orders
                            )
                            MetricRow(
                                firstLabel = "Tổng đơn hàng",
                                firstValue = metrics.totalOrders.toString(),
                                firstIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
                                secondLabel = "Chờ xác nhận",
                                secondValue = metrics.pendingOrders.toString(),
                                secondIcon = Icons.Outlined.Schedule
                            )
                        }
                    }
                }
            }

            item {
                when (val orderFeed = state.orders) {
                    OrderFeedState.Loading -> RevenueSkeleton()
                    is OrderFeedState.Failure -> Unit
                    is OrderFeedState.Success -> {
                        val metrics = calculateAdminDashboardMetrics(
                            products?.products.orEmpty(),
                            orderFeed.orders
                        )
                        RevenueCard(metrics)
                    }
                }
            }

            item {
                when (val orderFeed = state.orders) {
                    OrderFeedState.Loading -> RecentOrdersSkeleton()
                    is OrderFeedState.Failure -> Unit
                    is OrderFeedState.Success -> RecentOrdersSection(
                        orders = orderFeed.orders.take(5),
                        onOrderClick = onOrderClick,
                        onViewAll = onManageOrders
                    )
                }
            }

            item {
                QuickActions(
                    onManageProducts = onManageProducts,
                    onManageOrders = onManageOrders,
                    onManageCustomers = onManageCustomers
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    profile: UserProfile,
    onSignOut: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.large)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                AutoShopBrandLogo(compact = true)
                Text(
                    "ADMIN",
                    modifier = Modifier.padding(start = 48.dp, top = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onSignOut) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Đăng xuất")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Tổng quan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Xin chào, ${profile.fullName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val initial = profile.fullName.trim().firstOrNull()?.uppercase() ?: "A"
                    if (profile.fullName.isBlank()) {
                        Icon(
                            Icons.Outlined.AccountCircle,
                            contentDescription = "Tài khoản Admin",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            initial,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardSectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun MetricRow(
    firstLabel: String,
    firstValue: String,
    firstIcon: androidx.compose.ui.graphics.vector.ImageVector,
    secondLabel: String,
    secondValue: String,
    secondIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
        MetricCard(
            label = firstLabel,
            value = firstValue,
            icon = firstIcon,
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            label = secondLabel,
            value = secondValue,
            icon = secondIcon,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(132.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AutoShopSpacing.medium),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MetricSkeletonRow(message: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
        Text(message, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
            repeat(2) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(132.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(AutoShopSpacing.medium),
                        verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
                    ) {
                        SkeletonBlock(28.dp, 28.dp)
                        SkeletonBlock(56.dp, 30.dp)
                        SkeletonBlock(104.dp, 14.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricUnavailableRow(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            message,
            modifier = Modifier.padding(AutoShopSpacing.medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RevenueCard(metrics: AdminDashboardMetrics) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AutoShopSpacing.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Tổng doanh thu",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    formatPrice(metrics.completedRevenue),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Chỉ tính các đơn hàng hoàn thành",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                )
            }
        }
    }
}

@Composable
private fun RevenueSkeleton() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            SkeletonBlock(132.dp, 16.dp)
            SkeletonBlock(188.dp, 28.dp)
            SkeletonBlock(228.dp, 14.dp)
        }
    }
}

@Composable
private fun RecentOrdersSection(
    orders: List<PurchaseOrder>,
    onOrderClick: (String) -> Unit,
    onViewAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Đơn hàng gần đây",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            TextButton(onClick = onViewAll) {
                Text("Tất cả")
            }
        }
        if (orders.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AutoShopSpacing.large),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp)
                    )
                    Text("Chưa có đơn hàng")
                    Text(
                        "Đơn hàng mới sẽ xuất hiện tại đây.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
                orders.forEach { order ->
                    RecentOrderCard(
                        order = order,
                        onClick = { onOrderClick(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentOrderCard(order: PurchaseOrder, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
            ) {
                Text(
                    "Đơn #${order.id}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OrderStatusBadge(order.status)
            }
            Text(
                order.customerName.ifBlank { order.recipientName },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    formatOrderTime(order.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    formatPrice(order.total),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            TextButton(
                onClick = onClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Xem chi tiết")
            }
        }
    }
}

@Composable
private fun RecentOrdersSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
        SkeletonBlock(180.dp, 24.dp)
        repeat(2) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Column(
                    modifier = Modifier.padding(AutoShopSpacing.medium),
                    verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
                ) {
                    SkeletonBlock(180.dp, 16.dp)
                    SkeletonBlock(128.dp, 14.dp)
                    SkeletonBlock(220.dp, 14.dp)
                }
            }
        }
    }
}

@Composable
private fun QuickActions(
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    onManageCustomers: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
        DashboardSectionTitle("Truy cập nhanh")
        Row(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
            QuickActionCard(
                title = "Quản lý sản phẩm",
                icon = Icons.Outlined.Inventory2,
                onClick = onManageProducts,
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                title = "Quản lý đơn hàng",
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                onClick = onManageOrders,
                modifier = Modifier.weight(1f)
            )
        }
        TextButton(onClick = onManageCustomers) {
            Text("Quản lý khách hàng và phân quyền nhân viên")
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(112.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AutoShopSpacing.medium),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DashboardError(
    messages: List<String>,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
        ) {
            messages.forEach { message ->
                Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            TextButton(onClick = onRetry) {
                Text("Tải lại dữ liệu")
            }
        }
    }
}

@Composable
private fun SkeletonBlock(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .background(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                shape = MaterialTheme.shapes.small
            )
    )
}

private fun productErrorMessage(error: ProductError): String =
    when (error) {
        ProductError.PERMISSION_DENIED ->
            "Firebase từ chối đọc sản phẩm. Hãy kiểm tra quyền Admin trong Firestore."
        ProductError.NETWORK -> "Lỗi kết nối mạng khi tải sản phẩm."
        ProductError.INVALID_PRODUCT_DATA -> "Có dữ liệu sản phẩm không hợp lệ."
        else -> "Không thể tải thống kê sản phẩm."
    }
