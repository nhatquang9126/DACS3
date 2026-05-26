package com.example.ecommerceapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ecommerceapp.domain.repository.VoucherRepository

class ProfileViewModelFactory(
    private val voucherRepository: VoucherRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(voucherRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
