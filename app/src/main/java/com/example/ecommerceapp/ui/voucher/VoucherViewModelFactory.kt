package com.example.ecommerceapp.ui.voucher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.repository.VoucherRepository

class VoucherViewModelFactory(
    private val voucherRepository: VoucherRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VoucherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VoucherViewModel(voucherRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
