package com.smartnotification.viewmodel

import androidx.lifecycle.ViewModel
import com.smartnotification.data.model.NotificationSound
import com.smartnotification.data.model.Priority
import com.smartnotification.data.model.PriorityConfig
import com.smartnotification.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrioritySettingsViewModel(private val repository: NotificationRepository = NotificationRepository()) : ViewModel() {
    
    val priorityConfigs: StateFlow<List<PriorityConfig>> = repository.priorityConfigs
    
    private val _selectedPriority = MutableStateFlow(Priority.CRITICAL)
    val selectedPriority: StateFlow<Priority> = _selectedPriority.asStateFlow()
    
    private val _testingSound = MutableStateFlow<NotificationSound?>(null)
    val testingSound: StateFlow<NotificationSound?> = _testingSound.asStateFlow()
    
    private val _volume = MutableStateFlow(75)
    val volume: StateFlow<Int> = _volume.asStateFlow()
    
    fun selectPriority(priority: Priority) {
        _selectedPriority.value = priority
    }
    
    fun updateSound(sound: NotificationSound) {
        val configs = priorityConfigs.value.toMutableList()
        val index = configs.indexOfFirst { it.level == _selectedPriority.value }
        if (index != -1) {
            configs[index] = configs[index].copy(sound = sound)
            repository.updatePriorityConfigs(configs)
        }
    }
    
    fun updateVibration(enabled: Boolean) {
        val configs = priorityConfigs.value.toMutableList()
        val index = configs.indexOfFirst { it.level == _selectedPriority.value }
        if (index != -1) {
            configs[index] = configs[index].copy(vibration = enabled)
            repository.updatePriorityConfigs(configs)
        }
    }
    
    fun updateLedColor(color: String) {
        val configs = priorityConfigs.value.toMutableList()
        val index = configs.indexOfFirst { it.level == _selectedPriority.value }
        if (index != -1) {
            configs[index] = configs[index].copy(ledColor = color)
            repository.updatePriorityConfigs(configs)
        }
    }
    
    fun updateOverrideDND(enabled: Boolean) {
        val configs = priorityConfigs.value.toMutableList()
        val index = configs.indexOfFirst { it.level == _selectedPriority.value }
        if (index != -1) {
            configs[index] = configs[index].copy(overrideDND = enabled)
            repository.updatePriorityConfigs(configs)
        }
    }
    
    fun updateAutoExpand(enabled: Boolean) {
        val configs = priorityConfigs.value.toMutableList()
        val index = configs.indexOfFirst { it.level == _selectedPriority.value }
        if (index != -1) {
            configs[index] = configs[index].copy(autoExpand = enabled)
            repository.updatePriorityConfigs(configs)
        }
    }
    
    fun updateVolume(volume: Int) {
        _volume.value = volume
    }
    
    fun testSound(sound: NotificationSound) {
        _testingSound.value = sound
        // Simulate sound playing
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            _testingSound.value = null
        }, 1000)
    }
    
    fun getConfigForPriority(priority: Priority): PriorityConfig? {
        return priorityConfigs.value.find { it.level == priority }
    }
}
