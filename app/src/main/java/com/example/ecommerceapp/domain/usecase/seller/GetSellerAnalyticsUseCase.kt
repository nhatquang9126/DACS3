package com.example.ecommerceapp.domain.usecase.seller

import com.example.ecommerceapp.domain.repository.SellerAnalytics
import com.example.ecommerceapp.domain.repository.SellerRepository

class GetSellerAnalyticsUseCase(private val repository: SellerRepository) {
    suspend operator fun invoke(shopId: String): Result<SellerAnalytics> {
        return repository.getSellerAnalytics(shopId)
    }
}
