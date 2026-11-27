package com.autoshop.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTotalsTest {
    @Test
    fun checkoutAddsShippingUntilFreeShippingThreshold() {
        assertEquals(30_000L, calculateCheckoutTotals(499_999L).shippingFee)
        assertEquals(0L, calculateCheckoutTotals(500_000L).shippingFee)
        assertEquals(529_999L, calculateCheckoutTotals(499_999L).total)
    }

    @Test
    fun totalUsesCurrentProductPriceAndQuantity() {
        val line = cartLine(
            quantity = 3,
            product = product(price = 125_000, stock = 4, isActive = true)
        )

        assertEquals(375_000L, calculateCartTotal(listOf(line)))
    }

    @Test
    fun inactiveProductDoesNotContributeToCartTotal() {
        val line = cartLine(
            quantity = 2,
            product = product(price = 125_000, stock = 4, isActive = false)
        )

        assertEquals(0L, calculateCartTotal(listOf(line)))
        assertFalse(line.isAvailable)
    }

    @Test
    fun quantityCannotIncreaseBeyondAvailableStock() {
        val line = cartLine(
            quantity = 2,
            product = product(price = 125_000, stock = 2, isActive = true)
        )

        assertFalse(line.canIncrease())
        assertTrue(
            cartLine(
                quantity = 1,
                product = product(price = 125_000, stock = 2, isActive = true)
            ).canIncrease()
        )
    }

    private fun cartLine(quantity: Long, product: Product) =
        CartLine(productId = "part", quantity = quantity, product = product)

    private fun product(price: Long, stock: Long, isActive: Boolean) = Product(
        id = "part",
        name = "Phụ tùng",
        description = "",
        price = price,
        imageUrl = "",
        categoryId = "category",
        stock = stock,
        brand = "",
        isActive = isActive
    )
}
