package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChemicalElement
import com.example.data.model.Flashcard
import com.example.data.model.ReferenceCatalog
import com.example.data.model.StudyTask
import com.example.data.model.TaskPriority
import com.example.ui.components.StatusPill
import com.example.ui.components.TasleemGlassCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay

@Composable
fun ToolsScreen(
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    tasksState: UiState<List<StudyTask>>,
    flashcardsState: UiState<List<Flashcard>>,
    totalFocusMinutes: Int,
    onAddFocusMinutes: (Int) -> Unit,
    onAddTask: (String, String, TaskPriority) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddFlashcard: (String, String, String) -> Unit,
    onToggleFlashcardMastered: (Flashcard) -> Unit,
    onDeleteFlashcard: (String) -> Unit
) {
    val tabs = listOf("Pomodoro", "Planner", "Flashcards", "Periodic Table", "Formulas")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBg,
            contentColor = ElectricCyan,
            edgePadding = 16.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { onSelectTab(idx) },
                    text = { Text(title) },
                    modifier = Modifier.testTag("tools_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> PomodoroPane(totalFocusMinutes, onAddFocusMinutes)
            1 -> PlannerPane(tasksState, onAddTask, onToggleTask, onDeleteTask)
            2 -> FlashcardsPane(flashcardsState, onAddFlashcard, onToggleFlashcardMastered, onDeleteFlashcard)
            3 -> PeriodicTablePane()
            4 -> FormulaVaultPane()
        }
    }
}

@Composable
private fun PomodoroPane(
    totalFocusMinutes: Int,
    onSessionComplete: (Int) -> Unit
) {
    var presetMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
            if (remainingSeconds == 0) {
                running = false
                onSessionComplete(presetMinutes)
            }
        }
    }

    val totalSec = (presetMinutes * 60).coerceAtLeast(1)
    val progress = remainingSeconds.toFloat() / totalSec.toFloat()
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(25 to "Focus 25m", 5 to "Break 5m", 45 to "Deep 45m").forEach { (m, label) ->
                    FilterChip(
                        selected = presetMinutes == m,
                        onClick = {
                            running = false
                            presetMinutes = m
                            remainingSeconds = m * 60
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        item {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(230.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    drawArc(
                        color = ObsidianBorder,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (running) NeonEmerald else ElectricCyan,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        fontFamily = MonoFontFamily,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (running) "DEEP FOCUS ACTIVE" else "READY TO STUDY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (running) NeonEmerald else ElectricCyan
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { running = !running },
                    modifier = Modifier.height(52.dp).testTag("pomodoro_toggle_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (running) CyberGold else ElectricCyan,
                        contentColor = Color(0xFF002026)
                    )
                ) {
                    Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (running) "Pause" else "Start Focus")
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        remainingSeconds = presetMinutes * 60
                    },
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Reset")
                }
            }
        }

        item {
            TasleemGlassCard(accentColor = NeonEmerald, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Total Focus Logged", style = MaterialTheme.typography.titleMedium)
                    StatusPill("$totalFocusMinutes min", NeonEmerald)
                }
            }
        }
    }
}

