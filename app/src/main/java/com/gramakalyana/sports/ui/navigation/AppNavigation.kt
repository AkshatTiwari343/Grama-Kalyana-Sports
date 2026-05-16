package com.gramakalyana.sports.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gramakalyana.sports.ui.screens.LoginScreen
import com.gramakalyana.sports.ui.screens.MainScreen
import com.gramakalyana.sports.ui.screens.SplashScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onSplashFinished = {
                navController.navigate("main") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    isLoggedIn = true
                    navController.popBackStack()
                },
                onClose = {
                    navController.popBackStack()
                }
            )
        }
        composable("main") {
            MainScreen(
                isLoggedIn = isLoggedIn,
                onLoginClick = { navController.navigate("login") },
                onLogoutClick = { isLoggedIn = false }
            )
        }
    }
}
