package com.example.ecommerceapp.ui.checkout

import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.CartItem
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.PaymentMethod

data class CheckoutUiState(
    val isLoading: Boolean = false,
    val isOrdering: Boolean = false,
    val isOrderSuccess: Boolean = false,
    val errorMessage: String? = null,
    val orderId: String? = null,
    val address: Address? = null,
    val items: List<CartItem> = emptyList(),
    val shippingFee: Long = 30000L,
    val discount: Long = 0L,
    val availableVouchers: List<Voucher> = emptyList(),
    val selectedVoucher: Voucher? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.COD,
    val walletBalance: Long = 0L
) {
    val selectedItems: List<CartItem>
        get() = items

    val totalGoodsPrice: Long
        get() = items.sumOf { item ->
            item.price * item.quantity
        }

    val finalPrice: Long
        get() = (totalGoodsPrice + shippingFee - discount).coerceAtLeast(0L)
}
