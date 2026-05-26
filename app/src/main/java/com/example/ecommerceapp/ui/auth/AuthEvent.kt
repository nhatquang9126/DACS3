package com.example.ecommerceapp.ui.auth

/**
 * Sealed class quản lý các sự kiện xảy ra một lần (One-time events)
 * như điều hướng màn hình hoặc hiển thị thông báo (Toast/Snackbar).
 */
sealed class AuthEvent {
    object LoginSuccess : AuthEvent()
    object RegisterSuccess : AuthEvent()
    data class ShowError(val message: String) : AuthEvent()
}