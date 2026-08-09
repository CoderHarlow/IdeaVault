package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferences
import com.example.data.local.entity.*
import com.example.data.model.IdeaLifecycle
import com.example.data.model.PriorityLevel
import com.example.data.model.SimpleTextItem
import com.example.data.repository.IdeaVaultRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption(val displayName: String) {
    NEWEST("Newest First"),
    OLDEST("Oldest First"),
    PRIORITY("Highest Priority"),
    TITLE("Title A-Z"),
    DUE_DATE("Due Date")
}

data class FilterState(
    val searchQuery: String = "",
    val categoryFilter: String? = null,
    val statusFilter: String? = null,
    val priorityFilter: String? = null,
    val favoriteOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST
)

class IdeaVaultViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: IdeaVaultRepository
    private val userPreferences = UserPreferences(application)

    init {
        val db = AppDatabase.getInstance(application)
        repository = IdeaVaultRepository(db)
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    // Settings State
    val isDarkMode: StateFlow<Boolean> = userPreferences.isDarkMode
    val isAppLockEnabled: StateFlow<Boolean> = userPreferences.isAppLockEnabled
    val isBiometricEnabled: StateFlow<Boolean> = userPreferences.isBiometricEnabled
    val isPinSet: StateFlow<Boolean> = userPreferences.pinHash
        .map<String?, Boolean> { hash -> hash != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, userPreferences.pinHash.value != null)

    private val _isAppLocked = MutableStateFlow(
        userPreferences.isAppLockEnabled.value && userPreferences.pinHash.value != null
    )
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _lastDeletedIdea = MutableStateFlow<IdeaEntity?>(null)
    val lastDeletedIdea: StateFlow<IdeaEntity?> = _lastDeletedIdea.asStateFlow()

    // All active ideas with applied filtering & sorting
    val activeIdeas: StateFlow<List<IdeaEntity>> = combine(
        repository.activeIdeas,
        _filterState
    ) { ideas, filter ->
        ideas.filter { idea ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                    idea.title.contains(filter.searchQuery, ignoreCase = true) ||
                    idea.description.contains(filter.searchQuery, ignoreCase = true) ||
                    idea.tags.contains(filter.searchQuery, ignoreCase = true)

            val matchesCategory = filter.categoryFilter.isNullOrBlank() ||
                    idea.category.equals(filter.categoryFilter, ignoreCase = true)

            val matchesStatus = filter.statusFilter.isNullOrBlank() ||
                    idea.status.equals(filter.statusFilter, ignoreCase = true)

            val matchesPriority = filter.priorityFilter.isNullOrBlank() ||
                    idea.priority.equals(filter.priorityFilter, ignoreCase = true)

            val matchesFav = !filter.favoriteOnly || idea.isFavorite

            matchesQuery && matchesCategory && matchesStatus && matchesPriority && matchesFav
        }.sortedWith { a, b ->
            when (filter.sortOption) {
                SortOption.NEWEST -> b.updatedAt.compareTo(a.updatedAt)
                SortOption.OLDEST -> a.updatedAt.compareTo(b.updatedAt)
                SortOption.PRIORITY -> {
                    val pA = PriorityLevel.fromString(a.priority).ordinal
                    val pB = PriorityLevel.fromString(b.priority).ordinal
                    pB.compareTo(pA)
                }
                SortOption.TITLE -> a.title.compareTo(b.title, ignoreCase = true)
                SortOption.DUE_DATE -> {
                    val dateA = if (a.targetDate.isNullOrBlank() || a.targetDate.equals("Lifetime", ignoreCase = true)) null else a.targetDate
                    val dateB = if (b.targetDate.isNullOrBlank() || b.targetDate.equals("Lifetime", ignoreCase = true)) null else b.targetDate
                    if (dateA == null && dateB == null) 0
                    else if (dateA == null) 1
                    else if (dateB == null) -1
                    else dateA.compareTo(dateB, ignoreCase = true)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentIdeas: StateFlow<List<IdeaEntity>> = repository.activeIdeas
        .map { list -> list.take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActiveIdeas: StateFlow<List<IdeaEntity>> = repository.activeIdeas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIdeas: StateFlow<List<IdeaEntity>> = repository.favoriteIdeas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recycleBinIdeas: StateFlow<List<IdeaEntity>> = repository.recycleBinIdeas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _customTags = kotlinx.coroutines.flow.MutableStateFlow<List<String>>(
        listOf("Mobile", "Design", "AI", "Sprint1", "Urgent", "Personal", "Work", "Feature")
    )

    val allTags: StateFlow<List<String>> = kotlinx.coroutines.flow.combine(repository.activeIdeas, allTasks, _customTags) { ideas: List<IdeaEntity>, tasks: List<TaskEntity>, custom: List<String> ->
        val ideaTags = ideas.flatMap { it.tags.split(",") }.map { it.trim() }.filter { it.isNotBlank() }
        val taskTags = tasks.flatMap { it.tags.split(",") }.map { it.trim() }.filter { it.isNotBlank() }
        (custom + ideaTags + taskTags).distinct()
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        listOf("Mobile", "Design", "AI", "Sprint1", "Urgent", "Personal", "Work", "Feature")
    )

    fun addCustomTag(tag: String) {
        if (tag.isNotBlank()) {
            _customTags.value = (_customTags.value + tag.trim()).distinct()
        }
    }

    val totalIdeasCount: StateFlow<Int> = repository.totalIdeasCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedIdeasCount: StateFlow<Int> = repository.completedIdeasCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favoriteIdeasCount: StateFlow<Int> = repository.favoriteIdeasCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalTasksCount: StateFlow<Int> = repository.totalTasksCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedTasksCount: StateFlow<Int> = repository.completedTasksCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Filter Actions
    fun setSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun setCategoryFilter(category: String?) {
        _filterState.value = _filterState.value.copy(categoryFilter = category)
    }

    fun setStatusFilter(status: String?) {
        _filterState.value = _filterState.value.copy(statusFilter = status)
    }

    fun setPriorityFilter(priority: String?) {
        _filterState.value = _filterState.value.copy(priorityFilter = priority)
    }

    fun setFavoriteOnly(favoriteOnly: Boolean) {
        _filterState.value = _filterState.value.copy(favoriteOnly = favoriteOnly)
    }

    fun setSortOption(sortOption: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sortOption)
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    // Idea CRUD
    fun getIdeaFlow(id: Long): Flow<IdeaEntity?> = repository.observeIdea(id)
    fun getTasksForIdea(ideaId: Long): Flow<List<TaskEntity>> = repository.observeTasksForIdea(ideaId)
    fun getAttachmentsForIdea(ideaId: Long): Flow<List<AttachmentEntity>> = repository.observeAttachmentsForIdea(ideaId)
    fun getTimelineForIdea(ideaId: Long): Flow<List<TimelineEntity>> = repository.observeTimelineForIdea(ideaId)

    fun saveIdea(
        id: Long = 0,
        title: String,
        description: String,
        category: String,
        tags: String,
        priority: String,
        status: String,
        colorLabelHex: String = "#007AFF",
        notes: String = "",
        targetDate: String? = null,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val savedId = repository.saveIdea(
                id = id,
                title = title,
                description = description,
                category = category,
                tags = tags,
                priority = priority,
                status = status,
                colorLabelHex = colorLabelHex,
                notes = notes,
                targetDate = targetDate
            )
            onSaved(savedId)
        }
    }

    fun toggleFavorite(ideaId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(ideaId)
        }
    }

    fun togglePin(ideaId: Long) {
        viewModelScope.launch {
            repository.togglePin(ideaId)
        }
    }

    fun setIdeaStatus(ideaId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.setIdeaStatus(ideaId, newStatus)
        }
    }

    fun advanceLifecycle(idea: IdeaEntity) {
        val currentStage = IdeaLifecycle.fromString(idea.status)
        val nextOrdinal = (currentStage.ordinal + 1) % IdeaLifecycle.entries.size
        val nextStage = IdeaLifecycle.entries[nextOrdinal]
        setIdeaStatus(idea.id, nextStage.name)
    }

    fun duplicateIdea(ideaId: Long, onDuplicated: (Long) -> Unit = {}) {
        viewModelScope.launch {
            val newId = repository.duplicateIdea(ideaId)
            onDuplicated(newId)
        }
    }

    fun deleteIdeaToRecycleBin(ideaId: Long) {
        viewModelScope.launch {
            val idea = repository.getIdea(ideaId)
            if (idea != null) {
                _lastDeletedIdea.value = idea
                repository.moveToRecycleBin(ideaId)
            }
        }
    }

    fun undoDeleteIdea() {
        viewModelScope.launch {
            val last = _lastDeletedIdea.value
            if (last != null) {
                repository.restoreFromRecycleBin(last.id)
                _lastDeletedIdea.value = null
            }
        }
    }

    fun restoreIdea(ideaId: Long) {
        viewModelScope.launch {
            repository.restoreFromRecycleBin(ideaId)
        }
    }

    fun deleteIdeaPermanently(ideaId: Long) {
        viewModelScope.launch {
            repository.deletePermanently(ideaId)
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            repository.emptyRecycleBin()
        }
    }

    // Problems & Improvements update helpers
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, SimpleTextItem::class.java)
    private val jsonAdapter = moshi.adapter<List<SimpleTextItem>>(listType)

    fun parseTextItems(json: String): List<SimpleTextItem> {
        if (json.isBlank()) return emptyList()
        return try {
            jsonAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addProblemToIdea(idea: IdeaEntity, text: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.problemsJson).toMutableList()
            list.add(SimpleTextItem(text = text))
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(problemsJson = updatedJson))
        }
    }

    fun toggleProblemResolved(idea: IdeaEntity, problemId: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.problemsJson).map {
                if (it.id == problemId) it.copy(isResolved = !it.isResolved) else it
            }
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(problemsJson = updatedJson))
        }
    }

    fun removeProblemFromIdea(idea: IdeaEntity, problemId: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.problemsJson).filter { it.id != problemId }
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(problemsJson = updatedJson))
        }
    }

    fun addImprovementToIdea(idea: IdeaEntity, text: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.improvementsJson).toMutableList()
            list.add(SimpleTextItem(text = text))
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(improvementsJson = updatedJson))
        }
    }

    fun toggleImprovementResolved(idea: IdeaEntity, improvementId: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.improvementsJson).map {
                if (it.id == improvementId) it.copy(isResolved = !it.isResolved) else it
            }
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(improvementsJson = updatedJson))
        }
    }

    fun removeImprovementFromIdea(idea: IdeaEntity, improvementId: String) {
        viewModelScope.launch {
            val list = parseTextItems(idea.improvementsJson).filter { it.id != improvementId }
            val updatedJson = jsonAdapter.toJson(list)
            repository.updateIdeaFields(idea.copy(improvementsJson = updatedJson))
        }
    }

    fun updateIdeaNotes(idea: IdeaEntity, notes: String) {
        viewModelScope.launch {
            repository.updateIdeaFields(idea.copy(notes = notes))
        }
    }

    // Tasks
    fun saveTask(ideaId: Long? = null, title: String, priority: String = "MEDIUM", dueDate: Long? = null, tags: String = "") {
        viewModelScope.launch {
            repository.saveTask(
                TaskEntity(
                    ideaId = ideaId,
                    title = title,
                    priority = priority,
                    dueDate = dueDate,
                    tags = tags
                )
            )
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Attachments
    fun addAttachment(ideaId: Long, type: String, uriOrUrl: String, title: String, durationOrSize: String? = null) {
        viewModelScope.launch {
            repository.addAttachment(ideaId, type, uriOrUrl, title, durationOrSize)
        }
    }

    fun deleteAttachment(attachment: AttachmentEntity) {
        viewModelScope.launch {
            repository.deleteAttachment(attachment)
        }
    }

    // Categories
    fun addCategory(name: String) {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.addCategory(name.trim())
            }
        }
    }

    // Settings & PIN Lock
    fun toggleDarkMode() {
        userPreferences.setDarkMode(!userPreferences.isDarkMode.value)
    }

    fun setPinCode(pin: String?) {
        userPreferences.setPinCode(pin)
        _isAppLocked.value = false
    }

    fun verifyCurrentPin(pin: String): Boolean {
        return userPreferences.verifyPin(pin)
    }

    fun unlockApp(pin: String): Boolean {
        if (userPreferences.verifyPin(pin)) {
            _isAppLocked.value = false
            return true
        }
        return false
    }

    fun unlockAppWithBiometric() {
        _isAppLocked.value = false
    }

    fun lockApp() {
        if (userPreferences.isAppLockEnabled.value && userPreferences.pinHash.value != null) {
            _isAppLocked.value = true
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        userPreferences.setBiometricEnabled(enabled)
    }

    fun checkAppLockOnStartOrResume() {
        if (userPreferences.isAppLockEnabled.value && userPreferences.pinHash.value != null) {
            _isAppLocked.value = true
        }
    }
}
