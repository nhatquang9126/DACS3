package com.example.ecommerceapp.ui.seller.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Shop
import com.example.ecommerceapp.domain.usecase.seller.RegisterShopUseCase
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ShopRegistrationUiState(
    val name: String = "",
    val description: String = "",
    val address: String = "",
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class ShopRegistrationViewModel(
    private val registerShopUseCase: RegisterShopUseCase,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ShopRegistrationUiState())
    val uiState = _uiState.asStateFlow()

    fun onNameChange(name: String) = _uiState.update { it.copy(name = name) }
    fun onDescriptionChange(desc: String) = _uiState.update { it.copy(description = desc) }
    fun onAddressChange(address: String) = _uiState.update { it.copy(address = address) }
    fun onPhoneChange(phone: String) = _uiState.update { it.copy(phoneNumber = phone) }

    fun registerShop() {
        val currentUser = auth.currentUser ?: return
        val state = _uiState.value
        
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val shop = Shop(
                ownerId = currentUser.uid,
                name = state.name,
                description = state.description,
                address = state.address,
                phoneNumber = state.phoneNumber,
                status = "PENDING"
            )
            
            registerShopUseCase(shop).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }
}
