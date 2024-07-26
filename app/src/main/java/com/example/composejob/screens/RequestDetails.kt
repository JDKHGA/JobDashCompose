package com.example.composejob.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.RemoveFromQueue
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import com.example.composejob.firebase.sendRequestR
import com.example.composejob.models.ServiceRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun ServiceRequestDetails(navController: NavController, serviceRequestId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    var serviceRequest by remember { mutableStateOf<ServiceRequest?>(null) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val context = LocalContext.current // Use LocalContext to get the context

    // Fetch service request from Firestore
    LaunchedEffect(key1 = serviceRequestId) {
        try {
            val docRef = firestore.collection("serviceRequests").document(serviceRequestId)
            val snapshot = docRef.get().await()
            serviceRequest = snapshot.toObject(ServiceRequest::class.java)
        } catch (e: Exception) {
            // Handle errors or logging
            Log.e("ServiceRequestDetails", "Error fetching service request: ${e.message}")
        }
    }

    serviceRequest?.let { request ->
        // Display details for ServiceRequest
        Column(modifier = Modifier.padding(10.dp)) {
            // Header
            DetailsHeader(navController, "View Gig")

            LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                item {
                    Column {
                        Text(
                            text = request.title,
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = request.category,
                            style = TextStyle(
                                fontWeight = FontWeight.Light,
                                fontSize = 15.sp
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = request.description,
                            style = TextStyle(
                                fontWeight = FontWeight.Light,
                                fontSize = 15.sp,
                                lineHeight = 25.sp
                            ),
                            modifier = Modifier.padding(16.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = request.amount,
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Completion time: ${request.completionTime}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        if (request.images.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                // Use rememberImagePainter from Coil for image loading
                                val painter = rememberImagePainter(request.images.first())
                                Image(
                                    painter = painter,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else {
                            Text("No images available", Modifier.padding(horizontal = 16.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        // Chat Button
                        ElevatedButton(
                            onClick = {
                                navController.navigate("chat_screen/${request.userId}")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Message,
                                contentDescription = "Chat"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chat")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        // Offer Service Button
                        ElevatedButton(
                            onClick = {
                                scope.launch {
                                    try {
                                        sendRequestR(
                                            serviceRequestId = serviceRequestId,
                                            requesterId = currentUserId,
                                            message = "Someone requested your job."
                                        )
                                        Toast.makeText(
                                            context,
                                            "Request sent successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        navController.navigate("request_screen")
                                    } catch (e: Exception) {
                                        Log.e("ServiceOfferDetails", "Error sending request: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(45.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RemoveFromQueue,
                                contentDescription = "Request"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Offer Service")
                        }

                    }
                }
            }
        }
    } ?: Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Loading indicator or error message if serviceRequest is null
        Text("Loading Service Request...")
    }
}
