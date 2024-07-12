package com.example.composejob.screens

import android.util.Log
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.RemoveFromQueue
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberImagePainter
import com.example.composejob.models.ServiceOffer
import com.example.composejob.ui.theme.DarkSlateBlue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Composable
fun ServiceOfferDetails(navController: NavController, serviceOfferId: String) {
    val firestore = FirebaseFirestore.getInstance()
    val scope = rememberCoroutineScope()
    var serviceOffer by remember { mutableStateOf<ServiceOffer?>(null) }

    // Fetch service offer from Firestore
    LaunchedEffect(key1 = serviceOfferId) {
        try {
            val docRef = firestore.collection("serviceOffers").document(serviceOfferId)
            val snapshot = docRef.get().await()
            serviceOffer = snapshot.toObject(ServiceOffer::class.java)
        } catch (e: Exception) {
            // Handle errors or logging
            Log.e("ServiceOfferDetails", "Error fetching service offer: ${e.message}")
        }
    }

    serviceOffer?.let { offer ->
        // Display details for ServiceOffer
        Column(modifier = Modifier.padding(10.dp)) {
            // Header
            DetailsHeader(navController, " View Gig")

            LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                item {
                    Column {
                        Text(
                            text = offer.title,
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
                            text = offer.category,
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
                            text = offer.description,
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
                                text = offer.amount,
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Completion time: ${offer.completionTime}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider()
                        if (offer.images.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .padding(vertical = 8.dp)
                            ) {
                                // Use rememberImagePainter from Coil for image loading
                                val painter = rememberImagePainter(offer.images.first())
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            ElevatedButton(
                                onClick = {
                                    navController.navigate("chat_screen/${offer.userId}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(45.dp)
                            ) {
                                Text("Chat")
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            ElevatedButton(
                                onClick = { /* Handle Request button click */ },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(45.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RemoveFromQueue,
                                    contentDescription = "Request"
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Request Service")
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
        // Loading indicator or error message if serviceOffer is null
        Text("Loading Service Offer...")
    }
}


@Composable
fun DetailsHeader(navController: NavController, title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = DarkSlateBlue
            )
        }

        Text(
            text = title,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = DarkSlateBlue,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}