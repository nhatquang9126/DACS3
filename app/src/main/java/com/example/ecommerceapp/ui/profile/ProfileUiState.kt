package com.example.ecommerceapp.ui.profile

import com.example.ecommerceapp.domain.model.Voucher

// Hạng thành viên
enum class MembershipTier(val title: String) {
    BRONZE("Thành viên Đồng"),
    SILVER("Thành viên Bạc"),
    GOLD("Thành viên Vàng"),
    DIAMOND("Thành viên Kim Cương")
}

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false,
    val avatarUrl: String = "",
    val userName: String = "Đang tải...",
    val email: String = "...",
    val membershipTier: MembershipTier = MembershipTier.BRONZE,
    val role: String = "user", // Phân quyền: "user" hoặc "admin"

    // Thống kê đơn hàng (Số lượng badge)
    val pendingOrdersCount: Int = 0,
    val shippingOrdersCount: Int = 1,
    val reviewOrdersCount: Int = 2,
    val cancelledOrdersCount: Int = 0,
    
    val vouchers: List<Voucher> = emptyList()
)
