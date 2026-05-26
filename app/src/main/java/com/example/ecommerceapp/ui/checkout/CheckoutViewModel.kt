package com.example.ecommerceapp.ui.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.CartItem
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.VoucherType
import com.example.ecommerceapp.domain.model.PaymentMethod
import com.example.ecommerceapp.domain.repository.AddressRepository
import com.example.ecommerceapp.domain.repository.CartRepository
import com.example.ecommerceapp.domain.repository.OrderRepository
import com.example.ecommerceapp.domain.repository.VoucherRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class CheckoutViewModel(
    private val cartRepository: CartRepository,
    private val addressRepository: AddressRepository,
    private val orderRepository: OrderRepository,
    private val voucherRepository: VoucherRepository,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        loadWalletBalance()
    }

    private fun loadWalletBalance() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val userDoc = firestore.collection("users").document(uid).get().await()
                val balance = userDoc.getLong("walletBalance") ?: 0L
                _uiState.update { it.copy(walletBalance = balance) }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun loadCheckoutData(buyNowCartItemId: String? = null) {
        val cleanId = if (buyNowCartItemId == null || buyNowCartItemId.startsWith("{") || buyNowCartItemId.isBlank()) {
            null
        } else {
            buyNowCartItemId
        }

        observationJob?.cancel()
        _uiState.update { it.copy(isLoading = true) }

        observationJob = combine(
            cartRepository.getCartItems(),
            addressRepository.getAddresses()
        ) { cartItems, addresses ->
            val isBuyNowFlow = cleanId != null
            val checkoutItems = if (isBuyNowFlow) {
                cartItems.filter { it.id == cleanId }
            } else {
                cartItems.filter { it.selected }
            }
            val defaultAddress = addresses.find { it.isDefault } ?: addresses.firstOrNull()
            Triple(checkoutItems, defaultAddress, isBuyNowFlow)
        }
        .onEach { (items, address, isBuyNow) ->
            _uiState.update { it.copy(
                isLoading = false,
                items = items,
                address = address,
                errorMessage = if (items.isEmpty()) {
                    if (isBuyNow) "Sản phẩm vừa chọn hiện không khả dụng" 
                    else "Vui lòng quay lại giỏ hàng và chọn sản phẩm cần mua"
                } else null
            )}
            if (items.isNotEmpty()) {
                loadAvailableVouchers(items.map { it.shopId }.distinct())
            }
        }
        .catch { e -> 
            _uiState.update { it.copy(isLoading = false, errorMessage = "Lỗi kết nối: ${e.message}") }
        }
        .launchIn(viewModelScope)
    }

    private fun loadAvailableVouchers(shopIds: List<String>) {
        viewModelScope.launch {
            val vouchers = voucherRepository.getAvailableVouchers(shopIds)
            _uiState.update { it.copy(availableVouchers = vouchers) }
        }
    }

    fun onEvent(event: CheckoutEvent) {
        when (event) {
            CheckoutEvent.OnPlaceOrder -> placeOrder()
            CheckoutEvent.OnClearError -> _uiState.update { it.copy(errorMessage = null) }
            is CheckoutEvent.OnSetAddress -> _uiState.update { it.copy(address = event.address) }
            is CheckoutEvent.OnSelectVoucher -> applyVoucher(event.voucher)
            is CheckoutEvent.OnSelectPaymentMethod -> _uiState.update { it.copy(paymentMethod = event.method) }
        }
    }

    private fun applyVoucher(voucher: Voucher?) {
        _uiState.update { state ->
            if (voucher == null) {
                return@update state.copy(selectedVoucher = null, discount = 0L)
            }

            if (state.totalGoodsPrice < voucher.minOrderAmount) {
                return@update state.copy(errorMessage = "Đơn hàng chưa đủ tối thiểu ₫${voucher.minOrderAmount} để sử dụng mã này")
            }

            val discountAmount = when (voucher.type) {
                VoucherType.CASH -> voucher.discountAmount
                VoucherType.PERCENTAGE -> {
                    val calculated = (state.totalGoodsPrice * voucher.discountPercentage / 100)
                    voucher.maxDiscountAmount?.let { minOf(it, calculated) } ?: calculated
                }
                VoucherType.FREE_SHIP -> state.shippingFee
            }

            state.copy(selectedVoucher = voucher, discount = discountAmount)
        }
    }

    private fun placeOrder() {
        val state = _uiState.value
        if (state.address == null || state.items.isEmpty()) return

        if (state.paymentMethod == PaymentMethod.WALLET && state.walletBalance < state.finalPrice) {
            _uiState.update { it.copy(errorMessage = "Số dư ví không đủ. Vui lòng nạp thêm tiền.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isOrdering = true) }
            try {
                val orderId = orderRepository.placeOrder(
                    items = state.selectedItems,
                    shippingAddress = state.address,
                    totalPrice = state.finalPrice,
                    voucherId = state.selectedVoucher?.id,
                    discountAmount = state.discount,
                    paymentMethod = state.paymentMethod
                )
                _uiState.update { it.copy(isOrdering = false, isOrderSuccess = true, orderId = orderId) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isOrdering = false, errorMessage = e.message) }
            }
        }
    }
}
