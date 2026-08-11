package com.example.amberhome.data.auth

/**
 * Authentication boundary used by the UI.
 *
 * Implementations may use Firebase or on-device demo storage without exposing
 * those details to MainActivity.
 */
interface AuthGateway {
    fun register(
        name: String,
        email: String,
        password: String,
        completed: (String?) -> Unit
    )

    fun signIn(
        email: String,
        password: String,
        completed: (String?) -> Unit
    )

    fun resetPassword(
        email: String,
        newPassword: String?,
        completed: (String?) -> Unit
    )

    fun isSignedIn(): Boolean
    fun currentUserName(): String
    fun currentUserEmail(): String
    fun logout()
}
