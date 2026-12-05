package com.vintagecafe.inventaris.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vintagecafe.inventaris.data.SessionManager
import com.vintagecafe.inventaris.ui.compose.MainScreen
import com.vintagecafe.inventaris.ui.compose.auth.LoginScreen
import com.vintagecafe.inventaris.ui.compose.auth.SplashScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashComplete = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { role ->
                    navController.navigate("main/$role") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable("main/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "owner"
            val context = LocalContext.current
            MainScreen(
                role = role,
                onLogout = {
                    val session = SessionManager(context)
                    session.clear()
                    navController.navigate(Screen.Login.route) {
                        popUpTo("main/$role") { inclusive = true }
                    }
                }
            )
        }
    }
}
