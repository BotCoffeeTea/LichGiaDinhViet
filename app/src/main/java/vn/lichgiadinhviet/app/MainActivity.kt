package vn.lichgiadinhviet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import vn.lichgiadinhviet.app.reminder.ReminderScheduler
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.screens.AppearanceScreen
import vn.lichgiadinhviet.app.ui.screens.BackupScreen
import vn.lichgiadinhviet.app.ui.screens.CalendarScreen
import vn.lichgiadinhviet.app.ui.screens.CultureScreen
import vn.lichgiadinhviet.app.ui.screens.DayDetailScreen
import vn.lichgiadinhviet.app.ui.screens.EventEditScreen
import vn.lichgiadinhviet.app.ui.screens.EventsScreen
import vn.lichgiadinhviet.app.ui.screens.FamilyScreen
import vn.lichgiadinhviet.app.ui.screens.FamilyTreeScreen
import vn.lichgiadinhviet.app.ui.screens.MemberDetailScreen
import vn.lichgiadinhviet.app.ui.screens.MemberEditScreen
import vn.lichgiadinhviet.app.ui.screens.MemorialBookScreen
import vn.lichgiadinhviet.app.ui.screens.PrivacyScreen
import vn.lichgiadinhviet.app.ui.screens.SettingsScreen
import vn.lichgiadinhviet.app.ui.theme.LichGiaDinhVietTheme
import vn.lichgiadinhviet.app.widget.Widget2x2
import vn.lichgiadinhviet.app.widget.Widget2x4
import vn.lichgiadinhviet.app.widget.Widget4x4
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var reminderScheduler: ReminderScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = hiltViewModel()
            val settings by viewModel.settings.collectAsState()
            LichGiaDinhVietTheme(mode = settings.themeMode) {
                Surface(Modifier.fillMaxSize()) {
                    LichGiaDinhVietAppRoot(viewModel)
                }
            }
        }
        // Refresh reminders and widgets whenever the app opens. If Android blocks exact alarms,
        // scheduling falls back to inexact alarms and the settings screen explains it.
        lifecycleScope.launch {
            runCatching { reminderScheduler.rescheduleAll() }
            runCatching {
                Widget2x2().updateAll(applicationContext)
                Widget2x4().updateAll(applicationContext)
                Widget4x4().updateAll(applicationContext)
            }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val TABS = listOf(
    Tab("home", "Lịch", Icons.Default.CalendarMonth),
    Tab("events", "Sự kiện", Icons.Default.Event),
    Tab("family", "Nếp Nhà", Icons.Default.FamilyRestroom),
    Tab("appearance", "Giao diện", Icons.Default.Palette),
    Tab("settings", "Cài đặt", Icons.Default.Settings),
)

@Composable
private fun LichGiaDinhVietAppRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in TABS.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") {
                CalendarScreen(
                    onOpenDay = { navController.navigate("day/${it}") },
                    onAddEvent = { navController.navigate("event/new?date=$it") },
                )
            }
            composable("day/{date}", arguments = listOf(navArgument("date") { type = NavType.StringType })) { entry ->
                DayDetailScreen(
                    dateText = entry.arguments?.getString("date") ?: "",
                    onBack = { navController.popBackStack() },
                    onAddEvent = { navController.navigate("event/new?date=$it") },
                )
            }
            composable("events") {
                EventsScreen(
                    onEditEvent = { navController.navigate("event/$it") },
                    onAddEvent = { navController.navigate("event/new") },
                )
            }
            composable(
                "event/{id}?date={date}",
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("date") { type = NavType.StringType; nullable = true; defaultValue = null },
                ),
            ) { entry ->
                EventEditScreen(
                    eventId = entry.arguments?.getString("id"),
                    initialDateText = entry.arguments?.getString("date"),
                    onBack = { navController.popBackStack() },
                )
            }
            composable("family") {
                FamilyScreen(
                    onOpenMember = { navController.navigate("member/$it") },
                    onAddMember = { navController.navigate("member/new") },
                    onOpenMemorial = { navController.navigate("memorial") },
                    onOpenTree = { navController.navigate("tree") },
                )
            }
            composable("member/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val id = entry.arguments?.getString("id") ?: "new"
                if (id == "new") {
                    MemberEditScreen(memberId = null, onBack = { navController.popBackStack() })
                } else {
                    MemberDetailScreen(
                        memberId = id,
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate("member_edit/$it") },
                    )
                }
            }
            composable("member_edit/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                MemberEditScreen(memberId = entry.arguments?.getString("id"), onBack = { navController.popBackStack() })
            }
            composable("memorial") {
                MemorialBookScreen(onBack = { navController.popBackStack() }, onOpenMember = { navController.navigate("member/$it") })
            }
            composable("tree") {
                FamilyTreeScreen(onBack = { navController.popBackStack() }, onOpenMember = { navController.navigate("member/$it") })
            }
            composable("appearance") {
                AppearanceScreen(onOpenCulture = { navController.navigate("culture") })
            }
            composable("culture") {
                CultureScreen(onBack = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenBackup = { navController.navigate("backup") },
                    onOpenPrivacy = { navController.navigate("privacy") },
                    onOpenCulture = { navController.navigate("culture") },
                )
            }
            composable("backup") { BackupScreen(onBack = { navController.popBackStack() }) }
            composable("privacy") { PrivacyScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
