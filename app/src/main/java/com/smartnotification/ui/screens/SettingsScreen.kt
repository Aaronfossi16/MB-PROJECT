package com.smartnotification.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.data.model.AppTheme
import com.smartnotification.data.model.FontSize
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.*
import androidx.core.graphics.toColorInt
import com.smartnotification.data.model.AppSettings
import com.smartnotification.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onNavigateToEditProfile: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val showDeleteConfirm by viewModel.showDeleteConfirm.collectAsStateWithLifecycle()
    
    val darkTheme = when (settings.theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.AUTO -> isSystemInDarkTheme()
    }
    
    // Determine text color based on theme
    val displayTextColor = if (darkTheme) Color.White else TextPrimary
    val displayPrimaryColor = getAppAccentColor()
    val displaySurfaceColor = getAppSurfaceColor()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Horizontal Section Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedSection.ordinal,
            containerColor = Color.Transparent,
            contentColor = displayPrimaryColor,
            edgePadding = 16.dp,
            divider = {},
            indicator = { tabPositions ->
                if (selectedSection.ordinal < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedSection.ordinal]),
                        color = displayPrimaryColor
                    )
                }
            }
        ) {
            SettingsSection.entries.forEach { section ->
                Tab(
                    selected = selectedSection == section,
                    onClick = { viewModel.selectSection(section) },
                    text = {
                        Text(
                            text = section.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedSection == section) displayTextColor else displayTextColor.copy(alpha = 0.6f)
                        )
                    }
                )
            }
        }

        // Content Area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when (selectedSection) {
                SettingsSection.GENERAL -> GeneralSettings(
                    settings = settings,
                    onLanguageChange = viewModel::updateLanguage,
                    onTimezoneChange = viewModel::updateTimezone,
                    onDateFormatChange = viewModel::updateDateFormat,
                    textColor = displayTextColor,
                    primaryColor = displayPrimaryColor,
                    surfaceColor = displaySurfaceColor
                )
                SettingsSection.NOTIFICATIONS -> NotificationSettings(
                    settings = settings,
                    onSoundEnabledChange = viewModel::updateSoundEnabled,
                    onQuietHoursEnabledChange = viewModel::updateQuietHoursEnabled,
                    onQuietHoursStartChange = viewModel::updateQuietHoursStart,
                    onQuietHoursEndChange = viewModel::updateQuietHoursEnd,
                    textColor = displayTextColor,
                    primaryColor = displayPrimaryColor,
                    surfaceColor = displaySurfaceColor
                )
                SettingsSection.APPEARANCE -> AppearanceSettings(
                    settings = settings,
                    onThemeChange = viewModel::updateTheme,
                    onAccentColorChange = viewModel::updateAccentColor,
                    onFontSizeChange = viewModel::updateFontSize,
                    onReduceMotionChange = viewModel::updateReduceMotion,
                    textColor = displayTextColor,
                    primaryColor = displayPrimaryColor,
                    surfaceColor = displaySurfaceColor
                )
                SettingsSection.ACCOUNT -> AccountSettings(
                    user = settings.currentUser,
                    onNavigateToEditProfile = onNavigateToEditProfile,
                    textColor = displayTextColor,
                    primaryColor = displayPrimaryColor,
                    surfaceColor = displaySurfaceColor
                )
                SettingsSection.PRIVACY -> PrivacySettings(
                    onShowDeleteConfirm = viewModel::showDeleteConfirmation,
                    textColor = displayTextColor,
                    primaryColor = displayPrimaryColor,
                    surfaceColor = displaySurfaceColor
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
    
    // Delete Account Confirmation Dialog
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::hideDeleteConfirmation,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = PriorityCritical
                    )
                    Text("Delete Account?", color = displayTextColor)
                }
            },
            text = {
                Text("This action cannot be undone. All your data will be permanently deleted.", color = displayTextColor.copy(alpha = 0.7f))
            },
            confirmButton = {
                Button(
                    onClick = viewModel::deleteAccount,
                    colors = ButtonDefaults.buttonColors(containerColor = PriorityCritical)
                ) {
                    Text("Delete Account", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = viewModel::hideDeleteConfirmation) {
                    Text("Cancel", color = displayTextColor)
                }
            },
            containerColor = if (darkTheme) DarkSurface else White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GeneralSettings(
    settings: AppSettings,
    onLanguageChange: (String) -> Unit,
    onTimezoneChange: (String) -> Unit,
    onDateFormatChange: (String) -> Unit,
    textColor: Color,
    primaryColor: Color,
    surfaceColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        SettingsSectionHeader(title = "Language", textColor = textColor)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            languages.forEach { language ->
                val isSelected = settings.language == language.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) primaryColor.copy(alpha = 0.2f) else surfaceColor)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) primaryColor else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onLanguageChange(language.id) }
                        .padding(12.dp)
                ) {
                    Text(
                        text = language.flag,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = language.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) primaryColor else textColor
                    )
                }
            }
        }
        
        SettingsSectionHeader(title = "Timezone", textColor = textColor)
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = timezones.find { it.id == settings.timezone }?.name
                    ?: settings.timezone,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = textColor.copy(alpha = 0.2f),
                    focusedContainerColor = surfaceColor,
                    unfocusedContainerColor = surfaceColor,
                    focusedTextColor = textColor,
                    unfocusedTextColor = textColor
                ),
                shape = RoundedCornerShape(16.dp)
            )
            
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(if (textColor == Color.White) DarkSurface else White)
            ) {
                timezones.forEach { timezone ->
                    DropdownMenuItem(
                        text = { Text(timezone.name, color = textColor) },
                        onClick = {
                            onTimezoneChange(timezone.id)
                            expanded = false
                        }
                    )
                }
            }
        }
        
        SettingsSectionHeader(title = "Date Format", textColor = textColor)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dateFormats.forEach { format ->
                val isSelected = settings.dateFormat == format.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onDateFormatChange(format.id) },
                    label = { Text(format.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = primaryColor,
                        selectedLabelColor = Color.White,
                        containerColor = surfaceColor,
                        labelColor = textColor
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color.Transparent,
                        selectedBorderColor = primaryColor
                    )
                )
            }
        }
    }
}

