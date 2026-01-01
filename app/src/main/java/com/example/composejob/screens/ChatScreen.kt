package com.example.composejob.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data class for Message
data class Message(
    val text: String = "",
    val userId: String = "",
    val timestamp: Long = 0L,
)

data class Chat(
    var id: String = "",
    val participants: List<String> = listOf(),
    val lastMessage: String? = null,
    val timestamp: Long = 0L,
    var otherUser: User? = null,
    val profileImageUrl: String? = null,
)

// Data class for User (added firstname)
data class User(
    val id: String = "",
    val firstname: String? = null, // Added firstname property
    val profilePictureUrl: String? = null,
    val lastname: String? = null, // Added firstname property
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(navController: NavController, otherUserId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val chatId = if (currentUserId < otherUserId) "$currentUserId-$otherUserId" else "$otherUserId-$currentUserId"
    var messages by remember { mutableStateOf<List<Message>>(emptyList()) }
    var newMessageText by remember { mutableStateOf(TextFieldValue("")) }
    var scrollToBottom by remember { mutableStateOf(false) }
    var otherUser by remember { mutableStateOf<User?>(null) }

    // Fetch other user details from Firestore
    LaunchedEffect(key1 = otherUserId) {
        try {
            val docRef = firestore.collection("users").document(otherUserId)
            val snapshot = docRef.get().await()
            otherUser = snapshot.toObject(User::class.java)
        } catch (e: Exception) {
            Log.e("ChatScreen", "Error fetching user details: ${e.message}")
        }
    }

    // Subscribe to topic for chat notifications
    LaunchedEffect(key1 = chatId) {
        FirebaseMessaging.getInstance().subscribeToTopic(chatId)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("ChatScreen", "Subscribed to topic $chatId")
                } else {
                    Log.w("ChatScreen", "Failed to subscribe to topic $chatId", task.exception)
                }
            }
    }

    // Listen for changes in messages collection
    LaunchedEffect(key1 = chatId) {
        val chatDoc = firestore.collection("chats").document(chatId)
        val messagesCollection = chatDoc.collection("messages")

        messagesCollection.orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ChatScreen", "Error listening for messages: ${error.message}")
                    return@addSnapshotListener
                }

                messages = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(Message::class.java)
                } ?: emptyList()

                // Scroll to bottom if new messages are received
                scrollToBottom = true
            }

        // Ensure the chat document exists with required fields, creating it if needed
        chatDoc.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                val payload = hashMapOf(
                    "participants" to listOf(currentUserId, otherUserId),
                    "lastMessage" to null,
                    "timestamp" to System.currentTimeMillis(),
                    "lastSenderId" to null
                )
                chatDoc.set(payload)
                    .addOnSuccessListener {
                        Log.d("ChatScreen", "Chat document created successfully for chatId: $chatId")
                    }
                    .addOnFailureListener { e ->
                        Log.e("ChatScreen", "Error creating chat document for chatId $chatId: ${e.message}")
                    }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = otherUser?.firstname ?: "Chat") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            // Use a Surface for the bottom bar instead of BottomAppBar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp) // Apply the shape here
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newMessageText,
                        onValueChange = { newMessageText = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        placeholder = { Text("Type a message") },
                        shape = RoundedCornerShape(20.dp),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    IconButton(onClick = {
                        if (newMessageText.text.isNotBlank()) {
                            sendMessage(chatId, newMessageText.text)
                            newMessageText = TextFieldValue("")
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Bottom
        ) {
            // Message list
            LazyColumn(
                modifier = Modifier.weight(1f),
                reverseLayout = false, // Newest messages at the bottom
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(messages) { message ->
                    MessageItem(message = message, isCurrentUser = message.userId == currentUserId)
                }
            }

            // Add some spacing between the message list and the input field
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Scroll to bottom if new messages are received
    LaunchedEffect(key1 = scrollToBottom) {
        if (scrollToBottom) {
            scrollToBottom = false
        }
    }
}

@Composable
fun MessageItem(message: Message, isCurrentUser: Boolean) {
    val dateFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val timestamp = dateFormat.format(Date(message.timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isCurrentUser) Arrangement.End else Arrangement.Start
    ) {
        if (isCurrentUser) {
            Spacer(modifier = Modifier.width(80.dp)) // Adjust spacing for the current user's messages
        }
        Column(
            modifier = Modifier.padding(horizontal = if (isCurrentUser) 16.dp else 0.dp) // Adjust spacing for the current user's messages
        ) {
            Card(
                modifier = Modifier,
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier
                        .padding(12.dp)
                        .wrapContentSize(Alignment.Center),
                    style = TextStyle(
                        color = if (isCurrentUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    )
                )
            }
            Text(
                text = timestamp,
                style = TextStyle(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontSize = 12.sp
                ),
                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
            )
        }
        if (!isCurrentUser) {
            Spacer(modifier = Modifier.width(80.dp)) // Adjust spacing for the other user's messages
        }
    }
}

// Function to send a message to Firestore
fun sendMessage(chatId: String, messageText: String) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""

    val message = Message(
        text = messageText,
        userId = currentUserId,
        timestamp = System.currentTimeMillis()
    )

    val chatDoc = firestore.collection("chats").document(chatId)
    chatDoc.collection("messages")
        .add(message)
        .addOnSuccessListener {
            Log.d("ChatScreen", "Message sent successfully: $message")
            // Update parent chat summary so it appears/sorts in list
            val updates = hashMapOf<String, Any>(
                "lastMessage" to messageText,
                "timestamp" to message.timestamp,
                "lastSenderId" to currentUserId
            )
            chatDoc.set(updates, com.google.firebase.firestore.SetOptions.merge())
            sendNotification(chatId, messageText)
            Log.d("ChatScreen", "Notification sent for chatId: $chatId")
        }
        .addOnFailureListener {
            Log.e("ChatScreen", "Error sending message: ${it.message}")
        }
}



private fun sendNotification(chatId: String, messageText: String) {
    val notificationData = mapOf(
        "title" to "New Message",
        "body" to messageText
    )

    val message = RemoteMessage.Builder("/topics/$chatId")
        .setData(notificationData)
        .build()

    FirebaseMessaging.getInstance().send(message)
}

