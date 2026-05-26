package com.example.ecommerceapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.model.User
import com.example.ecommerceapp.domain.repository.VoucherRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel(
    private val voucherRepository: VoucherRepository
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        observeVouchers()
    }

    private fun loadUserProfile() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            viewModelScope.launch {
                try {
                    val userDoc = firestore.collection("users").document(currentUser.uid).get().await()
                    val user = userDoc.toObject(User::class.java)

                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            userName = user?.fullName ?: currentUser.displayName ?: "Người dùng",
                            email = user?.email ?: currentUser.email ?: "Không có email",
                            avatarUrl = user?.avatarUrl ?: "",
                            role = user?.role ?: "user",
                            membershipTier = MembershipTier.BRONZE,
                            pendingOrdersCount = 3,
                            shippingOrdersCount = 1,
                            reviewOrdersCount = 2,
                            cancelledOrdersCount = 0
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(isLoading = false, userName = currentUser.displayName ?: "Người dùng", email = currentUser.email ?: "") }
                }
            }
        } else {
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }

    private fun observeVouchers() {
        voucherRepository.getUserVouchers().onEach { vouchers ->
            _uiState.update { it.copy(vouchers = vouchers) }
        }.launchIn(viewModelScope)
    }

    fun logout() {
        auth.signOut()
        _uiState.update { it.copy(isLoggedOut = true) }
    }
}
