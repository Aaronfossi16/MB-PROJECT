package com.smartnotification.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Modern App Colors
val ModernPurple = Color(0xFF6C63FF)
val LightPurple = Color(0xFFE0C3FC)
val LightBlue = Color(0xFF8EC5FC)

// Neutral Backgrounds
val White = Color(0xFFFFFFFF)
val OffWhite = Color(0xFFF8F9FA)
val SurfaceLight = Color(0xFFFFFFFF)
val BackgroundLight = Color(0xFFF2F4F7)
val TextPrimary = Color(0xFF2D3436)

// Priority colors (Muted but clear)
val PriorityCritical = Color(0xFFD32F2F) // Red
val PriorityHigh = Color(0xFFF57C00)     // Orange
val PriorityMedium = Color(0xFFFBC02D)   // Yellow
val PriorityLow = Color(0xFF388E3C)      // Green

// Theme Colors
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)

// Dynamic Color Helpers
@Composable
fun getAppTextColor(): Color {
    return MaterialTheme.colorScheme.onBackground
}

@Composable
fun getAppSurfaceColor(): Color {
    return MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
}

@Composable
fun getAppAccentColor(): Color {
    return MaterialTheme.colorScheme.primary
}

// Keep legacy names mapped for compatibility
val PrimaryPurple = ModernPurple
val PrimaryPurpleLight = LightPurple
val PrimaryPurpleDark = Color(0xFF3700B3)
val AccentGold = Color(0xFFFFD700)
val Gray400 = Color(0xFFBDBDBD)
val Gray500 = Color(0xFF9E9E9E)
val Gray600 = Color(0xFF868E96)
val Gray900 = Color(0xFF212529)
val Black = BackgroundLight
val CardBackground = LightPurple
val Red500 = Color(0xFFF44336)
val Blue500 = Color(0xFF2196F3)
val Success = Color(0xFF4CAF50)
val DarkGray = Color(0xFF212121)
