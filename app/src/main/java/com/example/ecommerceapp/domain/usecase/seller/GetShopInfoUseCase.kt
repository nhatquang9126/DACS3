package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.model.Shop
import com.example.ecommerceapp.domain.repository.SellerRepository
import kotlinx.coroutines.flow.Flow

class GetShopInfoUseCase(private val repository: SellerRepository) {
    operator fun invoke(ownerId: String): Flow<Shop?> {
        return repository.getShopInfo(ownerId)
    }
}
