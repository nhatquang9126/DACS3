package com.example.ecommerceapp.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.IgnoreExtraProperties

@Immutable
@IgnoreExtraProperties
data class CartItem(
    var id: String = "",
    var shopId: String = "",
    var shopName: String = "",
    var name: String = "",
    var variant: String = "",
    var imageUrl: String = "",
    var price: Long = 0L,
    var quantity: Int = 0,
    var stock: Int = 0,
    @get:PropertyName("isSelected")
    @set:PropertyName("isSelected")
    var selected: Boolean = false,
    var productId: String = ""
) {
    val isOutOfStock: Boolean
        get() = stock <= 0
}
