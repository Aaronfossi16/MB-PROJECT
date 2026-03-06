package com.smartnotification.data.model

import java.util.Date

enum class Priority {
    CRITICAL, HIGH, MEDIUM, LOW
}

enum class NotificationStatus {
    UNREAD, READ, ACTIONED
}

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val app: String,
    val appIcon: String,
    val priority: Priority,
    val status: NotificationStatus,
    val timestamp: Date,
    val scheduledFor: Date? = null,
    val isRecurring: Boolean = false,
    val recurrencePattern: String? = null
)

data class ScheduledNotification(
    val notification: Notification,
    val scheduledTime: Date,
    val recurrencePattern: RecurrencePattern? = null
)

enum class RecurrencePattern {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

data class AppSettings(
    val language: String = "en",
    val timezone: String = "UTC",
    val dateFormat: String = "MM/DD/YYYY",
    val soundEnabled: Boolean = true,
    val theme: AppTheme = AppTheme.DARK,
    val accentColor: String = "#FF0000",
    val fontSize: FontSize = FontSize.MEDIUM,
    val reduceMotion: Boolean = false,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00",
    val currentUser: User? = null
)

enum class AppTheme {
    DARK, LIGHT, AUTO
}

enum class FontSize {
    SMALL, MEDIUM, LARGE
}

data class PriorityConfig(
    val level: Priority,
    val sound: NotificationSound = NotificationSound.NOTIFICATION,
    val vibration: Boolean = true,
    val ledColor: String = "#FF0000",
    val overrideDND: Boolean = false,
    val autoExpand: Boolean = false
)

enum class NotificationSound {
    NONE, NOTIFICATION, ALERT, URGENT
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatar: String? = null
)
