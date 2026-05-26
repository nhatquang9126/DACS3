package com.example.ecommerceapp.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// Import đúng model Product từ domain
import com.example.ecommerceapp.domain.model.Product
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // 1. Ảnh sản phẩm + Tag giảm giá
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFF5F5F5))
            ) {
                // Load ảnh đầu tiên trong mảng images (Vì model mới lưu ảnh dưới dạng List<String>)
                val firstImageUrl = product.images.firstOrNull() ?: ""
                AsyncImage(
                    model = firstImageUrl.ifEmpty { "https://picsum.photos/400?random=${product.id}" },
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Tag giảm giá (Chỉ hiển thị nếu discount > 0)
                if (product.discount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                color = MaterialTheme.colorScheme.error,
                                shape = RoundedCornerShape(bottomStart = 8.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "-${product.discount.toInt()}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Thông tin chi tiết
            Column(modifier = Modifier.padding(8.dp)) {
                // Tên sản phẩm (Tối đa 2 dòng)
                Text(
                    text = product.name,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.height(36.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Đánh giá và số lượng bán (Dùng stars và sold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${product.stars} | Đã bán ${product.sold}",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Giá cả
                Row(verticalAlignment = Alignment.Bottom) {
                    // Giá đã giảm (newPrice)
                    Text(
                        text = formatPriceToVND(product.newPrice),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Giá gốc bị gạch ngang (oldPrice) - Chỉ hiển thị nếu có giảm giá
                    if (product.discount > 0 && product.oldPrice > 0) {
                        Text(
                            text = formatPriceToVND(product.oldPrice),
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                // Địa chỉ Shop (Dùng displayCity)
                if (product.displayCity.isNotEmpty()) {
                    Text(
                        text = product.displayCity,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

// Card Shimmer dùng khi đang Loading
@Composable
fun ProductCardShimmer(modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            // Lưu ý: Nếu bạn chưa định nghĩa hàm extension .shimmerEffect() thì hãy bôi đen xóa các hàm này đi để app không lỗi đỏ
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f))
            Column(modifier = Modifier.padding(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(14.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth(0.7f).height(14.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth(0.5f).height(12.dp))

                Spacer(modifier = Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth(0.8f).height(16.dp))
            }
        }
    }
}

// Hàm hỗ trợ format tiền tệ (Ví dụ: 150000.0 -> 150.000 ₫)
fun formatPriceToVND(price: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(price)
}