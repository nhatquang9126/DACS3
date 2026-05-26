package com.example.ecommerceapp.ui.product

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    uiState: ProductDetailUiState,
    errorEvent: SharedFlow<String>? = null,
    onBackClick: () -> Unit,
    onVariantSelect: (ProductVariant) -> Unit,
    onQuantityChange: (Int) -> Unit,
    onAddToCart: (ProductVariant, Int) -> Unit,
    onBuyNow: (ProductVariant, Int) -> Unit, 
    onCartClick: () -> Unit,
    onChatClick: () -> Unit,
    onViewShop: () -> Unit,
    onFilterChange: (String) -> Unit,
    onImageScrollConsumed: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { uiState.images.size })
    val snackbarHostState = remember { SnackbarHostState() }

    var showSheet by rememberSaveable { mutableStateOf(false) }
    var sheetAction by rememberSaveable { mutableStateOf("ADD_TO_CART") }

    LaunchedEffect(errorEvent) {
        errorEvent?.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(uiState.scrollToImageIndex) {
        uiState.scrollToImageIndex?.let { index ->
            if (index >= 0 && index < uiState.images.size) {
                pagerState.animateScrollToPage(index)
                onImageScrollConsumed()
            }
        }
    }

    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 300 }
    }

    val topBarContainerColor by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.background else Color.Transparent,
        label = "TopBarColor"
    )
    val topBarIconBgColor by animateColorAsState(
        targetValue = if (isScrolled) Color.Transparent else Color.Black.copy(alpha = 0.4f),
        label = "TopBarIconBg"
    )
    val topBarIconTintColor by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.onBackground else Color.White,
        label = "TopBarIconTint"
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            ProductBottomAction(
                onChatClick = onChatClick,
                onAddToCartClick = { 
                    sheetAction = "ADD_TO_CART"
                    showSheet = true 
                },
                onBuyNowClick = {
                    sheetAction = "BUY_NOW"
                    showSheet = true
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(bottom = paddingValues.calculateBottomPadding())) {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                            AsyncImage(
                                model = uiState.images.getOrNull(page),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Surface(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                            color = Color.Black.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "${pagerState.currentPage + 1}/${uiState.images.size}",
                                color = Color.White, fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                item { ProductInfoSection(uiState) }
                item { DividerSection() }
                item { VariantSection(uiState, onVariantSelect) }
                item { DividerSection() }
                item { ShippingSection(shippingFee = uiState.shippingFee, estimatedDelivery = uiState.estimatedDelivery) }
                item { DividerSection() }
                item { ShopInfoSection(uiState.shopInfo, onChatClick, onViewShop) }
                item { DividerSection() }
                item { DescriptionSection(uiState.description) }
                item { DividerSection() }
                
                item {
                    ReviewHeaderSection(
                        rating = uiState.rating,
                        reviewCount = uiState.reviews.size,
                        currentFilter = uiState.reviewFilter,
                        onFilterSelected = onFilterChange
                    )
                }
                
                items(uiState.reviews) { review ->
                    ReviewItem(review)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                }

                item { Spacer(modifier = Modifier.height(40.dp)) }
            }

            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.padding(start = 8.dp).background(topBarIconBgColor, CircleShape).size(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = topBarIconTintColor)
                    }
                },
                actions = {
                    IconButton(
                        onClick = onCartClick,
                        modifier = Modifier.padding(end = 16.dp).background(topBarIconBgColor, CircleShape).size(36.dp)
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.cartItemCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text("${uiState.cartItemCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = topBarIconTintColor, modifier = Modifier.size(20.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = topBarContainerColor),
                modifier = Modifier.fillMaxWidth()
            )

            if (showSheet) {
                AddToCartSheet(
                    uiState = uiState,
                    onDismiss = { showSheet = false },
                    onQuantityChange = onQuantityChange,
                    onConfirm = { variant, quantity ->
                        if (sheetAction == "ADD_TO_CART") onAddToCart(variant, quantity)
                        else onBuyNow(variant, quantity)
                        showSheet = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VariantSection(uiState: ProductDetailUiState, onVariantSelect: (ProductVariant) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
        Text("Phân loại hàng", fontWeight = FontWeight.SemiBold)
        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            uiState.variants.forEach { variant ->
                val isSelected = uiState.selectedVariant?.id == variant.id
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray),
                    modifier = Modifier.clickable { onVariantSelect(variant) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        if (variant.imageUrl.isNotEmpty()) {
                            AsyncImage(
                                model = variant.imageUrl,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = variant.name,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewHeaderSection(
    rating: Double,
    reviewCount: Int,
    currentFilter: String,
    onFilterSelected: (String) -> Unit
) {
    val filters = listOf("Tất cả", "5 Sao", "4 Sao", "3 Sao", "2 Sao", "1 Sao", "Có hình ảnh/video")
    
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ĐÁNH GIÁ SẢN PHẨM", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.weight(1f))
            val ratingText = String.format(Locale.getDefault(), "%.1f", rating)
            Text("$ratingText/5", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(16.dp))
            Text(" ($reviewCount đánh giá)", fontSize = 12.sp, color = Color.Gray)
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                val isSelected = currentFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(filter, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color.LightGray,
                        selectedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.LightGray)) {
                if (review.userAvatar.isNotEmpty()) {
                    AsyncImage(model = review.userAvatar, contentDescription = null, contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.align(Alignment.Center), tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(review.userName, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row {
                    repeat(5) { index ->
                        Icon(
                            imageVector = if (index < review.rating) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = if (index < review.rating) Color(0xFFFFC107) else Color.Gray,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Text(review.text, fontSize = 14.sp, color = Color.DarkGray)
        
        if (review.images.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(review.images) { img ->
                    AsyncImage(
                        model = img,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Composable
fun DividerSection() {
    Spacer(modifier = Modifier.height(8.dp).fillMaxWidth().background(Color(0xFFF5F5F5)))
}

@Composable
fun ProductInfoSection(uiState: ProductDetailUiState) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("₫${uiState.currentPrice}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            if (uiState.discountPercent > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("₫${uiState.originalPrice}", fontSize = 14.sp, color = Color.Gray, textDecoration = TextDecoration.LineThrough)
            }
        }
        Text(uiState.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun ShippingSection(shippingFee: Long, estimatedDelivery: String) {
    Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFF009688))
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text("Phí vận chuyển: ₫$shippingFee", fontSize = 14.sp)
            Text(estimatedDelivery, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ShopInfoSection(shopInfo: ShopInfo?, onChatClick: () -> Unit, onViewShop: () -> Unit) {
    shopInfo?.let {
        Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.LightGray)) {
                if (it.logoUrl.isNotEmpty()) {
                    AsyncImage(model = it.logoUrl, contentDescription = null, contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.align(Alignment.Center), tint = Color.White)
                }
            }
            Text(it.name, modifier = Modifier.weight(1f).padding(start = 12.dp), fontWeight = FontWeight.Bold)
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onChatClick, 
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) { 
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chat", fontSize = 12.sp) 
                }
                OutlinedButton(
                    onClick = onViewShop, 
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) { 
                    Text("Xem Shop", fontSize = 12.sp) 
                }
            }
        }
    }
}

@Composable
fun DescriptionSection(description: String) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp).animateContentSize()) {
        Text("Mô tả sản phẩm", fontWeight = FontWeight.SemiBold)
        Text(description, modifier = Modifier.padding(top = 8.dp), fontSize = 14.sp, color = Color.DarkGray)
    }
}

@Composable
fun ProductBottomAction(
    onChatClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    onBuyNowClick: () -> Unit
) {
    Surface(shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().height(60.dp), verticalAlignment = Alignment.CenterVertically) {
            // Nút Chat
            Box(
                modifier = Modifier
                    .weight(0.7f)
                    .fillMaxHeight()
                    .clickable { onChatClick() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Chat",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text("Chat", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            VerticalDivider(modifier = Modifier.height(32.dp).width(1.dp), color = Color.LightGray.copy(alpha = 0.5f))

            // Thêm vào giỏ
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxHeight()
                    .clickable { onAddToCartClick() }
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text("Thêm vào giỏ", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Mua ngay
            Box(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .clickable { onBuyNowClick() }
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("Mua ngay", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToCartSheet(
    uiState: ProductDetailUiState, 
    onDismiss: () -> Unit, 
    onQuantityChange: (Int) -> Unit,
    onConfirm: (ProductVariant, Int) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Chọn số lượng", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = { onQuantityChange(-1) }, enabled = uiState.currentQuantity > 1) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }
                
                Text(
                    text = "${uiState.currentQuantity}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                
                IconButton(onClick = { onQuantityChange(1) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }

            Button(
                onClick = { uiState.selectedVariant?.let { onConfirm(it, uiState.currentQuantity) } },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = uiState.selectedVariant != null,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("XÁC NHẬN", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
