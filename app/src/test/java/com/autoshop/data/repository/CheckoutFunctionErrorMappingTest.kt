package com.autoshop.data.repository

import com.autoshop.repository.CheckoutError
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckoutFunctionErrorMappingTest {
    @Test
    fun failedPreconditionUsesItsReasonInsteadOfAssumingProductUnavailable() {
        assertEquals(
            CheckoutError.EMPTY_CART,
            mapCheckoutFunctionError(
                "FAILED_PRECONDITION",
                "empty-cart"
            )
        )
        assertEquals(
            CheckoutError.PRODUCT_UNAVAILABLE,
            mapCheckoutFunctionError(
                "FAILED_PRECONDITION",
                "product-unavailable"
            )
        )
        assertEquals(
            CheckoutError.INVALID_CART,
            mapCheckoutFunctionError(
                "FAILED_PRECONDITION",
                null
            )
        )
    }

    @Test
    fun stockAndInputErrorsKeepTheirSpecificMappings() {
        assertEquals(
            CheckoutError.OUT_OF_STOCK,
            mapCheckoutFunctionError(
                "RESOURCE_EXHAUSTED",
                null
            )
        )
        assertEquals(
            CheckoutError.INVALID_DETAILS,
            mapCheckoutFunctionError(
                "INVALID_ARGUMENT",
                null
            )
        )
    }
}
