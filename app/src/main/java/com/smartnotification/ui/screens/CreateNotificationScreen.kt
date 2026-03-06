package com.smartnotification.ui.screens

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.data.model.Priority
import com.smartnotification.ui.components.LoadingButton
import com.smartnotification.ui.components.StepIndicator
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.CreateNotificationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNotificationScreen(
    viewModel: CreateNotificationViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val showSuccess by viewModel.showSuccess.collectAsStateWithLifecycle()
    
    val title by viewModel.title.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val selectedApp by viewModel.selectedApp.collectAsStateWithLifecycle()
    val priority by viewModel.priority.collectAsStateWithLifecycle()
    val sendImmediately by viewModel.sendImmediately.collectAsStateWithLifecycle()
    val scheduledDate by viewModel.scheduledDate.collectAsStateWithLifecycle()
    val scheduledTime by viewModel.scheduledTime.collectAsStateWithLifecycle()
    
    val primaryColor = getAppAccentColor()
    val textColor = getAppTextColor()
    val surfaceColor = getAppSurfaceColor()

    if (showSuccess) {
        SuccessScreen(
            onNavigateBack = {
                viewModel.reset()
                onNavigateBack()
            },
            onCreateAnother = {
                viewModel.reset()
            },
            primaryColor = primaryColor,
            textColor = textColor
        )
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = textColor)
            }
            Text(
                text = "Create Notification",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = textColor,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Step 1: Basic Info
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Content", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor)
                OutlinedTextField(
                    value = title,
                    onValueChange = viewModel::updateTitle,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = textColor.copy(alpha = 0.5f)
                    )
                )
                
                OutlinedTextField(
                    value = message,
                    onValueChange = viewModel::updateMessage,
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                        focusedContainerColor = surfaceColor,
                        unfocusedContainerColor = surfaceColor,
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = textColor.copy(alpha = 0.5f)
                    )
                )
            }
            
            HorizontalDivider(color = textColor.copy(alpha = 0.1f))
            
            // Step 2: Priority
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Priority Level", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Priority.entries.forEach { p ->
                        val isSelected = priority == p
                        val color = when (p) {
                            Priority.CRITICAL -> PriorityCritical
                            Priority.HIGH -> PriorityHigh
                            Priority.MEDIUM -> PriorityMedium
                            Priority.LOW -> PriorityLow
                        }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) color else color.copy(alpha = 0.1f))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) color else color.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.updatePriority(p) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = p.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else color,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
            
            HorizontalDivider(color = textColor.copy(alpha = 0.1f))
            
            // Step 3: Schedule
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = textColor)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sendImmediately,
                        onCheckedChange = viewModel::updateSendImmediately,
                        colors = CheckboxDefaults.colors(checkedColor = primaryColor)
                    )
                    Text("Send Immediately", style = MaterialTheme.typography.bodyLarge, color = textColor)
                }
                
                if (!sendImmediately) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = scheduledDate,
                            onValueChange = viewModel::updateScheduledDate,
                            label = { Text("Date") },
                            placeholder = { Text("YYYY-MM-DD") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                                focusedContainerColor = surfaceColor,
                                unfocusedContainerColor = surfaceColor,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                focusedLabelColor = primaryColor,
                                unfocusedLabelColor = textColor.copy(alpha = 0.5f)
                            )
                        )
                        OutlinedTextField(
                            value = scheduledTime,
                            onValueChange = viewModel::updateScheduledTime,
                            label = { Text("Time") },
                            placeholder = { Text("HH:MM") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryColor,
                                unfocusedBorderColor = textColor.copy(alpha = 0.3f),
                                focusedContainerColor = surfaceColor,
                                unfocusedContainerColor = surfaceColor,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor,
                                focusedLabelColor = primaryColor,
                                unfocusedLabelColor = textColor.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Submit Button
        Button(
            onClick = viewModel::submit,
            enabled = title.isNotBlank() && message.isNotBlank() && !isSubmitting,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryColor,
                contentColor = Color.White
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Create Notification", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SuccessScreen(onNavigateBack: () -> Unit, onCreateAnother: () -> Unit, primaryColor: Color, textColor: Color) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(100.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Notification Created!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = textColor)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onCreateAnother,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
        ) {
            Text("Create Another", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onNavigateBack) {
            Text("Back to Home", color = primaryColor)
        }
    }
}
