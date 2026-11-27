package com.autoshop.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductSectionsTest {
    private val products = listOf(
        product(id = "older-featured", isFeatured = true, createdAtMillis = 100L),
        product(id = "newest", isFeatured = false, createdAtMillis = 300L),
        product(id = "new-featured", isFeatured = true, createdAtMillis = 200L)
    )

    @Test
    fun featuredSectionOnlyIncludesFlaggedProducts() {
        assertEquals(
            listOf("older-featured", "new-featured"),
            featuredProducts(products).map(Product::id)
        )
    }

    @Test
    fun newestSectionSortsByCreationTimeDescendingAndHonorsLimit() {
        assertEquals(
            listOf("newest", "new-featured"),
            newestProducts(products, limit = 2).map(Product::id)
        )
    }

    @Test
    fun bestSellingSectionSortsBySoldCountAndOmitsNeverSoldProducts() {
        val result = bestSellingProducts(
            listOf(
                products[0].copy(soldCount = 2L),
                products[1].copy(soldCount = 0L),
                products[2].copy(soldCount = 5L)
            )
        )

        assertEquals(listOf("new-featured", "older-featured"), result.map(Product::id))
    }

    private fun product(
        id: String,
        isFeatured: Boolean,
        createdAtMillis: Long
    ) = Product(
        id = id,
        name = id,
        description = "",
        price = 100L,
        imageUrl = "",
        categoryId = "category",
        stock = 1L,
        brand = "",
        isActive = true,
        isFeatured = isFeatured,
        createdAtMillis = createdAtMillis
    )
}
