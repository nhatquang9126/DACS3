package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.model.Order
import com.example.ecommerceapp.domain.repository.SellerRepository
import kotlinx.coroutines.flow.Flow

class GetSellerOrdersUseCase(private val repository: SellerRepository) {
    operator fun invoke(shopId: String): Flow<List<Order>> {
        return repository.getSellerOrders(shopId)
    }
}
