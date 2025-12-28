package com.reflectai.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.reflectai.presentation.journal.JournalScreen
import com.reflectai.presentation.journal.JournalViewModel
import com.reflectai.presentation.settings.SettingsScreen
import com.reflectai.presentation.settings.SettingsViewModel
import com.reflectai.presentation.timeline.TimelineScreen
import com.reflectai.presentation.timeline.TimelineViewModel

/**
 * Main app navigation with bottom bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    journalViewModel: JournalViewModel,
    timelineViewModel: TimelineViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Create, contentDescription = "Journal") },
                    label = { Text("Journal") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Journal.route } == true,
                    onClick = {
                        navController.navigate(Screen.Journal.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Timeline") },
                    label = { Text("Timeline") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Timeline.route } == true,
                    onClick = {
                        navController.navigate(Screen.Timeline.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = currentDestination?.hierarchy?.any { it.route == Screen.Settings.route } == true,
                    onClick = {
                        navController.navigate(Screen.Settings.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Journal.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Journal.route) {
                JournalScreen(viewModel = journalViewModel)
            }
            
            composable(Screen.Timeline.route) {
                TimelineScreen(viewModel = timelineViewModel)
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
