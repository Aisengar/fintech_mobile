package com.example.fintech_app.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.fintech_app.R
import com.example.fintech_app.data.repository.AuthRepository
import com.example.fintech_app.data.repository.FirebaseAuthRepositoryImpl

private const val LOG_TAG = "LoginViewModel"

class LoginViewModel : ViewModel() {

    private val authRepository: AuthRepository = FirebaseAuthRepositoryImpl()

    val email = mutableStateOf("")
    val password = mutableStateOf("")
    val isLoading = mutableStateOf(false)

    // Es un Int? porque guarda el id del texto en strings.xml; la UI es quien lo muestra.
    val errorMessage = mutableStateOf<Int?>(null)

    fun changeEmail(newEmail: String) {
        email.value = newEmail
    }

    fun changePassword(newPassword: String) {
        password.value = newPassword
    }

    fun login(onLoginSuccess: () -> Unit) {

        if (isLoading.value) {
            return
        }

        val currentEmail = email.value.trim()
        val currentPassword = password.value

        if (currentEmail.isEmpty() || currentPassword.isEmpty()) {
            errorMessage.value = R.string.login_error_empty_fields
            return
        }

        isLoading.value = true
        errorMessage.value = null

        authRepository.signIn(
            currentEmail,
            currentPassword,
            onSuccess = {
                isLoading.value = false
                onLoginSuccess()
            },
            onError = { exception ->
                isLoading.value = false
                Log.e(LOG_TAG, "Error al iniciar sesión", exception)
                errorMessage.value = R.string.login_error_failed
            }
        )
    }
}
