package com.smartnotification.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartnotification.data.model.Notification
import com.smartnotification.data.model.NotificationStatus
import com.smartnotification.data.model.Priority
import com.smartnotification.data.repository.NotificationRepository
import com.smartnotification.data.repository.NotificationStats
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    val notifications: StateFlow<List<Notification>> = repository.notifications
    
    private val _filter = MutableStateFlow<NotificationFilter>(NotificationFilter.ALL)
    val filter: StateFlow<NotificationFilter> = _filter.asStateFlow()
    
    private val _viewMode = MutableStateFlow<ViewMode>(ViewMode.GRID)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    // Derived statistics that update automatically whenever notifications change
    val stats: StateFlow<NotificationStats> = repository.notifications
        .map { list ->
            NotificationStats(
                total = list.size,
                unread = list.count { it.status == NotificationStatus.UNREAD },
                scheduled = list.count { it.scheduledFor != null },
                priority = list.count { it.priority == Priority.CRITICAL || it.priority == Priority.HIGH }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NotificationStats(0, 0, 0, 0)
        )

    // Optimized filtered notifications using StateFlow
    val filteredNotifications: StateFlow<List<Notification>> = combine(notifications, _filter) { all, currentFilter ->
        when (currentFilter) {
            NotificationFilter.ALL -> all
            NotificationFilter.UNREAD -> all.filter { it.status == NotificationStatus.UNREAD }
            NotificationFilter.PRIORITY -> all.filter {
                it.priority == Priority.CRITICAL || 
                it.priority == Priority.HIGH
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    fun setFilter(filter: NotificationFilter) {
        _filter.value = filter
    }
    
    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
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

enum class NotificationFilter {
    ALL, UNREAD, PRIORITY
}

enum class ViewMode {
    GRID, LIST
}
