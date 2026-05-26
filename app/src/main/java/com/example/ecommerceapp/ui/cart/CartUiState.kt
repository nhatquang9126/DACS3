package com.example.ecommerceapp.ui.cart

import com.example.ecommerceapp.domain.model.CartItem

data class CartUiState(

    val isLoading: Boolean = false,

    val items: List<CartItem> = emptyList(),

    val shippingFee: Long = 20000L,

    val discount: Long = 0L
)

sealed interface CartEvent {

    data class OnToggleItem(
        val itemId: String,
        val isChecked: Boolean
    ) : CartEvent

    data class OnToggleShop(
        val shopId: String,
        val isChecked: Boolean
    ) : CartEvent

    data class OnToggleAll(
        val isChecked: Boolean
    ) : CartEvent

    data class OnUpdateQuantity(
        val itemId: String,
        val isIncrement: Boolean
    ) : CartEvent

    data class OnDeleteItem(
        val itemId: String
    ) : CartEvent
}