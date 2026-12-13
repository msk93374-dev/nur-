package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.*
import com.example.data.local.*
import com.example.data.repo.StoreRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppDestination {
    // Customer destinations
    SHOP,
    WISHLIST,
    MY_ORDERS,
    // Staff & Owner destinations
    DASHBOARD,
    INVENTORY,
    SHOP_ORDERS,
    KHATA,
    EMI,
    ACCOUNTING,
    STAFF_LOG,
    BILLING,
    // Shared
    SETTINGS
}

data class CartItem(
    val product: ProductEntity,
    val quantity: Int
) {
    val lineTotal: Long get() = product.sellingPrice * quantity
}

data class NurUiState(
    val session: SessionState = SessionState(),
    val activeDestination: AppDestination = AppDestination.SHOP,
    val products: List<ProductEntity> = emptyList(),
    val stockMovements: List<StockMovementEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val khataCustomers: List<KhataCustomerEntity> = emptyList(),
    val khataTransactions: List<KhataTransactionEntity> = emptyList(),
    val accountingEntries: List<AccountingEntryEntity> = emptyList(),
    val emiPlans: List<EmiPlanEntity> = emptyList(),
    val emiInstallments: List<EmiInstallmentEntity> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val snackbarMessage: String? = null
) {
    val strings: AppStrings get() = AppStrings(session.language == AppLanguage.BENGALI)
    val activeEmployee: EmployeeEntity?
        get() = employees.firstOrNull { it.id == session.activeEmployeeId && it.isActive }
    val operatorName: String
        get() = when (session.role) {
            UserRole.OWNER -> "Nur Alam (Owner)"
            UserRole.EMPLOYEE -> activeEmployee?.name ?: "Staff"
            UserRole.CUSTOMER -> session.customerName
        }
    val operatorRoleLabel: String
        get() = when (session.role) {
            UserRole.OWNER -> "Owner"
            UserRole.EMPLOYEE -> activeEmployee?.roleTitle ?: "Employee"
            UserRole.CUSTOMER -> "Customer"
        }
    val cartItemCount: Int get() = cart.sumOf { it.quantity }
    val cartTotal: Long get() = cart.sumOf { it.lineTotal }

    fun canAccess(dest: AppDestination): Boolean {
        return when (session.role) {
            UserRole.CUSTOMER -> dest in setOf(
                AppDestination.SHOP,
                AppDestination.WISHLIST,
                AppDestination.MY_ORDERS,
                AppDestination.SETTINGS
            )
            UserRole.OWNER -> dest !in setOf(AppDestination.WISHLIST, AppDestination.MY_ORDERS)
            UserRole.EMPLOYEE -> {
                val emp = activeEmployee ?: return dest == AppDestination.SETTINGS
                when (dest) {
                    AppDestination.DASHBOARD -> true
                    AppDestination.INVENTORY -> emp.permInventory
                    AppDestination.SHOP_ORDERS -> emp.permOrders
                    AppDestination.KHATA -> emp.permKhata
                    AppDestination.EMI -> emp.permEmi
                    AppDestination.ACCOUNTING -> emp.permAccounting
                    AppDestination.BILLING -> emp.permBilling
                    AppDestination.SETTINGS -> true
                    else -> false
                }
            }
        }
    }

    fun availableDestinations(): List<AppDestination> =
        AppDestination.entries.filter { canAccess(it) }
}

class NurStoreViewModel(application: Application) : AndroidViewModel(application) {
    private val db = NurStoreDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repo = StoreRepository(db.storeDao(), prefs)

    private val _activeDestination = MutableStateFlow(AppDestination.SHOP)
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    private val _snackbar = MutableStateFlow<String?>(null)

    private val coreDataFlow = combine(
        repo.sessionFlow,
        repo.productsFlow,
        repo.stockMovementsFlow,
        repo.ordersFlow,
        repo.khataCustomersFlow
    ) { session, products, movements, orders, khataCustomers ->
        CoreDataTuple(session, products, movements, orders, khataCustomers)
    }

