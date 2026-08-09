package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.entity.*
import com.example.data.model.IdeaLifecycle
import com.example.data.model.PriorityLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class IdeaVaultRepository(private val database: AppDatabase) {
    private val ideaDao = database.ideaDao()
    private val taskDao = database.taskDao()
    private val attachmentDao = database.attachmentDao()
    private val timelineDao = database.timelineDao()
    private val categoryDao = database.categoryDao()

    val activeIdeas: Flow<List<IdeaEntity>> = ideaDao.getAllActiveIdeas()
    val favoriteIdeas: Flow<List<IdeaEntity>> = ideaDao.getFavoriteIdeas()
    val recycleBinIdeas: Flow<List<IdeaEntity>> = ideaDao.getRecycleBinIdeas()
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAllTasks()
    val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    val totalIdeasCount: Flow<Int> = ideaDao.getTotalIdeasCount()
    val completedIdeasCount: Flow<Int> = ideaDao.getCompletedIdeasCount()
    val favoriteIdeasCount: Flow<Int> = ideaDao.getFavoriteIdeasCount()
    val totalTasksCount: Flow<Int> = taskDao.getTotalTasksCount()
    val completedTasksCount: Flow<Int> = taskDao.getCompletedTasksCount()

    fun observeIdea(id: Long): Flow<IdeaEntity?> = ideaDao.observeIdeaById(id)
    fun observeTasksForIdea(ideaId: Long): Flow<List<TaskEntity>> = taskDao.getTasksForIdea(ideaId)
    fun observeAttachmentsForIdea(ideaId: Long): Flow<List<AttachmentEntity>> = attachmentDao.getAttachmentsForIdea(ideaId)
    fun observeTimelineForIdea(ideaId: Long): Flow<List<TimelineEntity>> = timelineDao.getTimelineForIdea(ideaId)

    suspend fun getIdea(id: Long): IdeaEntity? = ideaDao.getIdeaById(id)

    suspend fun saveIdea(
        id: Long = 0,
        title: String,
        description: String,
        category: String,
        tags: String,
        priority: String,
        status: String,
        colorLabelHex: String = "#007AFF",
        notes: String = "",
        targetDate: String? = null
    ): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (id == 0L) {
            val entity = IdeaEntity(
                title = title,
                description = description,
                category = category,
                tags = tags,
                priority = priority,
                status = status,
                colorLabelHex = colorLabelHex,
                notes = notes,
                targetDate = targetDate,
                createdAt = now,
                updatedAt = now
            )
            val newId = ideaDao.insertIdea(entity)
            timelineDao.insertTimelineEntry(
                TimelineEntity(
                    ideaId = newId,
                    title = "Idea Created",
                    description = "Captured initial idea under $category category.",
                    timestamp = now
                )
            )
            newId
        } else {
            val existing = ideaDao.getIdeaById(id)
            if (existing != null) {
                val updated = existing.copy(
                    title = title,
                    description = description,
                    category = category,
                    tags = tags,
                    priority = priority,
                    status = status,
                    colorLabelHex = colorLabelHex,
                    notes = notes,
                    targetDate = targetDate,
                    updatedAt = now
                )
                ideaDao.updateIdea(updated)
                if (existing.status != status) {
                    timelineDao.insertTimelineEntry(
                        TimelineEntity(
                            ideaId = id,
                            title = "Status Changed",
                            description = "Lifecycle moved from ${existing.status} to $status",
                            timestamp = now
                        )
                    )
                }
            }
            id
        }
    }

    suspend fun updateIdeaFields(idea: IdeaEntity) = withContext(Dispatchers.IO) {
        ideaDao.updateIdea(idea.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFavorite(ideaId: Long) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId) ?: return@withContext
        val updated = idea.copy(isFavorite = !idea.isFavorite, updatedAt = System.currentTimeMillis())
        ideaDao.updateIdea(updated)
    }

    suspend fun togglePin(ideaId: Long) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId) ?: return@withContext
        val updated = idea.copy(isPinned = !idea.isPinned, updatedAt = System.currentTimeMillis())
        ideaDao.updateIdea(updated)
    }

    suspend fun setIdeaStatus(ideaId: Long, newStatus: String) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId) ?: return@withContext
        if (idea.status != newStatus) {
            val now = System.currentTimeMillis()
            val updated = idea.copy(status = newStatus, updatedAt = now)
            ideaDao.updateIdea(updated)
            timelineDao.insertTimelineEntry(
                TimelineEntity(
                    ideaId = ideaId,
                    title = "Lifecycle Transition",
                    description = "Advanced stage to $newStatus",
                    timestamp = now
                )
            )
        }
    }

    suspend fun duplicateIdea(ideaId: Long): Long = withContext(Dispatchers.IO) {
        val original = ideaDao.getIdeaById(ideaId) ?: return@withContext 0L
        val now = System.currentTimeMillis()
        val copy = original.copy(
            id = 0,
            title = "${original.title} (Copy)",
            createdAt = now,
            updatedAt = now,
            isPinned = false
        )
        val newId = ideaDao.insertIdea(copy)
        timelineDao.insertTimelineEntry(
            TimelineEntity(
                ideaId = newId,
                title = "Duplicated",
                description = "Created from original idea '${original.title}'",
                timestamp = now
            )
        )
        newId
    }

    suspend fun moveToRecycleBin(ideaId: Long) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId) ?: return@withContext
        val now = System.currentTimeMillis()
        ideaDao.updateIdea(idea.copy(isInRecycleBin = true, deletedAt = now, updatedAt = now))
    }

    suspend fun restoreFromRecycleBin(ideaId: Long) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId) ?: return@withContext
        ideaDao.updateIdea(idea.copy(isInRecycleBin = false, deletedAt = null, updatedAt = System.currentTimeMillis()))
    }

    suspend fun deletePermanently(ideaId: Long) = withContext(Dispatchers.IO) {
        val idea = ideaDao.getIdeaById(ideaId)
        if (idea != null) {
            ideaDao.deleteIdeaPermanently(idea)
        }
    }

    suspend fun emptyRecycleBin() = withContext(Dispatchers.IO) {
        ideaDao.emptyRecycleBin()
    }

    // Tasks
    suspend fun saveTask(task: TaskEntity): Long = withContext(Dispatchers.IO) {
        if (task.id == 0L) {
            taskDao.insertTask(task)
        } else {
            taskDao.updateTask(task)
            task.id
        }
    }

    suspend fun toggleTaskCompletion(task: TaskEntity) = withContext(Dispatchers.IO) {
        val updated = task.copy(
            isCompleted = !task.isCompleted,
            status = if (!task.isCompleted) "COMPLETED" else "TO_DO"
        )
        taskDao.updateTask(updated)
    }

    suspend fun deleteTask(task: TaskEntity) = withContext(Dispatchers.IO) {
        taskDao.deleteTask(task)
    }

    // Attachments
    suspend fun addAttachment(ideaId: Long, type: String, uriOrUrl: String, title: String, durationOrSize: String? = null) = withContext(Dispatchers.IO) {
        val attachment = AttachmentEntity(
            ideaId = ideaId,
            type = type,
            uriOrUrl = uriOrUrl,
            title = title,
            durationOrSize = durationOrSize
        )
        attachmentDao.insertAttachment(attachment)
    }

    suspend fun deleteAttachment(attachment: AttachmentEntity) = withContext(Dispatchers.IO) {
        attachmentDao.deleteAttachment(attachment)
    }

    // Categories
    suspend fun addCategory(name: String, colorHex: String = "#007AFF") = withContext(Dispatchers.IO) {
        categoryDao.insertCategory(CategoryEntity(name = name, colorHex = colorHex))
    }

    // Initial Data Seeding
    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val categories = categoryDao.getAllCategories().first()
        if (categories.isEmpty()) {
            val defaultCategories = listOf(
                CategoryEntity(name = "Personal", colorHex = "#FF9500"),
                CategoryEntity(name = "Business", colorHex = "#34C759"),
                CategoryEntity(name = "Study", colorHex = "#AF52DE"),
                CategoryEntity(name = "App", colorHex = "#007AFF"),
                CategoryEntity(name = "YouTube", colorHex = "#FF3B30"),
                CategoryEntity(name = "Startup", colorHex = "#5856D6")
            )
            categoryDao.insertCategories(defaultCategories)

            // Seed initial demo ideas so user gets instant value
            val now = System.currentTimeMillis()
            val demoIdea1 = ideaDao.insertIdea(
                IdeaEntity(
                    title = "AI-Assisted Minimalist Journal",
                    description = "An offline Android app that offers gentle reflective writing prompts and auto-summarizes weekly mood patterns.",
                    category = "App",
                    tags = "Android, Kotlin, Offline, Journal",
                    priority = "HIGH",
                    status = "BUILDING",
                    isFavorite = true,
                    isPinned = true,
                    colorLabelHex = "#007AFF",
                    createdAt = now - 86400000 * 3,
                    updatedAt = now - 3600000,
                    problemsJson = "[\"Current journal apps require costly cloud subscriptions.\",\"Lack of privacy for deeply personal thoughts.\"]",
                    improvementsJson = "[\"Add local encryption for backup files.\",\"Implement dark mode and biometric app lock.\"]",
                    notes = "Core layout inspired by Apple Notes & Health app interface."
                )
            )

            timelineDao.insertTimelineEntry(
                TimelineEntity(ideaId = demoIdea1, title = "Idea Captured", description = "Initial concept defined.", timestamp = now - 86400000 * 3)
            )
            timelineDao.insertTimelineEntry(
                TimelineEntity(ideaId = demoIdea1, title = "Advanced to Building", description = "Prototypes created in Jetpack Compose.", timestamp = now - 3600000)
            )

            taskDao.insertTask(
                TaskEntity(ideaId = demoIdea1, title = "Design Material 3 wireframes", status = "COMPLETED", priority = "HIGH", isCompleted = true)
            )
            taskDao.insertTask(
                TaskEntity(ideaId = demoIdea1, title = "Implement Room database schema", status = "IN_PROGRESS", priority = "URGENT", isCompleted = false)
            )
            taskDao.insertTask(
                TaskEntity(ideaId = demoIdea1, title = "Build biometric authentication dialog", status = "TO_DO", priority = "MEDIUM", isCompleted = false)
            )

            val demoIdea2 = ideaDao.insertIdea(
                IdeaEntity(
                    title = "Automated YouTube Tech Series",
                    description = "Produce 10-minute deep dives into modern mobile UI design trends and clean architecture patterns.",
                    category = "YouTube",
                    tags = "Video, Tech, Compose, Design",
                    priority = "MEDIUM",
                    status = "PLANNING",
                    isFavorite = true,
                    colorLabelHex = "#FF3B30",
                    createdAt = now - 86400000 * 5,
                    updatedAt = now - 86400000,
                    problemsJson = "[\"Video editing takes too long without template workflows.\"]",
                    improvementsJson = "[\"Create a standardized Screenflow intro script.\"]",
                    notes = "Target bi-weekly release schedule."
                )
            )

            timelineDao.insertTimelineEntry(
                TimelineEntity(ideaId = demoIdea2, title = "Idea Captured", description = "Brainstormed content roadmap.", timestamp = now - 86400000 * 5)
            )

            taskDao.insertTask(
                TaskEntity(ideaId = demoIdea2, title = "Script Episode 1: Apple UI in Jetpack Compose", status = "TO_DO", priority = "HIGH", isCompleted = false)
            )

            val demoIdea3 = ideaDao.insertIdea(
                IdeaEntity(
                    title = "Micro-SaaS Invoicing Tool",
                    description = "Ultra simple offline invoice generator for freelancers with instant PDF export.",
                    category = "Startup",
                    tags = "SaaS, Invoice, Finance",
                    priority = "URGENT",
                    status = "IMPROVING",
                    isFavorite = false,
                    colorLabelHex = "#34C759",
                    createdAt = now - 86400000 * 7,
                    updatedAt = now - 86400000 * 2,
                    problemsJson = "[\"Tax calculations vary by region.\"]",
                    improvementsJson = "[\"Allow customizable tax presets per client.\"]"
                )
            )

            timelineDao.insertTimelineEntry(
                TimelineEntity(ideaId = demoIdea3, title = "Idea Captured", description = "Researched freelancer pain points.", timestamp = now - 86400000 * 7)
            )
        }
    }
}
