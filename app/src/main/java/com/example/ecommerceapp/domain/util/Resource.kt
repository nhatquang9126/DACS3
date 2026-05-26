// File: domain/util/Resource.kt
package com.example.ecommerceapp.domain.util // Đổi lại theo package của em

/**
 * Một Sealed Class dùng để quản lý trạng thái của dữ liệu được gọi từ Network/Database.
 * Ký tự <T> (Generic) có nghĩa là class này có thể bọc bất kỳ kiểu dữ liệu nào (User, Product, List<Product>...)
 */
sealed class Resource<out T> {

    data class Success<out T>(val data: T) : Resource<T>()

    data class Error(val message: String) : Resource<Nothing>()

    object Loading : Resource<Nothing>()
}