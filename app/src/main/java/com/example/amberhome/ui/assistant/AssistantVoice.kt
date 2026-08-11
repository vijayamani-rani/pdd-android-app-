package com.example.amberhome.ui.assistant

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class AssistantVoice(context: Context) : TextToSpeech.OnInitListener {
    private var engine: TextToSpeech? =
        TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pendingLine: String? = null

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        ready = true
        engine?.language = Locale.getDefault()
        engine?.setPitch(1.02f)
        engine?.setSpeechRate(.94f)
        pendingLine?.let {
            pendingLine = null
            speak(it)
        }
    }

    fun speak(text: String?) {
        if (text.isNullOrBlank()) return
        if (!ready) {
            pendingLine = text
            return
        }
        engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "signspeak_hologram")
    }

    fun stop() {
        pendingLine = null
        engine?.stop()
    }

    fun close() {
        stop()
        engine?.shutdown()
        engine = null
        ready = false
    }
}

@Composable
fun rememberAssistantVoice(): AssistantVoice {
    val context = LocalContext.current
    val voice = remember { AssistantVoice(context) }
    DisposableEffect(voice) {
        onDispose { voice.close() }
    }
    return voice
}
