package com.example.fintech_app.data.model

data class Wallet(
    val walletId: String = "",
    val userId: String = "",
    val balanceInPesos: Double = 0.0,
    val updatedAt: Long = 0
)