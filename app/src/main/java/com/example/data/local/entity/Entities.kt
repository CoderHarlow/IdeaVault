package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ideas")
data class IdeaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val tags: String = "", // Comma-separated or JSON
    val priority: String = "MEDIUM",
    val status: String = "DRAFT", // Draft, Improving, Planning, Building, Completed, Archived
    val isFavorite: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isInRecycleBin: Boolean = false,
    val colorLabelHex: String = "#007AFF",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null,
    val problemsJson: String = "[]",
    val improvementsJson: String = "[]",
    val notes: String = "",
    val targetDate: String? = null
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ideaId: Long? = null,
    val title: String,
    val status: String = "TO_DO", // TO_DO, IN_PROGRESS, COMPLETED
    val dueDate: Long? = null,
    val priority: String = "MEDIUM",
    val isCompleted: Boolean = false,
    val tags: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attachments")
data class AttachmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ideaId: Long,
    val type: String, // IMAGE, VOICE, LINK
    val uriOrUrl: String,
    val title: String,
    val durationOrSize: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "timeline_entries")
data class TimelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ideaId: Long,
    val title: String,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String = "Lightbulb",
    val colorHex: String = "#007AFF"
)
