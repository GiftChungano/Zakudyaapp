package com.example.zakudyaapp.ui.utils

import android.util.Log
import com.google.firebase.auth.FirebaseAuth

object FirebaseAuthService {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    fun signUpUser(
        email: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.sendEmailVerification()
                        ?.addOnCompleteListener { emailTask ->
                            if (emailTask.isSuccessful) {
                                onSuccess()
                            } else {
                                Log.e("Auth", "Failed to send verification email", emailTask.exception)
                                onError(emailTask.exception?.localizedMessage ?: "Failed to send verification email")
                            }
                        }
                } else {
                    Log.e("Auth", "User registration failed", task.exception)
                    onError(task.exception?.localizedMessage ?: "User registration failed")
                }
            }
    }

    fun signInUser(
        email: String,
        pass: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null && user.isEmailVerified) {
                        onSuccess()
                    } else {
                        onError("Please verify your email address before logging in.")
                        auth.signOut()
                    }
                } else {
                    onError(task.exception?.localizedMessage ?: "Login failed")
                }
            }
    }

    fun checkEmailVerified(
        onVerified: () -> Unit,
        onNotVerified: () -> Unit
    ) {
        val user = auth.currentUser
        user?.reload()?.addOnCompleteListener {
            if (user.isEmailVerified) {
                onVerified()
            } else {
                onNotVerified()
            }
        } ?: onNotVerified()
    }

    fun signOut() {
        auth.signOut()
    }
}
