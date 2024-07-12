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
    val userId: String? = null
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
        userId = null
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
val type:String = "request",
val userId: String? = null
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
    userId = null
    )
}