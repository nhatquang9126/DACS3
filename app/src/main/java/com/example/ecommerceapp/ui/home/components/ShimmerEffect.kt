package com.example.ecommerceapp.ui.home.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize

fun Modifier.shimmerEffect(): Modifier = composed {
    // Lưu trữ kích thước của component
    var size by remember {
        mutableStateOf(IntSize.Zero)
    }

    // Tạo vòng lặp animation
    val transition = rememberInfiniteTransition(label = "shimmer")
    val startOffsetX by transition.animateFloat(
        initialValue = -2 * size.width.toFloat(),
        targetValue = 2 * size.width.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1000)
        ), label = "shimmer_anim"
    )

    // Áp dụng background gradient lấp lánh và đo lường kích thước
    this
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE2E2E2), // Xám nhạt
                    Color(0xFFC7C7C7), // Xám đậm hơn ở giữa
                    Color(0xFFE2E2E2), // Xám nhạt
                ),
                start = Offset(startOffsetX, 0f),
                end = Offset(startOffsetX + size.width.toFloat(), size.height.toFloat())
            )
        )
        .onGloballyPositioned {
            size = it.size // Cập nhật kích thước thật của Card/View
        }
}