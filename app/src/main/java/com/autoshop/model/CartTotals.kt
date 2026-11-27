package com.autoshop.model

fun calculateCartTotal(items: List<CartLine>): Long =
    items.fold(0L) { total, item ->
        Math.addExact(total, item.lineTotal)
    }

fun CartLine.canIncrease(): Boolean =
    product?.let { isAvailable && quantity < it.stock } == true
