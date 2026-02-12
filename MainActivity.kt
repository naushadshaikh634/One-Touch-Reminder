package com.onetouchreminder.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.onetouchreminder.app.ui.screens.*
import com.onetouchreminder.app.ui.theme.OneReminderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OneReminderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    OneReminderApp()
                }
            }
        }
    }
}

@Composable
fun OneReminderApp() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(navController)
        }
        composable("create_reminder") {
            CreateReminderScreen(navController)
        }
        composable("reminder_list") {
            ReminderListScreen(navController)
        }
        composable("settings") {
            SettingsScreen(navController)
        }
        composable("subscription") {
            SubscriptionScreen(navController)
        }
    }
}
