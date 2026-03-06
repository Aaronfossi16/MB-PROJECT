package com.smartnotification.data.repository

import com.smartnotification.data.local.DataStoreManager
import com.smartnotification.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID

class NotificationRepository(private val dataStoreManager: DataStoreManager? = null) {
    
    private val _notifications = MutableStateFlow<List<Notification>>(getMockNotifications())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()
    
    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()
    
    private val _priorityConfigs = MutableStateFlow<List<PriorityConfig>>(getDefaultPriorityConfigs())
    val priorityConfigs: StateFlow<List<PriorityConfig>> = _priorityConfigs.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        dataStoreManager?.let { manager ->
            CoroutineScope(Dispatchers.IO).launch {
                manager.userFlow.collectLatest { user ->
                    _currentUser.value = user
                    _settings.value = _settings.value.copy(currentUser = user)
                }
            }
        }
    }

    fun getUnreadCount(): Int {
        return _notifications.value.count { it.status == NotificationStatus.UNREAD }
    }
    
    fun getStats(): NotificationStats {
        val all = _notifications.value
        return NotificationStats(
            total = all.size,
            unread = all.count { it.status == NotificationStatus.UNREAD },
            scheduled = all.count { it.scheduledFor != null },
            priority = all.count { it.priority == Priority.CRITICAL || it.priority == Priority.HIGH }
        )
    }
    
    fun markAsRead(id: String) {
        _notifications.value = _notifications.value.map { 
            if (it.id == id) it.copy(status = NotificationStatus.READ) else it 
        }
    }
    
    fun deleteNotification(id: String) {
        _notifications.value = _notifications.value.filter { it.id != id }
    }
    
    fun createNotification(
        title: String,
        message: String,
        app: String,
        appIcon: String,
        priority: Priority,
        scheduledFor: Date? = null,
        isRecurring: Boolean = false,
        recurrencePattern: String? = null
    ) {
        val newNotification = Notification(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            app = app,
            appIcon = appIcon,
            priority = priority,
            status = NotificationStatus.UNREAD,
            timestamp = Date(),
            scheduledFor = scheduledFor,
            isRecurring = isRecurring,
            recurrencePattern = recurrencePattern
        )
        _notifications.value = listOf(newNotification) + _notifications.value
    }

    fun updateNotification(notification: Notification) {
        _notifications.value = _notifications.value.map {
            if (it.id == notification.id) notification else it
        }
    }
    
    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
    }

    fun updateCurrentUser(user: User?) {
        _currentUser.value = user
        _settings.value = _settings.value.copy(currentUser = user)
        
        dataStoreManager?.let { manager ->
            CoroutineScope(Dispatchers.IO).launch {
                if (user != null) {
                    manager.saveUser(user)
                } else {
                    manager.clearUser()
                }
            }
        }
    }
    
    fun updatePriorityConfigs(configs: List<PriorityConfig>) {
        _priorityConfigs.value = configs
    }
    
    fun getScheduledNotifications(): List<Notification> {
        return _notifications.value.filter { it.scheduledFor != null }
    }
    
    fun filterNotifications(
        query: String = "",
        status: NotificationStatus? = null,
        priority: Priority? = null,
        dateRange: DateRange? = null
    ): List<Notification> {
        return _notifications.value.filter { notification ->
            val matchesQuery = query.isEmpty() || 
                notification.title.contains(query, ignoreCase = true) ||
                notification.message.contains(query, ignoreCase = true) ||
                notification.app.contains(query, ignoreCase = true)
            
            val matchesStatus = status == null || notification.status == status
            val matchesPriority = priority == null || notification.priority == priority
            
            val matchesDate = when (dateRange) {
                DateRange.TODAY -> isToday(notification.timestamp)
                DateRange.WEEK -> isThisWeek(notification.timestamp)
                DateRange.MONTH -> isThisMonth(notification.timestamp)
                null -> true
            }
            
            matchesQuery && matchesStatus && matchesPriority && matchesDate
        }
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
    
    private fun getMockNotifications(): List<Notification> {
        return listOf(
            Notification(
                id = "1",
                title = "System Update",
                message = "A new system update is available for your device.",
                app = "System",
                appIcon = "settings",
                priority = Priority.HIGH,
                status = NotificationStatus.UNREAD,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 5)
            ),
            Notification(
                id = "2",
                title = "Meeting Reminder",
                message = "Team standup in 15 minutes.",
                app = "Calendar",
                appIcon = "calendar",
                priority = Priority.MEDIUM,
                status = NotificationStatus.UNREAD,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 30),
                scheduledFor = Date(System.currentTimeMillis() + 1000 * 60 * 15)
            ),
            Notification(
                id = "3",
                title = "Security Alert",
                message = "New login detected from unknown device.",
                app = "Security",
                appIcon = "shield",
                priority = Priority.CRITICAL,
                status = NotificationStatus.UNREAD,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60)
            ),
            Notification(
                id = "4",
                title = "Weekly Report",
                message = "Your weekly activity report is ready.",
                app = "Analytics",
                appIcon = "bar_chart",
                priority = Priority.LOW,
                status = NotificationStatus.READ,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 2)
            ),
            Notification(
                id = "5",
                title = "Backup Complete",
                message = "Your data has been successfully backed up.",
                app = "Backup",
                appIcon = "cloud",
                priority = Priority.LOW,
                status = NotificationStatus.READ,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 4)
            ),
            Notification(
                id = "6",
                title = "New Message",
                message = "You have a new message from John.",
                app = "Messages",
                appIcon = "message",
                priority = Priority.MEDIUM,
                status = NotificationStatus.UNREAD,
                timestamp = Date(System.currentTimeMillis() - 1000 * 60 * 60 * 6)
            )
        )
    }
    
    private fun getDefaultPriorityConfigs(): List<PriorityConfig> {
        return listOf(
            PriorityConfig(
                level = Priority.CRITICAL,
                sound = NotificationSound.URGENT,
                vibration = true,
                ledColor = "#FF0000",
                overrideDND = true,
                autoExpand = true
            ),
            PriorityConfig(
                level = Priority.HIGH,
                sound = NotificationSound.ALERT,
                vibration = true,
                ledColor = "#F97316",
                overrideDND = false,
                autoExpand = true
            ),
            PriorityConfig(
                level = Priority.MEDIUM,
                sound = NotificationSound.NOTIFICATION,
                vibration = false,
                ledColor = "#EAB308",
                overrideDND = false,
                autoExpand = false
            ),
            PriorityConfig(
                level = Priority.LOW,
                sound = NotificationSound.NONE,
                vibration = false,
                ledColor = "#22C55E",
                overrideDND = false,
                autoExpand = false
            )
        )
    }
}

data class NotificationStats(
    val total: Int,
    val unread: Int,
    val scheduled: Int,
    val priority: Int
)

enum class DateRange {
    TODAY, WEEK, MONTH
}