@Composable
private fun NotificationSettings(
    settings: AppSettings,
    onSoundEnabledChange: (Boolean) -> Unit,
    onQuietHoursEnabledChange: (Boolean) -> Unit,
    onQuietHoursStartChange: (String) -> Unit,
    onQuietHoursEndChange: (String) -> Unit,
    textColor: Color,
    primaryColor: Color,
    surfaceColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        SettingsItem(
            title = "Notification Sound",
            description = "Play a sound when a notification arrives",
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            Switch(
                checked = settings.soundEnabled,
                onCheckedChange = onSoundEnabledChange,
                colors = SwitchDefaults.colors(checkedTrackColor = primaryColor)
            )
        }
        
        SettingsItem(
            title = "Quiet Hours",
            description = "Silence notifications during specific times",
            icon = Icons.Default.Bedtime,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            Switch(
                checked = settings.quietHoursEnabled,
                onCheckedChange = onQuietHoursEnabledChange,
                colors = SwitchDefaults.colors(checkedTrackColor = primaryColor)
            )
        }
        
        AnimatedVisibility(visible = settings.quietHoursEnabled) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = settings.quietHoursStart,
                    onValueChange = onQuietHoursStartChange,
                    label = { Text("Start Time") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = textColor.copy(alpha = 0.2f),
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                OutlinedTextField(
                    value = settings.quietHoursEnd,
                    onValueChange = onQuietHoursEndChange,
                    label = { Text("End Time") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = textColor.copy(alpha = 0.2f),
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AppearanceSettings(
    settings: AppSettings,
    onThemeChange: (AppTheme) -> Unit,
    onAccentColorChange: (String) -> Unit,
    onFontSizeChange: (FontSize) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    textColor: Color,
    primaryColor: Color,
    surfaceColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        SettingsSectionHeader(title = "Theme", textColor = textColor)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTheme.entries.forEach { theme ->
                val isSelected = settings.theme == theme
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) primaryColor.copy(alpha = 0.2f) else surfaceColor)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) primaryColor else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onThemeChange(theme) }
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = when (theme) {
                            AppTheme.LIGHT -> Icons.Default.LightMode
                            AppTheme.DARK -> Icons.Default.DarkMode
                            AppTheme.AUTO -> Icons.Default.SettingsSuggest
                        },
                        contentDescription = null,
                        tint = if (isSelected) primaryColor else textColor.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = theme.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) primaryColor else textColor
                    )
                }
            }
        }
        
        SettingsSectionHeader(title = "Accent Color", textColor = textColor)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            accentColors.forEach { colorHex ->
                val isSelected = settings.accentColor == colorHex
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex.toColorInt()))
                        .border(
                            width = 2.dp,
                            color = if (isSelected) textColor else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onAccentColorChange(colorHex) }
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (colorHex == "#FFFFFF") Color.Black else Color.White,
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.Center)
                        )
                    }
                }
            }
        }
        
        SettingsSectionHeader(title = "Font Size", textColor = textColor)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FontSize.entries.forEach { size ->
                val isSelected = settings.fontSize == size
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) primaryColor.copy(alpha = 0.2f) else surfaceColor)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) primaryColor else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onFontSizeChange(size) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "A",
                        style = when(size) {
                            FontSize.SMALL -> MaterialTheme.typography.bodySmall
                            FontSize.MEDIUM -> MaterialTheme.typography.bodyMedium
                            FontSize.LARGE -> MaterialTheme.typography.bodyLarge
                        },
                        color = if (isSelected) primaryColor else textColor
                    )
                }
            }
        }
        
        SettingsItem(
            title = "Reduce Motion",
            description = "Minimize animations and transitions",
            icon = Icons.Default.Accessibility,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            Switch(
                checked = settings.reduceMotion,
                onCheckedChange = onReduceMotionChange,
                colors = SwitchDefaults.colors(checkedTrackColor = primaryColor)
            )
        }
    }
}

