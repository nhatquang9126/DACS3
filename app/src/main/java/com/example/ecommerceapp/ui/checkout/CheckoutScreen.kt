package com.example.ecommerceapp.ui.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ecommerceapp.domain.model.Address
import com.example.ecommerceapp.domain.model.CartItem
import com.example.ecommerceapp.domain.model.Voucher
import com.example.ecommerceapp.domain.model.VoucherType
import com.example.ecommerceapp.domain.model.PaymentMethod

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    uiState: CheckoutUiState,
    onEvent: (CheckoutEvent) -> Unit,
    onBackClick: () -> Unit,
    onChangeAddressClick: () -> Unit,
    onNavigateToSuccess: (String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showVoucherSheet by remember { mutableStateOf(false) }
    var showPaymentSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isOrderSuccess, uiState.orderId) {
        if (uiState.isOrderSuccess && uiState.orderId != null) {
            onNavigateToSuccess(uiState.orderId)
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onEvent(CheckoutEvent.OnClearError)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Thanh toán", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            CheckoutBottomBar(
                uiState = uiState,
                onPlaceOrder = { onEvent(CheckoutEvent.OnPlaceOrder) }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues).background(Color(0xFFF5F5F5)),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                AddressSection(address = uiState.address, onChangeAddressClick = onChangeAddressClick)
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                OrderSummaryHeader(count = uiState.selectedItems.size)
            }

            items(items = uiState.selectedItems, key = { it.id }) { item ->
                CheckoutItemRow(item = item)
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                VoucherSection(
                    selectedVoucher = uiState.selectedVoucher,
                    onClick = { showVoucherSheet = true }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                PaymentMethodSection(
                    selectedMethod = uiState.paymentMethod,
                    walletBalance = uiState.walletBalance,
                    onClick = { showPaymentSheet = true }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                ShippingSection(shippingFee = uiState.shippingFee)
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                SummarySection(uiState = uiState)
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }

        if (showVoucherSheet) {
            VoucherSelectionSheet(
                vouchers = uiState.availableVouchers,
                selectedVoucher = uiState.selectedVoucher,
                onDismiss = { showVoucherSheet = false },
                onVoucherSelect = {
                    onEvent(CheckoutEvent.OnSelectVoucher(it))
                    showVoucherSheet = false
                }
            )
        }

        if (showPaymentSheet) {
            PaymentMethodSheet(
                selectedMethod = uiState.paymentMethod,
                walletBalance = uiState.walletBalance,
                onDismiss = { showPaymentSheet = false },
                onMethodSelect = {
                    onEvent(CheckoutEvent.OnSelectPaymentMethod(it))
                    showPaymentSheet = false
                }
            )
        }
    }
}

@Composable
fun PaymentMethodSection(selectedMethod: PaymentMethod, walletBalance: Long, onClick: () -> Unit) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Phương thức thanh toán")
                Text(
                    text = selectedMethod.title,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                if (selectedMethod == PaymentMethod.WALLET) {
                    Text("Số dư: ₫$walletBalance", fontSize = 12.sp, color = Color.Gray)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodSheet(
    selectedMethod: PaymentMethod,
    walletBalance: Long,
    onDismiss: () -> Unit,
    onMethodSelect: (PaymentMethod) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Chọn phương thức thanh toán", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            PaymentMethodItem(
                method = PaymentMethod.COD,
                isSelected = selectedMethod == PaymentMethod.COD,
                onClick = { onMethodSelect(PaymentMethod.COD) }
            )
            
            PaymentMethodItem(
                method = PaymentMethod.WALLET,
                isSelected = selectedMethod == PaymentMethod.WALLET,
                subtitle = "Số dư: ₫$walletBalance",
                onClick = { onMethodSelect(PaymentMethod.WALLET) }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PaymentMethodItem(
    method: PaymentMethod,
    isSelected: Boolean,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White
        ),
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (method == PaymentMethod.COD) Icons.Default.LocalShipping else Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(method.title, fontWeight = FontWeight.Bold)
                if (subtitle != null) {
                    Text(subtitle, fontSize = 12.sp, color = Color.Gray)
                }
            }
            RadioButton(selected = isSelected, onClick = onClick)
        }
    }
}

