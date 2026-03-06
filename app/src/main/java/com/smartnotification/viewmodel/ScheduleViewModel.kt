package com.smartnotification.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnotification.data.model.Notification
import com.smartnotification.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class ScheduleViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    private val _viewMode = MutableStateFlow(ScheduleViewMode.CALENDAR)
    val viewMode: StateFlow<ScheduleViewMode> = _viewMode.asStateFlow()
    
    private val _currentDate = MutableStateFlow(Date())
    val currentDate: StateFlow<Date> = _currentDate.asStateFlow()
    
    private val _selectedDate = MutableStateFlow<Date?>(null)
    val selectedDate: StateFlow<Date?> = _selectedDate.asStateFlow()
    
    val scheduledNotifications: StateFlow<List<Notification>> = repository.notifications
    
    private val _isEditing = MutableStateFlow<Notification?>(null)
    val isEditing: StateFlow<Notification?> = _isEditing.asStateFlow()

    fun setViewMode(mode: ScheduleViewMode) {
        _viewMode.value = mode
    }
    
    fun navigateMonth(direction: Int) {
        val calendar = Calendar.getInstance()
        calendar.time = _currentDate.value
        calendar.add(Calendar.MONTH, direction)
        _currentDate.value = calendar.time
    }
    
    fun goToToday() {
        _currentDate.value = Date()
        _selectedDate.value = Date()
    }
    
    fun selectDate(date: Date) {
        _selectedDate.value = date
    }
    
    fun getNotificationsForDate(date: Date): List<Notification> {
        return scheduledNotifications.value.filter { notification ->
            notification.scheduledFor?.let { scheduledDate ->
                isSameDay(scheduledDate, date)
            } ?: false
        }
    }
    
    fun deleteNotification(id: String) {
        repository.deleteNotification(id)
    }
    
    fun startEditing(notification: Notification) {
        _isEditing.value = notification
    }
    
    fun stopEditing() {
        _isEditing.value = null
    }
    
    fun rescheduleNotification(notification: Notification, newDate: Date) {
        val updated = notification.copy(scheduledFor = newDate)
        repository.updateNotification(updated)
        _isEditing.value = null
    }

    fun getDaysInMonth(): List<Int?> {
        val calendar = Calendar.getInstance()
        calendar.time = _currentDate.value
        
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        
        val days = mutableListOf<Int?>()
        repeat(firstDayOfWeek) { days.add(null) }
        for (day in 1..daysInMonth) {
            days.add(day)
        }
        return days
    }
    
    fun isToday(day: Int): Boolean {
        val today = Calendar.getInstance()
        val current = Calendar.getInstance()
        current.time = _currentDate.value
        return day == today.get(Calendar.DAY_OF_MONTH) &&
               current.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
               current.get(Calendar.YEAR) == today.get(Calendar.YEAR)
    }
    
    fun isSelected(day: Int): Boolean {
        val selected = _selectedDate.value ?: return false
        val current = Calendar.getInstance()
        current.time = _currentDate.value
        val selectedCal = Calendar.getInstance()
        selectedCal.time = selected
        return day == selectedCal.get(Calendar.DAY_OF_MONTH) &&
               current.get(Calendar.MONTH) == selectedCal.get(Calendar.MONTH) &&
               current.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR)
    }
    
    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    fun formatTime(date: Date): String {
        return java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(date)
    }
    
    fun formatDate(date: Date): String {
        return java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(date)
    }
}

enum class ScheduleViewMode {
    CALENDAR, LIST, TIMELINE
}
