package com.example.composejob.models

data class ServiceOffer(
    val id: String? = null,
    val title: String,
    val category: String,
    val description: String,
    val amount: String,
    val completionTime: String,
    val images: List<String>,
    val type: String = "offer",
    val userId: String? ,// Make userId nullable
    val timestamp: Long = System.currentTimeMillis()


) {
    // No-argument constructor required by Firestore
    constructor() : this(
        id = null,
        title = "",
        category = "",
        description = "",
        amount = "",
        completionTime = "",
        images = emptyList(),
        type = "offer",
        userId = "" // Initialize userId to an empty string
    )
}

data class ServiceRequest(
    val id: String? = null,
    val title: String,
    val category: String,
    val description: String,
    val amount: String,
    val completionTime: String,
    val images: List<String>,
    val type: String = "request",
    val userId: String?, // Make userId nullable
    val timestamp: Long = System.currentTimeMillis()

) {
    // No-argument constructor required by Firestore
    constructor() : this(
        id = null,
        title = "",
        category = "",
        description = "",
        amount = "",
        completionTime = "",
        images = emptyList(),
        type = "request",
        userId = "" // Initialize userId to an empty string
    )
}

data class UserData(
    val userId: String = "",
    val firstname: String = "",
    val lastname: String = "",
    val dob: String = "",
    val selectedCity: String = ""
) {
    // No-argument constructor required by Firestore
    constructor() : this(
        userId = "",
        firstname = "",
        lastname = "",
        dob = "",
        selectedCity = ""
    )
}




data class RequestO(
    val id: String = "",
    val serviceOfferId: String = "",
    val requesterId: String = "",
    val jobPosterId: String = "", // Add this field
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)



data class RequestR(
    val id: String = "",
    val serviceRequestId: String = "",
    val requesterId: String = "",
    val jobPosterId: String = "", // Add this field
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
