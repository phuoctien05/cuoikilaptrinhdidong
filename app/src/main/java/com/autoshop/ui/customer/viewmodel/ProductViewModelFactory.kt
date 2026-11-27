package com.autoshop.ui.customer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.autoshop.repository.ProductImageRepository
import com.autoshop.repository.ProductRepository

class ProductViewModelFactory(
    private val productRepository: ProductRepository,
    private val imageRepository: ProductImageRepository,
    private val includeInactive: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            return ProductViewModel(
                productRepository = productRepository,
                imageRepository = imageRepository,
                includeInactive = includeInactive
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
