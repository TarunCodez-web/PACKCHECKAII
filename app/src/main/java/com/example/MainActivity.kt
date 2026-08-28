package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import com.example.data.model.UserRole
import com.example.ui.components.AuthLoginDialog
import com.example.ui.components.NotificationSheet
import com.example.ui.components.OfficialHeaderBanner
import com.example.ui.components.RoleSwitcherDialog
import com.example.ui.screens.*
import com.example.ui.theme.PackCheckTheme
import com.example.ui.viewmodel.PackCheckViewModel

enum class NavigationScreen(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    SCAN("Scan", Icons.Filled.DocumentScanner, Icons.Outlined.DocumentScanner),
    FEED("History", Icons.Filled.History, Icons.Outlined.AccessTime),
    ADMIN_DASHBOARD("Analytics", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    RULES("LMPC Rules", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    CITIZEN_PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person),
    SEIZURE_NOTICE("Legal Notice", Icons.Filled.Gavel, Icons.Outlined.Gavel)
}

class MainActivity : ComponentActivity() {

    private val viewModel: PackCheckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PackCheckApp(viewModel = viewModel)
        }
    }
}

@Composable
fun PackCheckApp(viewModel: PackCheckViewModel) {
    var isDarkTheme by remember { mutableStateOf(false) }

    PackCheckTheme(darkTheme = isDarkTheme) {
        val isAuthenticated by viewModel.isAuthenticated.collectAsState()
        val currentUser by viewModel.currentUser.collectAsState()
        val unreadCount by viewModel.unreadCount.collectAsState()
        val notifications by viewModel.notifications.collectAsState()
        val activeNoticeDoc by viewModel.activeNoticeDoc.collectAsState()

        var currentScreen by remember { mutableStateOf(NavigationScreen.SCAN) }
        var showAuthDialog by remember { mutableStateOf(false) }
        var showNotificationSheet by remember { mutableStateOf(false) }

        // If not authenticated, present the dedicated Sign In / Register UI
        if (!isAuthenticated) {
            AuthScreen(viewModel = viewModel)
            return@PackCheckTheme
        }

        // Automatically adapt default landing screen if role switches
        LaunchedEffect(currentUser.role) {
            if (currentUser.role == UserRole.ENFORCEMENT_ADMIN && currentScreen == NavigationScreen.SCAN) {
                currentScreen = NavigationScreen.ADMIN_DASHBOARD
            } else if (currentUser.role == UserRole.INSPECTOR && currentScreen == NavigationScreen.ADMIN_DASHBOARD) {
                currentScreen = NavigationScreen.SCAN
            }
        }

        // If notice doc is open, display notice screen
        val isViewingNotice = activeNoticeDoc != null || currentScreen == NavigationScreen.SEIZURE_NOTICE

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                if (!isViewingNotice) {
                    OfficialHeaderBanner(
                        user = currentUser,
                        unreadCount = unreadCount,
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                        onRoleSwitchClick = { showAuthDialog = true },
                        onNotificationClick = { showNotificationSheet = true }
                    )
                }
            },
            bottomBar = {
                if (!isViewingNotice) {
                    NavigationBar(
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        when (currentUser.role) {
                            UserRole.INSPECTOR -> {
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.SCAN,
                                    onClick = { currentScreen = NavigationScreen.SCAN },
                                    icon = { Icon(if (currentScreen == NavigationScreen.SCAN) NavigationScreen.SCAN.selectedIcon else NavigationScreen.SCAN.unselectedIcon, null) },
                                    label = { Text("Field Scan") },
                                    modifier = Modifier.testTag("nav_scan")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.FEED,
                                    onClick = { currentScreen = NavigationScreen.FEED },
                                    icon = { Icon(if (currentScreen == NavigationScreen.FEED) NavigationScreen.FEED.selectedIcon else NavigationScreen.FEED.unselectedIcon, null) },
                                    label = { Text("Audits") },
                                    modifier = Modifier.testTag("nav_feed")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.ADMIN_DASHBOARD,
                                    onClick = { currentScreen = NavigationScreen.ADMIN_DASHBOARD },
                                    icon = { Icon(if (currentScreen == NavigationScreen.ADMIN_DASHBOARD) NavigationScreen.ADMIN_DASHBOARD.selectedIcon else NavigationScreen.ADMIN_DASHBOARD.unselectedIcon, null) },
                                    label = { Text("Dashboard") },
                                    modifier = Modifier.testTag("nav_admin")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.RULES,
                                    onClick = { currentScreen = NavigationScreen.RULES },
                                    icon = { Icon(if (currentScreen == NavigationScreen.RULES) NavigationScreen.RULES.selectedIcon else NavigationScreen.RULES.unselectedIcon, null) },
                                    label = { Text("Rules") },
                                    modifier = Modifier.testTag("nav_rules")
                                )
                            }
                            UserRole.ENFORCEMENT_ADMIN -> {
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.ADMIN_DASHBOARD,
                                    onClick = { currentScreen = NavigationScreen.ADMIN_DASHBOARD },
                                    icon = { Icon(if (currentScreen == NavigationScreen.ADMIN_DASHBOARD) NavigationScreen.ADMIN_DASHBOARD.selectedIcon else NavigationScreen.ADMIN_DASHBOARD.unselectedIcon, null) },
                                    label = { Text("Overview") },
                                    modifier = Modifier.testTag("nav_admin")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.FEED,
                                    onClick = { currentScreen = NavigationScreen.FEED },
                                    icon = { Icon(if (currentScreen == NavigationScreen.FEED) NavigationScreen.FEED.selectedIcon else NavigationScreen.FEED.unselectedIcon, null) },
                                    label = { Text("All Audits") },
                                    modifier = Modifier.testTag("nav_feed")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.SCAN,
                                    onClick = { currentScreen = NavigationScreen.SCAN },
                                    icon = { Icon(if (currentScreen == NavigationScreen.SCAN) NavigationScreen.SCAN.selectedIcon else NavigationScreen.SCAN.unselectedIcon, null) },
                                    label = { Text("Field Audit") },
                                    modifier = Modifier.testTag("nav_scan")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.RULES,
                                    onClick = { currentScreen = NavigationScreen.RULES },
                                    icon = { Icon(if (currentScreen == NavigationScreen.RULES) NavigationScreen.RULES.selectedIcon else NavigationScreen.RULES.unselectedIcon, null) },
                                    label = { Text("Compendium") },
                                    modifier = Modifier.testTag("nav_rules")
                                )
                            }
                            UserRole.PUBLIC -> {
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.SCAN,
                                    onClick = { currentScreen = NavigationScreen.SCAN },
                                    icon = { Icon(if (currentScreen == NavigationScreen.SCAN) Icons.Filled.CropFree else Icons.Outlined.CropFree, null) },
                                    label = { Text("Scan") },
                                    modifier = Modifier.testTag("nav_scan")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.FEED,
                                    onClick = { currentScreen = NavigationScreen.FEED },
                                    icon = { Icon(if (currentScreen == NavigationScreen.FEED) Icons.Filled.Schedule else Icons.Outlined.Schedule, null) },
                                    label = { Text("History") },
                                    modifier = Modifier.testTag("nav_feed")
                                )
                                NavigationBarItem(
                                    selected = currentScreen == NavigationScreen.CITIZEN_PROFILE,
                                    onClick = { currentScreen = NavigationScreen.CITIZEN_PROFILE },
                                    icon = { Icon(if (currentScreen == NavigationScreen.CITIZEN_PROFILE) Icons.Filled.Person else Icons.Outlined.Person, null) },
                                    label = { Text("Profile") },
                                    modifier = Modifier.testTag("nav_profile")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (isViewingNotice) {
                    SeizureNoticeScreen(
                        viewModel = viewModel,
                        onBack = {
                            viewModel.closeNoticeDoc()
                            currentScreen = NavigationScreen.FEED
                        }
                    )
                } else {
                    when (currentScreen) {
                        NavigationScreen.SCAN -> {
                            if (currentUser.role == UserRole.PUBLIC) {
                                CitizenConsumerScreen(viewModel = viewModel)
                            } else {
                                InspectorScanScreen(
                                    viewModel = viewModel,
                                    onNavigateToNotice = {
                                        val scan = viewModel.allScans.value.firstOrNull()
                                        if (scan != null) {
                                            viewModel.generateLegalNotice(scan) {}
                                        }
                                    },
                                    onNavigateToFeed = { currentScreen = NavigationScreen.FEED }
                                )
                            }
                        }
                        NavigationScreen.FEED -> {
                            if (currentUser.role == UserRole.PUBLIC) {
                                CitizenHistoryScreen(viewModel = viewModel)
                            } else {
                                InspectionFeedScreen(
                                    viewModel = viewModel,
                                    onViewNotice = { scan ->
                                        viewModel.viewNoticeForScan(scan)
                                    }
                                )
                            }
                        }
                        NavigationScreen.ADMIN_DASHBOARD -> {
                            AdminDashboardScreen(viewModel = viewModel)
                        }
                        NavigationScreen.RULES -> {
                            LegalRulesDirectoryScreen()
                        }
                        NavigationScreen.CITIZEN_PROFILE -> {
                            CitizenProfileScreen(
                                viewModel = viewModel,
                                onSwitchRole = { showAuthDialog = true }
                            )
                        }
                        NavigationScreen.SEIZURE_NOTICE -> {
                            SeizureNoticeScreen(
                                viewModel = viewModel,
                                onBack = {
                                    viewModel.closeNoticeDoc()
                                    currentScreen = NavigationScreen.FEED
                                }
                            )
                        }
                    }
                }
            }
        }

        // Authentication & Demo Account Switcher Dialog
        if (showAuthDialog) {
            AuthLoginDialog(
                viewModel = viewModel,
                onDismiss = { showAuthDialog = false }
            )
        }

        // Notification Bottom Sheet
        if (showNotificationSheet) {
            NotificationSheet(
                notifications = notifications,
                onMarkAllRead = { viewModel.markNotificationsRead() },
                onDismiss = { showNotificationSheet = false }
            )
        }
    }
}
