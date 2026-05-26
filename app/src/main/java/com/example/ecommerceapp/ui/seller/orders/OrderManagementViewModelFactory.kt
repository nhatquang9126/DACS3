package com.example.ecommerceapp.ui.seller.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.example.ecommerceapp.domain.usecase.seller.GetSellerOrdersUseCase

class OrderManagementViewModelFactory(
    private val getSellerOrdersUseCase: GetSellerOrdersUseCase,
    private val sellerRepository: SellerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderManagementViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrderManagementViewModel(getSellerOrdersUseCase, sellerRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
