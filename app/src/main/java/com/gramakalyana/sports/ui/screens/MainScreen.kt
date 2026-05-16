package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gramakalyana.sports.ui.screens.tabs.*

sealed class BottomNavItem(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : BottomNavItem("home", "Home", Icons.Filled.Person) // Using Person as a placeholder icon since we don't have Home icon imported easily without changing imports
    object Setup : BottomNavItem("setup", "Setup", Icons.Filled.DateRange)
    object Scorer : BottomNavItem("scorer", "Scorer", Icons.Filled.PlayArrow)
    object Live : BottomNavItem("live", "Live", Icons.Filled.List)
    object Stats : BottomNavItem("stats", "Stats", Icons.Filled.Person)
}

@Composable
fun MainScreen(isLoggedIn: Boolean, onLoginClick: () -> Unit, onLogoutClick: () -> Unit) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Setup,
        BottomNavItem.Scorer,
        BottomNavItem.Live,
        BottomNavItem.Stats
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Home.route) { HomeDashboardScreen(isLoggedIn, onLoginClick, onLogoutClick) }
            composable(BottomNavItem.Setup.route) { TournamentSetupScreen(isLoggedIn = isLoggedIn, onLoginClick = onLoginClick) }
            composable(BottomNavItem.Scorer.route) { LiveScorerScreen(isLoggedIn = isLoggedIn, onLoginClick = onLoginClick) }
            composable(BottomNavItem.Live.route) { PublicViewScreen() }
            composable(BottomNavItem.Stats.route) { PlayerStatsScreen() }
        }
    }
}
