package com.smartnotification.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnotification.data.model.Notification
import com.smartnotification.data.model.NotificationStatus
import com.smartnotification.data.model.Priority
import com.smartnotification.data.repository.DateRange
import com.smartnotification.data.repository.NotificationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date

class HistoryViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    val notifications: StateFlow<List<Notification>> = repository.notifications
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _showFilters = MutableStateFlow(false)
    val showFilters: StateFlow<Boolean> = _showFilters.asStateFlow()
    
    private val _selectedNotifications = MutableStateFlow<Set<String>>(emptySet())
    val selectedNotifications: StateFlow<Set<String>> = _selectedNotifications.asStateFlow()
    
    private val _statusFilter = MutableStateFlow<NotificationStatus?>(null)
    val statusFilter: StateFlow<NotificationStatus?> = _statusFilter.asStateFlow()
    
    private val _priorityFilter = MutableStateFlow<Priority?>(null)
    val priorityFilter: StateFlow<Priority?> = _priorityFilter.asStateFlow()
    
    private val _dateRangeFilter = MutableStateFlow<DateRange?>(null)
    val dateRangeFilter: StateFlow<DateRange?> = _dateRangeFilter.asStateFlow()

    // Optimized filtering using StateFlow
    val filteredNotifications: StateFlow<List<Notification>> = combine(
        notifications, _searchQuery, _statusFilter, _priorityFilter, _dateRangeFilter
    ) { all, query, status, priority, range ->
        all.filter { notification ->
            val matchesQuery = query.isEmpty() || 
                notification.title.contains(query, ignoreCase = true) ||
                notification.message.contains(query, ignoreCase = true) ||
                notification.app.contains(query, ignoreCase = true)
            
            val matchesStatus = status == null || notification.status == status
            val matchesPriority = priority == null || notification.priority == priority
            
            val matchesDate = when (range) {
                DateRange.TODAY -> isToday(notification.timestamp)
                DateRange.WEEK -> isThisWeek(notification.timestamp)
                DateRange.MONTH -> isThisMonth(notification.timestamp)
                null -> true
            }
            
            matchesQuery && matchesStatus && matchesPriority && matchesDate
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Optimized grouping using StateFlow
    val groupedNotifications: StateFlow<Map<String, List<Notification>>> = filteredNotifications
        .map { filtered ->
            filtered.groupBy { getGroupKey(it.timestamp) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun toggleFilters() {
        _showFilters.value = !_showFilters.value
    }
    
    fun setStatusFilter(status: NotificationStatus?) {
        _statusFilter.value = status
    }
    
    fun setPriorityFilter(priority: Priority?) {
        _priorityFilter.value = priority
    }
    
    fun setDateRangeFilter(range: DateRange?) {
        _dateRangeFilter.value = range
    }
    
    fun toggleSelection(id: String) {
        val current = _selectedNotifications.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _selectedNotifications.value = current
    }
    
    fun selectAll() {
        val filtered = filteredNotifications.value
        if (_selectedNotifications.value.size == filtered.size) {
            _selectedNotifications.value = emptySet()
        } else {
            _selectedNotifications.value = filtered.map { it.id }.toSet()
        }
    }
    
    fun clearSelection() {
        _selectedNotifications.value = emptySet()
    }
    
    fun markSelectedAsRead() {
        viewModelScope.launch {
            _selectedNotifications.value.forEach { id ->
                repository.markAsRead(id)
            }
            clearSelection()
        }
    }
    
    fun deleteSelected() {
        viewModelScope.launch {
            _selectedNotifications.value.forEach { id ->
                repository.deleteNotification(id)
            }
            clearSelection()
        }
    }
    
    fun resetFilters() {
        _statusFilter.value = null
        _priorityFilter.value = null
        _dateRangeFilter.value = null
    }
    
    private fun isToday(date: Date): Boolean {
        val now = Date()
        return date.date == now.date && date.month == now.month && date.year == now.year
    }
    
    private fun isThisWeek(date: Date): Boolean {
        val now = Date()
        val diff = now.time - date.time
        return diff <= 7 * 24 * 60 * 60 * 1000
    }
    
    private fun isThisMonth(date: Date): Boolean {
        val now = Date()
        return date.month == now.month && date.year == now.year
    }
    
    private fun getGroupKey(date: Date): String {
        val now = Date()
        val diff = now.time - date.time
        val days = diff / (1000 * 60 * 60 * 24)
        
        return when {
            days < 1 -> "Today"
            days < 2 -> "Yesterday"
            days < 7 -> "This Week"
            days < 30 -> "This Month"
            else -> "Earlier"
        }
    }
    
    fun formatTime(date: Date): String {
        val now = Date()
        val diff = now.time - date.time
        val minutes = diff / (1000 * 60)
        val hours = diff / (1000 * 60 * 60)
        val days = diff / (1000 * 60 * 60 * 24)
        
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            else -> "${days}d ago"
        }
    }
    
    fun markAsRead(id: String) {
        viewModelScope.launch {
            repository.markAsRead(id)
        }
    }
    
    fun deleteNotification(id: String) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }
}
