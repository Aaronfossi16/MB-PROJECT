package com.smartnotification

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartnotification.ui.screens.*
import com.smartnotification.ui.theme.SmartNotificationTheme
import com.smartnotification.ui.theme.*
import com.smartnotification.viewmodel.*
import com.smartnotification.data.model.User
import com.smartnotification.data.model.Notification
import com.smartnotification.data.model.AppSettings
import com.smartnotification.data.model.AppTheme
import com.smartnotification.data.local.DataStoreManager
import com.smartnotification.data.repository.NotificationRepository

class MainActivity : ComponentActivity() {
    private lateinit var dataStoreManager: DataStoreManager
    private lateinit var repository: NotificationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        dataStoreManager = DataStoreManager(this)
        repository = NotificationRepository(dataStoreManager)
        
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return SettingsViewModel(repository) as T
                    }
                }
            )
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            
            SmartNotificationTheme(settings = settings) {
                val darkTheme = when (settings.theme) {
                    AppTheme.DARK -> true
                    AppTheme.LIGHT -> false
                    AppTheme.AUTO -> isSystemInDarkTheme()
                }
                
                val backgroundGradient = if (darkTheme) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF121212), Color(0xFF1E1E1E))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(LightPurple, LightBlue)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush = backgroundGradient)
                ) {
                    var showSignup by remember { mutableStateOf(true) }
                    val currentUser = settings.currentUser
                    
                    if (currentUser == null) {
                        if (showSignup) {
                            SignupScreen(
                                onSignupSuccess = { user: User ->
                                    settingsViewModel.updateCurrentUser(user)
                                },
                                onNavigateToLogin = { 
                                    showSignup = false 
                                }
                            )
                        } else {
                            LoginScreen(
                                onLoginSuccess = { user: User ->
                                    settingsViewModel.updateCurrentUser(user)
                                },
                                onNavigateToSignup = { 
                                    showSignup = true 
                                }
                            )
                        }
                    } else {
                        SmartNotificationApp(user = currentUser, repository = repository)
                    }
                }
            }
        }
    }
}

enum class Screen {
    DASHBOARD, CREATE, SCHEDULE, HISTORY, PRIORITY, SETTINGS, EDIT_PROFILE, DETAIL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartNotificationApp(user: User?, repository: NotificationRepository) {
    var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }
    var selectedNotification by remember { mutableStateOf<Notification?>(null) }
    
    val notifications by repository.notifications.collectAsStateWithLifecycle()
    val unreadCount = notifications.count { it.status == com.smartnotification.data.model.NotificationStatus.UNREAD }
    
    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            if (currentScreen != Screen.EDIT_PROFILE && currentScreen != Screen.DETAIL) {
                BottomNavigation(
                    currentScreen = currentScreen,
                    onScreenChange = { currentScreen = it },
                    unreadCount = unreadCount
                )
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top App Bar
            if (currentScreen != Screen.EDIT_PROFILE && currentScreen != Screen.DETAIL) {
                TopAppBar(
                    currentScreen = currentScreen,
                    user = user,
                    onSearchClick = {
                        Toast.makeText(context, "Search functionality coming soon!", Toast.LENGTH_SHORT).show()
                    },
                    onProfileClick = {
                        currentScreen = Screen.SETTINGS
                    }
                )
            }
            
            // Screen Content
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        if (targetState.ordinal > initialState.ordinal) {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                        }
                    },
                    label = "screen_content"
                ) { screen ->
                    when (screen) {
                        Screen.DASHBOARD -> DashboardScreen(
                            viewModel = viewModel(factory = object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return DashboardViewModel(repository) as T
                                }
                            }),
                            onNavigateToCreate = { currentScreen = Screen.CREATE },
                            onNotificationClick = { notification ->
                                selectedNotification = notification
                                currentScreen = Screen.DETAIL
                            }
                        )
                        Screen.CREATE -> CreateNotificationScreen(
                            onNavigateBack = { currentScreen = Screen.DASHBOARD }
                        )
                        Screen.SCHEDULE -> ScheduleScreen()
                        Screen.HISTORY -> HistoryScreen()
                        Screen.PRIORITY -> PrioritySettingsScreen()
                        Screen.SETTINGS -> SettingsScreen(
                            viewModel = viewModel(factory = object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return SettingsViewModel(repository) as T
                                }
                            }),
                            onNavigateToEditProfile = { currentScreen = Screen.EDIT_PROFILE }
                        )
                        Screen.EDIT_PROFILE -> EditProfileScreen(
                            viewModel = viewModel(factory = object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    return SettingsViewModel(repository) as T
                                }
                            }),
                            onNavigateBack = { currentScreen = Screen.SETTINGS }
                        )
                        Screen.DETAIL -> {
                            selectedNotification?.let { notification ->
                                NotificationDetailScreen(
                                    notification = notification,
                                    onBack = { currentScreen = Screen.DASHBOARD },
                                    repository = repository
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavigation(
    currentScreen: Screen,
    onScreenChange: (Screen) -> Unit,
    unreadCount: Int
) {
    val items = listOf(
        Screen.DASHBOARD to "Home" to Icons.Default.Home,
        Screen.CREATE to "Create" to Icons.Default.AddCircle,
        Screen.SCHEDULE to "Schedule" to Icons.Default.CalendarToday,
        Screen.PRIORITY to "Priority" to Icons.Default.Flag,
        Screen.SETTINGS to "Settings" to Icons.Default.Settings
    )
    
    NavigationBar(
        containerColor = Color.White.copy(alpha = 0.5f),
        contentColor = TextPrimary,
        tonalElevation = 0.dp,
        modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        items.forEach { (pair, icon) ->
            val (screen, label) = pair
            val isSelected = currentScreen == screen
            
            NavigationBarItem(
                selected = isSelected,
                onClick = { onScreenChange(screen) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (screen == Screen.DASHBOARD && unreadCount > 0) {
                                Badge(containerColor = ModernPurple) {
                                    Text(unreadCount.toString(), color = Color.White)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ModernPurple,
                    selectedTextColor = ModernPurple,
                    unselectedIconColor = TextPrimary.copy(alpha = 0.6f),
                    unselectedTextColor = TextPrimary.copy(alpha = 0.6f),
                    indicatorColor = ModernPurple.copy(alpha = 0.1f)
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
    currentScreen: Screen,
    user: User?,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val title = when (currentScreen) {
        Screen.DASHBOARD -> "Dashboard"
        Screen.CREATE -> "New Alert"
        Screen.SCHEDULE -> "Schedules"
        Screen.HISTORY -> "History"
        Screen.PRIORITY -> "Priorities"
        Screen.SETTINGS -> "Settings"
        else -> "Notify Me 😎"
    }
    
    androidx.compose.material3.TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            IconButton(onClick = onSearchClick) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextPrimary
                )
            }
            
            Box(
                modifier = Modifier
                    .padding(end = 16.dp, start = 8.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ModernPurple)
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user?.name?.take(1)?.uppercase() ?: "U",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent
        )
    )
}
