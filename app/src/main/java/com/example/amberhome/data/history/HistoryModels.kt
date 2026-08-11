package com.example.amberhome.data.history

import com.google.firebase.Timestamp

data class TranslationHistoryEntry(
    val id: String = "",
    val signId: String = "",
    val signName: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val confidence: Float = 0f
)
