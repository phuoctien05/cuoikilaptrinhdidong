package com.autoshop.model

fun featuredProducts(products: List<Product>, limit: Int = 8): List<Product> =
    products.asSequence()
        .filter(Product::isFeatured)
        .take(limit.coerceAtLeast(0))
        .toList()

fun newestProducts(products: List<Product>, limit: Int = 8): List<Product> =
    products.sortedByDescending(Product::createdAtMillis)
        .take(limit.coerceAtLeast(0))

fun bestSellingProducts(products: List<Product>, limit: Int = 8): List<Product> =
    products.asSequence()
        .filter { it.soldCount > 0L }
        .sortedWith(
            compareByDescending<Product> { it.soldCount }
                .thenByDescending(Product::createdAtMillis)
        )
        .take(limit.coerceAtLeast(0))
        .toList()
