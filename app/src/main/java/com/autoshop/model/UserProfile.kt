package com.autoshop.model

data class UserProfile(
    val uid: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val address: Address,
    val role: UserRole
)
