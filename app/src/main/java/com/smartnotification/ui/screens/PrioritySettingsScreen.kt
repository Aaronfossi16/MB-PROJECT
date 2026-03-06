package com.smartnotification.ui.screens

import android.media.RingtoneManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.data.model.NotificationSound
import com.smartnotification.data.model.Priority
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.PrioritySettingsViewModel
import androidx.core.graphics.toColorInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrioritySettingsScreen(
    viewModel: PrioritySettingsViewModel = viewModel()
) {
    val selectedPriority by viewModel.selectedPriority.collectAsStateWithLifecycle()
    val priorityConfigs by viewModel.priorityConfigs.collectAsStateWithLifecycle()
    val testingSound by viewModel.testingSound.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()
    
    val config = viewModel.getConfigForPriority(selectedPriority)
    var showAddSoundDialog by remember { mutableStateOf(false) }
    var newSoundName by remember { mutableStateOf("") }

    val context = LocalContext.current
    val primaryColor = getAppAccentColor()
    val textColor = getAppTextColor()
    val surfaceColor = getAppSurfaceColor()

    // Play system notification sound when testing
    LaunchedEffect(testingSound) {
        testingSound?.let { sound ->
            if (sound != NotificationSound.NONE) {
                try {
                    val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val r = RingtoneManager.getRingtone(context, notificationUri)
                    r.play()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    if (showAddSoundDialog) {
        AlertDialog(
            onDismissRequest = { showAddSoundDialog = false },
            title = { Text("Add Custom Sound", color = textColor) },
            text = {
                Column {
                    Text("Enter the name of the sound file you want to add.", color = textColor.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newSoundName,
                        onValueChange = { newSoundName = it },
                        label = { Text("Sound Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedContainerColor = surfaceColor,
                            unfocusedContainerColor = surfaceColor
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showAddSoundDialog = false
                    newSoundName = ""
                }) {
                    Text("Add", color = primaryColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSoundDialog = false }) {
                    Text("Cancel", color = textColor.copy(alpha = 0.6f))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Priority Configuration",
            style = MaterialTheme.typography.headlineSmall,
            color = textColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Select a level to customize how notifications behave",
            style = MaterialTheme.typography.bodyMedium,
            color = textColor.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Priority Selection
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            PriorityLevelItem(
                priority = Priority.CRITICAL,
                label = "Critical",
                isSelected = selectedPriority == Priority.CRITICAL,
                onClick = { viewModel.selectPriority(Priority.CRITICAL) },
                widthFraction = 1f,
                textColor = textColor
            )
            PriorityLevelItem(
                priority = Priority.HIGH,
                label = "High",
                isSelected = selectedPriority == Priority.HIGH,
                onClick = { viewModel.selectPriority(Priority.HIGH) },
                widthFraction = 0.9f,
                textColor = textColor
            )
            PriorityLevelItem(
                priority = Priority.MEDIUM,
                label = "Medium",
                isSelected = selectedPriority == Priority.MEDIUM,
                onClick = { viewModel.selectPriority(Priority.MEDIUM) },
                widthFraction = 0.8f,
                textColor = textColor
            )
            PriorityLevelItem(
                priority = Priority.LOW,
                label = "Low",
                isSelected = selectedPriority == Priority.LOW,
                onClick = { viewModel.selectPriority(Priority.LOW) },
                widthFraction = 0.7f,
                textColor = textColor
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                textColor.copy(alpha = 0.1f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(getPriorityColor(selectedPriority)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (selectedPriority) {
                                Priority.CRITICAL -> Icons.Default.Warning
                                Priority.HIGH -> Icons.Default.Notifications
                                Priority.MEDIUM -> Icons.Default.VolumeUp
                                Priority.LOW -> Icons.Default.VolumeDown
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Column {
                        Text(
                            text = "${selectedPriority.name.lowercase().replaceFirstChar { it.uppercase() }} Settings",
                            style = MaterialTheme.typography.titleLarge,
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Sound Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notification Sound",
                        style = MaterialTheme.typography.labelLarge,
                        color = textColor.copy(alpha = 0.7f)
                    )
                    IconButton(onClick = { showAddSoundDialog = true }) {
                        Icon(Icons.Default.AddCircle, contentDescription = "Add Sound", tint = primaryColor)
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SoundOption(
                        sound = NotificationSound.NONE,
                        label = "None",
                        icon = Icons.Default.VolumeOff,
                        isSelected = config?.sound == NotificationSound.NONE,
                        isTesting = testingSound == NotificationSound.NONE,
                        onClick = { viewModel.updateSound(NotificationSound.NONE) },
                        onTest = { viewModel.testSound(NotificationSound.NONE) },
                        primaryColor = primaryColor,
                        textColor = textColor,
                        surfaceColor = surfaceColor,
                        modifier = Modifier.weight(1f)
                    )
                    SoundOption(
                        sound = NotificationSound.NOTIFICATION,
                        label = "Default",
                        icon = Icons.Default.Notifications,
                        isSelected = config?.sound == NotificationSound.NOTIFICATION,
                        isTesting = testingSound == NotificationSound.NOTIFICATION,
                        onClick = { viewModel.updateSound(NotificationSound.NOTIFICATION) },
                        onTest = { viewModel.testSound(NotificationSound.NOTIFICATION) },
                        primaryColor = primaryColor,
                        textColor = textColor,
                        surfaceColor = surfaceColor,
                        modifier = Modifier.weight(1f)
                    )
                    SoundOption(
                        sound = NotificationSound.URGENT,
                        label = "Urgent",
                        icon = Icons.Default.Campaign,
                        isSelected = config?.sound == NotificationSound.URGENT,
                        isTesting = testingSound == NotificationSound.URGENT,
                        onClick = { viewModel.updateSound(NotificationSound.URGENT) },
                        onTest = { viewModel.testSound(NotificationSound.URGENT) },
                        primaryColor = primaryColor,
                        textColor = textColor,
                        surfaceColor = surfaceColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Toggles
                SettingsToggleItem(
                    icon = Icons.Default.Vibration,
                    title = "Vibration",
                    checked = config?.vibration ?: false,
                    onCheckedChange = { viewModel.updateVibration(it) },
                    textColor = textColor,
                    primaryColor = primaryColor
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                SettingsToggleItem(
                    icon = Icons.Default.DoNotDisturb,
                    title = "Bypass DND",
                    checked = config?.overrideDND ?: false,
                    onCheckedChange = { viewModel.updateOverrideDND(it) },
                    textColor = textColor,
                    primaryColor = primaryColor
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // LED Color
                Text(
                    text = "LED Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = textColor.copy(alpha = 0.7f)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val ledColors = listOf("#FF0000", "#F97316", "#22C55E", "#3B82F6", "#A855F7")
                    ledColors.forEach { colorHex ->
                        val color = Color(colorHex.toColorInt())
                        val isSelected = config?.ledColor == colorHex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = textColor,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.updateLedColor(colorHex) }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PriorityLevelItem(
    priority: Priority,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    widthFraction: Float,
    textColor: Color
) {
    val color = getPriorityColor(priority)
    
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(60.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color else color.copy(alpha = 0.15f))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) color else color.copy(alpha = 0.5f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = when (priority) {
                        Priority.CRITICAL -> Icons.Default.Warning
                        Priority.HIGH -> Icons.Default.Notifications
                        Priority.MEDIUM -> Icons.Default.VolumeUp
                        Priority.LOW -> Icons.Default.VolumeDown
                    },
                    contentDescription = null,
                    tint = if (isSelected) Color.White else color
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) Color.White else color,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun SoundOption(
    sound: NotificationSound,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isTesting: Boolean,
    onClick: () -> Unit,
    onTest: () -> Unit,
    primaryColor: Color,
    textColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) primaryColor.copy(alpha = 0.15f) else surfaceColor)
            .border(
                width = 1.dp,
                color = if (isSelected) primaryColor else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) primaryColor else textColor.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) primaryColor else textColor.copy(alpha = 0.7f)
        )
        if (sound != NotificationSound.NONE) {
            Text(
                text = if (isTesting) "Playing..." else "Test",
                style = MaterialTheme.typography.labelSmall,
                color = primaryColor,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { onTest() }
            )
        }
    }
}

@Composable
private fun SettingsToggleItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    textColor: Color,
    primaryColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(textColor.copy(alpha = 0.05f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = textColor.copy(alpha = 0.6f))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = textColor)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            scale = 0.8f,
            primaryColor = primaryColor,
            textColor = textColor
        )
    }
}

@Composable
private fun Switch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, scale: Float, primaryColor: Color, textColor: Color) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = primaryColor,
            uncheckedThumbColor = Color.White,
            uncheckedTrackColor = textColor.copy(alpha = 0.2f),
            uncheckedBorderColor = Color.Transparent
        ),
        modifier = Modifier.drawWithContent {
            scale(scale, scale) {
                this@drawWithContent.drawContent()
            }
        }
    )
}

private fun getPriorityColor(priority: Priority): Color {
    return when (priority) {
        Priority.CRITICAL -> PriorityCritical
        Priority.HIGH -> PriorityHigh
        Priority.MEDIUM -> PriorityMedium
        Priority.LOW -> PriorityLow
    }
}
