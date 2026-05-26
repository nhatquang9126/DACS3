package com.example.ecommerceapp.ui.orderhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.domain.repository.OrderRepository
import com.google.firebase.auth.FirebaseAuth

class OrderHistoryViewModelFactory(
    private val repository: OrderRepository,
    private val productRepository: ProductRepository,
    private val auth: FirebaseAuth
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderHistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OrderHistoryViewModel(repository, productRepository, auth) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
