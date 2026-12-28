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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.AquaRepository
import com.example.data.model.Order
import com.example.data.model.ProductCategory
import com.example.data.model.ServiceRequestType
import com.example.ui.admin.AdminBannersScreen
import com.example.ui.admin.AdminBomScreen
import com.example.ui.admin.AdminCustomersStaffScreen
import com.example.ui.admin.AdminDashboardHome
import com.example.ui.admin.AdminInventoryScreen
import com.example.ui.admin.AdminInvoicesScreen
import com.example.ui.admin.AdminModule
import com.example.ui.admin.AdminOrdersScreen
import com.example.ui.admin.AdminPaymentBusinessSettingsScreen
import com.example.ui.admin.AdminProductsScreen
import com.example.ui.admin.AdminQuotationsScreen
import com.example.ui.admin.AdminReportsScreen
import com.example.ui.admin.AdminServicesScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.performSignOut
import com.example.ui.customer.CartOrdersScreen
import com.example.ui.customer.CatalogScreen
import com.example.ui.customer.CustomerHomeScreen
import com.example.ui.customer.ServiceQuoteScreen
import com.example.ui.state.AquaViewModel
import com.example.ui.theme.AquaSweetTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyTint
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AquaSweetTheme {
                AquaAuthGate()
            }
        }
    }
}

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CATALOG("Catalog", Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    SERVICE("Service", Icons.Rounded.Build, Icons.Outlined.Build),
    ORDERS("Orders", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    ADMIN("Admin", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

@Composable
private fun AquaAuthGate() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AquaMainApp(currentUserId = user.uid)
        }
    }
}

