package com.autoshop.ui.customer.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.autoshop.model.Product
import com.autoshop.model.ProductCategory
import com.autoshop.model.UserProfile
import com.autoshop.model.bestSellingProducts
import com.autoshop.model.featuredProducts
import com.autoshop.model.newestProducts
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
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    profile: UserProfile,
    productViewModel: ProductViewModel,
    onProductClick: (String) -> Unit,
    onOpenHome: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val state by productViewModel.uiState.collectAsStateWithLifecycle()
    val featured = featuredProducts(state.products, MAX_HOME_PRODUCTS)
    val newest = newestProducts(state.products, MAX_HOME_PRODUCTS)
    val bestSelling = bestSellingProducts(state.products, MAX_HOME_PRODUCTS)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            CustomerBottomNavigation(
                selectedTab = CustomerTab.HOME,
                onHomeClick = onOpenHome,
                onCatalogClick = onOpenCatalog,
                onCartClick = onOpenCart,
                onOrdersClick = onOpenOrders,
                onAccountClick = onOpenProfile
            )
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentPadding = PaddingValues(
                horizontal = AutoShopSpacing.large,
                vertical = AutoShopSpacing.medium
            ),
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.large)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AutoShopBrandLogo(compact = true)
                        Text(
                            text = "Xin chào, ${profile.fullName}",
                            modifier = Modifier.padding(top = AutoShopSpacing.small),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onOpenCart) {
                        Icon(
                            Icons.Outlined.ShoppingCart,
                            contentDescription = "Mở giỏ hàng",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = productViewModel::setSearchQuery,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tìm phụ tùng, phụ kiện ô tô...") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onOpenCatalog,
                            enabled = state.searchQuery.isNotBlank()
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "Tìm kiếm")
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onOpenCatalog() })
                )
            }

            item {
                PromotionCarousel(onOpenCatalog)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
                    SectionHeader("Danh mục", onOpenCatalog)
                    when {
                        state.isLoadingCategories ->
                            AutoShopLoadingState("Đang tải danh mục...")
                        state.categoryError != null -> {
                            ProductErrorMessage(state.categoryError)
                            TextButton(onClick = productViewModel::retry) {
                                Text("Thử tải lại danh mục")
                            }
                        }
                        state.categories.isEmpty() ->
                            AutoShopEmptyState(
                                title = "Chưa có danh mục",
                                message = "Danh mục sản phẩm sẽ hiển thị tại đây."
                            )
                        else -> LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
                        ) {
                            items(state.categories, key = ProductCategory::id) { category ->
                                CategoryTile(
                                    category = category,
                                    selected = state.selectedCategoryId == category.id,
                                    onClick = {
                                        productViewModel.selectCategory(category.id)
                                        onOpenCatalog()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            when {
                state.isLoadingProducts -> item {
                    AutoShopLoadingState("Đang tải sản phẩm...")
                }
                state.productError != null -> item {
                    Column {
                        ProductErrorMessage(state.productError)
                        TextButton(onClick = productViewModel::retry) {
                            Text("Thử tải lại sản phẩm")
                        }
                    }
                }
                state.products.isEmpty() -> item {
                    AutoShopEmptyState(
                        title = "Chưa có sản phẩm đang bán",
                        message = "Sản phẩm hiện có sẽ xuất hiện tại đây.",
                        actionLabel = "Xem danh mục",
                        onAction = onOpenCatalog
                    )
                }
                else -> {
                    item {
                        ProductSection(
                            title = "Sản phẩm bán chạy",
                            products = bestSelling,
                            categories = state.categories,
                            onProductClick = onProductClick,
                            onSeeAll = onOpenCatalog,
                            emptyMessage = "Sản phẩm bán chạy sẽ được cập nhật khi có đơn hàng."
                        )
                    }
                    item {
                        ProductSection(
                            title = "Sản phẩm nổi bật",
                            products = featured,
                            categories = state.categories,
                            onProductClick = onProductClick,
                            onSeeAll = onOpenCatalog,
                            emptyMessage = "Chưa có sản phẩm được đánh dấu nổi bật."
                        )
                    }
                    item {
                        ProductSection(
                            title = "Sản phẩm mới",
                            products = newest,
                            categories = state.categories,
                            onProductClick = onProductClick,
                            onSeeAll = onOpenCatalog,
                            emptyMessage = "Chưa có sản phẩm mới."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutomotiveBanner(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    secondary: Boolean = false,
    modifier: Modifier = Modifier.width(300.dp)
) {
    val containerColor = if (secondary) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.primary
    }

    Card(
        onClick = onClick,
        modifier = modifier.height(164.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = if (secondary) {
                    Icons.Outlined.Category
                } else {
                    Icons.Outlined.DirectionsCar
                },
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(124.dp)
                    .padding(10.dp),
                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
            ) {
                Text(
                    "AUTOSHOP",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun CategoryTile(
    category: ProductCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .width(112.dp)
                .height(94.dp)
                .padding(AutoShopSpacing.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)
        ) {
            Icon(
                Icons.Outlined.Category,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                category.name,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAll: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge
        )
        TextButton(onClick = onSeeAll) {
            Text("Xem tất cả")
        }
    }
}

@Composable
private fun ProductSection(
    title: String,
    products: List<Product>,
    categories: List<ProductCategory>,
    onProductClick: (String) -> Unit,
    onSeeAll: () -> Unit,
    emptyMessage: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
        SectionHeader(title, onSeeAll)
        if (products.isEmpty()) {
            Text(
                emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(AutoShopSpacing.medium)) {
                items(products, key = Product::id) { product ->
                    ProductCard(
                        product = product,
                        categoryName = categories
                            .firstOrNull { it.id == product.categoryId }
                            ?.name
                            ?: "Danh mục không khả dụng",
                        onClick = { onProductClick(product.id) },
                        modifier = Modifier.width(176.dp)
                    )
                }
            }
        }
    }
}

private const val MAX_HOME_PRODUCTS = 8
private const val PROMOTION_SLIDE_INTERVAL_MILLIS = 5_000L

@Composable
private fun PromotionCarousel(onOpenCatalog: () -> Unit) {
    val promotions = listOf(
        "Mua sắm phụ tùng dễ dàng" to "Tìm nhanh sản phẩm theo danh mục và thương hiệu.",
        "Miễn phí vận chuyển" to "Đơn hàng từ 500.000đ được miễn phí giao hàng.",
        "Chọn sản phẩm nổi bật" to "Khám phá các phụ tùng và phụ kiện đang kinh doanh."
    )
    val pagerState = rememberPagerState(pageCount = { promotions.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(PROMOTION_SLIDE_INTERVAL_MILLIS)
            pagerState.animateScrollToPage((pagerState.currentPage + 1) % promotions.size)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(AutoShopSpacing.small)) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = AutoShopSpacing.small,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val (title, subtitle) = promotions[page]
            AutomotiveBanner(
                title = title,
                subtitle = subtitle,
                onClick = onOpenCatalog,
                secondary = page == 1,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(promotions.size) { page ->
                Surface(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (pagerState.currentPage == page) 9.dp else 7.dp),
                    shape = CircleShape,
                    color = if (pagerState.currentPage == page) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                ) {}
            }
        }
    }
}
