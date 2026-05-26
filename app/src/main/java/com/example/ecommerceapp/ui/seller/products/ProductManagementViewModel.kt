package com.example.ecommerceapp.ui.seller.products

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.domain.model.ProductVariant
import com.example.ecommerceapp.domain.usecase.seller.AddProductUseCase
import com.example.ecommerceapp.domain.usecase.seller.GetSellerProductsUseCase
import com.example.ecommerceapp.domain.repository.SellerRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProductManagementUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOperationSuccess: Boolean = false,
    val searchQuery: String = "",
    val isLastPage: Boolean = false
)

class ProductManagementViewModel(
    private val getSellerProductsUseCase: GetSellerProductsUseCase,
    private val addProductUseCase: AddProductUseCase,
    private val sellerRepository: SellerRepository,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductManagementUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadProducts(shopId: String?, isRefresh: Boolean = true) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // Lấy UID của user hiện tại nếu shopId truyền vào rỗng
            val effectiveShopId = if (shopId.isNullOrBlank() || shopId == "ADMIN_GLOBAL") {
                if (shopId == "ADMIN_GLOBAL") "ADMIN_GLOBAL" else auth.currentUser?.uid
            } else {
                shopId
            }

            if (isRefresh) {
                _uiState.update { it.copy(isLoading = true, products = emptyList(), error = null) }
            }

            if (effectiveShopId == null) {
                _uiState.update { it.copy(isLoading = false, error = "Không xác định được Shop ID") }
                return@launch
            }

            val flow = if (effectiveShopId == "ADMIN_GLOBAL") {
                sellerRepository.getAllProducts()
            } else {
                getSellerProductsUseCase(effectiveShopId)
            }

            flow.catch { e ->
                Log.e("ProductMgmtVM", "Lỗi tải sản phẩm: ${e.message}")
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }.collect { products ->
                _uiState.update { it.copy(products = products, isLoading = false, error = null) }
            }
        }
    }

    fun addProduct(product: Product, images: List<Uri>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // Đảm bảo sellerId được gán UID của user hiện tại
            val finalProduct = if (product.sellerId.isBlank()) {
                product.copy(sellerId = auth.currentUser?.uid ?: "")
            } else product

            addProductUseCase(finalProduct, images).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isOperationSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun updateProduct(product: Product, newImages: List<Uri>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            sellerRepository.updateProduct(product, newImages).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isOperationSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            sellerRepository.deleteProduct(productId).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun resetOperationStatus() {
        _uiState.update { it.copy(isOperationSuccess = false, error = null) }
    }
}
