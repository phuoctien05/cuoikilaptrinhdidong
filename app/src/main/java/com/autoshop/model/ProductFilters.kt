package com.autoshop.model

fun filterProducts(
    products: List<Product>,
    searchQuery: String,
    categoryId: String?,
    brand: String? = null,
    minimumPrice: Long? = null,
    maximumPrice: Long? = null,
    sortOrder: ProductSortOrder = ProductSortOrder.DEFAULT
): List<Product> {
    val normalizedQuery = searchQuery.trim()

    val filtered = products.filter { product ->
        (categoryId == null || product.categoryId == categoryId) &&
            (brand == null || product.brand.equals(brand, ignoreCase = true)) &&
            (minimumPrice == null || product.price >= minimumPrice) &&
            (maximumPrice == null || product.price <= maximumPrice) &&
            (normalizedQuery.isEmpty() ||
                product.name.contains(normalizedQuery, ignoreCase = true) ||
                product.brand.contains(normalizedQuery, ignoreCase = true) ||
                product.description.contains(normalizedQuery, ignoreCase = true))
    }

    return when (sortOrder) {
        ProductSortOrder.DEFAULT -> filtered
        ProductSortOrder.NAME -> filtered.sortedBy { it.name.lowercase() }
        ProductSortOrder.PRICE_LOW_TO_HIGH -> filtered.sortedBy(Product::price)
        ProductSortOrder.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending(Product::price)
        ProductSortOrder.NEWEST -> filtered.sortedByDescending(Product::createdAtMillis)
    }
}

enum class ProductSortOrder(val label: String) {
    DEFAULT("Mặc định"),
    NEWEST("Mới nhất"),
    PRICE_LOW_TO_HIGH("Giá tăng dần"),
    PRICE_HIGH_TO_LOW("Giá giảm dần"),
    NAME("Tên A–Z")
}
