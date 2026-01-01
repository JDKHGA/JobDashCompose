package com.example.composejob.models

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
    val lastSenderId: String? = null
)

data class User(
    val id: String = "",
    val firstname: String? = null,
    val lastname: String? = null,
    val profilePictureUrl: String? = null,
    val fcmToken: String? = null
)
