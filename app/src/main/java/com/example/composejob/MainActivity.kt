package com.example.composejob

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.composejob.firebase.MyFirebaseMessagingService.Companion.TAG
import com.example.composejob.routes.NavigationGraph
import com.example.composejob.ui.theme.ComposeJobTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // Request FCM token and handle notification permissions
        setupFirebaseAndPermissions()

        // Set the content to display the UI with the payment button
        setContent {
            ComposeJobTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavigationGraph(navController = navController)
                }
            }
        }
    }
}

private fun setupFirebaseAndPermissions() {
    // Request FCM token
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (!task.isSuccessful) {
            Log.w(TAG, "Fetching FCM registration token failed", task.exception)
            return@addOnCompleteListener
        }

        val token = task.result
        Log.d(TAG, "FCM Token: $token")

        saveTokenToDatabase(token)
    }

    // Request notification permissions if needed

}

// Save the FCM token to Firestore
private fun saveTokenToDatabase(token: String) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"

    firestore.collection("users").document(currentUserId).update("fcmToken", token)
        .addOnSuccessListener {
            Log.d(TAG, "FCM Token successfully saved for user: $currentUserId")
        }
        .addOnFailureListener { exception ->
            Log.w(TAG, "Error saving FCM Token for user: $currentUserId", exception)
        }
}
