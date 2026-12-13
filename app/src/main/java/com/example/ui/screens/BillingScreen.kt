package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.*
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemLine
import com.example.data.local.OrderItemsCodec
import com.example.print.InvoicePrinter
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalNurColors

@Composable
fun BillingScreen(
    state: NurUiState,
    onCreatePosBill: (String, String, String, List<OrderItemLine>, String, (OrderEntity) -> Unit) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val context = LocalContext.current

    var showNewBillDialog by remember { mutableStateOf(false) }
    var previewOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var isThermalFormat by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.t("Billing & Print Invoices", "বিলিং ও প্রিন্ট ইনভয়েস"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showNewBillDialog = true },
                    modifier = Modifier.testTag("new_pos_bill_btn")
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.t("Create Bill", "নতুন বিল"))
                }
            }
        }

        if (state.orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = s.t("No invoices yet", "এখনও কোনো বিল তৈরি হয়নি"),
                    subtitle = s.t("Create a counter POS bill or confirm customer orders to print receipts.", "নতুন বিল তৈরি করুন অথবা অর্ডারের রসিদ প্রিন্ট করুন।")
                )
            }
        } else {
            items(state.orders, key = { it.id }) { order ->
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(order.orderCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (order.isPosBill) {
                                    AssistChip(onClick = {}, label = { Text("POS") })
                                }
                                if (order.isDemo) DemoTagBadge(s.demoBadge)
                            }
                            Text(formatInr(order.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("${order.customerName} (${order.customerPhone}) • ${order.paymentMethod}", style = MaterialTheme.typography.bodySmall)
                        Text("${items.size} ${s.t("items", "টি পণ্য")} • ${s.freeDeliveryBadge} • ${formatDateTime(order.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { previewOrder = order },
                                modifier = Modifier.testTag("preview_invoice_${order.id}")
                            ) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Preview", "প্রিভিউ"))
                            }
                            Button(
                                onClick = { InvoicePrinter.printOrderInvoice(context, order, lang, isThermalFormat) },
                                modifier = Modifier.testTag("print_invoice_${order.id}")
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.printReceipt)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewBillDialog) {
        CreatePosBillDialog(
            state = state,
            onDismiss = { showNewBillDialog = false },
            onCreate = { cust, phone, addr, lines, pay ->
                onCreatePosBill(cust, phone, addr, lines, pay) { created ->
                    showNewBillDialog = false
                    previewOrder = created
                }
            }
        )
    }

    previewOrder?.let { ord ->
        InvoicePreviewDialog(
            order = ord,
            strings = s,
            lang = lang,
            isThermal = isThermalFormat,
            onToggleThermal = { isThermalFormat = it },
            onPrint = { InvoicePrinter.printOrderInvoice(context, ord, lang, isThermalFormat) },
            onDismiss = { previewOrder = null }
        )
    }
}

@Composable
private fun CreatePosBillDialog(
    state: NurUiState,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, List<OrderItemLine>, String) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val available = state.products.filter { it.isActive && it.stockQty > 0 }
    var custName by remember { mutableStateOf("") }
    var custPhone by remember { mutableStateOf("") }
    var custAddr by remember { mutableStateOf("Meherpur, P.O. Popra, Malda 732141") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    val selectedLines = remember { mutableStateMapOf<Long, Int>() }

    val lines = available.mapNotNull { prod ->
        val qty = selectedLines[prod.id] ?: 0
        if (qty > 0) OrderItemLine(prod.id, prod.nameEn, prod.nameBn, qty, prod.sellingPrice) else null
    }
    val total = lines.sumOf { it.lineTotal }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.t("Counter Sale / Invoice", "কাউন্টার বিল তৈরি করুন")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = custName, onValueChange = { custName = it }, label = { Text(s.t("Customer Name", "ক্রেতার নাম")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("pos_cust_name"))
                OutlinedTextField(value = custPhone, onValueChange = { custPhone = it }, label = { Text(s.t("Phone", "ফোন")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = custAddr, onValueChange = { custAddr = it }, label = { Text(s.t("Address", "ঠিকানা")) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text(s.t("Select Products", "পণ্য নির্বাচন করুন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                available.forEach { prod ->
                    val qty = selectedLines[prod.id] ?: 0
                    val name = if (lang == AppLanguage.BENGALI) prod.nameBn else prod.nameEn
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("${formatInr(prod.sellingPrice)} • Stock: ${prod.stockQty}", style = MaterialTheme.typography.labelSmall)
                            }
                            IconButton(onClick = { if (qty > 0) selectedLines[prod.id] = qty - 1 }) {
                                Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Remove")
                            }
                            Text("$qty", fontWeight = FontWeight.Bold)
                            IconButton(onClick = { if (qty < prod.stockQty) selectedLines[prod.id] = qty + 1 }) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Add")
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = paymentMethod == "CASH", onClick = { paymentMethod = "CASH" }, label = { Text(s.t("Cash", "নগদ")) })
                    FilterChip(selected = paymentMethod == "UPI", onClick = { paymentMethod = "UPI" }, label = { Text("UPI") })
                }
                Text("${s.t("Grand Total", "সর্বমোট")}: ${formatInr(total)} (${s.freeDeliveryBadge})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (custName.isNotBlank() && lines.isNotEmpty()) {
                        onCreate(custName, custPhone.ifBlank { "N/A" }, custAddr, lines, paymentMethod)
                    }
                },
                enabled = custName.isNotBlank() && lines.isNotEmpty(),
                modifier = Modifier.testTag("confirm_pos_bill_btn")
            ) { Text(s.t("Generate Bill", "বিল তৈরি করুন")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(s.cancel) } }
    )
}

@Composable
private fun InvoicePreviewDialog(
    order: OrderEntity,
    strings: AppStrings,
    lang: AppLanguage,
    isThermal: Boolean,
    onToggleThermal: (Boolean) -> Unit,
    onPrint: () -> Unit,
    onDismiss: () -> Unit
) {
    val items = OrderItemsCodec.decode(order.itemsJson)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${strings.t("Invoice", "ইনভয়েস")} ${order.orderCode}")
                FilterChip(
                    selected = isThermal,
                    onClick = { onToggleThermal(!isThermal) },
                    label = { Text(if (isThermal) "80mm" else "A4") }
                )
            }
        },
        text = {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(StoreConstants.STORE_NAME, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(strings.tagline, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(StoreConstants.ADDRESS_EN, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    HorizontalDivider()
                    Text("${strings.t("Customer", "ক্রেতা")}: ${order.customerName} (${order.customerPhone})", style = MaterialTheme.typography.bodySmall)
                    Text("${strings.t("Address", "ঠিকানা")}: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                    Text("${strings.t("Date", "তারিখ")}: ${formatDateTime(order.createdAt)}", style = MaterialTheme.typography.bodySmall)
                    HorizontalDivider()
                    items.forEach { line ->
                        val title = if (lang == AppLanguage.BENGALI && line.nameBn.isNotBlank()) line.nameBn else line.nameEn
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$title × ${line.qty}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text(formatInr(line.lineTotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.t("Delivery", "ডেলিভারি"), style = MaterialTheme.typography.bodySmall)
                        Text("${strings.freeDeliveryBadge} (₹0)", style = MaterialTheme.typography.bodySmall, color = LocalNurColors.current.success, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.t("Grand Total", "সর্বমোট"), fontWeight = FontWeight.Bold)
                        Text(formatInr(order.totalAmount), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onPrint, modifier = Modifier.testTag("dialog_print_btn")) {
                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.printReceipt)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.close) } }
    )
}
