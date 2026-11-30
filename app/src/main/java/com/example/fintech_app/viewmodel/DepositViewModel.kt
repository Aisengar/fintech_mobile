package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseTransactionRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseUserRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseWalletRepositoryImpl
import com.example.fintech_app.data.repository.TransactionRepository
import com.example.fintech_app.data.repository.UserRepository
import com.example.fintech_app.data.repository.WalletRepository

private const val LOG_TAG = "DepositViewModel"

private const val MAX_DEPOSIT_IN_PESOS = 2000000.0

class DepositViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()
    private val walletRepository: WalletRepository = FirebaseWalletRepositoryImpl()

    val amountText = mutableStateOf("")
    val isDepositing = mutableStateOf(false)

    val errorMessage = mutableStateOf<Int?>(null)

    fun changeAmount(newAmountText: String) {
        amountText.value = newAmountText
    }

    fun selectQuickAmount(amountInPesos: Double) {
        // Los montos rápidos son números enteros, por eso se muestran sin decimales (20000.0 -> "20000").
        amountText.value = amountInPesos.toLong().toString()
    }

    fun confirmDeposit(onDepositSuccess: () -> Unit, onSessionExpired: () -> Unit) {

        if (isDepositing.value) {
            return
        }

        val currentUserId = authRepository.getCurrentUserId()
        if (currentUserId == null) {
            onSessionExpired()
            return
        }

        val amount = parseAmountInPesos(amountText.value)
        if (amount == null) {
            errorMessage.value = R.string.deposit_error_invalid_amount
            return
        }

        if (amount > MAX_DEPOSIT_IN_PESOS) {
            errorMessage.value = R.string.deposit_error_max_amount
            return
        }

        isDepositing.value = true
        errorMessage.value = null

        loadUserName(currentUserId, amount, onDepositSuccess)
    }

    private fun loadUserName(
        userId: String,
        amountInPesos: Double,
        onDepositSuccess: () -> Unit
    ) {
        userRepository.getUserById(
            userId,
            onSuccess = { user ->
                saveDeposit(userId, user.fullName, amountInPesos, onDepositSuccess)
            },
            onError = { exception -> showDepositError(exception) }
        )
    }

    private fun saveDeposit(
        userId: String,
        userFullName: String,
        amountInPesos: Double,
        onDepositSuccess: () -> Unit
    ) {
        transactionRepository.addTransaction(
            buildSystemTransaction(userId, userFullName, amountInPesos),
            onSuccess = { creditWallet(userId, amountInPesos, onDepositSuccess) },
            onError = { exception -> showDepositError(exception) }
        )
    }

    private fun creditWallet(
        userId: String,
        amountInPesos: Double,
        onDepositSuccess: () -> Unit
    ) {
        walletRepository.updateBalance(
            userId,
            amountInPesos,
            onSuccess = {
                amountText.value = ""
                isDepositing.value = false
                onDepositSuccess()
            },
            onError = { exception -> showDepositError(exception) }
        )
    }

    private fun showDepositError(exception: Exception) {
        isDepositing.value = false
        Log.e(LOG_TAG, "Error al consignar", exception)
        errorMessage.value = R.string.deposit_error_failed
    }
}
