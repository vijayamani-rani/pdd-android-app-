package com.example.amberhome.data.sign

import android.content.Context
import com.example.amberhome.domain.sign.SignCategory
import com.example.amberhome.domain.sign.SignEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/**
 * Repository boundary makes it possible to replace bundled ISL data with a
 * Room database, downloaded JSON packs, or a remote update source later.
 */
interface SignRepository {
    fun refresh(completed: () -> Unit = {})
    fun allSigns(): List<SignEntry>
    fun signById(id: String): SignEntry?
    fun favoriteIds(): Set<String>
    fun toggleFavorite(id: String)
    fun recentlySavedIds(): List<String>
    fun recentlyUsedIds(): List<String>
    fun usageCount(id: String): Int
    fun recordUse(id: String)
    fun downloadedCategories(): Set<SignCategory>
    fun downloadCategory(category: SignCategory)
    fun isOfflineAvailable(sign: SignEntry): Boolean
}

class LocalSignRepository(
    context: Context,
    private val cloudEnabled: Boolean = false
) : SignRepository {
    private val cloudUserId =
        if (cloudEnabled) FirebaseAuth.getInstance().currentUser?.uid else null
    private val preferences =
        context.getSharedPreferences(
            "${PREFERENCES_NAME}_${cloudUserId ?: "device"}",
            Context.MODE_PRIVATE
        )
    private val signs by lazy { IslSignSeedData.signs }

    override fun refresh(completed: () -> Unit) {
        val uid = authenticatedUserId()
        if (uid == null) {
            completed()
            return
        }
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val library = document.get("library") as? Map<*, *>
                    if (library != null) {
                        val favorites = (library["favorites"] as? List<*>)?.filterIsInstance<String>()?.toSet() ?: emptySet()
                        val recent = (library["recent"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                        val usage = library["usage"] as? Map<*, *>
                        val editor = preferences.edit()
                            .putStringSet(KEY_FAVORITES, favorites)
                            .putString(KEY_RECENT, recent.joinToString(RECENT_SEPARATOR))
                            .putString(KEY_RECENTLY_SAVED, favorites.toList().joinToString(RECENT_SEPARATOR))
                        usage?.forEach { (id, count) ->
                            if (id is String && count is Number) {
                                editor.putInt("$KEY_USAGE_PREFIX$id", count.toInt())
                            }
                        }
                        editor.apply()
                    }
                }
                completed()
            }
            .addOnFailureListener { completed() }
    }

    override fun allSigns(): List<SignEntry> = signs

    override fun signById(id: String): SignEntry? =
        signs.firstOrNull { it.signId == id }

    override fun favoriteIds(): Set<String> {
        val stored = preferences.getStringSet(KEY_FAVORITES, null)
        if (stored == null || stored.isEmpty()) {
            val defaultFavorites = signs.filter { it.imageUrl != null }.map { it.signId }.toSet()
            preferences.edit().putStringSet(KEY_FAVORITES, defaultFavorites).apply()
            return defaultFavorites
        }
        return stored
    }

    override fun toggleFavorite(id: String) {
        val updated = favoriteIds().toMutableSet()
        val added = updated.add(id)
        if (!added) updated.remove(id)
        val recentSaved = recentlySavedIds()
            .filterNot { it == id }
            .toMutableList()
            .apply {
                if (added) add(0, id)
            }
            .take(MAX_RECENT)
        preferences.edit()
            .putStringSet(KEY_FAVORITES, updated)
            .putString(
                KEY_RECENTLY_SAVED,
                recentSaved.joinToString(RECENT_SEPARATOR)
            )
            .apply()
        syncToCloud()
    }

    override fun recentlySavedIds(): List<String> {
        val stored = preferences.getString(KEY_RECENTLY_SAVED, "")
            .orEmpty()
            .split(RECENT_SEPARATOR)
            .filter { it.isNotBlank() }
        return if (stored.isNotEmpty()) stored else favoriteIds().toList()
    }

    override fun recentlyUsedIds(): List<String> =
        preferences.getString(KEY_RECENT, "")
            .orEmpty()
            .split(RECENT_SEPARATOR)
            .filter { it.isNotBlank() }

    override fun usageCount(id: String): Int =
        preferences.getInt("$KEY_USAGE_PREFIX$id", 0)

    override fun recordUse(id: String) {
        val recent = recentlyUsedIds()
            .filterNot { it == id }
            .toMutableList()
            .apply { add(0, id) }
            .take(MAX_RECENT)
        preferences.edit()
            .putString(KEY_RECENT, recent.joinToString(RECENT_SEPARATOR))
            .putInt("$KEY_USAGE_PREFIX$id", usageCount(id) + 1)
            .apply()
        syncToCloud()
    }

    override fun downloadedCategories(): Set<SignCategory> =
        preferences.getStringSet(KEY_DOWNLOADED_PACKS, emptySet())
            .orEmpty()
            .mapNotNull { name -> SignCategory.entries.firstOrNull { it.name == name } }
            .toSet()

    override fun downloadCategory(category: SignCategory) {
        val updated = downloadedCategories()
            .map { it.name }
            .toMutableSet()
            .apply { add(category.name) }
        preferences.edit().putStringSet(KEY_DOWNLOADED_PACKS, updated).apply()
        syncToCloud()
    }

    override fun isOfflineAvailable(sign: SignEntry): Boolean =
        sign.offlineBundled || sign.category in downloadedCategories()

    private fun authenticatedUserId(): String? = cloudUserId

    private fun syncToCloud() {
        val uid = authenticatedUserId() ?: return
        val usageCounts = signs
            .associate { it.signId to usageCount(it.signId) }
            .filterValues { it > 0 }
        val libraryMap = mapOf(
            "favorites" to favoriteIds().toList(),
            "recent" to recentlyUsedIds(),
            "usage" to usageCounts,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(
                mapOf(
                    "library" to libraryMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
    }

    private fun Any?.asStringList(): List<String> =
        (this as? List<*>)?.filterIsInstance<String>().orEmpty()

    private fun Any?.asStringSet(): Set<String> = asStringList().toSet()

    private companion object {
        const val PREFERENCES_NAME = "isl_sign_library_v3"
        const val KEY_FAVORITES = "favorite_ids"
        const val KEY_RECENTLY_SAVED = "recently_saved_ids"
        const val KEY_RECENT = "recent_ids"
        const val KEY_USAGE_PREFIX = "usage_"
        const val KEY_DOWNLOADED_PACKS = "downloaded_packs"
        const val RECENT_SEPARATOR = "|"
        const val MAX_RECENT = 30
    }
}
