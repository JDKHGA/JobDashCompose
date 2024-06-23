package com.example.composejob

data class ServiceOffer(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val amount: String = "",
    val completionTime: String = "",
    val userId: String? = null
)
