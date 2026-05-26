package com.example.ecommerceapp.ui.seller.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.usecase.seller.GetSellerAnalyticsUseCase
import com.example.ecommerceapp.domain.usecase.seller.GetShopInfoUseCase
import com.example.ecommerceapp.domain.usecase.seller.UpdateShopUseCase

class SellerDashboardViewModelFactory(
    private val getShopInfoUseCase: GetShopInfoUseCase,
    private val getSellerAnalyticsUseCase: GetSellerAnalyticsUseCase,
    private val updateShopUseCase: UpdateShopUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SellerDashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SellerDashboardViewModel(
                getShopInfoUseCase,
                getSellerAnalyticsUseCase,
                updateShopUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
