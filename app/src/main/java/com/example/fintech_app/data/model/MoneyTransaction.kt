package com.example.fintech_app.data.model

data class MoneyTransaction(
    val transactionId: String = "",
    val senderUserId: String = "",
    val receiverUserId: String = "",
    val senderName: String = "",
    val receiverName: String = "",
    val amountInPesos: Double = 0.0,
    val message: String = "",
    val participantUserIds: List<String> = emptyList(),
    val createdAtMillis: Long = 0
)
