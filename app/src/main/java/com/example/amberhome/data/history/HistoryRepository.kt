package com.example.amberhome.data.history

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

interface HistoryRepository {
    fun addEntry(signId: String, signName: String, confidence: Float)
    fun getHistory(completed: (List<TranslationHistoryEntry>) -> Unit)
}

class FirestoreHistoryRepository(
    private val cloudEnabled: Boolean = false
) : HistoryRepository {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseFirestore.getInstance()

    override fun addEntry(signId: String, signName: String, confidence: Float) {
        val uid = auth.currentUser?.uid ?: return
        if (!cloudEnabled) return

        val entry = hashMapOf(
            "text" to signName,
            "signId" to signId,
            "confidence" to confidence,
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "source" to "android-app"
        )

        database.collection("users")
            .document(uid)
            .collection("recognitionHistory")
            .add(entry)
    }

    override fun getHistory(completed: (List<TranslationHistoryEntry>) -> Unit) {
        val uid = auth.currentUser?.uid
        if (!cloudEnabled || uid == null) {
            completed(emptyList())
            return
        }

        database.collection("users")
            .document(uid)
            .collection("recognitionHistory")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .addOnSuccessListener { result ->
                val history = result.map { doc ->
                    val text = doc.getString("text") ?: doc.getString("signName").orEmpty()
                    val timestamp = doc.getTimestamp("createdAt")
                        ?: doc.getTimestamp("timestamp")
                        ?: com.google.firebase.Timestamp.now()
                    TranslationHistoryEntry(
                        id = doc.id,
                        signId = doc.getString("signId") ?: text,
                        signName = text,
                        timestamp = timestamp,
                        confidence = doc.getDouble("confidence")?.toFloat() ?: 1.0f
                    )
                }
                completed(history)
            }
            .addOnFailureListener {
                completed(emptyList())
            }
    }
}

class DemoHistoryRepository : HistoryRepository {
    private val localHistory = mutableListOf<TranslationHistoryEntry>()

    override fun addEntry(signId: String, signName: String, confidence: Float) {
        localHistory.add(0, TranslationHistoryEntry(
            id = java.util.UUID.randomUUID().toString(),
            signId = signId,
            signName = signName,
            timestamp = com.google.firebase.Timestamp.now(),
            confidence = confidence
        ))
        if (localHistory.size > 50) localHistory.removeAt(localHistory.lastIndex)
    }

    override fun getHistory(completed: (List<TranslationHistoryEntry>) -> Unit) {
        completed(localHistory)
    }
}
