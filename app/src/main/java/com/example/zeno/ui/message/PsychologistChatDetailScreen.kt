package com.example.zeno.ui.message

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.zeno.message.ChatBubble // Importing from existing
import com.example.zeno.message.ChatMessage // Importing from existing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PsychologistChatDetailScreen(
    navController: NavController,
    userId: String,
    userName: String
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val currentPsychologistId = auth.currentUser?.uid ?: return

    // Chat Room ID: userId_psychologistId
    // Note: This must match the format created by the User side!
    val chatRoomId = "${userId}_${currentPsychologistId}"

    // Fetch Messages
    // Fetch Messages
    DisposableEffect(chatRoomId) {
        val messagesRef = firestore.collection("chats")
            .document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)

        val registration = messagesRef.addSnapshotListener { snapshot, e ->
            if (e != null) return@addSnapshotListener
            if (snapshot != null) {
                messages.clear()
                for (document in snapshot.documents) {
                    val message = document.toObject(ChatMessage::class.java)
                    if (message != null) {
                        messages.add(message)
                    }
                }
            }
        }
        
        onDispose {
            registration.remove()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userName.firstOrNull()?.toString() ?: "?",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = userName, style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                // Message Input Area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...") },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF8C52FF),
                            unfocusedBorderColor = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                val timestamp = System.currentTimeMillis()
                                val newMessage = ChatMessage(
                                    senderId = currentPsychologistId,
                                    text = messageText,
                                    timestamp = timestamp
                                )
                                
                                // 1. Add to messages subcollection
                                firestore.collection("chats")
                                    .document(chatRoomId)
                                    .collection("messages")
                                    .add(newMessage)

                                // 2. Update chat metadata
                                // We might not need to update names if they are already set by User, but updating lastMessage is crucial.
                                val updates = mapOf(
                                    "lastMessage" to messageText,
                                    "timestamp" to timestamp
                                )
                                firestore.collection("chats").document(chatRoomId).update(updates)

                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color(0xFF8C52FF), CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
                
                // Bottom Navigation Bar
                PsychologistBottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                val isCurrentUser = message.senderId == currentPsychologistId
                ChatBubble(message, isCurrentUser = isCurrentUser)
            }
        }
    }
}
