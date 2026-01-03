package com.example.zeno.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.zeno.navigation.Screen
import com.example.zeno.ui.components.PsychologistBottomNavigationBar
import com.example.zeno.ui.screens.ProfileField
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun PsychologistProfileScreen(
    navController: NavController,
    onLogoutClick: () -> Unit = {}
) {
    var username by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf("Loading...") }
    var phone by remember { mutableStateOf("Loading...") }
    var specialization by remember { mutableStateOf("Loading...") }
    var institution by remember { mutableStateOf("Loading...") }
    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            firestore.collection("psychologists").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        username = document.getString("username") ?: "No Name"
                        email = document.getString("email") ?: currentUser.email ?: "No Email"
                        phone = document.getString("phoneNumber") ?: "No Phone"
                        specialization = document.getString("specialization") ?: "-"
                        institution = document.getString("institution") ?: "-"
                    } else {
                        Toast.makeText(context, "Psychologist data not found", Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(context, "Failed to fetch data: ${exception.message}", Toast.LENGTH_SHORT).show()
                    isLoading = false
                }
        } else {
            isLoading = false
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        bottomBar = {
             PsychologistBottomNavigationBar(navController = navController)
        },
        containerColor = Color.White
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF7C3AED))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                // Avatar
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile Picture",
                        tint = Color.White,
                        modifier = Modifier.size(60.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Name & Email
                Text(
                    text = username,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = email,
                    fontSize = 14.sp,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Form Fields
                // Reuse ProfileField from ProfileScreen.kt or duplicate it if not public? 
                // ProfileField is likely in ProfileScreen.kt. If I made it package-private or internal, it might be visible.
                // Assuming it was @Composable fun ProfileField() inside ProfileScreen.kt file, if it is top level, I can import it.
                // If it was private, I need to copy it. I will check.
                // It was "fun ProfileField" (public by default). So I can import it.
                // com.example.zeno.ui.screens.ProfileField
                
                ProfileField(
                    label = "Username",
                    value = username,
                    onValueChange = { username = it },
                    enabled = isEditing
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProfileField(
                    label = "Email",
                    value = email,
                    onValueChange = { },
                    enabled = false
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProfileField(
                    label = "No. Handphone",
                    value = phone,
                    onValueChange = { phone = it },
                    enabled = isEditing
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProfileField(
                    label = "Specialization",
                    value = specialization,
                    onValueChange = { specialization = it },
                    enabled = isEditing
                )
                Spacer(modifier = Modifier.height(16.dp))
                ProfileField(
                    label = "Institution",
                    value = institution,
                    onValueChange = { institution = it },
                    enabled = isEditing
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Buttons
                if (!isEditing) {
                    OutlinedButton(
                        onClick = { isEditing = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(Color.Gray)
                        )
                    ) {
                        Text(
                            text = "Edit",
                            color = Color(0xFF7C3AED),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (currentUser != null) {
                                isLoading = true
                                val updates = mapOf(
                                    "username" to username,
                                    "phoneNumber" to phone,
                                    "specialization" to specialization,
                                    "institution" to institution
                                )
                                firestore.collection("psychologists").document(currentUser.uid).update(updates)
                                    .addOnSuccessListener {
                                        isLoading = false
                                        isEditing = false
                                        Toast.makeText(context, "Profile Updated", Toast.LENGTH_SHORT).show()
                                    }
                                    .addOnFailureListener { e ->
                                        isLoading = false
                                        Toast.makeText(context, "Failed to update: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(
                            text = "Save",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isEditing) {
                    Button(
                        onClick = {
                            auth.signOut()
                            onLogoutClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(
                            text = "Logout",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                     OutlinedButton(
                        onClick = { isEditing = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(Color.Gray)
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
