package com.example.ecommerceapp.ui.voucher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.repository.VoucherRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class VoucherUiState(
    val vouchers: List<Voucher> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class VoucherViewModel(
    private val voucherRepository: VoucherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VoucherUiState())
    val uiState = _uiState.asStateFlow()

    fun loadUserVouchers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            voucherRepository.getUserVouchers().collect { vouchers ->
                _uiState.update { it.copy(vouchers = vouchers, isLoading = false) }
            }
        }
    }

    fun loadShopVouchers(shopId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            voucherRepository.getShopVouchers(shopId).collect { vouchers ->
                _uiState.update { it.copy(vouchers = vouchers, isLoading = false) }
            }
        }
    }

    fun addVoucher(voucher: Voucher) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            voucherRepository.addVoucher(voucher).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            )
        }
    }

    fun deleteVoucher(voucherId: String) {
        viewModelScope.launch {
            voucherRepository.deleteVoucher(voucherId)
        }
    }

    fun resetStatus() {
        _uiState.update { it.copy(isSuccess = false, error = null) }
    }
}
