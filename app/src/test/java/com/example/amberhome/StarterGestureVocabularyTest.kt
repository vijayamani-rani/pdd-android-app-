package com.example.amberhome

import com.example.amberhome.data.recognition.StarterGestureVocabulary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StarterGestureVocabularyTest {

    @Test
    fun toSignName_mapsKnownGesturesCorrectly() {
        assertEquals("Hello", StarterGestureVocabulary.toSignName("Open_Palm"))
        assertEquals("Stop", StarterGestureVocabulary.toSignName("Closed_Fist"))
        assertEquals("Yes", StarterGestureVocabulary.toSignName("Thumb_Up"))
        assertEquals("No", StarterGestureVocabulary.toSignName("Thumb_Down"))
        assertEquals("One", StarterGestureVocabulary.toSignName("Pointing_Up"))
        assertEquals("Two", StarterGestureVocabulary.toSignName("Victory"))
        assertEquals("Love", StarterGestureVocabulary.toSignName("ILoveYou"))
    }

    @Test
    fun toSignName_returnsNullForUnknownGesture() {
        assertNull(StarterGestureVocabulary.toSignName("UnknownGesture"))
        assertNull(StarterGestureVocabulary.toSignName(""))
    }
}
