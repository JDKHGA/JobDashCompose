package com.example.composejob.screens

import android.util.Log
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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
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
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Cache for other users keyed by their id for recomposition-friendly reads
    val otherUsers = remember { mutableMapOf<String, User>() }

    LaunchedEffect(key1 = currentUserId) {
        try {
            if (currentUserId.isBlank()) {
                // Not signed in
                isLoading = false
                return@LaunchedEffect
            }
            val chatsCollection = firestore.collection("chats")
            chatsCollection.whereArrayContains("participants", currentUserId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.e("ChatListScreen", "Error listening for chats: ${error.message}")
                        errorMessage = error.message
                        isLoading = false
                        return@addSnapshotListener
                    }

                    val list = snapshot?.documents?.mapNotNull { document ->
                        val chat = document.toObject(Chat::class.java)
                        chat?.apply { id = document.id }
                    } ?: emptyList()

                    // Client-side sort by timestamp/updatedAt desc to avoid Firestore index requirements
                    val sorted = list.sortedByDescending { it.timestamp }

                    chatItems.clear()
                    chatItems.addAll(sorted)
                    isLoading = false

                    // Preload other user info for each chat
                    sorted.forEach { chat ->
                        val otherId = chat.participants.firstOrNull { it != currentUserId }
                        if (otherId != null && !otherUsers.containsKey(otherId)) {
                            firestore.collection("users").document(otherId).get()
                                .addOnSuccessListener { doc ->
                                    doc.toObject(User::class.java)?.let { user ->
                                        otherUsers[otherId] = user
                                        // Trigger recomposition by resetting searchText to same value
                                        searchText = searchText
                                    }
                                }
                        }
                    }
                }
        } catch (e: Exception) {
            Log.e("ChatListScreen", "Error fetching chats: ${e.message}")
            errorMessage = e.message
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Chats",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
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
            when {
                isLoading -> {
                    Text(
                        text = "Loading chats...",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                errorMessage != null -> {
                    Text(
                        text = "Failed to load chats: ${errorMessage}",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                chatItems.isEmpty() -> {
                    Text(
                        text = "No chats yet",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    val filtered = chatItems.filter { chat ->
                        val otherId = chat.participants.firstOrNull { it != currentUserId }
                        val name = otherId?.let { otherUsers[it]?.firstname } ?: ""
                        name.contains(searchText, ignoreCase = true) || searchText.isBlank()
                    }
                    LazyColumn(modifier = Modifier.padding(vertical = 8.dp)) {
                        items(filtered) { chat ->
                            val otherId = chat.participants.firstOrNull { it != currentUserId }
                            val other = otherId?.let { otherUsers[it] }
                            ChatItemRow(chat = chat, otherUser = other, onClick = {
                                otherId?.let { navController.navigate("chat/$it") }
                            })
                        }
                    }
                }
            }
        }
    }
}

// Removed FetchOtherUserData; we resolve other user in parent and pass down

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBar(searchText: String, onSearchTextChanged: (String) -> Unit) {
    OutlinedTextField(
        value = searchText,
        onValueChange = { onSearchTextChanged(it) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Search chats...") },
        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = "Search") },
        singleLine = true,
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun ChatItemRow(chat: Chat, otherUser: User?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(enabled = otherUser?.id != null) { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = otherUser?.profilePictureUrl,
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = otherUser?.firstname ?: "Unknown",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = chat.lastMessage ?: "No messages yet",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}