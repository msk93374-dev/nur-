package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.*
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemsCodec
import com.example.data.local.ProductEntity
import com.example.print.InvoicePrinter
import com.example.ui.CartItem
import com.example.ui.NurUiState
import com.example.ui.components.DemoTagBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalNurColors
import kotlin.math.roundToLong

@Composable
fun CustomerShopScreen(
    state: NurUiState,
    wishlistOnly: Boolean,
    onToggleWishlist: (Long) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onUpdateCartQty: (Long, Int) -> Unit,
    onCheckout: (String, String, String, String, (OrderEntity) -> Unit) -> Unit,
    onShowCartSheet: Boolean,
    onDismissCartSheet: () -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val activeProducts = remember(state.products) { state.products.filter { it.isActive } }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ProductCategory.ALL) }
    var selectedBrand by remember { mutableStateOf("ALL") }
    val highestPrice = remember(activeProducts) {
        (activeProducts.maxOfOrNull { it.sellingPrice } ?: 80000L).coerceAtLeast(10000L)
    }
    var maxPrice by remember(highestPrice) { mutableFloatStateOf(highestPrice.toFloat()) }
    var selectedProductForModal by remember { mutableStateOf<ProductEntity?>(null) }

    val brands = remember(activeProducts) {
        listOf("ALL") + activeProducts.map { it.brand }.distinct().sorted()
    }

    val filteredProducts = remember(activeProducts, searchQuery, selectedCategory, selectedBrand, maxPrice, wishlistOnly, state.session.wishlistIds) {
        activeProducts.filter { p ->
            val matchesWish = !wishlistOnly || state.session.wishlistIds.contains(p.id)
            val matchesCat = selectedCategory == ProductCategory.ALL || p.category == selectedCategory.name
            val matchesBrand = selectedBrand == "ALL" || p.brand.equals(selectedBrand, ignoreCase = true)
            val matchesPrice = p.sellingPrice <= maxPrice.roundToLong()
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                p.nameEn.lowercase().contains(q) ||
                p.nameBn.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.specs.lowercase().contains(q)
            matchesWish && matchesCat && matchesBrand && matchesPrice && matchesQuery
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp
        val columns = if (maxWidth >= 1060.dp) 3 else if (isWide) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!wishlistOnly) {
                item {
                    StoreHeroBanner(strings = s)
                }
                item {
                    ShowroomCategorySpotlight(
                        strings = s,
                        onSelectCategory = { selectedCategory = it }
                    )
                }
            } else {
                item {
                    Text(
                        text = s.t("Saved Wishlist Items", "পছন্দের পণ্যের তালিকা"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Search + Filter Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(s.searchProducts) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = s.t("Clear", "মুছুন"))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("shop_search_input")
                        )

                        // Category Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProductCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.label(lang)) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (cat == ProductCategory.ALL) Icons.Rounded.GridView else categoryIcon(cat.name),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("cat_chip_${cat.name.lowercase()}")
                                )
                            }
                        }

                        // Brand Chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(brands) { brand ->
                                FilterChip(
                                    selected = selectedBrand == brand,
                                    onClick = { selectedBrand = brand },
                                    label = { Text(if (brand == "ALL") s.allBrands else brand) },
                                    modifier = Modifier.testTag("brand_chip_${brand.lowercase()}")
                                )
                            }
                        }

                        // Max Price Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.maxPrice, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    formatInr(maxPrice.roundToLong()),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Slider(
                                value = maxPrice,
                                onValueChange = { maxPrice = it },
                                valueRange = 1000f..highestPrice.toFloat().coerceAtLeast(2000f),
                                modifier = Modifier.testTag("shop_price_slider")
                            )
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = if (wishlistOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.SearchOff,
                        title = s.t("No matching appliances found", "কোনো পণ্য পাওয়া যায়নি"),
                        subtitle = s.t("Try clearing filters or switching category.", "অনুগ্রহ করে ফিল্টার পরিবর্তন করে দেখুন।")
                    )
                }
            } else {
                val rows = filteredProducts.chunked(columns)
                items(rows) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { product ->
                            ProductCatalogCard(
                                product = product,
                                language = lang,
                                strings = s,
                                isWishlisted = state.session.wishlistIds.contains(product.id),
                                onToggleWishlist = { onToggleWishlist(product.id) },
                                onOpenDetails = { selectedProductForModal = product },
                                onAddToCart = { onAddToCart(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    selectedProductForModal?.let { prod ->
        ProductDetailsModal(
            product = prod,
            language = lang,
            strings = s,
            isWishlisted = state.session.wishlistIds.contains(prod.id),
            onToggleWishlist = { onToggleWishlist(prod.id) },
            onAddToCart = {
                onAddToCart(prod)
                selectedProductForModal = null
            },
            onDismiss = { selectedProductForModal = null }
        )
    }

    if (onShowCartSheet) {
        CartAndCheckoutDialog(
            state = state,
            onUpdateQty = onUpdateCartQty,
            onDismiss = onDismissCartSheet,
            onPlaceOrder = onCheckout
        )
    }
}

@Composable
private fun StoreHeroBanner(strings: AppStrings) {
    Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 156.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = strings.storeName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF062925).copy(alpha = 0.94f),
                                Color(0xFF062925).copy(alpha = 0.72f),
                                Color(0xFF062925).copy(alpha = 0.35f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color(0xFFF59E0B),
                    contentColor = Color(0xFF3B1902),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(
                            text = strings.freeDeliveryBanner,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "${strings.storeName} — ${strings.tagline}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF5EEAD4),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1FAE5)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShowroomCategorySpotlight(
    strings: AppStrings,
    onSelectCategory: (ProductCategory) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedCard(
            onClick = { onSelectCategory(ProductCategory.AC) },
            modifier = Modifier.weight(1f).testTag("spotlight_cooling")
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_electronics),
                    contentDescription = "Cooling and Laundry",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.t("Cooling & Wash", "এসি ও ওয়াশিং"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.t("AC, Fridge, Fans", "এসি, ফ্রিজ ও ফ্যান"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        OutlinedCard(
            onClick = { onSelectCategory(ProductCategory.KITCHEN_APPLIANCES) },
            modifier = Modifier.weight(1f).testTag("spotlight_kitchen")
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_kitchen_gadgets),
                    contentDescription = "Kitchen Appliances",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.t("Smart Kitchen", "স্মার্ট কিচেন"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = strings.t("Mixers & Induction", "মিক্সার ও ইন্ডাকশন"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCatalogCard(
    product: ProductEntity,
    language: AppLanguage,
    strings: AppStrings,
    isWishlisted: Boolean,
    onToggleWishlist: () -> Unit,
    onOpenDetails: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nur = LocalNurColors.current
    val name = if (language == AppLanguage.BENGALI && product.nameBn.isNotBlank()) product.nameBn else product.nameEn
    val discountPercent = if (product.mrp > product.sellingPrice && product.mrp > 0) {
        (((product.mrp - product.sellingPrice) * 100.0) / product.mrp).toInt()
    } else 0

    Card(
        onClick = onOpenDetails,
        modifier = modifier.testTag("product_card_${product.id}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(product.category),
                            contentDescription = product.brand,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column {
                        Text(
                            text = product.brand,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        if (product.isDemo) {
                            DemoTagBadge(strings.demoBadge)
                        }
                    }
                }
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier.testTag("wishlist_btn_${product.id}")
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) nur.danger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.specs,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatInr(product.sellingPrice),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (product.mrp > product.sellingPrice) {
                    Text(
                        text = formatInr(product.mrp),
                        style = MaterialTheme.typography.bodySmall,
                        textDecoration = TextDecoration.LineThrough,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (discountPercent > 0) {
                    Surface(
                        color = nur.successContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "-$discountPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = nur.success,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stockLabel = when {
                    product.stockQty <= 0 -> strings.outOfStock
                    product.stockQty <= product.lowStockThreshold -> "${strings.lowStock} (${product.stockQty})"
                    else -> "${strings.inStock} (${product.stockQty})"
                }
                val stockColor = when {
                    product.stockQty <= 0 -> nur.danger
                    product.stockQty <= product.lowStockThreshold -> nur.warning
                    else -> nur.success
                }
                Text(
                    text = "$stockLabel • ${strings.freeDeliveryBadge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = stockColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onAddToCart,
                enabled = product.stockQty > 0,
                modifier = Modifier.fillMaxWidth().testTag("add_to_cart_${product.id}")
            ) {
                Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (product.stockQty > 0) strings.addToCart else strings.outOfStock)
            }
        }
    }
}

@Composable
private fun ProductDetailsModal(
    product: ProductEntity,
    language: AppLanguage,
    strings: AppStrings,
    isWishlisted: Boolean,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit,
    onDismiss: () -> Unit
) {
    val name = if (language == AppLanguage.BENGALI && product.nameBn.isNotBlank()) product.nameBn else product.nameEn
    val approxEmi = (product.sellingPrice * 0.8 / 6.0).roundToLong()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(product.brand, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onToggleWishlist) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) LocalNurColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(formatInr(product.sellingPrice), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (product.mrp > product.sellingPrice) {
                        Text(formatInr(product.mrp), textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    color = LocalNurColors.current.successContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = LocalNurColors.current.success)
                        Text(strings.freeDeliveryBanner, style = MaterialTheme.typography.labelMedium, color = LocalNurColors.current.success, fontWeight = FontWeight.Bold)
                    }
                }
                Text(strings.specifications, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(product.specs, style = MaterialTheme.typography.bodyMedium)

                Text(strings.warranty, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(product.warrantyInfo, style = MaterialTheme.typography.bodyMedium)

                Text(
                    text = "${strings.t("Available Stock", "উপলব্ধ স্টক")}: ${product.stockQty} ${strings.t("units", "টি")}",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = strings.t(
                        "Easy Store EMI available from ${formatInr(approxEmi)}/mo (20% down, 6 mos). Visit showroom or call.",
                        "সহজ ইএমআই সুবিধা: মাসে মাত্র ${formatInr(approxEmi)} থেকে শুরু (৬ মাস)।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAddToCart,
                enabled = product.stockQty > 0,
                modifier = Modifier.testTag("modal_add_to_cart")
            ) {
                Text(if (product.stockQty > 0) strings.addToCart else strings.outOfStock)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
fun CartAndCheckoutDialog(
    state: NurUiState,
    onUpdateQty: (Long, Int) -> Unit,
    onDismiss: () -> Unit,
    onPlaceOrder: (String, String, String, String, (OrderEntity) -> Unit) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    var custName by remember { mutableStateOf(state.session.customerName) }
    var custPhone by remember { mutableStateOf(state.session.customerPhone) }
    var custAddress by remember { mutableStateOf(state.session.customerAddress) }
    var paymentMethod by remember { mutableStateOf("COD") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("${s.cart} (${state.cartItemCount})")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.cart.isEmpty()) {
                    Text(s.t("Your shopping cart is empty.", "আপনার শপিং কার্ট খালি।"))
                } else {
                    state.cart.forEach { item ->
                        val title = if (lang == AppLanguage.BENGALI && item.product.nameBn.isNotBlank()) item.product.nameBn else item.product.nameEn
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatInr(item.product.sellingPrice)} × ${item.quantity} = ${formatInr(item.lineTotal)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onUpdateQty(item.product.id, -1) }) {
                                    Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Decrease")
                                }
                                Text("${item.quantity}", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { onUpdateQty(item.product.id, +1) }) {
                                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Increase")
                                }
                            }
                        }
                    }

                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.t("Home Delivery", "হোম ডেলিভারি"))
                        Text("₹0 (${s.freeDeliveryBadge})", color = LocalNurColors.current.success, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.t("Grand Total", "সর্বমোট"), fontWeight = FontWeight.Bold)
                        Text(formatInr(state.cartTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    OutlinedTextField(
                        value = custName,
                        onValueChange = { custName = it; validationError = null },
                        label = { Text(s.t("Customer Name", "ক্রেতার নাম")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_name")
                    )
                    OutlinedTextField(
                        value = custPhone,
                        onValueChange = { custPhone = it; validationError = null },
                        label = { Text(s.t("Mobile Number", "মোবাইল নম্বর")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("checkout_phone")
                    )
                    OutlinedTextField(
                        value = custAddress,
                        onValueChange = { custAddress = it; validationError = null },
                        label = { Text(s.t("Delivery Address (Malda)", "ডেলিভারির ঠিকানা (মালদা)")) },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address")
                    )

                    Text(s.t("Payment Method", "পেমেন্টের মাধ্যম"), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = paymentMethod == "COD",
                            onClick = { paymentMethod = "COD" },
                            label = { Text(s.t("Cash on Delivery", "ক্যাশ অন ডেলিভারি")) },
                            modifier = Modifier.testTag("checkout_pay_cod")
                        )
                        FilterChip(
                            selected = paymentMethod == "UPI",
                            onClick = { paymentMethod = "UPI" },
                            label = { Text("UPI (GPay / PhonePe)") },
                            modifier = Modifier.testTag("checkout_pay_upi")
                        )
                    }

                    validationError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            if (state.cart.isNotEmpty()) {
                Button(
                    onClick = {
                        if (custName.isBlank() || custPhone.isBlank() || custAddress.isBlank()) {
                            validationError = s.t("Please fill name, phone, and Malda address.", "নাম, ফোন ও ঠিকানা পূরণ করুন।")
                        } else {
                            onPlaceOrder(custName, custPhone, custAddress, paymentMethod) {
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier.testTag("place_order_btn")
                ) {
                    Text(s.placeOrder)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.close) }
        }
    )
}

@Composable
fun CustomerOrdersScreen(
    state: NurUiState,
    onCancelOrder: (Long) -> Unit
) {
    val s = state.strings
    val lang = state.session.language
    val context = LocalContext.current
    val orders = state.orders.filter { !it.isPosBill }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = s.t("Order Tracking & Free Delivery", "অর্ডার ট্র্যাকিং ও ফ্রি ডেলিভারি"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.LocalShipping,
                    title = s.t("No orders yet", "এখনও কোনো অর্ডার নেই"),
                    subtitle = s.t("Place an order from the shop to track live delivery.", "অর্ডার করতে শপ থেকে পণ্য কার্টে যোগ করুন।")
                )
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val status = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.PENDING)
                val items = OrderItemsCodec.decode(order.itemsJson)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().testTag("customer_order_${order.id}")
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(order.orderCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (order.isDemo) DemoTagBadge(s.demoBadge)
                            }
                            OrderStatusBadge(status, lang)
                        }

                        OrderProgressStepper(status = status, language = lang)

                        items.forEach { line ->
                            val title = if (lang == AppLanguage.BENGALI && line.nameBn.isNotBlank()) line.nameBn else line.nameEn
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("$title × ${line.qty}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(formatInr(line.lineTotal), fontWeight = FontWeight.SemiBold)
                            }
                        }

                        HorizontalDivider()
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${order.paymentMethod} • ${s.freeDeliveryBadge}", style = MaterialTheme.typography.bodySmall, color = LocalNurColors.current.success, fontWeight = FontWeight.SemiBold)
                            Text(formatInr(order.totalAmount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text("${order.customerName} • ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDateTime(order.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { InvoicePrinter.printOrderInvoice(context, order, lang, false) },
                                modifier = Modifier.testTag("print_order_${order.id}")
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.printReceipt)
                            }
                            if (status == OrderStatus.PENDING) {
                                OutlinedButton(
                                    onClick = { onCancelOrder(order.id) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("cancel_order_${order.id}")
                                ) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.cancelOrder)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderProgressStepper(status: OrderStatus, language: AppLanguage) {
    if (status == OrderStatus.CANCELLED) return
    val steps = listOf(
        OrderStatus.PENDING,
        OrderStatus.CONFIRMED,
        OrderStatus.PACKED,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED
    )
    val activeIdx = steps.indexOf(status).coerceAtLeast(0)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, step ->
            val reached = idx <= activeIdx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (reached) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = step.label(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
