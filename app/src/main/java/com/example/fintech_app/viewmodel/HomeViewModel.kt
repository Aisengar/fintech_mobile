package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.model.TransactionListItem
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseTransactionRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseUserRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseWalletRepositoryImpl
import com.example.fintech_app.data.repository.TransactionRepository
import com.example.fintech_app.data.repository.UserRepository
import com.example.fintech_app.data.repository.WalletRepository

private const val LOG_TAG = "HomeViewModel"

private const val RECENT_TRANSACTIONS_LIMIT = 5

class HomeViewModel : ViewModel() {
    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()
    private val walletRepository: WalletRepository = FirebaseWalletRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    val userFullName = mutableStateOf("")
    val balanceInPesos = mutableStateOf(0.0)
    val recentTransactions = mutableStateOf(emptyList<TransactionListItem>())
    val isLoading = mutableStateOf(false)

    val errorMessage = mutableStateOf<Int?>(null)

    fun loadHome(onSessionExpired: () -> Unit) {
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

        loadUserName(currentUserId)
    }

    private fun loadUserName(userId: String) {
        userRepository.getUserById(
            userId,
            onSuccess = { user ->
                userFullName.value = user.fullName
                loadBalance(userId)
            },
            onError = { exception -> showHomeError(exception) }
        )
    }

    private fun loadBalance(userId: String) {
        walletRepository.getWalletByUserId(
            userId,
            onSuccess = { wallet ->
                balanceInPesos.value = wallet.balanceInPesos
                loadRecentTransactions(userId)
            },
            onError = { exception -> showHomeError(exception) }
        )
    }

    private fun loadRecentTransactions(userId: String) {
        transactionRepository.getTransactionsByUserId(
            userId,
            onSuccess = { loadedTransactions ->
                val sortedTransactions = loadedTransactions.sortedByDescending { it.createdAtMillis }
                val latestTransactions = sortedTransactions.take(RECENT_TRANSACTIONS_LIMIT)
                val listItems = mutableListOf<TransactionListItem>()
                for (transaction in latestTransactions) {
                    listItems.add(toTransactionListItem(transaction, userId))
                }
                recentTransactions.value = listItems
                isLoading.value = false
            },
            onError = { exception -> showHomeError(exception) }
        )
    }

    private fun showHomeError(exception: Exception) {
        isLoading.value = false
        Log.e(LOG_TAG, "Error al cargar el inicio", exception)
        errorMessage.value = R.string.home_error_failed
    }

    fun signOut(onSignOut: () -> Unit) {
        authRepository.signOut()
        userFullName.value = ""
        balanceInPesos.value = 0.0
        recentTransactions.value = emptyList()
        errorMessage.value = null
        onSignOut()
    }
}
