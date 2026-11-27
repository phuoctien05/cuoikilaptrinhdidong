package com.autoshop.model

data class ProductDraft(
    val id: String?,
    val name: String,
    val description: String,
    val price: Long,
    val imageUrl: String,
    val categoryId: String,
    val stock: Long,
    val brand: String,
    val isActive: Boolean,
    val isFeatured: Boolean = false,
    val imageUrls: List<String> = listOf(imageUrl),
    val originalPrice: Long? = null,
    val specifications: Map<String, String> = emptyMap(),
    val vehicleFitments: List<VehicleFitment> = emptyList()
)
