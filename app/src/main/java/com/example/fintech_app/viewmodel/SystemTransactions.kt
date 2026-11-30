package com.example.fintech_app.viewmodel

import com.example.fintech_app.data.model.MoneyTransaction

const val SYSTEM_USER_ID = "system"
const val SYSTEM_NAME = "PlataYa"

// El bono de bienvenida y las consignaciones son dinero que entra desde el "sistema",
// así todo cambio de saldo sigue naciendo de una transacción.
fun buildSystemTransaction(
    receiverUserId: String,
    receiverName: String,
    amountInPesos: Double
): MoneyTransaction {
    return MoneyTransaction(
        senderUserId = SYSTEM_USER_ID,
        receiverUserId = receiverUserId,
        senderName = SYSTEM_NAME,
        receiverName = receiverName,
        amountInPesos = amountInPesos,
        participantUserIds = listOf(SYSTEM_USER_ID, receiverUserId),
        createdAtMillis = System.currentTimeMillis()
    )
}
