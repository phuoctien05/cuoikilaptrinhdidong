package com.autoshop.repository

import kotlinx.coroutines.flow.Flow

interface CartRepository {
    fun observeCart(userId: String): Flow<CartFeedState>

    suspend fun addOne(userId: String, productId: String): CartOperationResult

    suspend fun setQuantity(
        userId: String,
        productId: String,
        quantity: Long
    ): CartOperationResult

    suspend fun remove(userId: String, productId: String): CartOperationResult
}
