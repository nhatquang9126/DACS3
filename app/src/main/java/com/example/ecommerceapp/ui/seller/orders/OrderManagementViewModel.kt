package com.example.ecommerceapp.ui.seller.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Order
import com.example.ecommerceapp.domain.usecase.seller.GetSellerOrdersUseCase
import com.example.ecommerceapp.domain.repository.SellerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class OrderManagementUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class OrderManagementViewModel(
    private val getSellerOrdersUseCase: GetSellerOrdersUseCase,
    private val sellerRepository: SellerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderManagementUiState())
    val uiState = _uiState.asStateFlow()

    fun loadOrders(shopId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getSellerOrdersUseCase(shopId).collect { orders ->
                _uiState.update { it.copy(orders = orders, isLoading = false) }
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            sellerRepository.updateOrderStatus(orderId, newStatus)
        }
    }
}
