package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.Wallet
import com.google.firebase.firestore.FirebaseFirestore

private const val WALLETS_COLLECTION = "wallets"
private const val BALANCE_FIELD = "balanceInPesos"
private const val UPDATED_AT_FIELD = "updatedAtMillis"

class FirebaseWalletRepositoryImpl: WalletRepository{
    override fun getWalletByUserId( userId: String, onSuccess: (Wallet) -> Unit, onError: (Exception) -> Unit ) {
        if (userId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(WALLETS_COLLECTION).document(userId).get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val document = task.result
                val wallet = document.toObject(Wallet::class.java)
                if (wallet != null) {
                    onSuccess(wallet.copy(ownerUserId = document.id))
                } else {
                    onError(Exception("No se encontró la wallet"))
                }
            } else {
                val exception = task.exception ?: Exception("Error desconocido al consultar la wallet")
                onError(exception)
            }
        }
    }

    override fun addWallet( wallet: Wallet, onSuccess: () -> Unit, onError: (Exception) -> Unit ) {
        if (wallet.ownerUserId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(WALLETS_COLLECTION).document(wallet.ownerUserId).set(wallet).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                val exception = task.exception ?: Exception("Error desconocido al guardar la wallet")
                onError(exception)
            }
        }
    }

    override fun updateBalance( userId: String, amountChangeInPesos: Double, onSuccess: () -> Unit, onError: (Exception) -> Unit ) {
        if (userId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        val walletDocument = firestore.collection(WALLETS_COLLECTION).document(userId)
        walletDocument.get().addOnCompleteListener { readTask ->
            if (readTask.isSuccessful) {
                val wallet = readTask.result.toObject(Wallet::class.java)
                if (wallet == null) {
                    onError(Exception("No se encontró la wallet"))
                } else {
                    val newBalanceInPesos = wallet.balanceInPesos + amountChangeInPesos
                    walletDocument.update(BALANCE_FIELD, newBalanceInPesos, UPDATED_AT_FIELD, System.currentTimeMillis()).addOnCompleteListener { writeTask ->
                        if (writeTask.isSuccessful) {
                            onSuccess()
                        } else {
                            val exception = writeTask.exception ?: Exception("Error desconocido al actualizar el saldo")
                            onError(exception)
                        }
                    }
                }
            } else {
                val exception = readTask.exception ?: Exception("Error desconocido al consultar la wallet")
                onError(exception)
            }
        }
    }

}
