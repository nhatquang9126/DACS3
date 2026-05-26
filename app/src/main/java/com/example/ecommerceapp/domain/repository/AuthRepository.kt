// File: domain/repository/AuthRepository.kt
package com.example.ecommerceapp.domain.repository // Nhớ đổi theo package của em

import com.example.ecommerceapp.domain.model.User
import com.example.ecommerceapp.domain.util.Resource

/**
 * Bản hợp đồng định nghĩa các tính năng liên quan đến Xác thực người dùng (Authentication).
 */
interface AuthRepository {

    // Đăng nhập: Cần email, password. Trả về Resource bọc thông tin User hoặc báo lỗi.
    // Dùng 'suspend' vì đây là tác vụ gọi mạng mất thời gian, cần chạy ngầm (Coroutines).
    suspend fun login(email: String, password: String): Resource<User>

    // Đăng ký: Cần email, password, username.
    suspend fun register(email: String, password: String, username: String): Resource<User>

    // Lấy thông tin user hiện tại đang đăng nhập (có thể null nếu chưa đăng nhập)
    suspend fun getCurrentUser(): Resource<User>

    // Đăng xuất: Không cần trả về dữ liệu gì nên dùng kiểu Unit (giống void trong Java/C++)
    suspend fun logout(): Resource<Unit>
}