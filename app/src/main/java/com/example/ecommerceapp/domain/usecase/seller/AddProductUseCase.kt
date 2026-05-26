package com.example.ecommerceapp.domain.usecase.seller

import android.net.Uri
import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.domain.repository.SellerRepository

class AddProductUseCase(private val repository: SellerRepository) {
    suspend operator fun invoke(product: Product, images: List<Uri>): Result<Unit> {
        if (product.name.isBlank()) return Result.failure(Exception("Tên sản phẩm không được để trống"))
        if (product.newPrice <= 0) return Result.failure(Exception("Giá sản phẩm phải lớn hơn 0"))
        if (images.isEmpty()) return Result.failure(Exception("Cần ít nhất một ảnh sản phẩm"))
        return repository.addProduct(product, images)
    }
}
