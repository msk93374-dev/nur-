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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.*
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalNurColors
import kotlin.math.roundToLong

@Composable
fun EmiScreen(
    state: NurUiState,
    onCreatePlan: (String, String, String, Long, Long, Int, Long) -> Unit,
    onMarkInstallmentPaid: (Long, String, PaymentMode) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val nur = LocalNurColors.current
    val now = System.currentTimeMillis()

    var showCreateDialog by remember { mutableStateOf(false) }
    var expandedPlanId by remember { mutableStateOf<Long?>(state.emiPlans.firstOrNull()?.id) }

    // Live Calculator State
    var calcPrice by remember { mutableStateOf("35000") }
    var calcDown by remember { mutableStateOf("7000") }
    var calcMonths by remember { mutableStateOf("6") }

    val pVal = calcPrice.toLongOrNull() ?: 0L
    val dVal = calcDown.toLongOrNull() ?: 0L
    val mVal = (calcMonths.toIntOrNull() ?: 1).coerceIn(1, 60)
    val principal = (pVal - dVal).coerceAtLeast(0L)
    val monthlyEmi = (principal.toDouble() / mVal).roundToLong()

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
                    text = s.t("EMI & Installments", "ইএমআই ও কিস্তি পরিচালনা"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("create_emi_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.t("New EMI", "নতুন ইএমআই"))
                }
            }
        }

        // Built-in EMI Calculator Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(s.t("Quick EMI Calculator", "তাৎক্ষণিক ইএমআই ক্যালকুলেটর"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = calcPrice,
                            onValueChange = { calcPrice = it },
                            label = { Text(s.t("Total (₹)", "মোট দাম")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("emi_calc_price")
                        )
                        OutlinedTextField(
                            value = calcDown,
                            onValueChange = { calcDown = it },
                            label = { Text(s.t("Down (₹)", "ডাউন পেমেন্ট")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("emi_calc_down")
                        )
                        OutlinedTextField(
                            value = calcMonths,
                            onValueChange = { calcMonths = it },
                            label = { Text(s.t("Months", "মাস")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.75f).testTag("emi_calc_months")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${s.t("Loan Principal", "বাকি মূলধন")}: ${formatInr(principal)}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "${formatInr(monthlyEmi)} / ${s.t("month", "মাস")}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (state.emiPlans.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.CalendarMonth,
                    title = s.t("No EMI plans active", "কোনো ইএমআই প্ল্যান নেই"),
                    subtitle = s.t("Create an EMI installment schedule for electronics purchases.", "ইলেকট্রনিক্স বিক্রির জন্য কিস্তির প্ল্যান তৈরি করুন।")
                )
            }
        } else {
            items(state.emiPlans, key = { it.id }) { plan ->
                val installments = state.emiInstallments.filter { it.planId == plan.id }.sortedBy { it.installmentNumber }
                val paidCount = installments.count { it.isPaid }
                val remainingBalance = installments.filter { !it.isPaid }.sumOf { it.amount }
                val overdueCount = installments.count { !it.isPaid && it.dueDateMillis < now }
                val isExpanded = expandedPlanId == plan.id

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (overdueCount > 0) nur.danger else MaterialTheme.colorScheme.outlineVariant)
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
                                    Text(plan.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (plan.isDemo) DemoTagBadge(s.demoBadge)
                                }
                                Text("${plan.productName} • ${plan.customerPhone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (overdueCount > 0) {
                                StatusPill("$overdueCount ${s.overdue}", nur.dangerContainer, nur.danger)
                            } else if (remainingBalance == 0L) {
                                StatusPill(s.paid, nur.successContainer, nur.success)
                            } else {
                                StatusPill("$paidCount/${plan.months} ${s.paid}", nur.infoContainer, nur.info)
                            }
                        }

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${s.t("Monthly", "মাসিক")}: ${formatInr(plan.monthlyInstallment)} × ${plan.months}", style = MaterialTheme.typography.bodyMedium)
                            Text("${s.t("Remaining", "বাকি")}: ${formatInr(remainingBalance)}", fontWeight = FontWeight.Bold, color = if (remainingBalance > 0) nur.danger else nur.success)
                        }

                        TextButton(
                            onClick = { expandedPlanId = if (isExpanded) null else plan.id },
                            modifier = Modifier.testTag("toggle_emi_schedule_${plan.id}")
                        ) {
                            Icon(if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (isExpanded) s.t("Hide Installment Schedule", "কিস্তির তালিকা লুকান") else s.t("View Installment Schedule", "কিস্তির তালিকা দেখুন"))
                        }

                        if (isExpanded) {
                            installments.forEach { inst ->
                                val isOverdue = !inst.isPaid && inst.dueDateMillis < now
                                val statusText = when {
                                    inst.isPaid -> s.paid
                                    isOverdue -> s.overdue
                                    else -> s.due
                                }
                                val (bg, fg) = when {
                                    inst.isPaid -> nur.successContainer to nur.success
                                    isOverdue -> nur.dangerContainer to nur.danger
                                    else -> nur.warningContainer to nur.warning
                                }
                                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("#${inst.installmentNumber} • ${formatDate(inst.dueDateMillis)}", fontWeight = FontWeight.SemiBold)
                                            Text(formatInr(inst.amount), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatusPill(statusText, bg, fg)
                                            if (!inst.isPaid) {
                                                FilledTonalButton(
                                                    onClick = { onMarkInstallmentPaid(inst.id, plan.customerName, PaymentMode.CASH) },
                                                    modifier = Modifier.testTag("pay_emi_inst_${inst.id}")
                                                ) {
                                                    Text(s.markPaid)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEmiDialog(
            initialPrice = calcPrice,
            initialDown = calcDown,
            initialMonths = calcMonths,
            strings = s,
            onDismiss = { showCreateDialog = false },
            onSubmit = { cust, phone, prod, total, down, mos ->
                onCreatePlan(cust, phone, prod, total, down, mos, System.currentTimeMillis())
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateEmiDialog(
    initialPrice: String,
    initialDown: String,
    initialMonths: String,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, Long, Int) -> Unit
) {
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var total by remember { mutableStateOf(initialPrice) }
    var down by remember { mutableStateOf(initialDown) }
    var months by remember { mutableStateOf(initialMonths) }

    val tVal = total.toLongOrNull() ?: 0L
    val dVal = down.toLongOrNull() ?: 0L
    val mVal = (months.toIntOrNull() ?: 6).coerceIn(1, 60)
    val monthly = ((tVal - dVal).coerceAtLeast(0L).toDouble() / mVal).roundToLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.t("Create EMI Plan", "নতুন ইএমআই প্ল্যান")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = customer, onValueChange = { customer = it }, label = { Text(strings.t("Customer Name", "ক্রেতার নাম")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("emi_cust_name"))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.t("Phone", "ফোন")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = product, onValueChange = { product = it }, label = { Text(strings.t("Product Name", "পণ্যের নাম")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("emi_prod_name"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = total, onValueChange = { total = it }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = down, onValueChange = { down = it }, label = { Text("Down (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = months, onValueChange = { months = it }, label = { Text(strings.t("Months (1-60)", "মাস")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("${strings.t("Monthly Installment", "মাসিক কিস্তি")}: ${formatInr(monthly)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (customer.isNotBlank() && product.isNotBlank() && tVal > dVal) {
                        onSubmit(customer, phone, product, tVal, dVal, mVal)
                    }
                },
                modifier = Modifier.testTag("save_emi_plan_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
