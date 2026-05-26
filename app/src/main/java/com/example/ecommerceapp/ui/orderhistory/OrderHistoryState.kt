package com.example.ecommerceapp.ui.orderhistory

import com.example.ecommerceapp.ui.orderhistory.models.OrderModel
import com.example.ecommerceapp.ui.orderhistory.models.OrderStatus

data class OrderHistoryUiState(
    val orders: List<OrderModel> = emptyList(),
    val currentTab: OrderStatus = OrderStatus.ALL,
    val searchQuery: String = "",
    val isSearching: Boolean = false,
    val isLoading: Boolean = true,
    val isPaginating: Boolean = false,
    val hasMore: Boolean = true,
    val badges: Map<OrderStatus, Int> = emptyMap(),
    val orderIdToConfirm: String? = null,
    val error: String? = null // Thêm trường error để quản lý lỗi
)

sealed class OrderHistoryEvent {
    data class OnTabSelected(val status: OrderStatus) : OrderHistoryEvent()
    data class OnSearchQueryChanged(val query: String) : OrderHistoryEvent()
    object ToggleSearch : OrderHistoryEvent()
    object LoadMore : OrderHistoryEvent()
    object Refresh : OrderHistoryEvent()

    data class OnClickConfirmReceive(val orderId: String) : OrderHistoryEvent()
    object OnDismissConfirmDialog : OrderHistoryEvent()
    data class OnSubmitConfirmReceive(val orderId: String) : OrderHistoryEvent()

    data class OnRepurchase(val orderId: String) : OrderHistoryEvent()
    
    data class OnRateOrder(
        val orderId: String, 
        val rating: Int, 
        val comment: String
    ) : OrderHistoryEvent()

    data class OnViewCancelDetails(val orderId: String) : OrderHistoryEvent()
    data class OnCancelOrder(val orderId: String) : OrderHistoryEvent()
}
