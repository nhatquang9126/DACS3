package com.example.ecommerceapp.ui.seller.dashboard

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
import com.example.ecommerceapp.domain.model.Shop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboardScreen(
    viewModel: SellerDashboardViewModel,
    onManageProducts: () -> Unit,
    onManageOrders: () -> Unit,
    onManageVouchers: () -> Unit,
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAnalyticsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kênh Người Bán") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onChatClick) {
                        Icon(Icons.Default.Chat, contentDescription = "Chat")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .background(Color(0xFFF5F5F5))
            ) {
                uiState.shop?.let { shop ->
                    ShopHeader(shop)
                }

                AnalyticsOverview(uiState.analytics)

                Text(
                    "Công cụ quản lý",
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                val menuItems = listOf(
                    DashboardMenuItem("Sản phẩm", Icons.Default.Inventory, Color(0xFF4CAF50), onManageProducts),
                    DashboardMenuItem("Đơn hàng", Icons.Default.Receipt, Color(0xFF2196F3), onManageOrders),
                    DashboardMenuItem("Voucher", Icons.Default.ConfirmationNumber, Color(0xFFFF5722), onManageVouchers),
                    DashboardMenuItem("Hồ sơ shop", Icons.Default.Store, Color(0xFFFF9800), onProfileClick),
                    DashboardMenuItem("Thống kê", Icons.Default.BarChart, Color(0xFF9C27B0), onAnalyticsClick)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(menuItems) { item ->
                        MenuCard(item)
                    }
                }
            }
        }
    }
}

@Composable
fun ShopHeader(shop: Shop) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    Icons.Default.Store,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(shop.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Trạng thái: ${shop.status}", color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun AnalyticsOverview(analytics: com.example.ecommerceapp.domain.repository.SellerAnalytics) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnalyticsCard(
            "Doanh thu", 
            "₫${analytics.totalRevenue}", 
            Modifier.weight(1f),
            MaterialTheme.colorScheme.primary
        )
        AnalyticsCard(
            "Đơn hôm nay", 
            "${analytics.todayOrders}", 
            Modifier.weight(1f),
            MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun AnalyticsCard(label: String, value: String, modifier: Modifier, color: Color) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 12.sp, color = color)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

data class DashboardMenuItem(val title: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)

@Composable
fun MenuCard(item: DashboardMenuItem) {
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1.2f).clickable { item.onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.title, fontWeight = FontWeight.Medium)
        }
    }
}