@Composable
private fun AccountSettings(
    user: User?,
    onNavigateToEditProfile: () -> Unit,
    textColor: Color,
    primaryColor: Color,
    surfaceColor: Color
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = surfaceColor)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(primaryColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user?.name?.take(2)?.uppercase() ?: "??",
                        style = MaterialTheme.typography.headlineSmall,
                        color = primaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = user?.name ?: "Guest User",
                        style = MaterialTheme.typography.titleLarge,
                        color = textColor
                    )
                    Text(
                        text = user?.email ?: "No email set",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onNavigateToEditProfile) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = textColor.copy(alpha = 0.6f))
                }
            }
        }
        
        SettingsItem(
            title = "Cloud Sync",
            description = "Synchronize your settings across all devices",
            icon = Icons.Default.CloudSync,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            Button(
                onClick = { Toast.makeText(context, "Syncing data...", Toast.LENGTH_SHORT).show() },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor, contentColor = Color.White)
            ) {
                Text("Sync Now")
            }
        }
    }
}

@Composable
private fun PrivacySettings(
    onShowDeleteConfirm: () -> Unit,
    textColor: Color,
    primaryColor: Color,
    surfaceColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        SettingsItem(
            title = "Share Analytics",
            description = "Help us improve by sharing anonymous usage data",
            icon = Icons.Default.Analytics,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            var checked by remember { mutableStateOf(true) }
            Switch(
                checked = checked,
                onCheckedChange = { checked = it },
                colors = SwitchDefaults.colors(checkedTrackColor = primaryColor)
            )
        }
        
        HorizontalDivider(color = textColor.copy(alpha = 0.1f))
        
        Text(
            text = "Danger Zone",
            style = MaterialTheme.typography.titleMedium,
            color = PriorityCritical,
            fontWeight = FontWeight.SemiBold
        )
        
        SettingsItem(
            title = "Delete Account",
            description = "Permanently delete your account and all data",
            icon = Icons.Default.DeleteForever,
            titleColor = PriorityCritical,
            textColor = textColor,
            surfaceColor = surfaceColor
        ) {
            Button(
                onClick = onShowDeleteConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = PriorityCritical)
            ) {
                Text("Delete", color = Color.White)
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    textColor: Color
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = textColor,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsItem(
    title: String,
    description: String,
    icon: ImageVector,
    titleColor: Color? = null,
    textColor: Color,
    surfaceColor: Color,
    action: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = textColor.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = titleColor ?: textColor)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = textColor.copy(alpha = 0.6f))
        }
        action()
    }
}

private val accentColors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#22C55E", "#EAB308", "#000000", "#FFFFFF")
