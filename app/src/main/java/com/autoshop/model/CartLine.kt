package com.autoshop.model

data class CartLine(
    val productId: String,
    val quantity: Long,
    val product: Product?
) {
    val isAvailable: Boolean
        get() = product?.let { it.isActive && it.stock >= quantity } == true

    val lineTotal: Long
        get() = product?.takeIf { it.isActive }?.price?.times(quantity) ?: 0L
}
