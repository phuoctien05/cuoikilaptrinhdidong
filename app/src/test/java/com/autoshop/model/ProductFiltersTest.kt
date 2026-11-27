package com.autoshop.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductFiltersTest {
    private val products = listOf(
        product(id = "oil", name = "Dầu nhớt động cơ", categoryId = "care"),
        product(id = "lamp", name = "Đèn pha LED", categoryId = "lighting")
    )

    @Test
    fun searchMatchesProductNameWithoutCaseSensitivity() {
        val result = filterProducts(products, searchQuery = "ĐÈN", categoryId = null)

        assertEquals(listOf("lamp"), result.map(Product::id))
    }

    @Test
    fun categoryFilterCombinesWithNameSearch() {
        val result = filterProducts(products, searchQuery = "động cơ", categoryId = "care")

        assertEquals(listOf("oil"), result.map(Product::id))
    }

    @Test
    fun emptySearchAndCategoryReturnAllProducts() {
        val result = filterProducts(products, searchQuery = " ", categoryId = null)

        assertEquals(listOf("oil", "lamp"), result.map(Product::id))
    }

    @Test
    fun searchMatchesBrandAndDescription() {
        val result = filterProducts(
            products = listOf(
                product(id = "oil", name = "Dầu nhớt", categoryId = "care")
                    .copy(brand = "Castrol", description = "Dành cho động cơ")
            ),
            searchQuery = "castrol",
            categoryId = null
        )

        assertEquals(listOf("oil"), result.map(Product::id))
    }

    @Test
    fun priceRangeBrandAndSortCanBeCombined() {
        val result = filterProducts(
            products = listOf(
                product(id = "oil", name = "Dầu nhớt", categoryId = "care")
                    .copy(price = 200, brand = "ACME"),
                product(id = "lamp", name = "Đèn pha", categoryId = "lighting")
                    .copy(price = 100, brand = "ACME"),
                product(id = "tire", name = "Lốp xe", categoryId = "tires")
                    .copy(price = 50, brand = "Other")
            ),
            searchQuery = "",
            categoryId = null,
            brand = "ACME",
            minimumPrice = 100,
            maximumPrice = 200,
            sortOrder = ProductSortOrder.PRICE_LOW_TO_HIGH
        )

        assertEquals(listOf("lamp", "oil"), result.map(Product::id))
    }

    private fun product(id: String, name: String, categoryId: String) = Product(
        id = id,
        name = name,
        description = "",
        price = 100L,
        imageUrl = "",
        categoryId = categoryId,
        stock = 1L,
        brand = "",
        isActive = true
    )
}
