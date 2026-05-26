package com.example.ecommerceapp.ui.orderhistory

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest

import com.example.ecommerceapp.ui.orderhistory.models.OrderModel
import com.example.ecommerceapp.ui.orderhistory.models.OrderStatus

@Composable
fun OrderHistoryScreen(
    uiState: OrderHistoryUiState,
    errorEvent: SharedFlow<String>? = null, 
    onEvent: (OrderHistoryEvent) -> Unit,
    onBackClick: () -> Unit,
    onNavigateToCart: () -> Unit,
    onMessageClick: () -> Unit
) {
    var showRatingDialog by remember { mutableStateOf(false) }
    var selectedOrderIdForRating by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorEvent) {
        errorEvent?.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SearchTopAppBar(
                isSearching = uiState.isSearching,
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = { onEvent(OrderHistoryEvent.OnSearchQueryChanged(it)) },
                onToggleSearch = { onEvent(OrderHistoryEvent.ToggleSearch) },
                onBackClick = onBackClick,
                onMessageClick = onMessageClick
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            OrderTabRow(
                currentTab = uiState.currentTab,
                badges = uiState.badges,
                onTabSelected = { onEvent(OrderHistoryEvent.OnTabSelected(it)) }
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (uiState.orders.isEmpty()) {
                EmptyState(isSearching = uiState.isSearching && uiState.searchQuery.isNotEmpty())
            } else {
                OrderListContent(
                    uiState = uiState,
                    onLoadMore = { onEvent(OrderHistoryEvent.LoadMore) },
                    onEvent = onEvent,
                    onRateClick = { orderId ->
                        selectedOrderIdForRating = orderId
                        showRatingDialog = true
                    }
                )
            }
        }
    }

    if (uiState.orderIdToConfirm != null) {
        AlertDialog(
            onDismissRequest = { onEvent(OrderHistoryEvent.OnDismissConfirmDialog) },
            title = { Text("Xác nhận nhận hàng", fontWeight = FontWeight.Bold) },
            text = { Text("Bạn đã nhận được hàng và hài lòng với sản phẩm? Hành động này sẽ chuyển tiền cho người bán và kết thúc đơn hàng.") },
            confirmButton = {
                Button(
                    onClick = { onEvent(OrderHistoryEvent.OnSubmitConfirmReceive(uiState.orderIdToConfirm)) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722))
                ) {
                    Text("Xác nhận")
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(OrderHistoryEvent.OnDismissConfirmDialog) }) {
                    Text("Đóng", color = Color.Gray)
                }
            }
        )
    }

    if (showRatingDialog && selectedOrderIdForRating != null) {
        RatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, comment ->
                onEvent(OrderHistoryEvent.OnRateOrder(selectedOrderIdForRating!!, rating, comment))
                showRatingDialog = false
            }
        )
    }
}

@Composable
fun RatingDialog(onDismiss: () -> Unit, onSubmit: (Int, String) -> Unit) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đánh giá sản phẩm", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Trải nghiệm của bạn thế nào?")
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..5) {
                        IconButton(onClick = { rating = i }) {
                            Icon(
                                imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = null,
                                tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = { Text("Chia sẻ thêm cảm nhận của bạn...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(rating, comment) }) { Text("Gửi đánh giá") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopAppBar(
    isSearching: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onBackClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    TopAppBar(
        title = {
            Crossfade(targetState = isSearching, label = "Search") { searching ->
                if (searching) {
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Tìm Shop, Mã đơn, Tên sản phẩm...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Đơn hàng của tôi", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        },
        actions = {
            IconButton(onClick = onToggleSearch) {
                Icon(if (isSearching) Icons.Default.Close else Icons.Default.Search, null)
            }
            if (!isSearching) {
                IconButton(onClick = onMessageClick) {
                    Icon(Icons.Outlined.Mail, "Messages", tint = Color.DarkGray)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun OrderTabRow(
    currentTab: OrderStatus,
    badges: Map<OrderStatus, Int>,
    onTabSelected: (OrderStatus) -> Unit
) {
    ScrollableTabRow(
        selectedTabIndex = OrderStatus.entries.indexOf(currentTab),
        containerColor = Color.White,
        edgePadding = 0.dp,
        indicator = { tabPositions ->
            SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[OrderStatus.entries.indexOf(currentTab)]),
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        OrderStatus.entries.forEach { status ->
            val badgeCount = badges[status] ?: 0
            Tab(
                selected = currentTab == status,
                onClick = { onTabSelected(status) },
                text = {
                    if (badgeCount > 0) {
                        BadgedBox(
                            badge = { Badge(containerColor = Color.Red) { Text("$badgeCount") } }
                        ) {
                            Text(status.title, modifier = Modifier.padding(end = 4.dp))
                        }
                    } else {
                        Text(status.title)
                    }
                },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = Color.Gray
            )
        }
    }
}

@Composable
fun OrderListContent(
    uiState: OrderHistoryUiState,
    onLoadMore: () -> Unit,
    onEvent: (OrderHistoryEvent) -> Unit,
    onRateClick: (String) -> Unit
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        items(uiState.orders, key = { it.id }) { order ->
            OrderItemCard(order = order, onEvent = onEvent, onRateClick = onRateClick)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun OrderItemCard(
    order: OrderModel,
    onEvent: (OrderHistoryEvent) -> Unit,
    onRateClick: (String) -> Unit
) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(order.shopName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(order.status.title, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            val firstItem = order.items.firstOrNull()
            if (firstItem != null) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = firstItem.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(70.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF5F5F5))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(firstItem.name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                        Text(firstItem.variant, color = Color.Gray, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("₫${firstItem.price}", fontWeight = FontWeight.Medium)
                            Text("x${firstItem.quantity}", color = Color.Gray)
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tổng thanh toán", fontSize = 12.sp, color = Color.Gray)
                    Text("₫${order.totalAmount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (order.status) {
                        OrderStatus.PENDING -> {
                            OutlinedButton(onClick = { onEvent(OrderHistoryEvent.OnCancelOrder(order.id)) }) {
                                Text("Hủy đơn", color = Color.Red)
                            }
                        }
                        OrderStatus.SHIPPING -> {
                            Button(
                                onClick = { onEvent(OrderHistoryEvent.OnClickConfirmReceive(order.id)) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5722))
                            ) {
                                Text("Đã nhận hàng")
                            }
                        }
                        OrderStatus.COMPLETED -> {
                            OutlinedButton(onClick = { onRateClick(order.id) }) {
                                Text(if (order.isRated) "Xem đánh giá" else "Đánh giá")
                            }
                            Button(onClick = { onEvent(OrderHistoryEvent.OnRepurchase(order.id)) }) {
                                Text("Mua lại")
                            }
                        }
                        OrderStatus.CANCELLED -> {
                            Button(onClick = { onEvent(OrderHistoryEvent.OnRepurchase(order.id)) }) {
                                Text("Mua lại")
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyState(isSearching: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Receipt, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(16.dp))
        Text(if (isSearching) "Không tìm thấy đơn hàng" else "Chưa có đơn hàng nào", color = Color.Gray)
    }
}
