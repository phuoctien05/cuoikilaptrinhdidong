package com.autoshop.ui.customer.viewmodel

import com.autoshop.model.CartLine
import com.autoshop.repository.CartError

data class CartUiState(
    val items: List<CartLine> = emptyList(),
    val isLoading: Boolean = true,
    val error: CartError? = null,
    val isMutating: Boolean = false,
    val actionError: CartError? = null,
    val successMessage: String? = null
)
