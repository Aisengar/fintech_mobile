package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.MoneyTransaction
import com.google.firebase.firestore.FirebaseFirestore

private const val TRANSACTIONS_COLLECTION = "transactions"
private const val PARTICIPANT_USER_IDS_FIELD = "participantUserIds"

class FirebaseTransactionRepositoryImpl: TransactionRepository{
    override fun getTransactionsByUserId( userId: String, onSuccess: (List<MoneyTransaction>) -> Unit, onError: (Exception) -> Unit ) {
        if (userId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(TRANSACTIONS_COLLECTION).whereArrayContains(PARTICIPANT_USER_IDS_FIELD, userId).get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val transactions = mutableListOf<MoneyTransaction>()
                for (document in task.result.documents) {
                    val transaction = document.toObject(MoneyTransaction::class.java)
                    if (transaction != null) {
                        transactions.add(transaction.copy(transactionId = document.id))
                    }
                }
                onSuccess(transactions)
            } else {
                val exception = task.exception ?: Exception("Error desconocido al consultar los movimientos")
                onError(exception)
            }
        }
    }

    override fun addTransaction( transaction: MoneyTransaction, onSuccess: () -> Unit, onError: (Exception) -> Unit ) {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(TRANSACTIONS_COLLECTION).add(transaction).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                val exception = task.exception ?: Exception("Error desconocido al registrar el movimiento")
                onError(exception)
            }
        }
    }

}
