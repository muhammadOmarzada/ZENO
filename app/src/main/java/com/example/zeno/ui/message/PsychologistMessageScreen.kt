package com.example.zeno.ui.message

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.zeno.ui.components.PsychologistBottomNavigationBar

data class ChatRoom(
    val id: String,
    val userId: String,
    val userName: String,
    val lastMessage: String,
    val timestamp: Long
)

@Composable
fun PsychologistMessageScreen(navController: NavController) {
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val currentUserId = auth.currentUser?.uid ?: return

    var chatRooms by remember { mutableStateOf<List<ChatRoom>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(currentUserId) {
        // Query chats where I am the psychologist
        val query = firestore.collection("chats").whereEqualTo("psychologistId", currentUserId)
        val registration = query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                isLoading = false
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val rooms = snapshot.documents.mapNotNull { doc ->
                    val userId = doc.getString("userId") ?: return@mapNotNull null
                    val userName = doc.getString("userName") ?: "User"
                    val lastMessage = doc.getString("lastMessage") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: 0L
                    
                    ChatRoom(
                        id = doc.id,
                        userId = userId,
                        userName = userName,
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
            PsychologistBottomNavigationBar(navController = navController)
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
                 // Loading indicator could be added here
            } else if (chatRooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No messages yet", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(chatRooms) { room ->
                        // Reusing MessageItem style manually or mapping to Message object if compatible.
                        // Since MessageItem expects a Message object, let's create one on the fly or duplicate the UI properly.
                        // I'll create a simple Item UI here to avoid dependency issues with the other package.
                        PsychologistMessageItem(room) {
                            navController.navigate(com.example.zeno.navigation.Screen.PsychologistChatDetail.createRoute(room.userId, room.userName))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PsychologistMessageItem(room: ChatRoom, onClick: () -> Unit) {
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
                .background(Color(0xFFE0E0E0)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = room.userName.firstOrNull()?.toString() ?: "?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.Black
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = room.userName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = room.lastMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                maxLines = 1
            )
        }
        // Simplified time display
        Text(
            text = "Now", // Ideally format timestamp
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}
