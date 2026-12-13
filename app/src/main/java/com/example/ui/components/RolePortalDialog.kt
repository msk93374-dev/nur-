package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.StoreConstants
import com.example.core.UserRole
import com.example.data.local.EmployeeEntity
import com.example.ui.NurUiState

@Composable
fun RolePortalDialog(
    state: NurUiState,
    onDismiss: () -> Unit,
    onSwitchCustomer: (String, String, String) -> Unit,
    onSwitchOwner: (String) -> Boolean,
    onSwitchEmployee: (EmployeeEntity, String) -> Boolean
) {
    val s = state.strings
    var selectedTab by remember { mutableIntStateOf(if (state.session.role == UserRole.CUSTOMER) 0 else 1) }

    var custName by remember { mutableStateOf(state.session.customerName) }
    var custPhone by remember { mutableStateOf(state.session.customerPhone) }
    var custAddr by remember { mutableStateOf(state.session.customerAddress) }

    var ownerPin by remember { mutableStateOf("") }
    var selectedEmployee by remember { mutableStateOf(state.employees.firstOrNull { it.isActive }) }
    var staffPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(s.switchPortal, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0; errorMsg = null },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("portal_tab_customer")
                    ) {
                        Text(s.customerRole)
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1; errorMsg = null },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("portal_tab_staff")
                    ) {
                        Text(s.t("Owner / Staff", "মালিক / স্টাফ"))
                    }
                }

                if (selectedTab == 0) {
                    Text(
                        text = s.t(
                            "Browse electronics, wishlist items, and place Free Home Delivery orders in Malda.",
                            "পণ্য দেখুন, পছন্দের তালিকায় রাখুন এবং মালদায় ফ্রি হোম ডেলিভারি অর্ডার করুন।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = custName,
                        onValueChange = { custName = it },
                        label = { Text(s.t("Your Name", "আপনার নাম")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("portal_customer_name")
                    )
                    OutlinedTextField(
                        value = custPhone,
                        onValueChange = { custPhone = it },
                        label = { Text(s.t("Mobile Number", "মোবাইল নম্বর")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("portal_customer_phone")
                    )
                    OutlinedTextField(
                        value = custAddr,
                        onValueChange = { custAddr = it },
                        label = { Text(s.t("Malda Delivery Address", "ডেলিভারির ঠিকানা (মালদা)")) },
                        modifier = Modifier.fillMaxWidth().testTag("portal_customer_address")
                    )
                    Button(
                        onClick = {
                            onSwitchCustomer(custName, custPhone, custAddr)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("portal_enter_customer_btn")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.customerPortal)
                    }
                } else {
                    // Owner Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(s.t("Owner Login (PIN: ${StoreConstants.OWNER_DEFAULT_PIN})", "মালিক লগইন (পিন: ${StoreConstants.OWNER_DEFAULT_PIN})"), fontWeight = FontWeight.Bold)
                            }
                            OutlinedTextField(
                                value = ownerPin,
                                onValueChange = { ownerPin = it; errorMsg = null },
                                label = { Text(s.t("Owner PIN", "মালিক পিন")) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("owner_pin_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (onSwitchOwner(ownerPin)) {
                                            onDismiss()
                                        } else {
                                            errorMsg = s.t("Invalid Owner PIN (try 1234)", "ভুল পিন (১২৩৪ দিন)")
                                        }
                                    },
                                    modifier = Modifier.weight(1f).testTag("owner_login_btn")
                                ) {
                                    Text(s.t("Unlock Owner", "মালিক প্রবেশ"))
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSwitchOwner(StoreConstants.OWNER_DEFAULT_PIN)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("owner_demo_quick_btn")
                                ) {
                                    Text(s.t("Quick Demo", "ডেমো প্রবেশ"))
                                }
                            }
                        }
                    }

                    // Employee Cards
                    val activeStaff = state.employees.filter { it.isActive }
                    if (activeStaff.isNotEmpty()) {
                        Text(
                            text = s.t("Employee Portal (Role-Based Access)", "কর্মচারী পোর্টাল (অনুমতি ভিত্তিক)"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        activeStaff.forEach { emp ->
                            val isSelected = selectedEmployee?.id == emp.id
                            OutlinedCard(
                                onClick = { selectedEmployee = emp; errorMsg = null },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("select_staff_${emp.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(emp.name, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${emp.roleTitle} • PIN: ${emp.pinCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (emp.isDemo) DemoTagBadge(s.demoBadge)
                                }
                            }
                        }
                        selectedEmployee?.let { emp ->
                            OutlinedTextField(
                                value = staffPin,
                                onValueChange = { staffPin = it; errorMsg = null },
                                label = { Text(s.t("PIN for ${emp.name}", "${emp.name}-এর পিন")) },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("staff_pin_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        if (onSwitchEmployee(emp, staffPin)) {
                                            onDismiss()
                                        } else {
                                            errorMsg = s.t("Invalid staff PIN (hint: ${emp.pinCode})", "ভুল পিন (সঠিক পিন: ${emp.pinCode})")
                                        }
                                    },
                                    modifier = Modifier.weight(1f).testTag("staff_login_btn")
                                ) {
                                    Text(s.t("Login as Staff", "স্টাফ প্রবেশ"))
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSwitchEmployee(emp, emp.pinCode)
                                        onDismiss()
                                    },
                                    modifier = Modifier.testTag("staff_demo_quick_btn")
                                ) {
                                    Text(s.t("Demo", "ডেমো"))
                                }
                            }
                        }
                    }
                }

                errorMsg?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("portal_close_btn")) {
                Text(s.close)
            }
        }
    )
}
