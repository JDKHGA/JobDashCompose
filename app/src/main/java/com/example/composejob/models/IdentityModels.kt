package com.example.composejob.models

data class IdentityDetails(
    val id: String = "",
    val fullName: String = "",
    val nationalIdOrPassportNo: String = "",
    val imageUris: List<String> = listOf()
)


