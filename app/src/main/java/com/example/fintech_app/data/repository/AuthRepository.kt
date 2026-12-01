package com.example.fintech_app.data.repository

interface AuthRepository {
    fun registerUser(email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit )
    fun signIn( email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit)
    fun signOut()
    fun getCurrentUserId(): String?
}
