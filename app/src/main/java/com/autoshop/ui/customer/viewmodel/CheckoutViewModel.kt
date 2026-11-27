package com.autoshop.ui.customer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoshop.model.CheckoutDetails
import com.autoshop.repository.OrderRepository
import com.autoshop.repository.PlaceOrderResult
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CheckoutViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState = _uiState.asStateFlow()
    private var requestId: String? = null

    fun placeOrder(details: CheckoutDetails) {
        if (_uiState.value.isSubmitting || _uiState.value.placedOrder != null) return
        val stableRequestId = requestId ?: UUID.randomUUID().toString().also {
            requestId = it
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = orderRepository.placeOrder(details, stableRequestId)) {
                is PlaceOrderResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, placedOrder = result.order)
                }
                is PlaceOrderResult.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, error = result.error)
                }
            }
        }
    }
}
