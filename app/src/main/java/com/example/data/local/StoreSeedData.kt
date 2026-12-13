package com.example.data.local

import com.example.core.AccountingType
import com.example.core.ExpenseCategory
import com.example.core.KhataTxType
import com.example.core.OrderStatus
import com.example.core.PaymentMode
import com.example.core.ProductCategory
import com.example.core.StockMovementType
import java.util.Calendar

object StoreSeedData {

    fun demoProducts(): List<ProductEntity> = listOf(
        ProductEntity(
            nameEn = "Samsung Crystal 4K Smart TV 43\"",
            nameBn = "স্যামসাং ক্রিস্টাল ৪কে স্মার্ট টিভি ৪৩\"",
            brand = "Samsung",
            category = ProductCategory.TV.name,
            sellingPrice = 34990,
            mrp = 44900,
            stockQty = 7,
            lowStockThreshold = 3,
            warrantyInfo = "2 Years Comprehensive (1+1 Year Panel)",
            serialNotes = "Batch ML-TV24-43A",
            specs = "4K UHD HDR10+, PurColor, Tizen OS, 20W Dolby Digital Plus, 3x HDMI, Wi-Fi",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Sony Bravia 55\" Google TV",
            nameBn = "সনি ব্রাভিয়া ৫৫\" গুগল টিভি",
            brand = "Sony",
            category = ProductCategory.TV.name,
            sellingPrice = 58900,
            mrp = 74900,
            stockQty = 2,
            lowStockThreshold = 3,
            warrantyInfo = "2 Years Sony India Warranty",
            serialNotes = "KD-55X74L",
            specs = "4K X1 Processor, Live Color, Google TV, Voice Remote, 20W Open Baffle Speaker",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "LG 260L Frost Free Double Door Fridge",
            nameBn = "এলজি ২৬০ লিটার ডাবল ডোর ফ্রিজ",
            brand = "LG",
            category = ProductCategory.REFRIGERATOR.name,
            sellingPrice = 26490,
            mrp = 33990,
            stockQty = 5,
            lowStockThreshold = 2,
            warrantyInfo = "1 Year Product + 10 Years Compressor",
            serialNotes = "GL-S292RDSX",
            specs = "Smart Inverter Compressor, Convertible, Multi Air Flow, Stabilizer Free 100V-310V",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Whirlpool 192L 4-Star Direct Cool Fridge",
            nameBn = "হোয়্যার্লপুল ১৯২ লিটার সিঙ্গেল ডোর ফ্রিজ",
            brand = "Whirlpool",
            category = ProductCategory.REFRIGERATOR.name,
            sellingPrice = 16290,
            mrp = 20400,
            stockQty = 9,
            lowStockThreshold = 3,
            warrantyInfo = "1 Year Comprehensive + 10 Years Compressor",
            serialNotes = "215 IMPRO ROY",
            specs = "Intellisense Inverter, Honey Comb Moisture Lock, Toughened Glass Shelves",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Voltas 1.5 Ton 5-Star Inverter Split AC",
            nameBn = "ভোল্টাস ১.৫ টন ৫-স্টার ইনভার্টার এসি",
            brand = "Voltas",
            category = ProductCategory.AC.name,
            sellingPrice = 39500,
            mrp = 52990,
            stockQty = 2,
            lowStockThreshold = 4,
            warrantyInfo = "1 Year Unit + 10 Years Compressor",
            serialNotes = "185V Vectra Elite",
            specs = "4-in-1 Adjustable Mode, 100% Copper Condenser, Anti-Dust Filter, High Ambient 52°C",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Daikin 1.5 Ton 3-Star Copper Split AC",
            nameBn = "ডাইকিন ১.৫ টন ৩-স্টার কপার এসি",
            brand = "Daikin",
            category = ProductCategory.AC.name,
            sellingPrice = 37400,
            mrp = 47200,
            stockQty = 4,
            lowStockThreshold = 2,
            warrantyInfo = "1 Year Unit + 5 Years PCB + 10 Years Compressor",
            serialNotes = "MTKL50U",
            specs = "Dew Clean Technology, PM 2.5 Filter, Triple Display, Coanda Airflow",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "LG 7kg 5-Star Front Load Washing Machine",
            nameBn = "এলজি ৭ কেজি ফ্রন্ট লোড ওয়াশিং মেশিন",
            brand = "LG",
            category = ProductCategory.WASHING_MACHINE.name,
            sellingPrice = 31990,
            mrp = 39990,
            stockQty = 4,
            lowStockThreshold = 2,
            warrantyInfo = "2 Years Comprehensive + 10 Years Motor",
            serialNotes = "FHM1207SDM",
            specs = "6 Motion Direct Drive, Hygiene Steam, In-built Heater, Smart Diagnosis",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Samsung 6.5kg Top Load Automatic Washer",
            nameBn = "স্যামসাং ৬.৫ কেজি টপ লোড ওয়াশিং মেশিন",
            brand = "Samsung",
            category = ProductCategory.WASHING_MACHINE.name,
            sellingPrice = 16990,
            mrp = 21500,
            stockQty = 6,
            lowStockThreshold = 2,
            warrantyInfo = "2 Years Comprehensive + 20 Years Digital Inverter Motor",
            serialNotes = "WA65A4002VS",
            specs = "Diamond Drum, Center Jet Pulsator, Monsoon Mode, Eco Tub Clean",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Havells Stealth Air BLDC Ceiling Fan 1200mm",
            nameBn = "হ্যাভেলস স্টিলথ এয়ার বিএলডিসি সিলিং ফ্যান",
            brand = "Havells",
            category = ProductCategory.FANS.name,
            sellingPrice = 4250,
            mrp = 5690,
            stockQty = 14,
            lowStockThreshold = 5,
            warrantyInfo = "3 Years Onsite Warranty",
            serialNotes = "BLDC-32W-BRN",
            specs = "32W Energy Saving BLDC Motor, RF Remote, Low Noise, High Air Delivery 230 CMM",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Crompton Aura Prime High Speed Fan",
            nameBn = "ক্রম্পটন অরা প্রাইম হাই স্পিড ফ্যান",
            brand = "Crompton",
            category = ProductCategory.FANS.name,
            sellingPrice = 2490,
            mrp = 3350,
            stockQty = 3,
            lowStockThreshold = 5,
            warrantyInfo = "2 Years Brand Warranty",
            serialNotes = "HS-400RPM",
            specs = "380 RPM High Speed, Anti-Dust Coating, 100% Copper Winding",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Bajaj GX-8 750W Mixer Grinder (3 Jars)",
            nameBn = "বাজাজ জিএক্স-৮ ৭৫০ ওয়াট মিক্সার গ্রাইন্ডার",
            brand = "Bajaj",
            category = ProductCategory.KITCHEN_APPLIANCES.name,
            sellingPrice = 3450,
            mrp = 4850,
            stockQty = 11,
            lowStockThreshold = 4,
            warrantyInfo = "2 Years Product + 5 Years Motor",
            serialNotes = "750W-TITAN",
            specs = "750W Titan Motor, 3 Stainless Steel Jars, Nutri-Pro Feature, Overload Protector",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "Prestige PIC 20 1600W Induction Cooktop",
            nameBn = "প্রেস্টিজ ১৬০০ ওয়াট ইন্ডাকশন কুকটপ",
            brand = "Prestige",
            category = ProductCategory.KITCHEN_APPLIANCES.name,
            sellingPrice = 2390,
            mrp = 3295,
            stockQty = 8,
            lowStockThreshold = 3,
            warrantyInfo = "1 Year Prestige Warranty",
            serialNotes = "PIC-20-IND",
            specs = "1600W Power, Indian Menu Options, Automatic Voltage Regulator, Feather Touch",
            isActive = true,
            isDemo = true
        ),
        ProductEntity(
            nameEn = "V-Guard VG 400 Voltage Stabilizer for AC",
            nameBn = "ভি-গার্ড এসি ভোল্টেজ স্টেবিলাইজার",
            brand = "V-Guard",
            category = ProductCategory.ACCESSORIES.name,
            sellingPrice = 2890,
            mrp = 3850,
            stockQty = 10,
            lowStockThreshold = 3,
            warrantyInfo = "3 Years Warranty",
            serialNotes = "VG400-1.5T",
            specs = "Working Range 170V-270V, Digital Display, High/Low Voltage Cut-off, Up to 1.5 Ton AC",
            isActive = true,
            isDemo = true
        )
    )

