package com.example.ecommerceapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecommerceapp.data.repository.*
import com.example.ecommerceapp.data.repository.AdminRepositoryImpl
import com.example.ecommerceapp.data.repository.ProductRepository
import com.example.ecommerceapp.data.repository.SellerRepositoryImpl
import com.example.ecommerceapp.domain.repository.*
import com.example.ecommerceapp.domain.usecase.seller.*
import com.example.ecommerceapp.ui.address.AddEditAddressScreen
import com.example.ecommerceapp.ui.address.AddressListScreen
import com.example.ecommerceapp.ui.address.AddressViewModel
import com.example.ecommerceapp.ui.address.AddressViewModelFactory
import com.example.ecommerceapp.ui.admin.*
import com.example.ecommerceapp.ui.auth.AuthViewModel
import com.example.ecommerceapp.ui.auth.LoginScreen
import com.example.ecommerceapp.ui.auth.RegisterScreen
import com.example.ecommerceapp.ui.cart.CartScreen
import com.example.ecommerceapp.ui.cart.CartViewModel
import com.example.ecommerceapp.ui.cart.CartViewModelFactory
import com.example.ecommerceapp.ui.checkout.CheckoutScreen
import com.example.ecommerceapp.ui.checkout.CheckoutViewModel
import com.example.ecommerceapp.ui.checkout.CheckoutViewModelFactory
import com.example.ecommerceapp.ui.checkout.OrderSuccessScreen
import com.example.ecommerceapp.ui.home.HomeScreen
import com.example.ecommerceapp.ui.home.HomeViewModel
import com.example.ecommerceapp.ui.orderhistory.OrderHistoryScreen
import com.example.ecommerceapp.ui.orderhistory.OrderHistoryViewModel
import com.example.ecommerceapp.ui.orderhistory.OrderHistoryViewModelFactory
import com.example.ecommerceapp.ui.product.ProductDetailNavigationEvent
import com.example.ecommerceapp.ui.product.ProductDetailScreen
import com.example.ecommerceapp.ui.product.ProductDetailViewModel
import com.example.ecommerceapp.ui.product.ProductDetailViewModelFactory
import com.example.ecommerceapp.ui.profile.ProfileScreen
import com.example.ecommerceapp.ui.profile.EditProfileScreen
import com.example.ecommerceapp.ui.profile.ProfileViewModel
import com.example.ecommerceapp.ui.profile.ProfileViewModelFactory
import com.example.ecommerceapp.ui.seller.dashboard.*
import com.example.ecommerceapp.ui.seller.orders.OrderManagementScreen
import com.example.ecommerceapp.ui.seller.orders.OrderManagementViewModel
import com.example.ecommerceapp.ui.seller.orders.OrderManagementViewModelFactory
import com.example.ecommerceapp.ui.seller.products.ProductManagementScreen
import com.example.ecommerceapp.ui.seller.products.ProductManagementViewModel
import com.example.ecommerceapp.ui.seller.products.ProductManagementViewModelFactory
import com.example.ecommerceapp.ui.seller.products.AddEditProductScreen
import com.example.ecommerceapp.ui.seller.registration.ShopRegistrationScreen
import com.example.ecommerceapp.ui.seller.registration.ShopRegistrationViewModel
import com.example.ecommerceapp.ui.seller.registration.ShopRegistrationViewModelFactory
import com.example.ecommerceapp.ui.chat.*
import com.example.ecommerceapp.ui.voucher.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

object Screen {
    const val Splash = "splash"
    const val Login = "login"
    const val Register = "register"
    const val Home = "home"
    const val ProductDetail = "product/{productId}"
    const val Cart = "cart"
    const val Checkout = "checkout?buyNowCartItemId={buyNowCartItemId}"
    const val Success = "success/{orderId}"
    const val AddressList = "address_list"
    const val AddEditAddress = "add_edit_address?addressId={addressId}"
    const val OrderHistory = "order_history"
    const val Profile = "profile"
    const val EditProfile = "edit_profile"
    const val VoucherWallet = "voucher_wallet"
    const val ChatList = "chat_list"
    const val ChatDetail = "chat_detail/{chatId}"

