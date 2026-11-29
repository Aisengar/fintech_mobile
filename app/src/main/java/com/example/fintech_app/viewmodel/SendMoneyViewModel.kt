package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.model.MoneyTransaction
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseTransactionRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseUserRepositoryImpl
import com.example.fintech_app.data.repository.FirebaseWalletRepositoryImpl
import com.example.fintech_app.data.repository.TransactionRepository
import com.example.fintech_app.data.repository.UserRepository
import com.example.fintech_app.data.repository.WalletRepository

private const val LOG_TAG = "SendMoneyViewModel"

class SendMoneyViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()
    private val userRepository: UserRepository = FirebaseUserRepositoryImpl()
    private val walletRepository: WalletRepository = FirebaseWalletRepositoryImpl()
    private val transactionRepository: TransactionRepository = FirebaseTransactionRepositoryImpl()

    val recipientPhoneNumber = mutableStateOf("")
    val recipientFullName = mutableStateOf<String?>(null)
    val amountText = mutableStateOf("")
    val message = mutableStateOf("")
    val isSearchingRecipient = mutableStateOf(false)
    val isSendingMoney = mutableStateOf(false)

    private val recipientUserId = mutableStateOf("")

    val errorMessage = mutableStateOf<Int?>(null)

    fun changeRecipientPhoneNumber(newPhoneNumber: String) {
        recipientPhoneNumber.value = newPhoneNumber
        // Se borra el destinatario encontrado: si no, el dinero iría al anterior mientras la pantalla muestra otro número.
        recipientFullName.value = null
        recipientUserId.value = ""
    }

    fun changeAmount(newAmountText: String) {
        amountText.value = newAmountText
    }

    fun changeMessage(newMessage: String) {
        message.value = newMessage
    }

    fun searchRecipient(onSessionExpired: () -> Unit) {

        if (isSearchingRecipient.value || isSendingMoney.value) {
            return
        }

        val currentUserId = authRepository.getCurrentUserId()
        if (currentUserId == null) {
            onSessionExpired()
            return
        }

        val phoneNumber = recipientPhoneNumber.value.trim()

        val isValidPhoneNumber = phoneNumber.length == 10 &&
            phoneNumber.startsWith("3") &&
            phoneNumber.all { it.isDigit() }

        if (!isValidPhoneNumber) {
            errorMessage.value = R.string.send_error_invalid_phone
            return
        }

        isSearchingRecipient.value = true
        errorMessage.value = null

        userRepository.getUserByPhoneNumber(
            phoneNumber,
            onSuccess = { foundUser ->
                isSearchingRecipient.value = false
                // Si el usuario cambió el celular mientras se buscaba, esta respuesta ya no aplica.
                if (recipientPhoneNumber.value.trim() != phoneNumber) {
                    recipientUserId.value = ""
                    recipientFullName.value = null
                } else if (foundUser == null) {
                    errorMessage.value = R.string.send_error_recipient_not_found
                } else if (foundUser.userId == currentUserId) {
                    errorMessage.value = R.string.send_error_self_transfer
                } else {
                    recipientUserId.value = foundUser.userId
                    recipientFullName.value = foundUser.fullName
                }
            },
            onError = { exception ->
                isSearchingRecipient.value = false
                Log.e(LOG_TAG, "Error al buscar el destinatario", exception)
                errorMessage.value = R.string.send_error_search_failed
            }
        )
    }

    fun confirmSend(onSendSuccess: () -> Unit, onSessionExpired: () -> Unit) {

        if (isSendingMoney.value || isSearchingRecipient.value) {
            return
        }

        val currentUserId = authRepository.getCurrentUserId()
        if (currentUserId == null) {
            onSessionExpired()
            return
        }

        val currentRecipientUserId = recipientUserId.value
        val currentRecipientName = recipientFullName.value
        if (currentRecipientUserId.isEmpty() || currentRecipientName == null) {
            errorMessage.value = R.string.send_error_no_recipient
            return
        }

        val currentAmountText = amountText.value.trim()
        // toDoubleOrNull también acepta "NaN", "1e-3" o "5d"; por eso primero solo se permiten dígitos y un punto.
        val hasOnlyDigitsAndOnePoint = currentAmountText.all { it.isDigit() || it == '.' } &&
            currentAmountText.count { it == '.' } <= 1
        val amount = currentAmountText.toDoubleOrNull()
        val decimalPart = currentAmountText.substringAfter('.', "")

        // El máximo de 2 decimales también rechaza "20.000" escrito como veinte mil, que Kotlin leería como 20.0.
        if (!hasOnlyDigitsAndOnePoint || amount == null || amount <= 0.0 || decimalPart.length > 2) {
            errorMessage.value = R.string.send_error_invalid_amount
            return
        }

        val currentMessage = message.value.trim()

        isSendingMoney.value = true
        errorMessage.value = null

        loadSender(
            currentUserId,
            currentRecipientUserId,
            currentRecipientName,
            amount,
            currentMessage,
            onSendSuccess
        )
    }

    private fun loadSender(
        senderUserId: String,
        receiverUserId: String,
        receiverName: String,
        amountInPesos: Double,
        transferMessage: String,
        onSendSuccess: () -> Unit
    ) {
        userRepository.getUserById(
            senderUserId,
            onSuccess = { sender ->
                checkBalance(
                    senderUserId,
                    sender.fullName,
                    receiverUserId,
                    receiverName,
                    amountInPesos,
                    transferMessage,
                    onSendSuccess
                )
            },
            onError = { exception -> showSendError(exception) }
        )
    }

    private fun checkBalance(
        senderUserId: String,
        senderName: String,
        receiverUserId: String,
        receiverName: String,
        amountInPesos: Double,
        transferMessage: String,
        onSendSuccess: () -> Unit
    ) {
        walletRepository.getWalletByUserId(
            senderUserId,
            onSuccess = { wallet ->
                if (wallet.balanceInPesos < amountInPesos) {
                    isSendingMoney.value = false
                    errorMessage.value = R.string.send_error_insufficient_balance
                } else {
                    saveTransaction(
                        senderUserId,
                        senderName,
                        receiverUserId,
                        receiverName,
                        amountInPesos,
                        transferMessage,
                        onSendSuccess
                    )
                }
            },
            onError = { exception -> showSendError(exception) }
        )
    }

    private fun saveTransaction(
        senderUserId: String,
        senderName: String,
        receiverUserId: String,
        receiverName: String,
        amountInPesos: Double,
        transferMessage: String,
        onSendSuccess: () -> Unit
    ) {
        val newTransaction = MoneyTransaction(
            senderUserId = senderUserId,
            receiverUserId = receiverUserId,
            senderName = senderName,
            receiverName = receiverName,
            amountInPesos = amountInPesos,
            message = transferMessage,
            participantUserIds = listOf(senderUserId, receiverUserId),
            createdAtMillis = System.currentTimeMillis()
        )

        transactionRepository.addTransaction(
            newTransaction,
            onSuccess = {
                debitSender(senderUserId, receiverUserId, amountInPesos, onSendSuccess)
            },
            onError = { exception -> showSendError(exception) }
        )
    }

    private fun debitSender(
        senderUserId: String,
        receiverUserId: String,
        amountInPesos: Double,
        onSendSuccess: () -> Unit
    ) {
        walletRepository.updateBalance(
            senderUserId,
            -amountInPesos,
            onSuccess = {
                creditRecipient(receiverUserId, amountInPesos, onSendSuccess)
            },
            onError = { exception -> showSendError(exception) }
        )
    }

    private fun creditRecipient(
        receiverUserId: String,
        amountInPesos: Double,
        onSendSuccess: () -> Unit
    ) {
        walletRepository.updateBalance(
            receiverUserId,
            amountInPesos,
            onSuccess = {
                clearForm()
                onSendSuccess()
            },
            onError = { exception -> showSendError(exception) }
        )
    }

    private fun clearForm() {
        // El ViewModel vive en AppNavigation, así que el siguiente envío debe empezar limpio.
        recipientPhoneNumber.value = ""
        recipientFullName.value = null
        recipientUserId.value = ""
        amountText.value = ""
        message.value = ""
        errorMessage.value = null
        isSendingMoney.value = false
    }

    private fun showSendError(exception: Exception) {
        isSendingMoney.value = false
        Log.e(LOG_TAG, "Error al enviar dinero", exception)
        errorMessage.value = R.string.send_error_failed
    }
}
