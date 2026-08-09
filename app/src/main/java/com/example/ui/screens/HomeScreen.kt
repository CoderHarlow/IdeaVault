package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.IdeaEntity
import com.example.ui.components.*
import com.example.ui.viewmodel.IdeaVaultViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: IdeaVaultViewModel,
    onNavigateToIdeas: (category: String?) -> Unit,
    onNavigateToIdeaDetail: (Long) -> Unit,
    onNavigateToCreateIdea: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToStats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filterState by viewModel.filterState.collectAsState()
    val recentIdeas by viewModel.recentIdeas.collectAsState()
    val favoriteIdeas by viewModel.favoriteIdeas.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val totalIdeas by viewModel.totalIdeasCount.collectAsState()
    val completedIdeas by viewModel.completedIdeasCount.collectAsState()
    val totalTasks by viewModel.totalTasksCount.collectAsState()
    val completedTasks by viewModel.completedTasksCount.collectAsState()

    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IdeaVault",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                IconButton(
                    onClick = onNavigateToStats,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .testTag("btn_stats_shortcut")
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Statistics",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            AppleSearchBar(
                query = filterState.searchQuery,
                onQueryChange = { query ->
                    viewModel.setSearchQuery(query)
                    if (query.isNotBlank()) {
                        onNavigateToIdeas(null)
                    }
                },
                placeholderText = "Search ideas, categories, tags...",
                testTag = "home_search_input"
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Empty State Check for 0 total ideas
            if (totalIdeas == 0) {
                HomeEmptyState(
                    onCreateIdeaClick = onNavigateToCreateIdea,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                // Categories Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { onNavigateToIdeas(null) }) {
                        Text("See All", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(
                                constraints.copy(
                                    maxWidth = constraints.maxWidth + 40.dp.roundToPx()
                                )
                            )
                            layout(placeable.width, placeable.height) {
                                placeable.place(-20.dp.roundToPx(), 0)
                            }
                        }
                        .fillMaxWidth()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            val fadeWidthPx = 24.dp.toPx()
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Black, Color.Transparent),
                                    startX = size.width - fadeWidthPx,
                                    endX = size.width
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        },
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    items(categories) { category ->
                        CategoryPill(
                            category = category.name,
                            isSelected = false,
                            onClick = { onNavigateToIdeas(category.name) },
                            modifier = Modifier.testTag("cat_pill_${category.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Favorites Section (if any)
                if (favoriteIdeas.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorites",
                                tint = Color(0xFFFF9500),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Favorites",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(favoriteIdeas) { idea ->
                            FavoriteIdeaCard(
                                idea = idea,
                                onClick = { onNavigateToIdeaDetail(idea.id) },
                                dateText = dateFormatter.format(Date(idea.updatedAt))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }

                // Recent Ideas / Continue Editing Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Continue Editing",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { onNavigateToIdeas(null) }) {
                        Text("View All", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (recentIdeas.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recent ideas to display.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    recentIdeas.forEach { idea ->
                        RecentIdeaItemCard(
                            idea = idea,
                            dateText = dateFormatter.format(Date(idea.updatedAt)),
                            onClick = { onNavigateToIdeaDetail(idea.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(idea.id) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            // Bottom spacing pass to prevent collision with FAB
            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
fun HomeEmptyState(
    onCreateIdeaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppleCard(
        cornerRadius = 24.dp,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Capture Your First Idea",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "IdeaVault keeps your app concepts, YouTube topics, and business ideas organized with tasks and status tracking.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onCreateIdeaClick,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create First Idea", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun FavoriteIdeaCard(
    idea: IdeaEntity,
    onClick: () -> Unit,
    dateText: String
) {
    IdeaVaultCard(
        idea = idea,
        onClick = onClick,
        modifier = Modifier.width(260.dp)
    )
}

@Composable
fun RecentIdeaItemCard(
    idea: IdeaEntity,
    dateText: String,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    IdeaVaultCard(
        idea = idea,
        onClick = onClick,
        onToggleFavorite = onToggleFavorite
    )
}

