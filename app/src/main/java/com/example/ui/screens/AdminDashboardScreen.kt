package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.*
import com.example.data.local.OrderItemsCodec
import com.example.print.InvoicePrinter
import com.example.ui.AppDestination
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiSummaryCard
import com.example.ui.components.OrderStatusBadge
import com.example.ui.theme.LocalNurColors

@Composable
fun AdminDashboardScreen(
    state: NurUiState,
    onNavigate: (AppDestination) -> Unit,
    onUpdateOrderStatus: (Long, OrderStatus) -> Unit
) {
    val s = state.strings
    val nur = LocalNurColors.current
    val todayStart = remember { startOfTodayMillis() }

    val todaysSales = remember(state.accountingEntries, todayStart) {
        state.accountingEntries
            .filter { it.entryType == AccountingType.SALE.name && it.timestamp >= todayStart }
            .sumOf { it.amount }
    }
    val pendingOrders = remember(state.orders) {
        state.orders.filter { it.status == OrderStatus.PENDING.name && !it.isPosBill }
    }
    val lowStockProducts = remember(state.products) {
        state.products.filter { it.isActive && it.stockQty <= it.lowStockThreshold }
    }
    val totalKhataDue = remember(state.khataCustomers) {
        state.khataCustomers.sumOf { it.currentBalance.coerceAtLeast(0L) }
    }
    val activeEmiDue = remember(state.emiInstallments) {
        state.emiInstallments.filter { !it.isPaid }.sumOf { it.amount }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = s.t("Owner & Store Control Center", "মালিক ও স্টোর ড্যাশবোর্ড"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${StoreConstants.STORE_NAME} • ${state.operatorName} (${state.operatorRoleLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Grid
        item {
            BoxWithConstraints {
                val cols = if (maxWidth >= 900.dp) 3 else 2
                val cards = listOf(
                    KpiData(
                        title = s.t("Today's Sales", "আজকের বিক্রি"),
                        value = formatInr(todaysSales),
                        subtitle = s.t("Recorded today", "আজকের মোট"),
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        accent = nur.success,
                        bg = nur.successContainer,
                        dest = AppDestination.ACCOUNTING
                    ),
                    KpiData(
                        title = s.t("Pending Orders", "অপেক্ষমান অর্ডার"),
                        value = "${pendingOrders.size}",
                        subtitle = s.t("Needs confirmation", "নিশ্চিত করা প্রয়োজন"),
                        icon = Icons.Rounded.PendingActions,
                        accent = nur.warning,
                        bg = nur.warningContainer,
                        dest = AppDestination.SHOP_ORDERS
                    ),
                    KpiData(
                        title = s.t("Low-Stock Alerts", "কম স্টক সতর্কতা"),
                        value = "${lowStockProducts.size}",
                        subtitle = s.t("Items need restock", "রিস্টক প্রয়োজন"),
                        icon = Icons.Rounded.WarningAmber,
                        accent = nur.danger,
                        bg = nur.dangerContainer,
                        dest = AppDestination.INVENTORY
                    ),
                    KpiData(
                        title = s.t("Total Khata Due", "মোট বাকি খাতা"),
                        value = formatInr(totalKhataDue),
                        subtitle = s.t("Customer receivables", "ক্রেতাদের বাকি"),
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = MaterialTheme.colorScheme.tertiary,
                        bg = MaterialTheme.colorScheme.tertiaryContainer,
                        dest = AppDestination.KHATA
                    ),
                    KpiData(
                        title = s.t("Active EMI Due", "সক্রিয় ইএমআই বাকি"),
                        value = formatInr(activeEmiDue),
                        subtitle = s.t("Upcoming & overdue", "আসন্ন ও বকেয়া কিস্তি"),
                        icon = Icons.Rounded.CalendarMonth,
                        accent = MaterialTheme.colorScheme.primary,
                        bg = MaterialTheme.colorScheme.primaryContainer,
                        dest = AppDestination.EMI
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    cards.chunked(cols).forEach { rowCards ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowCards.forEach { card ->
                                KpiSummaryCard(
                                    title = card.title,
                                    value = card.value,
                                    subtitle = card.subtitle,
                                    icon = card.icon,
                                    accentColor = card.accent,
                                    containerColor = card.bg,
                                    onClick = if (state.canAccess(card.dest)) ({ onNavigate(card.dest) }) else null,
                                    modifier = Modifier.weight(1f).testTag("kpi_${card.dest.name.lowercase()}")
                                )
                            }
                            repeat(cols - rowCards.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.t("Quick Actions", "দ্রুত কাজ"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.canAccess(AppDestination.BILLING)) {
                            Button(
                                onClick = { onNavigate(AppDestination.BILLING) },
                                modifier = Modifier.weight(1f).testTag("quick_new_bill")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("New Bill", "নতুন বিল"), maxLines = 1)
                            }
                        }
                        if (state.canAccess(AppDestination.INVENTORY)) {
                            FilledTonalButton(
                                onClick = { onNavigate(AppDestination.INVENTORY) },
                                modifier = Modifier.weight(1f).testTag("quick_add_product")
                            ) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Stock", "স্টক"), maxLines = 1)
                            }
                        }
                        if (state.canAccess(AppDestination.KHATA)) {
                            OutlinedButton(
                                onClick = { onNavigate(AppDestination.KHATA) },
                                modifier = Modifier.weight(1f).testTag("quick_khata_pay")
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Khata", "খাতা"), maxLines = 1)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = s.t("All Store Modules", "স্টোরের সকল বিভাগ"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val extraModules = listOf(
                        AppDestination.EMI to s.navEmi,
                        AppDestination.ACCOUNTING to s.navAccounting,
                        AppDestination.STAFF_LOG to s.navStaff,
                        AppDestination.BILLING to s.navBilling,
                        AppDestination.SHOP_ORDERS to s.navShopOrders,
                        AppDestination.SETTINGS to s.navSettings
                    ).filter { state.canAccess(it.first) }
                    extraModules.chunked(3).forEach { rowMods ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowMods.forEach { (dest, label) ->
                                FilledTonalButton(
                                    onClick = { onNavigate(dest) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier.weight(1f).testTag("dash_mod_${dest.name.lowercase()}")
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                            repeat(3 - rowMods.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        // Low-Stock Alerts Section
        if (lowStockProducts.isNotEmpty()) {
            item {
                Text(
                    text = s.t("Low-Stock Warnings", "কম স্টক সতর্কতা"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = nur.danger
                )
            }
            items(lowStockProducts.take(4), key = { "low_${it.id}" }) { p ->
                OutlinedCard(
                    border = BorderStroke(1.dp, nur.danger.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (state.session.language == AppLanguage.BENGALI) p.nameBn else p.nameEn, fontWeight = FontWeight.SemiBold)
                            Text("${p.brand} • ${s.t("Threshold", "সীমা")}: ${p.lowStockThreshold}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "${p.stockQty} ${s.t("left", "টি বাকি")}",
                            color = nur.danger,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Pending Orders Quick Confirm
        if (pendingOrders.isNotEmpty() && state.canAccess(AppDestination.SHOP_ORDERS)) {
            item {
                Text(
                    text = s.t("Pending Customer Orders", "অপেক্ষমান ক্রেতার অর্ডার"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(pendingOrders.take(3), key = { "pend_${it.id}" }) { ord ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${ord.orderCode} • ${ord.customerName}", fontWeight = FontWeight.Bold)
                            Text("${formatInr(ord.totalAmount)} • ${ord.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                        }
                        FilledTonalButton(onClick = { onUpdateOrderStatus(ord.id, OrderStatus.CONFIRMED) }) {
                            Text(s.t("Confirm", "নিশ্চিত"))
                        }
                    }
                }
            }
        }

        // Recent Activity Overview
        item {
            Text(
                text = s.t("Recent Store Activity", "সাম্প্রতিক কার্যক্রম"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(state.auditLogs.take(5), key = { "dash_log_${it.id}" }) { log ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.details, style = MaterialTheme.typography.bodyMedium)
                        Text("${log.operatorName} (${log.operatorRole}) • ${formatDateTime(log.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (log.isDemo) DemoTagBadge(s.demoBadge)
                }
            }
        }
    }
}

private data class KpiData(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val accent: androidx.compose.ui.graphics.Color,
    val bg: androidx.compose.ui.graphics.Color,
    val dest: AppDestination
)

@Composable
fun ShopOrdersManageScreen(
    state: NurUiState,
    onUpdateOrderStatus: (Long, OrderStatus) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val context = LocalContext.current
    var filterStatus by remember { mutableStateOf<OrderStatus?>(null) }

    val orders = remember(state.orders, filterStatus) {
        state.orders.filter { !it.isPosBill && (filterStatus == null || it.status == filterStatus?.name) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = s.t("Order Fulfillment & Delivery", "অর্ডার ও হোম ডেলিভারি পরিচালনা"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterStatus == null,
                        onClick = { filterStatus = null },
                        label = { Text(s.t("All", "সব")) }
                    )
                }
                items(listOf(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.OUT_FOR_DELIVERY, OrderStatus.DELIVERED)) { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = st },
                        label = { Text(st.label(lang), maxLines = 1) }
                    )
                }
            }
        }
        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.LocalShipping,
                    title = s.t("No orders in this filter", "এই ফিল্টারে কোনো অর্ডার নেই"),
                    subtitle = s.t("Customer orders will appear here in real time.", "ক্রেতাদের অর্ডার এখানে সাথে সাথে দেখা যাবে।")
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val currentStatus = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.PENDING)
                val items = OrderItemsCodec.decode(order.itemsJson)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(order.orderCode, fontWeight = FontWeight.Bold)
                                if (order.isDemo) DemoTagBadge(s.demoBadge)
                            }
                            OrderStatusBadge(currentStatus, lang)
                        }
                        Text("${order.customerName} (${order.customerPhone})", fontWeight = FontWeight.SemiBold)
                        Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        items.forEach { line ->
                            Text("• ${line.nameEn} × ${line.qty} (${formatInr(line.lineTotal)})", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${order.paymentMethod} • ${s.freeDeliveryBadge}", style = MaterialTheme.typography.labelMedium, color = LocalNurColors.current.success)
                            Text(formatInr(order.totalAmount), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }

                        // Status selector buttons
                        if (currentStatus != OrderStatus.DELIVERED && currentStatus != OrderStatus.CANCELLED) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val nextStatus = when (currentStatus) {
                                    OrderStatus.PENDING -> OrderStatus.CONFIRMED
                                    OrderStatus.CONFIRMED -> OrderStatus.PACKED
                                    OrderStatus.PACKED -> OrderStatus.OUT_FOR_DELIVERY
                                    OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED
                                    OrderStatus.DELIVERED, OrderStatus.CANCELLED -> null
                                }
                                nextStatus?.let { nxt ->
                                    Button(
                                        onClick = { onUpdateOrderStatus(order.id, nxt) },
                                        modifier = Modifier.weight(1f).testTag("advance_order_${order.id}")
                                    ) {
                                        Text("${s.t("Mark", "আপডেট")}: ${nxt.label(lang)}", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onUpdateOrderStatus(order.id, OrderStatus.CANCELLED) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text(s.cancel)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { InvoicePrinter.printOrderInvoice(context, order, lang, false) }
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.printReceipt)
                        }
                    }
                }
            }
        }
    }
}
