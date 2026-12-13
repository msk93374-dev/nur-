package com.example.core

enum class AppLanguage {
    ENGLISH,
    BENGALI
}

enum class UserRole {
    CUSTOMER,
    EMPLOYEE,
    OWNER
}

enum class ProductCategory(val en: String, val bn: String) {
    ALL("All", "সব"),
    TV("TV", "টিভি"),
    REFRIGERATOR("Refrigerator", "ফ্রিজ"),
    AC("AC", "এসি"),
    WASHING_MACHINE("Washing Machine", "ওয়াশিং মেশিন"),
    FANS("Fans", "ফ্যান"),
    KITCHEN_APPLIANCES("Kitchen Appliances", "কিচেন অ্যাপ্লায়েন্স"),
    ACCESSORIES("Accessories", "অ্যাক্সেসরিজ");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en

    companion object {
        val selectableCategories = entries.filter { it != ALL }
    }
}

enum class OrderStatus(val en: String, val bn: String) {
    PENDING("Pending", "অপেক্ষমান"),
    CONFIRMED("Confirmed", "নিশ্চিত"),
    PACKED("Packed", "প্যাক করা হয়েছে"),
    OUT_FOR_DELIVERY("Out for Delivery", "ডেলিভারির জন্য বেরিয়েছে"),
    DELIVERED("Delivered", "ডেলিভারি সম্পন্ন"),
    CANCELLED("Cancelled", "বাতিল");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class StockMovementType(val en: String, val bn: String) {
    STOCK_IN("Stock In", "স্টক যোগ"),
    STOCK_OUT("Stock Out", "স্টক আউট"),
    DAMAGED("Damaged", "ক্ষতিগ্রস্ত"),
    RETURNED("Returned", "ফেরত");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class KhataTxType(val en: String, val bn: String) {
    CREDIT_SALE("Credit Sale (Baki)", "বাকি বিক্রি"),
    PAYMENT("Payment Received", "টাকা জমা"),
    ADVANCE("Advance Deposit", "অগ্রিম জমা");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class AccountingType(val en: String, val bn: String) {
    SALE("Daily Sale", "দৈনিক বিক্রি"),
    STOCK_PURCHASE("Stock Purchase", "স্টক ক্রয়"),
    OTHER_INCOME("Other Income", "অন্যান্য আয়"),
    EXPENSE("Shop Expense", "দোকানের খরচ");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class ExpenseCategory(val en: String, val bn: String) {
    SHOP_RENT("Shop Rent", "দোকান ভাড়া"),
    ELECTRICITY("Electricity Bill", "বিদ্যুৎ বিল"),
    STAFF_SALARY("Staff Salary", "কর্মচারী বেতন"),
    DELIVERY_TRANSPORT("Delivery/Transport", "ডেলিভারি ও পরিবহন"),
    MAINTENANCE("Maintenance", "রক্ষণাবেক্ষণ"),
    MISCELLANEOUS("Miscellaneous", "বিবিধ খরচ");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class PaymentMode(val en: String, val bn: String) {
    CASH("Cash", "নগদ"),
    UPI_BANK("UPI / Bank", "ইউপিআই / ব্যাংক"),
    CREDIT_EMI("Credit / EMI", "বাকি / ইএমআই");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

enum class AccountingPeriod(val en: String, val bn: String) {
    TODAY("Today", "আজ"),
    THIS_MONTH("This Month", "এই মাস"),
    ALL_TIME("All Time", "সর্বমোট");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.BENGALI) bn else en
}

data class AppStrings(
    val isBn: Boolean
) {
    fun t(en: String, bn: String): String = if (isBn) bn else en

    val storeName get() = t(StoreConstants.STORE_NAME, StoreConstants.STORE_NAME_BN)
    val tagline get() = t(StoreConstants.TAGLINE_EN, StoreConstants.TAGLINE_BN)
    val address get() = t(StoreConstants.ADDRESS_EN, StoreConstants.ADDRESS_BN)
    val freeDeliveryBanner get() = t(StoreConstants.DELIVERY_EN, StoreConstants.DELIVERY_BN)
    val freeDeliveryBadge get() = t("FREE DELIVERY", "ফ্রি ডেলিভারি")
    val demoBadge get() = t("DEMO", "ডেমো")

    // Roles & Portal
    val customerRole get() = t("Customer", "ক্রেতা")
    val employeeRole get() = t("Employee", "কর্মচারী")
    val ownerRole get() = t("Owner", "মালিক")
    val switchPortal get() = t("Switch Portal", "পোর্টাল পরিবর্তন")
    val customerPortal get() = t("Customer Shopping", "ক্রেতা শপিং")
    val staffPortal get() = t("Owner / Employee Portal", "মালিক / কর্মচারী পোর্টাল")

    // Navigation Tabs
    val navShop get() = t("Shop", "শপ")
    val navWishlist get() = t("Saved", "পছন্দ")
    val navOrders get() = t("My Orders", "আমার অর্ডার")
    val navDashboard get() = t("Dashboard", "ড্যাশবোর্ড")
    val navInventory get() = t("Inventory", "ইনভেন্টরি")
    val navShopOrders get() = t("Orders", "অর্ডার সমূহ")
    val navKhata get() = t("Khata", "বাকি খাতা")
    val navEmi get() = t("EMI", "ইএমআই")
    val navAccounting get() = t("Accounts", "হিসাব ও লাভ-ক্ষতি")
    val navStaff get() = t("Staff & Log", "স্টাফ ও লগ")
    val navBilling get() = t("Billing", "বিলিং ও প্রিন্ট")
    val navSettings get() = t("Settings", "সেটিংস ও ব্যাকআপ")

    // Common Actions
    val searchProducts get() = t("Search TV, Fridge, AC, Fan...", "টিভি, ফ্রিজ, এসি, ফ্যান খুঁজুন...")
    val allBrands get() = t("All Brands", "সব ব্র্যান্ড")
    val maxPrice get() = t("Max Price", "সর্বোচ্চ দাম")
    val addToCart get() = t("Add to Cart", "কার্টে যোগ করুন")
    val outOfStock get() = t("Out of Stock", "স্টক শেষ")
    val inStock get() = t("In Stock", "স্টকে আছে")
    val lowStock get() = t("Low Stock", "কম স্টক")
    val warranty get() = t("Warranty", "ওয়ারেন্টি")
    val specifications get() = t("Specifications", "বিবরণ ও ফিচার")
    val cart get() = t("Shopping Cart", "শপিং কার্ট")
    val checkout get() = t("Proceed to Checkout", "চেকআউট করুন")
    val placeOrder get() = t("Place Order (Free Delivery)", "অর্ডার কনফার্ম করুন (ফ্রি ডেলিভারি)")
    val cancelOrder get() = t("Cancel Order", "অর্ডার বাতিল করুন")
    val save get() = t("Save", "সংরক্ষণ করুন")
    val cancel get() = t("Cancel", "বাতিল")
    val close get() = t("Close", "বন্ধ করুন")
    val printReceipt get() = t("Print / PDF", "প্রিন্ট / পিডিএফ")
    val edit get() = t("Edit", "সম্পাদনা")
    val add get() = t("Add", "যোগ করুন")
    val dueOnly get() = t("Due Only", "শুধু বাকি")
    val active get() = t("Active", "সক্রিয়")
    val inactive get() = t("Inactive", "নিষ্ক্রিয়")
    val paid get() = t("Paid", "পরিশোধিত")
    val due get() = t("Due", "বাকি")
    val overdue get() = t("Overdue", "মেয়াদ উত্তীর্ণ")
    val markPaid get() = t("Mark Paid", "পরিশোধিত করুন")
    val noAccess get() = t("Access restricted for your role", "আপনার ভূমিকায় এই অংশটি অনুমোদিত নয়")
}
