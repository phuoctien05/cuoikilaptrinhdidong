package com.autoshop.repository

import com.autoshop.model.CartLine

sealed interface CartFeedState {
    data object Loading : CartFeedState
    data class Success(val items: List<CartLine>) : CartFeedState
    data class Failure(val error: CartError) : CartFeedState
}

sealed interface CartOperationResult {
    data object Success : CartOperationResult
    data class Failure(val error: CartError) : CartOperationResult
}
