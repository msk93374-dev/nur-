package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.StoreConstants
import com.example.core.UserRole
import com.example.ui.NurUiState

@Composable
fun SettingsBackupScreen(
    state: NurUiState,
    onToggleLanguage: () -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onOpenRolePortal: () -> Unit,
    onLoadDemoData: () -> Unit,
    onClearDemoData: () -> Unit,
    onExportBackup: ((String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit
) {
    val s = state.strings
    val context = LocalContext.current
    var pendingJsonToWrite by remember { mutableStateOf<String?>(null) }
    var confirmClearDemo by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingJsonToWrite
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, s.t("Backup saved successfully", "ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে"), Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, it.message ?: "Save failed", Toast.LENGTH_SHORT).show()
            }
        }
        pendingJsonToWrite = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    onRestoreBackup(content)
                }
            }.onFailure {
                Toast.makeText(context, it.message ?: "Import failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = s.t("Settings, Security & Backup", "সেটিংস, নিরাপত্তা ও ব্যাকআপ"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Store Identity Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${StoreConstants.STORE_NAME} — ${s.tagline}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(s.address, style = MaterialTheme.typography.bodySmall)
                    Text(s.freeDeliveryBanner, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Language & Appearance
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.t("Language / ভাষা", "ভাষা / Language"), fontWeight = FontWeight.SemiBold)
                            Text(
                                if (state.session.language == AppLanguage.BENGALI) "বাংলা (Bengali)" else "English",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("settings_language_toggle")
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.session.language == AppLanguage.BENGALI) "English" else "বাংলা")
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(s.t("Dark Theme", "ডার্ক থিম"), fontWeight = FontWeight.SemiBold)
                            Text(s.t("Switch light / dark display", "লাইট বা ডার্ক মোড পরিবর্তন করুন"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.session.darkMode,
                            onCheckedChange = onSetDarkMode,
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }
        }

        // Role Access Control
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.t("Role & Access Control", "ভূমিকা ও অ্যাক্সেস নিয়ন্ত্রণ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${s.t("Current Portal", "বর্তমান পোর্টাল")}: ${state.operatorName} (${state.operatorRoleLabel})", style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = onOpenRolePortal,
                        modifier = Modifier.fillMaxWidth().testTag("settings_switch_portal_btn")
                    ) {
                        Icon(Icons.Rounded.SwitchAccount, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(s.switchPortal)
                    }
                }
            }
        }

        // Demo Data & JSON Backup (Full controls for Owner, read-info for Customer)
        if (state.session.role == UserRole.OWNER || state.session.role == UserRole.EMPLOYEE) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.t("Demo Data Management", "ডেমো ডেটা ব্যবস্থাপনা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            s.t(
                                "All sample records are tagged [DEMO]. You can safely clear demo records without deleting real customer entries.",
                                "সমস্ত নমুনা ডেটা [ডেমো] ট্যাগ করা আছে। আসল ডেটা না মুছেই ডেমো ডেটা পরিষ্কার করা যাবে।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onLoadDemoData,
                                modifier = Modifier.weight(1f).testTag("load_demo_btn")
                            ) {
                                Text(s.t("Load Demo Data", "ডেমো লোড করুন"))
                            }
                            OutlinedButton(
                                onClick = { confirmClearDemo = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.weight(1f).testTag("clear_demo_btn")
                            ) {
                                Text(s.t("Clear Demo Data", "ডেমো মুছুন"))
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(s.t("Full JSON Data Backup & Restore", "সম্পূর্ণ JSON ব্যাকআপ ও পুনরুদ্ধার"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            s.t(
                                "Download a complete JSON backup file of inventory, orders, Khata, EMI, accounts, and staff logs, or restore anytime.",
                                "দোকানের সকল তথ্য JSON ফাইল হিসেবে ডাউনলোড করুন এবং যেকোনো সময় পুনরুদ্ধার করুন।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onExportBackup { json ->
                                        pendingJsonToWrite = json
                                        exportLauncher.launch("nur_store_backup_${System.currentTimeMillis()}.json")
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("export_backup_btn")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Export JSON", "ব্যাকআপ ডাউনলোড"))
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                modifier = Modifier.weight(1f).testTag("import_backup_btn")
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.t("Restore JSON", "ব্যাকআপ রিস্টোর"))
                            }
                        }
                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = s.t(
                                    "Storage Engine: Offline-First SQLite + Modular Firestore Sync Interface",
                                    "স্টোরেজ: অফলাইন-ফার্স্ট ডেটাবেস + ফায়ারবেস সিঙ্ক প্রস্তুত আর্কিটেকচার"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmClearDemo) {
        AlertDialog(
            onDismissRequest = { confirmClearDemo = false },
            title = { Text(s.t("Clear Demo Data?", "ডেমো ডেটা মুছবেন?")) },
            text = { Text(s.t("This removes only [DEMO] tagged sample items, orders, and ledger records. Your own entries stay safe.", "শুধুমাত্র [ডেমো] ট্যাগ করা নমুনা ডেটা মুছে যাবে। আপনার নিজস্ব তথ্য নিরাপদ থাকবে।")) },
            confirmButton = {
                Button(
                    onClick = {
                        onClearDemoData()
                        confirmClearDemo = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(s.t("Clear Demo", "মুছে ফেলুন")) }
            },
            dismissButton = { TextButton(onClick = { confirmClearDemo = false }) { Text(s.cancel) } }
        )
    }
}
