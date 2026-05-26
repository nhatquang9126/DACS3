package com.example.ecommerceapp.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onNavigateToOrderHistory: (tab: String) -> Unit,
    onAddressClick: () -> Unit = {},
    onVoucherWalletClick: () -> Unit = {},
    onPaymentMethodClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onSellerCenterClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onAdminDashboardClick: () -> Unit = {}
) {

    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    // Theo dõi trạng thái logout từ Firebase
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onNavigateToLogin()
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "") },

                navigationIcon = {
                    TextButton(
                        onClick = onSellerCenterClick,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storefront,
                            contentDescription = "Kênh Người Bán",
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "Kênh Người Bán",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },

                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color.DarkGray
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Chỉnh sửa hồ sơ") },
                                onClick = {
                                    showMenu = false
                                    onEditProfileClick()
                                },
                                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                            )
                            if (uiState.role == "admin") {
                                DropdownMenuItem(
                                    text = { Text("Trang quản trị (Admin)") },
                                    onClick = {
                                        showMenu = false
                                        onAdminDashboardClick()
                                    },
                                    leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null) }
                                )
                            }
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
                .padding(paddingValues)
                .padding(bottom = 16.dp)
        ) {

            // =========================
            // PROFILE HEADER
            // =========================
            item {
                ProfileHeader(uiState = uiState)
            }

            // =========================
            // SELLER BANNER
            // =========================
            item {
                SellerCenterBanner(
                    onClick = onSellerCenterClick
                )
            }

            // =========================
            // ORDER SECTION
            // =========================
            item {
                Spacer(modifier = Modifier.height(12.dp))

                OrderShortcutsSection(
                    uiState = uiState,
                    onNavigateToOrderHistory = onNavigateToOrderHistory
                )
            }

            // =========================
            // MENU SECTION
            // =========================
            item {
                Spacer(modifier = Modifier.height(12.dp))

                UtilityMenuSection(
                    onAddressClick = onAddressClick,
                    onVoucherWalletClick = onVoucherWalletClick,
                    onPaymentMethodClick = onPaymentMethodClick
                )
            }

            // =========================
            // LOGOUT
            // =========================
            item {
                Spacer(modifier = Modifier.height(24.dp))

                LogoutSection(
                    onLogoutClick = {
                        viewModel.logout()
                    }
                )
            }
        }
    }
}

// =====================================
// SELLER CENTER BANNER
// =====================================
@Composable
fun SellerCenterBanner(
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier.padding(
            top = 12.dp,
            start = 12.dp,
            end = 12.dp
        )
    ) {

        Card(
            shape = RoundedCornerShape(12.dp),

            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme
                    .colorScheme
                    .primaryContainer
                    .copy(alpha = 0.6f)
            ),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            ),

            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {

                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "Bán hàng",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {

                        Text(
                            text = "Bắt đầu bán hàng ngay!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Đăng ký miễn phí, tiếp cận hàng triệu khách hàng",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onClick,

                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    ),

                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Đăng ký",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =====================================
// PROFILE HEADER
// =====================================
@Composable
fun ProfileHeader(
    uiState: ProfileUiState
) {

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Avatar
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar",
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = uiState.userName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = uiState.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(4.dp))

                val tierColor = when (uiState.membershipTier) {
                    MembershipTier.BRONZE -> Color(0xFFCD7F32)
                    MembershipTier.SILVER -> Color(0xFFC0C0C0)
                    MembershipTier.GOLD -> Color(0xFFFFD700)
                    MembershipTier.DIAMOND -> Color(0xFF00BFFF)
                }

                Surface(
                    color = tierColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = uiState.membershipTier.title,
                        color = tierColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,

                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }
        }
    }
}

// =====================================
// ORDER SHORTCUTS
// =====================================
@Composable
fun OrderShortcutsSection(
    uiState: ProfileUiState,
    onNavigateToOrderHistory: (String) -> Unit
) {

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onNavigateToOrderHistory("ALL")
                    }
                    .padding(16.dp),

                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Đơn mua",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Xem lịch sử mua hàng",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "View all",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(
                color = Color.LightGray.copy(alpha = 0.3f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),

                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                OrderShortcutItem(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "Chờ xác nhận",
                    badgeCount = uiState.pendingOrdersCount,
                    onClick = {
                        onNavigateToOrderHistory("PENDING")
                    }
                )

                OrderShortcutItem(
                    icon = Icons.Default.LocalShipping,
                    label = "Đang giao",
                    badgeCount = uiState.shippingOrdersCount,
                    onClick = {
                        onNavigateToOrderHistory("SHIPPING")
                    }
                )

                OrderShortcutItem(
                    icon = Icons.Default.Star,
                    label = "Đánh giá",
                    badgeCount = uiState.reviewOrdersCount,
                    onClick = {
                        onNavigateToOrderHistory("COMPLETED")
                    }
                )

                OrderShortcutItem(
                    icon = Icons.Default.Cancel,
                    label = "Đã hủy",
                    badgeCount = uiState.cancelledOrdersCount,
                    onClick = {
                        onNavigateToOrderHistory("CANCELLED")
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderShortcutItem(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        if (badgeCount > 0) {

            BadgedBox(
                badge = {
                    Badge(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text(text = badgeCount.toString())
                    }
                }
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(28.dp),
                    tint = Color.DarkGray
                )
            }

        } else {

            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(28.dp),
                tint = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )
    }
}

// =====================================
// UTILITY MENU
// =====================================
@Composable
fun UtilityMenuSection(
    onAddressClick: () -> Unit,
    onVoucherWalletClick: () -> Unit,
    onPaymentMethodClick: () -> Unit
) {

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {

        Column {

            MenuRowItem(
                icon = Icons.Default.LocationOn,
                title = "Sổ địa chỉ",
                onClick = onAddressClick
            )

            MenuRowItem(
                icon = Icons.Default.CardGiftcard,
                title = "Ví Voucher",
                onClick = onVoucherWalletClick
            )

            MenuRowItem(
                icon = Icons.Default.AccountBalanceWallet,
                title = "Phương thức thanh toán & Ví",
                onClick = onPaymentMethodClick
            )

            MenuRowItem(
                icon = Icons.Default.FavoriteBorder,
                title = "Sản phẩm đã thích"
            )

            MenuRowItem(
                icon = Icons.Default.History,
                title = "Đã xem gần đây"
            )

            MenuRowItem(
                icon = Icons.Default.HelpOutline,
                title = "Trung tâm hỗ trợ",
                showDivider = false
            )
        }
    }
}

@Composable
fun MenuRowItem(
    icon: ImageVector,
    title: String,
    showDivider: Boolean = true,
    onClick: () -> Unit = {}
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Arrow",
                tint = Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }

        if (showDivider) {

            HorizontalDivider(
                modifier = Modifier.padding(start = 56.dp),
                color = Color.LightGray.copy(alpha = 0.3f)
            )
        }
    }
}

// =====================================
// LOGOUT SECTION
// =====================================
@Composable
fun LogoutSection(
    onLogoutClick: () -> Unit
) {

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onLogoutClick)
                .padding(16.dp),

            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.ExitToApp,
                contentDescription = "Logout",
                tint = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Đăng xuất",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
