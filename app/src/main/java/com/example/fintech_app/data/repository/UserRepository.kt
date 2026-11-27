package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.User

interface UserRepository {
    fun getUserById( userId: String, onSuccess: (User) -> Unit, onError: (Exception) -> Unit )
    fun getUserByPhoneNumber( phoneNumber: String, onSuccess: (User?) -> Unit, onError: (Exception) -> Unit )
    fun addUser(user: User, onSuccess: () -> Unit, onError: (Exception) -> Unit)
}
