package com.example.ecommerceapp.ui.product

// --- Models ---
data class ProductVariant(
    val id: String,
    val name: String,
    val price: Long,
    val stock: Int,
    val imageUrl: String = "" // URL ảnh riêng cho từng variant
)

data class SimpleProduct(
    val id: String,
    val name: String,
    val price: Long,
    val imageUrl: String
)

data class Voucher(val id: String, val code: String, val description: String)

data class Review(
    val id: String,
    val userName: String,
    val userAvatar: String,
    val rating: Int,
    val text: String,
    val images: List<String> = emptyList()
)

data class ShopInfo(
    val id: String,
    val name: String,
    val logoUrl: String,
    val rating: Double,
    val address: String = "",
    val featuredProducts: List<SimpleProduct> = emptyList()
)

// --- UI State ---
data class ProductDetailUiState(
    val isLoading: Boolean = true,

    // Core Product
    val id: String = "",
    val name: String = "",
    val images: List<String> = emptyList(),
    val originalPrice: Long = 0,
    val discountPercent: Int = 0,
    val rating: Double = 0.0,
    val soldCount: Int = 0,
    val description: String = "",

    // Variants & Selection
    val variants: List<ProductVariant> = emptyList(),
    val selectedVariant: ProductVariant? = null,
    val currentQuantity: Int = 1,

    // Extra
    val shippingFee: Long = 15000,
    val estimatedDelivery: String = "Nhận hàng vào 15 Thg 5 - 17 Thg 5",

    val shopInfo: ShopInfo? = null,
    val reviews: List<Review> = emptyList(),
    val relatedProducts: List<SimpleProduct> = emptyList(),

    val cartItemCount: Int = 0,

    val scrollToImageIndex: Int? = null,

    val vouchers: List<Voucher> = emptyList(),
    val reviewFilter: String = "Tất cả",
) {
    val currentPrice: Long
        get() = selectedVariant?.price ?: (originalPrice - (originalPrice * discountPercent / 100))
}