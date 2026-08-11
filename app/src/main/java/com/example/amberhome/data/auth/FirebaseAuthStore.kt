package com.example.amberhome.data.auth

import android.util.Patterns
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class FirebaseAuthStore : AuthGateway {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseFirestore.getInstance()

    override fun register(
        name: String,
        email: String,
        password: String,
        completed: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        when {
            cleanName.length < 2 -> {
                completed("Please enter your name.")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                completed("Enter a valid email address.")
                return
            }
            password.length < 8 -> {
                completed("Use at least 8 characters for your password.")
                return
            }
        }

        auth.createUserWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    completed("Firebase could not create the account.")
                    return@addOnSuccessListener
                }

                val profile = UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName)
                    .build()
                val profileData = hashMapOf(
                    "name" to cleanName,
                    "displayName" to cleanName,
                    "email" to cleanEmail,
                    "username" to "",
                    "phone" to "",
                    "location" to "",
                    "photoURL" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                user.updateProfile(profile)
                database.collection("users")
                    .document(user.uid)
                    .set(profileData)
                    .addOnCompleteListener {
                        // Auth succeeded even if the optional profile sync must retry later.
                        completed(null)
                    }
            }
            .addOnFailureListener { completed(friendlyError(it)) }
    }

    override fun signIn(
        email: String,
        password: String,
        completed: (String?) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            completed("Enter a valid email address.")
            return
        }
        if (password.isBlank()) {
            completed("Enter your password.")
            return
        }

        auth.signInWithEmailAndPassword(cleanEmail, password)
            .addOnSuccessListener { result ->
                result.user?.uid?.let { uid ->
                    val user = result.user ?: return@let
                    database.collection("users")
                        .document(uid)
                        .set(
                            mapOf(
                                "email" to user.email.orEmpty(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )
                }
                completed(null)
            }
            .addOnFailureListener { completed(friendlyError(it)) }
    }

    override fun resetPassword(
        email: String,
        newPassword: String?,
        completed: (String?) -> Unit
    ) {
        val cleanEmail = email.trim().lowercase()
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            completed("Enter a valid email address.")
            return
        }

        auth.sendPasswordResetEmail(cleanEmail)
            .addOnSuccessListener { completed(null) }
            .addOnFailureListener { completed(resetPasswordError(it)) }
    }

    override fun isSignedIn(): Boolean = auth.currentUser != null

    override fun currentUserName(): String = auth.currentUser?.displayName
        ?: auth.currentUser?.email
            ?.substringBefore("@")
            ?.replaceFirstChar { it.uppercase() }
        ?: ""

    override fun currentUserEmail(): String = auth.currentUser?.email.orEmpty()

    override fun logout() = auth.signOut()

    private fun friendlyError(error: Exception): String =
        error.localizedMessage?.takeIf { it.isNotBlank() }
            ?: "Firebase request failed. Check your connection and try again."

    private fun resetPasswordError(error: Exception): String = when (error) {
        is FirebaseNetworkException ->
            "Couldn't send the reset email. Check your internet connection and try again."
        is FirebaseTooManyRequestsException ->
            "Too many reset requests. Wait a few minutes, then try again."
        is FirebaseAuthInvalidUserException ->
            "This email address doesn't have an account."
        else -> friendlyError(error)
    }
}
