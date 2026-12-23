package com.example.ui

import android.app.Application
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiAssistantRepository
import com.example.ai.FirebaseAiAssistantRepository
import com.example.data.AppDestination
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.AppStrings
import com.example.data.BecharGuideData
import com.example.data.Facility
import com.example.data.FacilityCategory
import com.example.data.local.AppDatabase
import com.example.data.local.BookingEntity
import com.example.data.local.BookingRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AppViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

data class MainUiState(
    val language: AppLanguage = AppLanguage.AR,
    val destination: AppDestination = AppDestination.HOME,
    val searchQuery: String = "",
    val selectedCategory: FacilityCategory = FacilityCategory.ALL,
    val quickTagFilter: String? = null,
    val selectedFacility: Facility? = null,
    val bookingFacilityId: String = BecharGuideData.facilities.first().id,
    val aiQuestionInput: String = "",
    val aiState: AiUiState = AiUiState.Idle,
    val aiMessages: List<AiChatMessage> = emptyList(),
    val isAssistantSheetOpen: Boolean = false,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val lastQuestion: String = "",
    val feedbackMessage: String? = null,
    val favoriteIds: Set<String> = emptySet()
) {
    val isArabic: Boolean get() = language.isArabic
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val bookingRepository = BookingRepository(AppDatabase.getInstance(application).bookingDao())
    private val aiRepository: AiAssistantRepository = FirebaseAiAssistantRepository()
    private val analytics: FirebaseAnalytics? by lazy {
        runCatching { Firebase.analytics }.getOrNull()
    }

    private fun logAnalyticsEvent(eventName: String, vararg params: Pair<String, String>) {
        try {
            val bundle = Bundle().apply {
                params.forEach { (key, value) -> putString(key, value) }
            }
            analytics?.logEvent(eventName, bundle)
        } catch (e: Exception) {
            Log.w(TAG, "Analytics event skipped: $eventName", e)
        }
    }

    private val _uiState = MutableStateFlow(
        MainUiState(
            language = prefs.loadLanguage(),
            favoriteIds = prefs.loadFavorites()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val bookings: StateFlow<List<BookingEntity>> = bookingRepository.bookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val filteredFacilities: StateFlow<List<Facility>> = _uiState
        .combine(MutableStateFlow(BecharGuideData.facilities)) { state, all ->
            filterFacilities(all, state.searchQuery, state.selectedCategory, state.quickTagFilter)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = BecharGuideData.facilities
        )

    private val conversationHistory = mutableListOf<Content>()
    private var aiJob: Job? = null
    private var messageCounter = 0L

    private fun nextMsgId(): String = "msg_${++messageCounter}_${System.currentTimeMillis()}"

    private fun filterFacilities(
        all: List<Facility>,
        query: String,
        category: FacilityCategory,
        tagFilter: String?
    ): List<Facility> {
        val trimmed = query.trim().lowercase()
        return all.filter { facility ->
            val categoryMatch = category == FacilityCategory.ALL || facility.category == category
            val tagMatch = tagFilter == null || facility.tags.any {
                it.equals(tagFilter, ignoreCase = true)
            } || facility.category.id.equals(tagFilter, ignoreCase = true)
            val queryMatch = trimmed.isEmpty() ||
                facility.nameAr.lowercase().contains(trimmed) ||
                facility.nameEn.lowercase().contains(trimmed) ||
                facility.municipalityAr.lowercase().contains(trimmed) ||
                facility.municipalityEn.lowercase().contains(trimmed) ||
                facility.descriptionAr.lowercase().contains(trimmed) ||
                facility.descriptionEn.lowercase().contains(trimmed) ||
                facility.activitiesAr.any { it.lowercase().contains(trimmed) } ||
                facility.activitiesEn.any { it.lowercase().contains(trimmed) } ||
                facility.category.labelEn.lowercase().contains(trimmed) ||
                facility.category.labelAr.lowercase().contains(trimmed)
            categoryMatch && tagMatch && queryMatch
        }
    }

    fun setLanguage(language: AppLanguage) {
        prefs.saveLanguage(language)
        _uiState.value = _uiState.value.copy(language = language)
    }

    fun toggleFavorite(facilityId: String) {
        val current = _uiState.value.favoriteIds
        val updated = if (current.contains(facilityId)) current - facilityId else current + facilityId
        prefs.saveFavorites(updated)
        _uiState.value = _uiState.value.copy(favoriteIds = updated)
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.value = _uiState.value.copy(destination = destination)
        logAnalyticsEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            FirebaseAnalytics.Param.SCREEN_NAME to destination.name
        )
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: FacilityCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category, quickTagFilter = null)
    }

    fun applyQuickFilter(category: FacilityCategory = FacilityCategory.ALL, tag: String? = null) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category,
            quickTagFilter = tag,
            searchQuery = "",
            destination = AppDestination.FACILITIES
        )
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            selectedCategory = FacilityCategory.ALL,
            quickTagFilter = null
        )
    }

    fun openFacilityDetail(facility: Facility) {
        _uiState.value = _uiState.value.copy(selectedFacility = facility)
        logAnalyticsEvent(
            FirebaseAnalytics.Event.SELECT_ITEM,
            FirebaseAnalytics.Param.ITEM_ID to facility.id,
            FirebaseAnalytics.Param.ITEM_CATEGORY to facility.category.id
        )
    }

    fun dismissFacilityDetail() {
        _uiState.value = _uiState.value.copy(selectedFacility = null)
    }

    fun startBookingFor(facility: Facility) {
        _uiState.value = _uiState.value.copy(
            bookingFacilityId = facility.id,
            selectedFacility = null,
            destination = AppDestination.BOOKINGS
        )
    }

    fun selectBookingFacility(facilityId: String) {
        _uiState.value = _uiState.value.copy(bookingFacilityId = facilityId)
    }

    fun saveBooking(fullName: String, phone: String, facilityId: String, date: String, notes: String) {
        val strings = AppStrings.get(_uiState.value.isArabic)
        val facility = BecharGuideData.facilities.firstOrNull { it.id == facilityId }
        if (fullName.isBlank() || phone.isBlank() || date.isBlank() || facility == null) {
            _uiState.value = _uiState.value.copy(feedbackMessage = strings.validationError)
            return
        }
        viewModelScope.launch {
            bookingRepository.saveBooking(
                BookingEntity(
                    fullName = fullName.trim(),
                    phone = phone.trim(),
                    facilityId = facility.id,
                    facilityNameAr = facility.nameAr,
                    facilityNameEn = facility.nameEn,
                    bookingDate = date.trim(),
                    notes = notes.trim()
                )
            )
            _uiState.value = _uiState.value.copy(feedbackMessage = strings.bookingSaved)
            logAnalyticsEvent(
                "booking_saved",
                FirebaseAnalytics.Param.ITEM_ID to facility.id
            )
        }
    }

    fun deleteBooking(id: Long) {
        viewModelScope.launch {
            bookingRepository.deleteBooking(id)
        }
    }

    fun clearAllBookings() {
        val strings = AppStrings.get(_uiState.value.isArabic)
        viewModelScope.launch {
            bookingRepository.clearAll()
            _uiState.value = _uiState.value.copy(feedbackMessage = strings.bookingsCleared)
        }
    }

    fun consumeFeedbackMessage() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }

    fun showFeedback(message: String) {
        _uiState.value = _uiState.value.copy(feedbackMessage = message)
    }

    fun updateAiInput(text: String) {
        _uiState.value = _uiState.value.copy(aiQuestionInput = text)
    }

    fun setListening(listening: Boolean) {
        _uiState.value = _uiState.value.copy(isListening = listening)
    }

    fun setSpeaking(speaking: Boolean) {
        _uiState.value = _uiState.value.copy(isSpeaking = speaking)
    }

    fun openAssistantSheet() {
        _uiState.value = _uiState.value.copy(isAssistantSheetOpen = true)
        logAnalyticsEvent("ai_assistant_opened")
    }

    fun closeAssistantSheet() {
        _uiState.value = _uiState.value.copy(isAssistantSheetOpen = false)
    }

    fun clearAiConversation() {
        aiJob?.cancel()
        aiJob = null
        conversationHistory.clear()
        _uiState.value = _uiState.value.copy(
            aiMessages = emptyList(),
            aiState = AiUiState.Idle,
            aiQuestionInput = "",
            lastQuestion = ""
        )
    }

    fun askAi(promptOverride: String? = null, openSheet: Boolean = false) {
        val currentState = _uiState.value
        val prompt = (promptOverride ?: currentState.aiQuestionInput).trim()
        if (prompt.isEmpty()) return

        aiJob?.cancel()

        val userMsg = AiChatMessage(
            id = nextMsgId(),
            isUser = true,
            text = prompt
        )
        // Avoid duplicating the exact same trailing user message when retrying after an error
        val existingMessages = currentState.aiMessages
        val updatedMessages = if (currentState.aiState is AiUiState.Error &&
            existingMessages.lastOrNull()?.let { it.isUser && it.text == prompt } == true
        ) {
            existingMessages
        } else {
            existingMessages + userMsg
        }

        _uiState.value = currentState.copy(
            aiQuestionInput = if (promptOverride != null) currentState.aiQuestionInput else "",
            lastQuestion = prompt,
            aiMessages = updatedMessages,
            aiState = AiUiState.Loading,
            isAssistantSheetOpen = currentState.isAssistantSheetOpen || openSheet
        )

        val historySnapshot = conversationHistory.toList()
        val isArabic = currentState.isArabic

        aiJob = viewModelScope.launch {
            try {
                val reply = aiRepository.streamReply(
                    question = prompt,
                    history = historySnapshot,
                    isArabic = isArabic,
                    onChunk = { accumulated ->
                        _uiState.value = _uiState.value.copy(
                            aiState = AiUiState.Streaming(accumulated)
                        )
                    }
                )
                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(prompt) })
                    conversationHistory.add(content("model") { text(reply) })
                    while (conversationHistory.size > 12) {
                        conversationHistory.removeAt(0)
                    }
                    val aiMsg = AiChatMessage(
                        id = nextMsgId(),
                        isUser = false,
                        text = reply
                    )
                    _uiState.value = _uiState.value.copy(
                        aiMessages = _uiState.value.aiMessages + aiMsg,
                        aiState = AiUiState.Success(reply)
                    )
                } else {
                    val emptyMsg = if (isArabic) {
                        "لم يتم إرجاع إجابة من المساعد الذكي. يرجى المحاولة مرة أخرى."
                    } else {
                        "The assistant returned an empty response. Please try again."
                    }
                    _uiState.value = _uiState.value.copy(aiState = AiUiState.Error(emptyMsg))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                val timeoutMsg = if (isArabic) {
                    "انتهت مهلة الاتصال بالمساعد الذكي. يرجى التحقق من الإنترنت والمحاولة مرة أخرى."
                } else {
                    "Assistant request timed out. Please check your connection and try again."
                }
                _uiState.value = _uiState.value.copy(aiState = AiUiState.Error(timeoutMsg))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _uiState.value = _uiState.value.copy(
                    aiState = AiUiState.Error(formatAiError(e, isArabic))
                )
            }
        }
    }

    fun retryLastAiQuestion() {
        val last = _uiState.value.lastQuestion
        if (last.isNotBlank()) {
            askAi(last)
        }
    }

    private fun formatAiError(e: Exception, isArabic: Boolean): String {
        val raw = e.localizedMessage ?: e.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            "not initialized" in lower || "firebaseapp" in lower -> {
                if (isArabic) {
                    "لم يتم تضمين إعدادات Firebase (google-services.json) في نسخة التطبيق هذه. يرجى تحميل الـ APK مباشرةً من AI Studio أو إضافة app/google-services.json في مستودع GitHub قبل البناء."
                } else {
                    "Firebase config (google-services.json) was not packaged in this build. Export the APK from AI Studio or add app/google-services.json before building."
                }
            }
            "app check" in lower || "attestation" in lower || "403" in lower -> {
                if (isArabic) {
                    "فشل التحقق الأمني (App Check 403). تأكد من تشغيل التطبيق عبر المعاينة الرسمية أو بنسخة Release الموقّعة بالإنترنت."
                } else {
                    "App Check verification failed (403). Please run from the official preview or a signed Release build."
                }
            }
            "unable to resolve host" in lower || "network" in lower || "connect" in lower || "timeout" in lower -> {
                if (isArabic) {
                    "تعذر الاتصال بالإنترنت. يرجى التأكد من الشبكة والمحاولة مرة أخرى."
                } else {
                    "Network unavailable. Please check your internet connection and retry."
                }
            }
            else -> {
                if (isArabic) {
                    "تعذر الحصول على رد من المساعد الذكي: ${raw.ifBlank { "خطأ غير متوقع" }}"
                } else {
                    raw.ifBlank { "Failed to reach the Smart Assistant." }
                }
            }
        }
    }
}
