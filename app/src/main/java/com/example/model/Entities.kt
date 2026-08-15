package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val modelType: String = "DeepSeek-V3",
    val createTime: Long = System.currentTimeMillis(),
    val updateTime: Long = System.currentTimeMillis(),
    val messageCount: Int = 0,
    val extractedCount: Int = 0,
    val sourceJson: String? = null
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey
    val messageId: String,
    val sessionId: String,
    val role: String, // USER or ASSISTANT
    val timeFormatted: String,
    val rawJson: String? = null
)

@Entity(tableName = "message_fragments")
data class MessageFragmentEntity(
    @PrimaryKey(autoGenerate = true)
    val fragmentId: Long = 0,
    val messageId: String,
    val type: String, // TEXT, THINK, CODE, etc.
    val content: String,
    val elapsedSecs: Int = 0
)

@Entity(tableName = "extracted_blocks")
data class ExtractedBlockEntity(
    @PrimaryKey(autoGenerate = true)
    val blockId: Long = 0,
    val messageId: String,
    val sessionId: String,
    val fileName: String,
    val lang: String,
    val code: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "visual_descriptions")
data class VisualDescriptionEntity(
    @PrimaryKey
    val id: String, // e.g. VT-5060 or UNIT01-01
    val unitNumber: String = "01",
    val componentType: String = "نظري", // نظري، عملي، مرئي، أسئلة
    val number: String = "1",
    val medium: String = "",
    val tool: String = "",
    val descArabic: String = "",
    val promptEnglish: String = "",
    val sourceFile: String = "",
    val status: String = "pending", // pending, generated, failed
    val generatedImagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "merged_books")
data class MergedBookEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val type: String, // UNIT_BOOK, ARCHIVE_BOOK
    val versionTag: String = "v15",
    val lessonCount: Int = 0,
    val htmlContent: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class StorageItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val modifiedTime: Long,
    val hasImage: Boolean = false,
    val childCount: Int = 0
)

data class FullChatMessage(
    val entity: ChatMessageEntity,
    val fragments: List<MessageFragmentEntity> = emptyList(),
    val extractedBlocks: List<ExtractedBlockEntity> = emptyList()
)

data class FullChatSession(
    val session: ChatSessionEntity,
    val messages: List<FullChatMessage> = emptyList()
)
