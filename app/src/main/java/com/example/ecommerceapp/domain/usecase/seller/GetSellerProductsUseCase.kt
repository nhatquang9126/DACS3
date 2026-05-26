package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.domain.repository.SellerRepository
import kotlinx.coroutines.flow.Flow

class GetSellerProductsUseCase(private val repository: SellerRepository) {
    operator fun invoke(shopId: String): Flow<List<Product>> {
        return repository.getSellerProducts(shopId)
    }
}
