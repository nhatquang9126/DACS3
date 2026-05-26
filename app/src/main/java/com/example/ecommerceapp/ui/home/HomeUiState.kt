package com.example.ecommerceapp.ui.home

import com.example.ecommerceapp.domain.model.Product

data class HomeUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val cartItemCount: Int = 0,
    val unreadMessages: Boolean = false,

    // Dữ liệu cho các Section
    val banners: List<String> = emptyList(),
    val flashSaleProducts: List<Product> = emptyList(),
    val recommendedProducts: List<Product> = emptyList(),

    // Kết quả tìm kiếm (Khi user bắt đầu gõ)
    val searchResults: List<Product> = emptyList(),
    val isSearching: Boolean = false
)