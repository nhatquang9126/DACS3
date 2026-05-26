package com.example.ecommerceapp.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.domain.model.CartItem
import com.example.ecommerceapp.domain.repository.CartRepository
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.example.ecommerceapp.domain.repository.ChatRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val repository: ProductRepository,
    private val cartRepository: CartRepository,
    private val sellerRepository: SellerRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<ProductDetailNavigationEvent>()
    val navigationEvent: SharedFlow<ProductDetailNavigationEvent> = _navigationEvent.asSharedFlow()

    private val _errorEvent = MutableSharedFlow<String>()
    val errorEvent: SharedFlow<String> = _errorEvent.asSharedFlow()

    private var allReviews: List<Review> = emptyList()

    fun loadData(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val product = repository.getProductById(productId)
            if (product == null) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val shop = sellerRepository.getShopInfo(product.sellerId).firstOrNull()
            val reviewsFromRepo = repository.getProductReviews(productId)
            allReviews = reviewsFromRepo.map { domainReview ->
                Review(
                    id = domainReview.id,
                    userName = domainReview.userName,
                    userAvatar = "", 
                    rating = domainReview.rating,
                    text = domainReview.comment,
                    images = emptyList()
                )
            }

            // Chuyển đổi từ Domain Variant sang UI Variant
            val productVariants = product.variants.map { v ->
                ProductVariant(
                    id = v.id,
                    name = v.name,
                    price = v.price.toLong(),
                    stock = v.quantity,
                    imageUrl = v.imageUrl
                )
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    id = product.id,
                    name = product.name,
                    images = product.images,
                    originalPrice = product.oldPrice.toLong(),
                    discountPercent = product.discount.toInt(),
                    rating = product.stars,
                    soldCount = product.sold,
                    description = product.description,
                    variants = productVariants,
                    selectedVariant = productVariants.firstOrNull(),
                    currentQuantity = 1,
                    shopInfo = ShopInfo(
                        id = product.sellerId,
                        name = shop?.name ?: product.brand,
                        logoUrl = shop?.logoUrl ?: "",
                        rating = shop?.rating ?: product.stars,
                        address = shop?.address ?: ""
                    ),
                    reviews = allReviews,
                    reviewFilter = "Tất cả"
                )
            }
        }
    }

    fun setReviewFilter(filter: String) {
        _uiState.update { state ->
            val filteredReviews = when (filter) {
                "Tất cả" -> allReviews
                "5 Sao" -> allReviews.filter { it.rating == 5 }
                "4 Sao" -> allReviews.filter { it.rating == 4 }
                "3 Sao" -> allReviews.filter { it.rating == 3 }
                "2 Sao" -> allReviews.filter { it.rating == 2 }
                "1 Sao" -> allReviews.filter { it.rating == 1 }
                "Có hình ảnh/video" -> allReviews.filter { it.images.isNotEmpty() }
                else -> allReviews
            }
            state.copy(reviewFilter = filter, reviews = filteredReviews)
        }
    }

    fun selectVariant(variant: ProductVariant) {
        if (variant.stock == 0) return
        _uiState.update { state ->
            val newQty = if (state.currentQuantity > variant.stock) variant.stock else state.currentQuantity
            
            // Tìm vị trí ảnh nếu variant có imageUrl trùng với một trong các ảnh sản phẩm
            val imageIndex = if (variant.imageUrl.isNotEmpty()) {
                val index = state.images.indexOf(variant.imageUrl)
                if (index != -1) index else null
            } else null

            state.copy(
                selectedVariant = variant,
                currentQuantity = newQty.coerceAtLeast(1),
                scrollToImageIndex = imageIndex
            )
        }
    }

    fun updateQuantity(delta: Int) {
        _uiState.update { state ->
            val maxStock = state.selectedVariant?.stock ?: state.variants.sumOf { it.stock }.coerceAtLeast(1)
            val newQty = (state.currentQuantity + delta).coerceIn(1, maxStock)
            state.copy(currentQuantity = newQty)
        }
    }

    fun onImageScrollConsumed() {
        _uiState.update { it.copy(scrollToImageIndex = null) }
    }

    fun addToCart(
        variant: ProductVariant? = null,
        quantity: Int? = null,
        isBuyNow: Boolean = false
    ) {
        val state = uiState.value
        val finalVariant = variant ?: state.selectedVariant
        val finalQuantity = quantity ?: state.currentQuantity

        if (state.variants.isNotEmpty() && finalVariant == null) {
            viewModelScope.launch { _errorEvent.emit("Vui lòng chọn phân loại sản phẩm") }
            return
        }

        viewModelScope.launch {
            try {
                val variantName = finalVariant?.name ?: "Mặc định"
                val safeVariant = variantName.replace("/", "-").replace(" ", "")
                val cartItemId = "${state.id}_$safeVariant"

                cartRepository.addToCart(
                    CartItem(
                        id = cartItemId,
                        selected = true,
                        productId = state.id,
                        shopId = state.shopInfo?.id ?: "",
                        shopName = state.shopInfo?.name ?: "",
                        name = state.name,
                        variant = variantName,
                        imageUrl = if (finalVariant?.imageUrl?.isNotEmpty() == true) finalVariant.imageUrl else (state.images.firstOrNull() ?: ""),
                        price = finalVariant?.price ?: state.currentPrice,
                        quantity = finalQuantity,
                        stock = finalVariant?.stock ?: state.variants.sumOf { it.stock }
                    )
                )
                
                if (isBuyNow) {
                    _navigationEvent.emit(ProductDetailNavigationEvent.NavigateToCheckout(cartItemId))
                }
            } catch (e: Exception) {
                _errorEvent.emit(e.message ?: "Lỗi thêm vào giỏ hàng")
            }
        }
    }
    
    fun onViewShop() {
        uiState.value.shopInfo?.id?.let { shopId ->
            viewModelScope.launch {
                _navigationEvent.emit(ProductDetailNavigationEvent.NavigateToShop(shopId))
            }
        }
    }

    fun onChatClick() {
        val shopId = uiState.value.shopInfo?.id ?: return
        viewModelScope.launch {
            try {
                val chatId = chatRepository.getOrCreateChat(shopId)
                _navigationEvent.emit(ProductDetailNavigationEvent.NavigateToChat(chatId))
            } catch (e: Exception) {
                val errorMessage = if (e.message?.contains("chat with yourself") == true) {
                    "Bạn không thể nhắn tin với chính mình"
                } else {
                    "Lỗi: ${e.message ?: "Không thể tạo cuộc trò chuyện"}"
                }
                _errorEvent.emit(errorMessage)
            }
        }
    }
}

sealed class ProductDetailNavigationEvent {
    data class NavigateToCheckout(val cartItemId: String) : ProductDetailNavigationEvent()
    data class NavigateToShop(val shopId: String) : ProductDetailNavigationEvent()
    data class NavigateToChat(val chatId: String) : ProductDetailNavigationEvent()
}
