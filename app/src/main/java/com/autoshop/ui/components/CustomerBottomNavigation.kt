package com.autoshop.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class CustomerTab {
    HOME,
    CATALOG,
    CART,
    ORDERS,
    ACCOUNT
}

@Composable
fun CustomerBottomNavigation(
    selectedTab: CustomerTab,
    onHomeClick: () -> Unit,
    onCatalogClick: () -> Unit,
    onCartClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onAccountClick: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == CustomerTab.HOME,
            onClick = onHomeClick,
            icon = { Icon(Icons.Outlined.Home, contentDescription = null) },
            label = { Text("Trang chủ") }
        )
        NavigationBarItem(
            selected = selectedTab == CustomerTab.CATALOG,
            onClick = onCatalogClick,
            icon = { Icon(Icons.Outlined.Category, contentDescription = null) },
            label = { Text("Sản phẩm") }
        )
        NavigationBarItem(
            selected = selectedTab == CustomerTab.CART,
            onClick = onCartClick,
            icon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = null) },
            label = { Text("Giỏ hàng") }
        )
        NavigationBarItem(
            selected = selectedTab == CustomerTab.ORDERS,
            onClick = onOrdersClick,
            icon = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
            label = { Text("Đơn hàng") }
        )
        NavigationBarItem(
            selected = selectedTab == CustomerTab.ACCOUNT,
            onClick = onAccountClick,
            icon = { Icon(Icons.Outlined.AccountCircle, contentDescription = null) },
            label = { Text("Tài khoản") }
        )
    }
}
