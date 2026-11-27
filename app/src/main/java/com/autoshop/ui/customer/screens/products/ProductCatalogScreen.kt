package com.autoshop.ui.customer.screens.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoshop.model.ProductSortOrder
import com.autoshop.model.Product
import com.autoshop.model.filterProducts
import com.autoshop.model.UserProfile
import com.autoshop.ui.components.AutoShopBrandLogo
import com.autoshop.ui.components.AutoShopEmptyState
import com.autoshop.ui.components.AutoShopErrorState
import com.autoshop.ui.components.AutoShopLoadingState
import com.autoshop.ui.components.CustomerBottomNavigation
import com.autoshop.ui.components.CustomerTab
import com.autoshop.ui.components.ProductCard
import com.autoshop.ui.components.ProductErrorMessage
import com.autoshop.ui.customer.viewmodel.ProductViewModel
import com.autoshop.ui.theme.AutoShopSpacing

@Composable
fun ProductCatalogScreen(
    profile: UserProfile,
    productViewModel: ProductViewModel,
    onProductClick: (String) -> Unit,
    onOpenHome: () -> Unit,
    onOpenCatalog: () -> Unit,
    onVehicleSearch: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val state by productViewModel.uiState.collectAsStateWithLifecycle()
    var selectedBrand by rememberSaveable { mutableStateOf<String?>(null) }
    var minimumPrice by rememberSaveable { mutableStateOf("") }
    var maximumPrice by rememberSaveable { mutableStateOf("") }
    var sortOrder by rememberSaveable { mutableStateOf(ProductSortOrder.DEFAULT) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val brands = state.products
        .map(Product::brand)
        .filter(String::isNotBlank)
        .distinctBy(String::lowercase)
        .sortedBy(String::lowercase)
    val filteredProducts = filterProducts(
        products = state.products,
        searchQuery = state.searchQuery,
        categoryId = state.selectedCategoryId,
        brand = selectedBrand,
        minimumPrice = minimumPrice.toLongOrNull(),
        maximumPrice = maximumPrice.toLongOrNull(),
        sortOrder = sortOrder
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            CustomerBottomNavigation(
                selectedTab = CustomerTab.CATALOG,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AutoShopBrandLogo(compact = true)
                    Text(
                        text = "Xin chào, ${profile.fullName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onOpenCart) {
                    Text("Giỏ hàng")
                }
            }

            Text(
                text = "Sản phẩm",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = productViewModel::setSearchQuery,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tìm phụ tùng, phụ kiện ô tô...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true
            )

            when {
                state.isLoadingCategories -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
                ) {
                    CircularProgressIndicator(modifier = Modifier.padding(4.dp))
                    Text("Đang tải danh mục...")
                }
                state.categoryError != null -> Column {
                    ProductErrorMessage(state.categoryError)
                    TextButton(onClick = productViewModel::retry) {
                        Text("Tải lại danh mục")
                    }
                }
                else -> LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
                ) {
                    item(key = "all-categories") {
                        FilterChip(
                            selected = state.selectedCategoryId == null,
                            onClick = { productViewModel.selectCategory(null) },
                            label = { Text("Tất cả") }
                        )
                    }
                    items(state.categories, key = { it.id }) { category ->
                        FilterChip(
                            selected = state.selectedCategoryId == category.id,
                            onClick = { productViewModel.selectCategory(category.id) },
                            label = { Text(category.name) }
                        )
                    }
                }
            }

            Button(
                onClick = onVehicleSearch,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tìm phụ tùng theo hãng xe, dòng xe và đời xe")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Sắp xếp",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Ẩn bộ lọc" else "Lọc nâng cao")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
                items(ProductSortOrder.entries, key = ProductSortOrder::name) { option ->
                    FilterChip(
                        selected = sortOrder == option,
                        onClick = { sortOrder = option },
                        label = { Text(option.label) }
                    )
                }
            }
            AnimatedVisibility(visible = showFilters) {
                Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
                        item(key = "all-brands") {
                            FilterChip(
                                selected = selectedBrand == null,
                                onClick = { selectedBrand = null },
                                label = { Text("Mọi thương hiệu") }
                            )
                        }
                        items(brands, key = { it.lowercase() }) { brand ->
                            FilterChip(
                                selected = selectedBrand.equals(brand, ignoreCase = true),
                                onClick = {
                                    selectedBrand =
                                        if (selectedBrand.equals(brand, ignoreCase = true)) {
                                            null
                                        } else {
                                            brand
                                        }
                                },
                                label = { Text(brand) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
                    ) {
                        OutlinedTextField(
                            value = minimumPrice,
                            onValueChange = { minimumPrice = it.filter(Char::isDigit) },
                            modifier = Modifier.weight(1f),
                            label = { Text("Giá từ") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            )
                        )
                        OutlinedTextField(
                            value = maximumPrice,
                            onValueChange = { maximumPrice = it.filter(Char::isDigit) },
                            modifier = Modifier.weight(1f),
                            label = { Text("Đến giá") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            )
                        )
                    }
                }
            }

            when {
                state.isLoadingProducts -> AutoShopLoadingState(
                    message = "Đang tải sản phẩm...",
                    modifier = Modifier.weight(1f)
                )
                state.productError != null -> Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    ProductErrorMessage(state.productError)
                    TextButton(onClick = productViewModel::retry) {
                        Text("Thử tải lại")
                    }
                }
                filteredProducts.isEmpty() -> AutoShopEmptyState(
                    title = if (state.products.isEmpty()) {
                        "Chưa có sản phẩm đang bán"
                    } else {
                        "Không tìm thấy sản phẩm"
                    },
                    message = if (state.products.isEmpty()) {
                        "Sản phẩm đang kinh doanh sẽ được hiển thị tại đây."
                    } else {
                        "Thử đổi từ khóa tìm kiếm hoặc chọn danh mục khác."
                    },
                    modifier = Modifier.weight(1f)
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        val categoryName = state.categories
                            .firstOrNull { it.id == product.categoryId }
                            ?.name
                            .orEmpty()
                        ProductCard(
                            product = product,
                            categoryName = categoryName,
                            onClick = { onProductClick(product.id) }
                        )
                    }
                }
            }
        }
    }
}