    private val financeDataFlow = combine(
        repo.khataTransactionsFlow,
        repo.accountingEntriesFlow,
        repo.emiPlansFlow,
        repo.emiInstallmentsFlow,
        repo.employeesFlow
    ) { khataTxs, accounting, emiPlans, emiInsts, employees ->
        FinanceDataTuple(khataTxs, accounting, emiPlans, emiInsts, employees)
    }

    val uiState: StateFlow<NurUiState> = combine(
        coreDataFlow,
        financeDataFlow,
        repo.auditLogsFlow,
        _activeDestination,
        _cart,
        _snackbar
    ) { values ->
        val core = values[0] as CoreDataTuple
        val fin = values[1] as FinanceDataTuple
        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<AuditLogEntity>
        val dest = values[3] as AppDestination
        @Suppress("UNCHECKED_CAST")
        val cart = values[4] as List<CartItem>
        val snackbar = values[5] as String?

        val state = NurUiState(
            session = core.session,
            activeDestination = dest,
            products = core.products,
            stockMovements = core.movements,
            orders = core.orders,
            khataCustomers = core.khataCustomers,
            khataTransactions = fin.khataTxs,
            accountingEntries = fin.accounting,
            emiPlans = fin.emiPlans,
            emiInstallments = fin.emiInsts,
            employees = fin.employees,
            auditLogs = logs,
            cart = cart,
            snackbarMessage = snackbar
        )
        if (!state.canAccess(dest)) {
            val fallback = when (core.session.role) {
                UserRole.CUSTOMER -> AppDestination.SHOP
                UserRole.OWNER, UserRole.EMPLOYEE -> AppDestination.DASHBOARD
            }
            state.copy(activeDestination = fallback)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NurUiState())

    init {
        viewModelScope.launch {
            repo.ensureInitialDemoData()
        }
    }

    fun navigateTo(dest: AppDestination) {
        if (uiState.value.canAccess(dest)) {
            _activeDestination.value = dest
        } else {
            showMessage(uiState.value.strings.noAccess)
        }
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun showMessage(msg: String) {
        _snackbar.value = msg
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (uiState.value.session.language == AppLanguage.ENGLISH) {
                AppLanguage.BENGALI
            } else {
                AppLanguage.ENGLISH
            }
            repo.setLanguage(next)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { repo.setDarkMode(enabled) }
    }

    fun switchToCustomer(name: String, phone: String, address: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && phone.isNotBlank()) {
                repo.updateCustomerProfile(name.trim(), phone.trim(), address.trim())
            }
            repo.setRole(UserRole.CUSTOMER, null)
            _activeDestination.value = AppDestination.SHOP
            showMessage(uiState.value.strings.t("Switched to Customer Shopping", "ক্রেতা শপিং মোডে পরিবর্তন হয়েছে"))
        }
    }

    fun switchToOwner(pinInput: String): Boolean {
        if (pinInput == StoreConstants.OWNER_DEFAULT_PIN) {
            viewModelScope.launch {
                repo.setRole(UserRole.OWNER, null)
                _activeDestination.value = AppDestination.DASHBOARD
                showMessage(uiState.value.strings.t("Owner Portal Unlocked", "মালিক পোর্টাল চালু হয়েছে"))
            }
            return true
        }
        return false
    }

    fun switchToEmployee(employee: EmployeeEntity, pinInput: String): Boolean {
        if (!employee.isActive) {
            showMessage(uiState.value.strings.t("Staff account is inactive", "স্টাফ অ্যাকাউন্ট নিষ্ক্রিয়"))
            return false
        }
        if (pinInput == employee.pinCode) {
            viewModelScope.launch {
                repo.setRole(UserRole.EMPLOYEE, employee.id)
                _activeDestination.value = AppDestination.DASHBOARD
                showMessage(uiState.value.strings.t("Welcome, ${employee.name}", "স্বাগতম, ${employee.name}"))
            }
            return true
        }
        return false
    }

    fun toggleWishlist(productId: Long) {
        viewModelScope.launch { repo.toggleWishlist(productId) }
    }

