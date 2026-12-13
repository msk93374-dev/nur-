package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.*
import com.example.ui.components.RolePortalDialog
import com.example.ui.screens.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NurStoreApp(viewModel: NurStoreViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val s = state.strings
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showPortalDialog by remember { mutableStateOf(false) }
    var showCartDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val homeDest = if (state.session.role == UserRole.CUSTOMER) AppDestination.SHOP else AppDestination.DASHBOARD
    BackHandler(enabled = state.activeDestination != homeDest) {
        viewModel.navigateTo(homeDest)
    }

    val destinations = remember(state.session.role, state.activeEmployee) {
        state.availableDestinations()
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp

        if (isWideScreen) {
            // Laptop / Tablet Persistent Left Sidebar + Main Content
            Row(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.width(264.dp).fillMaxHeight()
                ) {
                    SidebarContent(
                        state = state,
                        destinations = destinations,
                        onSelectDest = { viewModel.navigateTo(it) },
                        onToggleLang = { viewModel.toggleLanguage() },
                        onOpenPortal = { showPortalDialog = true }
                    )
                }
                VerticalDivider()
                Scaffold(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        if (state.session.role == UserRole.CUSTOMER) {
                            CartFab(count = state.cartItemCount, onClick = { showCartDialog = true })
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        ActiveModuleScreen(
                            state = state,
                            viewModel = viewModel,
                            showCartDialog = showCartDialog,
                            onDismissCartDialog = { showCartDialog = false },
                            onOpenRolePortal = { showPortalDialog = true }
                        )
                    }
                }
            }
        } else {
            // Mobile Phone: Modal Drawer (for Staff/Owner extra modules) + TopAppBar + Bottom NavigationBar
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = state.session.role != UserRole.CUSTOMER,
                drawerContent = {
                    ModalDrawerSheet(modifier = Modifier.width(280.dp)) {
                        SidebarContent(
                            state = state,
                            destinations = destinations,
                            onSelectDest = {
                                viewModel.navigateTo(it)
                                scope.launch { drawerState.close() }
                            },
                            onToggleLang = { viewModel.toggleLanguage() },
                            onOpenPortal = {
                                scope.launch { drawerState.close() }
                                showPortalDialog = true
                            }
                        )
                    }
                }
            ) {
                val mobilePrimaryTabs = remember(destinations, state.session.role) {
                    if (state.session.role == UserRole.CUSTOMER) {
                        destinations
                    } else {
                        destinations.take(4)
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                if (state.session.role != UserRole.CUSTOMER) {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("mobile_drawer_btn")
                                    ) {
                                        Icon(Icons.Rounded.Menu, contentDescription = "Menu")
                                    }
                                } else {
                                    Image(
                                        painter = painterResource(id = R.drawable.nur_store_icon),
                                        contentDescription = s.storeName,
                                        modifier = Modifier
                                            .padding(start = 12.dp)
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = s.storeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${s.tagline} • ${state.operatorRoleLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                AssistChip(
                                    onClick = { viewModel.toggleLanguage() },
                                    label = {
                                        Text(
                                            if (state.session.language == AppLanguage.BENGALI) "EN" else "বাংলা",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    modifier = Modifier.padding(end = 4.dp).testTag("topbar_lang_btn")
                                )
                                IconButton(
                                    onClick = { showPortalDialog = true },
                                    modifier = Modifier.testTag("topbar_portal_btn")
                                ) {
                                    Icon(Icons.Rounded.SwitchAccount, contentDescription = s.switchPortal)
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            mobilePrimaryTabs.forEach { dest ->
                                NavigationBarItem(
                                    selected = state.activeDestination == dest,
                                    onClick = { viewModel.navigateTo(dest) },
                                    icon = { Icon(destIcon(dest), contentDescription = destLabel(dest, s)) },
                                    label = {
                                        Text(
                                            destLabel(dest, s),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}")
                                )
                            }
                        }
                    },
                    floatingActionButton = {
                        if (state.session.role == UserRole.CUSTOMER && state.activeDestination == AppDestination.SHOP) {
                            CartFab(count = state.cartItemCount, onClick = { showCartDialog = true })
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        ActiveModuleScreen(
                            state = state,
                            viewModel = viewModel,
                            showCartDialog = showCartDialog,
                            onDismissCartDialog = { showCartDialog = false },
                            onOpenRolePortal = { showPortalDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showPortalDialog) {
        RolePortalDialog(
            state = state,
            onDismiss = { showPortalDialog = false },
            onSwitchCustomer = viewModel::switchToCustomer,
            onSwitchOwner = viewModel::switchToOwner,
            onSwitchEmployee = viewModel::switchToEmployee
        )
    }
}

@Composable
private fun SidebarContent(
    state: NurUiState,
    destinations: List<AppDestination>,
    onSelectDest: (AppDestination) -> Unit,
    onToggleLang: () -> Unit,
    onOpenPortal: () -> Unit
) {
    val s = state.strings
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.nur_store_icon),
                contentDescription = s.storeName,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            )
            Column {
                Text(s.storeName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(s.tagline, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }

        // Language & Portal Quick Controls
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = onToggleLang,
                modifier = Modifier.weight(1f).testTag("sidebar_lang_btn")
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (state.session.language == AppLanguage.BENGALI) "English" else "বাংলা")
            }
            OutlinedButton(
                onClick = onOpenPortal,
                modifier = Modifier.weight(1f).testTag("sidebar_portal_btn")
            ) {
                Icon(Icons.Rounded.SwitchAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(state.operatorRoleLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        destinations.forEach { dest ->
            NavigationDrawerItem(
                selected = state.activeDestination == dest,
                onClick = { onSelectDest(dest) },
                icon = { Icon(destIcon(dest), contentDescription = null) },
                label = { Text(destLabel(dest, s), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("sidebar_nav_${dest.name.lowercase()}")
            )
        }

        Spacer(Modifier.weight(1f))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(state.operatorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(s.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun CartFab(count: Int, onClick: () -> Unit) {
    ExtendedFloatingActionButton(
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    if (count > 0) {
                        Badge { Text("$count") }
                    }
                }
            ) {
                Icon(Icons.Rounded.ShoppingCart, contentDescription = "Cart")
            }
        },
        text = { Text("Cart ($count)") },
        modifier = Modifier.testTag("cart_fab")
    )
}

@Composable
private fun ActiveModuleScreen(
    state: NurUiState,
    viewModel: NurStoreViewModel,
    showCartDialog: Boolean,
    onDismissCartDialog: () -> Unit,
    onOpenRolePortal: () -> Unit
) {
    when (state.activeDestination) {
        AppDestination.SHOP -> CustomerShopScreen(
            state = state,
            wishlistOnly = false,
            onToggleWishlist = viewModel::toggleWishlist,
            onAddToCart = viewModel::addToCart,
            onUpdateCartQty = viewModel::updateCartQuantity,
            onCheckout = viewModel::checkoutCart,
            onShowCartSheet = showCartDialog,
            onDismissCartSheet = onDismissCartDialog
        )
        AppDestination.WISHLIST -> CustomerShopScreen(
            state = state,
            wishlistOnly = true,
            onToggleWishlist = viewModel::toggleWishlist,
            onAddToCart = viewModel::addToCart,
            onUpdateCartQty = viewModel::updateCartQuantity,
            onCheckout = viewModel::checkoutCart,
            onShowCartSheet = showCartDialog,
            onDismissCartSheet = onDismissCartDialog
        )
        AppDestination.MY_ORDERS -> CustomerOrdersScreen(
            state = state,
            onCancelOrder = { orderId -> viewModel.updateOrderStatus(orderId, OrderStatus.CANCELLED) }
        )
        AppDestination.DASHBOARD -> AdminDashboardScreen(
            state = state,
            onNavigate = viewModel::navigateTo,
            onUpdateOrderStatus = viewModel::updateOrderStatus
        )
        AppDestination.INVENTORY -> InventoryScreen(
            state = state,
            onSaveProduct = viewModel::saveProduct,
            onRecordStockMovement = viewModel::recordStockMovement
        )
        AppDestination.SHOP_ORDERS -> ShopOrdersManageScreen(
            state = state,
            onUpdateOrderStatus = viewModel::updateOrderStatus
        )
        AppDestination.KHATA -> KhataScreen(
            state = state,
            onSaveCustomer = viewModel::saveKhataCustomer,
            onRecordTransaction = viewModel::recordKhataTx
        )
        AppDestination.EMI -> EmiScreen(
            state = state,
            onCreatePlan = viewModel::createEmiPlan,
            onMarkInstallmentPaid = viewModel::markEmiInstallmentPaid
        )
        AppDestination.ACCOUNTING -> AccountingScreen(
            state = state,
            onAddEntry = viewModel::addAccountingEntry
        )
        AppDestination.STAFF_LOG -> StaffAndAuditScreen(
            state = state,
            onSaveEmployee = viewModel::saveEmployee
        )
        AppDestination.BILLING -> BillingScreen(
            state = state,
            onCreatePosBill = viewModel::createPosBill
        )
        AppDestination.SETTINGS -> SettingsBackupScreen(
            state = state,
            onToggleLanguage = viewModel::toggleLanguage,
            onSetDarkMode = viewModel::setDarkMode,
            onOpenRolePortal = onOpenRolePortal,
            onLoadDemoData = viewModel::loadDemoData,
            onClearDemoData = viewModel::clearDemoData,
            onExportBackup = viewModel::exportBackupJson,
            onRestoreBackup = viewModel::restoreBackupJson
        )
    }
}

private fun destLabel(dest: AppDestination, s: AppStrings): String = when (dest) {
    AppDestination.SHOP -> s.navShop
    AppDestination.WISHLIST -> s.navWishlist
    AppDestination.MY_ORDERS -> s.navOrders
    AppDestination.DASHBOARD -> s.navDashboard
    AppDestination.INVENTORY -> s.navInventory
    AppDestination.SHOP_ORDERS -> s.navShopOrders
    AppDestination.KHATA -> s.navKhata
    AppDestination.EMI -> s.navEmi
    AppDestination.ACCOUNTING -> s.navAccounting
    AppDestination.STAFF_LOG -> s.navStaff
    AppDestination.BILLING -> s.navBilling
    AppDestination.SETTINGS -> s.navSettings
}

private fun destIcon(dest: AppDestination): ImageVector = when (dest) {
    AppDestination.SHOP -> Icons.Rounded.Storefront
    AppDestination.WISHLIST -> Icons.Rounded.Favorite
    AppDestination.MY_ORDERS -> Icons.Rounded.LocalShipping
    AppDestination.DASHBOARD -> Icons.Rounded.Dashboard
    AppDestination.INVENTORY -> Icons.Rounded.Inventory2
    AppDestination.SHOP_ORDERS -> Icons.Rounded.ShoppingBag
    AppDestination.KHATA -> Icons.Rounded.MenuBook
    AppDestination.EMI -> Icons.Rounded.CalendarMonth
    AppDestination.ACCOUNTING -> Icons.Rounded.AccountBalanceWallet
    AppDestination.STAFF_LOG -> Icons.Rounded.Badge
    AppDestination.BILLING -> Icons.Rounded.ReceiptLong
    AppDestination.SETTINGS -> Icons.Rounded.Settings
}
