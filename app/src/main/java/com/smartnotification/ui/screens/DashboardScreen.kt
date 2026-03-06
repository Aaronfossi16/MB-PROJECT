package com.smartnotification.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.R
import com.smartnotification.data.model.NotificationStatus
import com.smartnotification.data.model.Notification
import com.smartnotification.ui.components.*
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.DashboardViewModel
import com.smartnotification.viewmodel.NotificationFilter
import com.smartnotification.viewmodel.ViewMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToCreate: () -> Unit,
    onNotificationClick: (Notification) -> Unit
) {
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val filteredNotifications by viewModel.filteredNotifications.collectAsStateWithLifecycle()
    
    val primaryColor = getAppAccentColor()
    val textColor = getAppTextColor()
    val surfaceColor = getAppSurfaceColor()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.welcome_message),
            style = MaterialTheme.typography.headlineSmall,
            color = textColor,
            fontWeight = FontWeight.ExtraBold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Stats Cards
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.height(140.dp)
        ) {
            item {
                StatCard(
                    title = "Total Alerts",
                    value = stats.total.toString(),
                    icon = Icons.Default.Notifications,
                    color = primaryColor,
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
            }
            item {
                StatCard(
                    title = "Unread",
                    value = stats.unread.toString(),
                    icon = Icons.Default.MarkEmailUnread,
                    color = PriorityHigh,
                    textColor = textColor,
                    surfaceColor = surfaceColor
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Filter Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.recent_notifications),
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                fontWeight = FontWeight.Bold
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter == NotificationFilter.ALL,
                    onClick = { viewModel.setFilter(NotificationFilter.ALL) },
                    label = { Text(stringResource(R.string.all_filter)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = primaryColor,
                        selectedLabelColor = Color.White,
                        containerColor = surfaceColor,
                        labelColor = textColor
                    ),
                    border = null
                )
                FilterChip(
                    selected = filter == NotificationFilter.UNREAD,
                    onClick = { viewModel.setFilter(NotificationFilter.UNREAD) },
                    label = { Text(stringResource(R.string.unread_filter)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = primaryColor,
                        selectedLabelColor = Color.White,
                        containerColor = surfaceColor,
                        labelColor = textColor
                    ),
                    border = null
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Notifications List
        if (filteredNotifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(surfaceColor, RoundedCornerShape(24.dp))
                    .border(1.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Your inbox is clear!", color = textColor.copy(alpha = 0.6f))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = filteredNotifications,
                    key = { it.id }
                ) { notification ->
                    NotificationItem(notification, viewModel, onNotificationClick, primaryColor, textColor, surfaceColor)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToCreate,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.create_new_alert), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, textColor: Color, surfaceColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(surfaceColor)
            .border(1.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, style = MaterialTheme.typography.headlineMedium, color = textColor, fontWeight = FontWeight.ExtraBold)
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = textColor.copy(alpha = 0.7f), fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    viewModel: DashboardViewModel,
    onNotificationClick: (Notification) -> Unit,
    primaryColor: Color,
    textColor: Color,
    surfaceColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (notification.status == NotificationStatus.UNREAD) 
                    surfaceColor.copy(alpha = surfaceColor.alpha * 2) 
                else surfaceColor
            )
            .border(
                1.dp, 
                if (notification.status == NotificationStatus.UNREAD) 
                    primaryColor.copy(alpha = 0.5f) 
                else textColor.copy(alpha = 0.1f), 
                RoundedCornerShape(20.dp)
            )
            .clickable { onNotificationClick(notification) }
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (notification.status == NotificationStatus.UNREAD) 
                            primaryColor.copy(alpha = 0.2f) 
                        else textColor.copy(alpha = 0.05f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (notification.status == NotificationStatus.UNREAD) 
                        Icons.Default.NotificationsActive 
                    else Icons.Default.NotificationsNone, 
                    contentDescription = null, 
                    tint = if (notification.status == NotificationStatus.UNREAD) 
                        primaryColor 
                    else textColor.copy(alpha = 0.4f), 
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title, 
                    style = MaterialTheme.typography.bodyLarge, 
                    color = if (notification.status == NotificationStatus.UNREAD) 
                        textColor 
                    else textColor.copy(alpha = 0.5f), 
                    fontWeight = if (notification.status == NotificationStatus.UNREAD) 
                        FontWeight.Bold 
                    else FontWeight.Normal
                )
                Text(
                    text = notification.message, 
                    style = MaterialTheme.typography.bodyMedium, 
                    color = textColor.copy(alpha = 0.6f), 
                    maxLines = 1
                )
            }
            IconButton(onClick = { 
                viewModel.deleteNotification(notification.id) 
            }) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = PriorityCritical.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
            }
        }
    }
}
