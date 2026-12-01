package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CourseClass
import com.example.data.model.CourseColorTag
import com.example.data.model.CurriculumCatalog
import com.example.data.model.StudyChapter
import com.example.data.model.StudyNote
import com.example.data.model.SubjectModule
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.viewmodel.UiState

@Composable
fun StudyHubScreen(
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    notesState: UiState<List<StudyNote>>,
    classesState: UiState<List<CourseClass>> = UiState.Success(emptyList()),
    onAddNote: (String, String, String, String) -> Unit,
    onTogglePin: (StudyNote) -> Unit,
    onDeleteNote: (String) -> Unit,
    onAddCourseClass: (String, String, String, String, List<String>, String, String, CourseColorTag) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onUpdateCourseClass: (String, String, String, String, String, List<String>, String, String, CourseColorTag) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteCourseClass: (String) -> Unit = {},
    onQuizScore: (String, Long) -> Unit,
    onQuickNavigate: (Int) -> Unit
) {
    var selectedTierIndex by remember { mutableIntStateOf(1) } // Default Class 9-10
    var activeSubject by remember { mutableStateOf<SubjectModule?>(null) }
    var activeChapter by remember { mutableStateOf<StudyChapter?>(null) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showCourseDialog by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<CourseClass?>(null) }

    if (activeChapter != null) {
        BackHandler { activeChapter = null }
        ChapterStudyDetail(
            subjectName = activeSubject?.name ?: "Study",
            chapter = activeChapter!!,
            onBack = { activeChapter = null },
            onQuizFinished = { score ->
                onQuizScore("quiz_${activeChapter!!.id}", score)
            }
        )
        return
    }

    if (activeSubject != null) {
        BackHandler { activeSubject = null }
        SubjectChaptersView(
            classTitle = CurriculumCatalog.classTiers[selectedTierIndex].title,
            subject = activeSubject!!,
            onBack = { activeSubject = null },
            onOpenChapter = { activeChapter = it }
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab.coerceIn(0, 2),
                containerColor = ObsidianBg,
                contentColor = ElectricCyan
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    text = { Text("Academy") },
                    modifier = Modifier.testTag("study_tab_classes")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    text = { Text("Notes") },
                    modifier = Modifier.testTag("study_tab_notes")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { onSelectTab(2) },
                    text = { Text("Class Manager") },
                    modifier = Modifier.testTag("study_tab_class_manager")
                )
            }

            if (selectedTab == 0) {
                val tier = CurriculumCatalog.classTiers[selectedTierIndex]
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(20.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.tasleem_hero_banner_1795965312448),
                                contentDescription = "Tasleem study command center",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(ObsidianBg.copy(alpha = 0.92f), ObsidianBg.copy(alpha = 0.35f))
                                        )
                                    )
                                    .padding(18.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(text = "MULTI-CLASS ACADEMY", color = ElectricCyan)
                                    Text(
                                        text = "Master Every Subject",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "Notes, Formulas & Quizzes across Class 6–12 + Competitive",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Quick Jump Row to Calculators / Tools / Arena
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickLaunchChip("Scientific Calc", ElectricCyan, Modifier.weight(1f)) { onQuickNavigate(2) }
                            QuickLaunchChip("Focus Tools", NeonEmerald, Modifier.weight(1f)) { onQuickNavigate(3) }
                            QuickLaunchChip("Pro Arena", CyberGold, Modifier.weight(1f)) { onQuickNavigate(4) }
                        }
                    }

                    // Class Selector
                    item {
                        Text(
                            text = "Select Class / Track",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CurriculumCatalog.classTiers.indices.toList()) { idx ->
                                val itemTier = CurriculumCatalog.classTiers[idx]
                                FilterChip(
                                    selected = selectedTierIndex == idx,
                                    onClick = { selectedTierIndex = idx },
                                    label = { Text(itemTier.title) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                        selectedLabelColor = ElectricCyan
                                    ),
                                    modifier = Modifier.testTag("class_chip_${itemTier.id}")
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tier.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(tier.subjects, key = { it.id }) { subject ->
                        val accent = Color(subject.accentHex)
                        TasleemGlassCard(
                            accentColor = accent,
                            onClick = { activeSubject = subject },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("subject_card_${subject.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = subject.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = subject.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = "${subject.chapters.size} Ch",
                                    color = accent
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(72.dp)) }
                }
            } else if (selectedTab == 1) {
                CloudNotesSection(
                    notesState = notesState,
                    onTogglePin = onTogglePin,
                    onDeleteNote = onDeleteNote
                )
            } else {
                ClassManagerSection(
                    classesState = classesState,
                    onEditCourse = { course ->
                        editingCourse = course
                        showCourseDialog = true
                    },
                    onDeleteCourse = onDeleteCourseClass
                )
            }
        }

        if (selectedTab == 1) {
            FloatingActionButton(
                onClick = { showAddNoteDialog = true },
                containerColor = ElectricCyan,
                contentColor = Color(0xFF002026),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("add_note_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add study note")
            }
        } else if (selectedTab == 2) {
            FloatingActionButton(
                onClick = {
                    editingCourse = null
                    showCourseDialog = true
                },
                containerColor = ElectricCyan,
                contentColor = Color(0xFF002026),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("add_course_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add course schedule")
            }
        }
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onSave = { cls, sub, title, body ->
                onAddNote(cls, sub, title, body)
                showAddNoteDialog = false
            }
        )
    }

    if (showCourseDialog) {
        val currentEditing = editingCourse
        CourseEditorDialog(
            initialCourse = currentEditing,
            onDismiss = {
                showCourseDialog = false
                editingCourse = null
            },
            onSave = { name, code, prof, room, days, start, end, colorTag ->
                if (currentEditing == null) {
                    onAddCourseClass(name, code, prof, room, days, start, end, colorTag)
                } else {
                    onUpdateCourseClass(currentEditing.id, name, code, prof, room, days, start, end, colorTag)
                }
                showCourseDialog = false
                editingCourse = null
            }
        )
    }
}

