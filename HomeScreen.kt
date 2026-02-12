package com.onetouchreminder.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.onetouchreminder.app.ui.theme.*

@Composable
fun HomeScreen(navController: NavController) {
    val primaryColor = Color(0xFF6C63FF)
    val accentColor = Color(0xFFFF6B6B)
    val backgroundColor = Color(0xFFF8F9FF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize()
        ) {
            // App Title
            Text(
                text = "One Touch Reminder",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = "Voice Reminders in Your Language",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            // Large Microphone Button
            Button(
                onClick = { navController.navigate("create_reminder") },
                modifier = Modifier
                    .size(160.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "🎤",
                        fontSize = 60.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "TAP TO SPEAK",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(60.dp))

            // Navigation Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NavigationCard(
                    icon = "📋",
                    title = "My Reminders",
                    onClick = { navController.navigate("reminder_list") }
                )

                NavigationCard(
                    icon = "⭐",
                    title = "Premium",
                    onClick = { navController.navigate("subscription") }
                )

                NavigationCard(
                    icon = "⚙️",
                    title = "Settings",
                    onClick = { navController.navigate("settings") }
                )
            }
        }
    }
}

@Composable
fun NavigationCard(
    icon: String,
    title: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .width(100.dp)
            .height(100.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = icon,
                fontSize = 28.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF6C63FF)
            )
        }
    }
}

@Composable
fun rememberScrollState() = rememberScrollState()
