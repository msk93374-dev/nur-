package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameEn: String,
    val nameBn: String,
    val brand: String,
    val category: String,
    val sellingPrice: Long,
    val mrp: Long,
    val stockQty: Int,
    val lowStockThreshold: Int,
    val warrantyInfo: String,
    val serialNotes: String,
    val specs: String,
    val isActive: Boolean = true,
    val isDemo: Boolean = false
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val type: String, // StockMovementType.name
    val quantity: Int,
    val note: String,
    val operatorName: String,
    val timestamp: Long,
    val isDemo: Boolean = false
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val itemsJson: String,
    val subtotal: Long,
    val deliveryFee: Long = 0L,
    val totalAmount: Long,
    val paymentMethod: String, // COD or UPI
    val status: String, // OrderStatus.name
    val createdAt: Long,
    val updatedAt: Long,
    val isPosBill: Boolean = false,
    val isDemo: Boolean = false
)

@Entity(tableName = "khata_customers")
data class KhataCustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String,
    val creditLimit: Long,
    val currentBalance: Long,
    val updatedAt: Long,
    val isDemo: Boolean = false
)

@Entity(tableName = "khata_transactions")
data class KhataTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val customerName: String,
    val type: String, // KhataTxType.name
    val amount: Long,
    val balanceBefore: Long,
    val balanceAfter: Long,
    val paymentMode: String, // PaymentMode.name
    val note: String,
    val operatorName: String,
    val timestamp: Long,
    val isDemo: Boolean = false
)

@Entity(tableName = "accounting_entries")
data class AccountingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entryType: String, // AccountingType.name
    val category: String,
    val amount: Long,
    val paymentMode: String, // PaymentMode.name
    val note: String,
    val operatorName: String,
    val timestamp: Long,
    val isDemo: Boolean = false
)

@Entity(tableName = "emi_plans")
data class EmiPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val customerPhone: String,
    val productName: String,
    val totalPrice: Long,
    val downPayment: Long,
    val principalAmount: Long,
    val months: Int,
    val monthlyInstallment: Long,
    val startDateMillis: Long,
    val createdAt: Long,
    val isDemo: Boolean = false
)

@Entity(tableName = "emi_installments")
data class EmiInstallmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val installmentNumber: Int,
    val dueDateMillis: Long,
    val amount: Long,
    val isPaid: Boolean = false,
    val paidAtMillis: Long? = null,
    val paymentMode: String? = null,
    val isDemo: Boolean = false
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val roleTitle: String,
    val pinCode: String,
    val permInventory: Boolean,
    val permOrders: Boolean,
    val permKhata: Boolean,
    val permEmi: Boolean,
    val permAccounting: Boolean,
    val permBilling: Boolean,
    val isActive: Boolean = true,
    val isDemo: Boolean = false
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String,
    val details: String,
    val operatorName: String,
    val operatorRole: String,
    val timestamp: Long,
    val isDemo: Boolean = false
)
