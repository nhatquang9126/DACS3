package com.example.ecommerceapp.ui.seller.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Shop
import com.example.ecommerceapp.domain.repository.SellerAnalytics
import com.example.ecommerceapp.domain.usecase.seller.GetSellerAnalyticsUseCase
import com.example.ecommerceapp.domain.usecase.seller.GetShopInfoUseCase
import com.example.ecommerceapp.domain.usecase.seller.UpdateShopUseCase
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SellerDashboardUiState(
    val shop: Shop? = null,
    val analytics: SellerAnalytics = SellerAnalytics(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isUpdateSuccess: Boolean = false
)

class SellerDashboardViewModel(
    private val getShopInfoUseCase: GetShopInfoUseCase,
    private val getSellerAnalyticsUseCase: GetSellerAnalyticsUseCase,
    private val updateShopUseCase: UpdateShopUseCase,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SellerDashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        val userId = auth.currentUser?.uid ?: return
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            getShopInfoUseCase(userId).collect { shop ->
                if (shop != null) {
                    val analyticsResult = getSellerAnalyticsUseCase(shop.id)
                    _uiState.update { 
                        it.copy(
                            shop = shop,
                            analytics = analyticsResult.getOrDefault(SellerAnalytics()),
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Không tìm thấy thông tin shop") }
                }
            }
        }
    }

    fun updateShop(shop: Shop) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            updateShopUseCase(shop).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isUpdateSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun resetUpdateStatus() {
        _uiState.update { it.copy(isUpdateSuccess = false, error = null) }
    }
}
