package com.example.ecommerceapp.ui.orderhistory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.domain.model.Order
import com.example.ecommerceapp.domain.model.Review
import com.example.ecommerceapp.domain.repository.OrderRepository
import com.example.ecommerceapp.ui.orderhistory.models.OrderItem
import com.example.ecommerceapp.ui.orderhistory.models.OrderModel
import com.example.ecommerceapp.ui.orderhistory.models.OrderStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class OrderHistoryViewModel(
    private val repository: OrderRepository,
    private val productRepository: ProductRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _currentTab = MutableStateFlow(OrderStatus.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _isSearching = MutableStateFlow(false)
    private val _orderIdToConfirm = MutableStateFlow<String?>(null)
    
    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent = _errorEvent.asSharedFlow()

    private val authStateFlow = callbackFlow<FirebaseUser?> {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.onStart { emit(auth.currentUser) }

    val uiState: StateFlow<OrderHistoryUiState> = authStateFlow.flatMapLatest { user ->
        if (user == null) {
            flowOf(OrderHistoryUiState(isLoading = false))
        } else {
            combine(
                repository.getUserOrders(user.uid, null).catch { emit(emptyList()) },
                _currentTab,
                _searchQuery,
                _isSearching,
                _orderIdToConfirm
            ) { orders, tab, query, searching, confirmId ->
                val orderModels = orders.map { it.toOrderModel() }
                
                val filteredByTab = if (tab == OrderStatus.ALL) orderModels else orderModels.filter { it.status == tab }

                val finalFiltered = if (query.isBlank()) filteredByTab else {
                    filteredByTab.filter { 
                        it.id.contains(query, ignoreCase = true) || 
                        it.items.any { item -> item.name.contains(query, ignoreCase = true) } ||
                        it.shopName.contains(query, ignoreCase = true)
                    }
                }
                
                OrderHistoryUiState(
                    orders = finalFiltered.sortedByDescending { it.timestamp },
                    currentTab = tab,
                    searchQuery = query,
                    isSearching = searching,
                    isLoading = false,
                    badges = calculateBadges(orderModels),
                    orderIdToConfirm = confirmId
                )
            }.onStart { emit(OrderHistoryUiState(isLoading = true, currentTab = _currentTab.value)) }
        }
    }.catch { e ->
        Log.e("ORDER_DEBUG", "Critical UI Flow error: ${e.message}")
        emit(OrderHistoryUiState(isLoading = false, error = e.message))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OrderHistoryUiState(isLoading = true))

    fun onEvent(event: OrderHistoryEvent) {
        when (event) {
            is OrderHistoryEvent.OnTabSelected -> _currentTab.value = event.status
            is OrderHistoryEvent.OnSearchQueryChanged -> _searchQuery.value = event.query
            is OrderHistoryEvent.ToggleSearch -> {
                _isSearching.value = !_isSearching.value
                if (!_isSearching.value) _searchQuery.value = ""
            }
            is OrderHistoryEvent.OnClickConfirmReceive -> _orderIdToConfirm.value = event.orderId
            OrderHistoryEvent.OnDismissConfirmDialog -> _orderIdToConfirm.value = null
            is OrderHistoryEvent.OnSubmitConfirmReceive -> {
                viewModelScope.launch {
                    try {
                        // Cập nhật thành COMPLETED để kích hoạt logic thanh toán COD trong Repository
                        repository.updateOrderStatus(event.orderId, "COMPLETED")
                        _orderIdToConfirm.value = null
                    } catch (e: Exception) {
                        _errorEvent.emit("Lỗi: ${e.localizedMessage}")
                    }
                }
            }
            is OrderHistoryEvent.OnRateOrder -> {
                viewModelScope.launch {
                    try {
                        val targetOrder = uiState.value.orders.find { it.id == event.orderId }
                        val firstItem = targetOrder?.items?.firstOrNull()

                        if (firstItem != null) {
                            val review = Review(
                                productId = firstItem.productId,
                                userId = auth.currentUser?.uid ?: "",
                                userName = auth.currentUser?.displayName ?: "Người dùng",
                                rating = event.rating,
                                comment = event.comment,
                                createdAt = Date()
                            )
                            productRepository.submitReview(review)
                            repository.updateOrderRating(event.orderId, true)
                            _errorEvent.emit("Đánh giá thành công!")
                        }
                    } catch (e: Exception) {
                        Log.e("ORDER_DEBUG", "Rating error: ${e.message}")
                        if (e.message?.contains("PERMISSION_DENIED") == true) {
                            _errorEvent.emit("Lỗi: Bạn không có quyền cập nhật đánh giá. Vui lòng kiểm tra Firestore Rules cho 'products' và 'reviews'.")
                        } else {
                            _errorEvent.emit("Lỗi đánh giá: ${e.localizedMessage}")
                        }
                    }
                }
            }
            else -> {}
        }
    }

    private fun Order.toOrderModel(): OrderModel {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val statusUpper = status.uppercase()
        val orderStatus = when (statusUpper) {
            "PENDING" -> OrderStatus.PENDING
            "SHIPPING", "PROCESSING", "SHIPPED", "PICKED_UP" -> OrderStatus.SHIPPING
            "DELIVERED", "COMPLETED" -> OrderStatus.COMPLETED
            "CANCELLED", "CANCELED" -> OrderStatus.CANCELLED
            else -> OrderStatus.PENDING
        }
        
        return OrderModel(
            id = id,
            shopName = items.firstOrNull()?.shopName ?: "Cửa hàng",
            items = items.map { 
                OrderItem(
                    id = it.id, 
                    productId = it.productId, 
                    name = it.name, 
                    variant = it.variant, 
                    price = it.price.toDouble(), 
                    quantity = it.quantity, 
                    imageUrl = it.imageUrl
                ) 
            },
            totalAmount = totalPrice.toDouble(),
            orderDate = sdf.format(Date(timestamp)),
            status = orderStatus,
            isDelivered = statusUpper == "DELIVERED" || statusUpper == "COMPLETED",
            isRated = isRated,
            timestamp = timestamp
        )
    }

    private fun calculateBadges(orders: List<OrderModel>): Map<OrderStatus, Int> {
        return orders.groupBy { it.status }
            .filterKeys { it == OrderStatus.PENDING || it == OrderStatus.SHIPPING }
            .mapValues { it.value.size }
    }
}