    // Cart
    fun addToCart(product: ProductEntity) {
        val s = uiState.value.strings
        if (product.stockQty <= 0) {
            showMessage(s.outOfStock)
            return
        }
        val current = _cart.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            val existing = current[idx]
            if (existing.quantity < product.stockQty) {
                current[idx] = existing.copy(quantity = existing.quantity + 1)
                _cart.value = current
                showMessage(s.t("Updated cart quantity", "কার্টে সংখ্যা বাড়ানো হয়েছে"))
            } else {
                showMessage(s.t("Max available stock reached", "সর্বোচ্চ স্টক সীমা পূর্ণ হয়েছে"))
            }
        } else {
            current.add(CartItem(product, 1))
            _cart.value = current
            showMessage(s.t("Added to cart", "কার্টে যোগ হয়েছে"))
        }
    }

    fun updateCartQuantity(productId: Long, delta: Int) {
        val current = _cart.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == productId }
        if (idx < 0) return
        val item = current[idx]
        val nextQty = item.quantity + delta
        if (nextQty <= 0) {
            current.removeAt(idx)
        } else if (nextQty <= item.product.stockQty) {
            current[idx] = item.copy(quantity = nextQty)
        }
        _cart.value = current
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    fun checkoutCart(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        paymentMethod: String,
        onSuccess: (OrderEntity) -> Unit
    ) {
        val cartItems = _cart.value
        val s = uiState.value.strings
        if (cartItems.isEmpty()) return
        viewModelScope.launch {
            repo.updateCustomerProfile(customerName.trim(), customerPhone.trim(), deliveryAddress.trim())
            val lines = cartItems.map {
                OrderItemLine(
                    productId = it.product.id,
                    nameEn = it.product.nameEn,
                    nameBn = it.product.nameBn,
                    qty = it.quantity,
                    unitPrice = it.product.sellingPrice
                )
            }
            val result = repo.placeOrder(
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                cartLines = lines,
                paymentMethod = paymentMethod,
                isPosBill = false,
                operatorName = customerName,
                operatorRole = "Customer"
            )
            result.onSuccess { order ->
                _cart.value = emptyList()
                showMessage(s.t("Order ${order.orderCode} placed! Free Home Delivery.", "অর্ডার ${order.orderCode} সম্পন্ন হয়েছে! ফ্রি হোম ডেলিভারি।"))
                onSuccess(order)
            }.onFailure { err ->
                showMessage(err.message ?: "Checkout failed")
            }
        }
    }

    fun updateOrderStatus(orderId: Long, status: OrderStatus) {
        val st = uiState.value
        viewModelScope.launch {
            repo.updateOrderStatus(orderId, status, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Order updated: ${status.en}", "অর্ডার আপডেট হয়েছে: ${status.bn}"))
        }
    }

    fun createPosBill(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        lines: List<OrderItemLine>,
        paymentMethod: String,
        onCreated: (OrderEntity) -> Unit
    ) {
        val st = uiState.value
        viewModelScope.launch {
            val res = repo.placeOrder(
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryAddress = deliveryAddress,
                cartLines = lines,
                paymentMethod = paymentMethod,
                isPosBill = true,
                operatorName = st.operatorName,
                operatorRole = st.operatorRoleLabel
            )
            res.onSuccess { order ->
                showMessage(st.strings.t("Invoice ${order.orderCode} created", "ইনভয়েস ${order.orderCode} তৈরি হয়েছে"))
                onCreated(order)
            }.onFailure { err ->
                showMessage(err.message ?: "Error creating bill")
            }
        }
    }

    // Inventory
    fun saveProduct(product: ProductEntity) {
        val st = uiState.value
        viewModelScope.launch {
            repo.saveProduct(product, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Product saved", "পণ্য সংরক্ষিত হয়েছে"))
        }
    }

    fun recordStockMovement(productId: Long, type: StockMovementType, quantity: Int, note: String) {
        val st = uiState.value
        viewModelScope.launch {
            val res = repo.recordStockMovement(productId, type, quantity, note, st.operatorName, st.operatorRoleLabel)
            res.onSuccess {
                showMessage(st.strings.t("Stock updated", "স্টক আপডেট হয়েছে"))
            }.onFailure {
                showMessage(it.message ?: "Stock update failed")
            }
        }
    }

    // Khata
    fun saveKhataCustomer(customer: KhataCustomerEntity) {
        val st = uiState.value
        viewModelScope.launch {
            repo.saveKhataCustomer(customer, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Khata customer saved", "বাকি খাতা ক্রেতা সংরক্ষিত হয়েছে"))
        }
    }

    fun recordKhataTx(customerId: Long, type: KhataTxType, amount: Long, mode: PaymentMode, note: String) {
        val st = uiState.value
        viewModelScope.launch {
            val res = repo.recordKhataTransaction(customerId, type, amount, mode, note, st.operatorName, st.operatorRoleLabel)
            res.onSuccess {
                showMessage(st.strings.t("Khata ledger updated", "বাকি খাতা আপডেট হয়েছে"))
            }.onFailure {
                showMessage(it.message ?: "Failed")
            }
        }
    }

    // Accounting
    fun addAccountingEntry(type: AccountingType, category: String, amount: Long, mode: PaymentMode, note: String) {
        val st = uiState.value
        viewModelScope.launch {
            repo.addAccountingEntry(type, category, amount, mode, note, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Accounting entry saved", "হিসাব সংরক্ষিত হয়েছে"))
        }
    }

    // EMI
    fun createEmiPlan(
        customerName: String,
        customerPhone: String,
        productName: String,
        totalPrice: Long,
        downPayment: Long,
        months: Int,
        startDateMillis: Long
    ) {
        val st = uiState.value
        viewModelScope.launch {
            val res = repo.createEmiPlan(
                customerName, customerPhone, productName, totalPrice, downPayment, months, startDateMillis,
                st.operatorName, st.operatorRoleLabel
            )
            res.onSuccess {
                showMessage(st.strings.t("EMI plan created", "ইএমআই প্ল্যান তৈরি হয়েছে"))
            }.onFailure {
                showMessage(it.message ?: "Invalid EMI details")
            }
        }
    }

    fun markEmiInstallmentPaid(installmentId: Long, customerName: String, mode: PaymentMode) {
        val st = uiState.value
        viewModelScope.launch {
            repo.markEmiInstallmentPaid(installmentId, customerName, mode, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Installment marked Paid", "কিস্তি পরিশোধিত হয়েছে"))
        }
    }

    // Staff
    fun saveEmployee(employee: EmployeeEntity) {
        val st = uiState.value
        viewModelScope.launch {
            repo.saveEmployee(employee, st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Staff member saved", "কর্মচারীর তথ্য সংরক্ষিত হয়েছে"))
        }
    }

    // Demo & Backup
    fun loadDemoData() {
        val st = uiState.value
        viewModelScope.launch {
            repo.loadDemoData(st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Demo data loaded safely", "ডেমো ডেটা লোড হয়েছে"))
        }
    }

    fun clearDemoData() {
        val st = uiState.value
        viewModelScope.launch {
            repo.clearDemoData(st.operatorName, st.operatorRoleLabel)
            showMessage(st.strings.t("Demo data cleared", "ডেমো ডেটা মুছে ফেলা হয়েছে"))
        }
    }

    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repo.exportBackupJson()
            onReady(json)
        }
    }

    fun restoreBackupJson(rawJson: String) {
        val st = uiState.value
        viewModelScope.launch {
            val res = repo.restoreBackupJson(rawJson, st.operatorName, st.operatorRoleLabel)
            res.onSuccess { count ->
                showMessage(st.strings.t("Restored $count records from backup", "ব্যাকআপ থেকে $count টি রেকর্ড পুনরুদ্ধার হয়েছে"))
            }.onFailure {
                showMessage(st.strings.t("Invalid backup file", "ব্যাকআপ ফাইলটি সঠিক নয়"))
            }
        }
    }

    private data class CoreDataTuple(
        val session: SessionState,
        val products: List<ProductEntity>,
        val movements: List<StockMovementEntity>,
        val orders: List<OrderEntity>,
        val khataCustomers: List<KhataCustomerEntity>
    )

    private data class FinanceDataTuple(
        val khataTxs: List<KhataTransactionEntity>,
        val accounting: List<AccountingEntryEntity>,
        val emiPlans: List<EmiPlanEntity>,
        val emiInsts: List<EmiInstallmentEntity>,
        val employees: List<EmployeeEntity>
    )
}
