package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appName_matchesNurStore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NUR STORE", appName)
    }

    @Test
    fun launchMainActivity_showsCustomerShopAndSwitchesLanguageAndPortal() {
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("cart_fab").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cart_fab").assertIsDisplayed()
        composeRule.onNodeWithTag("spotlight_cooling").assertIsDisplayed()

        // Switch language to Bengali and verify Bengali label renders
        composeRule.onNodeWithTag("topbar_lang_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("নূর স্টোর").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("নূর স্টোর").onFirst().assertIsDisplayed()

        // Open Role Portal dialog and switch to Owner via Quick Demo
        composeRule.onNodeWithTag("topbar_portal_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("portal_tab_staff").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("owner_demo_quick_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("kpi_accounting").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("kpi_accounting").assertIsDisplayed()
    }
}
