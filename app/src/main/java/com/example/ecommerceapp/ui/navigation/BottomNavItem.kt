package com.example.ecommerceapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : BottomNavItem(
        route = "home",
        title = "Trang chủ",
        icon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )

    object Cart : BottomNavItem(
        route = "cart",
        title = "Giỏ hàng",
        icon = Icons.Filled.ShoppingCart,
        unselectedIcon = Icons.Outlined.ShoppingCart
    )

    object Profile : BottomNavItem(
        route = "profile",
        title = "Tài khoản",
        icon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
}