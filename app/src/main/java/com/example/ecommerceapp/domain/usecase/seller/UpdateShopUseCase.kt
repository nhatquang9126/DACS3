package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.model.Shop
import com.example.ecommerceapp.domain.repository.SellerRepository

class UpdateShopUseCase(private val repository: SellerRepository) {
    suspend operator fun invoke(shop: Shop): Result<Unit> {
        return repository.updateShopInfo(shop)
    }
}
