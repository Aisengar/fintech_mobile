package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.Wallet

interface WalletRepository {
    fun getWalletByUserId( userId: String, onSuccess: (Wallet) -> Unit, onError: (Exception) -> Unit)
    fun addWallet( wallet: Wallet, onSuccess: () -> Unit, onError: (Exception) -> Unit )
    fun updateBalance( userId: String, amountChangeInPesos: Double, onSuccess: () -> Unit, onError: (Exception) -> Unit)
}
