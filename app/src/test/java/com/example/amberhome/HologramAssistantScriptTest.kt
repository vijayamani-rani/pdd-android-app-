package com.example.amberhome

import com.example.amberhome.domain.assistant.HologramAssistantScript
import org.junit.Assert.assertEquals
import org.junit.Test

class HologramAssistantScriptTest {

    @Test
    fun recognitionResult_normalizesKeywords() {
        val helpResult = HologramAssistantScript.recognitionResult("help")
        assertEquals("Help me.", helpResult.text)
        assertEquals("I understand that you need help.", helpResult.voice)

        val waterResult = HologramAssistantScript.recognitionResult("I need water")
        assertEquals("I need water.", waterResult.text)
        assertEquals("You need water.", waterResult.voice)
    }

    @Test
    fun recognitionResult_formatsCustomSentences() {
        val result = HologramAssistantScript.recognitionResult("good morning")
        assertEquals("Good morning.", result.text)
        assertEquals("Good morning.", result.voice)
    }
}
