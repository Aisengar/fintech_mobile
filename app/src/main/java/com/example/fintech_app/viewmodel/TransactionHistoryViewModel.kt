package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.model.MoneyTransaction
import com.example.fintech_app.data.model.TransactionListItem
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseTransactionRepositoryImpl
import com.example.fintech_app.data.repository.TransactionRepository

private const val LOG_TAG = "TransactionHistoryViewModel"

class TransactionHistoryViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    val transactions = mutableStateOf(emptyList<TransactionListItem>())
    val isLoading = mutableStateOf(false)

    val errorMessage = mutableStateOf<Int?>(null)

    fun loadTransactions(onSessionExpired: () -> Unit) {

        if (isLoading.value) {
            return
        }

        val currentUserId = authRepository.getCurrentUserId()
        if (currentUserId == null) {
            onSessionExpired()
            return
        }

        isLoading.value = true
        errorMessage.value = null

        transactionRepository.getTransactionsByUserId(
            currentUserId,
            onSuccess = { loadedTransactions ->
                val sortedTransactions = loadedTransactions.sortedByDescending { it.createdAtMillis }
                val listItems = mutableListOf<TransactionListItem>()
                for (transaction in sortedTransactions) {
                    listItems.add(toListItem(transaction, currentUserId))
                }
                transactions.value = listItems
                isLoading.value = false
            },
            onError = { exception ->
                isLoading.value = false
                Log.e(LOG_TAG, "Error al cargar los movimientos", exception)
                errorMessage.value = R.string.history_error_failed
            }
        )
    }

    private fun toListItem(transaction: MoneyTransaction, currentUserId: String): TransactionListItem {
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
}
