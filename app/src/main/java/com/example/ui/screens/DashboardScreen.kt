package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CourseClass
import com.example.data.model.Flashcard
import com.example.data.model.GameScore
import com.example.data.model.StudyNote
import com.example.data.model.StudyTask
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.UiState

data class DashboardTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
fun DashboardScreen(
    userName: String?,
    totalFocusMinutes: Int,
    restrictedArenaLocked: Boolean,
    notesState: UiState<List<StudyNote>>,
    tasksState: UiState<List<StudyTask>>,
    flashcardsState: UiState<List<Flashcard>>,
    scoresState: UiState<List<GameScore>>,
    classesState: UiState<List<CourseClass>> = UiState.Success(emptyList()),
    onOpenStudyClasses: () -> Unit,
    onOpenStudyNotes: () -> Unit,
    onOpenClassManager: () -> Unit = {},
    onOpenCalculator: (Int) -> Unit,
    onOpenTool: (Int) -> Unit,
    onOpenGame: (String?) -> Unit,
    onOpenVault: () -> Unit,
    onOpenAiTutor: (Int) -> Unit = {}
) {
    val notesCount = (notesState as? UiState.Success)?.data?.size ?: 0
    val pendingTasks = (tasksState as? UiState.Success)?.data?.count { !it.completed } ?: 0
    val cardsCount = (flashcardsState as? UiState.Success)?.data?.size ?: 0
    val classesCount = (classesState as? UiState.Success)?.data?.size ?: 0
    val scoreMap = (scoresState as? UiState.Success)?.data?.associateBy { it.gameKey }.orEmpty()
    val totalXp = scoreMap.values.sumOf { it.highScore }

    val aiTutorTiles = listOf(
        DashboardTile(
            id = "dash_ai_tutor",
            title = "AI Doubt Solver",
            subtitle = "Live Gemini streaming explanations",
            badge = "GEMINI AI",
            icon = Icons.Default.AutoAwesome,
            accent = ElectricCyan,
            onClick = { onOpenAiTutor(0) }
        ),
        DashboardTile(
            id = "dash_ai_quiz",
            title = "AI Quiz Lab",
            subtitle = "Instant custom topic MCQs",
            badge = "AI QUIZ",
            icon = Icons.Default.Bolt,
            accent = NeonViolet,
            onClick = { onOpenAiTutor(1) }
        )
    )

    val studyToolTiles = listOf(
        DashboardTile(
            id = "dash_classes",
            title = "Class Academy",
            subtitle = "Class 6–12 & Competitive",
            badge = "CURRICULUM",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accent = ElectricCyan,
            onClick = onOpenStudyClasses
        ),
        DashboardTile(
            id = "dash_class_manager",
            title = "Class Manager",
            subtitle = "$classesCount scheduled courses",
            badge = "SCHEDULE",
            icon = Icons.Default.CalendarMonth,
            accent = NeonEmerald,
            onClick = onOpenClassManager
        ),
        DashboardTile(
            id = "dash_notes",
            title = "Cloud Notes",
            subtitle = "$notesCount synced notes",
            badge = "CLOUD",
            icon = Icons.Default.Bookmark,
            accent = CyberGold,
            onClick = onOpenStudyNotes
        ),
        DashboardTile(
            id = "dash_pomodoro",
            title = "Focus Timer",
            subtitle = "${totalFocusMinutes}m deep work logged",
            badge = "POMODORO",
            icon = Icons.Default.Timer,
            accent = NeonEmerald,
            onClick = { onOpenTool(0) }
        ),
        DashboardTile(
            id = "dash_planner",
            title = "Study Planner",
            subtitle = "$pendingTasks active tasks",
            badge = "TASKS",
            icon = Icons.Default.CheckCircle,
            accent = ElectricCyan,
            onClick = { onOpenTool(1) }
        ),
        DashboardTile(
            id = "dash_flashcards",
            title = "Flashcards",
            subtitle = "${cardsCount + 5} active recall cards",
            badge = "MEMORY",
            icon = Icons.Default.Style,
            accent = NeonViolet,
            onClick = { onOpenTool(2) }
        ),
        DashboardTile(
            id = "dash_periodic",
            title = "Periodic Table",
            subtitle = "Elements & Formula Vault",
            badge = "REFERENCE",
            icon = Icons.Default.Science,
            accent = CyberGold,
            onClick = { onOpenTool(3) }
        )
    )

    val calculatorTiles = listOf(
        DashboardTile(
            id = "dash_sci_calc",
            title = "Scientific Calc",
            subtitle = "Trig, Logs, Powers, DEG/RAD",
            badge = "PRO MATH",
            icon = Icons.Default.Calculate,
            accent = ElectricCyan,
            onClick = { onOpenCalculator(0) }
        ),
        DashboardTile(
            id = "dash_gpa_calc",
            title = "GPA & % Calc",
            subtitle = "Weighted CGPA & Marks",
            badge = "ACADEMIC",
            icon = Icons.Default.School,
            accent = NeonEmerald,
            onClick = { onOpenCalculator(1) }
        ),
        DashboardTile(
            id = "dash_unit_conv",
            title = "Unit Converter",
            subtitle = "Length, Mass, Temp, Data",
            badge = "CONVERT",
            icon = Icons.Default.SwapHoriz,
            accent = CyberGold,
            onClick = { onOpenCalculator(2) }
        ),
        DashboardTile(
            id = "dash_eq_solver",
            title = "Equation Solver",
            subtitle = "Quadratic & 3D Geometry",
            badge = "SOLVER",
            icon = Icons.Default.Functions,
            accent = NeonViolet,
            onClick = { onOpenCalculator(3) }
        )
    )

    val gameTiles = listOf(
        DashboardTile(
            id = "dash_game_2048",
            title = "2048 Cyber Grid",
            subtitle = "Best: ${scoreMap["cyber_2048"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "ARCADE",
            icon = Icons.Default.Grid4x4,
            accent = ElectricCyan,
            onClick = { onOpenGame("cyber_2048") }
        ),
        DashboardTile(
            id = "dash_game_blitz",
            title = "Quick Math Blitz",
            subtitle = "Best: ${scoreMap["math_blitz"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "SPEED",
            icon = Icons.Default.Bolt,
            accent = CyberGold,
            onClick = { onOpenGame("math_blitz") }
        ),
        DashboardTile(
            id = "dash_game_memory",
            title = "Memory Matrix",
            subtitle = "Best: ${scoreMap["memory_matrix"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "BRAIN",
            icon = Icons.Default.Memory,
            accent = NeonEmerald,
            onClick = { onOpenGame("memory_matrix") }
        ),
        DashboardTile(
            id = "dash_game_ttt",
            title = "Tic-Tac-Toe AI",
            subtitle = "Best: ${scoreMap["tactical_ttt"]?.highScore ?: 0}",
            badge = if (restrictedArenaLocked) "LOCKED" else "STRATEGY",
            icon = Icons.Default.Tag,
            accent = NeonViolet,
            onClick = { onOpenGame("tactical_ttt") }
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .testTag("dashboard_grid"),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Command Banner
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardHeroCard(
                    scholarName = userName?.ifBlank { "Pro Scholar" } ?: "Pro Scholar",
                    focusMinutes = totalFocusMinutes,
                    arenaXp = totalXp,
                    notesCount = notesCount,
                    onResumeStudy = onOpenStudyClasses,
                    onOpenSecurityVault = onOpenVault
                )
            }

            // Section 0: Gemini AI Tutor
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Gemini AI Study Assistant",
                    pill = "LIVE AI",
                    accent = NeonViolet
                )
            }
            items(aiTutorTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 1: Study Tools & Academy
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Study Academy & Helping Tools",
                    pill = "${studyToolTiles.size} MODULES",
                    accent = ElectricCyan
                )
            }
            items(studyToolTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 2: Pro Calculators
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Pro Calculators & Solvers",
                    pill = "${calculatorTiles.size} TOOLS",
                    accent = NeonEmerald
                )
            }
            items(calculatorTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            // Section 3: Brain & Arcade Games
            item(span = { GridItemSpan(maxLineSpan) }) {
                DashboardSectionHeader(
                    title = "Pro Brain & Arcade Arena",
                    pill = if (restrictedArenaLocked) "AYANGAMER95 LOCKED" else "4 GAMES",
                    accent = if (restrictedArenaLocked) CrimsonAlert else CyberGold
                )
            }
            items(gameTiles, key = { it.id }) { tile ->
                DashboardGridButton(tile = tile)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DashboardHeroCard(
    scholarName: String,
    focusMinutes: Int,
    arenaXp: Long,
    notesCount: Int,
    onResumeStudy: () -> Unit,
    onOpenSecurityVault: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianCard,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.55f), ObsidianBorder))
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.tasleem_hero_banner_1795965312448),
                contentDescription = "Tasleem futuristic workspace banner",
                modifier = Modifier
                    .matchParentSize(),
                contentScale = ContentScale.Crop,
                alpha = 0.34f
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.78f),
                                ObsidianSurface.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "COMMAND DASHBOARD", color = ElectricCyan)
                        Surface(
                            onClick = onOpenSecurityVault,
                            shape = RoundedCornerShape(50),
                            color = NeonEmerald.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dash_vault_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Open security vault",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Vault",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Welcome back, $scholarName",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "All multi-class study modules, scientific calculators, focus apps & arcade games ready.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryMiniPill("Focus", "${focusMinutes}m", NeonEmerald, Modifier.weight(1f))
                        TelemetryMiniPill("Notes", "$notesCount", ElectricCyan, Modifier.weight(1f))
                        TelemetryMiniPill("Arena XP", "$arenaXp", CyberGold, Modifier.weight(1f))
                    }

                    Button(
                        onClick = onResumeStudy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF002026)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dash_resume_study_btn")
                    ) {
                        Text(
                            text = "Launch Multi-Class Study Hub",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCardElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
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

@Composable
private fun DashboardSectionHeader(
    title: String,
    pill: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        StatusPill(text = pill, color = accent)
    }
}

@Composable
private fun DashboardGridButton(tile: DashboardTile) {
    Surface(
        onClick = tile.onClick,
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        tonalElevation = 2.dp,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(tile.accent.copy(alpha = 0.45f), ObsidianBorder.copy(alpha = 0.65f))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 124.dp)
            .minimumInteractiveComponentSize()
            .testTag(tile.id)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(tile.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = tile.icon,
                        contentDescription = tile.title,
                        tint = tile.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
                StatusPill(text = tile.badge, color = tile.accent)
            }

            Spacer(Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, backgroundColor = 0xFF07090F)
@Composable
private fun TasleemDashboardCompactPreview() {
    TasleemTheme {
        Scaffold(
            containerColor = ObsidianBg,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ObsidianSurface,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Column {
                            Text(
                                text = "StudyXTasleem",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Made in Tasleem",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.SportsEsports, contentDescription = "Arena", tint = CyberGold)
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                DashboardScreen(
                    userName = "Ayan",
                    totalFocusMinutes = 75,
                    restrictedArenaLocked = false,
                    notesState = UiState.Success(emptyList()),
                    tasksState = UiState.Success(emptyList()),
                    flashcardsState = UiState.Success(emptyList()),
                    scoresState = UiState.Success(emptyList()),
                    onOpenStudyClasses = {},
                    onOpenStudyNotes = {},
                    onOpenCalculator = {},
                    onOpenTool = {},
                    onOpenGame = {},
                    onOpenVault = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, widthDp = 840, heightDp = 900, backgroundColor = 0xFF07090F)
@Composable
private fun TasleemDashboardExpandedPreview() {
    TasleemDashboardCompactPreview()
}
