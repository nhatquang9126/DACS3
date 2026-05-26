package com.example.ecommerceapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecommerceapp.domain.model.Product
import com.example.ecommerceapp.ui.home.components.ProductCard
import com.example.ecommerceapp.ui.home.components.ProductCardShimmer
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSearchQueryChange: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onMessageClick: () -> Unit,
    onLoadMore: () -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo
                .visibleItemsInfo
                .lastOrNull()
                ?.index
        }
            .map { lastVisibleIndex ->
                lastVisibleIndex != null &&
                        lastVisibleIndex >= uiState.recommendedProducts.size - 3
            }
            .distinctUntilChanged()
            .filter { isNearEnd -> isNearEnd }
            .collect { onLoadMore() }
    }
    Scaffold(
        topBar = {
            HomeTopBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                cartItemCount = uiState.cartItemCount,
                unreadMessages = uiState.unreadMessages,
                onCartClick = onCartClick,
                onMessageClick = onMessageClick
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                items(3) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        ProductCardShimmer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(12.dp))
                        ProductCardShimmer(modifier = Modifier.weight(1f))
                    }
                }
            } else if (uiState.isSearching) {
                if (uiState.searchResults.isEmpty()) {
                    item {
                        Text(
                            text = "Không tìm thấy sản phẩm phù hợp",
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    items(uiState.searchResults.chunked(2)) { rowItems ->
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            ProductCard(product = rowItems[0], modifier = Modifier.weight(1f).clickable { onProductClick(rowItems[0].id) })
                            Spacer(modifier = Modifier.width(12.dp))
                            if (rowItems.size > 1) {
                                ProductCard(product = rowItems[1], modifier = Modifier.weight(1f).clickable { onProductClick(rowItems[1].id) })
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                items(uiState.recommendedProducts.chunked(2)) { rowItems ->
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        ProductCard(product = rowItems[0], modifier = Modifier.weight(1f).clickable { onProductClick(rowItems[0].id) })
                        Spacer(modifier = Modifier.width(12.dp))
                        if (rowItems.size > 1) {
                            ProductCard(product = rowItems[1], modifier = Modifier.weight(1f).clickable { onProductClick(rowItems[1].id) })
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    searchQuery: String, onSearchQueryChange: (String) -> Unit,
    cartItemCount: Int, unreadMessages: Boolean,
    onCartClick: () -> Unit, onMessageClick: () -> Unit
) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.weight(1f).height(48.dp),
                placeholder = { Text("Tìm sản phẩm, thương hiệu...", color = Color.Gray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF0F0F0), focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color.Transparent, focusedBorderColor = MaterialTheme.colorScheme.primary
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(onClick = onMessageClick) {
                BadgedBox(badge = { if (unreadMessages) Badge(modifier = Modifier.size(8.dp), containerColor = Color.Red) }) {
                    Icon(Icons.Outlined.Mail, "Messages", tint = Color.DarkGray)
                }
            }

            IconButton(onClick = onCartClick) {
                BadgedBox(badge = { if (cartItemCount > 0) Badge(containerColor = Color.Red) { Text(cartItemCount.toString(), color = Color.White) } }) {
                    Icon(Icons.Outlined.ShoppingCart, "Cart", tint = Color.DarkGray)
                }
            }
        }
    }
}