@Composable
fun VoucherSection(selectedVoucher: Voucher?, onClick: () -> Unit) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text("Voucher của Shop", modifier = Modifier.weight(1f))
            
            if (selectedVoucher != null) {
                Text(
                    text = "Đã chọn: ${selectedVoucher.code}",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text("Chọn hoặc nhập mã", color = Color.Gray, fontSize = 14.sp)
            }
            
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherSelectionSheet(
    vouchers: List<Voucher>,
    selectedVoucher: Voucher?,
    onDismiss: () -> Unit,
    onVoucherSelect: (Voucher?) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Chọn Voucher", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (vouchers.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("Không có voucher khả dụng", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    items(vouchers) { voucher ->
                        val isSelected = selectedVoucher?.id == voucher.id
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onVoucherSelect(if(isSelected) null else voucher) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.White
                            ),
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(voucher.title, fontWeight = FontWeight.Bold)
                                    Text(voucher.description, fontSize = 12.sp, color = Color.Gray)
                                    Text("Đơn tối thiểu ₫${voucher.minOrderAmount}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                RadioButton(selected = isSelected, onClick = { onVoucherSelect(if(isSelected) null else voucher) })
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Xong")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun AddressSection(address: Address?, onChangeAddressClick: () -> Unit) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        if (address == null) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(16.dp)
                    .border(1.dp, Color.Red, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onChangeAddressClick() }
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AddLocation, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Vui lòng chọn địa chỉ nhận hàng", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onChangeAddressClick() }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(address.receiverName, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(address.phoneNumber, color = Color.Gray, fontSize = 14.sp)
                    }
                    Text("${address.detailedAddress}, ${address.ward}, ${address.district}, ${address.province}", fontSize = 13.sp, color = Color.DarkGray)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
        }
    }
}

@Composable
fun OrderSummaryHeader(count: Int) {
    Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Text("Sản phẩm thanh toán ($count)", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun CheckoutItemRow(item: CartItem) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.imageUrl,
            contentDescription = null,
            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFF5F5F5)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            if (item.variant.isNotBlank()) {
                Text("Phân loại: ${item.variant}", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("₫${item.price}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text("x${item.quantity}", color = Color.Gray)
            }
        }
    }
}

@Composable
fun ShippingSection(shippingFee: Long) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFF009688))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Giao hàng tiêu chuẩn", fontWeight = FontWeight.Medium)
                Text("Dự kiến nhận hàng sau 3 ngày", fontSize = 12.sp, color = Color.Gray)
            }
            Text("₫$shippingFee", fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SummarySection(uiState: CheckoutUiState) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
        SummaryRow("Tổng tiền hàng", "₫${uiState.totalGoodsPrice}")
        SummaryRow("Phí vận chuyển", "₫${uiState.shippingFee}")
        if (uiState.discount > 0) {
            SummaryRow("Giảm giá", "- ₫${uiState.discount}")
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tổng thanh toán", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("₫${uiState.finalPrice}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontSize = 14.sp)
    }
}

@Composable
fun CheckoutBottomBar(uiState: CheckoutUiState, onPlaceOrder: () -> Unit) {
    Surface(shadowElevation = 8.dp, color = Color.White) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Tổng thanh toán", fontSize = 12.sp, color = Color.Gray)
                Text("₫${uiState.finalPrice}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Button(
                onClick = onPlaceOrder,
                enabled = !uiState.isOrdering && uiState.address != null && uiState.selectedItems.isNotEmpty(),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(48.dp).width(150.dp)
            ) {
                if (uiState.isOrdering) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("ĐẶT HÀNG", fontWeight = FontWeight.Bold)
            }
        }
    }
}