@Composable
private fun PlannerPane(
    tasksState: UiState<List<StudyTask>>,
    onAddTask: (String, String, TaskPriority) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        when (tasksState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ElectricCyan)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(tasksState.message, color = CrimsonAlert)
            }
            is UiState.Success -> {
                if (tasksState.data.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No study tasks yet. Tap + to plan your next study session.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tasksState.data, key = { it.id }) { task ->
                            val priority = task.priorityEnum()
                            val pColor = when (priority) {
                                TaskPriority.HIGH -> CrimsonAlert
                                TaskPriority.MEDIUM -> CyberGold
                                TaskPriority.LOW -> NeonEmerald
                            }
                            TasleemGlassCard(accentColor = pColor) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = task.completed,
                                        onCheckedChange = { onToggleTask(task) }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatusPill(task.subject, ElectricCyan)
                                            StatusPill(priority.label, pColor)
                                        }
                                    }
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete task", tint = CrimsonAlert)
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = ElectricCyan,
            contentColor = Color(0xFF002026),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_task_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add study task")
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Mathematics") }
        var priority by remember { mutableStateOf(TaskPriority.HIGH) }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Add Study Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task") }, singleLine = true)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskPriority.entries.forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAddTask(title, subject, priority)
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FlashcardsPane(
    flashcardsState: UiState<List<Flashcard>>,
    onAddFlashcard: (String, String, String) -> Unit,
    onToggleMastered: (Flashcard) -> Unit,
    onDeleteFlashcard: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        val cloudCards = (flashcardsState as? UiState.Success)?.data.orEmpty()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (cloudCards.isNotEmpty()) {
                item { Text("My Cloud Flashcards", style = MaterialTheme.typography.titleMedium, color = ElectricCyan) }
                items(cloudCards, key = { it.id }) { card ->
                    FlippableCardItem(
                        subject = card.subject,
                        front = card.front,
                        back = card.back,
                        mastered = card.mastered,
                        onToggleMastered = { onToggleMastered(card) },
                        onDelete = { onDeleteFlashcard(card.id) }
                    )
                }
            }

            item { Text("Starter STEM Flashcards", style = MaterialTheme.typography.titleMedium, color = NeonEmerald) }
            items(ReferenceCatalog.starterFlashcards) { (sub, front, back) ->
                FlippableCardItem(subject = sub, front = front, back = back, mastered = false, onToggleMastered = null, onDelete = null)
            }
            item { Spacer(Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = ElectricCyan,
            contentColor = Color(0xFF002026),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_flashcard_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add flashcard")
        }
    }

    if (showAddDialog) {
        var subject by remember { mutableStateOf("Science") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = ObsidianCardElevated,
            title = { Text("Create Flashcard") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Question / Prompt") })
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Answer") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (front.isNotBlank() && back.isNotBlank()) {
                        onAddFlashcard(subject, front, back)
                        showAddDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FlippableCardItem(
    subject: String,
    front: String,
    back: String,
    mastered: Boolean,
    onToggleMastered: (() -> Unit)?,
    onDelete: (() -> Unit)?
) {
    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(350),
        label = "card_flip"
    )

    TasleemGlassCard(
        accentColor = if (mastered) NeonEmerald else if (flipped) CyberGold else ElectricCyan,
        onClick = { flipped = !flipped },
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
    ) {
        val showingBack = rotation > 90f
        Column(
            modifier = Modifier.graphicsLayer {
                rotationY = if (showingBack) 180f else 0f
            }
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (showingBack) "$subject • ANSWER" else "$subject • QUESTION",
                    color = if (showingBack) CyberGold else ElectricCyan
                )
                Spacer(Modifier.weight(1f))
                if (onToggleMastered != null) {
                    IconButton(onClick = onToggleMastered) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Mark mastered",
                            tint = if (mastered) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete flashcard", tint = CrimsonAlert)
                    }
                }
                Icon(Icons.Default.Flip, contentDescription = "Tap to flip", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (showingBack) back else front,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun PeriodicTablePane() {
    var query by remember { mutableStateOf("") }
    var selectedElement by remember { mutableStateOf<ChemicalElement?>(null) }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) ReferenceCatalog.periodicElements
        else ReferenceCatalog.periodicElements.filter {
            it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q) || it.atomicNumber.toString() == q
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search Element (Name, Symbol, Atomic #)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.atomicNumber }) { el ->
                val accent = when {
                    el.category.contains("Noble") -> NeonViolet
                    el.category.contains("Alkali") -> CrimsonAlert
                    el.category.contains("Nonmetal") -> NeonEmerald
                    el.category.contains("Halogen") -> CyberGold
                    else -> ElectricCyan
                }
                Surface(
                    onClick = { selectedElement = el },
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCardElevated,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${el.atomicNumber}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = accent)
                        Text(el.symbol, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text(el.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (selectedElement != null) {
        val el = selectedElement!!
        AlertDialog(
            onDismissRequest = { selectedElement = null },
            containerColor = ObsidianCardElevated,
            title = { Text("${el.atomicNumber}. ${el.name} (${el.symbol})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(el.category, ElectricCyan)
                    Text("Atomic Mass: ${el.atomicMass} u", fontFamily = MonoFontFamily)
                    Text("Electron Config: ${el.shellConfig}", fontFamily = MonoFontFamily, color = CyberGold)
                    Text(el.summary, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedElement = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun FormulaVaultPane() {
    val categories = listOf("All") + ReferenceCatalog.formulaVault.map { it.category }.distinct()
    var selectedCategory by remember { mutableStateOf("All") }

    val itemsList = remember(selectedCategory) {
        if (selectedCategory == "All") ReferenceCatalog.formulaVault
        else ReferenceCatalog.formulaVault.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }
        items(itemsList) { f ->
            TasleemGlassCard(accentColor = ElectricCyan) {
                StatusPill(f.category, CyberGold)
                Spacer(Modifier.height(6.dp))
                Text(f.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Surface(color = ObsidianBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(f.expression, fontFamily = MonoFontFamily, color = ElectricCyan, modifier = Modifier.padding(10.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(f.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
