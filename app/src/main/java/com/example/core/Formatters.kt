package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object StoreConstants {
    const val STORE_NAME = "NUR STORE"
    const val STORE_NAME_BN = "নূর স্টোর"
    const val TAGLINE_EN = "Best for your Home"
    const val TAGLINE_BN = "আপনার ঘরের জন্য সেরা"
    const val ADDRESS_EN = "Meherpur, P.O. Popra, Malda, West Bengal, India, PIN 732141"
    const val ADDRESS_BN = "মেহেরপুর, পোঃ পোপরা, মালদা, পশ্চিমবঙ্গ, ভারত, পিন ৭৩২১৪১"
    const val DELIVERY_EN = "100% FREE Home Delivery on All Orders"
    const val DELIVERY_BN = "সকল অর্ডারে ১০০% ফ্রি হোম ডেলিভারি"
    const val PHONE_DISPLAY = "+91 98320 73214"
    const val OWNER_DEFAULT_PIN = "1234"
}

/**
 * Formats an integer/long Rupee amount using the Indian numbering system:
 * e.g., 125000 -> "₹1,25,000", -4500 -> "-₹4,500".
 */
fun formatInr(amount: Long): String {
    val isNegative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val formatted = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val rest = digits.dropLast(3)
        val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
        "$groupedRest,$lastThree"
    }
    return if (isNegative) "-₹$formatted" else "₹$formatted"
}

fun formatInr(amount: Double): String = formatInr(kotlin.math.round(amount).toLong())

fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
    return sdf.format(Date(millis))
}

fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
    return sdf.format(Date(millis))
}

fun startOfTodayMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun startOfMonthMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}
