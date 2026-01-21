package com.example.tts.ui.theme.login

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class LoginViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _events = Channel<LoginEvent>()
    val events = _events.receiveAsFlow()

    fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {  }
            .addOnFailureListener { error ->
                _events.trySend(LoginEvent.ShowError(error.message ?: "Login failed"))
            }
    }

    fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {  }
            .addOnFailureListener { error ->
                _events.trySend(LoginEvent.ShowError(error.message ?: "Sign up failed"))
            }
    }
}

sealed interface LoginEvent {
    data class ShowError(val message: String) : LoginEvent
}