package com.example.ecommerceapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.domain.model.Product
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class HomeViewModel : ViewModel() {

    private var isLoadingMore = false

    private var endReached = false

    private val repository = ProductRepository()

    private val _banners = MutableStateFlow<List<String>>(emptyList())
    // 🌟 Xóa bỏ _flashSaleProducts vì nó bị thừa
    private val _allProducts = MutableStateFlow<List<Product>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(true)

    private var isUploaded = false

    private val _searchFlow = _searchQuery
        .debounce(300L)
        .distinctUntilChanged()

    // 🌟 Bây giờ combine chỉ còn đúng 5 Flows -> Hết lỗi!
    val uiState: StateFlow<HomeUiState> = combine(
        _searchQuery,
        _searchFlow,
        _banners,
        _allProducts,
        _isLoading
    ) { currentQuery, debouncedQuery, banners, allProducts, isLoading ->

        val isSearching = debouncedQuery.isNotBlank()

        // 🌟 Tính toán flashSale trực tiếp tại đây luôn
        val flashSale = allProducts.take(4)

        val filteredResults = if (isSearching) {
            allProducts.filter {
                it.name.contains(debouncedQuery, ignoreCase = true) ||
                        it.category.contains(debouncedQuery, ignoreCase = true)
            }
        } else emptyList()

        HomeUiState(
            isLoading = isLoading,
            searchQuery = currentQuery,
            cartItemCount = 3,
            unreadMessages = true,
            banners = banners,
            flashSaleProducts = flashSale, // Gán vào đây
            recommendedProducts = allProducts,
            searchResults = filteredResults,
            isSearching = isSearching
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HomeUiState(isLoading = true)
    )

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {

            _isLoading.value = true

            val products = repository.getProductsPaginated()

            _allProducts.value = products

            _isLoading.value = false
        }
    }

    fun loadMoreProducts() {

        if (isLoadingMore || endReached) return

        viewModelScope.launch {

            isLoadingMore = true

            val newProducts = repository.getProductsPaginated()

            if (newProducts.isEmpty()) {
                endReached = true
            } else {

                _allProducts.update { oldList ->
                    oldList + newProducts
                }
            }

            isLoadingMore = false
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}