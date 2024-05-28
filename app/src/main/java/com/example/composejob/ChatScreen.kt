package com.example.composejob

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable
fun ChatScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "Chat",
                style = MaterialTheme.typography.headlineLarge ,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            ChatMessage(sender = "Alice", message = "Hi there!")
            ChatMessage(sender = "You", message = "Hello, Alice!")
            ChatMessage(sender = "Alice", message = "How are you?")
            // Add more messages or integrate a list for dynamic messages
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = "",
                onValueChange = { /* Handle message input */ },
                label = { Text("Type a message") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { /* Handle send message */ }) {
                Text(text = "Send")
            }
        }
    }
}

@Composable
fun ChatMessage(sender: String, message: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = "$sender:",
            style = MaterialTheme.typography.displaySmall ,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = message)
    }
}
