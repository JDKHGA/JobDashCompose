package com.example.composejob.repository

import com.example.composejob.models.ServiceOffer
import com.example.composejob.models.ServiceRequest
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ServiceRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUserId: String get() = auth.currentUser?.uid ?: ""

    suspend fun addServiceOffer(offer: ServiceOffer) {
        firestore.collection("serviceOffers").add(offer.copy(userId = currentUserId)).await()
    }

    suspend fun addServiceRequest(request: ServiceRequest) {
        firestore.collection("serviceRequests").add(request.copy(userId = currentUserId)).await()
    }

    // You can add more methods here like fetching offers/requests, updating, etc.
}
