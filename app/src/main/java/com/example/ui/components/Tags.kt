package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class TagSize {
    SM, MD, LG
}

/**
 * TagGroup wraps a group of tags with an optional section label and sizing configuration.
 */
@Composable
fun TagGroup(
    label: String? = null,
    size: TagSize = TagSize.MD,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!label.isNullOrBlank()) {
            val labelStyle = when (size) {
                TagSize.SM -> MaterialTheme.typography.labelSmall
                TagSize.MD -> MaterialTheme.typography.titleMedium
                TagSize.LG -> MaterialTheme.typography.titleLarge
            }
            Text(
                text = label,
                style = labelStyle,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        content()
    }
}

/**
 * TagList displays children in a horizontal row with consistent spacing.
 */
@Composable
fun TagList(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

/**
 * Base Tag component matching IdeaVault's design system:
 * - Rounded pill shape
 * - Default: light gray background (#F5F5F7), dark text (#1C1C1E)
 * - Selected: blue accent background (#007AFF), white text
 * - Press interaction: subtle scale-down (0.96f)
 * - Smooth transition (0.18s) on state changes
 * - Optional avatar badge or status dot prefix
 */
@Composable
fun Tag(
    text: String,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    size: TagSize = TagSize.MD,
    avatarSrc: String? = null,
    avatarText: String? = null,
    dot: Boolean = false,
    dotColor: Color = Color(0xFF34C759),
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioLowBouncy
        ),
        label = "tagScale"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF007AFF) else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(durationMillis = 180),
        label = "tagBgColor"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 180),
        label = "tagTextColor"
    )

    val (height, horizontalPadding, fontSize, iconSize) = when (size) {
        TagSize.SM -> TagDimensions(28.dp, 10.dp, 12.sp, 12.dp)
        TagSize.MD -> TagDimensions(34.dp, 14.dp, 14.sp, 16.dp)
        TagSize.LG -> TagDimensions(40.dp, 18.dp, 16.sp, 18.dp)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) Color(0xFF007AFF) else Color.Transparent
        ),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (testTag != null) Modifier.testTag(testTag) else Modifier
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier
                .height(height)
                .padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val displayAvatar = avatarText ?: avatarSrc
            if (!displayAvatar.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White.copy(alpha = 0.25f) else Color(0xFF007AFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayAvatar.take(1).uppercase(),
                        color = Color.White,
                        fontSize = (fontSize.value * 0.7f).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (dot) {
                Box(
                    modifier = Modifier
                        .size(iconSize * 0.55f)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else dotColor)
                )
            }

            Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )

            if (onRemove != null) {
                Box(
                    modifier = Modifier
                        .size(iconSize)
                        .clip(CircleShape)
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove tag",
                        tint = if (isSelected) Color.White else Color(0xFF8E8E93),
                        modifier = Modifier.size(iconSize * 0.8f)
                    )
                }
            }
        }
    }
}

private data class TagDimensions(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSize: androidx.compose.ui.unit.TextUnit,
    val iconSize: Dp
)

/**
 * Interactive Tag Selector combining TagGroup, TagList, multi-select Tag toggling,
 * category pre-selection highlight, and an inline '+' custom tag addition chip.
 */
@Composable
fun InteractiveTagSelector(
    label: String = "Tags",
    selectedTags: List<String>,
    availableTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    onAddNewTag: (String) -> Unit,
    categoryName: String? = null,
    size: TagSize = TagSize.MD,
    modifier: Modifier = Modifier
) {
    var isAddingNew by remember { mutableStateOf(false) }
    var newTagInput by remember { mutableStateOf("") }

    TagGroup(
        label = label,
        size = size,
        modifier = modifier
    ) {
        TagList {
            // Display available tags
            availableTags.distinct().forEach { tagText ->
                val isSelected = selectedTags.any { it.equals(tagText, ignoreCase = true) }
                val isCategoryMatch = categoryName != null && categoryName.equals(tagText, ignoreCase = true)

                Tag(
                    text = tagText,
                    isSelected = isSelected,
                    dot = isSelected || isCategoryMatch,
                    dotColor = if (isCategoryMatch) Color(0xFFFF9500) else Color(0xFF34C759),
                    avatarText = if (isCategoryMatch) tagText.take(1) else null,
                    size = size,
                    onClick = {
                        val updated = if (isSelected) {
                            selectedTags.filterNot { it.equals(tagText, ignoreCase = true) }
                        } else {
                            selectedTags + tagText
                        }
                        onTagsChanged(updated)
                    },
                    testTag = "tag_chip_${tagText}"
                )
            }

            // Inline "+ Add Tag" chip / text input field
            if (isAddingNew) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, Color(0xFF007AFF))
                ) {
                    Row(
                        modifier = Modifier
                            .height(if (size == TagSize.SM) 28.dp else if (size == TagSize.LG) 40.dp else 34.dp)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = newTagInput,
                            onValueChange = { newTagInput = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(Color(0xFF007AFF)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newTagInput.isNotBlank()) {
                                        val tag = newTagInput.trim()
                                        onAddNewTag(tag)
                                        if (!selectedTags.any { it.equals(tag, ignoreCase = true) }) {
                                            onTagsChanged(selectedTags + tag)
                                        }
                                        newTagInput = ""
                                        isAddingNew = false
                                    }
                                }
                            ),
                            modifier = Modifier
                                .widthIn(min = 60.dp, max = 120.dp)
                                .testTag("input_new_tag_inline")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = {
                                if (newTagInput.isNotBlank()) {
                                    val tag = newTagInput.trim()
                                    onAddNewTag(tag)
                                    if (!selectedTags.any { it.equals(tag, ignoreCase = true) }) {
                                        onTagsChanged(selectedTags + tag)
                                    }
                                    newTagInput = ""
                                }
                                isAddingNew = false
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Confirm Tag",
                                tint = Color(0xFF007AFF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else {
                Tag(
                    text = "+ Tag",
                    isSelected = false,
                    onClick = { isAddingNew = true },
                    size = size,
                    dot = false,
                    avatarText = null,
                    modifier = Modifier.testTag("btn_add_tag_chip")
                )
            }
        }
    }
}
