package com.example.ecommerceapp.ui.checkout

import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.CartItem

// --- MODELS ---
data class ShippingAddress(
    val name: String,
    val phone: String,
    val address: String
)

data class CheckoutItem(
    val id: String,
    val imageUrl: String, // Trong thực tế sẽ là URL, ở UI dùng placeholder
    val name: String,
    val variant: String,
    val price: Long,
    val quantity: Int
)

enum class ShippingMethod(val title: String, val fee: Long, val estimatedTime: String) {
    STANDARD("Giao hàng tiêu chuẩn", 20000L, "Nhận hàng vào 10-12 tháng 5"),
    EXPRESS("Giao hàng hỏa tốc", 50000L, "Nhận hàng trong ngày hôm nay")
}

enum class PaymentMethod(val title: String) {
    COD("Thanh toán khi nhận hàng (COD)"),
    MOMO("Ví điện tử MoMo"),
    CREDIT_CARD("Thẻ Tín dụng / Ghi nợ")
}
