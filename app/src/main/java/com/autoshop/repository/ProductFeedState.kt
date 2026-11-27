package com.autoshop.repository

import com.autoshop.model.Product
import com.autoshop.model.ProductCategory

sealed interface ProductFeedState {
    data object Loading : ProductFeedState
    data class Success(val products: List<Product>) : ProductFeedState
    data class Failure(val error: ProductError) : ProductFeedState
}

sealed interface CategoryFeedState {
    data object Loading : CategoryFeedState
    data class Success(val categories: List<ProductCategory>) : CategoryFeedState
    data class Failure(val error: ProductError) : CategoryFeedState
}

sealed interface ProductOperationResult {
    data object Success : ProductOperationResult
    data class Failure(val error: ProductError) : ProductOperationResult
}

sealed interface ImageUploadResult {
    data class Success(val imageUrl: String) : ImageUploadResult
    data class Failure(val error: ProductError) : ImageUploadResult
}
