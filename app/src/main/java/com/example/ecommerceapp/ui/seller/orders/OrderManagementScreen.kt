package com.example.ecommerceapp.ui.seller.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ecommerceapp.domain.model.Order

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderManagementScreen(
    viewModel: OrderManagementViewModel,
    shopId: String,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tất cả", "Chờ xác nhận", "Đang giao", "Hoàn thành", "Đã hủy")

    LaunchedEffect(shopId) {
        viewModel.loadOrders(shopId)
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Quản lý đơn hàng") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 16.dp,
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val filteredOrders = when (selectedTab) {
                1 -> uiState.orders.filter { it.status == "PENDING" }
                2 -> uiState.orders.filter { it.status == "SHIPPED" || it.status == "PROCESSING" }
                3 -> uiState.orders.filter { it.status == "DELIVERED" }
                4 -> uiState.orders.filter { it.status == "CANCELLED" }
                else -> uiState.orders
            }

            if (filteredOrders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Không có đơn hàng nào", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .background(Color(0xFFF5F5F5)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredOrders) { order ->
                        OrderSellerItem(order, onUpdateStatus = { newStatus ->
                            viewModel.updateOrderStatus(order.id, newStatus)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun OrderSellerItem(order: Order, onUpdateStatus: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Mã đơn: ${order.id.takeLast(8).uppercase()}", fontWeight = FontWeight.Bold)
                Text(order.status, color = getStatusColor(order.status), fontWeight = FontWeight.Medium)
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            order.items.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("${item.quantity}x ${item.name}", modifier = Modifier.weight(1f))
                    Text("₫${item.price * item.quantity}")
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tổng cộng", fontSize = 12.sp, color = Color.Gray)
                    Text("₫${order.totalPrice}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                
                if (order.status == "PENDING") {
                    Button(onClick = { onUpdateStatus("PROCESSING") }) {
                        Text("Xác nhận")
                    }
                } else if (order.status == "PROCESSING") {
                    Button(onClick = { onUpdateStatus("SHIPPED") }) {
                        Text("Giao hàng")
                    }
                }
            }
        }
    }
}

@Composable
fun getStatusColor(status: String): Color = when (status) {
    "PENDING" -> Color(0xFFFFA000)
    "PROCESSING", "SHIPPED" -> Color(0xFF2196F3)
    "DELIVERED" -> Color(0xFF4CAF50)
    "CANCELLED" -> Color(0xFFF44336)
    else -> Color.Gray
}
