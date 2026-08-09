package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas WHERE isInRecycleBin = 0 ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllActiveIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE isInRecycleBin = 0 AND isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE isInRecycleBin = 1 ORDER BY deletedAt DESC")
    fun getRecycleBinIdeas(): Flow<List<IdeaEntity>>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    suspend fun getIdeaById(id: Long): IdeaEntity?

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    fun observeIdeaById(id: Long): Flow<IdeaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: IdeaEntity): Long

    @Update
    suspend fun updateIdea(idea: IdeaEntity)

    @Delete
    suspend fun deleteIdeaPermanently(idea: IdeaEntity)

    @Query("DELETE FROM ideas WHERE isInRecycleBin = 1")
    suspend fun emptyRecycleBin()

    @Query("SELECT COUNT(*) FROM ideas WHERE isInRecycleBin = 0")
    fun getTotalIdeasCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ideas WHERE isInRecycleBin = 0 AND status = 'COMPLETED'")
    fun getCompletedIdeasCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ideas WHERE isInRecycleBin = 0 AND isFavorite = 1")
    fun getFavoriteIdeasCount(): Flow<Int>
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE ideaId = :ideaId ORDER BY createdAt DESC")
    fun getTasksForIdea(ideaId: Long): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("SELECT COUNT(*) FROM tasks")
    fun getTotalTasksCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM tasks WHERE isCompleted = 1")
    fun getCompletedTasksCount(): Flow<Int>
}

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments WHERE ideaId = :ideaId ORDER BY createdAt DESC")
    fun getAttachmentsForIdea(ideaId: Long): Flow<List<AttachmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: AttachmentEntity): Long

    @Delete
    suspend fun deleteAttachment(attachment: AttachmentEntity)
}

@Dao
interface TimelineDao {
    @Query("SELECT * FROM timeline_entries WHERE ideaId = :ideaId ORDER BY timestamp DESC")
    fun getTimelineForIdea(ideaId: Long): Flow<List<TimelineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEntry(entry: TimelineEntity): Long
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)
}
