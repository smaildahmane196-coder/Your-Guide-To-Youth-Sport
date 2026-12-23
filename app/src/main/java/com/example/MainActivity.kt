package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDestination
import com.example.data.AppStrings
import com.example.ui.AppViewModel
import com.example.ui.components.AiAssistantSheet
import com.example.ui.components.BecharNavigationRail
import com.example.ui.components.BecharTopBar
import com.example.ui.components.FacilityDetailSheet
import com.example.ui.components.FloatingBottomNav
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.FacilitiesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.BecharWhite
import com.example.ui.theme.BecharYouthTheme
import com.example.voice.VoiceHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Enable edge-to-edge display and compose UI.
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            BecharYouthApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun BecharYouthApp(viewModel: AppViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filteredFacilities by viewModel.filteredFacilities.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()

    val isArabic = uiState.isArabic
    val strings = AppStrings.get(isArabic)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val voiceHelper = remember(context) {
        VoiceHelper(
            context = context,
            isArabicProvider = { viewModel.uiState.value.isArabic },
            onListeningChanged = { viewModel.setListening(it) },
            onSpeakingChanged = { viewModel.setSpeaking(it) },
            onSpeechResult = { text, isFinal ->
                if (isFinal) {
                    viewModel.askAi(promptOverride = text, openSheet = true)
                } else {
                    viewModel.updateAiInput(text)
                }
            },
            onSpeechError = { err ->
                val activeStrings = AppStrings.get(viewModel.uiState.value.isArabic)
                viewModel.showFeedback(err ?: activeStrings.aiMicUnavailable)
            }
        )
    }

    DisposableEffect(voiceHelper) {
        onDispose {
            voiceHelper.release()
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeFeedbackMessage()
        }
    }

    if (uiState.destination != AppDestination.HOME) {
        BackHandler {
            viewModel.navigateTo(AppDestination.HOME)
        }
    }

    BecharYouthTheme(isArabic = isArabic) {
        Scaffold(
            containerColor = BecharWhite,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 86.dp)
                )
            }
        ) { _ ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 720.dp
                val bottomPadding = if (isWideScreen) 28.dp else 124.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        BecharNavigationRail(
                            current = uiState.destination,
                            strings = strings,
                            onSelect = { viewModel.navigateTo(it) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .background(BecharWhite)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BecharTopBar(
                                language = uiState.language,
                                strings = strings,
                                onLanguageChange = { viewModel.setLanguage(it) }
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 920.dp)
                            ) {
                                when (uiState.destination) {
                                    AppDestination.HOME -> HomeScreen(
                                        isArabic = isArabic,
                                        strings = strings,
                                        searchQuery = uiState.searchQuery,
                                        selectedCategory = uiState.selectedCategory,
                                        filteredFacilities = filteredFacilities,
                                        favoriteIds = uiState.favoriteIds,
                                        aiQuestionInput = uiState.aiQuestionInput,
                                        aiState = uiState.aiState,
                                        isListening = uiState.isListening,
                                        isSpeaking = uiState.isSpeaking,
                                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                        onCategoryChange = { viewModel.selectCategory(it) },
                                        onQuickFilter = { cat, tag -> viewModel.applyQuickFilter(cat, tag) },
                                        onNavigate = { viewModel.navigateTo(it) },
                                        onFacilityClick = { viewModel.openFacilityDetail(it) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onAiInputChange = { viewModel.updateAiInput(it) },
                                        onAiSend = { override -> viewModel.askAi(override) },
                                        onOpenAiChat = { viewModel.openAssistantSheet() },
                                        onAiRetry = { viewModel.retryLastAiQuestion() },
                                        onStartListening = {
                                            if (!voiceHelper.startListening(isArabic)) {
                                                viewModel.showFeedback(strings.aiMicUnavailable)
                                            }
                                        },
                                        onStopListening = { voiceHelper.stopListening() },
                                        onMicPermissionDenied = { viewModel.showFeedback(strings.aiMicDenied) },
                                        onReadAloud = { text ->
                                            if (!voiceHelper.speak(text, isArabic)) {
                                                viewModel.showFeedback(strings.aiTtsUnavailable)
                                            }
                                        },
                                        onStopAudio = {
                                            voiceHelper.stopSpeaking()
                                            voiceHelper.stopListening()
                                        },
                                        bottomContentPadding = bottomPadding
                                    )

                                    AppDestination.FACILITIES -> FacilitiesScreen(
                                        isArabic = isArabic,
                                        strings = strings,
                                        searchQuery = uiState.searchQuery,
                                        selectedCategory = uiState.selectedCategory,
                                        quickTagFilter = uiState.quickTagFilter,
                                        facilities = filteredFacilities,
                                        favoriteIds = uiState.favoriteIds,
                                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                        onCategoryChange = { viewModel.selectCategory(it) },
                                        onClearFilters = { viewModel.clearFilters() },
                                        onFacilityClick = { viewModel.openFacilityDetail(it) },
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        bottomContentPadding = bottomPadding
                                    )

                                    AppDestination.COURSES -> CoursesScreen(
                                        isArabic = isArabic,
                                        strings = strings,
                                        bottomContentPadding = bottomPadding
                                    )

                                    AppDestination.BOOKINGS -> BookingsScreen(
                                        isArabic = isArabic,
                                        strings = strings,
                                        selectedFacilityId = uiState.bookingFacilityId,
                                        bookings = bookings,
                                        onSelectFacility = { viewModel.selectBookingFacility(it) },
                                        onSaveBooking = { name, phone, facId, date, notes ->
                                            viewModel.saveBooking(name, phone, facId, date, notes)
                                        },
                                        onDeleteBooking = { viewModel.deleteBooking(it) },
                                        bottomContentPadding = bottomPadding
                                    )

                                    AppDestination.PROFILE -> ProfileScreen(
                                        language = uiState.language,
                                        strings = strings,
                                        bookingsCount = bookings.size,
                                        onLanguageChange = { viewModel.setLanguage(it) },
                                        onClearAllBookings = { viewModel.clearAllBookings() },
                                        onOpenAssistantHome = {
                                            viewModel.navigateTo(AppDestination.HOME)
                                            viewModel.openAssistantSheet()
                                        },
                                        bottomContentPadding = bottomPadding
                                    )
                                }
                            }
                        }

                        if (!isWideScreen) {
                            FloatingBottomNav(
                                current = uiState.destination,
                                strings = strings,
                                onSelect = { viewModel.navigateTo(it) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }

        val detailFacility = uiState.selectedFacility
        if (detailFacility != null) {
            FacilityDetailSheet(
                facility = detailFacility,
                isArabic = isArabic,
                strings = strings,
                isFavorite = uiState.favoriteIds.contains(detailFacility.id),
                onToggleFavorite = { viewModel.toggleFavorite(detailFacility.id) },
                onDismiss = { viewModel.dismissFacilityDetail() },
                onBookNow = { viewModel.startBookingFor(detailFacility) }
            )
        }

        if (uiState.isAssistantSheetOpen) {
            AiAssistantSheet(
                isArabic = isArabic,
                strings = strings,
                questionInput = uiState.aiQuestionInput,
                messages = uiState.aiMessages,
                aiState = uiState.aiState,
                isListening = uiState.isListening,
                isSpeaking = uiState.isSpeaking,
                onInputChange = { viewModel.updateAiInput(it) },
                onSend = { override -> viewModel.askAi(override) },
                onRetry = { viewModel.retryLastAiQuestion() },
                onClearChat = { viewModel.clearAiConversation() },
                onStartListening = {
                    if (!voiceHelper.startListening(isArabic)) {
                        viewModel.showFeedback(strings.aiMicUnavailable)
                    }
                },
                onStopListening = { voiceHelper.stopListening() },
                onMicPermissionDenied = { viewModel.showFeedback(strings.aiMicDenied) },
                onReadAloud = { text ->
                    if (!voiceHelper.speak(text, isArabic)) {
                        viewModel.showFeedback(strings.aiTtsUnavailable)
                    }
                },
                onStopAudio = {
                    voiceHelper.stopSpeaking()
                    voiceHelper.stopListening()
                },
                onCopyMessage = { copiedMsg -> viewModel.showFeedback(copiedMsg) },
                onDismiss = { viewModel.closeAssistantSheet() }
            )
        }
    }
}
