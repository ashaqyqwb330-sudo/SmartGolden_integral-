package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GoldenRepository
import com.example.engine.FoundryMergerEngine
import com.example.engine.GoldenExportEngine
import com.example.engine.GoldenSanitizer
import com.example.engine.VisualDescriptionsExtractor
import com.example.model.ChatSessionEntity
import com.example.model.FullChatSession
import com.example.model.MergedBookEntity
import com.example.model.VisualDescriptionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GoldenNavTab(val titleAr: String, val iconName: String) {
    CHAT_EXPLORER("المحادثات", "Chat"),
    EXTRACTION_ENGINE("محرك الاستخراج", "Engineering"),
    VISUAL_INTELLIGENCE("الوسائط البصرية", "Image"),
    FOUNDRY_MERGER("صهر الكتب", "AutoStories"),
    PUBLISHING_EXPORT("النشر والتصدير", "Share"),
    STORAGE_SERVER("الخادم والتخزين", "Folder")
}

data class GoldenUiState(
    val currentTab: GoldenNavTab = GoldenNavTab.CHAT_EXPLORER,
    val selectedSessionId: String? = null,
    val selectedFullSession: FullChatSession? = null,
    val selectedMergedBook: MergedBookEntity? = null,
    val searchQuery: String = "",
    val activeComponentFilter: String = "ALL",
    val activeVisualStatusFilter: String = "ALL",
    val isImportDialogOpen: Boolean = false,
    val isExportDialogOpen: Boolean = false,
    val exportDialogContent: String = "",
    val exportDialogFormat: String = "HTML",
    val isCompanionDialogOpen: Boolean = false,
    val activeCompanionPrompt: String = "",
    val statusMessage: String? = null,
    val isProcessing: Boolean = false,
    val expandedThinkingMessageIds: Set<String> = emptySet(),
    val totalProcessedUnits: Int = 0
)

class GoldenPlatformViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GoldenRepository = GoldenRepository(AppDatabase.getInstance(application))

    private val _uiState = MutableStateFlow(GoldenUiState())
    val uiState: StateFlow<GoldenUiState> = _uiState.asStateFlow()

    val allSessions: StateFlow<List<ChatSessionEntity>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVisualDescriptions: StateFlow<List<VisualDescriptionEntity>> = repository.allVisualDescriptions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMergedBooks: StateFlow<List<MergedBookEntity>> = repository.allMergedBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSampleDataLoaded()
        }
    }

    fun selectTab(tab: GoldenNavTab) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun selectSession(sessionId: String?) {
        _uiState.value = _uiState.value.copy(selectedSessionId = sessionId)
        if (sessionId != null) {
            viewModelScope.launch {
                repository.getFullSession(sessionId).collect { full ->
                    _uiState.value = _uiState.value.copy(selectedFullSession = full)
                }
            }
        } else {
            _uiState.value = _uiState.value.copy(selectedFullSession = null)
        }
    }

    fun selectMergedBook(book: MergedBookEntity?) {
        _uiState.value = _uiState.value.copy(selectedMergedBook = book)
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setComponentFilter(component: String) {
        _uiState.value = _uiState.value.copy(activeComponentFilter = component)
    }

    fun setVisualStatusFilter(status: String) {
        _uiState.value = _uiState.value.copy(activeVisualStatusFilter = status)
    }

    fun toggleThinkingExpanded(messageId: String) {
        val current = _uiState.value.expandedThinkingMessageIds.toMutableSet()
        if (current.contains(messageId)) {
            current.remove(messageId)
        } else {
            current.add(messageId)
        }
        _uiState.value = _uiState.value.copy(expandedThinkingMessageIds = current)
    }

    fun openImportDialog() {
        _uiState.value = _uiState.value.copy(isImportDialogOpen = true)
    }

    fun closeImportDialog() {
        _uiState.value = _uiState.value.copy(isImportDialogOpen = false)
    }

    fun importJsonText(rawJson: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, isImportDialogOpen = false)
            try {
                val count = repository.importRawJson(rawJson)
                showStatus("تم استيراد ومعالجة $count محادثة بنجاح وتوليد الأوصاف البصرية!")
            } catch (e: Exception) {
                showStatus("خطأ أثناء الاستيراد: ${e.localizedMessage}")
            } finally {
                _uiState.value = _uiState.value.copy(isProcessing = false)
            }
        }
    }

    fun deleteCurrentSession() {
        val id = _uiState.value.selectedSessionId ?: return
        viewModelScope.launch {
            repository.deleteSession(id)
            selectSession(null)
            showStatus("تم حذف المحادثة بنجاح")
        }
    }

    fun runUnitMerger(title: String = "كتاب الوحدات الدراسية الأكاديمي الشامل") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            try {
                val book = repository.mergeAllUnitLessons(title)
                _uiState.value = _uiState.value.copy(selectedMergedBook = book)
                showStatus("تم صهر ودمج ${book.lessonCount} وحدة ودرس وفق القالب الموحد v15!")
            } catch (e: Exception) {
                showStatus("خطأ أثناء دمج الوحدات: ${e.localizedMessage}")
            } finally {
                _uiState.value = _uiState.value.copy(isProcessing = false)
            }
        }
    }

    fun runArchiveMerger(title: String = "أرشيف المحادثات المدمج الكامل") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true)
            try {
                val book = repository.mergeAllArchiveChats(title)
                _uiState.value = _uiState.value.copy(selectedMergedBook = book)
                showStatus("تم صهر ودمج أرشيف المحادثات بالكامل بنجاح!")
            } catch (e: Exception) {
                showStatus("خطأ أثناء دمج الأرشيف: ${e.localizedMessage}")
            } finally {
                _uiState.value = _uiState.value.copy(isProcessing = false)
            }
        }
    }

    fun exportCurrentSession(format: String) {
        val session = _uiState.value.selectedFullSession ?: return
        val content = when (format) {
            "MD" -> GoldenExportEngine.exportToMarkdown(session)
            "HTML" -> GoldenExportEngine.exportToHtml(session)
            "JSON" -> GoldenExportEngine.exportToJson(session)
            "TXT" -> GoldenExportEngine.exportToPlainText(session)
            "DOCX" -> GoldenExportEngine.exportToWordHtml(session)
            else -> GoldenExportEngine.exportToHtml(session)
        }
        _uiState.value = _uiState.value.copy(
            isExportDialogOpen = true,
            exportDialogContent = content,
            exportDialogFormat = format
        )
    }

    fun closeExportDialog() {
        _uiState.value = _uiState.value.copy(isExportDialogOpen = false)
    }

    fun openCompanionPrompt(entity: VisualDescriptionEntity) {
        val prompt = VisualDescriptionsExtractor.buildSmartCompanionPrompt(entity)
        _uiState.value = _uiState.value.copy(
            isCompanionDialogOpen = true,
            activeCompanionPrompt = prompt
        )
    }

    fun closeCompanionDialog() {
        _uiState.value = _uiState.value.copy(isCompanionDialogOpen = false)
    }

    fun markVisualAsGenerated(id: String) {
        viewModelScope.launch {
            val dummyUri = "content://media/external/images/media/$id.png"
            repository.markVisualGenerated(id, dummyUri)
            showStatus("تم تحديث حالة الوسيط [$id] إلى: مكتمل التوليد ✅")
        }
    }

    fun copyToClipboard(text: String, label: String = "Golden Platform") {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        showStatus("تم النسخ إلى الحافظة بنجاح 📋")
    }

    fun showStatus(msg: String) {
        _uiState.value = _uiState.value.copy(statusMessage = msg)
    }

    fun clearStatus() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }
}
