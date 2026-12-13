package com.example.data.repo

import com.example.core.AccountingType
import com.example.core.AppLanguage
import com.example.core.KhataTxType
import com.example.core.OrderStatus
import com.example.core.PaymentMode
import com.example.core.StockMovementType
import com.example.core.UserRole
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToLong

class StoreRepository(
    private val dao: StoreDao,
    private val prefs: SessionPreferences,
    val syncGateway: StoreSyncGateway = LocalOfflineSyncGateway()
) {
    val sessionFlow: Flow<SessionState> = prefs.sessionFlow
    val productsFlow: Flow<List<ProductEntity>> = dao.observeProducts()
    val stockMovementsFlow: Flow<List<StockMovementEntity>> = dao.observeStockMovements()
    val ordersFlow: Flow<List<OrderEntity>> = dao.observeOrders()
    val khataCustomersFlow: Flow<List<KhataCustomerEntity>> = dao.observeKhataCustomers()
    val khataTransactionsFlow: Flow<List<KhataTransactionEntity>> = dao.observeKhataTransactions()
    val accountingEntriesFlow: Flow<List<AccountingEntryEntity>> = dao.observeAccountingEntries()
    val emiPlansFlow: Flow<List<EmiPlanEntity>> = dao.observeEmiPlans()
    val emiInstallmentsFlow: Flow<List<EmiInstallmentEntity>> = dao.observeEmiInstallments()
    val employeesFlow: Flow<List<EmployeeEntity>> = dao.observeEmployees()
    val auditLogsFlow: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()

    suspend fun ensureInitialDemoData() {
        val session = prefs.sessionFlow.first()
        if (!session.demoInitialized) {
            if (dao.getAllProductsSync().isEmpty()) {
                StoreSeedData.seedAll(dao)
            }
            prefs.markDemoInitialized()
        }
    }

    suspend fun loadDemoData(operatorName: String, operatorRole: String) {
        clearDemoDataInternal()
        StoreSeedData.seedAll(dao)
        recordAudit("LOAD_DEMO", "Loaded [DEMO] sample electronics shop dataset", operatorName, operatorRole)
    }

    suspend fun clearDemoData(operatorName: String, operatorRole: String) {
        clearDemoDataInternal()
        recordAudit("CLEAR_DEMO", "Cleared all [DEMO] sample records safely", operatorName, operatorRole)
    }

    private suspend fun clearDemoDataInternal() {
        dao.deleteDemoAuditLogs()
        dao.deleteDemoEmployees()
        dao.deleteDemoEmiInstallments()
        dao.deleteDemoEmiPlans()
        dao.deleteDemoAccountingEntries()
        dao.deleteDemoKhataTransactions()
        dao.deleteDemoKhataCustomers()
        dao.deleteDemoOrders()
        dao.deleteDemoStockMovements()
        dao.deleteDemoProducts()
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setRole(role: UserRole, employeeId: Long? = null) = prefs.setRole(role, employeeId)
    suspend fun updateCustomerProfile(name: String, phone: String, address: String) =
        prefs.updateCustomerProfile(name, phone, address)
    suspend fun toggleWishlist(productId: Long) = prefs.toggleWishlist(productId)
    suspend fun setDarkMode(enabled: Boolean) = prefs.setDarkMode(enabled)

    // Customer Order Checkout with automatic stock deduction
    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        cartLines: List<OrderItemLine>,
        paymentMethod: String,
        isPosBill: Boolean = false,
        operatorName: String = customerName,
        operatorRole: String = "Customer"
    ): Result<OrderEntity> = runCatching {
        require(cartLines.isNotEmpty()) { "Cart is empty" }
        val now = System.currentTimeMillis()
        for (line in cartLines) {
            if (line.productId > 0L) {
                val product = dao.getProductById(line.productId)
                    ?: error("Product unavailable: ${line.nameEn}")
                require(product.stockQty >= line.qty) {
                    "Insufficient stock for ${product.nameEn} (Available: ${product.stockQty})"
                }
            }
        }
        // Deduct stock & log movement
        for (line in cartLines) {
            if (line.productId > 0L) {
                val product = dao.getProductById(line.productId)!!
                dao.updateProduct(product.copy(stockQty = product.stockQty - line.qty))
                dao.insertStockMovement(
                    StockMovementEntity(
                        productId = product.id,
                        productName = product.nameEn,
                        type = StockMovementType.STOCK_OUT.name,
                        quantity = line.qty,
                        note = if (isPosBill) "POS Bill Sale" else "Customer Order Checkout",
                        operatorName = operatorName,
                        timestamp = now
                    )
                )
            }
        }
        val subtotal = cartLines.sumOf { it.lineTotal }
        val orderCode = "NUR-${(now % 1000000).toString().padStart(6, '0')}"
        val order = OrderEntity(
            orderCode = orderCode,
            customerName = customerName.trim(),
            customerPhone = customerPhone.trim(),
            deliveryAddress = deliveryAddress.trim(),
            itemsJson = OrderItemsCodec.encode(cartLines),
            subtotal = subtotal,
            deliveryFee = 0L,
            totalAmount = subtotal,
            paymentMethod = paymentMethod,
            status = if (isPosBill) OrderStatus.DELIVERED.name else OrderStatus.PENDING.name,
            createdAt = now,
            updatedAt = now,
            isPosBill = isPosBill
        )
        val insertedId = dao.insertOrder(order)

        // If POS bill or UPI, record accounting sale automatically
        if (isPosBill) {
            val accMode = if (paymentMethod == "UPI") PaymentMode.UPI_BANK.name else PaymentMode.CASH.name
            dao.insertAccountingEntry(
                AccountingEntryEntity(
                    entryType = AccountingType.SALE.name,
                    category = "Counter POS Bill",
                    amount = subtotal,
                    paymentMode = accMode,
                    note = "Invoice $orderCode for $customerName",
                    operatorName = operatorName,
                    timestamp = now
                )
            )
        }
        recordAudit(
            action = if (isPosBill) "POS_BILL_CREATED" else "ORDER_PLACED",
            details = "$orderCode • ₹$subtotal • Free Home Delivery ($paymentMethod)",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
        order.copy(id = insertedId)
    }

    suspend fun updateOrderStatus(
        orderId: Long,
        newStatus: OrderStatus,
        operatorName: String,
        operatorRole: String
    ) {
        val existing = dao.getOrderById(orderId) ?: return
        val oldStatus = runCatching { OrderStatus.valueOf(existing.status) }.getOrNull()
        if (oldStatus == newStatus) return
        val now = System.currentTimeMillis()

        // Restock if transitioning into CANCELLED from non-cancelled
        if (newStatus == OrderStatus.CANCELLED && oldStatus != OrderStatus.CANCELLED) {
            val lines = OrderItemsCodec.decode(existing.itemsJson)
            lines.forEach { line ->
                if (line.productId > 0L) {
                    val product = dao.getProductById(line.productId)
                    if (product != null) {
                        dao.updateProduct(product.copy(stockQty = product.stockQty + line.qty))
                        dao.insertStockMovement(
                            StockMovementEntity(
                                productId = product.id,
                                productName = product.nameEn,
                                type = StockMovementType.RETURNED.name,
                                quantity = line.qty,
                                note = "Restocked from cancelled order ${existing.orderCode}",
                                operatorName = operatorName,
                                timestamp = now
                            )
                        )
                    }
                }
            }
        }

        // Auto-record accounting sale when marked DELIVERED (for non-POS customer orders)
        if (newStatus == OrderStatus.DELIVERED && !existing.isPosBill) {
            val accMode = if (existing.paymentMethod == "UPI") PaymentMode.UPI_BANK.name else PaymentMode.CASH.name
            dao.insertAccountingEntry(
                AccountingEntryEntity(
                    entryType = AccountingType.SALE.name,
                    category = "Home Delivery Order",
                    amount = existing.totalAmount,
                    paymentMode = accMode,
                    note = "Delivered ${existing.orderCode} (${existing.customerName})",
                    operatorName = operatorName,
                    timestamp = now
                )
            )
        }

        dao.updateOrder(existing.copy(status = newStatus.name, updatedAt = now))
        recordAudit(
            action = "ORDER_STATUS",
            details = "${existing.orderCode} changed to ${newStatus.en}",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    // Inventory
    suspend fun saveProduct(
        product: ProductEntity,
        operatorName: String,
        operatorRole: String
    ) {
        val isEdit = product.id > 0L
        dao.insertProduct(product)
        recordAudit(
            action = if (isEdit) "PRODUCT_UPDATED" else "PRODUCT_ADDED",
            details = "${product.nameEn} (${product.brand}) • ₹${product.sellingPrice} • Stock: ${product.stockQty}",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    suspend fun recordStockMovement(
        productId: Long,
        type: StockMovementType,
        quantity: Int,
        note: String,
        operatorName: String,
        operatorRole: String
    ): Result<Unit> = runCatching {
        require(quantity > 0) { "Quantity must be positive" }
        val product = dao.getProductById(productId) ?: error("Product not found")
        val updatedQty = when (type) {
            StockMovementType.STOCK_IN, StockMovementType.RETURNED -> product.stockQty + quantity
            StockMovementType.STOCK_OUT, StockMovementType.DAMAGED -> {
                require(product.stockQty >= quantity) { "Not enough stock (Available: ${product.stockQty})" }
                product.stockQty - quantity
            }
        }
        dao.updateProduct(product.copy(stockQty = updatedQty))
        dao.insertStockMovement(
            StockMovementEntity(
                productId = product.id,
                productName = product.nameEn,
                type = type.name,
                quantity = quantity,
                note = note.ifBlank { type.en },
                operatorName = operatorName,
                timestamp = System.currentTimeMillis()
            )
        )
        recordAudit(
            action = "STOCK_${type.name}",
            details = "${product.nameEn}: ${type.en} $quantity units (New stock: $updatedQty)",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    // Khata Ledger
    suspend fun saveKhataCustomer(
        customer: KhataCustomerEntity,
        operatorName: String,
        operatorRole: String
    ) {
        val isNew = customer.id == 0L
        dao.insertKhataCustomer(customer.copy(updatedAt = System.currentTimeMillis()))
        recordAudit(
            action = if (isNew) "KHATA_CUSTOMER_ADDED" else "KHATA_CUSTOMER_UPDATED",
            details = "${customer.name} (${customer.phone}) • Limit ₹${customer.creditLimit}",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    suspend fun recordKhataTransaction(
        customerId: Long,
        type: KhataTxType,
        amount: Long,
        paymentMode: PaymentMode,
        note: String,
        operatorName: String,
        operatorRole: String
    ): Result<Unit> = runCatching {
        require(amount > 0) { "Amount must be greater than 0" }
        val customer = dao.getKhataCustomerById(customerId) ?: error("Customer not found")
        val before = customer.currentBalance
        val after = when (type) {
            KhataTxType.CREDIT_SALE -> before + amount
            KhataTxType.PAYMENT, KhataTxType.ADVANCE -> before - amount
        }
        val now = System.currentTimeMillis()
        dao.updateKhataCustomer(customer.copy(currentBalance = after, updatedAt = now))
        dao.insertKhataTransaction(
            KhataTransactionEntity(
                customerId = customer.id,
                customerName = customer.name,
                type = type.name,
                amount = amount,
                balanceBefore = before,
                balanceAfter = after,
                paymentMode = paymentMode.name,
                note = note.ifBlank { type.en },
                operatorName = operatorName,
                timestamp = now
            )
        )
        if (type == KhataTxType.PAYMENT || type == KhataTxType.ADVANCE) {
            dao.insertAccountingEntry(
                AccountingEntryEntity(
                    entryType = AccountingType.OTHER_INCOME.name,
                    category = "Khata Recovery",
                    amount = amount,
                    paymentMode = paymentMode.name,
                    note = "${type.en} from ${customer.name}",
                    operatorName = operatorName,
                    timestamp = now
                )
            )
        }
        recordAudit(
            action = "KHATA_${type.name}",
            details = "${customer.name}: ₹$amount (${type.en}), Bal: ₹$before -> ₹$after",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    // Accounting
    suspend fun addAccountingEntry(
        entryType: AccountingType,
        category: String,
        amount: Long,
        paymentMode: PaymentMode,
        note: String,
        operatorName: String,
        operatorRole: String
    ) {
        dao.insertAccountingEntry(
            AccountingEntryEntity(
                entryType = entryType.name,
                category = category,
                amount = amount,
                paymentMode = paymentMode.name,
                note = note,
                operatorName = operatorName,
                timestamp = System.currentTimeMillis()
            )
        )
        recordAudit(
            action = "ACCOUNTING_${entryType.name}",
            details = "$category • ₹$amount (${paymentMode.en})",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    // EMI Plans
    suspend fun createEmiPlan(
        customerName: String,
        customerPhone: String,
        productName: String,
        totalPrice: Long,
        downPayment: Long,
        months: Int,
        startDateMillis: Long,
        operatorName: String,
        operatorRole: String
    ): Result<Unit> = runCatching {
        require(months in 1..60) { "Months must be between 1 and 60" }
        require(totalPrice > downPayment) { "Down payment must be less than total price" }
        val principal = totalPrice - downPayment
        val monthly = (principal.toDouble() / months).roundToLong()
        val now = System.currentTimeMillis()

        val planId = dao.insertEmiPlan(
            EmiPlanEntity(
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                productName = productName.trim(),
                totalPrice = totalPrice,
                downPayment = downPayment,
                principalAmount = principal,
                months = months,
                monthlyInstallment = monthly,
                startDateMillis = startDateMillis,
                createdAt = now
            )
        )

        var remaining = principal
        val installments = (1..months).map { idx ->
            val amt = if (idx == months) max(0L, remaining) else monthly
            remaining -= amt
            val cal = Calendar.getInstance().apply {
                timeInMillis = startDateMillis
                add(Calendar.MONTH, idx - 1)
            }
            EmiInstallmentEntity(
                planId = planId,
                installmentNumber = idx,
                dueDateMillis = cal.timeInMillis,
                amount = amt
            )
        }
        dao.insertEmiInstallments(installments)

        if (downPayment > 0) {
            dao.insertAccountingEntry(
                AccountingEntryEntity(
                    entryType = AccountingType.SALE.name,
                    category = "EMI Down Payment",
                    amount = downPayment,
                    paymentMode = PaymentMode.CASH.name,
                    note = "Down payment for $productName ($customerName)",
                    operatorName = operatorName,
                    timestamp = now
                )
            )
        }

        recordAudit(
            action = "EMI_PLAN_CREATED",
            details = "$customerName • $productName • $months mos x ₹$monthly",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    suspend fun markEmiInstallmentPaid(
        installmentId: Long,
        customerName: String,
        paymentMode: PaymentMode,
        operatorName: String,
        operatorRole: String
    ) {
        val inst = dao.getEmiInstallmentById(installmentId) ?: return
        if (inst.isPaid) return
        val now = System.currentTimeMillis()
        dao.updateEmiInstallment(
            inst.copy(isPaid = true, paidAtMillis = now, paymentMode = paymentMode.name)
        )
        dao.insertAccountingEntry(
            AccountingEntryEntity(
                entryType = AccountingType.SALE.name,
                category = "EMI Installment",
                amount = inst.amount,
                paymentMode = paymentMode.name,
                note = "EMI #${inst.installmentNumber} paid by $customerName",
                operatorName = operatorName,
                timestamp = now
            )
        )
        recordAudit(
            action = "EMI_INSTALLMENT_PAID",
            details = "$customerName EMI #${inst.installmentNumber} • ₹${inst.amount} (${paymentMode.en})",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    // Employees
    suspend fun saveEmployee(
        employee: EmployeeEntity,
        operatorName: String,
        operatorRole: String
    ) {
        val isNew = employee.id == 0L
        dao.insertEmployee(employee)
        recordAudit(
            action = if (isNew) "STAFF_ADDED" else "STAFF_UPDATED",
            details = "${employee.name} (${employee.roleTitle}) • Active: ${employee.isActive}",
            operatorName = operatorName,
            operatorRole = operatorRole
        )
    }

    suspend fun exportBackupJson(): String = BackupManager.exportToJson(dao)
    suspend fun restoreBackupJson(rawJson: String, operatorName: String, operatorRole: String): Result<Int> {
        val result = BackupManager.restoreFromJson(dao, rawJson)
        if (result.isSuccess) {
            recordAudit(
                action = "BACKUP_RESTORED",
                details = "Restored ${result.getOrDefault(0)} records from JSON backup",
                operatorName = operatorName,
                operatorRole = operatorRole
            )
        }
        return result
    }

    private suspend fun recordAudit(
        action: String,
        details: String,
        operatorName: String,
        operatorRole: String
    ) {
        dao.insertAuditLog(
            AuditLogEntity(
                action = action,
                details = details,
                operatorName = operatorName,
                operatorRole = operatorRole,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