@Composable
private fun QuickLaunchChip(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun SubjectChaptersView(
    classTitle: String,
    subject: SubjectModule,
    onBack: () -> Unit,
    onOpenChapter: (StudyChapter) -> Unit
) {
    val accent = Color(subject.accentHex)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("subject_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to subjects")
                }
                Column {
                    Text(subject.name, style = MaterialTheme.typography.headlineSmall)
                    Text("$classTitle • ${subject.chapters.size} Chapters", style = MaterialTheme.typography.bodySmall, color = accent)
                }
            }
        }

        items(subject.chapters, key = { it.id }) { chapter ->
            TasleemGlassCard(
                accentColor = accent,
                onClick = { onOpenChapter(chapter) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chapter_card_${chapter.id}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = accent)
                    Spacer(Modifier.width(10.dp))
                    Text(chapter.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                Text(chapter.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("${chapter.formulas.size} Formulas", ElectricCyan)
                    StatusPill("${chapter.quiz.size} Quiz Qs", NeonEmerald)
                }
            }
        }
    }
}

@Composable
private fun ChapterStudyDetail(
    subjectName: String,
    chapter: StudyChapter,
    onBack: () -> Unit,
    onQuizFinished: (Long) -> Unit
) {
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var quizCompleted by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chapter_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to chapters")
                }
                Column {
                    Text(subjectName, style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                    Text(chapter.title, style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = ElectricCyan) {
                Text("Chapter Overview", style = MaterialTheme.typography.titleMedium, color = ElectricCyan)
                Spacer(Modifier.height(6.dp))
                Text(chapter.summary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                chapter.keyPoints.forEach { point ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("• ", color = NeonEmerald, fontWeight = FontWeight.Bold)
                        Text(point, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = CyberGold) {
                Text("Key Formulas & Equations", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                Spacer(Modifier.height(8.dp))
                chapter.formulas.forEach { formula ->
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = formula,
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        if (chapter.quiz.isNotEmpty()) {
            item {
                TasleemGlassCard(accentColor = NeonEmerald) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = NeonEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text("Quick Mastery Quiz", style = MaterialTheme.typography.titleMedium, color = NeonEmerald)
                    }
                    Spacer(Modifier.height(10.dp))

                    if (quizCompleted) {
                        Text(
                            text = "Quiz Complete! Score: $correctCount / ${chapter.quiz.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                quizIndex = 0
                                selectedOption = null
                                correctCount = 0
                                quizCompleted = false
                            }
                        ) {
                            Text("Retry Quiz")
                        }
                    } else {
                        val q = chapter.quiz[quizIndex]
                        Text(
                            text = "Q${quizIndex + 1}/${chapter.quiz.size}: ${q.prompt}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(8.dp))
                        q.options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val borderColor = when {
                                selectedOption == null -> MaterialTheme.colorScheme.outline
                                isCorrect -> NeonEmerald
                                isSelected -> CrimsonAlert
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Surface(
                                onClick = {
                                    if (selectedOption == null) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) correctCount++
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = ObsidianBg,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    if (selectedOption != null && isCorrect) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = NeonEmerald, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        if (selectedOption != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(q.explanation, style = MaterialTheme.typography.bodySmall, color = ElectricCyan)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (quizIndex < chapter.quiz.lastIndex) {
                                        quizIndex++
                                        selectedOption = null
                                    } else {
                                        quizCompleted = true
                                        onQuizFinished((correctCount * 100L) / chapter.quiz.size)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color(0xFF002116))
                            ) {
                                Text(if (quizIndex < chapter.quiz.lastIndex) "Next Question" else "Finish & Save Score")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudNotesSection(
    notesState: UiState<List<StudyNote>>,
    onTogglePin: (StudyNote) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    when (notesState) {
        UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ElectricCyan)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(notesState.message, color = CrimsonAlert)
        }
        is UiState.Success -> {
            if (notesState.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(48.dp))
                        Text("No Cloud Notes Yet", style = MaterialTheme.typography.titleMedium)
                        Text("Tap + to save class notes, derivations, or summaries.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notesState.data, key = { it.id }) { note ->
                        TasleemGlassCard(accentColor = if (note.pinned) CyberGold else ElectricCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill("${note.className} • ${note.subject}", if (note.pinned) CyberGold else ElectricCyan)
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { onTogglePin(note) }) {
                                    Icon(
                                        Icons.Default.PushPin,
                                        contentDescription = "Pin note",
                                        tint = if (note.pinned) CyberGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete note", tint = CrimsonAlert)
                                }
                            }
                            Text(note.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(note.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var className by remember { mutableStateOf("Class 10") }
    var subject by remember { mutableStateOf("Physics") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCardElevated,
        title = { Text("New Study Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class") }, singleLine = true)
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.testTag("note_title_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Study Content / Summary") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.testTag("note_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && content.isNotBlank()) onSave(className, subject, title, content) },
                modifier = Modifier.testTag("save_note_button")
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
