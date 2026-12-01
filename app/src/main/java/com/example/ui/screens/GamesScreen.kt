package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameScore
import com.example.ui.components.RestrictedAccessDialog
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
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class MiniGame(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
) {
    CYBER_2048("cyber_2048", "2048 Cyber Grid", "Swipe & merge power-of-two neon tiles", Icons.Default.Grid4x4, ElectricCyan),
    MATH_BLITZ("math_blitz", "Quick Math Blitz", "60-second high-speed arithmetic combo rush", Icons.Default.Bolt, CyberGold),
    MEMORY_MATRIX("memory_matrix", "Memory Matrix", "Recall glowing neural grid patterns", Icons.Default.Memory, NeonEmerald),
    TACTICAL_TTT("tactical_ttt", "Tic-Tac-Toe AI", "Challenge the unbeatable Minimax tactical engine", Icons.Default.Tag, NeonViolet)
}

@Composable
fun GamesScreen(
    restrictedLockEnabled: Boolean,
    arenaUnlockedInSession: Boolean,
    onUnlockArenaSession: () -> Unit,
    scoresState: UiState<List<GameScore>>,
    onRecordScore: (String, Long) -> Unit,
    initialGameKey: String? = null,
    onInitialGameConsumed: () -> Unit = {}
) {
    var activeGame by remember { mutableStateOf<MiniGame?>(null) }
    var showUnlockDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialGameKey, restrictedLockEnabled, arenaUnlockedInSession) {
        if (initialGameKey != null && (!restrictedLockEnabled || arenaUnlockedInSession)) {
            activeGame = MiniGame.entries.firstOrNull { it.key == initialGameKey }
            onInitialGameConsumed()
        }
    }

    if (restrictedLockEnabled && !arenaUnlockedInSession) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            TasleemGlassCard(accentColor = CrimsonAlert, modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(48.dp))
                    Text("Arena Locked (Study Focus Mode)", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Restricted Access Lock is enabled. Authenticate with Biometrics or key Ayangamer95 to enter the Arcade Arena.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { showUnlockDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color(0xFF002026)),
                        modifier = Modifier.testTag("unlock_arena_button")
                    ) {
                        Text("Unlock Arena")
                    }
                }
            }
        }
        if (showUnlockDialog) {
            RestrictedAccessDialog(
                title = "Unlock Pro Arena",
                subtitle = "Enter Ayangamer95 or scan biometric to access games.",
                onUnlocked = {
                    showUnlockDialog = false
                    onUnlockArenaSession()
                },
                onDismiss = { showUnlockDialog = false }
            )
        }
        return
    }

    if (activeGame != null) {
        BackHandler { activeGame = null }
        val scoreMap = (scoresState as? UiState.Success)?.data?.associateBy { it.gameKey }.orEmpty()
        val best = scoreMap[activeGame!!.key]?.highScore ?: 0L
        when (activeGame!!) {
            MiniGame.CYBER_2048 -> Cyber2048Game(
                bestScore = best,
                onBack = { activeGame = null },
                onScoreUpdate = { s -> onRecordScore(MiniGame.CYBER_2048.key, s) }
            )
            MiniGame.MATH_BLITZ -> MathBlitzGame(
                bestScore = best,
                onBack = { activeGame = null },
                onGameOver = { s -> onRecordScore(MiniGame.MATH_BLITZ.key, s) }
            )
            MiniGame.MEMORY_MATRIX -> MemoryMatrixGame(
                bestScore = best,
                onBack = { activeGame = null },
                onScoreSubmit = { s -> onRecordScore(MiniGame.MEMORY_MATRIX.key, s) }
            )
            MiniGame.TACTICAL_TTT -> TacticalTicTacToeGame(
                bestScore = best,
                onBack = { activeGame = null },
                onWinRecorded = { s -> onRecordScore(MiniGame.TACTICAL_TTT.key, s) }
            )
        }
        return
    }

    val scoreMap = (scoresState as? UiState.Success)?.data?.associateBy { it.gameKey }.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TasleemGlassCard(accentColor = CyberGold) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = CyberGold, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("TASLEEM PRO ARENA", style = MaterialTheme.typography.titleLarge, color = CyberGold)
                        Text("Train logic, reflexes & mental speed • High scores synced to Cloud", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(MiniGame.entries) { game ->
            val stat = scoreMap[game.key]
            TasleemGlassCard(
                accentColor = game.accent,
                onClick = { activeGame = game },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_card_${game.key}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = game.accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(game.icon, contentDescription = null, tint = game.accent, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(game.title, style = MaterialTheme.typography.titleMedium)
                        Text(game.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill("Best: ${stat?.highScore ?: 0}", game.accent)
                            StatusPill("Played: ${stat?.gamesPlayed ?: 0}", MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// ---- GAME 1: 2048 CYBER GRID ----

@Composable
private fun Cyber2048Game(
    bestScore: Long,
    onBack: () -> Unit,
    onScoreUpdate: (Long) -> Unit
) {
    var board by remember { mutableStateOf(createInitial2048Board()) }
    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    fun resetGame() {
        board = createInitial2048Board()
        score = 0
        gameOver = false
    }

    fun applyMove(dir: Int) { // 0=Up, 1=Right, 2=Down, 3=Left
        if (gameOver) return
        val (nextBoard, gained, moved) = slide2048(board, dir)
        if (moved) {
            val spawned = spawnTile2048(nextBoard)
            board = spawned
            score += gained
            if (!hasMoves2048(spawned)) {
                gameOver = true
                onScoreUpdate(score.toLong())
            }
        }
    }

    var dragAccumX by remember { mutableStateOf(0f) }
    var dragAccumY by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = {
                if (score > 0) onScoreUpdate(score.toLong())
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to games")
            }
            Text("2048 Cyber Grid", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { resetGame() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Restart 2048", tint = ElectricCyan)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatusPill("SCORE: $score", ElectricCyan)
            StatusPill("BEST: ${maxOf(bestScore, score.toLong())}", CyberGold)
            if (gameOver) StatusPill("GAME OVER", CrimsonAlert)
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ObsidianCard,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                        },
                        onDragEnd = {
                            if (abs(dragAccumX) > abs(dragAccumY)) {
                                if (dragAccumX > 40f) applyMove(1)
                                else if (dragAccumX < -40f) applyMove(3)
                            } else {
                                if (dragAccumY > 40f) applyMove(2)
                                else if (dragAccumY < -40f) applyMove(0)
                            }
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until 4) {
                            val v = board[r * 4 + c]
                            val tileColor = when (v) {
                                0 -> ObsidianBg
                                2 -> Color(0xFF1E293B)
                                4 -> Color(0xFF0F3A4A)
                                8 -> Color(0xFF0E7490)
                                16 -> Color(0xFF059669)
                                32 -> Color(0xFFD97706)
                                64 -> Color(0xFFDC2626)
                                128, 256 -> Color(0xFF7C3AED)
                                else -> ElectricCyan
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tileColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (v > 0) {
                                    Text(
                                        text = "$v",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (v >= 1024) 18.sp else 24.sp,
                                        color = if (v >= 512) Color(0xFF002026) else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tactile Direction Pad for reliable one-handed & emulator play
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { applyMove(3) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("←") }
            OutlinedButton(onClick = { applyMove(0) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("↑") }
            OutlinedButton(onClick = { applyMove(2) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("↓") }
            OutlinedButton(onClick = { applyMove(1) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("→") }
        }
    }
}

private fun createInitial2048Board(): List<Int> {
    var b = List(16) { 0 }
    b = spawnTile2048(b)
    b = spawnTile2048(b)
    return b
}

private fun spawnTile2048(board: List<Int>): List<Int> {
    val empties = board.indices.filter { board[it] == 0 }
    if (empties.isEmpty()) return board
    val idx = empties.random()
    val mutable = board.toMutableList()
    mutable[idx] = if (Random.nextFloat() < 0.9f) 2 else 4
    return mutable
}

private fun slideRowLeft(row: List<Int>): Pair<List<Int>, Int> {
    val nonZero = row.filter { it != 0 }
    val out = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < nonZero.size) {
        if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
            val merged = nonZero[i] * 2
            out.add(merged)
            gained += merged
            i += 2
        } else {
            out.add(nonZero[i])
            i++
        }
    }
    while (out.size < 4) out.add(0)
    return out to gained
}

private fun slide2048(board: List<Int>, dir: Int): Triple<List<Int>, Int, Boolean> {
    val grid = Array(4) { r -> IntArray(4) { c -> board[r * 4 + c] } }
    var totalGain = 0
    val next = Array(4) { IntArray(4) }

    when (dir) {
        3 -> { // Left
            for (r in 0 until 4) {
                val (slid, g) = slideRowLeft(grid[r].toList())
                totalGain += g
                for (c in 0 until 4) next[r][c] = slid[c]
            }
        }
        1 -> { // Right
            for (r in 0 until 4) {
                val (slid, g) = slideRowLeft(grid[r].reversed())
                totalGain += g
                val rev = slid.reversed()
                for (c in 0 until 4) next[r][c] = rev[c]
            }
        }
        0 -> { // Up
            for (c in 0 until 4) {
                val col = List(4) { r -> grid[r][c] }
                val (slid, g) = slideRowLeft(col)
                totalGain += g
                for (r in 0 until 4) next[r][c] = slid[r]
            }
        }
        2 -> { // Down
            for (c in 0 until 4) {
                val col = List(4) { r -> grid[3 - r][c] }
                val (slid, g) = slideRowLeft(col)
                totalGain += g
                val rev = slid.reversed()
                for (r in 0 until 4) next[r][c] = rev[r]
            }
        }
    }
    val flat = List(16) { idx -> next[idx / 4][idx % 4] }
    return Triple(flat, totalGain, flat != board)
}

private fun hasMoves2048(board: List<Int>): Boolean {
    if (board.any { it == 0 }) return true
    for (r in 0 until 4) {
        for (c in 0 until 4) {
            val v = board[r * 4 + c]
            if (c + 1 < 4 && board[r * 4 + c + 1] == v) return true
            if (r + 1 < 4 && board[(r + 1) * 4 + c] == v) return true
        }
    }
    return false
}

// ---- GAME 2: QUICK MATH BLITZ ----

private data class MathBlitzPrompt(val text: String, val answer: Int, val options: List<Int>)

@Composable
private fun MathBlitzGame(
    bestScore: Long,
    onBack: () -> Unit,
    onGameOver: (Long) -> Unit
) {
    var timeLeft by remember { mutableIntStateOf(45) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var currentPrompt by remember { mutableStateOf(generateMathPrompt(1)) }

    LaunchedEffect(playing) {
        while (playing && timeLeft > 0) {
            delay(1000L)
            timeLeft--
            if (timeLeft == 0) {
                playing = false
                finished = true
                onGameOver(score.toLong())
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Quick Math Blitz", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            StatusPill("Best: $bestScore", CyberGold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusPill("TIME: ${timeLeft}s", if (timeLeft <= 10) CrimsonAlert else ElectricCyan)
            StatusPill("SCORE: $score", NeonEmerald)
            StatusPill("STREAK: x${1 + streak / 3}", CyberGold)
        }

        if (!playing && !finished) {
            TasleemGlassCard(accentColor = CyberGold, modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("45-Second Mental Speed Challenge", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Solve as fast as you can. Consecutive answers build combo multipliers!", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            score = 0
                            streak = 0
                            timeLeft = 45
                            finished = false
                            currentPrompt = generateMathPrompt(1)
                            playing = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = Color(0xFF281800)),
                        modifier = Modifier.height(50.dp).testTag("math_blitz_start")
                    ) {
                        Text("Start Blitz")
                    }
                }
            }
        } else if (finished) {
            TasleemGlassCard(accentColor = NeonEmerald, modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("Time's Up!", style = MaterialTheme.typography.headlineMedium, color = CyberGold)
                    Spacer(Modifier.height(8.dp))
                    Text("Final Score: $score", fontFamily = MonoFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = NeonEmerald)
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = {
                            score = 0
                            streak = 0
                            timeLeft = 45
                            finished = false
                            currentPrompt = generateMathPrompt(1)
                            playing = true
                        }
                    ) {
                        Text("Play Again")
                    }
                }
            }
        } else {
            TasleemGlassCard(accentColor = ElectricCyan, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = currentPrompt.text,
                    fontFamily = MonoFontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                currentPrompt.options.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { opt ->
                            Button(
                                onClick = {
                                    if (opt == currentPrompt.answer) {
                                        streak++
                                        score += 10 * (1 + streak / 3)
                                    } else {
                                        streak = 0
                                    }
                                    currentPrompt = generateMathPrompt(1 + score / 60)
                                },
                                modifier = Modifier.weight(1f).height(64.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ObsidianCardElevated)
                            ) {
                                Text("$opt", fontFamily = MonoFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun generateMathPrompt(level: Int): MathBlitzPrompt {
    val maxVal = 12 + level * 6
    val op = Random.nextInt(3)
    val a = Random.nextInt(2, maxVal)
    val b = Random.nextInt(2, maxVal)
    val (text, ans) = when (op) {
        0 -> "$a + $b = ?" to (a + b)
        1 -> {
            val big = maxOf(a, b)
            val small = minOf(a, b)
            "$big − $small = ?" to (big - small)
        }
        else -> {
            val x = Random.nextInt(2, 13)
            val y = Random.nextInt(2, 13)
            "$x × $y = ?" to (x * y)
        }
    }
    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        val delta = Random.nextInt(-8, 9)
        if (delta != 0) opts.add(ans + delta)
    }
    return MathBlitzPrompt(text, ans, opts.shuffled())
}

// ---- GAME 3: MEMORY MATRIX ----

@Composable
private fun MemoryMatrixGame(
    bestScore: Long,
    onBack: () -> Unit,
    onScoreSubmit: (Long) -> Unit
) {
    var level by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var targetCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var pickedCells by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showingPattern by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap Start to begin neural recall") }

    fun startRound(lvl: Int) {
        val count = (3 + lvl).coerceAtMost(9)
        targetCells = (0 until 16).shuffled().take(count).toSet()
        pickedCells = emptySet()
        showingPattern = true
        statusText = "Memorize $count glowing nodes..."
    }

    LaunchedEffect(showingPattern, targetCells) {
        if (showingPattern) {
            delay(1400L)
            showingPattern = false
            statusText = "Tap the ${targetCells.size} nodes!"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Memory Matrix", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            StatusPill("Best: $bestScore", CyberGold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatusPill("LEVEL $level", ElectricCyan)
            StatusPill("SCORE: $score", NeonEmerald)
        }
        Text(statusText, style = MaterialTheme.typography.bodyMedium, color = ElectricCyan)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            for (r in 0 until 4) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val isTarget = idx in targetCells
                        val isPicked = idx in pickedCells
                        val cellColor = when {
                            showingPattern && isTarget -> ElectricCyan
                            isPicked && isTarget -> NeonEmerald
                            isPicked && !isTarget -> CrimsonAlert
                            else -> ObsidianCard
                        }
                        Surface(
                            onClick = {
                                if (!showingPattern && targetCells.isNotEmpty() && idx !in pickedCells) {
                                    if (isTarget) {
                                        pickedCells = pickedCells + idx
                                        if (pickedCells.containsAll(targetCells)) {
                                            score += level * 50
                                            onScoreSubmit(score.toLong())
                                            level++
                                            startRound(level)
                                        }
                                    } else {
                                        pickedCells = pickedCells + idx
                                        statusText = "Mismatch! Final Score: $score"
                                        onScoreSubmit(score.toLong())
                                        targetCells = emptySet()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = cellColor,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.weight(1f).fillMaxSize()
                        ) {}
                    }
                }
            }
        }

        Button(
            onClick = {
                level = 1
                score = 0
                startRound(1)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color(0xFF002116))
        ) {
            Text(if (targetCells.isEmpty()) "Start Matrix" else "Restart")
        }
    }
}

// ---- GAME 4: TIC-TAC-TOE TACTICAL AI ----

@Composable
private fun TacticalTicTacToeGame(
    bestScore: Long,
    onBack: () -> Unit,
    onWinRecorded: (Long) -> Unit
) {
    val cells = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var vsAi by remember { mutableStateOf(true) }
    var xTurn by remember { mutableStateOf(true) }
    var wins by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Your Turn (X)") }

    fun resetBoard() {
        for (i in 0 until 9) cells[i] = ""
        xTurn = true
        status = if (vsAi) "Your Turn (X)" else "Player X Turn"
    }

    fun checkWinner(b: List<String>): String? {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (line in lines) {
            val a = b[line[0]]
            if (a.isNotEmpty() && a == b[line[1]] && a == b[line[2]]) return a
        }
        return if (b.none { it.isEmpty() }) "DRAW" else null
    }

    fun bestAiMove(b: MutableList<String>): Int {
        // Win if possible, block if needed, else center/corner
        for (i in 0 until 9) {
            if (b[i].isEmpty()) {
                b[i] = "O"
                if (checkWinner(b) == "O") { b[i] = ""; return i }
                b[i] = ""
            }
        }
        for (i in 0 until 9) {
            if (b[i].isEmpty()) {
                b[i] = "X"
                if (checkWinner(b) == "X") { b[i] = ""; return i }
                b[i] = ""
            }
        }
        if (b[4].isEmpty()) return 4
        val corners = listOf(0, 2, 6, 8).filter { b[it].isEmpty() }
        if (corners.isNotEmpty()) return corners.random()
        return b.indices.first { b[it].isEmpty() }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            Text("Tic-Tac-Toe Tactical", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = { resetBoard() }) { Icon(Icons.Default.Refresh, contentDescription = "Reset board", tint = ElectricCyan) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vsAi, onClick = { vsAi = true; resetBoard() }, label = { Text("vs Tactical AI") })
            FilterChip(selected = !vsAi, onClick = { vsAi = false; resetBoard() }, label = { Text("2-Player Local") })
            Spacer(Modifier.weight(1f))
            StatusPill("Wins: $wins (Best $bestScore)", CyberGold)
        }

        Text(status, style = MaterialTheme.typography.titleMedium, color = ElectricCyan)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            for (r in 0 until 3) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                    for (c in 0 until 3) {
                        val idx = r * 3 + c
                        val mark = cells[idx]
                        Surface(
                            onClick = {
                                if (mark.isEmpty() && checkWinner(cells) == null) {
                                    val player = if (xTurn) "X" else "O"
                                    cells[idx] = player
                                    val res = checkWinner(cells)
                                    if (res != null) {
                                        status = when (res) {
                                            "DRAW" -> "Tactical Draw!"
                                            "X" -> {
                                                wins++
                                                onWinRecorded(wins * 100L)
                                                "X Wins!"
                                            }
                                            else -> "O Wins!"
                                        }
                                    } else if (vsAi) {
                                        val aiIdx = bestAiMove(cells)
                                        cells[aiIdx] = "O"
                                        val aiRes = checkWinner(cells)
                                        status = when (aiRes) {
                                            "O" -> "Tactical AI Wins!"
                                            "DRAW" -> "Tactical Draw!"
                                            else -> "Your Turn (X)"
                                        }
                                    } else {
                                        xTurn = !xTurn
                                        status = if (xTurn) "Player X Turn" else "Player O Turn"
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianCardElevated,
                            border = BorderStroke(1.dp, if (mark == "X") ElectricCyan else if (mark == "O") CyberGold else ObsidianBorder),
                            modifier = Modifier.weight(1f).fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = mark,
                                    fontFamily = MonoFontFamily,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (mark == "X") ElectricCyan else CyberGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
