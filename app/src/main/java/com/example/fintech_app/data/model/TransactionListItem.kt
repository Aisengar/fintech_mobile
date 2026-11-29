package com.example.fintech_app.data.model

data class TransactionListItem(
    val transactionId: String = "",
    val counterpartName: String = "",
    val amountInPesos: Double = 0.0,
    val isIncoming: Boolean = false,
    val createdAtMillis: Long = 0L
)
