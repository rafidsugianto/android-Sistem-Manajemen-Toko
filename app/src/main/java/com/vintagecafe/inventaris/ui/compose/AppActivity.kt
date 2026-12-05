package com.vintagecafe.inventaris.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import androidx.core.view.WindowCompat
import com.vintagecafe.inventaris.ui.navigation.AppNavigation
import com.vintagecafe.inventaris.ui.theme.MidnightEmeraldTheme

class AppActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            MidnightEmeraldTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
