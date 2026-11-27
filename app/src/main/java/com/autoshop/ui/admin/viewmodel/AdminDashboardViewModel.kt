package com.autoshop.ui.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autoshop.repository.OrderFeedState
import com.autoshop.repository.OrderRepository
import com.autoshop.repository.ProductFeedState
import com.autoshop.repository.ProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val products: ProductFeedState = ProductFeedState.Loading,
    val orders: OrderFeedState = OrderFeedState.Loading
)

class AdminDashboardViewModel(
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState = _uiState.asStateFlow()
    private var productObservation: Job? = null
    private var orderObservation: Job? = null

    init {
        observeDashboardData()
    }

    fun retry() {
        observeDashboardData()
    }

    private fun observeDashboardData() {
        productObservation?.cancel()
        orderObservation?.cancel()
        productObservation = viewModelScope.launch {
            productRepository.observeProducts(includeInactive = true).collect { result ->
                _uiState.update { it.copy(products = result) }
            }
        }
        orderObservation = viewModelScope.launch {
            orderRepository.observeAdminOrders().collect { result ->
                _uiState.update { it.copy(orders = result) }
            }
        }
    }
}
