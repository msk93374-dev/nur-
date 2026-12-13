package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.*
import com.example.print.InvoicePrinter
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.LocalNurColors

@Composable
fun AccountingScreen(
    state: NurUiState,
    onAddEntry: (AccountingType, String, Long, PaymentMode, String) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val nur = LocalNurColors.current
    val context = LocalContext.current

    var period by remember { mutableStateOf(AccountingPeriod.THIS_MONTH) }
    var showAddDialog by remember { mutableStateOf(false) }

    val cutoffMillis = remember(period) {
        when (period) {
            AccountingPeriod.TODAY -> startOfTodayMillis()
            AccountingPeriod.THIS_MONTH -> startOfMonthMillis()
            AccountingPeriod.ALL_TIME -> 0L
        }
    }

    val entries = remember(state.accountingEntries, cutoffMillis) {
        state.accountingEntries.filter { it.timestamp >= cutoffMillis }
    }

    val salesTotal = remember(entries) { entries.filter { it.entryType == AccountingType.SALE.name }.sumOf { it.amount } }
    val otherIncomeTotal = remember(entries) { entries.filter { it.entryType == AccountingType.OTHER_INCOME.name }.sumOf { it.amount } }
    val purchaseTotal = remember(entries) { entries.filter { it.entryType == AccountingType.STOCK_PURCHASE.name }.sumOf { it.amount } }
    val expenseTotal = remember(entries) { entries.filter { it.entryType == AccountingType.EXPENSE.name }.sumOf { it.amount } }
    val netProfit = (salesTotal + otherIncomeTotal) - (purchaseTotal + expenseTotal)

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
                    text = s.t("Accounting & Profit/Loss", "হিসাব ও লাভ-ক্ষতি (P&L)"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            InvoicePrinter.printFinancialSummary(
                                context, period.label(lang), salesTotal, otherIncomeTotal, purchaseTotal, expenseTotal, netProfit, lang
                            )
                        },
                        modifier = Modifier.testTag("print_pnl_btn")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = s.printReceipt, modifier = Modifier.size(16.dp))
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_accounting_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.add)
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AccountingPeriod.entries.forEachIndexed { idx, p ->
                    SegmentedButton(
                        selected = period == p,
                        onClick = { period = p },
                        shape = SegmentedButtonDefaults.itemShape(idx, AccountingPeriod.entries.size),
                        modifier = Modifier.testTag("period_${p.name.lowercase()}")
                    ) {
                        Text(p.label(lang))
                    }
                }
            }
        }

        // Net Profit / Loss Hero Card
        item {
            val isProfit = netProfit >= 0L
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isProfit) nur.successContainer else nur.dangerContainer
                ),
                border = BorderStroke(1.dp, if (isProfit) nur.success.copy(alpha = 0.4f) else nur.danger.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isProfit) s.t("Net Profit", "নিট লাভ") else s.t("Net Loss", "নিট ক্ষতি"),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isProfit) nur.success else nur.danger,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatInr(netProfit),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isProfit) nur.success else nur.danger
                            )
                        }
                        Icon(
                            imageVector = if (isProfit) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                            contentDescription = null,
                            tint = if (isProfit) nur.success else nur.danger,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(s.t("Sales", "মোট বিক্রি"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(salesTotal), fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(s.t("Other Income", "অন্যান্য আয়"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(otherIncomeTotal), fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(s.t("Purchases", "ক্রয়"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(purchaseTotal), fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(s.t("Expenses", "খরচ"), style = MaterialTheme.typography.labelSmall)
                            Text(formatInr(expenseTotal), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = s.t("No entries in this period", "এই সময়ে কোনো হিসাব নেই"),
                    subtitle = s.t("Record daily sales, stock purchases, or shop expenses.", "দৈনিক বিক্রি, ক্রয় বা দোকানের খরচ যোগ করুন।")
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                val type = runCatching { AccountingType.valueOf(entry.entryType) }.getOrDefault(AccountingType.SALE)
                val mode = runCatching { PaymentMode.valueOf(entry.paymentMode) }.getOrDefault(PaymentMode.CASH)
                val isInflow = type == AccountingType.SALE || type == AccountingType.OTHER_INCOME
                val catLabel = runCatching { ExpenseCategory.valueOf(entry.category).label(lang) }.getOrDefault(entry.category)

                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${type.label(lang)} • $catLabel", fontWeight = FontWeight.Bold)
                                if (entry.isDemo) DemoTagBadge(s.demoBadge)
                            }
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "${mode.label(lang)} • ${entry.operatorName} • ${formatDateTime(entry.timestamp)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = (if (isInflow) "+" else "-") + formatInr(entry.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isInflow) nur.success else nur.danger
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddAccountingEntryDialog(
            strings = s,
            lang = lang,
            onDismiss = { showAddDialog = false },
            onSave = { type, cat, amt, mode, note ->
                onAddEntry(type, cat, amt, mode, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddAccountingEntryDialog(
    strings: AppStrings,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (AccountingType, String, Long, PaymentMode, String) -> Unit
) {
    var entryType by remember { mutableStateOf(AccountingType.EXPENSE) }
    var expenseCat by remember { mutableStateOf(ExpenseCategory.SHOP_RENT) }
    var customCat by remember { mutableStateOf("Counter Sales") }
    var amountText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.t("Record Accounting Entry", "নতুন হিসাব যোগ করুন")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AccountingType.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { tp ->
                                FilterChip(
                                    selected = entryType == tp,
                                    onClick = {
                                        entryType = tp
                                        customCat = when (tp) {
                                            AccountingType.SALE -> "Counter Sales"
                                            AccountingType.STOCK_PURCHASE -> "Inventory Purchase"
                                            AccountingType.OTHER_INCOME -> "Installation / Service"
                                            AccountingType.EXPENSE -> expenseCat.name
                                        }
                                    },
                                    label = { Text(tp.label(lang), maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (entryType == AccountingType.EXPENSE) {
                    Text(strings.t("Expense Category", "খরচের ধরন"), style = MaterialTheme.typography.labelLarge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ExpenseCategory.entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { ec ->
                                    FilterChip(
                                        selected = expenseCat == ec,
                                        onClick = { expenseCat = ec },
                                        label = { Text(ec.label(lang), maxLines = 1) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = customCat,
                        onValueChange = { customCat = it },
                        label = { Text(strings.t("Category", "বিভাগ")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.t("Amount (₹)", "পরিমাণ (₹)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("accounting_amount_input")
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
                    label = { Text(strings.t("Note / Details", "বিবরণ")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    if (amt > 0) {
                        val finalCat = if (entryType == AccountingType.EXPENSE) expenseCat.name else customCat.ifBlank { entryType.en }
                        onSave(entryType, finalCat, amt, mode, note)
                    }
                },
                modifier = Modifier.testTag("save_accounting_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
