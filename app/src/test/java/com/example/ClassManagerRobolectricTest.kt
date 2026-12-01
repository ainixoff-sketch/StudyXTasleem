package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.ui.screens.StudyHubScreen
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
class ClassManagerRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun classManager_displaysCourses_filtersByDay_andCreatesNewCourse() {
        var addedCourseName = ""
        var addedProfessor = ""
        var addedRoom = ""
        var addedDays: List<String> = emptyList()

        val sampleCourses = listOf(
            CourseClass(
                id = "c1",
                userId = "u1",
                courseName = "Quantum Mechanics",
                courseCode = "PHY-301",
                professorName = "Dr. Elena Vance",
                roomLocation = "Science Hall 402",
                daysOfWeek = listOf("Mon", "Wed"),
                startTime = "09:00 AM",
                endTime = "10:15 AM",
                colorTag = CourseColorTag.CYAN.name
            ),
            CourseClass(
                id = "c2",
                userId = "u1",
                courseName = "Organic Chemistry",
                courseCode = "CHEM-205",
                professorName = "Prof. Tariq Lin",
                roomLocation = "Lab B2",
                daysOfWeek = listOf("Tue", "Thu"),
                startTime = "01:00 PM",
                endTime = "02:30 PM",
                colorTag = CourseColorTag.GOLD.name
            )
        )

        composeTestRule.setContent {
            TasleemTheme {
                StudyHubScreen(
                    selectedTab = 2,
                    notesState = UiState.Success(emptyList()),
                    classesState = UiState.Success(sampleCourses),
                    onAddNote = { _, _, _, _ -> },
                    onTogglePin = {},
                    onDeleteNote = {},
                    onAddCourseClass = { name, _, prof, room, days, _, _, _ ->
                        addedCourseName = name
                        addedProfessor = prof
                        addedRoom = room
                        addedDays = days
                    },
                    onQuizScore = { _, _ -> },
                    onQuickNavigate = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("course_card_c1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dr. Elena Vance").assertIsDisplayed()
        composeTestRule.onNodeWithText("Science Hall 402").assertIsDisplayed()

        // Filter to Tuesday
        composeTestRule.onNodeWithTag("day_filter_Tue").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("course_card_c2").assertIsDisplayed()

        // Open Add Course dialog via FAB
        composeTestRule.onNodeWithTag("add_course_fab").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("course_name_input").performScrollTo().performTextInput("Discrete Mathematics")
        composeTestRule.onNodeWithTag("professor_name_input").performScrollTo().performTextInput("Prof. A. Roy")
        composeTestRule.onNodeWithTag("room_location_input").performScrollTo().performTextInput("Block C - 108")
        composeTestRule.onNodeWithTag("course_day_chip_Fri").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("save_course_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("Discrete Mathematics", addedCourseName)
        assertEquals("Prof. A. Roy", addedProfessor)
        assertEquals("Block C - 108", addedRoom)
        assertEquals(listOf("Mon", "Wed", "Fri"), addedDays)
    }
}
