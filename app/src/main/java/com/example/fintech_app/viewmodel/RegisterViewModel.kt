package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.model.MoneyTransaction
import com.example.fintech_app.data.model.User
import com.example.fintech_app.data.model.Wallet
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseTransactionRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseUserRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseWalletRepositoryImpl
import com.example.fintech_app.data.repository.TransactionRepository
import com.example.fintech_app.data.repository.UserRepository
import com.example.fintech_app.data.repository.WalletRepository

private const val LOG_TAG = "RegisterViewModel"

private const val WELCOME_BONUS_IN_PESOS = 100000.0
private const val SYSTEM_USER_ID = "system"
private const val SYSTEM_NAME = "Fintech"

class RegisterViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()
    private val walletRepository: WalletRepository = FirebaseWalletRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    val fullName = mutableStateOf("")
    val phoneNumber = mutableStateOf("")
    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val isLoading = mutableStateOf(false)

    val errorMessage = mutableStateOf<Int?>(null)

    fun changeFullName(newFullName: String) {
        fullName.value = newFullName
    }

    fun changePhoneNumber(newPhoneNumber: String) {
        phoneNumber.value = newPhoneNumber
    }

    fun changeEmail(newEmail: String) {
        email.value = newEmail
    }

    fun changePassword(newPassword: String) {
        password.value = newPassword
    }

    fun register(onRegisterSuccess: () -> Unit) {

        if (isLoading.value) {
            return
        }

        val currentFullName = fullName.value.trim()
        val currentPhoneNumber = phoneNumber.value.trim()
        val currentEmail = email.value.trim()
        val currentPassword = password.value

        if (currentFullName.isEmpty() || currentPhoneNumber.isEmpty() ||
            currentEmail.isEmpty() || currentPassword.isEmpty()
        ) {
            errorMessage.value = R.string.register_error_empty_fields
            return
        }

        val isValidPhoneNumber = currentPhoneNumber.length == 10 &&
            currentPhoneNumber.startsWith("3") &&
            currentPhoneNumber.all { it.isDigit() }

        if (!isValidPhoneNumber) {
            errorMessage.value = R.string.register_error_invalid_phone
            return
        }

        if (currentPassword.length < 6) {
            errorMessage.value = R.string.register_error_short_password
            return
        }

        isLoading.value = true
        errorMessage.value = null

        checkPhoneNumberAvailable(
            currentFullName,
            currentPhoneNumber,
            currentEmail,
            currentPassword,
            onRegisterSuccess
        )
    }

    private fun checkPhoneNumberAvailable(
        userFullName: String,
        userPhoneNumber: String,
        userEmail: String,
        userPassword: String,
        onRegisterSuccess: () -> Unit
    ) {
        userRepository.getUserByPhoneNumber(
            userPhoneNumber,
            onSuccess = { existingUser ->
                if (existingUser != null) {
                    isLoading.value = false
                    errorMessage.value = R.string.register_error_phone_in_use
                } else {
                    createAccount(
                        userFullName,
                        userPhoneNumber,
                        userEmail,
                        userPassword,
                        onRegisterSuccess
                    )
                }
            },
            onError = { exception -> showRegisterError(exception) }
        )
    }

    private fun createAccount(
        userFullName: String,
        userPhoneNumber: String,
        userEmail: String,
        userPassword: String,
        onRegisterSuccess: () -> Unit
    ) {
        authRepository.registerUser(
            userEmail,
            userPassword,
            onSuccess = { newUserId ->
                saveProfile(
                    newUserId,
                    userFullName,
                    userPhoneNumber,
                    userEmail,
                    onRegisterSuccess
                )
            },
            onError = { exception -> showRegisterError(exception) }
        )
    }

    private fun saveProfile(
        newUserId: String,
        userFullName: String,
        userPhoneNumber: String,
        userEmail: String,
        onRegisterSuccess: () -> Unit
    ) {
        val newUser = User(
            userId = newUserId,
            fullName = userFullName,
            phoneNumber = userPhoneNumber,
            email = userEmail,
            createdAtMillis = System.currentTimeMillis()
        )

        userRepository.addUser(
            newUser,
            onSuccess = { createWallet(newUserId, userFullName, onRegisterSuccess) },
            onError = { exception -> showRegisterError(exception) }
        )
    }

    private fun createWallet(
        newUserId: String,
        userFullName: String,
        onRegisterSuccess: () -> Unit
    ) {
        val newWallet = Wallet(
            ownerUserId = newUserId,
            balanceInPesos = 0.0,
            updatedAtMillis = System.currentTimeMillis()
        )

        walletRepository.addWallet(
            newWallet,
            onSuccess = { addWelcomeBonus(newUserId, userFullName, onRegisterSuccess) },
            onError = { exception -> showRegisterError(exception) }
        )
    }

    private fun addWelcomeBonus(
        newUserId: String,
        userFullName: String,
        onRegisterSuccess: () -> Unit
    ) {
        val welcomeTransaction = MoneyTransaction(
            senderUserId = SYSTEM_USER_ID,
            receiverUserId = newUserId,
            senderName = SYSTEM_NAME,
            receiverName = userFullName,
            amountInPesos = WELCOME_BONUS_IN_PESOS,
            participantUserIds = listOf(SYSTEM_USER_ID, newUserId),
            createdAtMillis = System.currentTimeMillis()
        )

        transactionRepository.addTransaction(
            welcomeTransaction,
            onSuccess = {
                walletRepository.updateBalance(
                    newUserId,
                    WELCOME_BONUS_IN_PESOS,
                    onSuccess = {
                        isLoading.value = false
                        onRegisterSuccess()
                    },
                    onError = { exception -> showRegisterError(exception) }
                )
            },
            onError = { exception -> showRegisterError(exception) }
        )
    }

    private fun showRegisterError(exception: Exception) {
        isLoading.value = false
        Log.e(LOG_TAG, "Error al registrar", exception)
        errorMessage.value = R.string.register_error_failed
    }
}
