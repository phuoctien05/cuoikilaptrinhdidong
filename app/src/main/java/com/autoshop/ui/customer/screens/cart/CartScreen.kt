package com.autoshop.ui.customer.screens.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoshop.model.CartLine
import com.autoshop.model.UserProfile
import com.autoshop.model.calculateCartTotal
import com.autoshop.model.calculateCheckoutTotals
import com.autoshop.model.canIncrease
import com.autoshop.repository.CartError
import com.autoshop.ui.components.AutoShopEmptyState
import com.autoshop.ui.components.AutoShopErrorState
import com.autoshop.ui.components.AutoShopLoadingState
import com.autoshop.ui.components.CustomerBottomNavigation
import com.autoshop.ui.components.CustomerTab
import com.autoshop.ui.components.ProductImage
import com.autoshop.ui.components.formatPrice
import com.autoshop.ui.customer.viewmodel.CartViewModel
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun CartScreen(
    profile: UserProfile,
    cartViewModel: CartViewModel,
    onOpenHome: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenProfile: () -> Unit,
    onCheckout: () -> Unit
) {
    val state by cartViewModel.uiState.collectAsStateWithLifecycle()
    var pendingRemoval by remember { mutableStateOf<CartLine?>(null) }
    val totalItems = state.items.sumOf(CartLine::quantity)
    val totals = calculateCheckoutTotals(calculateCartTotal(state.items))
    val canCheckout = state.items.isNotEmpty() &&
        state.items.all(CartLine::isAvailable) &&
        !state.isLoading &&
        state.error == null &&
        !state.isMutating

    pendingRemoval?.let { line ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text("Xóa sản phẩm?") },
            text = {
                Text("Bạn có chắc muốn xóa ${line.product?.name ?: "sản phẩm này"} khỏi giỏ?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        cartViewModel.remove(line.productId)
                        pendingRemoval = null
                    },
                    enabled = !state.isMutating
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) {
                    Text("Giữ lại")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            CustomerBottomNavigation(
                selectedTab = CustomerTab.CART,
                onHomeClick = onOpenHome,
                onCatalogClick = onOpenCatalog,
                onCartClick = onOpenCart,
                onOrdersClick = onOpenOrders,
                onAccountClick = onOpenProfile
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = AutoShopSpacing.large, vertical = AutoShopSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Giỏ hàng",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Xin chào, ${profile.fullName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            state.successMessage?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.primary)
            }
            state.actionError?.let { error ->
                CartErrorMessage(error)
            }

            when {
                state.isLoading -> AutoShopLoadingState(
                    "Đang tải giỏ hàng...",
                    modifier = Modifier.weight(1f)
                )
                state.error != null -> AutoShopErrorState(
                    message = cartErrorMessage(state.error),
                    onRetry = cartViewModel::retry,
                    modifier = Modifier.weight(1f),
                    retryLabel = "Tải lại giỏ hàng"
                )
                state.items.isEmpty() -> AutoShopEmptyState(
                    title = "Giỏ hàng đang trống",
                    message = "Thêm sản phẩm bạn cần để tiếp tục đặt hàng.",
                    modifier = Modifier.weight(1f),
                    actionLabel = "Tiếp tục mua sắm",
                    onAction = onOpenCatalog
                )
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
                    ) {
                        items(state.items, key = CartLine::productId) { line ->
                            CartLineCard(
                                line = line,
                                isMutating = state.isMutating,
                                onDecrease = {
                                    if (line.quantity > 1L) {
                                        cartViewModel.setQuantity(line.productId, line.quantity - 1)
                                    }
                                },
                                onIncrease = {
                                    cartViewModel.setQuantity(line.productId, line.quantity + 1)
                                },
                                onRemove = { pendingRemoval = line }
                            )
                        }
                    }

                    CartSummaryCard(
                        totalItems = totalItems,
                        subtotal = totals.subtotal,
                        shippingFee = totals.shippingFee,
                        total = totals.total,
                        hasUnavailableItems = state.items.any { !it.isAvailable },
                        canCheckout = canCheckout,
                        onCheckout = onCheckout,
                        onContinueShopping = onOpenCatalog
                    )
                }
            }
        }
    }
}

