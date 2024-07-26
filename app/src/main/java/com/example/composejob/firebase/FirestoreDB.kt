package com.example.composejob.firebase

import android.util.Log
import com.example.composejob.models.IdentityDetails
import com.example.composejob.models.RequestO
import com.example.composejob.models.RequestR
import com.example.composejob.models.ServiceOffer
import com.example.composejob.models.ServiceRequest
import com.example.composejob.screens.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

fun addServiceOfferToFirestore(
    serviceOffer: ServiceOffer,
    onSuccess: () -> Unit,
    onFailure: (Exception) -> Unit,
) {
    val db = Firebase.firestore
    val documentReference = db.collection("serviceOffers").document()
    val serviceOfferWithId = serviceOffer.copy(id = documentReference.id)

    documentReference.set(serviceOfferWithId)
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { e ->
            onFailure(e)
        }
}


fun addServiceRequestToFirestore(
    serviceRequest: ServiceRequest,
    onSuccess: () -> Unit,
    onFailure: (Exception) -> Unit,
) {
    val db = Firebase.firestore
    val documentReference = db.collection("serviceRequest").document()
    val serviceRequestWithId = serviceRequest.copy(id = documentReference.id)

    documentReference.set(serviceRequestWithId)
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { e ->
            onFailure(e)
        }
}


fun addIdentityDetailsToFirestore(
    identityDetails: IdentityDetails,
    onSuccess: () -> Unit,
    onFailure: (Exception) -> Unit,
) {
    val db = Firebase.firestore
    val documentReference = db.collection("identityDetails").document()
    val identityDetailsWithId = identityDetails.copy(id = documentReference.id)

    documentReference.set(identityDetailsWithId)
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { e ->
            onFailure(e)
        }
}


fun fetchServiceOffers(onSuccess: (List<ServiceOffer>) -> Unit, onFailure: (Exception) -> Unit) {
    val db = Firebase.firestore
    db.collection("serviceOffers")
        .get()
        .addOnSuccessListener { snapshot ->
            val offers = snapshot.documents.mapNotNull { document ->
                document.toObject(ServiceOffer::class.java)?.copy(id = document.id)
            }
            onSuccess(offers)
        }
        .addOnFailureListener { exception ->
            onFailure(exception)
        }
}

fun fetchServiceRequests(
    onSuccess: (List<ServiceRequest>) -> Unit,
    onFailure: (Exception) -> Unit,
) {
    val db = Firebase.firestore
    db.collection("serviceRequests")
        .get()
        .addOnSuccessListener { snapshot ->
            val requests = snapshot.documents.mapNotNull { document ->
                document.toObject(ServiceRequest::class.java)?.copy(id = document.id)
            }
            onSuccess(requests)
        }
        .addOnFailureListener { exception ->
            onFailure(exception)
        }
}


data class UserData(
    val userId: String = "",
    val firstname: String = "",
    val lastname: String = "",
    val dob: String = "",
    val selectedCity: String = "",
    val profilePictureUrl: String = ""  // Add this line if it was missing
) {
    constructor() : this(
        userId = "",
        firstname = "",
        lastname = "",
        dob = "",
        selectedCity = "",
        profilePictureUrl = ""  // Add this line if it was missing
    )
}


fun saveUserDataToFirestore(
    userData: UserData,
    onSuccess: () -> Unit,
    onFailure: (String) -> Unit,
) {
    val db = FirebaseFirestore.getInstance()
    val userRef = db.collection("users").document(userData.userId)

    val userDataMap = hashMapOf(
        "firstname" to userData.firstname,
        "lastname" to userData.lastname,
        "dob" to userData.dob,
        "city" to userData.selectedCity
    )

    userRef.set(userDataMap)
        .addOnSuccessListener { onSuccess() }
        .addOnFailureListener { exception ->
            onFailure(exception.message ?: "Failed to save user data")
        }
}


suspend fun getUserData(userId: String): User? {
    val firestore = FirebaseFirestore.getInstance()
    return try {
        val docRef = firestore.collection("users").document(userId)
        val snapshot = docRef.get().await()
        snapshot.toObject(User::class.java)
    } catch (e: Exception) {
        Log.e("getUserData", "Error fetching user data: ${e.message}")
        null
    }
}


suspend fun sendRequestO(serviceOfferId: String, requesterId: String, message: String) {
    val firestore = FirebaseFirestore.getInstance()
    val requestId = firestore.collection("requestsO").document().id
    val request = RequestO(
        id = requestId,
        serviceOfferId = serviceOfferId,
        requesterId = requesterId,
        message = message,
        timestamp = System.currentTimeMillis()
    )
    firestore.collection("requestsO").document(requestId).set(request).await()
}

suspend fun sendRequestR(serviceRequestId: String, requesterId: String, message: String) {
    val firestore = FirebaseFirestore.getInstance()
    val requestId = firestore.collection("requestsR").document().id
    val request = RequestR(
        id = requestId,
        serviceRequestId = serviceRequestId,
        requesterId = requesterId,
        message = message,
        timestamp = System.currentTimeMillis()
    )
    firestore.collection("requestsR").document(requestId).set(request).await()
}