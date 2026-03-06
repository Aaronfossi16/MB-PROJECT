package com.smartnotification.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.data.model.Notification
import com.smartnotification.data.model.Priority
import com.smartnotification.ui.components.PriorityBadge
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.ScheduleViewModel
import com.smartnotification.viewmodel.ScheduleViewMode
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = viewModel()
) {
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()
    val currentDate by viewModel.currentDate.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val scheduledNotifications by viewModel.scheduledNotifications.collectAsStateWithLifecycle()
    
    val primaryColor = getAppAccentColor()
    val textColor = getAppTextColor()
    val surfaceColor = getAppSurfaceColor()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // View Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                SegmentedButton(
                    selected = viewMode == ScheduleViewMode.CALENDAR,
                    onClick = { viewModel.setViewMode(ScheduleViewMode.CALENDAR) },
                    shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
                    icon = { Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = primaryColor,
                        activeContentColor = Color.White,
                        inactiveContainerColor = surfaceColor,
                        inactiveContentColor = textColor
                    )
                ) {
                    Text("Calendar")
                }
                SegmentedButton(
                    selected = viewMode == ScheduleViewMode.LIST,
                    onClick = { viewModel.setViewMode(ScheduleViewMode.LIST) },
                    shape = RoundedCornerShape(0.dp),
                    icon = { Icon(Icons.Default.ViewList, null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = primaryColor,
                        activeContentColor = Color.White,
                        inactiveContainerColor = surfaceColor,
                        inactiveContentColor = textColor
                    )
                ) {
                    Text("List")
                }
                SegmentedButton(
                    selected = viewMode == ScheduleViewMode.TIMELINE,
                    onClick = { viewModel.setViewMode(ScheduleViewMode.TIMELINE) },
                    shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp),
                    icon = { Icon(Icons.Default.Timeline, null, modifier = Modifier.size(16.dp)) },
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = primaryColor,
                        activeContentColor = Color.White,
                        inactiveContainerColor = surfaceColor,
                        inactiveContentColor = textColor
                    )
                ) {
                    Text("Timeline")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content
        Box(modifier = Modifier.weight(1f)) {
            when (viewMode) {
                ScheduleViewMode.CALENDAR -> CalendarView(
                    currentDate = currentDate,
                    selectedDate = selectedDate,
                    days = viewModel.getDaysInMonth(),
                    onNavigateMonth = viewModel::navigateMonth,
                    onGoToToday = viewModel::goToToday,
                    onSelectDate = viewModel::selectDate,
                    isToday = viewModel::isToday,
                    isSelected = viewModel::isSelected,
                    getNotificationsForDate = viewModel::getNotificationsForDate,
                    primaryColor = primaryColor,
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
                ScheduleViewMode.LIST -> ListView(
                    notifications = scheduledNotifications.filter { it.scheduledFor != null }.sortedBy { it.scheduledFor },
                    formatTime = viewModel::formatTime,
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
                ScheduleViewMode.TIMELINE -> TimelineView(
                    notifications = scheduledNotifications.filter { it.scheduledFor != null }.sortedBy { it.scheduledFor },
                    formatTime = viewModel::formatTime,
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
            }
        }
    }
}

@Composable
private fun CalendarView(
    currentDate: Date,
    selectedDate: Date?,
    days: List<Int?>,
    onNavigateMonth: (Int) -> Unit,
    onGoToToday: () -> Unit,
    onSelectDate: (Date) -> Unit,
    isToday: (Int) -> Boolean,
    isSelected: (Int) -> Boolean,
    getNotificationsForDate: (Date) -> List<Notification>,
    primaryColor: Color,
    textColor: Color,
    surfaceColor: Color
) {
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    
    Column {
        // Calendar Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = monthFormat.format(currentDate),
                    style = MaterialTheme.typography.titleLarge,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = { onNavigateMonth(-1) }) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = textColor
                        )
                    }
                    IconButton(onClick = { onNavigateMonth(1) }) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next month",
                            tint = textColor
                        )
                    }
                }
            }
            
            TextButton(onClick = onGoToToday) {
                Text("Today", color = primaryColor)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Days of Week Header
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Calendar Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.1f))
        ) {
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                days.chunked(7).forEach { weekDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekDays.forEach { day ->
                            if (day != null) {
                                val calendar = Calendar.getInstance()
                                calendar.time = currentDate
                                calendar.set(Calendar.DAY_OF_MONTH, day)
                                val date = calendar.time
                                val notifications = getNotificationsForDate(date)
                                
                                DayCell(
                                    day = day,
                                    isToday = isToday(day),
                                    isSelected = isSelected(day),
                                    notifications = notifications,
                                    onClick = { onSelectDate(date) },
                                    primaryColor = primaryColor,
                                    textColor = textColor,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
        
        // Selected Date Details
        AnimatedVisibility(
            visible = selectedDate != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            selectedDate?.let { date ->
                Spacer(modifier = Modifier.height(16.dp))
                DateDetailsCard(
                    date = date,
                    notifications = getNotificationsForDate(date),
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isToday: Boolean,
    isSelected: Boolean,
    notifications: List<Notification>,
    onClick: () -> Unit,
    primaryColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isSelected -> primaryColor.copy(alpha = 0.2f)
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isToday) 2.dp else 0.dp,
                color = if (isToday) primaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isToday) primaryColor else textColor,
            fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
        )
        
        if (notifications.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                notifications.take(3).forEach { notification ->
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(getPriorityColor(notification.priority))
                    )
                }
                if (notifications.size > 3) {
                    Text("+", fontSize = 8.sp, color = textColor.copy(alpha = 0.6f))
                }
            }
        }
    }
}

@Composable
private fun DateDetailsCard(
    date: Date,
    notifications: List<Notification>,
    textColor: Color,
    surfaceColor: Color
) {
    val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFormat.format(date),
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                
                Badge(
                    containerColor = ModernPurple.copy(alpha = 0.1f),
                    contentColor = ModernPurple
                ) {
                    Text("${notifications.size} Events")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.EventBusy, 
                            contentDescription = null, 
                            tint = textColor.copy(alpha = 0.2f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No scheduled notifications",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    notifications.forEach { notification ->
                        ScheduledNotificationItem(notification = notification, textColor = textColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduledNotificationItem(notification: Notification, textColor: Color) {
    val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(textColor.copy(alpha = 0.05f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(getPriorityColor(notification.priority))
        )
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeFormat.format(notification.scheduledFor ?: Date()),
                    style = MaterialTheme.typography.labelSmall,
                    color = getPriorityColor(notification.priority),
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = notification.message,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.6f),
                maxLines = 2
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = textColor.copy(alpha = 0.3f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ListView(
    notifications: List<Notification>,
    formatTime: (Date) -> String,
    textColor: Color,
    surfaceColor: Color
) {
    if (notifications.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No scheduled notifications", color = textColor.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = notifications,
                key = { it.id }
            ) { notification ->
                ScheduledNotificationCard(notification, formatTime, textColor, surfaceColor)
            }
        }
    }
}

@Composable
private fun TimelineView(
    notifications: List<Notification>,
    formatTime: (Date) -> String,
    textColor: Color,
    surfaceColor: Color
) {
    if (notifications.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No scheduled notifications", color = textColor.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = notifications,
                key = { it.id }
            ) { notification ->
                TimelineItem(notification, formatTime, textColor, surfaceColor)
            }
        }
    }
}

@Composable
private fun ScheduledNotificationCard(
    notification: Notification,
    formatTime: (Date) -> String,
    textColor: Color,
    surfaceColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(getPriorityColor(notification.priority))
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(14.dp), tint = textColor.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatTime(notification.scheduledFor ?: Date()),
                        style = MaterialTheme.typography.bodySmall,
                        color = textColor.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineItem(
    notification: Notification,
    formatTime: (Date) -> String,
    textColor: Color,
    surfaceColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(getPriorityColor(notification.priority))
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(60.dp)
                    .background(textColor.copy(alpha = 0.1f))
            )
        }
        
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            border = androidx.compose.foundation.BorderStroke(1.dp, textColor.copy(alpha = 0.1f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatTime(notification.scheduledFor ?: Date()),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.6f)
                )
            }
        }
    }
}

private fun getPriorityColor(priority: Priority): Color {
    return when (priority) {
        Priority.CRITICAL -> PriorityCritical
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
}
