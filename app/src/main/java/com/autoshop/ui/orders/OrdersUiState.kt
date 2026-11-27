package com.autoshop.ui.orders

import com.autoshop.repository.OrderDetailsState
import com.autoshop.repository.OrderFeedState
import com.autoshop.repository.OrderStatusHistoryFeedState
import com.autoshop.repository.OrderUpdateError

data class OrdersUiState(
    val feed: OrderFeedState = OrderFeedState.Loading,
    val details: OrderDetailsState = OrderDetailsState.Loading,
    val statusHistory: OrderStatusHistoryFeedState = OrderStatusHistoryFeedState.Loading,
    val isUpdatingStatus: Boolean = false,
    val updateError: OrderUpdateError? = null,
    val statusUpdated: Boolean = false
)
