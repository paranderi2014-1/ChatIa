package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.LegalAiService
import com.example.data.ai.LegalTtsPlayer
import com.example.data.local.LegalVectorDatabase
import com.example.data.local.LegalVectorRepository
import com.example.data.preferences.ThemePreferences
import com.example.data.remote.LegalFirestoreRepository
import com.example.data.remote.authStateFlow
import com.example.data.remote.configureAppCheck
import com.example.data.remote.signOutUser
import com.example.ui.ChatViewModel
import com.example.ui.LexiaViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.JudicialCourtsMapScreen
import com.example.ui.screens.OfficialPortalsScreen
import com.example.ui.screens.VectorSearchScreen
import com.example.ui.theme.LexiaPyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class LexiaTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CHAT(R.string.nav_chat, Icons.Filled.Forum, Icons.Outlined.Forum, "nav_tab_chat"),
    VECTOR(R.string.nav_vector, Icons.Filled.ManageSearch, Icons.Outlined.ManageSearch, "nav_tab_vector"),
    PORTALS(R.string.nav_sources, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_tab_portals"),
    COURTS(R.string.nav_courts, Icons.Filled.LocationOn, Icons.Outlined.LocationOn, "nav_tab_courts")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Obligatorio: App Check antes de Compose UI, ViewModels o llamadas Firebase
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        val themePrefs = ThemePreferences(applicationContext)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme by themePrefs.observeDarkTheme(systemDark)
                .collectAsStateWithLifecycle(initialValue = systemDark)
            val scope = rememberCoroutineScope()

            LexiaPyTheme(darkTheme = isDarkTheme) {
                LexiaAppRoot(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        scope.launch {
                            themePrefs.setDarkTheme(!isDarkTheme)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LexiaAppRoot(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onAuthSuccess = { /* AuthStateListener actualiza currentUser automáticamente */ }
        )
    } else {
        key(user.uid) {
            LexiaAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: user.email.orEmpty(),
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LexiaAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LexiaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LexiaViewModel(
                    firestoreRepo = LegalFirestoreRepository(db),
                    vectorRepo = LegalVectorRepository(LegalVectorDatabase.getInstance(app)),
                    aiService = LegalAiService(),
                    ttsPlayer = LegalTtsPlayer(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val chatViewModel: ChatViewModel = viewModel(key = "structured_$currentUserId")
    val structuredUiState by chatViewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(LexiaTab.CHAT) }
    var isStructuredMode by rememberSaveable { mutableStateOf(false) }
    var prefilledChatPrompt by rememberSaveable { mutableStateOf<String?>(null) }

    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val messagesState by viewModel.messagesState.collectAsStateWithLifecycle()
    val savedCitationsState by viewModel.savedCitationsState.collectAsStateWithLifecycle()
    val customDocumentsState by viewModel.customDocumentsState.collectAsStateWithLifecycle()
    val streamingState by viewModel.streamingState.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedFuero by viewModel.selectedFuero.collectAsStateWithLifecycle()
    val vectorSearchState by viewModel.vectorSearchState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    // BackHandler en pestañas secundarias para volver a la pestaña principal de Chat
    BackHandler(enabled = currentTab != LexiaTab.CHAT) {
        currentTab = LexiaTab.CHAT
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalance,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                if (userDisplayName.isNotBlank()) {
                                    Text(
                                        text = userDisplayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = if (isDarkTheme) {
                                    stringResource(R.string.toggle_theme_to_light)
                                } else {
                                    stringResource(R.string.toggle_theme_to_dark)
                                }
                            )
                        }
                        IconButton(
                            onClick = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onBeforeSignOut = { viewModel.stopAllAudio() }
                                )
                            },
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = stringResource(R.string.sign_out)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        LexiaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        LexiaTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize()
                    ) {
                        when (currentTab) {
                            LexiaTab.CHAT -> {
                                ChatScreen(
                                    conversationsState = conversationsState,
                                    activeConversationId = activeConversationId,
                                    messagesState = messagesState,
                                    streamingState = streamingState,
                                    selectedMode = selectedMode,
                                    selectedFuero = selectedFuero,
                                    ttsState = ttsState,
                                    prefilledPrompt = prefilledChatPrompt,
                                    structuredUiState = structuredUiState,
                                    isStructuredMode = isStructuredMode,
                                    onToggleStructuredMode = { isStructuredMode = it },
                                    onSendStructuredPrompt = { prompt ->
                                        chatViewModel.sendLegalQuery(prompt, selectedFuero)
                                    },
                                    onRetryStructured = {
                                        chatViewModel.retryLastQuery(selectedFuero)
                                    },
                                    onClearStructuredConversation = {
                                        chatViewModel.clearConversation()
                                    },
                                    onClearPrefilledPrompt = { prefilledChatPrompt = null },
                                    onSelectMode = viewModel::setMode,
                                    onSelectFuero = viewModel::setFuero,
                                    onSelectConversation = viewModel::selectConversation,
                                    onNewConversation = viewModel::startNewConversation,
                                    onSendPrompt = viewModel::sendChatPrompt,
                                    onToggleTts = viewModel::toggleSpeechForMessage,
                                    onSaveCitation = { title, fuero, srcName, srcUrl, excerpt ->
                                        viewModel.saveCitation(title, fuero, srcName, srcUrl, excerpt)
                                    },
                                    onCopyFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            }

                            LexiaTab.VECTOR -> {
                                VectorSearchScreen(
                                    searchState = vectorSearchState,
                                    savedCitationsState = savedCitationsState,
                                    customDocumentsState = customDocumentsState,
                                    onSearch = viewModel::searchVectorDatabase,
                                    onImportDocument = viewModel::indexCustomDocument,
                                    onAskInChat = { prompt ->
                                        prefilledChatPrompt = prompt
                                        currentTab = LexiaTab.CHAT
                                    },
                                    onSaveCitation = { title, fuero, srcName, srcUrl, excerpt ->
                                        viewModel.saveCitation(title, fuero, srcName, srcUrl, excerpt)
                                    },
                                    onDeleteCitation = viewModel::deleteCitation,
                                    onFeedback = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            }

                            LexiaTab.PORTALS -> {
                                OfficialPortalsScreen(
                                    onConsultPortalInChat = { prompt ->
                                        prefilledChatPrompt = prompt
                                        currentTab = LexiaTab.CHAT
                                    }
                                )
                            }

                            LexiaTab.COURTS -> {
                                JudicialCourtsMapScreen()
                            }
                        }
                    }
                }
            }
        }
    }
}
