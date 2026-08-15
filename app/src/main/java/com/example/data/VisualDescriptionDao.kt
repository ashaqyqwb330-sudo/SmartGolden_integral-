package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.VisualDescriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisualDescriptionDao {

    @Query("SELECT * FROM visual_descriptions ORDER BY unitNumber ASC, timestamp DESC")
    fun getAllVisualDescriptions(): Flow<List<VisualDescriptionEntity>>

    @Query("SELECT * FROM visual_descriptions WHERE status = :status ORDER BY unitNumber ASC")
    fun getDescriptionsByStatus(status: String): Flow<List<VisualDescriptionEntity>>

    @Query("SELECT * FROM visual_descriptions WHERE componentType = :component ORDER BY unitNumber ASC")
    fun getDescriptionsByComponent(component: String): Flow<List<VisualDescriptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDescription(desc: VisualDescriptionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDescriptions(list: List<VisualDescriptionEntity>)

    @Update
    suspend fun updateDescription(desc: VisualDescriptionEntity)

    @Query("UPDATE visual_descriptions SET status = 'generated', localImageUri = :imageUri WHERE id = :id")
    suspend fun markAsGenerated(id: String, imageUri: String)

    @Query("DELETE FROM visual_descriptions WHERE id = :id")
    suspend fun deleteDescriptionById(id: String)

    @Query("DELETE FROM visual_descriptions")
    suspend fun clearAllDescriptions()

    @Query("SELECT COUNT(*) FROM visual_descriptions")
    suspend fun getDescriptionCount(): Int
}
