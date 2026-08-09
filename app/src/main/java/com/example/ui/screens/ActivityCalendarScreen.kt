package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.IdeaEntity
import com.example.data.local.entity.TaskEntity
import com.example.ui.components.AppleCard
import com.example.ui.viewmodel.IdeaVaultViewModel
import java.text.SimpleDateFormat
import java.util.*

data class ActivityItem(
    val id: Long,
    val title: String,
    val isIdea: Boolean,
    val timestamp: Long,
    val priority: String
)

data class MonthTheme(
    val monthName: String,
    val backgroundColor: Color,
    val circleColor: Color,
    val headerTextColor: Color = Color.White
)

val MONTH_THEMES = listOf(
    MonthTheme("January", Color(0xFF1E3A8A), Color(0xFF60A5FA)),
    MonthTheme("February", Color(0xFF881337), Color(0xFFF43F5E)),
    MonthTheme("March", Color(0xFF064E3B), Color(0xFF34D399)),
    MonthTheme("April", Color(0xFF78350F), Color(0xFFFBBF24)),
    MonthTheme("May", Color(0xFF4C1D95), Color(0xFFA78BFA)),
    MonthTheme("June", Color(0xFF134E4A), Color(0xFF2DD4BF)),
    MonthTheme("July", Color(0xFF7C2D12), Color(0xFFFB923C)),
    MonthTheme("August", Color(0xFF701A75), Color(0xFFE879F9)),
    MonthTheme("September", Color(0xFF0F172A), Color(0xFF38BDF8)),
    MonthTheme("October", Color(0xFF831843), Color(0xFFF472B6)),
    MonthTheme("November", Color(0xFF14532D), Color(0xFF4ADE80)),
    MonthTheme("December", Color(0xFF312E81), Color(0xFF818CF8))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityCalendarScreen(
    viewModel: IdeaVaultViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToIdeaDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val allIdeas by viewModel.allActiveIdeas.collectAsState()
    val allTasks by viewModel.allTasks.collectAsState()

    val currentCalendar = remember { Calendar.getInstance() }
    val todayYear = remember { currentCalendar.get(Calendar.YEAR) }
    val todayMonth = remember { currentCalendar.get(Calendar.MONTH) }
    val todayDay = remember { currentCalendar.get(Calendar.DAY_OF_MONTH) }

    var selectedYear by remember { mutableStateOf(todayYear) }
    var isFullYearView by remember { mutableStateOf(true) }

    var selectedDayItems by remember { mutableStateOf<List<ActivityItem>?>(null) }
    var selectedDayTitle by remember { mutableStateOf("") }

    // Map items by date key "yyyy-MM-dd"
    val activityMap = remember(allIdeas, allTasks) {
        val map = mutableMapOf<String, MutableList<ActivityItem>>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        allIdeas.forEach { idea ->
            val dateKey = dateFormat.format(Date(idea.createdAt))
            val list = map.getOrPut(dateKey) { mutableListOf() }
            list.add(
                ActivityItem(
                    id = idea.id,
                    title = idea.title,
                    isIdea = true,
                    timestamp = idea.createdAt,
                    priority = idea.priority
                )
            )
        }

        allTasks.forEach { task ->
            val dateKey = dateFormat.format(Date(task.createdAt))
            val list = map.getOrPut(dateKey) { mutableListOf() }
            list.add(
                ActivityItem(
                    id = task.id,
                    title = task.title,
                    isIdea = false,
                    timestamp = task.createdAt,
                    priority = task.priority
                )
            )
        }

        map
    }

    // Total activity for selected year
    val yearActivityCount = remember(activityMap, selectedYear) {
        activityMap.entries.sumOf { (dateKey, items) ->
            if (dateKey.startsWith("$selectedYear-")) items.size else 0
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Activity Calendar",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Controls & Summary
            AppleCard(cornerRadius = 20.dp) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Year Selector Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { selectedYear-- },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Year")
                            }
                            Text(
                                text = "$selectedYear",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { selectedYear++ },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.ChevronRight, contentDescription = "Next Year")
                            }
                        }

                        // View Toggle Buttons
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = isFullYearView,
                                onClick = { isFullYearView = true },
                                label = { Text("Full Year", fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(32.dp)
                            )
                            FilterChip(
                                selected = !isFullYearView,
                                onClick = { isFullYearView = false },
                                label = { Text("This Month", fontSize = 12.sp) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // Heatmap Stats Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$yearActivityCount Created in $selectedYear",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ideas and execution tasks logged",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Intensity Legend
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Less", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color.Gray.copy(alpha = 0.2f)))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF60A5FA).copy(alpha = 0.4f)))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF60A5FA).copy(alpha = 0.7f)))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFACC15)))
                            Text("More", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Month Cards Grid / List
            if (isFullYearView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 280.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(12) { monthIndex ->
                        MonthCard(
                            year = selectedYear,
                            monthIndex = monthIndex,
                            activityMap = activityMap,
                            isTodayMonth = selectedYear == todayYear && monthIndex == todayMonth,
                            todayDay = todayDay,
                            onDayClick = { day, dateKey, items ->
                                selectedDayTitle = "$day ${MONTH_THEMES[monthIndex].monthName} $selectedYear"
                                selectedDayItems = items
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        MonthCard(
                            year = selectedYear,
                            monthIndex = todayMonth,
                            activityMap = activityMap,
                            isTodayMonth = selectedYear == todayYear,
                            todayDay = todayDay,
                            onDayClick = { day, dateKey, items ->
                                selectedDayTitle = "$day ${MONTH_THEMES[todayMonth].monthName} $selectedYear"
                                selectedDayItems = items
                            }
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheet / Dialog for Selected Day Activity
    if (selectedDayItems != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedDayItems = null }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = selectedDayTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedDayItems?.size ?: 0} items created",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { selectedDayItems = null }) {
                        Icon(Icons.Default.Event, contentDescription = null)
                    }
                }

                HorizontalDivider()

                if (selectedDayItems.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No ideas or tasks logged on this day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp)
                    ) {
                        items(selectedDayItems?.size ?: 0) { index ->
                            val item = selectedDayItems!![index]
                            val timeStr = remember(item.timestamp) {
                                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(item.timestamp))
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (item.isIdea) {
                                            selectedDayItems = null
                                            onNavigateToIdeaDetail(item.id)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (item.isIdea) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (item.isIdea) Icons.Default.Lightbulb else Icons.Default.TaskAlt,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (item.isIdea) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }

                                        Column {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (item.isIdea) "Idea" else "Task",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "• $timeStr",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    if (item.isIdea) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Details",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun MonthCard(
    year: Int,
    monthIndex: Int,
    activityMap: Map<String, List<ActivityItem>>,
    isTodayMonth: Boolean,
    todayDay: Int,
    onDayClick: (Int, String, List<ActivityItem>) -> Unit,
    modifier: Modifier = Modifier
) {
    val monthTheme = MONTH_THEMES.getOrElse(monthIndex) { MONTH_THEMES[0] }

    // Calendar logic for this month
    val cal = remember(year, monthIndex) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    val maxDays = remember(cal) { cal.getActualMaximum(Calendar.DAY_OF_MONTH) }
    val startDayOfWeek = remember(cal) { cal.get(Calendar.DAY_OF_WEEK) } // 1 = Sun, 2 = Mon...

    // Count month total activity
    val monthActivityCount = remember(activityMap, year, monthIndex) {
        var count = 0
        val prefix = String.format(Locale.US, "%04d-%02d-", year, monthIndex + 1)
        activityMap.forEach { (dateKey, list) ->
            if (dateKey.startsWith(prefix)) {
                count += list.size
            }
        }
        count
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = monthTheme.backgroundColor,
        shadowElevation = 3.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.clip(RoundedCornerShape(24.dp))
        ) {
            // Reference background decorative overlapping circles (.circle elements)
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .offset(x = 140.dp, y = (-70).dp)
                    .clip(CircleShape)
                    .background(monthTheme.circleColor.copy(alpha = 0.20f))
            )
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .offset(x = 160.dp, y = (-50).dp)
                    .clip(CircleShape)
                    .background(monthTheme.circleColor.copy(alpha = 0.20f))
            )
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .offset(x = 180.dp, y = (-10).dp)
                    .clip(CircleShape)
                    .background(monthTheme.circleColor.copy(alpha = 0.35f))
            )

            // Content
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header: Month Name + Total Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthTheme.monthName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = monthTheme.headerTextColor
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.25f),
                        modifier = Modifier.padding(2.dp)
                    ) {
                        Text(
                            text = "$monthActivityCount items",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Day-of-week initials
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("S", "M", "T", "W", "T", "F", "S").forEach { dayLetter ->
                        Text(
                            text = dayLetter,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Grid of Days
                val totalCells = (startDayOfWeek - 1) + maxDays
                val rows = (totalCells + 6) / 7

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNum = cellIndex - (startDayOfWeek - 1) + 1

                                if (dayNum in 1..maxDays) {
                                    val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, monthIndex + 1, dayNum)
                                    val itemsForDay = activityMap[dateKey] ?: emptyList()
                                    val count = itemsForDay.size
                                    val isToday = isTodayMonth && dayNum == todayDay

                                    DayCell(
                                        dayNumber = dayNum,
                                        count = count,
                                        isToday = isToday,
                                        circleColor = monthTheme.circleColor,
                                        onClick = { onDayClick(dayNum, dateKey, itemsForDay) },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(
    dayNumber: Int,
    count: Int,
    isToday: Boolean,
    circleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgAlpha = when {
        count >= 4 -> 0.95f
        count in 2..3 -> 0.65f
        count == 1 -> 0.35f
        else -> 0.0f
    }

    val cellBgColor = if (count >= 4) Color(0xFFFACC15) else circleColor.copy(alpha = bgAlpha)
    val textStyleColor = if (count >= 4) Color.Black else Color.White

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .then(
                if (count > 0) Modifier.background(cellBgColor) else Modifier
            )
            .then(
                if (isToday) Modifier.border(1.5.dp, Color.White, CircleShape) else Modifier
            )
            .clickable { onClick() }
    ) {
        Text(
            text = "$dayNumber",
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            fontWeight = if (count > 0 || isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (count > 0) textStyleColor else Color.White.copy(alpha = 0.8f)
        )
    }
}
