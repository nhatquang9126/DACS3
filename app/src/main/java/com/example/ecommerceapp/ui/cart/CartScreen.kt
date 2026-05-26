
package com.example.ecommerceapp.ui.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecommerceapp.domain.model.CartItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    uiState: CartUiState,
    onEvent: (CartEvent) -> Unit,
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit
) {
    val totalItemsInCart by remember(uiState.items) {
        derivedStateOf {
            uiState.items.sumOf { it.quantity }
        }
    }

    val selectedItems by remember(uiState.items) {
        derivedStateOf {
            uiState.items.filter { it.selected }
        }
    }

    val totalCheckoutQuantity by remember(selectedItems) {
        derivedStateOf {
            selectedItems.sumOf { it.quantity }
        }
    }

    val totalGoodsPrice by remember(selectedItems) {
        derivedStateOf {
            selectedItems.sumOf {
                it.price * it.quantity
            }
        }
    }

    val finalPrice by remember(
        totalGoodsPrice,
        uiState.shippingFee,
        uiState.discount
    ) {
        derivedStateOf {
            if (totalGoodsPrice > 0) {
                totalGoodsPrice +
                        uiState.shippingFee -
                        uiState.discount
            } else {
                0L
            }
        }
    }

    val isAllSelected by remember(uiState.items) {
        derivedStateOf {
            val inStockItems =
                uiState.items.filter {
                    !it.isOutOfStock
                }

            inStockItems.isNotEmpty() &&
                    inStockItems.all {
                        it.selected
                    }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Giỏ hàng ($totalItemsInCart)")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (uiState.items.isNotEmpty()) {
                CartBottomBar(
                    isAllSelected = isAllSelected,
                    totalPrice = finalPrice,
                    checkoutCount = totalCheckoutQuantity,
                    onToggleAll = {
                        onEvent(
                            CartEvent.OnToggleAll(it)
                        )
                    },
                    onCheckout = onCheckoutClick
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            if (uiState.items.isEmpty()) {
                EmptyCartState()
            } else {
                val groupedItems =
                    uiState.items.groupBy {
                        it.shopId
                    }

                LazyColumn {
                    groupedItems.forEach { (shopId, itemsInShop) ->
                        val shopName =
                            itemsInShop.first().shopName

                        val isShopSelected =
                            itemsInShop
                                .filter {
                                    !it.isOutOfStock
                                }
                                .all {
                                    it.selected
                                }

                        item {
                            ShopHeader(
                                shopName = shopName,
                                isChecked = isShopSelected,
                                onCheckedChange = {
                                    onEvent(
                                        CartEvent.OnToggleShop(
                                            shopId,
                                            it
                                        )
                                    )
                                }
                            )
                        }

                        items(
                            itemsInShop,
                            key = { it.id }
                        ) { item ->
                            CartItemRow(
                                item = item,
                                onCheckedChange = {
                                    onEvent(CartEvent.OnToggleItem(item.id, it))
                                },
                                onQuantityChange = {
                                    onEvent(CartEvent.OnUpdateQuantity(item.id, it))
                                },
                                onDelete = {
                                    onEvent(CartEvent.OnDeleteItem(item.id))
                                }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyCartState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.ShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = Color.LightGray
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Giỏ hàng trống",
            color = Color.Gray
        )
    }
}

@Composable
fun ShopHeader(
    shopName: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = shopName,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onCheckedChange: (Boolean) -> Unit,
    onQuantityChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.selected,
            onCheckedChange = onCheckedChange,
            enabled = !item.isOutOfStock
        )

        AsyncImage(
            model = item.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.LightGray),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.name,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                IconButton(
                    onClick = onDelete
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.variant,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₫${item.price}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                QuantitySelector(
                    quantity = item.quantity,
                    stock = item.stock,
                    onQuantityChange = onQuantityChange
                )
            }
        }
    }
}

@Composable
fun QuantitySelector(
    quantity: Int,
    stock: Int,
    onQuantityChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.background(
            Color.White,
            RoundedCornerShape(4.dp)
        )
    ) {
        Text(
            text = "-",
            modifier = Modifier
                .clickable(
                    enabled = quantity > 1
                ) {
                    onQuantityChange(false)
                }
                .padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                )
                .alpha(
                    if (quantity > 1) 1f else 0.3f
                )
        )

        Text("$quantity")

        Text(
            text = "+",
            modifier = Modifier
                .clickable(
                    enabled = quantity < stock
                ) {
                    onQuantityChange(true)
                }
                .padding(
                    horizontal = 12.dp,
                    vertical = 4.dp
                )
                .alpha(
                    if (quantity < stock) 1f else 0.3f
                )
        )
    }
}

@Composable
fun CartBottomBar(
    isAllSelected: Boolean,
    totalPrice: Long,
    checkoutCount: Int,
    onToggleAll: (Boolean) -> Unit,
    onCheckout: () -> Unit
) {
    Surface(
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isAllSelected,
                onCheckedChange = onToggleAll
            )

            Text("Tất cả")

            Spacer(modifier = Modifier.weight(1f))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "₫$totalPrice",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "($checkoutCount sản phẩm)",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Button(
                onClick = onCheckout,
                enabled = checkoutCount > 0
            ) {
                Text("Mua hàng")
            }
        }
    }
}
