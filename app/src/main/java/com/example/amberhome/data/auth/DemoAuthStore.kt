package com.example.amberhome.data.auth

import android.content.Context
import android.util.Patterns
import java.security.MessageDigest

class DemoAuthStore(context: Context) : AuthGateway {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun register(
        name: String,
        email: String,
        password: String,
        completed: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        when {
            cleanName.length < 2 -> completed("Please enter your name.")
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                completed("Enter a valid email address.")
            password.length < 8 ->
                completed("Use at least 8 characters for your password.")
            else -> {
                preferences.edit()
                    .putString(KEY_NAME, cleanName)
                    .putString(KEY_EMAIL, cleanEmail)
                    .putString(KEY_PASSWORD_HASH, hash(password))
                    .putBoolean(KEY_SESSION, true)
                    .apply()
                completed(null)
            }
        }
    }

    override fun signIn(
        email: String,
        password: String,
        completed: (String?) -> Unit
    ) {
        val savedEmail = preferences.getString(KEY_EMAIL, null)
        val valid = savedEmail != null &&
            email.trim().lowercase() == savedEmail &&
            hash(password) == preferences.getString(KEY_PASSWORD_HASH, "")

        if (valid) {
            preferences.edit().putBoolean(KEY_SESSION, true).apply()
            completed(null)
        } else {
            completed("Email or password is incorrect. Register an account first.")
        }
    }

    override fun resetPassword(
        email: String,
        newPassword: String?,
        completed: (String?) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        val savedEmail = preferences.getString(KEY_EMAIL, null)
        when {
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                completed("Enter a valid email address.")
            savedEmail == null || cleanEmail != savedEmail ->
                completed("No on-device account was found for this email.")
            newPassword == null || newPassword.length < 8 ->
                completed("Use at least 8 characters for your new password.")
            else -> {
                preferences.edit()
                    .putString(KEY_PASSWORD_HASH, hash(newPassword))
                    .putBoolean(KEY_SESSION, false)
                    .apply()
                completed(null)
            }
        }
    }

    override fun isSignedIn(): Boolean =
        preferences.getBoolean(KEY_SESSION, false)

    override fun currentUserName(): String =
        preferences.getString(KEY_NAME, "").orEmpty()

    override fun currentUserEmail(): String =
        preferences.getString(KEY_EMAIL, "").orEmpty()

    override fun logout() {
        preferences.edit().putBoolean(KEY_SESSION, false).apply()
    }

    private fun hash(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val PREFERENCES_NAME = "demo_auth"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD_HASH = "password_hash"
        const val KEY_SESSION = "session"
    }
}
