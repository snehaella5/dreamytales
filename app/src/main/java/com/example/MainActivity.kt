package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.DreamtaleRepository
import com.example.data.UiState
import com.example.ui.components.DreamAtmosphereSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharactersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.StoryDetailScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.IndigoSurface
import com.example.ui.theme.IrisViolet
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianNight
import com.example.viewmodel.DreamtaleViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class DreamTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    DISCOVER("Discover", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "tab_discover"),
    CODEX("Codex", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "tab_codex"),
    STUDIO("Studio", Icons.Rounded.Brush, Icons.Outlined.Brush, "tab_studio"),
    LIBRARY("Library", Icons.Rounded.Bookmarks, Icons.Outlined.Bookmarks, "tab_library")
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class Detail(val storyId: String) : OverlayRoute
    data class Reader(val storyId: String, val chapter: Int) : OverlayRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DreamtaleRoot()
            }
        }
    }
}

@Composable
private fun DreamtaleRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            DreamtaleMainHost(
                currentUserId = user.uid,
                userName = user.displayName ?: "Dreamer",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun DreamtaleMainHost(
    currentUserId: String,
    userName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: DreamtaleViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DreamtaleViewModel(DreamtaleRepository(db), currentUserId)
            }
        }
    )

    val storiesState by viewModel.storiesState.collectAsStateWithLifecycle()
    val charactersState by viewModel.charactersState.collectAsStateWithLifecycle()
    val panelsState by viewModel.panelsState.collectAsStateWithLifecycle()
    val activeSoundscape by viewModel.activeSoundscape.collectAsStateWithLifecycle()
    val activeAtmosphere by viewModel.activeAtmosphere.collectAsStateWithLifecycle()
    val textScale by viewModel.readerTextScale.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(DreamTab.DISCOVER) }
    var overlayRoute by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var studioStoryId by remember { mutableStateOf<String?>(null) }
    var showAtmosphereSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val stories = (storiesState as? UiState.Success)?.data.orEmpty()
    val characters = (charactersState as? UiState.Success)?.data.orEmpty()
    val panels = (panelsState as? UiState.Success)?.data.orEmpty()

    when (val route = overlayRoute) {
        is OverlayRoute.Reader -> {
            val story = stories.firstOrNull { it.id == route.storyId }
            if (story != null) {
                ReaderScreen(
                    story = story,
                    initialChapter = route.chapter,
                    panels = panels,
                    activeSoundscape = activeSoundscape,
                    activeAtmosphere = activeAtmosphere,
                    textScalePercent = textScale,
                    onOpenAtmosphereSheet = { showAtmosphereSheet = true },
                    onChapterChanged = { viewModel.updateStoryProgress(story, it) },
                    onBack = { overlayRoute = OverlayRoute.Detail(story.id) }
                )
            } else {
                overlayRoute = OverlayRoute.None
            }
        }
        is OverlayRoute.Detail -> {
            val story = stories.firstOrNull { it.id == route.storyId }
            if (story != null) {
                StoryDetailScreen(
                    story = story,
                    onBack = { overlayRoute = OverlayRoute.None },
                    onReadChapter = { ch -> overlayRoute = OverlayRoute.Reader(story.id, ch) },
                    onOpenInStudio = {
                        studioStoryId = story.id
                        overlayRoute = OverlayRoute.None
                        currentTab = DreamTab.STUDIO
                    },
                    onToggleBookmark = { viewModel.toggleBookmark(story) },
                    onToggleLike = { viewModel.toggleLike(story) },
                    onSaveNote = { note -> viewModel.saveReaderNote(story, note) },
                    onDeleteCustomStory = {
                        viewModel.deleteStory(story.id) { overlayRoute = OverlayRoute.None }
                    }
                )
            } else {
                overlayRoute = OverlayRoute.None
            }
        }
        OverlayRoute.None -> {
            Scaffold(
                containerColor = ObsidianNight,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MidnightNavy,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        DreamTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(tab.tag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IrisViolet,
                                    selectedTextColor = IrisViolet,
                                    indicatorColor = IndigoSurface,
                                    unselectedIconColor = MistLavender,
                                    unselectedTextColor = MistLavender
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianNight)
                        .padding(innerPadding)
                ) {
                    if (storiesState is UiState.Loading && stories.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = IrisViolet)
                        }
                    } else if (storiesState is UiState.Error && stories.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (storiesState as UiState.Error).message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                            when (tab) {
                                DreamTab.DISCOVER -> HomeScreen(
                                    stories = stories,
                                    activeSoundscape = activeSoundscape,
                                    activeAtmosphere = activeAtmosphere,
                                    onOpenSoundscape = { showAtmosphereSheet = true },
                                    onStoryClick = { overlayRoute = OverlayRoute.Detail(it.id) },
                                    onReadStory = { overlayRoute = OverlayRoute.Reader(it.id, it.currentChapter.toInt().coerceAtLeast(1)) },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onOpenStudio = { currentTab = DreamTab.STUDIO }
                                )
                                DreamTab.CODEX -> CharactersScreen(
                                    characters = characters,
                                    onSaveCharacter = { char, isNew -> viewModel.saveCharacter(char, isNew) },
                                    onDeleteCharacter = { viewModel.deleteCharacter(it) }
                                )
                                DreamTab.STUDIO -> StudioScreen(
                                    panels = panels,
                                    stories = stories,
                                    characters = characters,
                                    preferredStoryId = studioStoryId,
                                    onSavePanel = { panel, isNew -> viewModel.savePanel(panel, isNew) },
                                    onDeletePanel = { viewModel.deletePanel(it) }
                                )
                                DreamTab.LIBRARY -> LibraryScreen(
                                    stories = stories,
                                    characterCount = characters.size,
                                    panelCount = panels.size,
                                    activeSoundscape = activeSoundscape,
                                    userName = userName,
                                    userEmail = userEmail,
                                    onStoryClick = { overlayRoute = OverlayRoute.Detail(it.id) },
                                    onOpenAtmosphereSheet = { showAtmosphereSheet = true },
                                    onCreateStory = { t, a, s, g, c, atm, ch ->
                                        viewModel.createStory(t, a, s, g, c, atm, ch)
                                    },
                                    onSignOut = {
                                        viewModel.stopAudioForSignOut()
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAtmosphereSheet) {
        DreamAtmosphereSheet(
            soundscapeMode = activeSoundscape,
            atmosphereMode = activeAtmosphere,
            textScalePercent = textScale,
            onSelectSoundscape = { viewModel.setSoundscape(it) },
            onSelectAtmosphere = { viewModel.setAtmosphere(it) },
            onChangeTextScale = { viewModel.setReaderTextScale(it) },
            onDismiss = { showAtmosphereSheet = false }
        )
    }
}
