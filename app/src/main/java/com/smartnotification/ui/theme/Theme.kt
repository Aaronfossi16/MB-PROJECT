package com.smartnotification.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.smartnotification.data.model.AppSettings
import com.smartnotification.data.model.AppTheme
import com.smartnotification.data.model.FontSize
import androidx.core.graphics.toColorInt

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6C63FF),
    onPrimary = Color.White,
    secondary = Gray600,
    onSecondary = Color.White,
    background = Color(0xFFF2F4F7),
    onBackground = Color(0xFF2D3436),
    surface = Color.White,
    onSurface = Color(0xFF2D3436),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6C63FF),
    onPrimary = Color.White,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,
)

@Composable
fun SmartNotificationTheme(
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val darkTheme = when (settings.theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.AUTO -> isSystemInDarkTheme()
    }

    val accentColor = try {
        if (settings.accentColor.isNotEmpty()) {
            Color(settings.accentColor.toColorInt())
        } else {
            Color(0xFF6C63FF)
        }
    } catch (e: Exception) {
        Color(0xFF6C63FF)
    }

    val colorScheme = if (darkTheme) {
        DarkColorScheme.copy(primary = accentColor)
    } else {
        LightColorScheme.copy(primary = accentColor)
    }
    
    val typography = when (settings.fontSize) {
        FontSize.SMALL -> TypographySmall
        FontSize.MEDIUM -> Typography
        FontSize.LARGE -> TypographyLarge
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
