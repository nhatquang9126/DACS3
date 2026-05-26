package com.example.ecommerceapp.ui.auth

/**
 * Lớp chứa toàn bộ trạng thái UI của Màn hình Đăng ký
 */
data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null // Lỗi chung từ Firebase (VD: Email đã tồn tại)
)