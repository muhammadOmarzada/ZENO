package com.example.zeno.message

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
import com.example.zeno.ui.components.BottomNavigationBar

data class ChatMessage(
    val senderId: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    navController: NavController,
    psychologistId: String,
    psychologistName: String
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    
    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser
    val currentUserId = currentUser?.uid ?: return

    // Chat Room ID: predictable ID based on participants
    // To ensure consistency, we can use "userId_psychologistId" since User always initiates in this flow
    val chatRoomId = "${currentUserId}_${psychologistId}"

    // Fetch Messages
    // Fetch Messages
    DisposableEffect(chatRoomId) {
        val messagesRef = firestore.collection("chats")
            .document(chatRoomId)
            .collection("messages")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)

        val registration = messagesRef.addSnapshotListener { snapshot, e ->
            if (e != null) {
                // Handle error
                return@addSnapshotListener
            }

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

    // Fetch User Name
    var currentUserName by remember { mutableStateOf("User") }
    LaunchedEffect(currentUserId) {
        firestore.collection("users").document(currentUserId).get()
            .addOnSuccessListener { 
                currentUserName = it.getString("username") ?: "User" 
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
                                text = psychologistName.firstOrNull()?.toString() ?: "?",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = psychologistName, style = MaterialTheme.typography.titleMedium)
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
                                    senderId = currentUserId,
                                    text = messageText,
                                    timestamp = timestamp
                                )
                                
                                // 1. Add to messages subcollection
                                firestore.collection("chats")
                                    .document(chatRoomId)
                                    .collection("messages")
                                    .add(newMessage)

                                // 2. Update chat metadata (for list usage later)
                                val chatMeta = mapOf(
                                    "participants" to listOf(currentUserId, psychologistId),
                                    "lastMessage" to messageText,
                                    "timestamp" to timestamp,
                                    "userId" to currentUserId,
                                    "psychologistId" to psychologistId,
                                    "userName" to currentUserName,
                                    "psychologistName" to psychologistName
                                )
                                firestore.collection("chats").document(chatRoomId).set(chatMeta)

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
                BottomNavigationBar(navController = navController)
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
                ChatBubble(message, isCurrentUser = message.senderId == currentUserId)
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isCurrentUser: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = if (isCurrentUser) Color(0xFF8C52FF) else Color(0xFFE0E0E0),
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                        bottomEnd = if (isCurrentUser) 0.dp else 16.dp
                    )
                )
                .padding(12.dp)
        ) {
            Text(
                text = message.text,
                color = if (isCurrentUser) Color.White else Color.Black
            )
        }
        // Optional: Convert timestamp to readable time string
        // Text(text = message.timestamp.toString(), ...)
    }
}
