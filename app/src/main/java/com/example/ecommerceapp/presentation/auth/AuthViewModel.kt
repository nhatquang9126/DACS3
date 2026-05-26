// File: presentation/auth/AuthViewModel.kt
package com.example.ecommerceapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.domain.repository.AuthRepository
import com.example.ecommerceapp.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    // _authState là biến nội bộ (private) để ViewModel tự cập nhật trạng thái
    private val _authState = MutableStateFlow(AuthState())

    // authState là biến công khai (public) chỉ để UI đọc dữ liệu, không cho phép UI tự sửa
    val authState = _authState.asStateFlow()

    fun register(email: String, password: String, username: String) {
        // Chạy tác vụ ngầm bằng viewModelScope
        viewModelScope.launch {
            // 1. Báo cho UI biết là đang xử lý (hiện Loading)
            _authState.value = AuthState(isLoading = true)

            // 2. Gọi tầng Data thông qua hợp đồng Repository
            val result = repository.register(email, password, username)

            // 3. Phân tích kết quả trả về từ Resource
            when (result) {
                is Resource.Success -> {
                    _authState.value = AuthState(user = result.data)
                }
                is Resource.Error -> {
                    _authState.value = AuthState(error = result.message)
                }
                else -> Unit
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState(isLoading = true)

            val result = repository.login(email, password)

            when (result) {
                is Resource.Success -> {
                    _authState.value = AuthState(user = result.data)
                }
                is Resource.Error -> {
                    _authState.value = AuthState(error = result.message)
                }
                else -> Unit
            }
        }
    }
}