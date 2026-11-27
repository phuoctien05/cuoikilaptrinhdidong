package com.autoshop.repository

import com.autoshop.model.OrderStatusHistoryEntry
import com.autoshop.model.PurchaseOrder

sealed interface OrderFeedState {
    data object Loading : OrderFeedState
    data class Success(val orders: List<PurchaseOrder>) : OrderFeedState
    data class Failure(val error: OrderReadError) : OrderFeedState
}

sealed interface OrderDetailsState {
    data object Loading : OrderDetailsState
    data class Success(val order: PurchaseOrder) : OrderDetailsState
    data class Failure(val error: OrderReadError) : OrderDetailsState
}

sealed interface OrderStatusHistoryFeedState {
    data object Loading : OrderStatusHistoryFeedState
    data class Success(val entries: List<OrderStatusHistoryEntry>) : OrderStatusHistoryFeedState
    data class Failure(val error: OrderReadError) : OrderStatusHistoryFeedState
}

enum class OrderReadError {
    NOT_FOUND,
    PERMISSION_DENIED,
    NETWORK,
    INVALID_ORDER_DATA,
    UNKNOWN
}

enum class OrderUpdateError {
    AUTH_REQUIRED,
    PERMISSION_DENIED,
    NOT_FOUND,
    INVALID_TRANSITION,
    NETWORK,
    SERVER,
    UNKNOWN
}

sealed interface OrderUpdateResult {
    data object Success : OrderUpdateResult
    data class Failure(val error: OrderUpdateError) : OrderUpdateResult
}
