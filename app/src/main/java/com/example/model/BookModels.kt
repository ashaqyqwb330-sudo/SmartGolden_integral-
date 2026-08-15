package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "merged_books")
data class MergedBookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // "UNIT_BOOK" (سيناريو 1) or "ARCHIVE_BOOK" (سيناريو 2)
    val lessonCount: Int,
    val htmlContent: String,
    val versionTag: String = "v15_final_v2",
    val prefixesUsed: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class StorageItem(
    val name: String,
    val path: String,
    val isDir: Boolean,
    val sizeBytes: Long = 0L,
    val modified: Long = System.currentTimeMillis(),
    val isImage: Boolean = false,
    val childCount: Int = 0
)

data class StorageStats(
    val totalFiles: Int = 0,
    val totalSizeFormatted: String = "0 B",
    val totalImages: Int = 0,
    val baseDir: String = "/storage/emulated/0/الرفيق_الذهبي",
    val isServerRunning: Boolean = false,
    val serverPort: Int = 8154
)
