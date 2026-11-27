package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.MoneyTransaction

interface TransactionRepository {
    fun getTransactionsByUserId( userId: String, onSuccess: (List<MoneyTransaction>) -> Unit, onError: (Exception) -> Unit )
    fun addTransaction( transaction: MoneyTransaction, onSuccess: () -> Unit, onError: (Exception) -> Unit )
}
