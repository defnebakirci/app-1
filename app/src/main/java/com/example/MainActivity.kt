package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ShopViewModel
import com.example.ui.accounting.AccountingShell
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.GulerGold
import com.example.ui.theme.GulerNavyDeep
import com.example.ui.theme.GulerYapiTheme

private object Routes {
    const val HOME = "home"
    const val CATALOG = "catalog"
    const val CART = "cart"
    const val FAVORITES = "favorites"
    const val ORDERS = "orders"
    const val CHECKOUT = "checkout"
    const val PRODUCT_DETAIL = "product/{productId}"

    fun productDetail(productId: String): String = "product/$productId"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = Routes.HOME,
        label = "Mağaza",
        iconOutlined = Icons.Outlined.Home,
        iconFilled = Icons.Filled.Home,
        testTag = "nav_home",
    ),
    TopLevelDestination(
        route = Routes.CATALOG,
        label = "Katalog",
        iconOutlined = Icons.Outlined.GridView,
        iconFilled = Icons.Filled.GridView,
        testTag = "nav_catalog",
    ),
    TopLevelDestination(
        route = Routes.CART,
        label = "Sepet",
        iconOutlined = Icons.Outlined.ShoppingBag,
        iconFilled = Icons.Filled.ShoppingBag,
        testTag = "nav_cart",
    ),
    TopLevelDestination(
        route = Routes.FAVORITES,
        label = "Favoriler",
        iconOutlined = Icons.Outlined.FavoriteBorder,
        iconFilled = Icons.Filled.Favorite,
        testTag = "nav_favorites",
    ),
    TopLevelDestination(
        route = Routes.ORDERS,
        label = "Siparişler",
        iconOutlined = Icons.Outlined.ReceiptLong,
        iconFilled = Icons.Filled.ReceiptLong,
        testTag = "nav_orders",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GulerYapiTheme {
                var showAccounting by remember { mutableStateOf(true) }
                if (showAccounting) {
                    AccountingShell(onSwitchToStore = { showAccounting = false })
                } else {
                    BackHandler { showAccounting = true }
                    GulerYapiApp(onOpenAccounting = { showAccounting = true })
                }
            }
        }
    }
}

@Composable
fun GulerYapiApp(
    onOpenAccounting: () -> Unit = {},
    viewModel: ShopViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val snackbarHostState = remember { SnackbarHostState() }

    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteProducts by viewModel.favoriteProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSort by viewModel.selectedSort.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val isTopLevelRoute = topLevelDestinations.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = GulerNavyDeep,
                        contentColor = MaterialTheme.colorScheme.surface,
                        actionColor = GulerGold,
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute == Routes.HOME) {
                    FloatingActionButton(
                        onClick = onOpenAccounting,
                        containerColor = GulerGold,
                        contentColor = GulerNavyDeep,
                        modifier = Modifier.testTag("store_to_accounting_fab"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = "Muhasebe Paneli",
                        )
                    }
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        cartCount = cartSummary.totalItemCount,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isTopLevelRoute && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        cartCount = cartSummary.totalItemCount,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                favoriteIds = favoriteIds,
                                onOpenCatalog = { category ->
                                    viewModel.selectCategory(category)
                                    navigateTopLevel(Routes.CATALOG)
                                },
                                onOpenProduct = { product ->
                                    navController.navigate(Routes.productDetail(product.id))
                                },
                                onAddToCart = { product -> viewModel.addToCart(product, 1) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenSearch = {
                                    viewModel.selectCategory(null)
                                    navigateTopLevel(Routes.CATALOG)
                                },
                            )
                        }

                        composable(Routes.CATALOG) {
                            CatalogScreen(
                                products = filteredProducts,
                                favoriteIds = favoriteIds,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedSort = selectedSort,
                                onSearchChange = viewModel::setSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectSort = viewModel::selectSort,
                                onClearFilters = viewModel::clearFilters,
                                onOpenProduct = { product ->
                                    navController.navigate(Routes.productDetail(product.id))
                                },
                                onAddToCart = { product -> viewModel.addToCart(product, 1) },
                                onToggleFavorite = viewModel::toggleFavorite,
                            )
                        }

                        composable(Routes.CART) {
                            CartScreen(
                                cartSummary = cartSummary,
                                onUpdateQuantity = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onClearCart = viewModel::clearCart,
                                onApplyPromo = viewModel::applyPromoCode,
                                onRemovePromo = viewModel::removePromoCode,
                                onOpenProduct = { product ->
                                    navController.navigate(Routes.productDetail(product.id))
                                },
                                onStartShopping = { navigateTopLevel(Routes.CATALOG) },
                                onCheckout = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.navigate(Routes.CHECKOUT)
                                },
                            )
                        }

                        composable(Routes.FAVORITES) {
                            FavoritesScreen(
                                favoriteProducts = favoriteProducts,
                                onOpenProduct = { product ->
                                    navController.navigate(Routes.productDetail(product.id))
                                },
                                onAddToCart = { product -> viewModel.addToCart(product, 1) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onBrowseCatalog = { navigateTopLevel(Routes.CATALOG) },
                            )
                        }

                        composable(Routes.ORDERS) {
                            OrdersScreen(
                                orders = orders,
                                onBrowseCatalog = { navigateTopLevel(Routes.CATALOG) },
                            )
                        }

                        composable(
                            route = Routes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId").orEmpty()
                            val product = viewModel.findProductById(productId)
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    isFavorite = product.id in favoriteIds,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                                    onAddToCart = { amount -> viewModel.addToCart(product, amount) },
                                )
                            } else {
                                LaunchedEffect(Unit) { navController.popBackStack() }
                            }
                        }

                        composable(Routes.CHECKOUT) {
                            CheckoutScreen(
                                cartSummary = cartSummary,
                                placedOrder = lastPlacedOrder,
                                onBack = { navController.popBackStack() },
                                onSubmitOrder = { name, phone, city, district, address, invoiceType, paymentMethod, note ->
                                    viewModel.submitOrder(
                                        customerName = name,
                                        phone = phone,
                                        city = city,
                                        district = district,
                                        address = address,
                                        invoiceType = invoiceType,
                                        paymentMethod = paymentMethod,
                                        note = note,
                                        onComplete = {},
                                    )
                                },
                                onGoToOrders = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.popBackStack()
                                    navigateTopLevel(Routes.ORDERS)
                                },
                                onContinueShopping = {
                                    viewModel.clearLastPlacedOrder()
                                    navController.popBackStack()
                                    navigateTopLevel(Routes.HOME)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: TopLevelDestination,
    selected: Boolean,
    cartCount: Int,
) {
    val icon = if (selected) dest.iconFilled else dest.iconOutlined
    if (dest.route == Routes.CART && cartCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = GulerGold,
                    contentColor = GulerNavyDeep,
                ) {
                    Text(
                        text = if (cartCount > 99) "99+" else cartCount.toString(),
                        maxLines = 1,
                    )
                }
            },
        ) {
            Icon(imageVector = icon, contentDescription = dest.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = dest.label)
    }
}
