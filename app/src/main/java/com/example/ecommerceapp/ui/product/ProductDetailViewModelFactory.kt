package com.example.ecommerceapp.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.domain.repository.CartRepository
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.example.ecommerceapp.domain.repository.ChatRepository

class ProductDetailViewModelFactory(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val sellerRepository: SellerRepository,
    private val chatRepository: ChatRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductDetailViewModel::class.java)) {
            return ProductDetailViewModel(
                productRepository,
                cartRepository,
                sellerRepository,
                chatRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}