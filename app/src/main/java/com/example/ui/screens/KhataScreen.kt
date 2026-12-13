package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.*
import com.example.data.local.KhataCustomerEntity
import com.example.print.InvoicePrinter
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalNurColors

@Composable
fun KhataScreen(
    state: NurUiState,
    onSaveCustomer: (KhataCustomerEntity) -> Unit,
    onRecordTransaction: (Long, KhataTxType, Long, PaymentMode, String) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val nur = LocalNurColors.current
    val context = LocalContext.current

    var dueOnly by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var showAddCustomer by remember { mutableStateOf(false) }
    var selectedCustomerForTx by remember { mutableStateOf<KhataCustomerEntity?>(null) }
    var selectedCustomerForHistory by remember { mutableStateOf<KhataCustomerEntity?>(null) }

    val totalDue = remember(state.khataCustomers) {
        state.khataCustomers.sumOf { it.currentBalance.coerceAtLeast(0L) }
    }

    val customers = remember(state.khataCustomers, dueOnly, search) {
        val q = search.trim().lowercase()
        state.khataCustomers.filter { c ->
            val matchDue = !dueOnly || c.currentBalance > 0L
            val matchQ = q.isEmpty() || c.name.lowercase().contains(q) || c.phone.contains(q)
            matchDue && matchQ
        }
    }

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
                Column {
                    Text(
                        text = s.t("Digital Customer Khata", "ডিজিটাল বাকি খাতা"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${s.t("Total Outstanding Due", "মোট পাওনা")}: ${formatInr(totalDue)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = nur.danger,
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = { showAddCustomer = true },
                    modifier = Modifier.testTag("add_khata_customer_btn")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.add)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(s.t("Search customer or phone", "ক্রেতার নাম বা ফোন খুঁজুন")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("khata_search")
                )
                FilterChip(
                    selected = dueOnly,
                    onClick = { dueOnly = !dueOnly },
                    label = { Text(s.dueOnly) },
                    modifier = Modifier.testTag("khata_due_only_chip")
                )
            }
        }

        if (customers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.MenuBook,
                    title = s.t("No Khata accounts found", "কোনো বাকি খাতা পাওয়া যায়নি"),
                    subtitle = s.t("Add a customer to track Baki sales and payments.", "বাকি ও জমার হিসাব রাখতে নতুন ক্রেতা যোগ করুন।")
                )
            }
        } else {
            items(customers, key = { it.id }) { cust ->
                val overLimit = cust.creditLimit > 0 && cust.currentBalance > cust.creditLimit
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (overLimit) nur.danger else MaterialTheme.colorScheme.outlineVariant)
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
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(cust.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (cust.isDemo) DemoTagBadge(s.demoBadge)
                                }
                                Text("${cust.phone} • ${cust.address}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatInr(cust.currentBalance),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cust.currentBalance > 0) nur.danger else nur.success
                                )
                                Text(
                                    text = "${s.t("Limit", "সীমা")}: ${formatInr(cust.creditLimit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (cust.creditLimit > 0) {
                            val ratio = (cust.currentBalance.toFloat() / cust.creditLimit.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (overLimit) nur.danger else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { selectedCustomerForTx = cust },
                                modifier = Modifier.weight(1f).testTag("khata_tx_btn_${cust.id}")
                            ) {
                                Icon(Icons.Rounded.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Entry", "লেনদেন"))
                            }
                            FilledTonalButton(
                                onClick = { selectedCustomerForHistory = cust },
                                modifier = Modifier.weight(1f).testTag("khata_hist_btn_${cust.id}")
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Ledger", "হিসাব"))
                            }
                            OutlinedButton(
                                onClick = {
                                    val txs = state.khataTransactions.filter { it.customerId == cust.id }
                                    InvoicePrinter.printKhataStatement(context, cust, txs, lang)
                                }
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = s.printReceipt, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomer) {
        AddKhataCustomerDialog(
            strings = s,
            onDismiss = { showAddCustomer = false },
            onSave = {
                onSaveCustomer(it)
                showAddCustomer = false
            }
        )
    }

    selectedCustomerForTx?.let { cust ->
        RecordKhataTxDialog(
            customer = cust,
            strings = s,
            lang = lang,
            onDismiss = { selectedCustomerForTx = null },
            onSubmit = { type, amount, mode, note ->
                onRecordTransaction(cust.id, type, amount, mode, note)
                selectedCustomerForTx = null
            }
        )
    }

    selectedCustomerForHistory?.let { cust ->
        val txs = state.khataTransactions.filter { it.customerId == cust.id }
        AlertDialog(
            onDismissRequest = { selectedCustomerForHistory = null },
            title = { Text("${cust.name} — ${s.t("Ledger History", "লেনদেনের বিবরণ")}") },
            text = {
                if (txs.isEmpty()) {
                    Text(s.t("No transactions recorded yet.", "এখনও কোনো লেনদেন হয়নি।"))
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(txs, key = { it.id }) { tx ->
                            val txType = runCatching { KhataTxType.valueOf(tx.type) }.getOrDefault(KhataTxType.PAYMENT)
                            val mode = runCatching { PaymentMode.valueOf(tx.paymentMode) }.getOrDefault(PaymentMode.CASH)
                            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(txType.label(lang), fontWeight = FontWeight.Bold)
                                        Text(
                                            formatInr(tx.amount),
                                            fontWeight = FontWeight.Bold,
                                            color = if (txType == KhataTxType.CREDIT_SALE) nur.danger else nur.success
                                        )
                                    }
                                    Text("${s.t("Balance", "ব্যালেন্স")}: ${formatInr(tx.balanceBefore)} → ${formatInr(tx.balanceAfter)}", style = MaterialTheme.typography.bodySmall)
                                    Text("${mode.label(lang)} • ${tx.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${tx.operatorName} • ${formatDateTime(tx.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedCustomerForHistory = null }) { Text(s.close) }
            }
        )
    }
}

@Composable
private fun AddKhataCustomerDialog(
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (KhataCustomerEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("Malda, WB") }
    var limit by remember { mutableStateOf("25000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.t("New Khata Customer", "নতুন বাকি খাতা ক্রেতা")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.t("Customer Name", "নাম")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("khata_cust_name"))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.t("Phone Number", "ফোন নম্বর")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth().testTag("khata_cust_phone"))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(strings.t("Address", "ঠিকানা")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = limit, onValueChange = { limit = it }, label = { Text(strings.t("Credit Limit (₹)", "ক্রেডিট লিমিট (₹)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(
                            KhataCustomerEntity(
                                name = name.trim(),
                                phone = phone.trim(),
                                address = address.trim(),
                                creditLimit = limit.toLongOrNull() ?: 25000L,
                                currentBalance = 0L,
                                updatedAt = System.currentTimeMillis(),
                                isDemo = false
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_khata_cust_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
private fun RecordKhataTxDialog(
    customer: KhataCustomerEntity,
    strings: AppStrings,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (KhataTxType, Long, PaymentMode, String) -> Unit
) {
    var txType by remember { mutableStateOf(KhataTxType.PAYMENT) }
    var amountText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }

    val amountVal = amountText.toLongOrNull() ?: 0L
    val projectedBalance = when (txType) {
        KhataTxType.CREDIT_SALE -> customer.currentBalance + amountVal
        KhataTxType.PAYMENT, KhataTxType.ADVANCE -> customer.currentBalance - amountVal
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${customer.name} (${formatInr(customer.currentBalance)})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                KhataTxType.entries.forEach { tp ->
                    FilterChip(
                        selected = txType == tp,
                        onClick = { txType = tp },
                        label = { Text(tp.label(lang)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.t("Amount (₹)", "টাকার পরিমাণ (₹)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("khata_tx_amount")
                )
                Text(
                    text = "${strings.t("After Entry Balance", "লেনদেনের পর ব্যালেন্স")}: ${formatInr(projectedBalance)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMode.entries.forEach { pm ->
                        FilterChip(
                            selected = mode == pm,
                            onClick = { mode = pm },
                            label = { Text(pm.label(lang), maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.t("Note / Bill Ref", "নোট / বিল নম্বর")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (amountVal > 0) onSubmit(txType, amountVal, mode, note) },
                enabled = amountVal > 0,
                modifier = Modifier.testTag("save_khata_tx_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
