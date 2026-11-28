package com.example.fintech_app.data.model

data class Wallet(
    val ownerUserId: String = "",
    val balanceInPesos: Double = 0.0,
    val updatedAtMillis: Long = 0
)
