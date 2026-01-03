package com.example.zeno.mood

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zeno.R
import com.example.zeno.ui.components.BottomNavigationBar

@Composable
fun JournalScreen(
    navController: NavController,
    viewModel: MoodViewModel,
    journalViewModel: JournalViewModel
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Mood Tracker", "My Journal", "5-Min Journal")

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Title
            Text(
                text = "Journal",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(16.dp)
            )

            // Tab Row
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = Color(0xFF8C52FF)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Tab Content
            when (selectedTabIndex) {
                0 -> MoodTrackerTab(navController, viewModel)
                1 -> MyJournalTab(navController, journalViewModel)
                2 -> FiveMinJournalTab(journalViewModel)
            }
        }
    }
}

@Composable
fun MoodTrackerTab(navController: NavController, viewModel: MoodViewModel) {
    val moodList = viewModel.moodList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = { navController.navigate(com.example.zeno.navigation.Screen.LogMood.route) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C52FF))
        ) {
            Text("+ Log New Mood")
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn {
            items(moodList) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .background(Color(0xFFEBD7FF), RoundedCornerShape(12.dp))
                        .padding(15.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.day, fontWeight = FontWeight.Bold)
                        Text(entry.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }

                    Image(
                        painter = painterResource(
                            id = when (entry.mood) {
                                1 -> R.drawable.mood_1
                                2 -> R.drawable.mood_2
                                3 -> R.drawable.mood_3
                                4 -> R.drawable.mood_4
                                5 -> R.drawable.mood_5
                                else -> R.drawable.mood_6
                            }
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MyJournalTab(navController: NavController, journalViewModel: JournalViewModel) {
    val journalEntries = journalViewModel.journalEntries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = { navController.navigate(com.example.zeno.navigation.Screen.AddDiary.route) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C52FF))
        ) {
            Text("+ Add New Entry")
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(journalEntries) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = entry.date,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = entry.content,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FiveMinJournalTab(journalViewModel: JournalViewModel) {
    var grateful by remember { mutableStateOf("") }
    var makeGreat by remember { mutableStateOf("") }
    var affirmation by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "5-Minute Journal",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Question 1
        Text(
            text = "I am grateful for...",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = grateful,
            onValueChange = { grateful = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            placeholder = { Text("Write what you're grateful for today") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Question 2
        Text(
            text = "What would make today great?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = makeGreat,
            onValueChange = { makeGreat = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            placeholder = { Text("List your intentions for today") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Question 3
        Text(
            text = "Daily affirmations:",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = affirmation,
            onValueChange = { affirmation = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            placeholder = { Text("I am...") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (grateful.isNotBlank() || makeGreat.isNotBlank() || affirmation.isNotBlank()) {
                    journalViewModel.saveFiveMinEntry(grateful, makeGreat, affirmation)
                    showSuccess = true
                    // Clear fields
                    grateful = ""
                    makeGreat = ""
                    affirmation = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8C52FF))
        ) {
            Text("Save Journal Entry")
        }

        // Success message
        if (showSuccess) {
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                showSuccess = false
            }
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✓ Journal entry saved!",
                    modifier = Modifier.padding(16.dp),
                    color = Color(0xFF2E7D32)
                )
            }
        }
    }
}

data class JournalEntry(
    val id: String = "",
    val userId: String = "",
    val date: String,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
