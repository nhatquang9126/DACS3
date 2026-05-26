package com.example.ecommerceapp.domain.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Order(
    @DocumentId
    var id: String = "",
    var userId: String = "",
    var sellerIds: List<String> = emptyList(),
    var timestamp: Long = System.currentTimeMillis(),
    var items: List<CartItem> = emptyList(),
    var totalPrice: Long = 0L,
    var shippingAddress: Address? = null,
    var status: String = "PENDING",
    var isRated: Boolean = false,
    var voucherId: String? = null,
    var discountAmount: Long = 0L,
    var paymentMethod: String = "COD",
    var isPaid: Boolean = false
)
