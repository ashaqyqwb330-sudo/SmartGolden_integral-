package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val originalTitle: String = "",
    val modelType: String = "DeepSeek-V3",
    val updatedAt: Long = System.currentTimeMillis(),
    val insertedAt: Long = System.currentTimeMillis(),
    val messageCount: Int = 0,
    val extractedCount: Int = 0,
    val folderName: String = "",
    val isSample: Boolean = false
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val sessionId: String,
    val messageId: String = "",
    val role: String, // "USER" or "ASSISTANT"
    val timestamp: Long = System.currentTimeMillis(),
    val timeFormatted: String = "",
    val fragmentsJson: String = "[]",
    val extractedBlocksJson: String = "[]"
)

data class MessageFragment(
    val type: String = "RESPONSE", // "REQUEST", "RESPONSE", "THINK", "SEARCH_RESULT"
    val content: String = "",
    val elapsedSecs: Int = 0
)

data class ExtractedBlock(
    val index: Int = 0,
    val lang: String = "txt",
    val code: String = "",
    val isThinking: Boolean = false,
    val usedBuilder: Boolean = false,
    val title: String = "",
    val fileName: String = "",
    val sizeBytes: Long = 0L
)

data class FullChatSession(
    val session: ChatSessionEntity,
    val messages: List<FullChatMessage>
)

data class FullChatMessage(
    val entity: ChatMessageEntity,
    val fragments: List<MessageFragment>,
    val extractedBlocks: List<ExtractedBlock>
)

class ChatConverters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val fragmentListType = Types.newParameterizedType(List::class.java, MessageFragment::class.java)
    private val blockListType = Types.newParameterizedType(List::class.java, ExtractedBlock::class.java)

    private val fragmentAdapter = moshi.adapter<List<MessageFragment>>(fragmentListType)
    private val blockAdapter = moshi.adapter<List<ExtractedBlock>>(blockListType)

    @TypeConverter
    fun fromFragmentList(list: List<MessageFragment>?): String {
        return if (list == null) "[]" else fragmentAdapter.toJson(list)
    }

    @TypeConverter
    fun toFragmentList(json: String?): List<MessageFragment> {
        return if (json.isNullOrEmpty()) emptyList() else fragmentAdapter.fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromBlockList(list: List<ExtractedBlock>?): String {
        return if (list == null) "[]" else blockAdapter.toJson(list)
    }

    @TypeConverter
    fun toBlockList(json: String?): List<ExtractedBlock> {
        return if (json.isNullOrEmpty()) emptyList() else blockAdapter.fromJson(json) ?: emptyList()
    }
}
