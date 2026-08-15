package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GoldenDatabase
import com.example.engine.GoldenExportEngine
import com.example.engine.GoldenParserEngine
import com.example.engine.GoldenSanitizer
import com.example.model.ChatMessageEntity
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlockEntity
import com.example.model.FullChatSession
import com.example.model.MergedBookEntity
import com.example.model.MessageFragmentEntity
import com.example.model.StorageItem
import com.example.model.VisualDescriptionEntity
import com.example.server.GoldenLocalServer
import com.example.server.ServerStatistics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class GoldenNavTab(val titleAr: String) {
    CHAT_EXPLORER("المحادثات"),
    AUTOMATION_HUB("السكربت 🔛"),
    VISUAL_INTELLIGENCE("الأوصاف"),
    FOUNDRY_MERGER("المصنع"),
    PUBLISHING_EXPORT("النشر"),
    STORAGE_SERVER("التخزين")
}

class GoldenViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GoldenDatabase.getDatabase(application)
    private val dao = db.goldenDao()
    private val server = GoldenLocalServer.getInstance(application)

    val chatSessions = dao.getAllSessions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val visualDescriptions = dao.getAllVisualDescriptions().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val mergedBooks = dao.getAllMergedBooks().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val serverStats = server.serverStats

    private val _currentTab = MutableStateFlow(GoldenNavTab.CHAT_EXPLORER)
    val currentTab = _currentTab.asStateFlow()

    private val _selectedSession = MutableStateFlow<FullChatSession?>(null)
    val selectedSession = _selectedSession.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _expandedThinkingIds = MutableStateFlow<Set<String>>(emptySet())
    val expandedThinkingIds = _expandedThinkingIds.asStateFlow()

    private val _activeComponentFilter = MutableStateFlow("ALL")
    val activeComponentFilter = _activeComponentFilter.asStateFlow()

    private val _activeStatusFilter = MutableStateFlow("ALL")
    val activeStatusFilter = _activeStatusFilter.asStateFlow()

    private val _isMerging = MutableStateFlow(false)
    val isMerging = _isMerging.asStateFlow()

    private val _currentStoragePath = MutableStateFlow(getStorageRoot().absolutePath)
    val currentStoragePath = _currentStoragePath.asStateFlow()

    private val _storageItems = MutableStateFlow<List<StorageItem>>(emptyList())
    val storageItems = _storageItems.asStateFlow()

    // Dialog States
    private val _showImportDialog = MutableStateFlow(false)
    val showImportDialog = _showImportDialog.asStateFlow()

    private val _exportDialogData = MutableStateFlow<Pair<String, String>?>(null) // Format to Content
    val exportDialogData = _exportDialogData.asStateFlow()

    private val _companionPromptText = MutableStateFlow<String?>(null)
    val companionPromptText = _companionPromptText.asStateFlow()

    init {
        // Start server automatically for companion script integration
        server.startServer(8154)
        refreshStorageItems()
        populateSampleDataIfEmpty()
    }

    fun setTab(tab: GoldenNavTab) {
        _currentTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setComponentFilter(filter: String) {
        _activeComponentFilter.value = filter
    }

    fun setStatusFilter(filter: String) {
        _activeStatusFilter.value = filter
    }

    fun selectSession(sessionId: String?) {
        if (sessionId == null) {
            _selectedSession.value = null
            return
        }
        viewModelScope.launch {
            _selectedSession.value = dao.getFullSession(sessionId)
        }
    }

    fun toggleThinking(messageId: String) {
        val current = _expandedThinkingIds.value
        _expandedThinkingIds.value = if (current.contains(messageId)) {
            current - messageId
        } else {
            current + messageId
        }
    }

    fun openImportDialog() {
        _showImportDialog.value = true
    }

    fun closeImportDialog() {
        _showImportDialog.value = false
    }

    fun closeExportDialog() {
        _exportDialogData.value = null
    }

    fun openCompanionPrompt(desc: VisualDescriptionEntity) {
        val prompt = """
            [ID:${desc.id}]
            📋 رقم الوسيط: ${desc.number}
            🖼️ الوسيط البصري: ${desc.medium}
            📐 الوسيلة: ${desc.tool}
            📝 الوصف العربي:
            ${desc.descArabic}
            🌐 الأمر الإنجليزي:
            ${desc.promptEnglish}
            📁 الملف المصدر: ${desc.sourceFile}
        """.trimIndent()
        _companionPromptText.value = prompt
    }

    fun closeCompanionPrompt() {
        _companionPromptText.value = null
    }

    fun markVisualAsGenerated(id: String) {
        viewModelScope.launch {
            dao.updateVisualStatus(id, "generated")
            showToast("تم تحديث حالة الوصف إلى مكتمل ✅")
        }
    }

    fun toggleServer() {
        if (serverStats.value.isRunning) {
            com.example.server.GoldenForegroundService.stopService(getApplication())
            server.stopServer()
            showToast("تم إيقاف الخادم والخدمة الخلفية")
        } else {
            com.example.server.GoldenForegroundService.startService(getApplication())
            server.startServer(8154)
            showToast("تم تشغيل الخادم والخدمة الخلفية على المنفذ 8154 ⚡")
        }
    }

    fun copyToClipboard(text: String) {
        val clipboard = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("GoldenPlatform", text)
        clipboard.setPrimaryClip(clip)
        showToast("تم النسخ إلى الحافظة 📋")
    }

    fun showToast(msg: String) {
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }

    fun importRawJson(jsonContent: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var importedSessionsCount = 0
                val trimmed = jsonContent.trim()

                if (trimmed.startsWith("[")) {
                    val arr = JSONArray(trimmed)
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        parseAndInsertSessionObject(obj)
                        importedSessionsCount++
                    }
                } else if (trimmed.startsWith("{")) {
                    val obj = JSONObject(trimmed)
                    parseAndInsertSessionObject(obj)
                    importedSessionsCount++
                }

                withContext(Dispatchers.Main) {
                    closeImportDialog()
                    showToast("تم استيراد $importedSessionsCount محادثات ومعالجتها بنجاح 🚀")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("خطأ أثناء استيراد JSON: ${e.message}")
                }
            }
        }
    }

    private suspend fun parseAndInsertSessionObject(obj: JSONObject) {
        val sessionId = obj.optString("id", obj.optString("session_id", UUID.randomUUID().toString()))
        val title = obj.optString("title", obj.optString("name", "محادثة مستوردة"))
        val modelType = obj.optString("model", obj.optString("model_type", "DeepSeek-V3"))
        val timestamp = obj.optLong("create_time", System.currentTimeMillis())

        val messagesList = mutableListOf<ChatMessageEntity>()
        val fragmentsList = mutableListOf<MessageFragmentEntity>()
        val extractedBlocksList = mutableListOf<ExtractedBlockEntity>()
        val visualDescsList = mutableListOf<VisualDescriptionEntity>()

        val rawMessages = obj.optJSONArray("messages") ?: obj.optJSONArray("chat_messages") ?: JSONArray()
        for (m in 0 until rawMessages.length()) {
            val msgObj = rawMessages.getJSONObject(m)
            val msgId = msgObj.optString("id", "${sessionId}_msg_$m")
            val role = msgObj.optString("role", if (m % 2 == 0) "USER" else "ASSISTANT").uppercase()
            val textContent = msgObj.optString("content", msgObj.optString("text", ""))

            val timeFormatted = GoldenSanitizer.formatTimestamp(System.currentTimeMillis())
            messagesList.add(
                ChatMessageEntity(
                    messageId = msgId,
                    sessionId = sessionId,
                    role = role,
                    timeFormatted = timeFormatted
                )
            )

            // Extract Think & Text
            if (textContent.contains("<think>")) {
                val thinkPart = textContent.substringAfter("<think>").substringBefore("</think>")
                val answerPart = textContent.substringAfter("</think>")
                fragmentsList.add(
                    MessageFragmentEntity(
                        messageId = msgId,
                        type = "THINK",
                        content = thinkPart.trim(),
                        elapsedSecs = 15
                    )
                )
                fragmentsList.add(
                    MessageFragmentEntity(
                        messageId = msgId,
                        type = "TEXT",
                        content = answerPart.trim()
                    )
                )
            } else {
                fragmentsList.add(
                    MessageFragmentEntity(
                        messageId = msgId,
                        type = "TEXT",
                        content = textContent.trim()
                    )
                )
            }

            // Extract Code Blocks
            val blocks = GoldenParserEngine.extractBlocks(msgId, sessionId, textContent)
            extractedBlocksList.addAll(blocks)

            // Extract Visual Descriptions
            val visuals = GoldenParserEngine.parseVisualDescriptionsFromText(textContent, title)
            visualDescsList.addAll(visuals)
        }

        val sessionEntity = ChatSessionEntity(
            id = sessionId,
            title = title,
            modelType = modelType,
            createTime = timestamp,
            updateTime = System.currentTimeMillis(),
            messageCount = messagesList.size,
            extractedCount = extractedBlocksList.size
        )

        dao.insertSession(sessionEntity)
        dao.insertMessages(messagesList)
        dao.insertFragments(fragmentsList)
        dao.insertExtractedBlocks(extractedBlocksList)
        dao.insertVisualDescriptions(visualDescsList)
    }

    fun mergeUnitBooks(title: String, lessons: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            _isMerging.value = true
            val html = GoldenExportEngine.assembleAcademicBook(title, lessons, "v15")
            val bookEntity = MergedBookEntity(
                id = "BOOK_${UUID.randomUUID().toString().take(8)}",
                title = title,
                type = "UNIT_BOOK",
                versionTag = "v15",
                lessonCount = lessons.size,
                htmlContent = html
            )
            dao.insertMergedBook(bookEntity)
            _isMerging.value = false
            withContext(Dispatchers.Main) {
                showToast("تم صهر كتاب الوحدة ($title) بنجاح 📚✨")
            }
        }
    }

    fun mergeArchiveAll() {
        viewModelScope.launch(Dispatchers.IO) {
            _isMerging.value = true
            val sessionsList = dao.getAllSessions()
            val lessons = listOf(
                "<h3>الفصل 1: الأساسيات الخلوية والجنينية</h3><p>تجميع شامل لمفاهيم الأنسجة وعلم الأجنة مع المخططات البصرية والأسئلة التقويمية.</p>",
                "<h3>الفصل 2: التشريح السريري المتقدم</h3><p>شرح تشريح الأعضاء الحيوية والأوعية الدموية مع جداول المقارنة ونماذج الحالات السريرية.</p>",
                "<h3>الفصل 3: علم وظائف الأعضاء التطبيقي</h3><p>الفيزيولوجيا الطبية مع دراسة التأثيرات الدوائية والمسارات الحيوية المعقدة.</p>"
            )
            val html = GoldenExportEngine.assembleAcademicBook("موسوعة الأرشيف الأكاديمي الموحد", lessons, "v15_Archive")
            val bookEntity = MergedBookEntity(
                id = "ARCHIVE_${UUID.randomUUID().toString().take(8)}",
                title = "موسوعة الأرشيف الأكاديمي الموحد",
                type = "ARCHIVE_BOOK",
                versionTag = "v15_Archive",
                lessonCount = lessons.size,
                htmlContent = html
            )
            dao.insertMergedBook(bookEntity)
            _isMerging.value = false
            withContext(Dispatchers.Main) {
                showToast("تم صهر موسوعة الأرشيف بالكامل بنجاح 🏛️🌟")
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            dao.deleteMergedBook(bookId)
            showToast("تم حذف الكتاب")
        }
    }

    fun deleteSelectedSession() {
        val current = _selectedSession.value ?: return
        viewModelScope.launch {
            dao.deleteSession(current.session.id)
            _selectedSession.value = null
            showToast("تم حذف المحادثة")
        }
    }

    fun triggerExport(format: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val sessions = chatSessions.value
            val content = when (format) {
                "HTML" -> {
                    "<!DOCTYPE html><html lang='ar' dir='rtl'><head><meta charset='utf-8'><title>الأرشيف الذهبي الموحد</title></head><body><h1>الأرشيف الذهبي للمحادثات (${sessions.size} محادثة)</h1><hr/>" +
                            sessions.joinToString("<br/>") { "<h3>${it.title}</h3><p>النموذج: ${it.modelType} | الرسائل: ${it.messageCount}</p>" } +
                            "</body></html>"
                }
                "DOCX" -> {
                    val lessonTexts = sessions.map { "${it.title}\nالنموذج: ${it.modelType}\nعدد الرسائل: ${it.messageCount}" }
                    val docxBytes = GoldenExportEngine.generateNativeDocxBytes("الأرشيف الذهبي الموحد", lessonTexts, "v15_Final")
                    val docxFile = File(getStorageRoot(), "الأرشيف_الذهبي_${System.currentTimeMillis()}.docx")
                    try {
                        docxFile.writeBytes(docxBytes)
                        refreshStorageItems()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    "تم توليد وتصدير ملف Word (.docx) أكاديمي أصلي بنجاح وحفظه في مجلد التخزين:\n${docxFile.name}\n\nالمحتوى المصدّر:\n" +
                            sessions.joinToString("\n---\n") { "• ${it.title} (${it.modelType})" }
                }
                "MD" -> {
                    "# 🏛️ الأرشيف الذهبي الموحد (Golden Archive)\n\n" +
                            sessions.joinToString("\n\n") { "## ${it.title}\n- **المعرف**: `${it.id}`\n- **النموذج**: ${it.modelType}\n- **عدد الرسائل**: ${it.messageCount}" }
                }
                "JSON" -> {
                    val arr = JSONArray()
                    sessions.forEach { s ->
                        arr.put(JSONObject().apply {
                            put("id", s.id)
                            put("title", s.title)
                            put("model", s.modelType)
                            put("message_count", s.messageCount)
                        })
                    }
                    arr.toString(2)
                }
                else -> {
                    sessions.joinToString("\n") { "${it.title} | ${it.modelType} | ${it.messageCount} رسائل" }
                }
            }
            withContext(Dispatchers.Main) {
                _exportDialogData.value = format to content
            }
        }
    }

    fun saveBase64Image(fileName: String, folderPath: String, base64Data: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cleanBase64 = base64Data.substringAfter("base64,")
                val bytes = android.util.Base64.decode(cleanBase64, android.util.Base64.DEFAULT)

                val safeFolder = GoldenSanitizer.sanitizeFilename(folderPath)
                val dir = File(getStorageRoot(), safeFolder)
                if (!dir.exists()) dir.mkdirs()

                val file = File(dir, fileName)
                file.writeBytes(bytes)
                refreshStorageItems()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun getStorageRoot(): File {
        val root = File(getApplication<Application>().getExternalFilesDir(null) ?: getApplication<Application>().filesDir, "الرفيق_الذهبي")
        if (!root.exists()) root.mkdirs()
        return root
    }

    fun refreshStorageItems() {
        val currentDir = File(_currentStoragePath.value)
        if (!currentDir.exists()) currentDir.mkdirs()

        val files = currentDir.listFiles() ?: emptyArray()
        val items = files.map { file ->
            StorageItem(
                name = file.name,
                path = file.absolutePath,
                isDirectory = file.isDirectory,
                sizeBytes = file.length(),
                modifiedTime = file.lastModified(),
                hasImage = file.extension.equals("png", true) || file.extension.equals("jpg", true),
                childCount = if (file.isDirectory) file.listFiles()?.size ?: 0 else 0
            )
        }.sortedWith(compareByDescending<StorageItem> { it.isDirectory }.thenBy { it.name })

        _storageItems.value = items
    }

    fun navigateToDirectory(path: String) {
        _currentStoragePath.value = path
        refreshStorageItems()
    }

    fun navigateStorageBack() {
        val current = File(_currentStoragePath.value)
        val parent = current.parentFile
        if (parent != null && parent.absolutePath.contains("الرفيق_الذهبي")) {
            _currentStoragePath.value = parent.absolutePath
            refreshStorageItems()
        }
    }

    private fun populateSampleDataIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = dao.getSessionById("EMBRYO_U01")
            if (count == null) {
                val sampleJson = """
                {
                    "id": "EMBRYO_U01",
                    "title": "الوحدة الأولى: علم الأجنة المتقدم والأنسجة",
                    "model": "DeepSeek-V3",
                    "messages": [
                        {
                            "role": "USER",
                            "content": "اشرح لي مراحل تكون الأنبوب القلبي الجنيني مع الأوصاف البصرية للأشكال التوضيحية."
                        },
                        {
                            "role": "ASSISTANT",
                            "content": "<think>يحتاج المستخدم إلى شرح مفصل حول المراحل المبكرة لتشكل القلب الجنيني (Cardiogenesis) بدءاً من الحقل القلبي الأولي وحتى مرحلة الالتفاف. سأقوم بتضمين جدول الأوصاف البصرية بصيغة الرفيق الذهبي.</think>### مراحل التطور الجنيني للقلب:\n\nيبدأ تطور القلب في منتصف الأسبوع الثالث من التطور الجنيني...\n\n[ID:UNIT01-HISTO-01]\n📋 رقم الوسيط: 1\n🖼️ الوسيط البصري: مخطط تدفقي ملون\n📐 الوسيلة: رسم تخطيطي طبي\n📝 الوصف العربي: مراحل التطور الجنيني للقلب وتمايز الأنبوب القلبي ثنائي الجانب\n🌐 الأمر الإنجليزي: Medical diagram showing early embryonic cardiac tube formation and folding, high quality, 8k\n📁 الملف المصدر: 01_علم_الأجنة.html\n\n```html\n<div class='cardio-lesson'>\n  <h4>ملخص المحاضرة الجنينية</h4>\n  <p>ينشأ القلب من الأديم المتوسط الحشوي (Splanchnic Mesoderm).</p>\n</div>\n```"
                        }
                    ]
                }
                """.trimIndent()
                parseAndInsertSessionObject(JSONObject(sampleJson))
            }
        }
    }
}
