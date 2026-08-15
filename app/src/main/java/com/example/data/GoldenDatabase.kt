package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.example.model.ChatMessageEntity
import com.example.model.ChatSessionEntity
import com.example.model.ExtractedBlockEntity
import com.example.model.FullChatMessage
import com.example.model.FullChatSession
import com.example.model.MergedBookEntity
import com.example.model.MessageFragmentEntity
import com.example.model.VisualDescriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoldenDao {
    @Query("SELECT * FROM chat_sessions ORDER BY updateTime DESC")
    fun getAllSessions(): Flow<List<ChatSessionEntity>>

    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionById(sessionId: String): ChatSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity)

    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY rowid ASC")
    suspend fun getMessagesForSession(sessionId: String): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Query("SELECT * FROM message_fragments WHERE messageId = :messageId ORDER BY fragmentId ASC")
    suspend fun getFragmentsForMessage(messageId: String): List<MessageFragmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFragments(fragments: List<MessageFragmentEntity>)

    @Query("SELECT * FROM extracted_blocks WHERE messageId = :messageId")
    suspend fun getExtractedBlocksForMessage(messageId: String): List<ExtractedBlockEntity>

    @Query("SELECT * FROM extracted_blocks ORDER BY timestamp DESC")
    fun getAllExtractedBlocks(): Flow<List<ExtractedBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtractedBlocks(blocks: List<ExtractedBlockEntity>)

    @Query("SELECT * FROM visual_descriptions ORDER BY timestamp DESC")
    fun getAllVisualDescriptions(): Flow<List<VisualDescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisualDescription(desc: VisualDescriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisualDescriptions(descs: List<VisualDescriptionEntity>)

    @Query("UPDATE visual_descriptions SET status = :status, generatedImagePath = :path WHERE id = :id")
    suspend fun updateVisualStatus(id: String, status: String, path: String? = null)

    @Query("SELECT * FROM merged_books ORDER BY timestamp DESC")
    fun getAllMergedBooks(): Flow<List<MergedBookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMergedBook(book: MergedBookEntity)

    @Query("DELETE FROM merged_books WHERE id = :bookId")
    suspend fun deleteMergedBook(bookId: String)

    @Transaction
    suspend fun getFullSession(sessionId: String): FullChatSession? {
        val session = getSessionById(sessionId) ?: return null
        val messages = getMessagesForSession(sessionId)
        val fullMessages = messages.map { msg ->
            val frags = getFragmentsForMessage(msg.messageId)
            val blocks = getExtractedBlocksForMessage(msg.messageId)
            FullChatMessage(entity = msg, fragments = frags, extractedBlocks = blocks)
        }
        return FullChatSession(session = session, messages = fullMessages)
    }
}

@Database(
    entities = [
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        MessageFragmentEntity::class,
        ExtractedBlockEntity::class,
        VisualDescriptionEntity::class,
        MergedBookEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GoldenDatabase : RoomDatabase() {
    abstract fun goldenDao(): GoldenDao

    companion object {
        @Volatile
        private var instance: GoldenDatabase? = null

        fun getDatabase(context: Context): GoldenDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GoldenDatabase::class.java,
                    "golden_platform.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
        }
    }
}
