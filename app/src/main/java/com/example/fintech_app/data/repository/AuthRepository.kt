package com.example.fintech_app.data.repository

interface AuthRepository {
    // Solo crea la cuenta en Auth; el perfil se guarda aparte con UserRepository.addUser.
    fun registerUser(email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit )
    fun signIn( email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit)
    fun signOut()
    fun getCurrentUserId(): String?
}
