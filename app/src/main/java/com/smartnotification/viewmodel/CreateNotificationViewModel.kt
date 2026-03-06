package com.smartnotification.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnotification.data.model.Priority
import com.smartnotification.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class CreateNotificationViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    private val _currentStep = MutableStateFlow(1)
    val currentStep: StateFlow<Int> = _currentStep.asStateFlow()
    
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()
    
    private val _showSuccess = MutableStateFlow(false)
    val showSuccess: StateFlow<Boolean> = _showSuccess.asStateFlow()
    
    // Form data
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()
    
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message.asStateFlow()
    
    private val _selectedApp = MutableStateFlow("system")
    val selectedApp: StateFlow<String> = _selectedApp.asStateFlow()
    
    private val _priority = MutableStateFlow(Priority.MEDIUM)
    val priority: StateFlow<Priority> = _priority.asStateFlow()
    
    private val _sendImmediately = MutableStateFlow(true)
    val sendImmediately: StateFlow<Boolean> = _sendImmediately.asStateFlow()
    
    private val _scheduledDate = MutableStateFlow("")
    val scheduledDate: StateFlow<String> = _scheduledDate.asStateFlow()
    
    private val _scheduledTime = MutableStateFlow("")
    val scheduledTime: StateFlow<String> = _scheduledTime.asStateFlow()
    
    private val _isRecurring = MutableStateFlow(false)
    val isRecurring: StateFlow<Boolean> = _isRecurring.asStateFlow()
    
    private val _recurrencePattern = MutableStateFlow("daily")
    val recurrencePattern: StateFlow<String> = _recurrencePattern.asStateFlow()
    
    private val _targetUsers = MutableStateFlow("all")
    val targetUsers: StateFlow<String> = _targetUsers.asStateFlow()
    
    fun updateTitle(title: String) {
        _title.value = title
    }
    
    fun updateMessage(message: String) {
        _message.value = message
    }
    
    fun updateApp(app: String) {
        _selectedApp.value = app
    }
    
    fun updatePriority(priority: Priority) {
        _priority.value = priority
    }
    
    fun updateSendImmediately(immediate: Boolean) {
        _sendImmediately.value = immediate
    }
    
    fun updateScheduledDate(date: String) {
        _scheduledDate.value = date
    }
    
    fun updateScheduledTime(time: String) {
        _scheduledTime.value = time
    }
    
    fun updateIsRecurring(recurring: Boolean) {
        _isRecurring.value = recurring
    }
    
    fun updateRecurrencePattern(pattern: String) {
        _recurrencePattern.value = pattern
    }
    
    fun updateTargetUsers(users: String) {
        _targetUsers.value = users
    }
    
    fun canProceed(): Boolean {
        return when (_currentStep.value) {
            1 -> _title.value.isNotBlank() && _message.value.isNotBlank()
            2 -> _sendImmediately.value || (_scheduledDate.value.isNotBlank() && _scheduledTime.value.isNotBlank())
            3 -> true
            else -> true
        }
    }
    
    fun nextStep() {
        if (_currentStep.value < 4) {
            _currentStep.value = _currentStep.value + 1
        }
    }
    
    fun previousStep() {
        if (_currentStep.value > 1) {
            _currentStep.value = _currentStep.value - 1
        }
    }
    
    fun submit() {
        viewModelScope.launch {
            _isSubmitting.value = true
            
            // Simulate network delay
            kotlinx.coroutines.delay(1500)
            
            val appNames = mapOf(
                "system" to "System",
                "calendar" to "Calendar",
                "messages" to "Messages",
                "security" to "Security",
                "analytics" to "Analytics"
            )
            
            val appIcons = mapOf(
                "system" to "settings",
                "calendar" to "calendar",
                "messages" to "message",
                "security" to "shield",
                "analytics" to "bar_chart"
            )
            
            val scheduledFor = if (_sendImmediately.value) {
                null
            } else {
                try {
                    val dateTime = "${_scheduledDate.value}T${_scheduledTime.value}"
                    java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.getDefault()).parse(dateTime)
                } catch (e: Exception) {
                    null
                }
            }
            
            repository.createNotification(
                title = _title.value,
                message = _message.value,
                app = appNames[_selectedApp.value] ?: "System",
                appIcon = appIcons[_selectedApp.value] ?: "settings",
                priority = _priority.value,
                scheduledFor = scheduledFor,
                isRecurring = _isRecurring.value,
                recurrencePattern = if (_isRecurring.value) _recurrencePattern.value else null
            )
            
            _isSubmitting.value = false
            _showSuccess.value = true
        }
    }
    
    fun reset() {
        _currentStep.value = 1
        _title.value = ""
        _message.value = ""
        _selectedApp.value = "system"
        _priority.value = Priority.MEDIUM
        _sendImmediately.value = true
        _scheduledDate.value = ""
        _scheduledTime.value = ""
        _isRecurring.value = false
        _recurrencePattern.value = "daily"
        _targetUsers.value = "all"
        _showSuccess.value = false
    }
}