    // Seller Routes
    const val SellerRegistration = "seller_registration"
    const val SellerDashboard = "seller_dashboard"
    const val SellerProducts = "seller_products/{shopId}"
    const val SellerAddEditProduct = "seller_add_edit_product/{shopId}?productId={productId}"
    const val SellerOrders = "seller_orders/{shopId}"
    const val SellerShopProfile = "seller_shop_profile"
    const val SellerAnalytics = "seller_analytics"
    const val SellerVouchers = "seller_vouchers/{shopId}"
    const val SellerAddEditVoucher = "seller_add_edit_voucher"

    // Admin Routes
    const val AdminDashboard = "admin_dashboard"
    const val AdminProducts = "admin_products"
    const val AdminOrders = "admin_orders"
    const val AdminUsers = "admin_users"
    const val AdminCategories = "admin_categories"

    fun createProductDetailRoute(productId: String) = "product/$productId"
    fun createSuccessRoute(orderId: String) = "success/$orderId"
    fun createChatDetailRoute(chatId: String) = "chat_detail/$chatId"
    fun createCheckoutRoute(buyNowCartItemId: String? = null) =
        if (buyNowCartItemId != null) "checkout?buyNowCartItemId=$buyNowCartItemId" else "checkout"
    fun createAddEditAddressRoute(addressId: String? = null) =
        if (addressId != null) "add_edit_address?addressId=$addressId" else "add_edit_address"
    fun createSellerProductsRoute(shopId: String) = "seller_products/$shopId"
    fun createSellerAddEditProductRoute(shopId: String, productId: String? = null) =
        if (productId != null) "seller_add_edit_product/$shopId?productId=$productId" else "seller_add_edit_product/$shopId"
    fun createSellerOrdersRoute(shopId: String) = "seller_orders/$shopId"
    fun createSellerVouchersRoute(shopId: String) = "seller_vouchers/$shopId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val firestore = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    val productRepository = remember { ProductRepository() }
    val cartRepository = remember { CartRepository(firestore, auth) }
    val addressRepository = remember { AddressRepository(firestore, auth) }
    val orderRepository = remember { OrderRepository(firestore, auth) }
    val sellerRepository = remember { SellerRepositoryImpl(firestore) }
    val adminRepository = remember { AdminRepositoryImpl(firestore) }
    val chatRepository = remember { ChatRepository(firestore, auth) }
    val voucherRepository = remember { VoucherRepository(firestore, auth) }

    val cartItems by cartRepository.getCartItems().collectAsState(initial = emptyList())
    val cartItemCount = cartItems.size

