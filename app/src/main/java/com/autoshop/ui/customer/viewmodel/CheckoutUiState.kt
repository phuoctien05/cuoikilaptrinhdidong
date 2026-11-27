package com.autoshop.ui.customer.viewmodel

import com.autoshop.repository.CheckoutError
import com.autoshop.repository.PlacedOrder

data class CheckoutUiState(
    val isSubmitting: Boolean = false,
    val error: CheckoutError? = null,
    val placedOrder: PlacedOrder? = null
)