@Composable
private fun AquaMainApp(currentUserId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vm: AquaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AquaViewModel(AquaRepository(db), currentUserId)
            }
        }
    )

    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val profile by vm.profile.collectAsStateWithLifecycle()
    val publicSettings by vm.publicSettings.collectAsStateWithLifecycle()
    val publishedProducts by vm.publishedProducts.collectAsStateWithLifecycle()
    val enabledBanners by vm.enabledBanners.collectAsStateWithLifecycle()
    val cart by vm.cart.collectAsStateWithLifecycle()
    val myOrders by vm.myOrders.collectAsStateWithLifecycle()
    val myQuotes by vm.myQuotes.collectAsStateWithLifecycle()
    val myServiceRequests by vm.myServiceRequests.collectAsStateWithLifecycle()
    val myInvoices by vm.myInvoices.collectAsStateWithLifecycle()

    // Admin-only states (empty & unobserved for normal customers)
    val adminProducts by vm.adminProducts.collectAsStateWithLifecycle()
    val productCosts by vm.productCosts.collectAsStateWithLifecycle()
    val pricingSettings by vm.pricingSettings.collectAsStateWithLifecycle()
    val allBanners by vm.allBanners.collectAsStateWithLifecycle()
    val allOrders by vm.allOrders.collectAsStateWithLifecycle()
    val allQuotes by vm.allQuotes.collectAsStateWithLifecycle()
    val allServices by vm.allServiceRequests.collectAsStateWithLifecycle()
    val allInvoices by vm.allInvoices.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val staffList by vm.staffList.collectAsStateWithLifecycle()
    val plantAssemblies by vm.plantAssemblies.collectAsStateWithLifecycle()
    val inventoryTxs by vm.inventoryTxs.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var catalogCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var serviceTab by remember { mutableIntStateOf(0) }
    var serviceType by remember { mutableStateOf(ServiceRequestType.INSTALLATION) }
    var quotePrefill by remember { mutableStateOf("") }
    var adminModule by remember { mutableStateOf(AdminModule.HOME) }
    var invoicePrefillOrder by remember { mutableStateOf<Order?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        toastMsg?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    val tabs = remember(isAdmin) {
        if (isAdmin) AppTab.entries else AppTab.entries.filter { it != AppTab.ADMIN }
    }
    val cartCount = cart.sumOf { it.quantity }

    if (currentTab == AppTab.ADMIN && adminModule != AdminModule.HOME) {
        BackHandler { adminModule = AdminModule.HOME }
    } else if (currentTab != AppTab.HOME) {
        BackHandler { currentTab = AppTab.HOME }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = Color.White,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    if (tab == AppTab.ADMIN) adminModule = AdminModule.HOME
                                },
                                icon = {
                                    if (tab == AppTab.ORDERS && cartCount > 0) {
                                        BadgedBox(badge = { Badge { Text("$cartCount") } }) {
                                            Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                        }
                                    } else {
                                        Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                    }
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyDeep,
                                    selectedTextColor = NavyDeep,
                                    indicatorColor = SkyTint,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = Color.White) {
                        tabs.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    currentTab = tab
                                    if (tab == AppTab.ADMIN) adminModule = AdminModule.HOME
                                },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        AppTab.HOME -> CustomerHomeScreen(
                            settings = publicSettings,
                            banners = enabledBanners,
                            products = publishedProducts,
                            loadBitmap = vm::loadBitmap,
                            onOpenCatalog = { cat ->
                                catalogCategory = cat
                                currentTab = AppTab.CATALOG
                            },
                            onOpenService = { type ->
                                serviceType = type
                                serviceTab = 0
                                currentTab = AppTab.SERVICE
                            },
                            onOpenQuote = {
                                quotePrefill = ""
                                serviceTab = 1
                                currentTab = AppTab.SERVICE
                            }
                        )

                        AppTab.CATALOG -> CatalogScreen(
                            products = publishedProducts,
                            initialCategory = catalogCategory,
                            loadBitmap = vm::loadBitmap,
                            onAddToCart = { vm.addToCart(it) },
                            onRequestQuoteFor = { prod ->
                                quotePrefill = "${prod.name} (${prod.sku})"
                                serviceTab = 1
                                currentTab = AppTab.SERVICE
                            }
                        )

                        AppTab.SERVICE -> ServiceQuoteScreen(
                            initialTab = serviceTab,
                            initialServiceType = serviceType,
                            prefillQuoteTitle = quotePrefill,
                            profile = profile,
                            myServiceRequests = myServiceRequests,
                            myQuotes = myQuotes,
                            onSubmitService = { type, cat, name, phone, addr, date, desc ->
                                vm.submitServiceRequest(type, cat, name, phone, addr, date, desc) {}
                            },
                            onSubmitQuote = { name, phone, title, src, cap, reqs ->
                                vm.submitQuoteRequest(name, phone, title, src, cap, reqs) {}
                            }
                        )

                        AppTab.ORDERS -> CartOrdersScreen(
                            cart = cart,
                            myOrders = myOrders,
                            myInvoices = myInvoices,
                            profile = profile,
                            settings = publicSettings,
                            loadBitmap = vm::loadBitmap,
                            onUpdateCartQty = vm::updateCartQty,
                            onPlaceOrder = { name, phone, addr, city, notes ->
                                vm.submitOrder(name, phone, addr, city, notes) {}
                            },
                            onCancelOrder = vm::cancelOrder,
                            onSaveProfile = vm::saveProfile,
                            onSignOut = {
                                val cm = CredentialManager.create(context)
                                performSignOut(cm, scope)
                            }
                        )

                        AppTab.ADMIN -> if (isAdmin) {
                            when (adminModule) {
                                AdminModule.HOME -> AdminDashboardHome(
                                    products = adminProducts,
                                    costs = productCosts,
                                    orders = allOrders,
                                    invoices = allInvoices,
                                    quotes = allQuotes,
                                    serviceRequests = allServices,
                                    assemblies = plantAssemblies,
                                    onOpenModule = { adminModule = it },
                                    onSeedCatalog = vm::seedCatalog
                                )

                                AdminModule.PRODUCTS -> AdminProductsScreen(
                                    products = adminProducts,
                                    costs = productCosts,
                                    pricingSettings = pricingSettings,
                                    loadBitmap = vm::loadBitmap,
                                    onUploadImage = vm::uploadImageUri,
                                    onSaveProduct = vm::saveProduct,
                                    onDeleteProduct = vm::deleteProduct,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.INVENTORY -> AdminInventoryScreen(
                                    products = adminProducts,
                                    costs = productCosts,
                                    transactions = inventoryTxs,
                                    onAdjustStock = vm::adjustStock,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.ORDERS -> AdminOrdersScreen(
                                    orders = allOrders,
                                    onUpdateStatus = vm::updateOrderStatus,
                                    onCreateInvoiceFromOrder = { ord ->
                                        invoicePrefillOrder = ord
                                        adminModule = AdminModule.INVOICES
                                    },
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.QUOTATIONS -> AdminQuotationsScreen(
                                    quotes = allQuotes,
                                    settings = publicSettings,
                                    loadBitmap = vm::loadBitmap,
                                    onSaveQuote = vm::saveQuotation,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.INVOICES -> AdminInvoicesScreen(
                                    invoices = allInvoices,
                                    products = adminProducts,
                                    prefillOrder = invoicePrefillOrder,
                                    settings = publicSettings,
                                    pricingSettings = pricingSettings,
                                    loadBitmap = vm::loadBitmap,
                                    onSaveInvoice = vm::saveInvoice,
                                    onRecordPayment = vm::recordPayment,
                                    onClearPrefill = { invoicePrefillOrder = null },
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.BOM -> AdminBomScreen(
                                    assemblies = plantAssemblies,
                                    products = adminProducts,
                                    costs = productCosts,
                                    settings = publicSettings,
                                    loadBitmap = vm::loadBitmap,
                                    onSaveAssembly = vm::savePlantAssembly,
                                    onDeleteAssembly = vm::deletePlantAssembly,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.SERVICES -> AdminServicesScreen(
                                    requests = allServices,
                                    onUpdateTicket = vm::updateServiceTicket,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.CUSTOMERS -> AdminCustomersStaffScreen(
                                    customers = allUsers,
                                    staff = staffList,
                                    onGrantStaff = vm::grantStaff,
                                    onRevokeStaff = vm::revokeStaff,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.BANNERS -> AdminBannersScreen(
                                    banners = allBanners,
                                    loadBitmap = vm::loadBitmap,
                                    onUploadImage = vm::uploadImageUri,
                                    onSaveBanner = vm::saveBanner,
                                    onDeleteBanner = vm::deleteBanner,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.PAYMENT_SETTINGS -> AdminPaymentBusinessSettingsScreen(
                                    settings = publicSettings,
                                    pricingSettings = pricingSettings,
                                    loadBitmap = vm::loadBitmap,
                                    onUploadImage = vm::uploadImageUri,
                                    onSavePublicSettings = vm::savePublicSettings,
                                    onSavePricingSettings = vm::savePricingSettings,
                                    onBack = { adminModule = AdminModule.HOME }
                                )

                                AdminModule.REPORTS -> AdminReportsScreen(
                                    products = adminProducts,
                                    costs = productCosts,
                                    orders = allOrders,
                                    invoices = allInvoices,
                                    assemblies = plantAssemblies,
                                    onBack = { adminModule = AdminModule.HOME }
                                )
                            }
                        }
                    }

                    if (isBusy) {
                        LinearProgressIndicator(
                            color = SkyBlue,
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                }
            }
        }
    }
}
