package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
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
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun readStringFromContext_returnsStudyXTasleem() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StudyXTasleem", appName)
    }

    @Test
    fun launchMainActivity_displaysLaunchIntro_thenLockScreen_rejectsWrongKey_andUnlocksWithAyangamer95() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.onNodeWithTag("launch_intro_overlay").assertIsDisplayed()

        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.mainClock.advanceTimeBy(2800L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("lock_passkey_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("lock_unlock_button").assertIsDisplayed()

        // Wrong key should show an error and stay locked
        composeTestRule.onNodeWithTag("lock_passkey_input").performTextInput("WrongKey")
        composeTestRule.onNodeWithTag("lock_unlock_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lock_error_text").performScrollTo().assertIsDisplayed()

        // Correct restricted key Ayangamer95 should unlock to AuthScreen
        composeTestRule.onNodeWithTag("lock_passkey_input").performScrollTo().performTextClearance()
        composeTestRule.onNodeWithTag("lock_passkey_input").performTextInput("Ayangamer95")
        composeTestRule.onNodeWithTag("lock_unlock_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
    }
}
