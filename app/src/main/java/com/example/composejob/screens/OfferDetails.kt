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
import androidx.compose.material3.MaterialTheme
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
import coil.compose.AsyncImage
import com.example.composejob.firebase.sendRequestO
import com.example.composejob.models.ServiceOffer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun ServiceOfferDetails(navController: NavController, serviceOfferId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    var serviceOffer by remember { mutableStateOf<ServiceOffer?>(null) }
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    val context = LocalContext.current

    // Fetch service offer from Firestore
    LaunchedEffect(key1 = serviceOfferId) {
        try {
            val docRef = firestore.collection("serviceOffers").document(serviceOfferId)
            val snapshot = docRef.get().await()
            serviceOffer = snapshot.toObject(ServiceOffer::class.java)
        } catch (e: Exception) {
            Log.e("ServiceOfferDetails", "Error fetching service offer: ${e.message}")
        }
    }

    serviceOffer?.let { offer ->
        Column(modifier = Modifier.padding(10.dp)) {
            DetailsHeader(navController, "View Gig")

            LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                item {
                    Column {
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = offer.category,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = offer.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = offer.amount,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Completion time: ${offer.completionTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (offer.images.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                AsyncImage(
                                    model = offer.images.first(),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        } else {
                            Text(
                                "No images available",
                                Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            if (currentUserId != offer.userId) {
                                ElevatedButton(
                                    onClick = { navController.navigate("chat_screen/${offer.userId}") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(45.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.elevatedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Message,
                                        contentDescription = "Chat"
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Chat")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                ElevatedButton(
                                    onClick = {
                                        scope.launch {
                                            try {
                                                offer.userId?.let {
                                                    sendRequestO(
                                                        serviceOfferId = serviceOfferId,
                                                        requesterId = currentUserId,
                                                        jobPosterId = it, // Pass the jobPosterId
                                                        message = "Someone requested your job."
                                                    )
                                                }
                                                Toast.makeText(
                                                    context,
                                                    "Request sent successfully",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } catch (e: Exception) {
                                                Log.e("ServiceOfferDetails", "Error sending request: ${e.message}")
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(45.dp),
                                    colors = androidx.compose.material3.ButtonDefaults.elevatedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RemoveFromQueue,
                                        contentDescription = "Request"
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "Request Service")
                                }

                            } else {
                                Spacer(modifier = Modifier.height(45.dp))
                                Text(
                                    text = "You cannot chat with or request your own service.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    } ?: Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "Loading Service Offer...",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


