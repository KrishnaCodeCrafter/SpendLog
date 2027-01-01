package com.example.spendlog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

@RunWith(AndroidJUnit4::class)
class ShellNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun openEntryAndReturnWithoutWriting() {
        compose.onNodeWithText("Add transaction").performClick()
        compose.onNodeWithText("Save transaction").assertIsNotEnabled()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.onNodeWithText("Recent activity").assertIsDisplayed()
    }

    @Test fun openAnalyticsAndSwitchPeriod() {
        compose.onNodeWithText("Analytics").performClick()
        compose.onNodeWithText("Week").performClick()
        compose.onNodeWithText("Week overview").assertIsDisplayed()
        compose.onNodeWithText("Average daily expense").assertIsDisplayed()
    }

    @Test fun navigateToAccountsAndSettings() {
        compose.onNodeWithText("View accounts").performClick()
        compose.onNodeWithText("No accounts yet").assertIsDisplayed()
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("AMOLED dark").assertIsDisplayed()
    }

    @Test fun appearanceSurvivesActivityRecreation() {
        val preferences = compose.activity.appearance
        val initial = runBlocking { preferences.darkMode.first() }
        try {
            compose.onNodeWithText("Settings").performClick()
            val expected = if (initial) "Light mode" else "Midnight Ledger"
            compose.onNode(isToggleable()).performClick()
            compose.waitUntil(5_000) { compose.onAllNodesWithText(expected).fetchSemanticsNodes().size == 1 }
            compose.activityRule.scenario.recreate()
            compose.onNodeWithText(expected).assertIsDisplayed()
            org.junit.Assert.assertEquals(!initial, runBlocking { preferences.darkMode.first() })
        } finally {
            runBlocking { preferences.setDarkMode(initial) }
        }
    }
}
