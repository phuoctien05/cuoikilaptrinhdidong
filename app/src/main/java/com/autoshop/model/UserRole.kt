package com.autoshop.model

enum class UserRole(val value: String) {
    CUSTOMER("customer"),
    ADMIN("admin"),
    ORDER_STAFF("order_staff"),
    INVENTORY_STAFF("inventory_staff"),
    CUSTOMER_SUPPORT("customer_support");

    companion object {
        fun fromValue(value: String): UserRole? =
            entries.firstOrNull { it.value == value }
    }
}
