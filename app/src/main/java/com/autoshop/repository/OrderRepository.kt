package com.autoshop.repository

import com.autoshop.model.CheckoutDetails
import com.autoshop.model.OrderStatus
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun placeOrder(details: CheckoutDetails, requestId: String): PlaceOrderResult

    fun observeCustomerOrders(userId: String): Flow<OrderFeedState>

    fun observeAdminOrders(): Flow<OrderFeedState>

    fun observeOrder(orderId: String): Flow<OrderDetailsState>

    fun observeOrderStatusHistory(orderId: String): Flow<OrderStatusHistoryFeedState>

    suspend fun updateStatus(orderId: String, status: OrderStatus): OrderUpdateResult
}

data class PlacedOrder(
    val orderId: String,
    val total: Long
)

sealed interface PlaceOrderResult {
    data class Success(val order: PlacedOrder) : PlaceOrderResult
    data class Failure(val error: CheckoutError) : PlaceOrderResult
}

enum class CheckoutError {
    AUTH_REQUIRED,
    INVALID_DETAILS,
    EMPTY_CART,
    INVALID_CART,
    PRODUCT_UNAVAILABLE,
    OUT_OF_STOCK,
    PERMISSION_DENIED,
    NETWORK,
    SERVER,
    UNKNOWN
}
