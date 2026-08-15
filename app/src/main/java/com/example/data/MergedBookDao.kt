package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.model.MergedBookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MergedBookDao {

    @Query("SELECT * FROM merged_books ORDER BY timestamp DESC")
    fun getAllMergedBooks(): Flow<List<MergedBookEntity>>

    @Query("SELECT * FROM merged_books WHERE id = :id LIMIT 1")
    fun getMergedBookById(id: Long): Flow<MergedBookEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMergedBook(book: MergedBookEntity): Long

    @Query("DELETE FROM merged_books WHERE id = :id")
    suspend fun deleteMergedBookById(id: Long)

    @Query("DELETE FROM merged_books")
    suspend fun clearAllMergedBooks()
}
