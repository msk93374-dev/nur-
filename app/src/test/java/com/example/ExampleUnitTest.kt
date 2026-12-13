package com.example

import com.example.core.AppStrings
import com.example.core.StoreConstants
import com.example.core.formatInr
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun formatInr_usesIndianNumbering() {
        assertEquals("₹0", formatInr(0L))
        assertEquals("₹950", formatInr(950L))
        assertEquals("₹4,250", formatInr(4250L))
        assertEquals("₹34,990", formatInr(34990L))
        assertEquals("₹1,25,000", formatInr(125000L))
        assertEquals("₹12,34,567", formatInr(1234567L))
        assertEquals("-₹4,500", formatInr(-4500L))
    }

    @Test
    fun bilingualStrings_provideEnglishAndBengali() {
        val en = AppStrings(isBn = false)
        val bn = AppStrings(isBn = true)
        assertEquals(StoreConstants.STORE_NAME, en.storeName)
        assertEquals(StoreConstants.STORE_NAME_BN, bn.storeName)
        assertEquals("Best for your Home", en.tagline)
        assertEquals("আপনার ঘরের জন্য সেরা", bn.tagline)
    }
}
