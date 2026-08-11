package com.example.amberhome.domain.assistant

enum class HologramPhase {
    WELCOME,
    CAMERA_READY,
    WAITING,
    HAND_DETECTED,
    RECOGNIZING,
    SUCCESS,
    SPEAKING,
    READY,
    ERROR
}

data class AssistantLine(
    val text: String,
    val voice: String? = null
)

object HologramAssistantScript {
    val welcome = AssistantLine(
        text = "Welcome! I'm ready to help you communicate.",
        voice = "Hello! I'm ready whenever you are."
    )

    val cameraReady = AssistantLine(
        text = "Camera ready. Show your hand sign.",
        voice = "The camera is ready. Please show your sign."
    )

    val waiting = AssistantLine(text = "Waiting for your sign...")

    val handDetected = AssistantLine(
        text = "Hand detected.",
        voice = "I can see your hand."
    )

    val recognizing = AssistantLine(
        text = "Understanding your gesture...",
        voice = "Please wait while I understand your message."
    )

    val success = AssistantLine(
        text = "Sign recognized successfully.",
        voice = "I understood your message."
    )

    val ready = AssistantLine(
        text = "Ready for your next sign.",
        voice = "I'm ready for your next message."
    )

    val error = AssistantLine(
        text = "Sign not recognized.",
        voice = "I'm sorry, I couldn't understand that sign. Please try again."
    )

    fun recognitionResult(recognizedSentence: String): AssistantLine {
        val normalized = recognizedSentence.trim()
            .lowercase()
            .trimEnd('.', '!', '?')

        return when (normalized) {
            "help", "help me" -> AssistantLine(
                text = "Help me.",
                voice = "I understand that you need help."
            )
            "hospital", "i need a hospital" -> AssistantLine(
                text = "Please take me to the hospital.",
                voice = "I understand you need a hospital."
            )
            "food", "i need food" -> AssistantLine(
                text = "I need food.",
                voice = "You need food."
            )
            "medicine", "i need medicine", "i need my medicine" -> AssistantLine(
                text = "I need my medicine.",
                voice = "You need medicine."
            )
            "water", "i need water" -> AssistantLine(
                text = "I need water.",
                voice = "You need water."
            )
            else -> AssistantLine(
                text = recognizedSentence.trim().ensureSentence(),
                voice = recognizedSentence.trim().ensureSentence()
            )
        }
    }

    private fun String.ensureSentence(): String {
        if (isBlank()) return ""
        val sentence = replaceFirstChar { it.uppercase() }
        return if (sentence.last() in ".!?") sentence else "$sentence."
    }
}
