package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.User
import com.google.firebase.firestore.FirebaseFirestore

private const val USERS_COLLECTION = "users"
private const val PHONE_NUMBER_FIELD = "phoneNumber"

class FirebaseUserRepositoryImpl: UserRepository{
    override fun getUserById( userId: String, onSuccess: (User) -> Unit, onError: (Exception) -> Unit ) {
        // document("") lanza una excepción síncrona y cerraría la app
        if (userId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(USERS_COLLECTION).document(userId).get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val document = task.result
                val user = document.toObject(User::class.java)
                if (user != null) {
                    onSuccess(user.copy(userId = document.id))
                } else {
                    onError(Exception("No se encontró el usuario"))
                }
            } else {
                val exception = task.exception ?: Exception("Error desconocido al consultar el usuario")
                onError(exception)
            }
        }
    }

    override fun getUserByPhoneNumber( phoneNumber: String, onSuccess: (User?) -> Unit, onError: (Exception) -> Unit ) {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(USERS_COLLECTION).whereEqualTo(PHONE_NUMBER_FIELD, phoneNumber).limit(1).get().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val documents = task.result.documents
                if (documents.isEmpty()) {
                    onSuccess(null)
                } else {
                    val document = documents[0]
                    val user = document.toObject(User::class.java)
                    if (user != null) {
                        onSuccess(user.copy(userId = document.id))
                    } else {
                        onError(Exception("El usuario encontrado está mal formado"))
                    }
                }
            } else {
                val exception = task.exception ?: Exception("Error desconocido al buscar el celular")
                onError(exception)
            }
        }
    }

    override fun addUser( user: User, onSuccess: () -> Unit, onError: (Exception) -> Unit ) {
        if (user.userId.isEmpty()) {
            onError(Exception("El userId está vacío"))
            return
        }
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection(USERS_COLLECTION).document(user.userId).set(user).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                onSuccess()
            } else {
                val exception = task.exception ?: Exception("Error desconocido al guardar el usuario")
                onError(exception)
            }
        }
    }

}
