package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppleCard
import com.example.ui.viewmodel.IdeaVaultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: IdeaVaultViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalIdeas by viewModel.totalIdeasCount.collectAsState()
    val completedIdeas by viewModel.completedIdeasCount.collectAsState()
    val favoriteIdeas by viewModel.favoriteIdeasCount.collectAsState()
    val totalTasks by viewModel.totalTasksCount.collectAsState()
    val completedTasks by viewModel.completedTasksCount.collectAsState()
    val ideas by viewModel.activeIdeas.collectAsState()

    val activeProjectsCount = (totalIdeas - completedIdeas).coerceAtLeast(0)
    val taskCompletionRate = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
    val ideaCompletionRate = if (totalIdeas > 0) completedIdeas.toFloat() / totalIdeas else 0f

    // Vault Health Score (0 - 100)
    val healthScore = remember(totalIdeas, totalTasks, completedIdeas, completedTasks) {
        if (totalIdeas == 0 && totalTasks == 0) 50
        else {
            val ideaComponent = ideaCompletionRate * 40f
            val taskComponent = taskCompletionRate * 50f
            val activityBonus = (totalIdeas.coerceAtMost(10) * 1f)
            (ideaComponent + taskComponent + activityBonus).toInt().coerceIn(10, 100)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Vault Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("btn_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Standout Soft-Green Gradient Hero Card
            GradientHeroStatCard(
                title = "Active Projects",
                value = "$activeProjectsCount Active",
                subtitle = "$completedIdeas Completed",
                progress = if (totalIdeas > 0) activeProjectsCount.toFloat() / totalIdeas else 0f,
                gradientColors = listOf(Color(0xFFE8F5E9), Color(0xFFC8E6C9)),
                contentColor = Color(0xFF1B5E20)
            )

            // Arc Gauge: Vault Health Score
            ArcGauge(
                score = healthScore,
                title = "Vault Productivity Score",
                subtitle = "Calculated from completed tasks & project flow"
            )

            // Circular Progress Rings
            Text(
                text = "Execution Rates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CircularProgressRingCard(
                    title = "Task Rate",
                    valueText = "$completedTasks / $totalTasks",
                    percentage = taskCompletionRate,
                    ringColor = Color(0xFF34C759),
                    icon = Icons.Default.CheckCircle,
                    subtitle = "Tasks Done",
                    modifier = Modifier.weight(1f)
                )

                CircularProgressRingCard(
                    title = "Idea Rate",
                    valueText = "$completedIdeas / $totalIdeas",
                    percentage = ideaCompletionRate,
                    ringColor = Color(0xFF007AFF),
                    icon = Icons.Default.Lightbulb,
                    subtitle = "Ideas Built",
                    modifier = Modifier.weight(1f)
                )
            }

            // Dot Matrix Bar Visualizations
            Text(
                text = "Volume Metrics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            DotMatrixCard(
                title = "Total Captured Ideas",
                count = totalIdeas,
                totalDots = 10,
                accentColor = Color(0xFF007AFF),
                icon = Icons.Default.Lightbulb
            )

            DotMatrixCard(
                title = "Favorite Ideas Saved",
                count = favoriteIdeas,
                totalDots = 10,
                accentColor = Color(0xFFFF9500),
                icon = Icons.Default.Star
            )

            // Category Breakdown with Dot Matrix Progress
            Text(
                text = "Distribution by Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            val categoryCounts = remember(ideas) {
                ideas.groupBy { it.category }.mapValues { it.value.size }
            }

            if (categoryCounts.isEmpty()) {
                AppleCard(cornerRadius = 16.dp) {
                    Text(
                        text = "No categorized ideas captured yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                categoryCounts.forEach { (categoryName, count) ->
                    val percentage = if (totalIdeas > 0) count.toFloat() / totalIdeas else 0f
                    DotMatrixCard(
                        title = "$categoryName (${(percentage * 100).toInt()}%)",
                        count = count,
                        totalDots = 10,
                        accentColor = Color(0xFFAF52DE),
                        icon = Icons.Default.Folder
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ArcGauge(
    score: Int,
    maxScore: Int = 100,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    AppleCard(cornerRadius = 24.dp, modifier = modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            val progress = (score.toFloat() / maxScore.toFloat()).coerceIn(0f, 1f)
            val strokeWidth = 14.dp
            val primaryColor = if (score >= 70) Color(0xFF34C759) else if (score >= 40) Color(0xFF007AFF) else Color(0xFFFF9500)
            val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)

            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.size(width = 200.dp, height = 110.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = strokeWidth.toPx()
                    val arcSize = Size(size.width - strokePx, (size.height * 2) - strokePx)
                    val topLeft = Offset(strokePx / 2f, strokePx / 2f)

                    // Background Track Arc (180 deg)
                    drawArc(
                        color = trackColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Filled Progress Arc
                    drawArc(
                        color = primaryColor,
                        startAngle = 180f,
                        sweepAngle = 180f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp,
                        color = primaryColor
                    )
                    Text(
                        text = "HEALTH INDEX",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CircularProgressRingCard(
    title: String,
    valueText: String,
    percentage: Float,
    ringColor: Color,
    icon: ImageVector,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    AppleCard(cornerRadius = 20.dp, modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp)
            ) {
                CircularProgressIndicator(
                    progress = { percentage.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxSize(),
                    color = ringColor,
                    strokeWidth = 8.dp,
                    trackColor = ringColor.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${(percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DotMatrixCard(
    title: String,
    count: Int,
    totalDots: Int = 10,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    AppleCard(cornerRadius = 20.dp, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dot matrix row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val filledCount = count.coerceIn(0, totalDots)
                for (i in 0 until totalDots) {
                    val isFilled = i < filledCount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) accentColor else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun GradientHeroStatCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    gradientColors: List<Color>,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradientColors))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = contentColor.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(contentColor.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Progress segment bar
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = contentColor,
                    trackColor = contentColor.copy(alpha = 0.2f)
                )
            }
        }
    }
}

