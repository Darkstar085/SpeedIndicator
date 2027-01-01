package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.ui.theme.NetSpeedIndicatorTheme
import com.sipun.netspeedindicator.ui.util.LocalBottomBarVisible
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun settingsHubDisplaysAllCategoriesAndShowsBottomBar() {
        val bottomBarVisible = mutableStateOf(false)
        composeRule.setContent {
            NetSpeedIndicatorTheme {
                CompositionLocalProvider(LocalBottomBarVisible provides bottomBarVisible) {
                    SettingsScreenContent(uiState = SettingsUiState())
                }
            }
        }

        composeRule.waitForIdle()
        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.getString(R.string.preferences_and_customization)).assertIsDisplayed()
        listOf(R.string.appearance, R.string.display, R.string.system, R.string.about).forEach { titleRes ->
            composeRule.onNodeWithText(ctx.getString(titleRes)).assertIsDisplayed()
        }
        assertTrue(bottomBarVisible.value)
    }

    @Test
    fun openingEachCategoryHidesBottomBarAndBackButtonReturnsToHub() {
        val bottomBarVisible = mutableStateOf(true)
        composeRule.setContent {
            NetSpeedIndicatorTheme {
                CompositionLocalProvider(LocalBottomBarVisible provides bottomBarVisible) {
                    SettingsScreenContent(uiState = SettingsUiState())
                }
            }
        }

        val ctx = composeRule.activity
        val backDesc = ctx.getString(R.string.back)
        val hubSubtitle = ctx.getString(R.string.preferences_and_customization)

        listOf(R.string.appearance, R.string.display, R.string.system, R.string.about).forEach { titleRes ->
            composeRule.onNodeWithText(ctx.getString(titleRes)).performClick()
            composeRule.waitForIdle()

            assertFalse(bottomBarVisible.value)
            composeRule.onNodeWithContentDescription(backDesc).assertIsDisplayed()

            composeRule.onNodeWithContentDescription(backDesc).performClick()
            composeRule.waitForIdle()

            assertTrue(bottomBarVisible.value)
            composeRule.onNodeWithText(hubSubtitle).assertIsDisplayed()
        }
    }

    @Test
    fun systemBackFromSubPageReturnsToSettingsHub() {
        val bottomBarVisible = mutableStateOf(true)
        composeRule.setContent {
            NetSpeedIndicatorTheme {
                CompositionLocalProvider(LocalBottomBarVisible provides bottomBarVisible) {
                    SettingsScreenContent(uiState = SettingsUiState())
                }
            }
        }

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.getString(R.string.appearance)).performClick()
        composeRule.waitForIdle()

        assertFalse(bottomBarVisible.value)
        composeRule.onNodeWithContentDescription(ctx.getString(R.string.back)).assertIsDisplayed()

        composeRule.runOnUiThread {
            ctx.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()

        assertTrue(bottomBarVisible.value)
        composeRule.onNodeWithText(ctx.getString(R.string.preferences_and_customization)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(ctx.getString(R.string.back)).assertDoesNotExist()
    }

    @Test
    fun aboutLicenseRowOpensInAppLicenseSheet() {
        val bottomBarVisible = mutableStateOf(true)
        composeRule.setContent {
            NetSpeedIndicatorTheme {
                CompositionLocalProvider(LocalBottomBarVisible provides bottomBarVisible) {
                    SettingsScreenContent(uiState = SettingsUiState())
                }
            }
        }

        val ctx = composeRule.activity
        composeRule.onNodeWithText(ctx.getString(R.string.about)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(ctx.getString(R.string.about_license_title)).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(ctx.getString(R.string.close)).assertIsDisplayed()
    }
}
