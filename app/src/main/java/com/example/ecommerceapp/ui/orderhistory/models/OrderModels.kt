package com.example.ecommerceapp.ui.orderhistory.models

import androidx.compose.runtime.Immutable

enum class OrderStatus(val title: String) {
    ALL("Tất cả"),
    PENDING("Chờ xác nhận"),
    SHIPPING("Đang giao"),
    COMPLETED("Đã giao"),
    CANCELLED("Đã hủy")
}

@Immutable
data class OrderItem(
    val id: String,
    val productId: String, // Thêm để hỗ trợ đánh giá
    val name: String,
    val variant: String,
    val price: Double,
    val quantity: Int,
    val imageUrl: String = ""
)

@Immutable
data class OrderModel(
    val id: String,
    val shopName: String,
    val items: List<OrderItem>,
    val totalAmount: Double,
    val orderDate: String,
    val status: OrderStatus,
    val isDelivered: Boolean = false,
    val isRated: Boolean = false,
    val timestamp: Long = 0L
)
