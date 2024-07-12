package com.example.composejob.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

// Data class for a chat message
data class ChatMessage(
    val senderId: String, // The ID of the user who sent the message
    val message: String,
    val timestamp: String,
    val isSent: Boolean = false // True if the message was sent by the current user
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, userId: String) {
    // Sample chat data (replace with actual data from your database)
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var newMessage by remember { mutableStateOf("") }
    val firestore = FirebaseFirestore.getInstance()

    LaunchedEffect(Unit) {
        // Fetch chat messages from Firestore
        firestore.collection("chats") // Replace "chats" with your collection name
            .whereEqualTo("userId", userId) // Filter for messages related to the user
            .orderBy("timestamp") // Order messages by timestamp
            .get()
            .addOnSuccessListener { snapshot ->
                snapshot.documents.forEach { document ->
                    val message = document.toObject(ChatMessage::class.java)
                    if (message != null) {
                        chatMessages.add(message)
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Chat") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Chat History
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                reverseLayout = true
            ) {
                items(chatMessages) { message ->
                    ChatMessageItem(message)
                }
            }

            // Message Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newMessage,
                    onValueChange = { newMessage = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type your message...") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    if (newMessage.isNotBlank()) {
                        // Send the message to the database
                        val newMessageData = ChatMessage(
                            senderId = "YOUR_USER_ID", // Replace with your user ID
                            message = newMessage,
                            timestamp = "CURRENT_TIMESTAMP" // Replace with actual timestamp
                        )
                        firestore.collection("chats")
                            .add(newMessageData)
                            .addOnSuccessListener {
                                // Update the UI with the new message
                                chatMessages.add(newMessageData)
                                newMessage = "" // Clear the input field
                            }
                            .addOnFailureListener {
                                // Handle errors
                            }
                    }
                }) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
fun ChatMessageItem(message: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
    ) {
        if (!message.isSent) {
            // User's message
            Column(
                modifier = Modifier
                    .padding(end = 16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = Color.White,
                    // Replace elevation with tonalElevation
                    tonalElevation = 2.dp, // Set the desired elevation in dp
                    modifier = Modifier.padding(end = 8.dp)
                ){
                    Text(
                        text = message.message,
                        modifier = Modifier.padding(8.dp),
                        color = Color.Black,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.timestamp,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        } else {
            // My message
            Column(
                modifier = Modifier
                    .padding(start = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = Color.White,
                    // Replace elevation with tonalElevation
                    tonalElevation = 2.dp, // Set the desired elevation in dp
                    modifier = Modifier.padding(end = 8.dp)
                ){
                    Text(
                        text = message.message,
                        modifier = Modifier.padding(8.dp),
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.timestamp,
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        }
    }
}