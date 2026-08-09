package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class IdeaLifecycle(val displayName: String, val stepIndex: Int, val hexColor: String) {
    DRAFT("Draft", 0, "#8E8E93"),
    IMPROVING("Improving", 1, "#FF9500"),
    PLANNING("Planning", 2, "#AF52DE"),
    BUILDING("Building", 3, "#007AFF"),
    COMPLETED("Completed", 4, "#34C759"),
    ARCHIVED("Archived", 5, "#636366");

    companion object {
        fun fromString(value: String): IdeaLifecycle {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: DRAFT
        }
    }
}

enum class PriorityLevel(val displayName: String, val hexColor: String) {
    LOW("Low", "#8E8E93"),
    MEDIUM("Medium", "#007AFF"),
    HIGH("High", "#FF9500"),
    URGENT("Urgent", "#FF3B30");

    companion object {
        fun fromString(value: String): PriorityLevel {
            return entries.find { it.name.equals(value, ignoreCase = true) || it.displayName.equals(value, ignoreCase = true) }
                ?: MEDIUM
        }
    }
}

enum class AttachmentType {
    IMAGE,
    VOICE,
    LINK
}

data class SimpleTextItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isResolved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
