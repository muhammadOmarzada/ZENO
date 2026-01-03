package com.example.zeno.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.zeno.R
import com.example.zeno.ui.components.PsychologistBottomNavigationBar

@Composable
fun PsychologistHomeScreen(
    navController: NavController,
    onMessageClick: () -> Unit,
    onProfileClick: () -> Unit,
    onArticleClick: () -> Unit,
    onArticleItemClick: (Int) -> Unit
) {
    Scaffold(
        bottomBar = {
            PsychologistBottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER IMAGE
            item {
                Image(
                    painter = painterResource(id = R.drawable.header_ilustrasi),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }

            // WELCOME TEXT
            item {
                 Text(
                    text = "Welcome, Psychologist",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // MENU SECTION
            item {
                PsychologistMenuSection(
                    onMessageClick = onMessageClick,
                    onProfileClick = onProfileClick,
                    onArticleClick = onArticleClick
                )
            }

            // ARTICLE TITLE
            item {
                Text(
                    text = "Article",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // ARTICLE LIST
            items(com.example.zeno.article.articlesList) { article ->
                com.example.zeno.ui.components.PsychologistArticlePreviewItem(article) {
                    onArticleItemClick(article.id)
                }
            }
        }
    }
}

@Composable
fun PsychologistMenuSection(
    onMessageClick: () -> Unit,
    onArticleClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MenuItem(Icons.Outlined.Email, "Message", onClick = onMessageClick)
        MenuItem(Icons.AutoMirrored.Filled.Article, "Article", onClick = onArticleClick)
        // Profile is also in bottom bar, but user asked for Menu items "Article, Message, Profil" in prompt?
        // Prompt: "home khusus psikolog ini sama seperti home user tetapi hanya berisi fitur artikel, message, dan profil."
        // And "pada bottom navbar psikolog, hanya terdapat home, message, dan profile."
        // I will add Profile to menu grid as well to match "fitur ... profil".
        MenuItem(Icons.Outlined.Person, "Profile", onClick = onProfileClick)
    }
}


