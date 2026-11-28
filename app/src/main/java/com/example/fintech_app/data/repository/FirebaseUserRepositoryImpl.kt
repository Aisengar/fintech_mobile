package com.example.fintech_app.data.repository

import com.example.fintech_app.data.model.User

class FirebaseUserRepositoryImpl: UserRepository{
    override fun getUserById( userId: String, onSuccess: (User) -> Unit, onError: (Exception) -> Unit ) {
        TODO("Not yet implemented")
    }

    override fun getUserByPhoneNumber( phoneNumber: String, onSuccess: (User?) -> Unit, onError: (Exception) -> Unit ) {
        TODO("Not yet implemented")
    }

    override fun addUser( user: User, onSuccess: () -> Unit, onError: (Exception) -> Unit ) {
        TODO("Not yet implemented")
    }

}