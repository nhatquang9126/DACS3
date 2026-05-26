package com.example.ecommerceapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ecommerceapp.ui.navigation.AppNavigation
import com.example.ecommerceapp.ui.theme.ECommerceAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // setContent là nơi bắt đầu của giao diện Jetpack Compose
        setContent {
            // ECommerceAppTheme: Theme mặc định của ứng dụng (định nghĩa trong ui/theme)
            ECommerceAppTheme {
                // Surface đóng vai trò là lớp nền của ứng dụng
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Gọi AppNavigation để quản lý việc chuyển đổi giữa các màn hình
                    AppNavigation()
                }
            }
        }
    }
}