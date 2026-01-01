package com.example.composejob.screens

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.models.RequestO
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestScreen(navController: NavController) {
    val firestore = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    var requests by remember { mutableStateOf<List<RequestO>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var userNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val scope = rememberCoroutineScope()
    val swipeRefreshState = rememberSwipeRefreshState(isRefreshing = false)

    // Fetch requests and user names
    suspend fun fetchRequests() {
        try {
            // Fetch requests where the current user is the job poster
            val requestsSnapshot = firestore.collection("requestsO")
                .whereEqualTo("jobPosterId", currentUserId)
                .get().await()
            val requestsList = requestsSnapshot.documents.mapNotNull { it.toObject(RequestO::class.java) }
            requests = requestsList

            // Fetch user names
            val userIds = requestsList.map { it.requesterId }.distinct()
            val userNamesMap = mutableMapOf<String, String>()
            for (userId in userIds) {
                val userSnapshot = firestore.collection("users").document(userId).get().await()
                val firstName = userSnapshot.getString("firstname") ?: "Unknown"
                userNamesMap[userId] = firstName
            }
            userNames = userNamesMap
        } catch (e: Exception) {
            Log.e("RequestScreen", "Error fetching requests or user names: ${e.message}")
        } finally {
            loading = false
        }
    }

    LaunchedEffect(key1 = Unit) {
        swipeRefreshState.isRefreshing = true
        fetchRequests()
        swipeRefreshState.isRefreshing = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Requests",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        content = { innerPadding ->
            SwipeRefresh(
                state = swipeRefreshState,
                onRefresh = {
                    scope.launch {
                        swipeRefreshState.isRefreshing = true
                        fetchRequests()
                        swipeRefreshState.isRefreshing = false
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        if (requests.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    "No requests available.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp)
                            ) {
                                items(requests) { request ->
                                    RequestItem(
                                        request = request,
                                        requesterFirstName = userNames[request.requesterId] ?: "Unknown",
                                        onAccept = {
                                            scope.launch {
                                                updateRequestStatus(
                                                    serviceOfferId = request.serviceOfferId, // Correctly using serviceOfferId
                                                    requesterId = request.requesterId,
                                                    status = "Accepted",
                                                    firestore = firestore
                                                )
                                            }
                                        },
                                        onReject = {
                                            scope.launch {
                                                updateRequestStatus(
                                                    serviceOfferId = request.serviceOfferId, // Correctly using serviceOfferId
                                                    requesterId = request.requesterId,
                                                    status = "Rejected",
                                                    firestore = firestore
                                                )
                                            }
                                        }
                                    )
                                    Divider(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun RequestItem(
    request: RequestO,
    requesterFirstName: String,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = "Requester: $requesterFirstName",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Message: ${request.message}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Timestamp: ${request.timestamp}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Accept")
                }
                Button(
                    onClick = onReject,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Reject")
                }
            }
        }
    }
}



fun updateRequestStatus(serviceOfferId: String, requesterId: String, status: String, firestore: FirebaseFirestore) {
    firestore.collection("requestsO").document(requesterId) // Use requesterId as document ID
        .update("status", status)
        .addOnSuccessListener {
            Log.d("RequestItem", "Request status updated successfully: $status")
            sendNotificationToJobPoster(requesterId, status)
        }
        .addOnFailureListener {
            Log.e("RequestItem", "Error updating request status: ${it.message}")
        }
}

private fun sendNotificationToJobPoster(jobPosterId: String, status: String) {
    val message = RemoteMessage.Builder("/topics/$jobPosterId")
        .setData(
            mapOf(
                "title" to "Request Update",
                "body" to "Your job request was $status"
            )
        )
        .build()

    FirebaseMessaging.getInstance().send(message)
}
