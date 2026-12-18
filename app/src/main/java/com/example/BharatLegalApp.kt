package com.example

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
import com.example.core.auth.attemptAutoSignIn
import com.example.core.auth.authStateFlow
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
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DocumentDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.CloudUiState
import com.example.ui.viewmodel.LibraryTabFilter
import com.example.ui.viewmodel.LibraryViewModel
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private object Routes {
    const val HOME = "home"
    const val CHAT = "chat"
    const val LIBRARY = "library"
    const val AMENDMENTS = "amendments"
    const val DETAIL = "detail/{docId}"
    const val PDF = "pdf/{docId}"
}

@Composable
fun BharatLegalApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = com.google.firebase.auth.FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Attempt silent Credential Manager auto sign-in once at startup; guests continue seamlessly if unauthenticated
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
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
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    MainViewModel(
                        preferencesRepository = UserPreferencesRepository(app),
                        firestoreRepository = FirestoreUserRepository(db),
                        currentUserId = currentUser?.uid
                    )
                }
            }
        )

        val chatViewModel: ChatViewModel = viewModel(
            key = "chat_$userKey",
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY])
                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                    ChatViewModel(
                        aiRepository = LegalAiRepository(),
                        preferencesRepository = UserPreferencesRepository(app),
                        firestoreRepository = FirestoreUserRepository(db),
                        currentUserId = currentUser?.uid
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
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val openAiWithPrompt: (String?) -> Unit = { prompt ->
            if (!prompt.isNullOrBlank()) {
                chatViewModel.startNewChat()
                pendingAiPrompt = prompt
            }
            navigateTopLevel(Routes.CHAT)
        }

        val showBottomOrRailNav = currentRoute in setOf(
            Routes.HOME, Routes.CHAT, Routes.LIBRARY, Routes.AMENDMENTS
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomOrRailNav && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == Routes.HOME,
                                onClick = { navigateTopLevel(Routes.HOME) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                        contentDescription = strings.navHome
                                    )
                                },
                                label = { Text(strings.navHome, maxLines = 1) },
                                modifier = Modifier.testTag("nav_home")
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.CHAT,
                                onClick = { navigateTopLevel(Routes.CHAT) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.CHAT) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                        contentDescription = strings.navAiChat
                                    )
                                },
                                label = { Text(strings.navAiChat, maxLines = 1) },
                                modifier = Modifier.testTag("nav_chat")
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.LIBRARY,
                                onClick = { navigateTopLevel(Routes.LIBRARY) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.LIBRARY) Icons.AutoMirrored.Filled.LibraryBooks else Icons.AutoMirrored.Outlined.LibraryBooks,
                                        contentDescription = strings.navLibrary
                                    )
                                },
                                label = { Text(strings.navLibrary, maxLines = 1) },
                                modifier = Modifier.testTag("nav_library")
                            )
                            NavigationBarItem(
                                selected = currentRoute == Routes.AMENDMENTS,
                                onClick = { navigateTopLevel(Routes.AMENDMENTS) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.AMENDMENTS) Icons.Filled.HistoryEdu else Icons.Outlined.HistoryEdu,
                                        contentDescription = strings.navAmendments
                                    )
                                },
                                label = { Text(strings.navAmendments, maxLines = 1) },
                                modifier = Modifier.testTag("nav_amendments")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showBottomOrRailNav && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            NavigationRailItem(
                                selected = currentRoute == Routes.HOME,
                                onClick = { navigateTopLevel(Routes.HOME) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                        contentDescription = strings.navHome
                                    )
                                },
                                label = { Text(strings.navHome) }
                            )
                            NavigationRailItem(
                                selected = currentRoute == Routes.CHAT,
                                onClick = { navigateTopLevel(Routes.CHAT) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.CHAT) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                                        contentDescription = strings.navAiChat
                                    )
                                },
                                label = { Text(strings.navAiChat) }
                            )
                            NavigationRailItem(
                                selected = currentRoute == Routes.LIBRARY,
                                onClick = { navigateTopLevel(Routes.LIBRARY) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.LIBRARY) Icons.AutoMirrored.Filled.LibraryBooks else Icons.AutoMirrored.Outlined.LibraryBooks,
                                        contentDescription = strings.navLibrary
                                    )
                                },
                                label = { Text(strings.navLibrary) }
                            )
                            NavigationRailItem(
                                selected = currentRoute == Routes.AMENDMENTS,
                                onClick = { navigateTopLevel(Routes.AMENDMENTS) },
                                icon = {
                                    Icon(
                                        if (currentRoute == Routes.AMENDMENTS) Icons.Filled.HistoryEdu else Icons.Outlined.HistoryEdu,
                                        contentDescription = strings.navAmendments
                                    )
                                },
                                label = { Text(strings.navAmendments) }
                            )
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                strings = strings,
                                currentLanguage = language,
                                currentUser = currentUser,
                                onSelectLanguage = mainViewModel::setLanguage,
                                onOpenAccount = { showAccountDialog = true },
                                onOpenFeedback = {
                                    feedbackRelatedDocId = null
                                    mainViewModel.resetFeedbackState()
                                    showFeedbackDialog = true
                                },
                                onOpenDisclaimer = { showDisclaimerDialog = true },
                                onOpenAiChat = openAiWithPrompt,
                                onOpenLibraryTab = { tab: LibraryTabFilter ->
                                    libraryViewModel.selectTab(tab)
                                    navigateTopLevel(Routes.LIBRARY)
                                },
                                onOpenAmendments = { navigateTopLevel(Routes.AMENDMENTS) }
                            )
                        }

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
                                onAskAiAbout = openAiWithPrompt
                            )
                        }

                        composable(Routes.AMENDMENTS) {
                            AmendmentsScreen(
                                amendments = libraryState.amendments,
                                language = language,
                                strings = strings,
                                onOpenLinkedDocument = { docId -> navController.navigate("detail/$docId") },
                                onAskAiAboutAmendment = openAiWithPrompt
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
                    signOutUser(credentialManager, scope) {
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
