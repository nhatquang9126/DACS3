package com.example.ecommerceapp.ui.address

import com.example.ecommerceapp.domain.model.Address

data class AddressUiState(

    val isLoading: Boolean = false,

    val addresses: List<Address> = emptyList(),

    val errorMessage: String? = null
)