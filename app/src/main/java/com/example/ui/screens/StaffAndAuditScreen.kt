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
import com.example.core.AppStrings
import com.example.core.formatDateTime
import com.example.data.local.EmployeeEntity
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalNurColors

@Composable
fun StaffAndAuditScreen(
    state: NurUiState,
    onSaveEmployee: (EmployeeEntity) -> Unit
) {
    val s = state.strings
    val nur = LocalNurColors.current

    var subTab by remember { mutableIntStateOf(0) }
    var editingEmployee by remember { mutableStateOf<EmployeeEntity?>(null) }
    var showAddStaff by remember { mutableStateOf(false) }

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
                    text = s.t("Staff & Audit Log", "কর্মচারী ও অডিট লগ"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (subTab == 0) {
                    Button(
                        onClick = { showAddStaff = true },
                        modifier = Modifier.testTag("add_staff_btn")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.add)
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text(s.t("Employees (${state.employees.size})", "কর্মচারী (${state.employees.size})"))
                }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text(s.t("Audit Log (${state.auditLogs.size})", "অডিট লগ (${state.auditLogs.size})"))
                }
            }
        }

        if (subTab == 0) {
            if (state.employees.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Badge,
                        title = s.t("No employees added", "কোনো কর্মচারী নেই"),
                        subtitle = s.t("Add store staff and assign module permissions.", "কর্মচারী যোগ করে কাজের অনুমতি নির্ধারণ করুন।")
                    )
                }
            } else {
                items(state.employees, key = { it.id }) { emp ->
                    val perms = buildList {
                        if (emp.permInventory) add(s.navInventory)
                        if (emp.permOrders) add(s.navShopOrders)
                        if (emp.permKhata) add(s.navKhata)
                        if (emp.permEmi) add(s.navEmi)
                        if (emp.permAccounting) add(s.navAccounting)
                        if (emp.permBilling) add(s.navBilling)
                    }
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(emp.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (emp.isDemo) DemoTagBadge(s.demoBadge)
                                    }
                                    Text("${emp.roleTitle} • ${emp.phone} • PIN: ${emp.pinCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(
                                    text = if (emp.isActive) s.active else s.inactive,
                                    containerColor = if (emp.isActive) nur.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (emp.isActive) nur.success else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${s.t("Permissions", "অনুমতি")}: ${if (perms.isEmpty()) "None" else perms.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { editingEmployee = emp }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.edit)
                                }
                                FilledTonalButton(
                                    onClick = { onSaveEmployee(emp.copy(isActive = !emp.isActive)) },
                                    modifier = Modifier.testTag("toggle_staff_${emp.id}")
                                ) {
                                    Text(if (emp.isActive) s.t("Deactivate", "নিষ্ক্রিয় করুন") else s.t("Activate", "সক্রিয় করুন"))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (state.auditLogs.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.FactCheck,
                        title = s.t("Audit log is empty", "অডিট লগ খালি"),
                        subtitle = s.t("Stock updates, orders, and ledger actions are logged automatically.", "স্টক, অর্ডার ও খাতার প্রতিটি পরিবর্তন এখানে সংরক্ষিত হবে।")
                    )
                }
            } else {
                items(state.auditLogs, key = { it.id }) { log ->
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(log.action, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                if (log.isDemo) DemoTagBadge(s.demoBadge)
                            }
                            Text(log.details, style = MaterialTheme.typography.bodyMedium)
                            Text("${log.operatorName} (${log.operatorRole}) • ${formatDateTime(log.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddStaff || editingEmployee != null) {
        StaffEditorDialog(
            existing = editingEmployee,
            strings = s,
            onDismiss = { showAddStaff = false; editingEmployee = null },
            onSave = {
                onSaveEmployee(it)
                showAddStaff = false
                editingEmployee = null
            }
        )
    }
}

@Composable
private fun StaffEditorDialog(
    existing: EmployeeEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (EmployeeEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var roleTitle by remember { mutableStateOf(existing?.roleTitle ?: "Sales Executive") }
    var pinCode by remember { mutableStateOf(existing?.pinCode ?: "4444") }
    var permInventory by remember { mutableStateOf(existing?.permInventory ?: true) }
    var permOrders by remember { mutableStateOf(existing?.permOrders ?: true) }
    var permKhata by remember { mutableStateOf(existing?.permKhata ?: false) }
    var permEmi by remember { mutableStateOf(existing?.permEmi ?: false) }
    var permAccounting by remember { mutableStateOf(existing?.permAccounting ?: false) }
    var permBilling by remember { mutableStateOf(existing?.permBilling ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) strings.t("Add Staff Member", "নতুন কর্মচারী") else strings.t("Edit Staff", "কর্মচারী সম্পাদনা")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.t("Full Name", "নাম")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("staff_name_input"))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(strings.t("Phone", "ফোন")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = roleTitle, onValueChange = { roleTitle = it }, label = { Text(strings.t("Role Title", "পদবি")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text(strings.t("Login PIN", "লগইন পিন")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth())

                Text(strings.t("Module Permissions", "মডিউল অনুমতি"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                PermissionSwitch(strings.navInventory, permInventory) { permInventory = it }
                PermissionSwitch(strings.navShopOrders, permOrders) { permOrders = it }
                PermissionSwitch(strings.navKhata, permKhata) { permKhata = it }
                PermissionSwitch(strings.navEmi, permEmi) { permEmi = it }
                PermissionSwitch(strings.navAccounting, permAccounting) { permAccounting = it }
                PermissionSwitch(strings.navBilling, permBilling) { permBilling = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && pinCode.isNotBlank()) {
                        onSave(
                            EmployeeEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                phone = phone.trim(),
                                roleTitle = roleTitle.trim(),
                                pinCode = pinCode.trim(),
                                permInventory = permInventory,
                                permOrders = permOrders,
                                permKhata = permKhata,
                                permEmi = permEmi,
                                permAccounting = permAccounting,
                                permBilling = permBilling,
                                isActive = existing?.isActive ?: true,
                                isDemo = false
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_staff_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
private fun PermissionSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
