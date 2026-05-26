package com.example.ecommerceapp.ui.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.Address
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AddressViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(AddressUiState())

    val uiState: StateFlow<AddressUiState> =
        _uiState.asStateFlow()

    private val userId: String?
        get() = auth.currentUser?.uid

    private val addressCollection
        get() = userId?.let {

            firestore.collection("users")
                .document(it)
                .collection("addresses")
        }

    init {
        getAddresses()
    }

    fun getAddresses() {

        val collection = addressCollection ?: return

        _uiState.update {
            it.copy(isLoading = true)
        }

        collection.addSnapshotListener { snapshot, error ->

            if (error != null) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )
                }

                return@addSnapshotListener
            }

            val addresses =
                snapshot?.toObjects(Address::class.java)
                    ?: emptyList()

            _uiState.update {

                it.copy(
                    isLoading = false,
                    addresses = addresses.sortedByDescending { item ->
                        item.isDefault
                    }
                )
            }
        }
    }

    fun addAddress(address: Address) {

        viewModelScope.launch {

            try {

                if (address.isDefault) {
                    clearDefaultAddresses()
                }

                addressCollection
                    ?.add(address)
                    ?.await()

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            }
        }
    }

    fun updateAddress(address: Address) {

        viewModelScope.launch {

            try {

                if (address.isDefault) {
                    clearDefaultAddresses()
                }

                addressCollection
                    ?.document(address.id)
                    ?.set(address)
                    ?.await()

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            }
        }
    }

    fun deleteAddress(addressId: String) {

        viewModelScope.launch {

            try {

                addressCollection
                    ?.document(addressId)
                    ?.delete()
                    ?.await()

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            }
        }
    }

    fun setDefaultAddress(addressId: String) {

        viewModelScope.launch {

            try {

                clearDefaultAddresses()

                addressCollection
                    ?.document(addressId)
                    ?.update("isDefault", true)
                    ?.await()

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(errorMessage = e.message)
                }
            }
        }
    }

    private suspend fun clearDefaultAddresses() {

        val snapshot =
            addressCollection
                ?.get()
                ?.await()

        snapshot?.documents?.forEach { doc ->

            doc.reference.update(
                "isDefault",
                false
            ).await()
        }
    }
}