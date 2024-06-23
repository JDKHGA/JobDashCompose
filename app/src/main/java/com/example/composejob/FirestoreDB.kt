package com.example.composejob

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

fun addServiceOfferToFirestore(serviceOffer: ServiceOffer, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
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