    val bottomBarRoutes = listOf(Screen.Home, Screen.Cart, Screen.Profile)
    val showBottomBar = currentRoute?.split("?")?.firstOrNull() in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(
                    navController = navController,
                    currentRoute = currentRoute?.split("?")?.firstOrNull(),
                    cartItemCount = cartItemCount
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Splash) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                LaunchedEffect(Unit) {
                    delay(500)
                    val currentUser = auth.currentUser
                    if (currentUser != null) {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.Splash) { inclusive = true }
                        }
                    } else {
                        navController.navigate(Screen.Login) { popUpTo(Screen.Splash) { inclusive = true } }
                    }
                }
            }

            composable(Screen.Login) {
                val authViewModel: AuthViewModel = viewModel()
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Screen.Register) },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.Login) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Register) {
                val authViewModel: AuthViewModel = viewModel()
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.Login) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home) {
                val homeViewModel: HomeViewModel = viewModel()
                val homeState by homeViewModel.uiState.collectAsState()
                HomeScreen(
                    uiState = homeState,
                    onSearchQueryChange = homeViewModel::onSearchQueryChange,
                    onProductClick = { productId -> navController.navigate(Screen.createProductDetailRoute(productId)) },
                    onCartClick = { navController.navigate(Screen.Cart) },
                    onMessageClick = { navController.navigate(Screen.ChatList) },
                    onLoadMore = { homeViewModel.loadMoreProducts() }
                )
            }

            // Chat Screens
            composable(Screen.ChatList) {
                val chatViewModel: ChatViewModel = viewModel(factory = ChatViewModelFactory(chatRepository))
                ChatListScreen(
                    viewModel = chatViewModel,
                    onChatClick = { chatId -> navController.navigate(Screen.createChatDetailRoute(chatId)) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ChatDetail,
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                val chatViewModel: ChatViewModel = viewModel(factory = ChatViewModelFactory(chatRepository))
                ChatDetailScreen(
                    chatId = chatId,
                    viewModel = chatViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Admin Screens
            composable(Screen.AdminDashboard) {
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModelFactory(adminRepository))
                AdminDashboardScreen(
                    viewModel = adminViewModel,
                    onManageProducts = { navController.navigate(Screen.AdminProducts) },
                    onManageOrders = { navController.navigate(Screen.AdminOrders) },
                    onManageUsers = { navController.navigate(Screen.AdminUsers) },
                    onManageCategories = { navController.navigate(Screen.AdminCategories) },
                    onManageVouchers = { navController.navigate(Screen.createSellerVouchersRoute("system")) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.AdminProducts) {
                val productsViewModel: ProductManagementViewModel = viewModel(
                    factory = ProductManagementViewModelFactory(
                        GetSellerProductsUseCase(sellerRepository),
                        AddProductUseCase(sellerRepository),
                        sellerRepository
                    )
                )
                val shopId = "ADMIN_GLOBAL"
                ProductManagementScreen(
                    viewModel = productsViewModel,
                    shopId = shopId,
                    onAddProduct = { navController.navigate(Screen.createSellerAddEditProductRoute(shopId)) },
                    onEditProduct = { product -> navController.navigate(Screen.createSellerAddEditProductRoute(shopId, product.id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.AdminOrders) {
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModelFactory(adminRepository))
                AdminOrderManagementScreen(viewModel = adminViewModel, onBackClick = { navController.popBackStack() })
            }

            composable(Screen.AdminUsers) {
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModelFactory(adminRepository))
                AdminUserManagementScreen(viewModel = adminViewModel, onBackClick = { navController.popBackStack() })
            }

            composable(Screen.AdminCategories) {
                val adminViewModel: AdminViewModel = viewModel(factory = AdminViewModelFactory(adminRepository))
                AdminCategoryManagementScreen(
                    viewModel = adminViewModel,
                    adminRepository = adminRepository,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ProductDetail,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                val detailViewModel: ProductDetailViewModel = viewModel(
                    factory = ProductDetailViewModelFactory(productRepository, cartRepository, sellerRepository, chatRepository)
                )
                val detailState by detailViewModel.uiState.collectAsState()

                LaunchedEffect(productId) { detailViewModel.loadData(productId) }

                LaunchedEffect(detailViewModel.navigationEvent) {
                    detailViewModel.navigationEvent.collect { event ->
                        when (event) {
                            is ProductDetailNavigationEvent.NavigateToCheckout -> {
                                navController.navigate(Screen.createCheckoutRoute(event.cartItemId))
                            }
                            is ProductDetailNavigationEvent.NavigateToShop -> {
                                // TODO: Navigate to Shop screen if available
                            }
                            is ProductDetailNavigationEvent.NavigateToChat -> {
                                navController.navigate(Screen.createChatDetailRoute(event.chatId))
                            }
                        }
                    }
                }

                ProductDetailScreen(
                    uiState = detailState.copy(cartItemCount = cartItemCount),
                    errorEvent = detailViewModel.errorEvent,
                    onBackClick = { navController.popBackStack() },
                    onVariantSelect = { detailViewModel.selectVariant(it) },
                    onQuantityChange = { detailViewModel.updateQuantity(it) },
                    onAddToCart = { variant, quantity -> detailViewModel.addToCart(variant, quantity) },
                    onBuyNow = { variant, quantity -> detailViewModel.addToCart(variant, quantity, isBuyNow = true) },
                    onCartClick = { navController.navigate(Screen.Cart) },
                    onFilterChange = { detailViewModel.setReviewFilter(it) },
                    onImageScrollConsumed = { detailViewModel.onImageScrollConsumed() },
                    onChatClick = { detailViewModel.onChatClick() },
                    onViewShop = { detailViewModel.onViewShop() }
                )
            }

            composable(Screen.Cart) {
                val cartViewModel: CartViewModel = viewModel(factory = CartViewModelFactory(cartRepository))
                val cartState by cartViewModel.uiState.collectAsState()
                CartScreen(
                    uiState = cartState,
                    onEvent = cartViewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onCheckoutClick = { navController.navigate(Screen.createCheckoutRoute()) }
                )
            }

            composable(
                route = Screen.Checkout,
                arguments = listOf(navArgument("buyNowCartItemId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                val buyNowCartItemId = backStackEntry.arguments?.getString("buyNowCartItemId")
                val checkoutViewModel: CheckoutViewModel = viewModel(
                    factory = CheckoutViewModelFactory(
                        cartRepository,
                        addressRepository,
                        orderRepository,
                        voucherRepository,
                        firestore,
                        auth
                    )
                )
                val checkoutState by checkoutViewModel.uiState.collectAsState()

                LaunchedEffect(buyNowCartItemId) {
                    checkoutViewModel.loadCheckoutData(buyNowCartItemId)
                }

                CheckoutScreen(
                    uiState = checkoutState,
                    onEvent = checkoutViewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onChangeAddressClick = { navController.navigate(Screen.AddressList) },
                    onNavigateToSuccess = { orderId ->
                        navController.navigate(Screen.createSuccessRoute(orderId)) {
                            popUpTo(Screen.Home)
                        }
                    }
                )
            }

            composable(
                route = Screen.Success,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderSuccessScreen(
                    orderId = orderId,
                    onViewOrders = {
                        navController.navigate(Screen.OrderHistory) {
                            popUpTo(Screen.Home)
                        }
                    },
                    onContinueShopping = {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.Home) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.AddressList) {
                val addressViewModel: AddressViewModel = viewModel(factory = AddressViewModelFactory())
                AddressListScreen(
                    viewModel = addressViewModel,
                    onBackClick = { navController.popBackStack() },
                    onAddAddressClick = { navController.navigate(Screen.createAddEditAddressRoute()) },
                    onEditAddress = { address -> navController.navigate(Screen.createAddEditAddressRoute(address.id)) }
                )
            }

            composable(
                route = Screen.AddEditAddress,
                arguments = listOf(navArgument("addressId") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { backStackEntry ->
                val addressId = backStackEntry.arguments?.getString("addressId")
                val addressViewModel: AddressViewModel = viewModel(factory = AddressViewModelFactory())
                val addressState by addressViewModel.uiState.collectAsState()
                val address = if (addressId != null) addressState.addresses.find { it.id == addressId } else null

                AddEditAddressScreen(
                    viewModel = addressViewModel,
                    address = address,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.Profile) {
                val profileViewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModelFactory(voucherRepository)
                )
                ProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateToOrderHistory = { _ -> navController.navigate(Screen.OrderHistory) },
                    onAddressClick = { navController.navigate(Screen.AddressList) },
                    onVoucherWalletClick = { navController.navigate(Screen.VoucherWallet) },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login) {
                            popUpTo(0)
                        }
                    },
                    onSellerCenterClick = {
                        val userId = auth.currentUser?.uid ?: return@ProfileScreen
                        firestore.collection("shops").document(userId).get().addOnSuccessListener { doc ->
                            if (doc.exists()) {
                                navController.navigate(Screen.SellerDashboard)
                            } else {
                                navController.navigate(Screen.SellerRegistration)
                            }
                        }
                    },
                    onEditProfileClick = { navController.navigate(Screen.EditProfile) },
                    onAdminDashboardClick = { navController.navigate(Screen.AdminDashboard) }
                )
            }

            composable(Screen.EditProfile) {
                EditProfileScreen(onBackClick = { navController.popBackStack() })
            }

            composable(Screen.OrderHistory) {
                val orderHistoryViewModel: OrderHistoryViewModel = viewModel(
                    factory = OrderHistoryViewModelFactory(orderRepository, productRepository, auth)
                )
                val orderHistoryState by orderHistoryViewModel.uiState.collectAsState()

                OrderHistoryScreen(
                    uiState = orderHistoryState,
                    errorEvent = orderHistoryViewModel.errorEvent,
                    onEvent = orderHistoryViewModel::onEvent,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToCart = { navController.navigate(Screen.Cart) },
                    onMessageClick = { navController.navigate(Screen.ChatList) }
                )
            }

            // Seller Screens
            composable(Screen.SellerDashboard) {
                val dashboardViewModel: SellerDashboardViewModel = viewModel(
                    factory = SellerDashboardViewModelFactory(
                        GetShopInfoUseCase(sellerRepository),
                        GetSellerAnalyticsUseCase(sellerRepository),
                        UpdateShopUseCase(sellerRepository)
                    )
                )
                val shopId = auth.currentUser?.uid ?: ""
                SellerDashboardScreen(
                    viewModel = dashboardViewModel,
                    onManageProducts = { navController.navigate(Screen.createSellerProductsRoute(shopId)) },
                    onManageOrders = { navController.navigate(Screen.createSellerOrdersRoute(shopId)) },
                    onManageVouchers = { navController.navigate(Screen.createSellerVouchersRoute(shopId)) },
                    onChatClick = { navController.navigate(Screen.ChatList) },
                    onProfileClick = { navController.navigate(Screen.SellerShopProfile) },
                    onAnalyticsClick = { navController.navigate(Screen.SellerAnalytics) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.SellerAnalytics) {
                val dashboardViewModel: SellerDashboardViewModel = viewModel(
                    factory = SellerDashboardViewModelFactory(
                        GetShopInfoUseCase(sellerRepository),
                        GetSellerAnalyticsUseCase(sellerRepository),
                        UpdateShopUseCase(sellerRepository)
                    )
                )
                val uiState by dashboardViewModel.uiState.collectAsState()
                SellerAnalyticsScreen(
                    analytics = uiState.analytics,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.SellerShopProfile) {
                val dashboardViewModel: SellerDashboardViewModel = viewModel(
                    factory = SellerDashboardViewModelFactory(
                        GetShopInfoUseCase(sellerRepository),
                        GetSellerAnalyticsUseCase(sellerRepository),
                        UpdateShopUseCase(sellerRepository)
                    )
                )
                val uiState by dashboardViewModel.uiState.collectAsState()

                LaunchedEffect(uiState.isUpdateSuccess) {
                    if (uiState.isUpdateSuccess) {
                        navController.popBackStack()
                        dashboardViewModel.resetUpdateStatus()
                    }
                }

                uiState.shop?.let { shop ->
                    ShopProfileScreen(
                        shop = shop,
                        onUpdateShop = { dashboardViewModel.updateShop(it) },
                        onBackClick = { navController.popBackStack() }
                    )
                } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            composable(
                route = Screen.SellerProducts,
                arguments = listOf(navArgument("shopId") { type = NavType.StringType })
            ) { backStackEntry ->
                val shopId = backStackEntry.arguments?.getString("shopId") ?: ""
                val productsViewModel: ProductManagementViewModel = viewModel(
                    factory = ProductManagementViewModelFactory(
                        GetSellerProductsUseCase(sellerRepository),
                        AddProductUseCase(sellerRepository),
                        sellerRepository
                    )
                )
                ProductManagementScreen(
                    viewModel = productsViewModel,
                    shopId = shopId,
                    onAddProduct = { navController.navigate(Screen.createSellerAddEditProductRoute(shopId)) },
                    onEditProduct = { product -> navController.navigate(Screen.createSellerAddEditProductRoute(shopId, product.id)) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.SellerAddEditProduct,
                arguments = listOf(
                    navArgument("shopId") { type = NavType.StringType },
                    navArgument("productId") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val shopId = backStackEntry.arguments?.getString("shopId") ?: ""
                val productId = backStackEntry.arguments?.getString("productId")
                val productsViewModel: ProductManagementViewModel = viewModel(
                    factory = ProductManagementViewModelFactory(
                        GetSellerProductsUseCase(sellerRepository),
                        AddProductUseCase(sellerRepository),
                        sellerRepository
                    )
                )
                val uiState by productsViewModel.uiState.collectAsState()
                LaunchedEffect(shopId) { productsViewModel.loadProducts(shopId) }
                val product = if (productId != null) uiState.products.find { it.id == productId } else null
                AddEditProductScreen(
                    viewModel = productsViewModel,
                    shopId = shopId,
                    product = product,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.SellerOrders,
                arguments = listOf(navArgument("shopId") { type = NavType.StringType })
            ) { backStackEntry ->
                val shopId = backStackEntry.arguments?.getString("shopId") ?: ""
                val ordersViewModel: OrderManagementViewModel = viewModel(
                    factory = OrderManagementViewModelFactory(GetSellerOrdersUseCase(sellerRepository), sellerRepository)
                )
                OrderManagementScreen(
                    viewModel = ordersViewModel,
                    shopId = shopId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.SellerRegistration) {
                val registrationViewModel: ShopRegistrationViewModel = viewModel(
                    factory = ShopRegistrationViewModelFactory(RegisterShopUseCase(sellerRepository))
                )
                ShopRegistrationScreen(
                    viewModel = registrationViewModel,
                    onRegistrationSuccess = {
                        navController.navigate(Screen.SellerDashboard) {
                            popUpTo(Screen.SellerRegistration) { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.VoucherWallet) {
                val voucherViewModel: VoucherViewModel = viewModel(factory = VoucherViewModelFactory(voucherRepository))
                VoucherListScreen(
                    viewModel = voucherViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.SellerVouchers,
                arguments = listOf(navArgument("shopId") { type = NavType.StringType })
            ) { backStackEntry ->
                val shopId = backStackEntry.arguments?.getString("shopId") ?: ""
                val realShopId = if (shopId == "system") null else shopId
                val voucherViewModel: VoucherViewModel = viewModel(factory = VoucherViewModelFactory(voucherRepository))

                LaunchedEffect(realShopId) {
                    voucherViewModel.loadShopVouchers(realShopId)
                }

                SellerVoucherManagementScreen(
                    viewModel = voucherViewModel,
                    onAddVoucher = { navController.navigate(Screen.SellerAddEditVoucher) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(Screen.SellerAddEditVoucher) {
                val voucherViewModel: VoucherViewModel = viewModel(factory = VoucherViewModelFactory(voucherRepository))
                AddEditVoucherScreen(
                    viewModel = voucherViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomNavigationBar(
    navController: NavHostController,
    currentRoute: String?,
    cartItemCount: Int
) {
    val items = listOf(BottomNavItem.Home, BottomNavItem.Cart, BottomNavItem.Profile)
    NavigationBar(containerColor = Color.White) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    if (item is BottomNavItem.Cart && cartItemCount > 0) {
                        BadgedBox(badge = { Badge { Text(cartItemCount.toString()) } }) {
                            Icon(imageVector = if (isSelected) item.icon else item.unselectedIcon, contentDescription = item.title)
                        }
                    } else {
                        Icon(imageVector = if (isSelected) item.icon else item.unselectedIcon, contentDescription = item.title)
                    }
                },
                label = { Text(text = item.title) }
            )
        }
    }
}
