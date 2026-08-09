package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.InteractiveTagSelector
import com.example.ui.components.TagSize
import com.example.data.model.IdeaLifecycle
import com.example.data.model.PriorityLevel
import com.example.ui.components.getTagAvatarColor
import com.example.ui.viewmodel.IdeaVaultViewModel

@Composable
fun StyledFormField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String,
    leadingIcon: ImageVector,
    singleLine: Boolean = false,
    minLines: Int = 1,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "fieldScale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 0.dp,
            color = if (isFocused) Color(0xFF007AFF).copy(alpha = 0.5f) else Color.Transparent
        ),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = if (singleLine) 12.dp else 14.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isFocused) Color(0xFF007AFF) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(top = if (singleLine) 0.dp else 2.dp)
                    .size(20.dp)
            )

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                minLines = minLines,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(Color(0xFF007AFF)),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isFocused = it.isFocused }
                    .testTag(testTag),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholderText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF8E8E93)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditIdeaScreen(
    viewModel: IdeaVaultViewModel,
    ideaId: Long? = null,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categories by viewModel.allCategories.collectAsState()
    val allAvailableTags by viewModel.allTags.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Personal") }
    var tagsInput by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf(PriorityLevel.MEDIUM.name) }
    var selectedStatus by remember { mutableStateOf(IdeaLifecycle.DRAFT.name) }
    var selectedColorHex by remember { mutableStateOf("#007AFF") }
    var notesInput by remember { mutableStateOf("") }

    var selectedDateOption by remember { mutableStateOf("Lifetime") }
    var selectedAttachmentType by remember { mutableStateOf<String?>(null) }

    var showNewCatDialog by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }

    // Load existing idea if editing
    LaunchedEffect(ideaId) {
        if (ideaId != null && ideaId > 0) {
            viewModel.getIdeaFlow(ideaId).collect { existing ->
                if (existing != null) {
                    title = existing.title
                    description = existing.description
                    selectedCategory = existing.category
                    tagsInput = existing.tags
                    selectedPriority = existing.priority
                    selectedStatus = existing.status
                    selectedColorHex = existing.colorLabelHex
                    notesInput = existing.notes
                    selectedDateOption = existing.targetDate ?: "Lifetime"
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Back Arrow top-left
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .testTag("btn_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Context indicator if editing
                if (ideaId != null && ideaId > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Editing #$ideaId",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Large bold heading (#heading)
            Text(
                text = if (ideaId != null && ideaId > 0) "Edit idea" else "Create new idea",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Field: Idea Title (.field)
            Column {
                Text(
                    text = "Idea Title",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                StyledFormField(
                    value = title,
                    onValueChange = { title = it },
                    placeholderText = "What's your big idea?",
                    leadingIcon = Icons.Default.Lightbulb,
                    singleLine = true,
                    testTag = "input_idea_title"
                )
            }

            // Field: Description (.field)
            Column {
                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                StyledFormField(
                    value = description,
                    onValueChange = { description = it },
                    placeholderText = "Describe the core concept, context, or goals...",
                    leadingIcon = Icons.Default.Description,
                    singleLine = false,
                    minLines = 4,
                    testTag = "input_idea_desc"
                )
            }

            // Field: Target/Due Date pills
            Column {
                Text(
                    text = "Target Date",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                val dateOptions = listOf("Lifetime", "Today", "Tomorrow", "In 3 Days", "Next Week", "In 1 Month")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(dateOptions) { option ->
                        val isSelected = selectedDateOption == option
                        Surface(
                            onClick = { selectedDateOption = option },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) Color(0xFF007AFF) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF007AFF) else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Field: Category picker with chips and + button
            Column {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory.equals(cat.name, ignoreCase = true)
                        Surface(
                            onClick = { selectedCategory = cat.name },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) Color(0xFF007AFF).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) Color(0xFF007AFF) else Color.Transparent
                            ),
                            modifier = Modifier.testTag("select_cat_${cat.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(getTagAvatarColor(cat.name)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.name.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF007AFF) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            onClick = { showNewCatDialog = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, Color(0xFF007AFF).copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Category",
                                    tint = Color(0xFF007AFF),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "New",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF007AFF)
                                )
                            }
                        }
                    }
                }
            }

            // Field: Priority Level
            Column {
                Text(
                    text = "Priority Level",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityLevel.entries.forEach { priority ->
                        val isSelected = selectedPriority.equals(priority.name, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPriority = priority.name },
                            label = { Text(priority.displayName) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_priority_${priority.name}")
                        )
                    }
                }
            }

            // Field: Lifecycle Stage
            Column {
                Text(
                    text = "Lifecycle Stage",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IdeaLifecycle.entries) { stage ->
                        val isSelected = selectedStatus.equals(stage.name, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStatus = stage.name },
                            label = { Text(stage.displayName) },
                            modifier = Modifier.testTag("select_stage_${stage.name}")
                        )
                    }
                }
            }

            // Field: Attachments Upload Tiles
            Column {
                Text(
                    text = "Attachments",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val tiles = listOf(
                        Triple("Image", Icons.Default.Image, Color(0xFF007AFF)),
                        Triple("Voice", Icons.Default.Mic, Color(0xFFFF9500)),
                        Triple("Link", Icons.Default.Link, Color(0xFF34C759)),
                        Triple("Doc", Icons.Default.Description, Color(0xFFAF52DE))
                    )
                    tiles.forEach { (label, icon, iconColor) ->
                        val isSelectedTile = selectedAttachmentType == label
                        Surface(
                            onClick = {
                                selectedAttachmentType = if (isSelectedTile) null else label
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelectedTile) iconColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelectedTile) iconColor else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(iconColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = iconColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Field: Tags
            val selectedIdeaTagsList = remember(tagsInput) {
                tagsInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
            }
            InteractiveTagSelector(
                label = "Tags",
                selectedTags = selectedIdeaTagsList,
                availableTags = allAvailableTags,
                onTagsChanged = { newTags ->
                    tagsInput = newTags.joinToString(", ")
                },
                onAddNewTag = { tag ->
                    viewModel.addCustomTag(tag)
                },
                categoryName = selectedCategory,
                size = TagSize.MD,
                modifier = Modifier.fillMaxWidth()
            )

            // Button Bar (.btn) with button1 (Save Draft), button2 (Create Idea), button3 (Cancel)
            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // button1: Draft / Clear secondary button
                    Button(
                        onClick = {
                            title = ""
                            description = ""
                            tagsInput = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Clear", fontWeight = FontWeight.SemiBold)
                    }

                    // button2: Primary Create/Update Idea button
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                viewModel.saveIdea(
                                    id = ideaId ?: 0L,
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    tags = tagsInput.trim(),
                                    priority = selectedPriority,
                                    status = selectedStatus,
                                    colorLabelHex = selectedColorHex,
                                    notes = notesInput.trim(),
                                    targetDate = if (selectedDateOption == "Lifetime") null else selectedDateOption,
                                    onSaved = { onNavigateBack() }
                                )
                            }
                        },
                        enabled = title.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF007AFF),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(2f)
                            .height(50.dp)
                            .testTag("btn_save_idea")
                    ) {
                        Text(
                            text = if (ideaId != null && ideaId > 0) "Update Idea" else "Create Idea",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                // button3: Cancel button with red text hover/accent
                Button(
                    onClick = onNavigateBack,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = Color(0xFFFF3B30)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // New Category Dialog
    if (showNewCatDialog) {
        AlertDialog(
            onDismissRequest = { showNewCatDialog = false },
            title = { Text("Add New Category") },
            text = {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    placeholder = { Text("e.g. Health, Cooking, Music") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCatName.isNotBlank()) {
                            viewModel.addCategory(newCatName.trim())
                            selectedCategory = newCatName.trim()
                            newCatName = ""
                            showNewCatDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewCatDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
