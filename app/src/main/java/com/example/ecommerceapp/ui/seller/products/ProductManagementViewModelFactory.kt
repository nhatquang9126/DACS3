package com.example.ecommerceapp.ui.seller.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.example.ecommerceapp.domain.usecase.seller.AddProductUseCase
import com.example.ecommerceapp.domain.usecase.seller.GetSellerProductsUseCase

class ProductManagementViewModelFactory(
    private val getSellerProductsUseCase: GetSellerProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val sellerRepository: SellerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductManagementViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductManagementViewModel(
                getSellerProductsUseCase,
                addProductUseCase,
                sellerRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
