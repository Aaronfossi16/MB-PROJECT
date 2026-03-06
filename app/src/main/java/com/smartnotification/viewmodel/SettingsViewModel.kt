package com.smartnotification.viewmodel

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import com.smartnotification.data.model.AppSettings
import com.smartnotification.data.model.AppTheme
import com.smartnotification.data.model.FontSize
import com.smartnotification.data.model.User
import com.smartnotification.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    val settings: StateFlow<AppSettings> = repository.settings
    
    private val _selectedSection = MutableStateFlow(SettingsSection.GENERAL)
    val selectedSection: StateFlow<SettingsSection> = _selectedSection.asStateFlow()
    
    private val _showDeleteConfirm = MutableStateFlow(false)
    val showDeleteConfirm: StateFlow<Boolean> = _showDeleteConfirm.asStateFlow()
    
    fun selectSection(section: SettingsSection) {
        _selectedSection.value = section
    }
    
    fun updateLanguage(language: String) {
        repository.updateSettings(settings.value.copy(language = language))
        // Apply language change immediately
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(language)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    fun updateCurrentUser(user: User?) {
        repository.updateCurrentUser(user)
    }
    
    fun updateTimezone(timezone: String) {
        repository.updateSettings(settings.value.copy(timezone = timezone))
    }
    
    fun updateDateFormat(format: String) {
        repository.updateSettings(settings.value.copy(dateFormat = format))
    }
    
    fun updateSoundEnabled(enabled: Boolean) {
        repository.updateSettings(settings.value.copy(soundEnabled = enabled))
    }
    
    fun updateQuietHoursEnabled(enabled: Boolean) {
        repository.updateSettings(settings.value.copy(quietHoursEnabled = enabled))
    }
    
    fun updateQuietHoursStart(time: String) {
        repository.updateSettings(settings.value.copy(quietHoursStart = time))
    }
    
    fun updateQuietHoursEnd(time: String) {
        repository.updateSettings(settings.value.copy(quietHoursEnd = time))
    }
    
    fun updateTheme(theme: AppTheme) {
        repository.updateSettings(settings.value.copy(theme = theme))
    }
    
    fun updateAccentColor(color: String) {
        repository.updateSettings(settings.value.copy(accentColor = color))
    }
    
    fun updateFontSize(size: FontSize) {
        repository.updateSettings(settings.value.copy(fontSize = size))
    }
    
    fun updateReduceMotion(reduce: Boolean) {
        repository.updateSettings(settings.value.copy(reduceMotion = reduce))
    }
    
    fun showDeleteConfirmation() {
        _showDeleteConfirm.value = true
    }
    
    fun hideDeleteConfirmation() {
        _showDeleteConfirm.value = false
    }
    
    fun deleteAccount() {
        // Implement account deletion logic
        _showDeleteConfirm.value = false
    }
    
    fun clearAllData() {
        // Implement clear data logic
    }
}

enum class SettingsSection {
    GENERAL, NOTIFICATIONS, APPEARANCE, ACCOUNT, PRIVACY
}

// Data classes for settings UI
data class Language(
    val id: String,
    val name: String,
    val flag: String
)

data class Timezone(
    val id: String,
    val name: String
)

data class DateFormat(
    val id: String,
    val name: String
)

data class AccentColor(
    val id: String,
    val name: String,
    val color: androidx.compose.ui.graphics.Color
)

// Static data
val languages = listOf(
    Language("en", "English", "🇺🇸"),
    Language("es", "Spanish", "🇪🇸"),
    Language("fr", "French", "🇫🇷"),
    Language("de", "German", "🇩🇪"),
    Language("it", "Italian", "🇮🇹"),
    Language("pt", "Portuguese", "🇧🇷"),
    Language("ru", "Russian", "🇷🇺"),
    Language("zh", "Chinese", "🇨🇳"),
    Language("ja", "Japanese", "🇯🇵"),
    Language("ko", "Korean", "🇰🇷")
)

val timezones = listOf(
    Timezone("UTC", "UTC (Coordinated Universal Time)"),
    Timezone("EST", "EST (Eastern Standard Time)"),
    Timezone("CST", "CST (Central Standard Time)"),
    Timezone("MST", "MST (Mountain Standard Time)"),
    Timezone("PST", "PST (Pacific Standard Time)"),
    Timezone("GMT", "GMT (Greenwich Mean Time)"),
    Timezone("CET", "CET (Central European Time)"),
    Timezone("JST", "JST (Japan Standard Time)")
)

val dateFormats = listOf(
    DateFormat("MM/DD/YYYY", "MM/DD/YYYY (US)"),
    DateFormat("DD/MM/YYYY", "DD/MM/YYYY (UK/EU)"),
    DateFormat("YYYY-MM-DD", "YYYY-MM-DD (ISO)")
)
