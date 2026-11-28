package com.example.fintech_app.data.model

data class User(
    val userId: String = "",
    val fullName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val createdAtMillis: Long = 0
)
