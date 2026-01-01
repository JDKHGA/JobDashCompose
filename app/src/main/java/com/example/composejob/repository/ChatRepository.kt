package com.example.composejob.repository

import com.example.composejob.models.Chat
import com.example.composejob.models.Message
import com.example.composejob.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUserId: String get() = auth.currentUser?.uid ?: ""

    fun getChats(): Flow<List<Chat>> = callbackFlow {
        val subscription = firestore.collection("chats")
            .whereArrayContains("participants", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val chats = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Chat::class.java)?.apply { id = doc.id }
                } ?: emptyList()
                trySend(chats.sortedByDescending { it.timestamp })
            }
        awaitClose { subscription.remove() }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val subscription = firestore.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                trySend(messages)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun getUser(userId: String): User? {
        return try {
            firestore.collection("users").document(userId).get().await().toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun sendMessage(chatId: String, text: String) {
        val message = Message(
            text = text,
            userId = currentUserId,
            timestamp = System.currentTimeMillis()
        )
        val chatDoc = firestore.collection("chats").document(chatId)
        
        // Use a batch to ensure atomicity
        val batch = firestore.batch()
        val newMessageRef = chatDoc.collection("messages").document()
        batch.set(newMessageRef, message)
        
        val updates = hashMapOf<String, Any>(
            "lastMessage" to text,
            "timestamp" to message.timestamp,
            "lastSenderId" to currentUserId,
            "participants" to chatId.split("-") // Ensure participants are always present
        )
        batch.set(chatDoc, updates, com.google.firebase.firestore.SetOptions.merge())
        batch.commit().await()
    }

    suspend fun createChatIfNotExists(otherUserId: String): String {
        val chatId = if (currentUserId < otherUserId) "$currentUserId-$otherUserId" else "$otherUserId-$currentUserId"
        val chatDoc = firestore.collection("chats").document(chatId)
        val snapshot = chatDoc.get().await()
        if (!snapshot.exists()) {
            val payload = hashMapOf(
                "participants" to listOf(currentUserId, otherUserId),
                "lastMessage" to null,
                "timestamp" to System.currentTimeMillis(),
                "lastSenderId" to null
            )
            chatDoc.set(payload).await()
        }
        return chatId
    }
}
