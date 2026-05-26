package com.example.ecommerceapp.ui.seller.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.usecase.seller.RegisterShopUseCase

class ShopRegistrationViewModelFactory(
    private val registerShopUseCase: RegisterShopUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopRegistrationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopRegistrationViewModel(registerShopUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
