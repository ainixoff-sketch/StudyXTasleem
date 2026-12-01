package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.viewmodel.UiState
import java.util.Locale

private val WEEK_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun ClassManagerSection(
    classesState: UiState<List<CourseClass>>,
    onEditCourse: (CourseClass) -> Unit,
    onDeleteCourse: (String) -> Unit
) {
    var selectedDayFilter by remember { mutableStateOf("All") }

    when (classesState) {
        UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ElectricCyan)
        }
        is UiState.Error -> Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(classesState.message, color = CrimsonAlert)
        }
        is UiState.Success -> {
            val allCourses = classesState.data
            val filteredCourses = if (selectedDayFilter == "All") {
                allCourses
            } else {
                allCourses.filter { selectedDayFilter in it.daysOfWeek }
            }
            val activeDaysCount = allCourses.flatMap { it.daysOfWeek }.distinct().size
            val distinctProfsCount = allCourses.map { it.professorName.trim() }.filter { it.isNotEmpty() }.distinct().size

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("class_manager_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TasleemGlassCard(accentColor = ElectricCyan) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(text = "FIRESTORE SCHEDULE", color = ElectricCyan)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.class_manager_title),
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "Manage course schedules, professors & classrooms",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScheduleMetricChip("Courses", "${allCourses.size}", ElectricCyan, Modifier.weight(1f))
                            ScheduleMetricChip("Active Days", "$activeDaysCount", NeonEmerald, Modifier.weight(1f))
                            ScheduleMetricChip("Professors", "$distinctProfsCount", CyberGold, Modifier.weight(1f))
                        }
                    }
                }

                item {
                    val dayOptions = listOf("All") + WEEK_DAYS
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dayOptions) { day ->
                            val count = if (day == "All") {
                                allCourses.size
                            } else {
                                allCourses.count { day in it.daysOfWeek }
                            }
                            FilterChip(
                                selected = selectedDayFilter == day,
                                onClick = { selectedDayFilter = day },
                                label = {
                                    Text(if (count > 0 && day != "All") "$day ($count)" else day)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = ElectricCyan
                                ),
                                modifier = Modifier.testTag("day_filter_$day")
                            )
                        }
                    }
                }

                if (filteredCourses.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(46.dp)
                                )
                                Text(
                                    text = if (selectedDayFilter == "All") {
                                        stringResource(R.string.class_manager_empty_title)
                                    } else {
                                        "No Classes on $selectedDayFilter"
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(R.string.class_manager_empty_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredCourses, key = { it.id }) { course ->
                        CourseScheduleCard(
                            course = course,
                            onEdit = { onEditCourse(course) },
                            onDelete = { onDeleteCourse(course.id) }
                        )
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun ScheduleMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBg.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseScheduleCard(
    course: CourseClass,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(course.colorTagEnum().hex)

    TasleemGlassCard(
        accentColor = accent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("course_card_${course.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                if (course.courseCode.isNotBlank()) {
                    StatusPill(text = course.courseCode, color = accent)
                }
                Text(
                    text = "${course.startTime} – ${course.endTime}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoFontFamily,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_course_${course.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit ${course.courseName}",
                        tint = ElectricCyan
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_course_${course.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete ${course.courseName}",
                        tint = CrimsonAlert
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = course.courseName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = NeonEmerald,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = course.professorName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = CyberGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = course.roomLocation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                course.daysOfWeek.forEach { day ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CourseEditorDialog(
    initialCourse: CourseClass? = null,
    onDismiss: () -> Unit,
    onSave: (
        courseName: String,
        courseCode: String,
        professorName: String,
        roomLocation: String,
        daysOfWeek: List<String>,
        startTime: String,
        endTime: String,
        colorTag: CourseColorTag
    ) -> Unit
) {
    var courseName by remember(initialCourse) { mutableStateOf(initialCourse?.courseName ?: "") }
    var courseCode by remember(initialCourse) { mutableStateOf(initialCourse?.courseCode ?: "") }
    var professorName by remember(initialCourse) { mutableStateOf(initialCourse?.professorName ?: "") }
    var roomLocation by remember(initialCourse) { mutableStateOf(initialCourse?.roomLocation ?: "") }
    var startTime by remember(initialCourse) { mutableStateOf(initialCourse?.startTime ?: "09:00 AM") }
    var endTime by remember(initialCourse) { mutableStateOf(initialCourse?.endTime ?: "10:15 AM") }
    var colorTag by remember(initialCourse) {
        mutableStateOf(initialCourse?.colorTagEnum() ?: CourseColorTag.CYAN)
    }
    val selectedDays = remember(initialCourse) {
        mutableStateListOf<String>().apply {
            addAll(initialCourse?.daysOfWeek?.ifEmpty { listOf("Mon", "Wed") } ?: listOf("Mon", "Wed"))
        }
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var pickingStartTime by remember { mutableStateOf(false) }
    var pickingEndTime by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = {
            Text(if (initialCourse == null) "Add Course Schedule" else "Edit Course Schedule")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = courseName,
                    onValueChange = {
                        courseName = it
                        validationError = null
                    },
                    label = { Text("Course Name *") },
                    placeholder = { Text("e.g., Data Structures & Algorithms") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_name_input")
                )
                OutlinedTextField(
                    value = courseCode,
                    onValueChange = { courseCode = it },
                    label = { Text("Course Code (Optional)") },
                    placeholder = { Text("e.g., CS-204") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_code_input")
                )
                OutlinedTextField(
                    value = professorName,
                    onValueChange = {
                        professorName = it
                        validationError = null
                    },
                    label = { Text("Professor Name *") },
                    placeholder = { Text("e.g., Prof. Dr. Nadia Khan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("professor_name_input")
                )
                OutlinedTextField(
                    value = roomLocation,
                    onValueChange = {
                        roomLocation = it
                        validationError = null
                    },
                    label = { Text("Room Location *") },
                    placeholder = { Text("e.g., Engineering Block • Room 305") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_location_input")
                )

                Text(
                    text = "Class Days *",
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricCyan
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WEEK_DAYS.forEach { day ->
                        val active = day in selectedDays
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) {
                                    if (selectedDays.size > 1) selectedDays.remove(day)
                                } else {
                                    selectedDays.add(day)
                                }
                                validationError = null
                            },
                            label = { Text(day) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.22f),
                                selectedLabelColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("course_day_chip_$day")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = {
                            startTime = it
                            validationError = null
                        },
                        label = { Text("Start Time") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { pickingStartTime = true }) {
                                Icon(Icons.Default.AccessTime, contentDescription = "Pick start time", tint = ElectricCyan)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_time_input")
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = {
                            endTime = it
                            validationError = null
                        },
                        label = { Text("End Time") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { pickingEndTime = true }) {
                                Icon(Icons.Default.AccessTime, contentDescription = "Pick end time", tint = CyberGold)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("end_time_input")
                    )
                }

                Text(
                    text = "Card Accent Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CourseColorTag.entries.forEach { tag ->
                        val tagColor = Color(tag.hex)
                        val isSelected = colorTag == tag
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) tagColor.copy(alpha = 0.22f) else ObsidianBg,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) tagColor else ObsidianBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { colorTag = tag }
                                .testTag("course_color_${tag.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = tag.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tagColor,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        color = CrimsonAlert,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("course_validation_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val orderedDays = WEEK_DAYS.filter { it in selectedDays }
                    when {
                        courseName.isBlank() || professorName.isBlank() || roomLocation.isBlank() -> {
                            validationError = "Please enter course name, professor name, and room location."
                        }
                        orderedDays.isEmpty() -> {
                            validationError = "Select at least one scheduled day."
                        }
                        startTime.isBlank() || endTime.isBlank() -> {
                            validationError = "Please enter start and end times."
                        }
                        else -> {
                            onSave(
                                courseName,
                                courseCode,
                                professorName,
                                roomLocation,
                                orderedDays,
                                startTime,
                                endTime,
                                colorTag
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = Color(0xFF002026)
                ),
                modifier = Modifier.testTag("save_course_button")
            ) {
                Text(if (initialCourse == null) "Save Course" else "Update Course")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (pickingStartTime) {
        CourseTimePickerDialog(
            title = "Select Start Time",
            initialHour = 9,
            initialMinute = 0,
            onDismiss = { pickingStartTime = false },
            onConfirm = { formatted ->
                startTime = formatted
                pickingStartTime = false
            }
        )
    }

    if (pickingEndTime) {
        CourseTimePickerDialog(
            title = "Select End Time",
            initialHour = 10,
            initialMinute = 15,
            onDismiss = { pickingEndTime = false },
            onConfirm = { formatted ->
                endTime = formatted
                pickingEndTime = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseTimePickerDialog(
    title: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text(title) },
        text = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amPm = if (state.hour >= 12) "PM" else "AM"
                    val hour12 = when (val h = state.hour % 12) {
                        0 -> 12
                        else -> h
                    }
                    onConfirm(String.format(Locale.US, "%02d:%02d %s", hour12, state.minute, amPm))
                }
            ) {
                Text("Set Time")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
