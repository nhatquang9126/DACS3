package com.example.ecommerceapp.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.*
import com.example.ecommerceapp.domain.repository.AdminRepository
import com.example.ecommerceapp.domain.repository.AdminStats
import com.example.ecommerceapp.domain.repository.Category
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AdminUiState(
    val stats: AdminStats = AdminStats(),
    val products: List<Product> = emptyList(),
    val orders: List<Order> = emptyList(),
    val users: List<User> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AdminViewModel(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        refreshDashboard()
        observeData()
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            adminRepository.getDashboardStats().fold(
                onSuccess = { stats ->
                    _uiState.update { it.copy(stats = stats, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
            )
        }
    }

    private fun observeData() {
        adminRepository.getAllProducts().onEach { products ->
            _uiState.update { it.copy(products = products) }
        }.launchIn(viewModelScope)

        adminRepository.getAllOrders().onEach { orders ->
            _uiState.update { it.copy(orders = orders) }
        }.launchIn(viewModelScope)

        adminRepository.getAllUsers().onEach { users ->
            _uiState.update { it.copy(users = users) }
        }.launchIn(viewModelScope)

        adminRepository.getAllCategories().onEach { categories ->
            _uiState.update { it.copy(categories = categories) }
        }.launchIn(viewModelScope)
    }

    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            adminRepository.updateOrderStatus(orderId, status)
        }
    }

    fun updateUserStatus(userId: String, isActive: Boolean) {
        viewModelScope.launch {
            adminRepository.updateUserStatus(userId, isActive)
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            adminRepository.deleteProduct(productId)
        }
    }
}
