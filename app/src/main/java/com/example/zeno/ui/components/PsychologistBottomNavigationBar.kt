package com.example.zeno.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.zeno.navigation.Screen

@Composable
fun PsychologistBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray,
        tonalElevation = 8.dp
    ) {
        // HOME
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentRoute == Screen.PsychologistHome.route,
            onClick = {
                if (currentRoute != Screen.PsychologistHome.route) {
                    navController.navigate(Screen.PsychologistHome.route) {
                        popUpTo(Screen.PsychologistHome.route) { inclusive = true }
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF8B5CF6),
                selectedTextColor = Color(0xFF8B5CF6),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        // MESSAGE
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Email, contentDescription = "Message") },
            label = { Text("Message") },
            selected = currentRoute == Screen.PsychologistMessage.route,
            onClick = {
                if (currentRoute != Screen.PsychologistMessage.route) {
                    navController.navigate(Screen.PsychologistMessage.route) {
                        popUpTo(Screen.PsychologistHome.route)
                    }
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF8B5CF6),
                selectedTextColor = Color(0xFF8B5CF6),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        // PROFILE
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = currentRoute == Screen.PsychologistProfile.route,
            onClick = {
                if (currentRoute != Screen.PsychologistProfile.route) {
                    navController.navigate(Screen.PsychologistProfile.route)
                }
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF8B5CF6),
                selectedTextColor = Color(0xFF8B5CF6),
                indicatorColor = Color.Transparent,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}
