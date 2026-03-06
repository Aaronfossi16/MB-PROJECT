package com.smartnotification.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.data.model.Notification
import com.smartnotification.data.model.NotificationStatus
import com.smartnotification.data.model.Priority
import com.smartnotification.data.repository.DateRange
import com.smartnotification.ui.components.PriorityBadge
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.HistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = viewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val showFilters by viewModel.showFilters.collectAsStateWithLifecycle()
    val selectedNotifications by viewModel.selectedNotifications.collectAsStateWithLifecycle()
    val statusFilter by viewModel.statusFilter.collectAsStateWithLifecycle()
    val priorityFilter by viewModel.priorityFilter.collectAsStateWithLifecycle()
    val dateRangeFilter by viewModel.dateRangeFilter.collectAsStateWithLifecycle()
    
    val filteredNotifications by viewModel.filteredNotifications.collectAsStateWithLifecycle()
    val groupedNotifications by viewModel.groupedNotifications.collectAsStateWithLifecycle()
    
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(LightPurple, LightBlue)
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = backgroundGradient)
            .padding(16.dp)
    ) {
        // Search Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search notifications...", color = TextPrimary.copy(alpha = 0.5f)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextPrimary.copy(alpha = 0.5f)
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ModernPurple,
                    unfocusedBorderColor = TextPrimary.copy(alpha = 0.3f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = White.copy(alpha = 0.2f),
                    unfocusedContainerColor = White.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )
            
            OutlinedButton(
                onClick = viewModel::toggleFilters,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (showFilters) ModernPurple else TextPrimary.copy(alpha = 0.3f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (showFilters) ModernPurple else TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Filters UI
        AnimatedVisibility(visible = showFilters) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .background(White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                FilterRow(
                    label = "Status",
                    options = listOf(null to "All", NotificationStatus.READ to "Read", NotificationStatus.UNREAD to "Unread"),
                    selected = statusFilter,
                    onSelect = viewModel::setStatusFilter
                )
                
                FilterRow(
                    label = "Priority",
                    options = listOf(null to "All", Priority.CRITICAL to "Critical", Priority.HIGH to "High", Priority.MEDIUM to "Medium", Priority.LOW to "Low"),
                    selected = priorityFilter,
                    onSelect = viewModel::setPriorityFilter
                )
                
                FilterRow(
                    label = "Date Range",
                    options = listOf(null to "All Time", DateRange.TODAY to "Today", DateRange.WEEK to "This Week", DateRange.MONTH to "This Month"),
                    selected = dateRangeFilter,
                    onSelect = viewModel::setDateRangeFilter
                )
            }
        }

        // Selection Toolbar
        AnimatedVisibility(visible = selectedNotifications.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = ModernPurple,
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${selectedNotifications.size} selected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = viewModel::markSelectedAsRead) {
                            Icon(Icons.Default.Check, contentDescription = "Mark read", tint = White)
                        }
                        IconButton(onClick = viewModel::deleteSelected) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = White)
                        }
                        IconButton(onClick = viewModel::clearSelection) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = White)
                        }
                    }
                }
            }
        }
        
        // Results Count
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Showing ${filteredNotifications.size} notifications",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary.copy(alpha = 0.6f)
            )
            
            if (filteredNotifications.isNotEmpty()) {
                TextButton(onClick = viewModel::selectAll) {
                    Text(
                        text = if (selectedNotifications.size == filteredNotifications.size) 
                            "Deselect all" else "Select all",
                        color = ModernPurple
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Notifications List
        if (filteredNotifications.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Archive,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = 0.3f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No notifications found",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                groupedNotifications.forEach { (group, notifications) ->
                    item(key = group) {
                        StickyHeader(group = group, count = notifications.size)
                    }
                    
                    items(
                        items = notifications,
                        key = { it.id }
                    ) { notification ->
                        HistoryNotificationItem(
                            notification = notification,
                            isSelected = selectedNotifications.contains(notification.id),
                            onToggleSelection = { viewModel.toggleSelection(notification.id) },
                            onMarkAsRead = { viewModel.markAsRead(notification.id) },
                            onDelete = { viewModel.deleteNotification(notification.id) },
                            formatTime = { viewModel.formatTime(notification.timestamp) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> FilterRow(
    label: String,
    options: List<Pair<T?, String>>,
    selected: T?,
    onSelect: (T?) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { (value, text) ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(text) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ModernPurple,
                        selectedLabelColor = White,
                        containerColor = White.copy(alpha = 0.2f),
                        labelColor = TextPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected == value,
                        borderColor = TextPrimary.copy(alpha = 0.3f),
                        selectedBorderColor = ModernPurple
                    )
                )
            }
        }
    }
}

@Composable
fun StickyHeader(group: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = group,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(ModernPurple.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = ModernPurple,
                fontWeight = FontWeight.Bold
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = TextPrimary.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun HistoryNotificationItem(
    notification: Notification,
    isSelected: Boolean,
    onToggleSelection: () -> Unit,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit,
    formatTime: () -> String
) {
    val alpha = if (notification.status == NotificationStatus.READ) 0.6f else 1f
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) ModernPurple else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onToggleSelection() },
        colors = CardDefaults.cardColors(
            containerColor = White.copy(alpha = if (isSelected) 0.4f else 0.25f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Selection Indicator / Status Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) ModernPurple 
                        else if (notification.status == NotificationStatus.UNREAD) ModernPurple.copy(alpha = 0.1f)
                        else TextPrimary.copy(alpha = 0.05f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = White, modifier = Modifier.size(20.dp))
                } else {
                    Icon(
                        imageVector = if (notification.status == NotificationStatus.UNREAD) 
                            Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = if (notification.status == NotificationStatus.UNREAD) ModernPurple else TextPrimary.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (notification.status == NotificationStatus.UNREAD) FontWeight.Bold else FontWeight.Medium,
                        color = TextPrimary.copy(alpha = alpha),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatTime(),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary.copy(alpha = 0.4f * alpha)
                    )
                }
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.7f * alpha),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityBadge(priority = notification.priority)
                    
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = TextPrimary.copy(alpha = 0.05f)
                    ) {
                        Text(
                            text = notification.app,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
