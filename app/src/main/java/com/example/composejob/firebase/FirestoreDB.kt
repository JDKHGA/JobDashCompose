package com.example.composejob.firebase

import com.example.composejob.models.IdentityDetails
import com.example.composejob.models.ServiceOffer
import com.example.composejob.models.ServiceRequest
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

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

fun fetchIdentityDetails(
    onSuccess: (List<IdentityDetails>) -> Unit,
    onFailure: (Exception) -> Unit,
) {
    val db = Firebase.firestore
    db.collection("identityDetails")
        .get()
        .addOnSuccessListener { snapshot ->
            val details = snapshot.documents.mapNotNull { document ->
                document.toObject(IdentityDetails::class.java)?.copy(id = document.id)
            }
            onSuccess(details)
        }
        .addOnFailureListener { exception ->
            onFailure(exception)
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
    onFailure: (Exception) -> Unit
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

