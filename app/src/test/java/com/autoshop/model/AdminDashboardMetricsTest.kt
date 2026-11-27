package com.autoshop.model

import org.junit.Assert.assertEquals
import org.junit.Test

class AdminDashboardMetricsTest {
    @Test
    fun metricsCountProductsOrdersAndOnlyCompletedRevenue() {
        val metrics = calculateAdminDashboardMetrics(
            products = listOf(product(active = true), product(active = false)),
            orders = listOf(
                order(OrderStatus.COMPLETED, total = 250_000),
                order(OrderStatus.PENDING, total = 500_000),
                order(OrderStatus.CANCELLED, total = 125_000)
            )
        )

        assertEquals(2, metrics.totalProducts)
        assertEquals(1, metrics.activeProducts)
        assertEquals(1, metrics.lowStockProducts)
        assertEquals(0, metrics.outOfStockProducts)
        assertEquals(3, metrics.totalOrders)
        assertEquals(1, metrics.pendingOrders)
        assertEquals(250_000L, metrics.completedRevenue)
    }

    @Test
    fun completedRevenueSaturatesInsteadOfOverflowing() {
        val metrics = calculateAdminDashboardMetrics(
            products = emptyList(),
            orders = listOf(
                order(OrderStatus.COMPLETED, Long.MAX_VALUE),
                order(OrderStatus.COMPLETED, 1)
            )
        )

        assertEquals(Long.MAX_VALUE, metrics.completedRevenue)
    }

    @Test
    fun inventoryMetricsOnlyCountActiveProductsAtThresholds() {
        val metrics = calculateAdminDashboardMetrics(
            products = listOf(
                product(active = true, stock = 0),
                product(active = true, stock = 5),
                product(active = true, stock = 6),
                product(active = false, stock = 1)
            ),
            orders = emptyList()
        )

        assertEquals(1, metrics.lowStockProducts)
        assertEquals(1, metrics.outOfStockProducts)
    }

    private fun product(active: Boolean, stock: Long = 1) = Product(
        id = "part-$active-$stock",
        name = "Phụ tùng",
        description = "",
        price = 100,
        imageUrl = "",
        categoryId = "category",
        stock = stock,
        brand = "",
        isActive = active
    )

    private fun order(status: OrderStatus, total: Long) = PurchaseOrder(
        id = status.value,
        userId = "customer",
        customerName = "Customer",
        recipientName = "Recipient",
        phone = "0900000000",
        address = "Address",
        note = "",
        items = emptyList(),
        total = total,
        status = status,
        createdAtMillis = 0
    )
}
