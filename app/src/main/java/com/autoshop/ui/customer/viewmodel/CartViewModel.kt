package com.autoshop.ui.customer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoshop.repository.CartError
import com.autoshop.repository.CartFeedState
import com.autoshop.repository.CartOperationResult
import com.autoshop.repository.CartRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(
    private val userId: String,
    private val cartRepository: CartRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CartUiState())
    val uiState = _uiState.asStateFlow()
    private var observation: Job? = null

    init {
        observeCart()
    }

    fun addOne(productId: String) {
        performMutation("Đã thêm vào giỏ hàng.") {
            cartRepository.addOne(userId, productId)
        }
    }

    fun setQuantity(productId: String, quantity: Long) {
        performMutation("Đã cập nhật số lượng.") {
            cartRepository.setQuantity(userId, productId, quantity)
        }
    }

    fun remove(productId: String) {
        performMutation("Đã xóa sản phẩm khỏi giỏ.") {
            cartRepository.remove(userId, productId)
        }
    }

    fun retry() {
        observeCart()
    }

    private fun observeCart() {
        observation?.cancel()
        observation = viewModelScope.launch {
            cartRepository.observeCart(userId).collect { result ->
                when (result) {
                    CartFeedState.Loading ->
                        _uiState.update { it.copy(isLoading = true, error = null) }
                    is CartFeedState.Success ->
                        _uiState.update {
                            it.copy(
                                items = result.items,
                                isLoading = false,
                                error = null
                            )
                        }
                    is CartFeedState.Failure ->
                        _uiState.update {
                            it.copy(isLoading = false, error = result.error)
                        }
                }
            }
        }
    }

    private fun performMutation(
        successMessage: String,
        operation: suspend () -> CartOperationResult
    ) {
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isMutating = true, actionError = null, successMessage = null)
            }
            when (val result = operation()) {
                CartOperationResult.Success -> _uiState.update {
                    it.copy(
                        isMutating = false,
                        successMessage = successMessage,
                        actionError = null
                    )
                }
                is CartOperationResult.Failure -> _uiState.update {
                    it.copy(
                        isMutating = false,
                        actionError = result.error,
                        successMessage = null
                    )
                }
            }
        }
    }
}