    suspend fun seedAll(dao: StoreDao) {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 86_400_000L

        val products = demoProducts()
        val productIds = products.map { dao.insertProduct(it) }

        // Stock movements
        dao.insertStockMovements(
            listOf(
                StockMovementEntity(
                    productId = productIds[0],
                    productName = products[0].nameEn,
                    type = StockMovementType.STOCK_IN.name,
                    quantity = 10,
                    note = "Wholesale arrival from Kolkata distributor",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 5 * day,
                    isDemo = true
                ),
                StockMovementEntity(
                    productId = productIds[4],
                    productName = products[4].nameEn,
                    type = StockMovementType.STOCK_OUT.name,
                    quantity = 2,
                    note = "Counter sale & installation at Popra",
                    operatorName = "Imran Hossain",
                    timestamp = now - 2 * day,
                    isDemo = true
                )
            )
        )

        // Orders
        val order1Items = OrderItemsCodec.encode(
            listOf(OrderItemLine(productIds[0], products[0].nameEn, products[0].nameBn, 1, 34990))
        )
        val order2Items = OrderItemsCodec.encode(
            listOf(
                OrderItemLine(productIds[8], products[8].nameEn, products[8].nameBn, 2, 4250),
                OrderItemLine(productIds[10], products[10].nameEn, products[10].nameBn, 1, 3450)
            )
        )
        val order3Items = OrderItemsCodec.encode(
            listOf(OrderItemLine(productIds[2], products[2].nameEn, products[2].nameBn, 1, 26490))
        )

        dao.insertOrders(
            listOf(
                OrderEntity(
                    orderCode = "NUR-2026-101",
                    customerName = "Rahim Sheikh",
                    customerPhone = "9832145678",
                    deliveryAddress = "Meherpur Bazar, P.O. Popra, Malda 732141",
                    itemsJson = order1Items,
                    subtotal = 34990,
                    deliveryFee = 0,
                    totalAmount = 34990,
                    paymentMethod = "UPI",
                    status = OrderStatus.OUT_FOR_DELIVERY.name,
                    createdAt = now - 6 * hour,
                    updatedAt = now - 2 * hour,
                    isDemo = true
                ),
                OrderEntity(
                    orderCode = "NUR-2026-102",
                    customerName = "Ananya Sarkar",
                    customerPhone = "9733456120",
                    deliveryAddress = "Popra School Para, Malda 732141",
                    itemsJson = order2Items,
                    subtotal = 11950,
                    deliveryFee = 0,
                    totalAmount = 11950,
                    paymentMethod = "COD",
                    status = OrderStatus.PENDING.name,
                    createdAt = now - 1 * hour,
                    updatedAt = now - 1 * hour,
                    isDemo = true
                ),
                OrderEntity(
                    orderCode = "NUR-2026-100",
                    customerName = "Subhash Mondal",
                    customerPhone = "9434120987",
                    deliveryAddress = "English Bazar Road, Malda 732101",
                    itemsJson = order3Items,
                    subtotal = 26490,
                    deliveryFee = 0,
                    totalAmount = 26490,
                    paymentMethod = "COD",
                    status = OrderStatus.DELIVERED.name,
                    createdAt = now - 3 * day,
                    updatedAt = now - 2 * day,
                    isDemo = true
                )
            )
        )

        // Khata Customers & Transactions
        val khata1Id = dao.insertKhataCustomer(
            KhataCustomerEntity(
                name = "Abdul Karim",
                phone = "9832098765",
                address = "Popra Uttarpara, Malda",
                creditLimit = 35000,
                currentBalance = 14500,
                updatedAt = now - 1 * day,
                isDemo = true
            )
        )
        val khata2Id = dao.insertKhataCustomer(
            KhataCustomerEntity(
                name = "Mithun Das",
                phone = "9734512345",
                address = "Meherpur Mor, Malda",
                creditLimit = 25000,
                currentBalance = 6800,
                updatedAt = now - 4 * day,
                isDemo = true
            )
        )
        val khata3Id = dao.insertKhataCustomer(
            KhataCustomerEntity(
                name = "Farida Begum",
                phone = "9641234567",
                address = "Jadugram, P.O. Popra, Malda",
                creditLimit = 20000,
                currentBalance = 0,
                updatedAt = now - 6 * day,
                isDemo = true
            )
        )

        dao.insertKhataTransactions(
            listOf(
                KhataTransactionEntity(
                    customerId = khata1Id,
                    customerName = "Abdul Karim",
                    type = KhataTxType.CREDIT_SALE.name,
                    amount = 22000,
                    balanceBefore = 0,
                    balanceAfter = 22000,
                    paymentMode = PaymentMode.CREDIT_EMI.name,
                    note = "Whirlpool Fridge + Stabilizer on Baki",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 10 * day,
                    isDemo = true
                ),
                KhataTransactionEntity(
                    customerId = khata1Id,
                    customerName = "Abdul Karim",
                    type = KhataTxType.PAYMENT.name,
                    amount = 7500,
                    balanceBefore = 22000,
                    balanceAfter = 14500,
                    paymentMode = PaymentMode.UPI_BANK.name,
                    note = "Part payment via PhonePe",
                    operatorName = "Imran Hossain",
                    timestamp = now - 1 * day,
                    isDemo = true
                ),
                KhataTransactionEntity(
                    customerId = khata2Id,
                    customerName = "Mithun Das",
                    type = KhataTxType.CREDIT_SALE.name,
                    amount = 6800,
                    balanceBefore = 0,
                    balanceAfter = 6800,
                    paymentMode = PaymentMode.CREDIT_EMI.name,
                    note = "2x Ceiling Fans + Mixer Grinder",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 4 * day,
                    isDemo = true
                ),
                KhataTransactionEntity(
                    customerId = khata3Id,
                    customerName = "Farida Begum",
                    type = KhataTxType.ADVANCE.name,
                    amount = 0,
                    balanceBefore = 0,
                    balanceAfter = 0,
                    paymentMode = PaymentMode.CASH.name,
                    note = "Account settled in full",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 6 * day,
                    isDemo = true
                )
            )
        )

        // Accounting Entries
        dao.insertAccountingEntries(
            listOf(
                AccountingEntryEntity(
                    entryType = AccountingType.SALE.name,
                    category = "Counter & Online Sales",
                    amount = 34990,
                    paymentMode = PaymentMode.UPI_BANK.name,
                    note = "Samsung 43\" 4K Smart TV (Order NUR-2026-101)",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 3 * hour,
                    isDemo = true
                ),
                AccountingEntryEntity(
                    entryType = AccountingType.SALE.name,
                    category = "Counter & Online Sales",
                    amount = 26490,
                    paymentMode = PaymentMode.CASH.name,
                    note = "LG 260L Double Door Fridge",
                    operatorName = "Imran Hossain",
                    timestamp = now - 2 * day,
                    isDemo = true
                ),
                AccountingEntryEntity(
                    entryType = AccountingType.STOCK_PURCHASE.name,
                    category = "Wholesale Inventory",
                    amount = 24000,
                    paymentMode = PaymentMode.UPI_BANK.name,
                    note = "Ceiling Fans & Kitchen Appliances restock",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 4 * day,
                    isDemo = true
                ),
                AccountingEntryEntity(
                    entryType = AccountingType.EXPENSE.name,
                    category = ExpenseCategory.SHOP_RENT.name,
                    amount = 8500,
                    paymentMode = PaymentMode.CASH.name,
                    note = "Meherpur Showroom Monthly Rent",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 5 * day,
                    isDemo = true
                ),
                AccountingEntryEntity(
                    entryType = AccountingType.EXPENSE.name,
                    category = ExpenseCategory.ELECTRICITY.name,
                    amount = 2350,
                    paymentMode = PaymentMode.UPI_BANK.name,
                    note = "WBSEDCL Showroom Power Bill",
                    operatorName = "Nur Alam (Owner)",
                    timestamp = now - 2 * hour,
                    isDemo = true
                ),
                AccountingEntryEntity(
                    entryType = AccountingType.OTHER_INCOME.name,
                    category = "AC Installation Service",
                    amount = 1800,
                    paymentMode = PaymentMode.CASH.name,
                    note = "Split AC copper piping & setup fee",
                    operatorName = "Suman Roy",
                    timestamp = now - 1 * hour,
                    isDemo = true
                )
            )
        )

        // EMI Plan + Installments (including 1 paid, 1 overdue, 4 upcoming)
        val cal = Calendar.getInstance().apply {
            add(Calendar.MONTH, -2)
        }
        val startMillis = cal.timeInMillis
        val emiPlanId = dao.insertEmiPlan(
            EmiPlanEntity(
                customerName = "Tariqul Islam",
                customerPhone = "9832450911",
                productName = "Voltas 1.5 Ton 5-Star Inverter Split AC",
                totalPrice = 39500,
                downPayment = 9500,
                principalAmount = 30000,
                months = 6,
                monthlyInstallment = 5000,
                startDateMillis = startMillis,
                createdAt = startMillis,
                isDemo = true
            )
        )
        val installments = (1..6).map { num ->
            val dueCal = Calendar.getInstance().apply {
                timeInMillis = startMillis
                add(Calendar.MONTH, num - 1)
            }
            val isPaid = num == 1
            EmiInstallmentEntity(
                planId = emiPlanId,
                installmentNumber = num,
                dueDateMillis = dueCal.timeInMillis,
                amount = 5000,
                isPaid = isPaid,
                paidAtMillis = if (isPaid) dueCal.timeInMillis else null,
                paymentMode = if (isPaid) PaymentMode.UPI_BANK.name else null,
                isDemo = true
            )
        }
        dao.insertEmiInstallments(installments)

        // Employees
        dao.insertEmployees(
            listOf(
                EmployeeEntity(
                    name = "Imran Hossain",
                    phone = "9832112233",
                    roleTitle = "Store Manager",
                    pinCode = "2222",
                    permInventory = true,
                    permOrders = true,
                    permKhata = true,
                    permEmi = true,
                    permAccounting = false,
                    permBilling = true,
                    isActive = true,
                    isDemo = true
                ),
                EmployeeEntity(
                    name = "Suman Roy",
                    phone = "9733445566",
                    roleTitle = "Sales & Delivery Executive",
                    pinCode = "3333",
                    permInventory = false,
                    permOrders = true,
                    permKhata = false,
                    permEmi = false,
                    permAccounting = false,
                    permBilling = true,
                    isActive = true,
                    isDemo = true
                )
            )
        )

        // Audit Logs
        dao.insertAuditLogs(
            listOf(
                AuditLogEntity(
                    action = "ORDER_DISPATCHED",
                    details = "Order NUR-2026-101 marked Out for Delivery to Meherpur Bazar (Free Delivery)",
                    operatorName = "Imran Hossain",
                    operatorRole = "Employee",
                    timestamp = now - 2 * hour,
                    isDemo = true
                ),
                AuditLogEntity(
                    action = "KHATA_PAYMENT",
                    details = "Recorded ₹7,500 UPI payment from Abdul Karim (Remaining: ₹14,500)",
                    operatorName = "Imran Hossain",
                    operatorRole = "Employee",
                    timestamp = now - 1 * day,
                    isDemo = true
                ),
                AuditLogEntity(
                    action = "STOCK_IN",
                    details = "Added 10 units of Samsung Crystal 4K Smart TV 43\"",
                    operatorName = "Nur Alam",
                    operatorRole = "Owner",
                    timestamp = now - 5 * day,
                    isDemo = true
                )
            )
        )
    }
}
