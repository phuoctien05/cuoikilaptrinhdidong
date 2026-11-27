package com.autoshop.model

data class OrderStatusHistoryEntry(
    val id: String,
    val from: OrderStatus,
    val to: OrderStatus,
    val changedBy: String,
    val changedAtMillis: Long
)
