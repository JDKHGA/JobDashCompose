package com.example.composejob

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.example.composejob.paystack.PaystackHandler
import com.example.composejob.routes.NavigationGraph
import com.example.composejob.ui.theme.ComposeJobTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    private lateinit var paystackHandler: PaystackHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        paystackHandler = PaystackHandler(this)

        // Request FCM token
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            Log.d(TAG, "FCM Token: $token")

            // Store the token in your database, associate it with the user's profile
            // (You'll need to implement this logic based on your database structure)
            saveTokenToDatabase(token)
        }

        // Request notification permissions if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_CODE_POST_NOTIFICATIONS)
            }
        }

        setContent {
            ComposeJobTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }

    private fun startPayment() {
        paystackHandler.makePayment("br6cgmvflhn3qtd") // Replace with your actual access code
    }

    // Handle the result of the permission request
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                Log.d(TAG, "Notification permission granted")
            } else {
                Log.w(TAG, "Notification permission denied")
            }
        }
    }

    // Function to save the token to your Firestore database
    private fun saveTokenToDatabase(token: String) {
        // 1. Get a reference to the Firestore database
        val firestore = FirebaseFirestore.getInstance()

        // 2. Get the currently signed-in user's ID (if applicable)
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "unknown"

        // 3. Update the user's document with the token
        firestore.collection("users").document(currentUserId).update("fcmToken", token)
            .addOnSuccessListener {
                Log.d(TAG, "FCM Token successfully saved for user: $currentUserId")
            }
            .addOnFailureListener { exception ->
                Log.w(TAG, "Error saving FCM Token for user: $currentUserId", exception)
            }
    }

    companion object {
        const val TAG = "MainActivity"
        const val REQUEST_CODE_POST_NOTIFICATIONS = 1
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavigationGraph(navController = navController)
}

