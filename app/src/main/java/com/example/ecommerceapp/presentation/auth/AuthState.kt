// File: presentation/auth/AuthState.kt
package com.example.ecommerceapp.presentation.auth // Nhớ đổi tên package

import com.example.ecommerceapp.domain.model.User

/**
 * Lớp này đại diện cho mọi trạng thái có thể xảy ra trên màn hình Đăng nhập/Đăng ký.
 * Giao diện (Compose) sẽ nhìn vào đây để biết phải hiển thị vòng xoay loading, báo lỗi, hay chuyển màn hình.
 */
data class AuthState(
    val isLoading: Boolean = false, // Khi bằng true -> Hiện vòng xoay loading
    val user: User? = null,         // Khi có dữ liệu -> Đăng nhập thành công, chuyển sang Home
    val error: String? = null       // Khi có chuỗi ký tự -> Hiển thị Popup/Toast báo lỗi
)