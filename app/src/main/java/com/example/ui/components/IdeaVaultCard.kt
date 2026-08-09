package com.example.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.IdeaEntity
import com.example.data.model.IdeaLifecycle
import java.text.SimpleDateFormat
import java.util.*

data class IdeaCardColors(
    val backgroundColor: Color,
    val titleColor: Color,
    val subtitleColor: Color,
    val iconColor: Color,
    val borderColor: Color
)

@Composable
fun getIdeaCardColors(statusString: String): IdeaCardColors {
    val status = IdeaLifecycle.fromString(statusString)
    val isDark = isSystemInDarkTheme()

    return if (isDark) {
        val bg = when (status) {
            IdeaLifecycle.BUILDING -> Color(0xFF0F172A)
            IdeaLifecycle.DRAFT -> Color(0xFF2E1065)
            IdeaLifecycle.IMPROVING -> Color(0xFF451A03)
            IdeaLifecycle.PLANNING -> Color(0xFF431407)
            IdeaLifecycle.COMPLETED -> Color(0xFF064E3B)
            IdeaLifecycle.ARCHIVED -> Color(0xFF1E293B)
        }
        IdeaCardColors(
            backgroundColor = bg,
            titleColor = Color(0xFFFFFFFF),
            subtitleColor = Color(0xFFCBD5E1),
            iconColor = Color(0xFFFFFFFF),
            borderColor = Color(0xFF334155)
        )
    } else {
        val bg = when (status) {
            IdeaLifecycle.BUILDING -> Color(0xFFE0F2FE)
            IdeaLifecycle.DRAFT -> Color(0xFFF3E8FF)
            IdeaLifecycle.IMPROVING -> Color(0xFFFEF08A)
            IdeaLifecycle.PLANNING -> Color(0xFFFFEDD5)
            IdeaLifecycle.COMPLETED -> Color(0xFFDCFCE7)
            IdeaLifecycle.ARCHIVED -> Color(0xFFF1F5F9)
        }
        IdeaCardColors(
            backgroundColor = bg,
            titleColor = Color(0xFF0F172A),
            subtitleColor = Color(0xFF475569),
            iconColor = Color(0xFF1E293B),
            borderColor = Color(0xFFCBD5E1)
        )
    }
}

fun getTagAvatarColor(tag: String): Color {
    val colors = listOf(
        Color(0xFF007AFF),
        Color(0xFFFF9500),
        Color(0xFF34C759),
        Color(0xFFAF52DE),
        Color(0xFFFF2D55),
        Color(0xFF5856D6)
    )
    val index = kotlin.math.abs(tag.hashCode()) % colors.size
    return colors[index]
}

@Composable
fun IdeaVaultCard(
    idea: IdeaEntity,
    onClick: () -> Unit,
    onToggleFavorite: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardColors = getIdeaCardColors(idea.status)
    val dateFormat = remember { SimpleDateFormat("d MMM", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val dateStr = remember(idea.updatedAt) { dateFormat.format(Date(idea.updatedAt)) }
    val timeStr = remember(idea.updatedAt) { timeFormat.format(Date(idea.updatedAt)) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = cardColors.backgroundColor,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = cardColors.borderColor
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("idea_card_${idea.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Row: Bold title + Circular quick action button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = idea.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = cardColors.titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )

                // Small circular icon button top-right
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(cardColors.titleColor.copy(alpha = 0.12f))
                        .clickable { onMoreClick?.invoke() ?: onShare?.invoke() ?: onToggleFavorite?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (onMoreClick != null) Icons.Default.MoreVert else Icons.Default.Share,
                        contentDescription = "Actions",
                        tint = cardColors.titleColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metadata row: Calendar icon + date, Clock icon + time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = cardColors.subtitleColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = if (!idea.targetDate.isNullOrBlank() && !idea.targetDate.equals("Lifetime", ignoreCase = true)) "Target: ${idea.targetDate}" else dateStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = cardColors.subtitleColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = cardColors.subtitleColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = cardColors.subtitleColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer Pill Bar inside card
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Stacked category / tag avatar icons
                    val tagList = remember(idea.tags, idea.category) {
                        val tags = idea.tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        (listOf(idea.category) + tags).distinct()
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val displayTags = tagList.take(3)
                        displayTags.forEachIndexed { index, tag ->
                            Box(
                                modifier = Modifier
                                    .offset(x = (-6 * index).dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(getTagAvatarColor(tag))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tag.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        if (tagList.size > 3) {
                            Box(
                                modifier = Modifier
                                    .offset(x = (-6 * 3).dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE5E5EA))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+${tagList.size - 3}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF636366),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }

                    // Right: Priority pill badge
                    PriorityBadge(priorityString = idea.priority)
                }
            }
        }
    }
}
