package com.example.data

import android.content.Context
import com.example.engine.FoundryMergerEngine
import com.example.engine.GoldenExportEngine
import com.example.engine.GoldenParserEngine
import com.example.engine.VisualDescriptionsExtractor
import com.example.model.ChatMessageEntity
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlock
import com.example.model.FullChatMessage
import com.example.model.FullChatSession
import com.example.model.MergedBookEntity
import com.example.model.MessageFragment
import com.example.model.VisualDescriptionEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class GoldenRepository(private val database: AppDatabase) {

    private val chatDao = database.chatDao()
    private val visualDao = database.visualDescriptionDao()
    private val bookDao = database.mergedBookDao()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val fragmentListType = Types.newParameterizedType(List::class.java, MessageFragment::class.java)
    private val blockListType = Types.newParameterizedType(List::class.java, ExtractedBlock::class.java)
    private val fragmentAdapter = moshi.adapter<List<MessageFragment>>(fragmentListType)
    private val blockAdapter = moshi.adapter<List<ExtractedBlock>>(blockListType)

    val allSessions: Flow<List<ChatSessionEntity>> = chatDao.getAllSessions()
    val allVisualDescriptions: Flow<List<VisualDescriptionEntity>> = visualDao.getAllVisualDescriptions()
    val allMergedBooks: Flow<List<MergedBookEntity>> = bookDao.getAllMergedBooks()

    fun getFullSession(sessionId: String): Flow<FullChatSession?> {
        return chatDao.getSessionById(sessionId).map { sessionEntity ->
            if (sessionEntity == null) null
            else {
                val messageEntities = chatDao.getMessagesForSession(sessionId).first()
                val fullMessages = messageEntities.map { entity ->
                    val frags = fragmentAdapter.fromJson(entity.fragmentsJson) ?: emptyList()
                    val blocks = blockAdapter.fromJson(entity.extractedBlocksJson) ?: emptyList()
                    FullChatMessage(entity, frags, blocks)
                }
                FullChatSession(sessionEntity, fullMessages)
            }
        }.flowOn(Dispatchers.IO)
    }

    suspend fun importRawJson(jsonContent: String): Int = withContext(Dispatchers.IO) {
        val parsedSessions = GoldenParserEngine.parseBulkJson(jsonContent)
        for (parsed in parsedSessions) {
            saveFullChatSession(parsed)

            // Also automatically extract visual descriptions from lesson fragments
            for (msg in parsed.messages) {
                for (frag in msg.fragments) {
                    if (frag.content.isNotBlank()) {
                        val visualItems = VisualDescriptionsExtractor.extractFromHtml(frag.content, "${parsed.session.title}.html")
                        if (visualItems.isNotEmpty()) {
                            visualDao.insertDescriptions(visualItems)
                        }
                    }
                }
            }
        }
        parsedSessions.size
    }

    suspend fun saveFullChatSession(fullSession: FullChatSession) = withContext(Dispatchers.IO) {
        chatDao.insertSession(fullSession.session)
        val entities = fullSession.messages.map { fullMsg ->
            ChatMessageEntity(
                localId = fullMsg.entity.localId,
                sessionId = fullSession.session.id,
                messageId = fullMsg.entity.messageId,
                role = fullMsg.entity.role,
                timestamp = fullMsg.entity.timestamp,
                timeFormatted = fullMsg.entity.timeFormatted,
                fragmentsJson = fragmentAdapter.toJson(fullMsg.fragments),
                extractedBlocksJson = blockAdapter.toJson(fullMsg.extractedBlocks)
            )
        }
        chatDao.insertMessages(entities)
    }

    suspend fun deleteSession(sessionId: String) = withContext(Dispatchers.IO) {
        chatDao.deleteFullSession(sessionId)
    }

    suspend fun mergeAllUnitLessons(bookTitle: String): MergedBookEntity = withContext(Dispatchers.IO) {
        val sessions = chatDao.getAllSessions().first()
        val lessonItems = mutableListOf<FoundryMergerEngine.UnitLessonItem>()

        for (s in sessions) {
            val messages = chatDao.getMessagesForSession(s.id).first()
            for (msg in messages) {
                val frags = fragmentAdapter.fromJson(msg.fragmentsJson) ?: emptyList()
                val body = frags.filter { it.type == "RESPONSE" }.joinToString("\n") { it.content }
                if (body.isNotBlank()) {
                    val unitNum = com.example.engine.GoldenSanitizer.extractUnitNumber(s.title).coerceAtLeast(1)
                    val compType = when {
                        s.title.contains("عملي") -> "عملي"
                        s.title.contains("مرئي") -> "مرئي"
                        s.title.contains("أسئلة") -> "أسئلة"
                        else -> "نظري"
                    }
                    lessonItems.add(
                        FoundryMergerEngine.UnitLessonItem(
                            unitNumber = unitNum,
                            componentType = compType,
                            title = s.title,
                            bodyContent = body,
                            sourceFile = "${s.title}.html"
                        )
                    )
                }
            }
        }

        val generatedHtml = FoundryMergerEngine.mergeUnitLessons(lessonItems, bookTitle)
        val book = MergedBookEntity(
            title = bookTitle,
            type = "UNIT_BOOK",
            lessonCount = lessonItems.size,
            htmlContent = generatedHtml,
            prefixesUsed = "النظري_,العملي_,المرئي_,الأسئلة_"
        )
        val id = bookDao.insertMergedBook(book)
        book.copy(id = id)
    }

    suspend fun mergeAllArchiveChats(bookTitle: String): MergedBookEntity = withContext(Dispatchers.IO) {
        val sessionEntities = chatDao.getAllSessions().first()
        val fullSessions = mutableListOf<FullChatSession>()

        for (s in sessionEntities) {
            val messageEntities = chatDao.getMessagesForSession(s.id).first()
            val fullMessages = messageEntities.map { entity ->
                val frags = fragmentAdapter.fromJson(entity.fragmentsJson) ?: emptyList()
                val blocks = blockAdapter.fromJson(entity.extractedBlocksJson) ?: emptyList()
                FullChatMessage(entity, frags, blocks)
            }
            fullSessions.add(FullChatSession(s, fullMessages))
        }

        val generatedHtml = FoundryMergerEngine.mergeArchiveConversations(fullSessions, bookTitle)
        val book = MergedBookEntity(
            title = bookTitle,
            type = "ARCHIVE_BOOK",
            lessonCount = fullSessions.size,
            htmlContent = generatedHtml,
            prefixesUsed = "مدمج_أرشيف_"
        )
        val id = bookDao.insertMergedBook(book)
        book.copy(id = id)
    }

    suspend fun markVisualGenerated(id: String, imageUri: String) = withContext(Dispatchers.IO) {
        visualDao.markAsGenerated(id, imageUri)
    }

    suspend fun ensureSampleDataLoaded() = withContext(Dispatchers.IO) {
        if (chatDao.getSessionCount() == 0) {
            loadInitialSampleData()
        }
    }

    private suspend fun loadInitialSampleData() {
        val sample1 = """
        [
          {
            "id": "conv-001-embryo",
            "title": "01_النظري_علم_الأجنة_تطور_القلب_والأوعية",
            "model_type": "DeepSeek-V3",
            "inserted_at": 1770980000,
            "chat_messages": [
              {
                "id": "msg-01",
                "role": "USER",
                "inserted_at": 1770980000,
                "fragments": [
                  {
                    "type": "REQUEST",
                    "content": "اشرح لي مراحل التطور الجنيني للأنبوب القلبي وتكوين الحواجز مع الأوصاف البصرية الأكاديمية."
                  }
                ]
              },
              {
                "id": "msg-02",
                "role": "ASSISTANT",
                "inserted_at": 1770980015,
                "fragments": [
                  {
                    "type": "THINK",
                    "content": "يحتاج الطالب إلى شرح دقيق لتطور القلب الجنيني (Cardiac Tube Folding & Septation) مع جداول مقارنة وأوصاف بصرية للرسم التخطيطي.",
                    "elapsedSecs": 14
                  },
                  {
                    "type": "RESPONSE",
                    "content": "<h1>تطور القلب الجنيني (Embryological Heart Development)</h1>\n<p>يبدأ تطور القلب في منتصف الأسبوع الثالث من الحمل من الأديم المتوسط القلبي المنشأ (Cardiogenic Mesoderm).</p>\n\n<table class=\"visual-media-card\">\n<tr><td>5060</td><td>رسم بياني زمني</td><td>رسم تخطيطي طبي</td><td>مخطط زمني لالتواء الأنبوب القلبي وتكون حجرات القلب الأربع</td><td>High-res medical schematic of human embryonic heart tube looping and septation</td></tr>\n</table>\n\n```html\n<!DOCTYPE html>\n<html>\n<head><title>درس_تطور_القلب_الجنيني</title></head>\n<body>\n<h2>مراحل التكون (Cardiogenesis)</h2>\n<p>1. تكون الأنبوب القلبي البسيط في اليوم 22.</p>\n<p>2. التواء الأنبوب القلبي (Cardiac Looping) في اليوم 23-28.</p>\n</body>\n</html>\n```\n"
                  }
                ]
              }
            ]
          },
          {
            "id": "conv-002-anatomy",
            "title": "02_العملي_تشريح_عضلات_الطرف_العلوي",
            "model_type": "DeepSeek-V3",
            "inserted_at": 1770990000,
            "chat_messages": [
              {
                "id": "msg-03",
                "role": "USER",
                "inserted_at": 1770990000,
                "fragments": [
                  {
                    "type": "REQUEST",
                    "content": "لخص تشريح عضلات العضد والساعد مع المنشأ والارتكاز والتعصيب."
                  }
                ]
              },
              {
                "id": "msg-04",
                "role": "ASSISTANT",
                "inserted_at": 1770990020,
                "fragments": [
                  {
                    "type": "THINK",
                    "content": "استعراض عضلات الحيز الأمامي والخلفي للطرف العلوي مع التركيز على العصب العضلي الجلدي والعصب الكعبري.",
                    "elapsedSecs": 10
                  },
                  {
                    "type": "RESPONSE",
                    "content": "<h1>تشريح عضلات الطرف العلوي (Upper Limb Myology)</h1>\n<p>تنقسم عضلات العضد إلى حيز أمامي عاطف وحيز خلفي باسط.</p>\n\n<table class=\"visual-media-card\">\n<tr><td>0676</td><td>تشريح سطحي وعميق</td><td>3D Medical Render</td><td>مقطع عرضي ثلاثي الأبعاد يبين عضلات العضد الثلاث مع مسار الحزمة الوعائية العصبية</td><td>High-detail 3D anatomical cross section of human anterior arm compartment</td></tr>\n</table>\n\n```python\n# حساب زوايا الحركة وقوة العضلات القابضة\ndef calculate_flexion_torque(force_n, lever_arm_cm):\n    return force_n * (lever_arm_cm / 100.0)\n```\n"
                  }
                ]
              }
            ]
          }
        ]
        """.trimIndent()

        importRawJson(sample1)
    }
}
