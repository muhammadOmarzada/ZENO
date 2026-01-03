package com.example.zeno.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.zeno.ui.components.BottomNavigationBar

// Data class to represent a chat from User perspective
data class UserChatRoom(
    val id: String,
    val psychologistId: String,
    val psychologistName: String,
    val lastMessage: String,
    val timestamp: Long
)

@Composable
fun MessageScreen(navController: NavController) {
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val currentUserId = auth.currentUser?.uid ?: return

    var chatRooms by remember { mutableStateOf<List<UserChatRoom>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(currentUserId) {
        // Query chats where I am the User
        val query = firestore.collection("chats").whereEqualTo("userId", currentUserId)
        val registration = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                isLoading = false
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val rooms = snapshot.documents.mapNotNull { doc ->
                    val psychologistId = doc.getString("psychologistId") ?: return@mapNotNull null
                    val psychologistName = doc.getString("psychologistName") ?: "Psychologist"
                    val lastMessage = doc.getString("lastMessage") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    
                    UserChatRoom(
                        id = doc.id,
                        psychologistId = psychologistId,
                        psychologistName = psychologistName,
                        lastMessage = lastMessage,
                        timestamp = timestamp
                    )
                }
                chatRooms = rooms.sortedByDescending { it.timestamp }
                isLoading = false
            }
        }
        
        onDispose {
            registration.remove()
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (isLoading) {
                 // Loading...
            } else if (chatRooms.isEmpty()) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No messages yet", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(chatRooms) { room ->
                        MessageItem(room) {
                            navController.navigate(com.example.zeno.navigation.Screen.ChatDetail.createRoute(room.psychologistId, room.psychologistName))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessageItem(room: UserChatRoom, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = room.psychologistName.firstOrNull()?.toString() ?: "?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.psychologistName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = room.lastMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 1
            )
        }
        Text(
            text = "Now", // Ideally format timestamp
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}


