package com.example.ecommerceapp.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.repository.AddressRepository
import com.example.ecommerceapp.domain.repository.CartRepository
import com.example.ecommerceapp.domain.repository.OrderRepository
import com.example.ecommerceapp.domain.repository.VoucherRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CheckoutViewModelFactory(
    private val cartRepository: CartRepository,
    private val addressRepository: AddressRepository,
    private val orderRepository: OrderRepository,
    private val voucherRepository: VoucherRepository,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CheckoutViewModel::class.java)) {
            return CheckoutViewModel(
                cartRepository = cartRepository,
                addressRepository = addressRepository,
                orderRepository = orderRepository,
                voucherRepository = voucherRepository,
                firestore = firestore,
                auth = auth
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
