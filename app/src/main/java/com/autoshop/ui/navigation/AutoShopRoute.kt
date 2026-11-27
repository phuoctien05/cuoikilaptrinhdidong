package com.autoshop.ui.navigation

object AutoShopRoute {
    const val Login = "login"
    const val Register = "register"
    const val ForgotPassword = "forgot-password"
    const val CustomerHome = "customer/home"
    const val CustomerCatalog = "customer/catalog"
    const val CustomerVehicleSearch = "customer/vehicle-search"
    const val CustomerCart = "customer/cart"
    const val CustomerCheckout = "customer/checkout"
    const val CustomerOrders = "customer/orders"
    const val CustomerProductDetails = "customer/product/{productId}"
    const val CustomerOrderDetails = "customer/order/{orderId}"
    const val CustomerProfile = "customer/profile"
    const val AdminDashboard = "admin/dashboard"
    const val AdminProducts = "admin/products"
    const val AdminOrders = "admin/orders"
    const val StaffCustomers = "staff/customers"
    const val AdminOrderDetails = "admin/order/{orderId}"

    fun customerProductDetails(productId: String): String =
        "customer/product/$productId"

    fun customerOrderDetails(orderId: String): String =
        "customer/order/$orderId"

    fun adminOrderDetails(orderId: String): String =
        "admin/order/$orderId"
}
