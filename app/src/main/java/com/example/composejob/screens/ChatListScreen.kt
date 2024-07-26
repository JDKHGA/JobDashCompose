package com.example.composejob.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(navController: NavController) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val chatItems = remember { mutableStateListOf<Chat>() }
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(key1 =currentUserId) {
        try {
            val chatsCollection = firestore.collection("chats")
            chatsCollection.whereArrayContains("participants", currentUserId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("ChatListScreen", "Error listening for chats: ${error.message}")
                        return@addSnapshotListener
                    }

                    chatItems.clear()
                    snapshot?.documents?.forEach { document ->
                        val chat = document.toObject(Chat::class.java)
                        if (chat != null) {chat.id = document.id
                            chatItems.add(chat)
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e("ChatListScreen", "Error fetching chats: ${e.message}")
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Chats", color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* TODO: Implement add new chat */ }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add New Chat")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            SearchBar(searchText, { searchText = it })
            LazyColumn(modifier = Modifier.padding(vertical = 8.dp)) {
                items(chatItems.filter{ chat ->
                    chat.otherUser?.firstname?.contains(searchText, ignoreCase = true) ?: false
                }) { chat ->
                    ChatItem(chat, navController)
                }
            }
        }
    }
}

@Composable
fun ChatItem(chat: Chat, navController: NavController) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val otherUserId = if (chat.participants[0] == currentUserId) chat.participants[1] else chat.participants[0]

    FetchOtherUserData(chat, otherUserId)

    ChatItemRow(chat, navController)
}

@Composable
fun FetchOtherUserData(chat: Chat, otherUserId: String) {
    val firestore = FirebaseFirestore.getInstance()
    LaunchedEffect(key1 = otherUserId) {
        try {
            val userDocument = firestore.collection("users").document(otherUserId).get().await()
            val otherUser = userDocument.toObject(User::class.java)
            chat.otherUser = otherUser
        } catch (e: Exception) {
            Log.e("ChatListScreen", "Error fetching user data: ${e.message}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(searchText: String, onSearchTextChanged: (String) -> Unit) {
    TextField(
        value = searchText,
        onValueChange = { onSearchTextChanged(it) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text("Search chats...") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "Search") },
        colors = TextFieldDefaults.textFieldColors(
            containerColor = Color.LightGray,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

@Composable
fun ChatItemRow(chat: Chat, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                navController.navigate("chat/${chat.otherUser?.id}")
            },verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberImagePainter(chat.otherUser?.profilePictureUrl),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = chat.otherUser?.firstname ?: "Unknown",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = chat.lastMessage ?: "No messages yet",
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}