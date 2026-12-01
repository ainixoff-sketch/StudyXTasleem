package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.ui.screens.DashboardScreen
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DashboardRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dashboardScreen_displaysResponsiveGridButtons_andTriggersCallbacks() {
        var openedClasses = false
        var openedClassManager = false
        var openedCalcIndex = -1
        var openedToolIndex = -1
        var openedGameKey: String? = null
        var openedAiTab = -1

        composeTestRule.setContent {
            TasleemTheme {
                DashboardScreen(
                    userName = "Ayan",
                    totalFocusMinutes = 45,
                    restrictedArenaLocked = false,
                    notesState = UiState.Success(emptyList()),
                    tasksState = UiState.Success(emptyList()),
                    flashcardsState = UiState.Success(emptyList()),
                    scoresState = UiState.Success(emptyList()),
                    onOpenStudyClasses = { openedClasses = true },
                    onOpenStudyNotes = {},
                    onOpenClassManager = { openedClassManager = true },
                    onOpenCalculator = { openedCalcIndex = it },
                    onOpenTool = { openedToolIndex = it },
                    onOpenGame = { openedGameKey = it },
                    onOpenVault = {},
                    onOpenAiTutor = { openedAiTab = it }
                )
            }
        }

        composeTestRule.onNodeWithTag("dashboard_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_ai_tutor"))
        composeTestRule.onNodeWithTag("dash_ai_tutor").performClick()
        assertEquals(0, openedAiTab)

        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_classes"))
        composeTestRule.onNodeWithTag("dash_classes").performClick()
        assertEquals(true, openedClasses)

        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_class_manager"))
        composeTestRule.onNodeWithTag("dash_class_manager").performClick()
        assertEquals(true, openedClassManager)

        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_pomodoro"))
        composeTestRule.onNodeWithTag("dash_pomodoro").performClick()
        assertEquals(0, openedToolIndex)

        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_sci_calc"))
        composeTestRule.onNodeWithTag("dash_sci_calc").performClick()
        assertEquals(0, openedCalcIndex)

        composeTestRule.onNodeWithTag("dashboard_grid").performScrollToNode(hasTestTag("dash_game_2048"))
        composeTestRule.onNodeWithTag("dash_game_2048").performClick()
        assertEquals("cyber_2048", openedGameKey)
    }
}
