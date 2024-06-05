package com.example.composejob

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Preview
@Composable
fun ChatScreen() {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf(
        Message("Applicant", "Hi, I'm interested in the job position."),
        Message("Recruiter", "Hello! Thanks for reaching out. Could you please tell me more about your experience?"),
        Message("Applicant", "Sure! I have 3 years of experience in software development."),
        Message("Recruiter", "Great! Do you have experience with Kotlin and Jetpack Compose?"),
    ) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        TopBar()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            items(messages) { message ->
                MessageCard(message)
            }
        }
        Divider()
        MessageInput(
            messageText = messageText,
            onMessageTextChanged = { messageText = it },
            onSend = {
                if (messageText.isNotBlank()) {
                    messages.add(Message("Applicant", messageText))
                    messageText = ""
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(Color(0xFFBAA2D9))
    ) {
        Text(
            text = "Chat with Recruiter",
            style = MaterialTheme.typography.headlineSmall.copy(color = Color.White),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}



@Composable
fun MessageCard(message: Message) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Text(
            text = message.text,
            style = androidx.compose.ui.text.TextStyle(fontSize = 16.sp),
            modifier = Modifier.padding(8.dp)
        )
    }
}

@Composable
fun MessageInput(
    messageText: String,
    onMessageTextChanged: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = messageText,
            onValueChange = onMessageTextChanged,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type your message...") }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(onClick = onSend) {
            Text("Send")
        }
    }
}

data class Message(val sender: String, val text: String)
