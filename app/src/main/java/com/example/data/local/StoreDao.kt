package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    // Products
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsSync(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE isDemo = 1")
    suspend fun deleteDemoProducts()

    @Query("DELETE FROM products")
    suspend fun clearAllProducts()

    // Stock Movements
    @Query("SELECT * FROM stock_movements ORDER BY timestamp DESC")
    fun observeStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements")
    suspend fun getAllStockMovementsSync(): List<StockMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovements(movements: List<StockMovementEntity>)

    @Query("DELETE FROM stock_movements WHERE isDemo = 1")
    suspend fun deleteDemoStockMovements()

    @Query("DELETE FROM stock_movements")
    suspend fun clearAllStockMovements()

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders")
    suspend fun getAllOrdersSync(): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<OrderEntity>)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("DELETE FROM orders WHERE isDemo = 1")
    suspend fun deleteDemoOrders()

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()

    // Khata Customers & Transactions
    @Query("SELECT * FROM khata_customers ORDER BY updatedAt DESC")
    fun observeKhataCustomers(): Flow<List<KhataCustomerEntity>>

    @Query("SELECT * FROM khata_customers")
    suspend fun getAllKhataCustomersSync(): List<KhataCustomerEntity>

    @Query("SELECT * FROM khata_customers WHERE id = :id")
    suspend fun getKhataCustomerById(id: Long): KhataCustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataCustomer(customer: KhataCustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataCustomers(customers: List<KhataCustomerEntity>)

    @Update
    suspend fun updateKhataCustomer(customer: KhataCustomerEntity)

    @Query("DELETE FROM khata_customers WHERE isDemo = 1")
    suspend fun deleteDemoKhataCustomers()

    @Query("DELETE FROM khata_customers")
    suspend fun clearAllKhataCustomers()

    @Query("SELECT * FROM khata_transactions ORDER BY timestamp DESC")
    fun observeKhataTransactions(): Flow<List<KhataTransactionEntity>>

    @Query("SELECT * FROM khata_transactions")
    suspend fun getAllKhataTransactionsSync(): List<KhataTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataTransaction(tx: KhataTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataTransactions(txs: List<KhataTransactionEntity>)

    @Query("DELETE FROM khata_transactions WHERE isDemo = 1")
    suspend fun deleteDemoKhataTransactions()

    @Query("DELETE FROM khata_transactions")
    suspend fun clearAllKhataTransactions()

    // Accounting
    @Query("SELECT * FROM accounting_entries ORDER BY timestamp DESC")
    fun observeAccountingEntries(): Flow<List<AccountingEntryEntity>>

    @Query("SELECT * FROM accounting_entries")
    suspend fun getAllAccountingEntriesSync(): List<AccountingEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccountingEntry(entry: AccountingEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccountingEntries(entries: List<AccountingEntryEntity>)

    @Query("DELETE FROM accounting_entries WHERE isDemo = 1")
    suspend fun deleteDemoAccountingEntries()

    @Query("DELETE FROM accounting_entries")
    suspend fun clearAllAccountingEntries()

    // EMI Plans & Installments
    @Query("SELECT * FROM emi_plans ORDER BY createdAt DESC")
    fun observeEmiPlans(): Flow<List<EmiPlanEntity>>

    @Query("SELECT * FROM emi_plans")
    suspend fun getAllEmiPlansSync(): List<EmiPlanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmiPlan(plan: EmiPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmiPlans(plans: List<EmiPlanEntity>)

    @Query("DELETE FROM emi_plans WHERE isDemo = 1")
    suspend fun deleteDemoEmiPlans()

    @Query("DELETE FROM emi_plans")
    suspend fun clearAllEmiPlans()

    @Query("SELECT * FROM emi_installments ORDER BY dueDateMillis ASC")
    fun observeEmiInstallments(): Flow<List<EmiInstallmentEntity>>

    @Query("SELECT * FROM emi_installments")
    suspend fun getAllEmiInstallmentsSync(): List<EmiInstallmentEntity>

    @Query("SELECT * FROM emi_installments WHERE id = :id")
    suspend fun getEmiInstallmentById(id: Long): EmiInstallmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmiInstallments(installments: List<EmiInstallmentEntity>)

    @Update
    suspend fun updateEmiInstallment(installment: EmiInstallmentEntity)

    @Query("DELETE FROM emi_installments WHERE isDemo = 1")
    suspend fun deleteDemoEmiInstallments()

    @Query("DELETE FROM emi_installments")
    suspend fun clearAllEmiInstallments()

    // Employees
    @Query("SELECT * FROM employees ORDER BY id ASC")
    fun observeEmployees(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM employees")
    suspend fun getAllEmployeesSync(): List<EmployeeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: EmployeeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(employees: List<EmployeeEntity>)

    @Update
    suspend fun updateEmployee(employee: EmployeeEntity)

    @Query("DELETE FROM employees WHERE isDemo = 1")
    suspend fun deleteDemoEmployees()

    @Query("DELETE FROM employees")
    suspend fun clearAllEmployees()

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs")
    suspend fun getAllAuditLogsSync(): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<AuditLogEntity>)

    @Query("DELETE FROM audit_logs WHERE isDemo = 1")
    suspend fun deleteDemoAuditLogs()

    @Query("DELETE FROM audit_logs")
    suspend fun clearAllAuditLogs()
}
