package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.core.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nur_store_prefs")

data class SessionState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val role: UserRole = UserRole.CUSTOMER,
    val activeEmployeeId: Long? = null,
    val customerName: String = "Rahim Sheikh",
    val customerPhone: String = "9832145678",
    val customerAddress: String = "Meherpur, P.O. Popra, Malda, PIN 732141",
    val wishlistIds: Set<Long> = emptySet(),
    val darkMode: Boolean = false,
    val demoInitialized: Boolean = false
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val ROLE = stringPreferencesKey("role")
        val EMPLOYEE_ID = longPreferencesKey("employee_id")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
        val CUSTOMER_ADDRESS = stringPreferencesKey("customer_address")
        val WISHLIST = stringSetPreferencesKey("wishlist_ids")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DEMO_INITIALIZED = booleanPreferencesKey("demo_initialized")
    }

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        val lang = prefs[Keys.LANGUAGE]?.let {
            runCatching { AppLanguage.valueOf(it) }.getOrNull()
        } ?: AppLanguage.ENGLISH
        val role = prefs[Keys.ROLE]?.let {
            runCatching { UserRole.valueOf(it) }.getOrNull()
        } ?: UserRole.CUSTOMER
        val empId = prefs[Keys.EMPLOYEE_ID]?.takeIf { it > 0L }
        val wishlist = prefs[Keys.WISHLIST]?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet()

        SessionState(
            language = lang,
            role = role,
            activeEmployeeId = empId,
            customerName = prefs[Keys.CUSTOMER_NAME] ?: "Rahim Sheikh",
            customerPhone = prefs[Keys.CUSTOMER_PHONE] ?: "9832145678",
            customerAddress = prefs[Keys.CUSTOMER_ADDRESS] ?: "Meherpur, P.O. Popra, Malda, PIN 732141",
            wishlistIds = wishlist,
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            demoInitialized = prefs[Keys.DEMO_INITIALIZED] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setRole(role: UserRole, employeeId: Long? = null) {
        context.dataStore.edit {
            it[Keys.ROLE] = role.name
            if (employeeId != null) {
                it[Keys.EMPLOYEE_ID] = employeeId
            } else {
                it.remove(Keys.EMPLOYEE_ID)
            }
        }
    }

    suspend fun updateCustomerProfile(name: String, phone: String, address: String) {
        context.dataStore.edit {
            it[Keys.CUSTOMER_NAME] = name
            it[Keys.CUSTOMER_PHONE] = phone
            it[Keys.CUSTOMER_ADDRESS] = address
        }
    }

    suspend fun toggleWishlist(productId: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WISHLIST]?.toMutableSet() ?: mutableSetOf()
            val key = productId.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.WISHLIST] = current
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun markDemoInitialized() {
        context.dataStore.edit { it[Keys.DEMO_INITIALIZED] = true }
    }
}
