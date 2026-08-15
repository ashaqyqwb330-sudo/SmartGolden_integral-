package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.model.ChatConverters
import com.example.model.ChatMessageEntity
import com.example.model.ChatSessionEntity
import com.example.model.MergedBookEntity
import com.example.model.VisualDescriptionEntity

@Database(
    entities = [
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        VisualDescriptionEntity::class,
        MergedBookEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ChatConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun chatDao(): ChatDao
    abstract fun visualDescriptionDao(): VisualDescriptionDao
    abstract fun mergedBookDao(): MergedBookDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "golden_platform_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
