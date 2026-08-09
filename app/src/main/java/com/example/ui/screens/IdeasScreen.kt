package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.IdeaEntity
import com.example.data.model.IdeaLifecycle
import com.example.ui.components.*
import com.example.ui.viewmodel.IdeaVaultViewModel
import com.example.ui.viewmodel.SortOption
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun IdeasScreen(
    viewModel: IdeaVaultViewModel,
    initialCategory: String? = null,
    initialStatus: String? = null,
    initialFavoriteOnly: Boolean = false,
    onNavigateToIdeaDetail: (Long) -> Unit,
    onNavigateToCreateIdea: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIdeas by viewModel.activeIdeas.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val categories by viewModel.allCategories.collectAsState()

    LaunchedEffect(initialCategory, initialStatus, initialFavoriteOnly) {
        if (initialCategory != null) viewModel.setCategoryFilter(initialCategory)
        if (initialStatus != null) viewModel.setStatusFilter(initialStatus)
        if (initialFavoriteOnly) viewModel.setFavoriteOnly(true)
    }

    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vault Ideas",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Box {
                    IconButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier.testTag("btn_sort_menu")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = "Sort Options",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        SortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.displayName,
                                        fontWeight = if (filterState.sortOption == option) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    viewModel.setSortOption(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            AppleSearchBar(
                query = filterState.searchQuery,
                onQueryChange = { viewModel.setSearchQuery(it) },
                placeholderText = "Search by title, description, tags...",
                testTag = "ideas_search_bar"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filters
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryPill(
                        category = "All",
                        isSelected = filterState.categoryFilter == null,
                        onClick = { viewModel.setCategoryFilter(null) },
                        modifier = Modifier.testTag("cat_all")
                    )
                }
                items(categories) { category ->
                    CategoryPill(
                        category = category.name,
                        isSelected = filterState.categoryFilter.equals(category.name, ignoreCase = true),
                        onClick = {
                            if (filterState.categoryFilter.equals(category.name, ignoreCase = true)) {
                                viewModel.setCategoryFilter(null)
                            } else {
                                viewModel.setCategoryFilter(category.name)
                            }
                        },
                        modifier = Modifier.testTag("cat_filter_${category.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Lifecycle Status Filters
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterState.statusFilter == null,
                        onClick = { viewModel.setStatusFilter(null) },
                        label = { Text("All Stages") }
                    )
                }
                items(IdeaLifecycle.entries) { stage ->
                    FilterChip(
                        selected = filterState.statusFilter.equals(stage.name, ignoreCase = true),
                        onClick = {
                            if (filterState.statusFilter.equals(stage.name, ignoreCase = true)) {
                                viewModel.setStatusFilter(null)
                            } else {
                                viewModel.setStatusFilter(stage.name)
                            }
                        },
                        label = { Text(stage.displayName) },
                        modifier = Modifier.testTag("status_chip_${stage.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activeIdeas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No Ideas Found",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No ideas match your filters",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(activeIdeas, key = { it.id }) { idea ->
                        IdeaVaultItemCard(
                            idea = idea,
                            dateText = dateFormatter.format(Date(idea.updatedAt)),
                            onClick = { onNavigateToIdeaDetail(idea.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(idea.id) },
                            onTogglePin = { viewModel.togglePin(idea.id) },
                            onDuplicate = { viewModel.duplicateIdea(idea.id) },
                            onDelete = { viewModel.deleteIdeaToRecycleBin(idea.id) },
                            onEdit = { onNavigateToCreateIdea(idea.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IdeaVaultItemCard(
    idea: IdeaEntity,
    dateText: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    var showMoreMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        IdeaVaultCard(
            idea = idea,
            onClick = onClick,
            onToggleFavorite = onToggleFavorite,
            onMoreClick = { showMoreMenu = true }
        )

        DropdownMenu(
            expanded = showMoreMenu,
            onDismissRequest = { showMoreMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (idea.isPinned) "Unpin" else "Pin") },
                onClick = {
                    onTogglePin()
                    showMoreMenu = false
                },
                leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text(if (idea.isFavorite) "Remove Favorite" else "Add Favorite") },
                onClick = {
                    onToggleFavorite()
                    showMoreMenu = false
                },
                leadingIcon = { Icon(if (idea.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("Edit") },
                onClick = {
                    onEdit()
                    showMoreMenu = false
                },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("Duplicate") },
                onClick = {
                    onDuplicate()
                    showMoreMenu = false
                },
                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) }
            )
            Divider()
            DropdownMenuItem(
                text = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
                onClick = {
                    onDelete()
                    showMoreMenu = false
                },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
            )
        }
    }
}
