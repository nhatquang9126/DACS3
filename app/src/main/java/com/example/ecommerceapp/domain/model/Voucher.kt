package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId
import java.util.Date

data class Voucher(
    @DocumentId
    val id: String = "",
    val code: String = "",
    val title: String = "",
    val description: String = "",
    val discountAmount: Long = 0L,
    val discountPercentage: Int = 0, // 0 if using fixed amount
    val minOrderAmount: Long = 0L,
    val maxDiscountAmount: Long? = null,
    val expiryDate: Date? = null,
    val shopId: String? = null, // null for global platform vouchers
    val type: VoucherType = VoucherType.CASH,
    val usageLimit: Int = 1,
    val usedCount: Int = 0
)

enum class VoucherType {
    CASH,       // Giảm tiền mặt
    PERCENTAGE, // Giảm theo %
    FREE_SHIP   // Miễn phí vận chuyển
}
