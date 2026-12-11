package com.sovr.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sovr.app.ui.screens.AlarmScreen
import com.sovr.app.ui.screens.DisciplineScreen
import com.sovr.app.ui.screens.ExerciseScreen
import com.sovr.app.ui.screens.HabitsScreen
import com.sovr.app.ui.screens.HomeScreen
import com.sovr.app.ui.screens.SettingsScreen
import com.sovr.app.ui.screens.SleepScreen
import com.sovr.app.ui.screens.StatisticsScreen
import com.sovr.app.ui.screens.WaterScreen

enum class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home(route = "home", label = "Home", icon = Icons.Filled.Home),
    Discipline(route = "discipline", label = "Discipline", icon = Icons.Filled.CheckCircle),
    Statistics(route = "statistics", label = "Statistics", icon = Icons.Filled.DateRange),
    Settings(route = "settings", label = "Settings", icon = Icons.Filled.Settings)
}

@Composable
fun SovrApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val showBottomBar = currentDestination?.route in setOf(
        TopDestination.Home.route,
        TopDestination.Discipline.route,
        TopDestination.Statistics.route,
        TopDestination.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination?.route == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopDestination.Home.route) {
                HomeScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(TopDestination.Discipline.route) {
                DisciplineScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(TopDestination.Statistics.route) { StatisticsScreen() }
            composable(TopDestination.Settings.route) { SettingsScreen() }

            composable(Routes.HABITS) {
                HabitsScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.WATER) {
                WaterScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.EXERCISE) {
                ExerciseScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.ALARM) {
                AlarmScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.SLEEP) {
                SleepScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
