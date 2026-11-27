package com.example.fintech_app.data.model

data class MoneyTransaction(
    val transactionId: String = "",
    val senderUserId: String = "",
    val receiverUserId: String = "",
    val amountInPesos: Double = 0.0,
    val createdAt: Long? = null
)