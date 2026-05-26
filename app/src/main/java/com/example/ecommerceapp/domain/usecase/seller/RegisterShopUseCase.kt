package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.model.Shop
import com.example.ecommerceapp.domain.repository.SellerRepository

class RegisterShopUseCase(private val repository: SellerRepository) {
    suspend operator fun invoke(shop: Shop): Result<Unit> {
        if (shop.name.isBlank()) return Result.failure(Exception("Tên shop không được để trống"))
        if (shop.address.isBlank()) return Result.failure(Exception("Địa chỉ không được để trống"))
        if (shop.phoneNumber.isBlank()) return Result.failure(Exception("Số điện thoại không được để trống"))
        return repository.registerShop(shop)
    }
}