@Composable
private fun CartLineCard(
    line: CartLine,
    isMutating: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AutoShopSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                imageUrl = line.product?.imageUrl.orEmpty(),
                contentDescription = line.product?.name ?: "Sản phẩm không khả dụng",
                modifier = Modifier.size(92.dp),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    line.product?.name ?: "Sản phẩm không còn kinh doanh",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                line.product?.let { product ->
                    Text(
                        formatPrice(product.price),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        availabilityMessage(line),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (line.isAvailable) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                } ?: Text(
                    "Sản phẩm không còn khả dụng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onDecrease,
                        enabled = !isMutating && line.quantity > 1L,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Giảm số lượng")
                    }
                    Text(
                        line.quantity.toString(),
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleSmall
                    )
                    IconButton(
                        onClick = onIncrease,
                        enabled = !isMutating && line.canIncrease(),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Tăng số lượng")
                    }
                    IconButton(
                        onClick = onRemove,
                        enabled = !isMutating,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = "Xóa sản phẩm",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartSummaryCard(
    totalItems: Long,
    subtotal: Long,
    shippingFee: Long,
    total: Long,
    hasUnavailableItems: Boolean,
    canCheckout: Boolean,
    onCheckout: () -> Unit,
    onContinueShopping: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(AutoShopSpacing.large),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
        ) {
            Text("Tổng kết đơn hàng", style = MaterialTheme.typography.titleMedium)
            SummaryRow("Tổng số sản phẩm", totalItems.toString())
            SummaryRow("Tổng tiền hàng", formatPrice(subtotal))
            SummaryRow(
                "Phí vận chuyển",
                if (shippingFee == 0L) "Miễn phí" else formatPrice(shippingFee)
            )
            HorizontalDivider()
            SummaryRow(
                "Tổng thanh toán",
                formatPrice(total),
                emphasized = true
            )
            if (hasUnavailableItems) {
                Text(
                    "Có sản phẩm ngừng kinh doanh hoặc số lượng vượt tồn kho. " +
                        "Hãy điều chỉnh giỏ hàng trước khi đặt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    "Giá và tồn kho sẽ được máy chủ xác minh khi đặt hàng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth(),
                enabled = canCheckout
            ) {
                Text("Tiến hành đặt hàng")
            }
            TextButton(
                onClick = onContinueShopping,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tiếp tục mua sắm")
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = if (emphasized) {
                MaterialTheme.typography.titleSmall
            } else {
                MaterialTheme.typography.bodyMedium
            }
        )
        Text(
            value,
            style = if (emphasized) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = if (emphasized) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun availabilityMessage(line: CartLine): String {
    val product = line.product ?: return "Sản phẩm không còn kinh doanh."
    return when {
        !product.isActive -> "Sản phẩm không còn kinh doanh."
        line.quantity > product.stock ->
            "Chỉ còn ${product.stock} sản phẩm, đang chọn ${line.quantity}."
        else -> "Tồn kho: ${product.stock}"
    }
}

@Composable
private fun CartErrorMessage(error: CartError) {
    Text(cartErrorMessage(error), color = MaterialTheme.colorScheme.error)
}

private fun cartErrorMessage(error: CartError?): String =
    when (error) {
        null -> ""
        CartError.INVALID_CART_DATA -> "Dữ liệu giỏ hàng không hợp lệ."
        CartError.PRODUCT_UNAVAILABLE -> "Có sản phẩm không còn kinh doanh."
        CartError.OUT_OF_STOCK -> "Số lượng sản phẩm vượt quá tồn kho."
        CartError.PERMISSION_DENIED ->
            "Firebase từ chối thao tác. Hãy kiểm tra Firestore Security Rules."
        CartError.NETWORK -> "Lỗi kết nối mạng. Hãy kiểm tra kết nối rồi thử lại."
        CartError.UNKNOWN -> "Không thể tải hoặc cập nhật giỏ hàng."
    }
