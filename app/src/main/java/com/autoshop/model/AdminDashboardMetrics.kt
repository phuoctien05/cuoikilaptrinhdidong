package com.autoshop.model

data class AdminDashboardMetrics(
    val totalProducts: Int,
    val activeProducts: Int,
    val lowStockProducts: Int,
    val outOfStockProducts: Int,
    val totalOrders: Int,
    val pendingOrders: Int,
    val completedRevenue: Long
)

fun calculateAdminDashboardMetrics(
    products: List<Product>,
    orders: List<PurchaseOrder>
): AdminDashboardMetrics {
    val completedRevenue = orders
        .asSequence()
        .filter { it.status == OrderStatus.COMPLETED }
        .fold(0L) { total, order ->
            if (Long.MAX_VALUE - total < order.total) {
                Long.MAX_VALUE
            } else {
                total + order.total
            }
        }

    return AdminDashboardMetrics(
        totalProducts = products.size,
        activeProducts = products.count(Product::isActive),
        lowStockProducts = products.count { it.isActive && it.stock in 1L..5L },
        outOfStockProducts = products.count { it.isActive && it.stock == 0L },
        totalOrders = orders.size,
        pendingOrders = orders.count { it.status == OrderStatus.PENDING },
        completedRevenue = completedRevenue
    )
}
