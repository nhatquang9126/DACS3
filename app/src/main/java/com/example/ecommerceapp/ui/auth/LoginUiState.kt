package com.example.ecommerceapp.ui.auth

/**
 * Lớp chứa toàn bộ trạng thái UI của Màn hình Đăng nhập
 */
data class LoginUiState(
    val isCheckingAuth: Boolean = true,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null // Lỗi chung từ Firebase (VD: Sai mật khẩu)
)