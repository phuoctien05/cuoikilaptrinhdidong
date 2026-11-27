package com.autoshop.model

data class CheckoutDetails(
    val recipientName: String,
    val phone: String,
    val address: String,
    val note: String
)
