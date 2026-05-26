package com.example.ecommerceapp.ui.checkout

import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.PaymentMethod

sealed interface CheckoutEvent {
    data object OnPlaceOrder : CheckoutEvent
    data object OnClearError : CheckoutEvent
    data class OnSetAddress(val address: Address) : CheckoutEvent
    data class OnSelectVoucher(val voucher: Voucher?) : CheckoutEvent
    data class OnSelectPaymentMethod(val method: PaymentMethod) : CheckoutEvent
}