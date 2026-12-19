package com.example

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.appcheck.safeFirebaseAuth
import com.example.core.appcheck.safeFirestore
import com.example.core.auth.attemptAutoSignIn
import com.example.core.auth.signOutUser
import com.example.core.localization.AppStringsProvider
import com.example.core.preferences.UserPreferencesRepository
import com.example.data.repository.FirestoreUserRepository
import com.example.data.repository.LegalAiRepository
import com.example.data.sample.SampleLegalCatalog
import com.example.ui.components.AccountAuthDialog
import com.example.ui.components.DisclaimerDialog
import com.example.ui.components.FeedbackDialog
import com.example.ui.screens.AmendmentsScreen
import com.example.ui.screens.CategoriesGridScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DocumentDetailScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.LibraryTabFilter
import com.example.ui.viewmodel.LibraryViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.auth.FirebaseAuth

private object Routes {
    const val CHAT = "chat"
    const val CATEGORIES = "categories"
    const val LIBRARY = "library"
    const val AMENDMENTS = "amendments"
    const val DETAIL = "detail/{docId}"
    const val PDF = "pdf/{docId}"
}

@Composable
fun BharatLegalApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }

    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth?.currentUser) }
    DisposableEffect(firebaseAuth) {
        val auth = firebaseAuth ?: return@DisposableEffect onDispose { }
        val listener = FirebaseAuth.AuthStateListener { updatedAuth ->
            currentUser = updatedAuth.currentUser
        }
        runCatching { auth.addAuthStateListener(listener) }
        onDispose { runCatching { auth.removeAuthStateListener(listener) } }
    }

    LaunchedEffect(firebaseAuth, credentialManager) {
        val auth = firebaseAuth ?: return@LaunchedEffect
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = auth.currentUser },
            onUnauthenticated = { /* Guest mode allowed */ },
            scope = scope
        )
    }

    val userKey = currentUser?.uid ?: "guest"

    key(userKey) {
        val mainViewModel: MainViewModel = viewModel(
            key = "main_$userKey",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = safeFirestore(app)
                    val auth = safeFirebaseAuth(app)
                    val effectiveUserId = if (db != null) currentUser?.uid else null
                    MainViewModel(
                        preferencesRepository = UserPreferencesRepository(app),
                        firestoreRepository = FirestoreUserRepository(db, auth),
                        currentUserId = effectiveUserId
                    )
                }
            }
        )

        val chatViewModel: ChatViewModel = viewModel(
            key = "chat_$userKey",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = safeFirestore(app)
                    val auth = safeFirebaseAuth(app)
                    val effectiveUserId = if (db != null) currentUser?.uid else null
                    ChatViewModel(
                        aiRepository = LegalAiRepository(),
                        preferencesRepository = UserPreferencesRepository(app),
                        firestoreRepository = FirestoreUserRepository(db, auth),
                        currentUserId = effectiveUserId
                    )
                }
            }
        )

        val libraryViewModel: LibraryViewModel = viewModel(
            key = "library_$userKey",
            factory = viewModelFactory {
                initializer { LibraryViewModel() }
            }
        )

        val language by mainViewModel.language.collectAsStateWithLifecycle()
        val disclaimerSeen by mainViewModel.disclaimerSeen.collectAsStateWithLifecycle()
        val bookmarksState by mainViewModel.bookmarkedDocumentIds.collectAsStateWithLifecycle()
        val feedbackState by mainViewModel.feedbackState.collectAsStateWithLifecycle()
        val bookmarkError by mainViewModel.bookmarkError.collectAsStateWithLifecycle()

        val libraryState by libraryViewModel.uiState.collectAsStateWithLifecycle(
            initialValue = com.example.ui.viewmodel.LibraryUiState()
        )
        val chatMessages by chatViewModel.messages.collectAsStateWithLifecycle()
        val chatSessionsState by chatViewModel.sessions.collectAsStateWithLifecycle()
        val activeSessionId by chatViewModel.activeSessionId.collectAsStateWithLifecycle()
        val aiState by chatViewModel.aiState.collectAsStateWithLifecycle()

        val strings = AppStringsProvider.get(language)
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        var pendingAiPrompt by remember { mutableStateOf<String?>(null) }
        var showDisclaimerDialog by remember { mutableStateOf(false) }
        var showAccountDialog by remember { mutableStateOf(false) }
        var feedbackRelatedDocId by remember { mutableStateOf<String?>(null) }
        var showFeedbackDialog by remember { mutableStateOf(false) }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(disclaimerSeen) {
            if (!disclaimerSeen) {
                showDisclaimerDialog = true
            }
        }

        LaunchedEffect(bookmarkError) {
            val msg = bookmarkError
            if (msg != null) {
                snackbarHostState.showSnackbar(msg)
                mainViewModel.clearBookmarkError()
            }
        }

        val navigateTopLevel: (String) -> Unit = { route ->
            runCatching {
                val startDestId = navController.graph.findStartDestination().id
                navController.navigate(route) {
                    popUpTo(startDestId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }.onFailure {
                runCatching { navController.navigate(route) { launchSingleTop = true } }
            }
        }

        val openAiWithPrompt: (String?) -> Unit = { prompt ->
            if (!prompt.isNullOrBlank()) {
                chatViewModel.startNewChat()
                pendingAiPrompt = prompt
            }
            navigateTopLevel(Routes.CHAT)
        }

        val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        val showBottomNav = !isImeVisible && (currentRoute == Routes.CHAT || currentRoute == Routes.CATEGORIES)
        val scaffoldInsets = if (currentRoute == Routes.CHAT) {
            // Avoid stacking navigationBars inset under ChatScreen's imePadding(); bottomBar handles nav bar when closed.
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        } else {
            WindowInsets.safeDrawing
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = scaffoldInsets,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomNav) {
                    MinimalTwoTabBottomBar(
                        isChatSelected = currentRoute == Routes.CHAT,
                        isCategoriesSelected = currentRoute == Routes.CATEGORIES,
                        homeLabel = strings.navHome,
                        categoriesLabel = strings.quickModulesTitle,
                        onSelectChat = { navigateTopLevel(Routes.CHAT) },
                        onSelectCategories = { navigateTopLevel(Routes.CATEGORIES) }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.CHAT,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                // Tab 1: Home Icon -> Minimalist AI Chat Screen (Default Active Tab)
                composable(Routes.CHAT) {
                    ChatScreen(
                        strings = strings,
                        currentLanguage = language,
                        currentUser = currentUser,
                        messages = chatMessages,
                        sessionsState = chatSessionsState,
                        activeSessionId = activeSessionId,
                        aiState = aiState,
                        initialPrompt = pendingAiPrompt,
                        onConsumeInitialPrompt = { pendingAiPrompt = null },
                        onSelectLanguage = mainViewModel::setLanguage,
                        onSendMessage = { prompt -> chatViewModel.sendMessage(prompt, language) },
                        onNewChat = chatViewModel::startNewChat,
                        onSelectSession = chatViewModel::selectSession,
                        onDeleteSession = chatViewModel::deleteSession,
                        onOpenAccount = { showAccountDialog = true },
                        onOpenFeedback = {
                            feedbackRelatedDocId = null
                            mainViewModel.resetFeedbackState()
                            showFeedbackDialog = true
                        },
                        onOpenDisclaimer = { showDisclaimerDialog = true },
                        onSignOut = {
                            signOutUser(credentialManager, scope, context) {
                                currentUser = null
                            }
                        }
                    )
                }

                // Tab 2: 4-Dots / Grid Icon -> All Legal Categories & Features Grid
                composable(Routes.CATEGORIES) {
                    CategoriesGridScreen(
                        strings = strings,
                        onAskAiPrompt = openAiWithPrompt,
                        onOpenLibraryTab = { tab: LibraryTabFilter ->
                            libraryViewModel.updateSearchQuery("")
                            libraryViewModel.selectTab(tab)
                            navController.navigate(Routes.LIBRARY)
                        },
                        onOpenAmendments = { navController.navigate(Routes.AMENDMENTS) },
                        onOpenDisclaimer = { showDisclaimerDialog = true }
                    )
                }

                composable(Routes.LIBRARY) {
                    LibraryScreen(
                        state = libraryState,
                        language = language,
                        strings = strings,
                        bookmarksState = bookmarksState,
                        onSelectTab = libraryViewModel::selectTab,
                        onSearchChange = libraryViewModel::updateSearchQuery,
                        onSelectStateOrUt = libraryViewModel::selectStateOrUt,
                        onSelectHighCourt = libraryViewModel::selectHighCourt,
                        onSelectOtherCourt = libraryViewModel::selectOtherCourt,
                        onOpenDocument = { doc -> navController.navigate("detail/${doc.id}") },
                        onOpenPdf = { doc -> navController.navigate("pdf/${doc.id}") },
                        onToggleBookmark = { doc -> mainViewModel.toggleBookmark(doc, language) },
                        onAskAiAbout = openAiWithPrompt,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.AMENDMENTS) {
                    AmendmentsScreen(
                        amendments = libraryState.amendments,
                        language = language,
                        strings = strings,
                        onOpenLinkedDocument = { docId -> navController.navigate("detail/$docId") },
                        onAskAiAboutAmendment = openAiWithPrompt,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument("docId") { type = NavType.StringType })
                ) { entry ->
                    val docId = entry.arguments?.getString("docId").orEmpty()
                    val doc = SampleLegalCatalog.findDocumentById(docId)
                    val bookmarkedIds = (bookmarksState as? CloudUiState.Success)?.data ?: emptySet()
                    if (doc != null) {
                        DocumentDetailScreen(
                            document = doc,
                            language = language,
                            strings = strings,
                            isBookmarked = doc.id in bookmarkedIds,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { mainViewModel.toggleBookmark(doc, language) },
                            onOpenPdf = { navController.navigate("pdf/${doc.id}") },
                            onAskAi = openAiWithPrompt,
                            onReportFeedback = {
                                feedbackRelatedDocId = doc.id
                                mainViewModel.resetFeedbackState()
                                showFeedbackDialog = true
                            },
                            onOpenDisclaimer = { showDisclaimerDialog = true }
                        )
                    }
                }

                composable(
                    route = Routes.PDF,
                    arguments = listOf(navArgument("docId") { type = NavType.StringType })
                ) { entry ->
                    val docId = entry.arguments?.getString("docId").orEmpty()
                    val doc = SampleLegalCatalog.findDocumentById(docId)
                    if (doc != null) {
                        PdfViewerScreen(
                            document = doc,
                            language = language,
                            strings = strings,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (showDisclaimerDialog) {
            DisclaimerDialog(
                strings = strings,
                onDismiss = {
                    showDisclaimerDialog = false
                    mainViewModel.acknowledgeDisclaimer()
                }
            )
        }

        if (showAccountDialog) {
            AccountAuthDialog(
                user = currentUser,
                strings = strings,
                currentLanguage = language,
                onSelectLanguage = mainViewModel::setLanguage,
                onSignOut = {
                    signOutUser(credentialManager, scope, context) {
                        currentUser = null
                    }
                },
                onOpenFeedback = {
                    feedbackRelatedDocId = null
                    mainViewModel.resetFeedbackState()
                    showFeedbackDialog = true
                },
                onOpenDisclaimer = { showDisclaimerDialog = true },
                onDismiss = { showAccountDialog = false }
            )
        }

        if (showFeedbackDialog) {
            FeedbackDialog(
                user = currentUser,
                language = language,
                strings = strings,
                relatedDocId = feedbackRelatedDocId,
                feedbackState = feedbackState,
                onSubmit = { cat, subj, details ->
                    mainViewModel.submitFeedback(
                        category = cat,
                        subject = subj,
                        details = details,
                        relatedDocId = feedbackRelatedDocId,
                        language = language
                    )
                },
                onDismiss = {
                    showFeedbackDialog = false
                    mainViewModel.resetFeedbackState()
                }
            )
        }
    }
}

@Composable
private fun MinimalTwoTabBottomBar(
    isChatSelected: Boolean,
    isCategoriesSelected: Boolean,
    homeLabel: String,
    categoriesLabel: String,
    onSelectChat: () -> Unit,
    onSelectCategories: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(36.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularNavButton(
                    selected = isChatSelected,
                    icon = if (isChatSelected) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = homeLabel,
                    testTag = "nav_chat",
                    onClick = onSelectChat
                )
                CircularNavButton(
                    selected = isCategoriesSelected,
                    icon = if (isCategoriesSelected) Icons.Filled.GridView else Icons.Outlined.GridView,
                    contentDescription = categoriesLabel,
                    testTag = "nav_categories",
                    onClick = onSelectCategories
                )
            }
        }
    }
}

@Composable
private fun CircularNavButton(
    selected: Boolean,
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "nav_btn_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "nav_btn_tint"
    )
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
        } else {
            null
        },
        modifier = Modifier
            .size(52.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
