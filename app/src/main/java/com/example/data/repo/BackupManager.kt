package com.example.data.repo

import com.example.data.local.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Clean modular sync abstraction ready for future Firebase Firestore cloud sync.
 * Currently backed by local Room + JSON Backup portability.
 */
interface StoreSyncGateway {
    val providerName: String
    val isConnected: Boolean
}

class LocalOfflineSyncGateway : StoreSyncGateway {
    override val providerName: String = "Local SQLite + JSON Backup (Firestore-Ready)"
    override val isConnected: Boolean = false
}

object BackupManager {
    private const val BACKUP_VERSION = 1

    suspend fun exportToJson(dao: StoreDao): String {
        val root = JSONObject()
        root.put("app", "NUR STORE")
        root.put("version", BACKUP_VERSION)
        root.put("exportedAt", System.currentTimeMillis())

        root.put("products", JSONArray().apply {
            dao.getAllProductsSync().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("nameEn", p.nameEn)
                    put("nameBn", p.nameBn)
                    put("brand", p.brand)
                    put("category", p.category)
                    put("sellingPrice", p.sellingPrice)
                    put("mrp", p.mrp)
                    put("stockQty", p.stockQty)
                    put("lowStockThreshold", p.lowStockThreshold)
                    put("warrantyInfo", p.warrantyInfo)
                    put("serialNotes", p.serialNotes)
                    put("specs", p.specs)
                    put("isActive", p.isActive)
                    put("isDemo", p.isDemo)
                })
            }
        })

        root.put("stockMovements", JSONArray().apply {
            dao.getAllStockMovementsSync().forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("productId", m.productId)
                    put("productName", m.productName)
                    put("type", m.type)
                    put("quantity", m.quantity)
                    put("note", m.note)
                    put("operatorName", m.operatorName)
                    put("timestamp", m.timestamp)
                    put("isDemo", m.isDemo)
                })
            }
        })

        root.put("orders", JSONArray().apply {
            dao.getAllOrdersSync().forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("orderCode", o.orderCode)
                    put("customerName", o.customerName)
                    put("customerPhone", o.customerPhone)
                    put("deliveryAddress", o.deliveryAddress)
                    put("itemsJson", o.itemsJson)
                    put("subtotal", o.subtotal)
                    put("deliveryFee", o.deliveryFee)
                    put("totalAmount", o.totalAmount)
                    put("paymentMethod", o.paymentMethod)
                    put("status", o.status)
                    put("createdAt", o.createdAt)
                    put("updatedAt", o.updatedAt)
                    put("isPosBill", o.isPosBill)
                    put("isDemo", o.isDemo)
                })
            }
        })

        root.put("khataCustomers", JSONArray().apply {
            dao.getAllKhataCustomersSync().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("address", c.address)
                    put("creditLimit", c.creditLimit)
                    put("currentBalance", c.currentBalance)
                    put("updatedAt", c.updatedAt)
                    put("isDemo", c.isDemo)
                })
            }
        })

        root.put("khataTransactions", JSONArray().apply {
            dao.getAllKhataTransactionsSync().forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("customerId", t.customerId)
                    put("customerName", t.customerName)
                    put("type", t.type)
                    put("amount", t.amount)
                    put("balanceBefore", t.balanceBefore)
                    put("balanceAfter", t.balanceAfter)
                    put("paymentMode", t.paymentMode)
                    put("note", t.note)
                    put("operatorName", t.operatorName)
                    put("timestamp", t.timestamp)
                    put("isDemo", t.isDemo)
                })
            }
        })

        root.put("accountingEntries", JSONArray().apply {
            dao.getAllAccountingEntriesSync().forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("entryType", a.entryType)
                    put("category", a.category)
                    put("amount", a.amount)
                    put("paymentMode", a.paymentMode)
                    put("note", a.note)
                    put("operatorName", a.operatorName)
                    put("timestamp", a.timestamp)
                    put("isDemo", a.isDemo)
                })
            }
        })

        root.put("emiPlans", JSONArray().apply {
            dao.getAllEmiPlansSync().forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("customerName", e.customerName)
                    put("customerPhone", e.customerPhone)
                    put("productName", e.productName)
                    put("totalPrice", e.totalPrice)
                    put("downPayment", e.downPayment)
                    put("principalAmount", e.principalAmount)
                    put("months", e.months)
                    put("monthlyInstallment", e.monthlyInstallment)
                    put("startDateMillis", e.startDateMillis)
                    put("createdAt", e.createdAt)
                    put("isDemo", e.isDemo)
                })
            }
        })

        root.put("emiInstallments", JSONArray().apply {
            dao.getAllEmiInstallmentsSync().forEach { inst ->
                put(JSONObject().apply {
                    put("id", inst.id)
                    put("planId", inst.planId)
                    put("installmentNumber", inst.installmentNumber)
                    put("dueDateMillis", inst.dueDateMillis)
                    put("amount", inst.amount)
                    put("isPaid", inst.isPaid)
                    put("paidAtMillis", inst.paidAtMillis ?: JSONObject.NULL)
                    put("paymentMode", inst.paymentMode ?: JSONObject.NULL)
                    put("isDemo", inst.isDemo)
                })
            }
        })

        root.put("employees", JSONArray().apply {
            dao.getAllEmployeesSync().forEach { emp ->
                put(JSONObject().apply {
                    put("id", emp.id)
                    put("name", emp.name)
                    put("phone", emp.phone)
                    put("roleTitle", emp.roleTitle)
                    put("pinCode", emp.pinCode)
                    put("permInventory", emp.permInventory)
                    put("permOrders", emp.permOrders)
                    put("permKhata", emp.permKhata)
                    put("permEmi", emp.permEmi)
                    put("permAccounting", emp.permAccounting)
                    put("permBilling", emp.permBilling)
                    put("isActive", emp.isActive)
                    put("isDemo", emp.isDemo)
                })
            }
        })

        root.put("auditLogs", JSONArray().apply {
            dao.getAllAuditLogsSync().forEach { log ->
                put(JSONObject().apply {
                    put("id", log.id)
                    put("action", log.action)
                    put("details", log.details)
                    put("operatorName", log.operatorName)
                    put("operatorRole", log.operatorRole)
                    put("timestamp", log.timestamp)
                    put("isDemo", log.isDemo)
                })
            }
        })

        return root.toString(2)
    }

    suspend fun restoreFromJson(dao: StoreDao, rawJson: String): Result<Int> = runCatching {
        val root = JSONObject(rawJson)
        require(root.has("products") && root.has("orders")) {
            "Invalid NUR STORE backup file."
        }

        dao.clearAllProducts()
        dao.clearAllStockMovements()
        dao.clearAllOrders()
        dao.clearAllKhataCustomers()
        dao.clearAllKhataTransactions()
        dao.clearAllAccountingEntries()
        dao.clearAllEmiPlans()
        dao.clearAllEmiInstallments()
        dao.clearAllEmployees()
        dao.clearAllAuditLogs()

        var restoredRecords = 0

        val productsArr = root.optJSONArray("products") ?: JSONArray()
        val products = buildList {
            for (i in 0 until productsArr.length()) {
                val o = productsArr.getJSONObject(i)
                add(
                    ProductEntity(
                        id = o.getLong("id"),
                        nameEn = o.getString("nameEn"),
                        nameBn = o.getString("nameBn"),
                        brand = o.getString("brand"),
                        category = o.getString("category"),
                        sellingPrice = o.getLong("sellingPrice"),
                        mrp = o.getLong("mrp"),
                        stockQty = o.getInt("stockQty"),
                        lowStockThreshold = o.getInt("lowStockThreshold"),
                        warrantyInfo = o.getString("warrantyInfo"),
                        serialNotes = o.optString("serialNotes", ""),
                        specs = o.optString("specs", ""),
                        isActive = o.optBoolean("isActive", true),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertProducts(products)
        restoredRecords += products.size

        val movArr = root.optJSONArray("stockMovements") ?: JSONArray()
        val movements = buildList {
            for (i in 0 until movArr.length()) {
                val o = movArr.getJSONObject(i)
                add(
                    StockMovementEntity(
                        id = o.getLong("id"),
                        productId = o.getLong("productId"),
                        productName = o.getString("productName"),
                        type = o.getString("type"),
                        quantity = o.getInt("quantity"),
                        note = o.optString("note", ""),
                        operatorName = o.optString("operatorName", ""),
                        timestamp = o.getLong("timestamp"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertStockMovements(movements)
        restoredRecords += movements.size

        val ordersArr = root.optJSONArray("orders") ?: JSONArray()
        val orders = buildList {
            for (i in 0 until ordersArr.length()) {
                val o = ordersArr.getJSONObject(i)
                add(
                    OrderEntity(
                        id = o.getLong("id"),
                        orderCode = o.getString("orderCode"),
                        customerName = o.getString("customerName"),
                        customerPhone = o.getString("customerPhone"),
                        deliveryAddress = o.getString("deliveryAddress"),
                        itemsJson = o.getString("itemsJson"),
                        subtotal = o.getLong("subtotal"),
                        deliveryFee = o.optLong("deliveryFee", 0L),
                        totalAmount = o.getLong("totalAmount"),
                        paymentMethod = o.getString("paymentMethod"),
                        status = o.getString("status"),
                        createdAt = o.getLong("createdAt"),
                        updatedAt = o.getLong("updatedAt"),
                        isPosBill = o.optBoolean("isPosBill", false),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertOrders(orders)
        restoredRecords += orders.size

        val kcArr = root.optJSONArray("khataCustomers") ?: JSONArray()
        val kcs = buildList {
            for (i in 0 until kcArr.length()) {
                val o = kcArr.getJSONObject(i)
                add(
                    KhataCustomerEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        phone = o.getString("phone"),
                        address = o.optString("address", ""),
                        creditLimit = o.getLong("creditLimit"),
                        currentBalance = o.getLong("currentBalance"),
                        updatedAt = o.getLong("updatedAt"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertKhataCustomers(kcs)
        restoredRecords += kcs.size

        val ktArr = root.optJSONArray("khataTransactions") ?: JSONArray()
        val kts = buildList {
            for (i in 0 until ktArr.length()) {
                val o = ktArr.getJSONObject(i)
                add(
                    KhataTransactionEntity(
                        id = o.getLong("id"),
                        customerId = o.getLong("customerId"),
                        customerName = o.getString("customerName"),
                        type = o.getString("type"),
                        amount = o.getLong("amount"),
                        balanceBefore = o.getLong("balanceBefore"),
                        balanceAfter = o.getLong("balanceAfter"),
                        paymentMode = o.getString("paymentMode"),
                        note = o.optString("note", ""),
                        operatorName = o.optString("operatorName", ""),
                        timestamp = o.getLong("timestamp"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertKhataTransactions(kts)
        restoredRecords += kts.size

        val accArr = root.optJSONArray("accountingEntries") ?: JSONArray()
        val accs = buildList {
            for (i in 0 until accArr.length()) {
                val o = accArr.getJSONObject(i)
                add(
                    AccountingEntryEntity(
                        id = o.getLong("id"),
                        entryType = o.getString("entryType"),
                        category = o.getString("category"),
                        amount = o.getLong("amount"),
                        paymentMode = o.getString("paymentMode"),
                        note = o.optString("note", ""),
                        operatorName = o.optString("operatorName", ""),
                        timestamp = o.getLong("timestamp"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertAccountingEntries(accs)
        restoredRecords += accs.size

        val emiArr = root.optJSONArray("emiPlans") ?: JSONArray()
        val emis = buildList {
            for (i in 0 until emiArr.length()) {
                val o = emiArr.getJSONObject(i)
                add(
                    EmiPlanEntity(
                        id = o.getLong("id"),
                        customerName = o.getString("customerName"),
                        customerPhone = o.getString("customerPhone"),
                        productName = o.getString("productName"),
                        totalPrice = o.getLong("totalPrice"),
                        downPayment = o.getLong("downPayment"),
                        principalAmount = o.getLong("principalAmount"),
                        months = o.getInt("months"),
                        monthlyInstallment = o.getLong("monthlyInstallment"),
                        startDateMillis = o.getLong("startDateMillis"),
                        createdAt = o.getLong("createdAt"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertEmiPlans(emis)
        restoredRecords += emis.size

        val instArr = root.optJSONArray("emiInstallments") ?: JSONArray()
        val insts = buildList {
            for (i in 0 until instArr.length()) {
                val o = instArr.getJSONObject(i)
                add(
                    EmiInstallmentEntity(
                        id = o.getLong("id"),
                        planId = o.getLong("planId"),
                        installmentNumber = o.getInt("installmentNumber"),
                        dueDateMillis = o.getLong("dueDateMillis"),
                        amount = o.getLong("amount"),
                        isPaid = o.optBoolean("isPaid", false),
                        paidAtMillis = if (o.isNull("paidAtMillis")) null else o.getLong("paidAtMillis"),
                        paymentMode = if (o.isNull("paymentMode")) null else o.getString("paymentMode"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertEmiInstallments(insts)
        restoredRecords += insts.size

        val empArr = root.optJSONArray("employees") ?: JSONArray()
        val emps = buildList {
            for (i in 0 until empArr.length()) {
                val o = empArr.getJSONObject(i)
                add(
                    EmployeeEntity(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        phone = o.getString("phone"),
                        roleTitle = o.getString("roleTitle"),
                        pinCode = o.getString("pinCode"),
                        permInventory = o.optBoolean("permInventory", false),
                        permOrders = o.optBoolean("permOrders", false),
                        permKhata = o.optBoolean("permKhata", false),
                        permEmi = o.optBoolean("permEmi", false),
                        permAccounting = o.optBoolean("permAccounting", false),
                        permBilling = o.optBoolean("permBilling", false),
                        isActive = o.optBoolean("isActive", true),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertEmployees(emps)
        restoredRecords += emps.size

        val logArr = root.optJSONArray("auditLogs") ?: JSONArray()
        val logs = buildList {
            for (i in 0 until logArr.length()) {
                val o = logArr.getJSONObject(i)
                add(
                    AuditLogEntity(
                        id = o.getLong("id"),
                        action = o.getString("action"),
                        details = o.getString("details"),
                        operatorName = o.getString("operatorName"),
                        operatorRole = o.getString("operatorRole"),
                        timestamp = o.getLong("timestamp"),
                        isDemo = o.optBoolean("isDemo", false)
                    )
                )
            }
        }
        dao.insertAuditLogs(logs)
        restoredRecords += logs.size

        restoredRecords
    }
}
