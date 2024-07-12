package com.example.composejob.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.composejob.models.ServiceOffer
import com.example.composejob.models.ServiceRequest
import com.example.composejob.ui.theme.Mako
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Composable
fun HomeScreen(navController: NavController) {
    // Reference to Firestore instance
    val db = FirebaseFirestore.getInstance()

    // MutableState for holding service data
    var serviceOffers by remember { mutableStateOf<List<ServiceOffer>>(emptyList()) }
    var serviceRequests by remember { mutableStateOf<List<ServiceRequest>>(emptyList()) }

    // Context for accessing LocalContext.current
    val context = LocalContext.current

    // Fetch service offers from Firestore
    LaunchedEffect(Unit) {
        try {
            val serviceOffersSnapshot = db.collection("serviceOffers").get().await()
            serviceOffers = serviceOffersSnapshot.toObjects(ServiceOffer::class.java)
        } catch (e: Exception) {
            // Handle errors or logging
            Log.e("HomeScreen", "Error fetching service offers: ${e.message}")
        }
    }

    // Fetch service requests from Firestore
    LaunchedEffect(Unit) {
        try {
            val serviceRequestsSnapshot = db.collection("serviceRequests").get().await()
            serviceRequests = serviceRequestsSnapshot.toObjects(ServiceRequest::class.java)
        } catch (e: Exception) {
            // Handle errors or logging
            Log.e("HomeScreen", "Error fetching service requests: ${e.message}")
        }
    }

    // Combine service offers and requests for rendering
    val combinedList = serviceOffers + serviceRequests

    LazyVerticalGrid(
        columns = GridCells.Fixed(2), // Two cards per row
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .padding(top = 8.dp)
    ) {
        items(combinedList) { item ->
            when (item) {
                is ServiceOffer -> {
                    ServiceCard(navController, item)
                }
                is ServiceRequest -> {
                    ServiceCard(navController, item)
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(navController: NavController, service: Any) {
    // Navigation logic
    val onClick: () -> Unit = {
        val itemId = when (service) {
            is ServiceOffer -> service.id
            is ServiceRequest -> service.id
            else -> null
        }

        itemId?.let { documentId ->
            Log.d("ServiceCard", "Navigating to details for service with id: $documentId")
            when (service) {
                is ServiceOffer -> {
                    navController.navigate("service_offer_details/$documentId")
                }
                is ServiceRequest -> {
                    navController.navigate("service_request_details/$documentId")
                }
            }
        }
    }

    // Card UI
    OutlinedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier
            .width(150.dp)
            .height(190.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (service is ServiceOffer) service.title else (service as ServiceRequest).title,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(fontFamily = Mako)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (service is ServiceOffer) service.category else (service as ServiceRequest).category,
                fontSize = 10.sp,
                fontWeight = FontWeight.Light,
                style = TextStyle(fontFamily = Mako)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (service is ServiceOffer) service.amount else (service as ServiceRequest).amount,
                        style = TextStyle(fontFamily = Mako),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = if (service is ServiceOffer) service.completionTime else (service as ServiceRequest).completionTime,
                        style = TextStyle(fontFamily = Mako),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
            }
        }
    }
}