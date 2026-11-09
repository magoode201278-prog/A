package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MenuBook
import com.example.ui.components.AppUserGuideDialog
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.AppThemeMode
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CardsFavoritesScreen
import com.example.ui.screens.CultureTriviaScreen
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.outlined.Mosque
import com.example.ui.components.EmailAuthDialog
import com.example.ui.screens.HealthTasksScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerQiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RemembranceScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MunawwaViewModel
import com.example.util.AppLanguage
import com.example.util.LocalAppLanguage
import com.example.util.appStringResource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: MunawwaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val systemInDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                AppThemeMode.SYSTEM -> systemInDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            LaunchedEffect(systemInDark) {
                viewModel.updateSystemDarkTheme(systemInDark)
            }
            val currentLang by viewModel.currentLanguage.collectAsState()

            MyApplicationTheme(darkTheme = isDark) {
                CompositionLocalProvider(
                    LocalAppLanguage provides currentLang,
                    LocalLayoutDirection provides if (currentLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    MainAppContent(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: MunawwaViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val currentLang = LocalAppLanguage.current
    val context = LocalContext.current
    val isDark by viewModel.isDarkMode.collectAsState()

    // Handle back button to return to HOME if on another tab
    if (currentTab != AppTab.HOME) {
        BackHandler {
            viewModel.setTab(AppTab.HOME)
        }
    }

    val syncTime by viewModel.syncTimeState.collectAsState()
    val showUserGuide by viewModel.showUserGuide.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()

    if (showUserGuide) {
        AppUserGuideDialog(
            viewModel = viewModel,
            onDismissRequest = { viewModel.closeUserGuide() }
        )
    }

    if (showAuthDialog) {
        EmailAuthDialog(
            viewModel = viewModel,
            onDismissRequest = { viewModel.closeAuthDialog() }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { viewModel.setTab(AppTab.HOME) }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_foreground),
                                    contentDescription = appStringResource("app_name"),
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = appStringResource("app_name"),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.size(6.dp)
                                ) {}
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "مباشر • ${syncTime.timeShort12}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (currentTab != AppTab.HOME) {
                        IconButton(
                            onClick = { viewModel.setTab(AppTab.HOME) },
                            modifier = Modifier.testTag("top_bar_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "الرجوع للرئيسية",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { viewModel.setTab(AppTab.SETTINGS) },
                            modifier = Modifier.testTag("top_bar_settings_btn")
                        ) {
                            Icon(
                                imageVector = if (currentTab == AppTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = appStringResource("tab_settings"),
                                tint = if (currentTab == AppTab.SETTINGS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Quick User Guide
                    IconButton(
                        onClick = { viewModel.openUserGuide() },
                        modifier = Modifier.testTag("top_bar_guide_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "دليل وشرح الاستخدام",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Quick Light/Dark Mode Toggle with animated visual feedback
                    IconButton(
                        onClick = {
                            viewModel.toggleDarkMode()
                            val msg = if (!isDark) "🌙 تم تفعيل الوضع الداكن للإضاءة المنخفضة" else "☀️ تم تفعيل الوضع الفاتح"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("top_bar_theme_toggle_btn")
                    ) {
                        AnimatedContent(
                            targetState = isDark,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.8f, animationSpec = tween(220)))
                                    .togetherWith(fadeOut(animationSpec = tween(220)) + scaleOut(targetScale = 0.8f, animationSpec = tween(220)))
                            },
                            label = "theme_toggle_transition"
                        ) { darkActive ->
                            if (darkActive) {
                                Icon(
                                    imageVector = Icons.Default.LightMode,
                                    contentDescription = "التبديل إلى الوضع الفاتح",
                                    tint = Color(0xFFFBBF24)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.DarkMode,
                                    contentDescription = "التبديل إلى الوضع الداكن",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    // Email/Google Authentication Profile Button in TopAppBar
                    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
                    val userEmail by viewModel.userEmail.collectAsState()
                    IconButton(
                        onClick = { viewModel.openAuthDialog() },
                        modifier = Modifier.testTag("top_bar_auth_btn")
                    ) {
                        if (isLoggedIn) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AccountCircle,
                                        contentDescription = "الملف الشخصي: $userEmail",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Login,
                                        contentDescription = "تسجيل الدخول السريع",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    val navItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.HOME,
                        onClick = { viewModel.setTab(AppTab.HOME) },
                        colors = navItemColors,
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.HOME) Icons.Default.Home else Icons.Outlined.Home,
                                contentDescription = appStringResource("tab_home")
                            )
                        },
                        label = { Text(appStringResource("tab_home"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_home")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.PRAYER_QIBLA,
                        onClick = { viewModel.setTab(AppTab.PRAYER_QIBLA) },
                        colors = navItemColors,
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.PRAYER_QIBLA) Icons.Default.Mosque else Icons.Outlined.Mosque,
                                contentDescription = appStringResource("tab_prayer_qibla")
                            )
                        },
                        label = { Text(appStringResource("tab_prayer_qibla"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_prayer")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.REMEMBRANCE,
                        onClick = { viewModel.setTab(AppTab.REMEMBRANCE) },
                        colors = navItemColors,
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.REMEMBRANCE) Icons.Default.SelfImprovement else Icons.Outlined.SelfImprovement,
                                contentDescription = appStringResource("tab_remembrance")
                            )
                        },
                        label = { Text(appStringResource("tab_remembrance"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_remembrance")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.HEALTH_TASKS,
                        onClick = { viewModel.setTab(AppTab.HEALTH_TASKS) },
                        colors = navItemColors,
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.HEALTH_TASKS) Icons.Default.FitnessCenter else Icons.Outlined.FitnessCenter,
                                contentDescription = appStringResource("tab_health_tasks")
                            )
                        },
                        label = { Text(appStringResource("tab_health_tasks"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_health_tasks")
                    )

                    NavigationBarItem(
                        selected = currentTab == AppTab.TOOLS,
                        onClick = { viewModel.setTab(AppTab.TOOLS) },
                        colors = navItemColors,
                        icon = {
                            Icon(
                                imageVector = if (currentTab == AppTab.TOOLS) Icons.Default.Calculate else Icons.Outlined.Calculate,
                                contentDescription = appStringResource("tab_tools")
                            )
                        },
                        label = { Text(appStringResource("tab_tools"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("nav_item_tools")
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentTab,
            transitionSpec = {
                fadeIn(animationSpec = androidx.compose.animation.core.tween(140)) togetherWith
                        fadeOut(animationSpec = androidx.compose.animation.core.tween(100))
            },
            label = "tab_screen_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tab ->
            when (tab) {
                AppTab.HOME -> HomeScreen(viewModel = viewModel)
                AppTab.QURAN -> QuranScreen(viewModel = viewModel)
                AppTab.AI_ASSISTANT -> AiAssistantScreen(viewModel = viewModel)
                AppTab.TOOLS -> ToolsScreen(viewModel = viewModel)
                AppTab.REMEMBRANCE -> RemembranceScreen(viewModel = viewModel)
                AppTab.HEALTH_TASKS -> HealthTasksScreen(viewModel = viewModel)
                AppTab.CULTURE -> CultureTriviaScreen(viewModel = viewModel)
                AppTab.PRAYER_QIBLA -> PrayerQiblaScreen(viewModel = viewModel)
                AppTab.CARDS_MAKER -> CardsFavoritesScreen(viewModel = viewModel, initialTab = 0)
                AppTab.FAVORITES -> CardsFavoritesScreen(viewModel = viewModel, initialTab = 1)
                AppTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun rememberFormattedDate(): String {
    return androidx.compose.runtime.remember {
        val formatter = SimpleDateFormat("EEEE، d MMMM", Locale.forLanguageTag("ar"))
        formatter.format(Date())
    }
}
