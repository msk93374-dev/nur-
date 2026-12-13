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
import com.example.data.local.ProductEntity
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalNurColors

@Composable
fun InventoryScreen(
    state: NurUiState,
    onSaveProduct: (ProductEntity) -> Unit,
    onRecordStockMovement: (Long, StockMovementType, Int, String) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val nur = LocalNurColors.current

    var subTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var lowStockOnly by remember { mutableStateOf(false) }

    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddProduct by remember { mutableStateOf(false) }
    var stockActionProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val filteredProducts = remember(state.products, search, lowStockOnly) {
        val q = search.trim().lowercase()
        state.products.filter { p ->
            val matchLow = !lowStockOnly || p.stockQty <= p.lowStockThreshold
            val matchQ = q.isEmpty() || p.nameEn.lowercase().contains(q) || p.nameBn.lowercase().contains(q) || p.brand.lowercase().contains(q)
            matchLow && matchQ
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
                Text(
                    text = s.t("Product & Inventory", "পণ্য ও স্টক ইনভেন্টরি"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showAddProduct = true },
                    modifier = Modifier.testTag("add_product_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.t("Add Product", "নতুন পণ্য"))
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
                    Text(s.t("Products (${state.products.size})", "পণ্য (${state.products.size})"))
                }
                SegmentedButton(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text(s.t("Stock History (${state.stockMovements.size})", "স্টক ইতিহাস (${state.stockMovements.size})"))
                }
            }
        }

        if (subTab == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text(s.searchProducts) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("inventory_search")
                    )
                    FilterChip(
                        selected = lowStockOnly,
                        onClick = { lowStockOnly = !lowStockOnly },
                        label = { Text(s.lowStock) },
                        modifier = Modifier.testTag("inventory_low_stock_filter")
                    )
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Inventory2,
                        title = s.t("No products found", "কোনো পণ্য পাওয়া যায়নি"),
                        subtitle = s.t("Add a new electronics product or clear filters.", "নতুন পণ্য যোগ করুন অথবা ফিল্টার সরান।")
                    )
                }
            } else {
                items(filteredProducts, key = { it.id }) { p ->
                    val isLow = p.stockQty <= p.lowStockThreshold
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (isLow) nur.warning else MaterialTheme.colorScheme.outlineVariant)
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
                                        Text(p.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        if (p.isDemo) DemoTagBadge(s.demoBadge)
                                    }
                                    Text(if (lang == AppLanguage.BENGALI && p.nameBn.isNotBlank()) p.nameBn else p.nameEn, fontWeight = FontWeight.Bold)
                                    Text("EN: ${p.nameEn}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(
                                    text = if (p.isActive) s.active else s.inactive,
                                    containerColor = if (p.isActive) nur.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (p.isActive) nur.success else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${s.t("Sell", "বিক্রয়")}: ${formatInr(p.sellingPrice)} | MRP: ${formatInr(p.mrp)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${s.t("Stock", "স্টক")}: ${p.stockQty} (${s.t("Min", "ন্যূনতম")} ${p.lowStockThreshold})",
                                    color = if (isLow) nur.danger else nur.success,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("${s.warranty}: ${p.warrantyInfo} • SN: ${p.serialNotes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = { stockActionProduct = p },
                                    modifier = Modifier.testTag("stock_move_btn_${p.id}")
                                ) {
                                    Icon(Icons.Rounded.SwapVert, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.t("Stock In / Out", "স্টক আপডেট"))
                                }
                                OutlinedButton(
                                    onClick = { editingProduct = p },
                                    modifier = Modifier.testTag("edit_product_btn_${p.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.edit)
                                }
                                OutlinedButton(
                                    onClick = { onSaveProduct(p.copy(isActive = !p.isActive)) }
                                ) {
                                    Text(if (p.isActive) s.t("Disable", "নিষ্ক্রিয়") else s.t("Enable", "সক্রিয়"))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (state.stockMovements.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = s.t("No stock movements yet", "এখনও কোনো স্টক লেনদেন নেই"),
                        subtitle = s.t("Restocks, sales, returns, and damages are tracked here.", "রিস্টক, বিক্রি, ফেরত ও ক্ষতির হিসাব এখানে থাকবে।")
                    )
                }
            } else {
                items(state.stockMovements, key = { it.id }) { mv ->
                    val mvType = runCatching { StockMovementType.valueOf(mv.type) }.getOrDefault(StockMovementType.STOCK_IN)
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mv.productName, fontWeight = FontWeight.Bold)
                                Text("${mvType.label(lang)} • ${mv.note}", style = MaterialTheme.typography.bodySmall)
                                Text("${mv.operatorName} • ${formatDateTime(mv.timestamp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = (if (mvType == StockMovementType.STOCK_IN || mvType == StockMovementType.RETURNED) "+" else "-") + mv.quantity,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (mvType == StockMovementType.STOCK_IN || mvType == StockMovementType.RETURNED) nur.success else nur.danger
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddProduct || editingProduct != null) {
        ProductEditorDialog(
            existing = editingProduct,
            strings = s,
            lang = lang,
            onDismiss = { showAddProduct = false; editingProduct = null },
            onSave = {
                onSaveProduct(it)
                showAddProduct = false
                editingProduct = null
            }
        )
    }

    stockActionProduct?.let { prod ->
        StockMovementDialog(
            product = prod,
            strings = s,
            lang = lang,
            onDismiss = { stockActionProduct = null },
            onSubmit = { type, qty, note ->
                onRecordStockMovement(prod.id, type, qty, note)
                stockActionProduct = null
            }
        )
    }
}

@Composable
private fun ProductEditorDialog(
    existing: ProductEntity?,
    strings: AppStrings,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var nameEn by remember { mutableStateOf(existing?.nameEn ?: "") }
    var nameBn by remember { mutableStateOf(existing?.nameBn ?: "") }
    var brand by remember { mutableStateOf(existing?.brand ?: "") }
    var category by remember {
        mutableStateOf(
            runCatching { ProductCategory.valueOf(existing?.category ?: "") }.getOrDefault(ProductCategory.TV)
        )
    }
    var sellingPrice by remember { mutableStateOf(existing?.sellingPrice?.toString() ?: "") }
    var mrp by remember { mutableStateOf(existing?.mrp?.toString() ?: "") }
    var stockQty by remember { mutableStateOf(existing?.stockQty?.toString() ?: "5") }
    var threshold by remember { mutableStateOf(existing?.lowStockThreshold?.toString() ?: "2") }
    var warranty by remember { mutableStateOf(existing?.warrantyInfo ?: "1 Year Brand Warranty") }
    var serialNotes by remember { mutableStateOf(existing?.serialNotes ?: "") }
    var specs by remember { mutableStateOf(existing?.specs ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) strings.t("Add New Product", "নতুন পণ্য যোগ করুন") else strings.t("Edit Product", "পণ্য সম্পাদনা")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Name (English)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("prod_name_en"))
                OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("নাম (বাংলা)") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("prod_name_bn"))
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text(strings.t("Brand", "ব্র্যান্ড")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("prod_brand"))

                Text(strings.t("Category", "ক্যাটাগরি"), style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ProductCategory.selectableCategories.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat.label(lang), maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = it }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f).testTag("prod_price"))
                    OutlinedTextField(value = mrp, onValueChange = { mrp = it }, label = { Text("MRP (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stockQty, onValueChange = { stockQty = it }, label = { Text(strings.t("Stock Qty", "স্টক")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = threshold, onValueChange = { threshold = it }, label = { Text(strings.t("Low Alert", "সতর্কতা সীমা")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = warranty, onValueChange = { warranty = it }, label = { Text(strings.warranty) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = serialNotes, onValueChange = { serialNotes = it }, label = { Text(strings.t("Serial / IMEI Notes", "সিরিয়াল / মডেল নোট")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = specs, onValueChange = { specs = it }, label = { Text(strings.specifications) }, modifier = Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceVal = sellingPrice.toLongOrNull()
                    val mrpVal = mrp.toLongOrNull() ?: priceVal ?: 0L
                    val qtyVal = stockQty.toIntOrNull() ?: 0
                    val threshVal = threshold.toIntOrNull() ?: 2
                    if (nameEn.isBlank() || brand.isBlank() || priceVal == null || priceVal <= 0) {
                        error = strings.t("Enter valid English name, brand, and price.", "সঠিক নাম, ব্র্যান্ড ও দাম দিন।")
                    } else {
                        onSave(
                            ProductEntity(
                                id = existing?.id ?: 0L,
                                nameEn = nameEn.trim(),
                                nameBn = nameBn.ifBlank { nameEn }.trim(),
                                brand = brand.trim(),
                                category = category.name,
                                sellingPrice = priceVal,
                                mrp = mrpVal.coerceAtLeast(priceVal),
                                stockQty = qtyVal.coerceAtLeast(0),
                                lowStockThreshold = threshVal.coerceAtLeast(0),
                                warrantyInfo = warranty.trim(),
                                serialNotes = serialNotes.trim(),
                                specs = specs.trim(),
                                isActive = existing?.isActive ?: true,
                                isDemo = false
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_product_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}

@Composable
private fun StockMovementDialog(
    product: ProductEntity,
    strings: AppStrings,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (StockMovementType, Int, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(StockMovementType.STOCK_IN) }
    var qtyText by remember { mutableStateOf("1") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.t("Update Stock", "স্টক আপডেট")}: ${product.nameEn}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${strings.t("Current Stock", "বর্তমান স্টক")}: ${product.stockQty}", fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StockMovementType.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { tp ->
                                FilterChip(
                                    selected = selectedType == tp,
                                    onClick = { selectedType = tp },
                                    label = { Text(tp.label(lang)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text(strings.t("Quantity", "সংখ্যা")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("stock_qty_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.t("Note (Supplier / Damage reason)", "নোট")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.toIntOrNull() ?: 0
                    if (qty > 0) onSubmit(selectedType, qty, note)
                },
                modifier = Modifier.testTag("confirm_stock_move_btn")
            ) { Text(strings.save) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
