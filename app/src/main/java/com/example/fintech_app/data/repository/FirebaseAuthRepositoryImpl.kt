package com.example.fintech_app.data.repository

import com.google.firebase.auth.FirebaseAuth

class FirebaseAuthRepositoryImpl : AuthRepository {

    override fun registerUser( email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit ) {
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = task.result.user?.uid
                if (userId != null) {
                    onSuccess(userId)
                } else {
                    onError(Exception("No se pudo obtener el ID del usuario"))
                }
            } else {
                val exception = task.exception ?: Exception("Error desconocido durante el registro")
                onError(exception)
            }
        }
    }

    override fun signIn( email: String, password: String, onSuccess: (String) -> Unit, onError: (Exception) -> Unit ) {
        val firebaseAuth = FirebaseAuth.getInstance()
        firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val userId = task.result.user?.uid
                if (userId != null) {
                    onSuccess(userId)
                } else {
                    onError(Exception("No se pudo obtener el ID del usuario"))
                }
            } else {
                val exception = task.exception ?: Exception("Error desconocido al iniciar sesión")
                onError(exception)
            }
        }
    }

    override fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }

    override fun getCurrentUserId(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }
}
