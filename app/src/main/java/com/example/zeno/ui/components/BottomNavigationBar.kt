package com.example.zeno.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.outlined.Edit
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
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = Color.Gray,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") },
            selected = currentRoute == Screen.Home.route,
            onClick = {
                if (currentRoute != Screen.Home.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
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
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Edit, contentDescription = "Journal") },
            label = { Text("Journal") },
            selected = currentRoute == Screen.Journal.route,
            onClick = {
                if (currentRoute != Screen.Journal.route) {
                    navController.navigate(Screen.Journal.route) {
                        popUpTo(Screen.Home.route)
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
        NavigationBarItem(
            icon = { Icon(Icons.Filled.People, contentDescription = "Forum") },
            label = { Text("Forum") },
            selected = currentRoute == Screen.Forum.route,
            onClick = {
                if (currentRoute != Screen.Forum.route) {
                    navController.navigate(Screen.Forum.route) {
                        popUpTo(Screen.Home.route)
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
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Email, contentDescription = "Message") },
            label = { Text("Message") },
            selected = currentRoute == Screen.Message.route,
            onClick = {
                if (currentRoute != Screen.Message.route) {
                    navController.navigate(Screen.Message.route) {
                        popUpTo(Screen.Home.route)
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
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = currentRoute == Screen.Profile.route,
            onClick = {
                if (currentRoute != Screen.Profile.route) {
                    navController.navigate(Screen.Profile.route)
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
