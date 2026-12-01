package com.example

import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.security.BiometricHelper
import com.example.data.ai.configureAppCheck
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOut
import com.example.data.firebase.TasleemRepository
import com.example.data.security.SecurityPreferences
import com.example.data.security.SecuritySettings
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.LaunchIntroOverlay
import com.example.ui.screens.LockScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TasleemTheme
import com.example.ui.viewmodel.AiTutorViewModel
import com.example.ui.viewmodel.TasleemViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TasleemTheme {
                TasleemRoot()
            }
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navTabs = listOf(
    NavTab("Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavTab("Study", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_study"),
    NavTab("Calc", Icons.Filled.Calculate, Icons.Outlined.Calculate, "nav_calc"),
    NavTab("Tools", Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
    NavTab("Arena", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_arena")
)

@Composable
fun TasleemRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val securityPrefs = remember(context) { SecurityPreferences(context.applicationContext) }
    val securitySettings by securityPrefs.settingsFlow.collectAsStateWithLifecycle(
        initialValue = SecuritySettings()
    )

    var showLaunchIntro by rememberSaveable { mutableStateOf(true) }
    var isAppLocked by rememberSaveable { mutableStateOf(true) }
    var arenaUnlockedInSession by rememberSaveable { mutableStateOf(false) }

    val auth = remember {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        Firebase.auth
    }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val lifecycleOwner = LocalLifecycleOwner.current
    val hostActivity = remember(context) { BiometricHelper.findFragmentActivity(context) }

    var backgroundedAtMs by rememberSaveable { mutableStateOf(0L) }

    DisposableEffect(lifecycleOwner, securitySettings.biometricLockEnabled, currentUser) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (securitySettings.biometricLockEnabled &&
                        currentUser != null &&
                        !isAppLocked &&
                        hostActivity?.isChangingConfigurations != true
                    ) {
                        backgroundedAtMs = SystemClock.elapsedRealtime()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (backgroundedAtMs > 0L) {
                        val elapsed = SystemClock.elapsedRealtime() - backgroundedAtMs
                        backgroundedAtMs = 0L
                        if (elapsed > 30_000L &&
                            securitySettings.biometricLockEnabled &&
                            currentUser != null &&
                            hostActivity?.isChangingConfigurations != true
                        ) {
                            arenaUnlockedInSession = false
                            isAppLocked = true
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isAppLocked) {
        if (!isAppLocked && auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isAppLocked) {
            LockScreen(
                biometricEnabled = securitySettings.biometricLockEnabled,
                autoTriggerBiometric = !showLaunchIntro,
                onUnlocked = { isAppLocked = false }
            )
        } else if (currentUser == null) {
            AuthScreen(
                onAuthSuccess = {},
                onLockApp = { isAppLocked = true }
            )
        } else {
            val uid = currentUser!!.uid
            key(uid) {
                TasleemWorkspace(
                    currentUserId = uid,
                    userEmail = currentUser?.email,
                    userName = currentUser?.displayName,
                    securitySettings = securitySettings,
                    arenaUnlockedInSession = arenaUnlockedInSession,
                    onUnlockArenaSession = { arenaUnlockedInSession = true },
                    onToggleBiometric = { enabled ->
                        scope.launch { securityPrefs.setBiometricLockEnabled(enabled) }
                    },
                    onToggleRestrictedGames = { enabled ->
                        scope.launch {
                            securityPrefs.setRestrictedGamesLockEnabled(enabled)
                            if (enabled) arenaUnlockedInSession = false
                        }
                    },
                    onAddFocusMinutes = { mins ->
                        scope.launch { securityPrefs.addFocusMinutes(mins) }
                    },
                    onLockAppNow = {
                        arenaUnlockedInSession = false
                        isAppLocked = true
                    },
                    onSignOut = {
                        signOut(credentialManager, scope)
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = showLaunchIntro,
            enter = EnterTransition.None,
            exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.12f, animationSpec = tween(420))
        ) {
            LaunchIntroOverlay(
                onFinished = { showLaunchIntro = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasleemWorkspace(
    currentUserId: String,
    userEmail: String?,
    userName: String?,
    securitySettings: SecuritySettings,
    arenaUnlockedInSession: Boolean,
    onUnlockArenaSession: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleRestrictedGames: (Boolean) -> Unit,
    onAddFocusMinutes: (Int) -> Unit,
    onLockAppNow: () -> Unit,
    onSignOut: () -> Unit
) {
    val viewModel: TasleemViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TasleemViewModel(TasleemRepository(db), currentUserId)
            }
        }
    )

    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val scoresState by viewModel.gameScoresState.collectAsStateWithLifecycle()
    val classesState by viewModel.classesState.collectAsStateWithLifecycle()

    val aiViewModel: AiTutorViewModel = viewModel()
    val aiExplainState by aiViewModel.explainState.collectAsStateWithLifecycle()
    val aiQuizState by aiViewModel.quizState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showVault by rememberSaveable { mutableStateOf(false) }
    var showAiTutor by rememberSaveable { mutableStateOf(false) }
    var aiTutorSubTab by rememberSaveable { mutableIntStateOf(0) }
    var studySubTab by rememberSaveable { mutableIntStateOf(0) }
    var calcSubTab by rememberSaveable { mutableIntStateOf(0) }
    var toolsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var requestedGameKey by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = showAiTutor) {
        showAiTutor = false
    }
    BackHandler(enabled = !showAiTutor && showVault) {
        showVault = false
    }
    BackHandler(enabled = !showAiTutor && !showVault && selectedTab != 0) {
        selectedTab = 0
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val sectionLabel = when {
            showAiTutor -> "Gemini AI"
            showVault -> "Vault"
            else -> navTabs[selectedTab].label
        }

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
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
                                color = ElectricCyan,
                                modifier = Modifier.testTag("topbar_title")
                            )
                            Text(
                                text = "Made in Tasleem • ${sectionLabel.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                showVault = false
                                showAiTutor = !showAiTutor
                            },
                            modifier = Modifier.testTag("topbar_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Gemini AI Tutor",
                                tint = if (showAiTutor) CyberGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                showAiTutor = false
                                showVault = !showVault
                            },
                            modifier = Modifier.testTag("topbar_vault_button")
                        ) {
                            Icon(
                                imageVector = if (showVault) Icons.Filled.Shield else Icons.Outlined.Shield,
                                contentDescription = "Security Vault",
                                tint = if (showVault) NeonEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onLockAppNow,
                            modifier = Modifier.testTag("topbar_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Tasleem",
                                tint = ElectricCyan
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = ObsidianSurface,
                        tonalElevation = 4.dp
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = !showVault && !showAiTutor && selectedTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    showVault = false
                                    showAiTutor = false
                                    selectedTab = idx
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ElectricCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = ObsidianSurface) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = !showVault && !showAiTutor && selectedTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    showVault = false
                                    showAiTutor = false
                                    selectedTab = idx
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricCyan,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = ObsidianCard
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                        NavigationRailItem(
                            selected = showAiTutor,
                            onClick = {
                                showVault = false
                                showAiTutor = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Tutor"
                                )
                            },
                            label = { Text("AI") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CyberGold,
                                selectedTextColor = CyberGold,
                                indicatorColor = ObsidianCard
                            ),
                            modifier = Modifier.testTag("nav_ai")
                        )
                        NavigationRailItem(
                            selected = showVault,
                            onClick = {
                                showAiTutor = false
                                showVault = true
                            },
                            icon = {
                                Icon(
                                    imageVector = if (showVault) Icons.Filled.Shield else Icons.Outlined.Shield,
                                    contentDescription = "Vault"
                                )
                            },
                            label = { Text("Vault") },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NeonEmerald,
                                selectedTextColor = NeonEmerald,
                                indicatorColor = ObsidianCard
                            ),
                            modifier = Modifier.testTag("nav_vault")
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 960.dp).fillMaxSize()) {
                        if (showAiTutor) {
                            AiTutorScreen(
                                selectedTab = aiTutorSubTab,
                                onSelectTab = { aiTutorSubTab = it },
                                explainState = aiExplainState,
                                quizState = aiQuizState,
                                onAskTutor = aiViewModel::askTutor,
                                onGenerateQuiz = aiViewModel::generatePracticeQuiz,
                                onSaveToNotes = viewModel::addNote
                            )
                        } else if (showVault) {
                            VaultScreen(
                                userEmail = userEmail,
                                userName = userName,
                                securitySettings = securitySettings,
                                notesState = notesState,
                                tasksState = tasksState,
                                flashcardsState = flashcardsState,
                                scoresState = scoresState,
                                classesState = classesState,
                                onToggleBiometric = onToggleBiometric,
                                onToggleRestrictedGames = onToggleRestrictedGames,
                                onLockAppNow = onLockAppNow,
                                onSignOut = onSignOut
                            )
                        } else {
                            when (selectedTab) {
                                0 -> DashboardScreen(
                                    userName = userName,
                                    totalFocusMinutes = securitySettings.totalFocusMinutes,
                                    restrictedArenaLocked = securitySettings.restrictedGamesLockEnabled && !arenaUnlockedInSession,
                                    notesState = notesState,
                                    tasksState = tasksState,
                                    flashcardsState = flashcardsState,
                                    scoresState = scoresState,
                                    classesState = classesState,
                                    onOpenStudyClasses = {
                                        studySubTab = 0
                                        selectedTab = 1
                                    },
                                    onOpenStudyNotes = {
                                        studySubTab = 1
                                        selectedTab = 1
                                    },
                                    onOpenClassManager = {
                                        studySubTab = 2
                                        selectedTab = 1
                                    },
                                    onOpenCalculator = { sub ->
                                        calcSubTab = sub
                                        selectedTab = 2
                                    },
                                    onOpenTool = { sub ->
                                        toolsSubTab = sub
                                        selectedTab = 3
                                    },
                                    onOpenGame = { gameKey ->
                                        requestedGameKey = gameKey
                                        selectedTab = 4
                                    },
                                    onOpenVault = { showVault = true },
                                    onOpenAiTutor = { sub ->
                                        aiTutorSubTab = sub
                                        showAiTutor = true
                                    }
                                )
                                1 -> StudyHubScreen(
                                    selectedTab = studySubTab,
                                    onSelectTab = { studySubTab = it },
                                    notesState = notesState,
                                    classesState = classesState,
                                    onAddNote = viewModel::addNote,
                                    onTogglePin = viewModel::toggleNotePinned,
                                    onDeleteNote = viewModel::deleteNote,
                                    onAddCourseClass = viewModel::addCourseClass,
                                    onUpdateCourseClass = viewModel::updateCourseClass,
                                    onDeleteCourseClass = viewModel::deleteCourseClass,
                                    onQuizScore = viewModel::recordScore,
                                    onQuickNavigate = { target -> selectedTab = target }
                                )
                                2 -> CalculatorsScreen(
                                    selectedTab = calcSubTab,
                                    onSelectTab = { calcSubTab = it }
                                )
                                3 -> ToolsScreen(
                                    selectedTab = toolsSubTab,
                                    onSelectTab = { toolsSubTab = it },
                                    tasksState = tasksState,
                                    flashcardsState = flashcardsState,
                                    totalFocusMinutes = securitySettings.totalFocusMinutes,
                                    onAddFocusMinutes = onAddFocusMinutes,
                                    onAddTask = viewModel::addTask,
                                    onToggleTask = viewModel::toggleTask,
                                    onDeleteTask = viewModel::deleteTask,
                                    onAddFlashcard = viewModel::addFlashcard,
                                    onToggleFlashcardMastered = viewModel::toggleFlashcardMastered,
                                    onDeleteFlashcard = viewModel::deleteFlashcard
                                )
                                4 -> GamesScreen(
                                    restrictedLockEnabled = securitySettings.restrictedGamesLockEnabled,
                                    arenaUnlockedInSession = arenaUnlockedInSession,
                                    onUnlockArenaSession = onUnlockArenaSession,
                                    scoresState = scoresState,
                                    onRecordScore = viewModel::recordScore,
                                    initialGameKey = requestedGameKey,
                                    onInitialGameConsumed = { requestedGameKey = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
