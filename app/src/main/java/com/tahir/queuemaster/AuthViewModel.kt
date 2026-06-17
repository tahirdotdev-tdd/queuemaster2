package com.tahir.queuemaster

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class AuthViewModel : ViewModel() {
    private val auth = Firebase.auth

    var isLoggedIn = mutableStateOf(auth.currentUser != null)
    var errorMessage = mutableStateOf("")
    var isLoading = mutableStateOf(false)

    fun login(email: String, password: String) {
        isLoading.value = true
        errorMessage.value = ""

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                isLoggedIn.value = true
                isLoading.value = false
            }
            .addOnFailureListener {
                e -> errorMessage.value = e.message ?: "Login Failed"
                isLoading.value = false
            }
    }

    fun logout() {
        auth.signOut()
        isLoggedIn.value = false
    }

}