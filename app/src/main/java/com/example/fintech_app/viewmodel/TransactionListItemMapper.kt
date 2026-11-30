package com.example.fintech_app.viewmodel

import com.example.fintech_app.data.model.MoneyTransaction
import com.example.fintech_app.data.model.TransactionListItem

fun toTransactionListItem(transaction: MoneyTransaction, currentUserId: String): TransactionListItem {
    val isIncoming = transaction.receiverUserId == currentUserId
    val counterpartName = if (isIncoming) transaction.senderName else transaction.receiverName
    return TransactionListItem(
        transactionId = transaction.transactionId,
        counterpartName = counterpartName,
        amountInPesos = transaction.amountInPesos,
        isIncoming = isIncoming,
        createdAtMillis = transaction.createdAtMillis
    )
}
