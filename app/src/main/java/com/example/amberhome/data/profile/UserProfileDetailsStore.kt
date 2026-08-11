package com.example.amberhome.data.profile

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

data class UserProfileDetails(
    val phone: String = "",
    val dateOfBirth: String = "",
    val location: String = "",
    val preferredSignLanguage: String = "Indian Sign Language",
    val communicationPreference: String = "Sign language and text",
    val emergencyContact: String = "",
    val bio: String = ""
)

class UserProfileDetailsStore(
    context: Context,
    private val cloudEnabled: Boolean = false
) {
    private val cloudUserId =
        if (cloudEnabled) FirebaseAuth.getInstance().currentUser?.uid else null
    private val preferences =
        context.getSharedPreferences(
            "${PREFERENCES_NAME}_${cloudUserId ?: "device"}",
            Context.MODE_PRIVATE
        )

    fun load(): UserProfileDetails = UserProfileDetails(
        phone = preferences.getString(KEY_PHONE, "").orEmpty(),
        dateOfBirth = preferences.getString(KEY_DATE_OF_BIRTH, "").orEmpty(),
        location = preferences.getString(KEY_LOCATION, "").orEmpty(),
        preferredSignLanguage = preferences.getString(
            KEY_SIGN_LANGUAGE,
            "Indian Sign Language"
        ).orEmpty(),
        communicationPreference = preferences.getString(
            KEY_COMMUNICATION,
            "Sign language and text"
        ).orEmpty(),
        emergencyContact = preferences.getString(KEY_EMERGENCY, "").orEmpty(),
        bio = preferences.getString(KEY_BIO, "").orEmpty()
    )

    fun save(details: UserProfileDetails) {
        saveLocally(details)
        val uid = authenticatedUserId() ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(details.toFirestoreMap(uid), SetOptions.merge())
    }

    /** Loads the signed-in user's cloud profile and refreshes the offline cache. */
    fun refresh(completed: (UserProfileDetails, String?) -> Unit) {
        val cached = load()
        val uid = authenticatedUserId()
        if (uid == null) {
            completed(cached, null)
            return
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    completed(cached, null)
                    return@addOnSuccessListener
                }
                val details = UserProfileDetails(
                    phone = document.getString("phone").orEmpty(),
                    dateOfBirth = document.getString("dateOfBirth").orEmpty(),
                    location = document.getString("location").orEmpty(),
                    preferredSignLanguage = document
                        .getString("preferredSignLanguage")
                        ?: cached.preferredSignLanguage,
                    communicationPreference = document
                        .getString("communicationPreference")
                        ?: cached.communicationPreference,
                    emergencyContact = document.getString("emergencyContact").orEmpty(),
                    bio = document.getString("bio").orEmpty()
                )
                saveLocally(details)
                completed(details, null)
            }
            .addOnFailureListener { error ->
                completed(cached, error.localizedMessage ?: "Could not load cloud profile.")
            }
    }

    private fun saveLocally(details: UserProfileDetails) {
        preferences.edit()
            .putString(KEY_PHONE, details.phone.trim())
            .putString(KEY_DATE_OF_BIRTH, details.dateOfBirth.trim())
            .putString(KEY_LOCATION, details.location.trim())
            .putString(KEY_SIGN_LANGUAGE, details.preferredSignLanguage)
            .putString(KEY_COMMUNICATION, details.communicationPreference.trim())
            .putString(KEY_EMERGENCY, details.emergencyContact.trim())
            .putString(KEY_BIO, details.bio.trim())
            .apply()
    }

    fun savePreferredSignLanguage(language: String) {
        preferences.edit().putString(KEY_SIGN_LANGUAGE, language).apply()
        val uid = authenticatedUserId() ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(
                mapOf(
                    "preferredSignLanguage" to language,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
    }

    private fun authenticatedUserId(): String? = cloudUserId

    private fun UserProfileDetails.toFirestoreMap(uid: String): Map<String, Any> = mapOf(
        "phone" to phone.trim(),
        "dateOfBirth" to dateOfBirth.trim(),
        "location" to location.trim(),
        "preferredSignLanguage" to preferredSignLanguage,
        "communicationPreference" to communicationPreference.trim(),
        "emergencyContact" to emergencyContact.trim(),
        "bio" to bio.trim(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private companion object {
        const val PREFERENCES_NAME = "user_profile_details"
        const val KEY_PHONE = "phone"
        const val KEY_DATE_OF_BIRTH = "date_of_birth"
        const val KEY_LOCATION = "location"
        const val KEY_SIGN_LANGUAGE = "preferred_sign_language"
        const val KEY_COMMUNICATION = "communication_preference"
        const val KEY_EMERGENCY = "emergency_contact"
        const val KEY_BIO = "bio"
    }
}
