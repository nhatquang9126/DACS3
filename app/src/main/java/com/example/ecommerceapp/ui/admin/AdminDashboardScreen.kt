package com.example.ecommerceapp.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel,
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    onManageUsers: () -> Unit,
    onManageCategories: () -> Unit,
    onManageVouchers: () -> Unit,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val stats = uiState.stats

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshDashboard() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    StatCard(
                        title = "Doanh thu ngày",
                        value = formatCurrency(stats.todayRevenue),
                        icon = Icons.Default.Payments,
                        color = Color(0xFF4CAF50)
                    )
                }
                item {
                    StatCard(
                        title = "Tổng doanh thu",
                        value = formatCurrency(stats.totalRevenue),
                        icon = Icons.Default.AccountBalanceWallet,
                        color = Color(0xFF2196F3)
                    )
                }
                item {
                    StatCard(
                        title = "Sản phẩm",
                        value = stats.totalProducts.toString(),
                        icon = Icons.Default.Inventory2,
                        color = Color(0xFFFF9800),
                        onClick = onManageProducts
                    )
                }
                item {
                    StatCard(
                        title = "Đơn hàng",
                        value = stats.totalOrders.toString(),
                        icon = Icons.Default.ShoppingBag,
                        color = Color(0xFF9C27B0),
                        onClick = onManageOrders
                    )
                }
                item {
                    StatCard(
                        title = "Người dùng",
                        value = stats.totalUsers.toString(),
                        icon = Icons.Default.People,
                        color = Color(0xFFE91E63),
                        onClick = onManageUsers
                    )
                }
                item {
                    StatCard(
                        title = "Chờ xử lý",
                        value = stats.pendingOrders.toString(),
                        icon = Icons.Default.PendingActions,
                        color = Color(0xFFF44336),
                        onClick = onManageOrders
                    )
                }
                
                item {
                    StatCard(
                        title = "Danh mục",
                        value = uiState.categories.size.toString(),
                        icon = Icons.Default.Category,
                        color = Color(0xFF607D8B),
                        onClick = onManageCategories
                    )
                }

                item {
                    StatCard(
                        title = "Voucher hệ thống",
                        value = "Quản lý",
                        icon = Icons.Default.ConfirmationNumber,
                        color = Color(0xFFFF5722),
                        onClick = onManageVouchers
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = color.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.padding(8.dp).size(24.dp)
                    )
                }
            }
            
            Column {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

fun formatCurrency(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}
