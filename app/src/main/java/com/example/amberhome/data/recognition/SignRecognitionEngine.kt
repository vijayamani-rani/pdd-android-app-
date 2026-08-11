package com.example.amberhome.data.recognition

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.gesturerecognizer.GestureRecognizer

data class RecognitionObservation(
    val handDetected: Boolean,
    val modelGesture: String? = null,
    val signName: String? = null,
    val confidence: Float = 0f
)

interface SignRecognitionEngine : AutoCloseable {
    fun analyze(image: ImageProxy): RecognitionObservation
}

/**
 * Offline starter recognition brain.
 *
 * The bundled MediaPipe model provides hand landmarks and a small set of
 * generic gestures. Replace MODEL_ASSET with an ISL-trained MediaPipe task to
 * expand the vocabulary without changing CameraX or the Sign AI UI.
 */
class MediaPipeSignRecognitionEngine(context: Context) : SignRecognitionEngine {
    private val recognizer: GestureRecognizer

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath(MODEL_ASSET)
            .build()
        val options = GestureRecognizer.GestureRecognizerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.IMAGE)
            .setNumHands(1)
            .setMinHandDetectionConfidence(.55f)
            .setMinHandPresenceConfidence(.55f)
            .setMinTrackingConfidence(.55f)
            .build()
        recognizer = GestureRecognizer.createFromOptions(context, options)
    }

    override fun analyze(image: ImageProxy): RecognitionObservation {
        val rawBitmap = image.toBitmap()
        val rotationDegrees = image.imageInfo.rotationDegrees
        val bitmap = if (rotationDegrees != 0) {
            val rotated = rawBitmap.rotate(rotationDegrees)
            rawBitmap.recycle()
            rotated
        } else {
            rawBitmap
        }

        try {
            val result = BitmapImageBuilder(bitmap).build().use { mpImage ->
                recognizer.recognize(mpImage)
            }
            val category = result.gestures()
                .firstOrNull()
                ?.firstOrNull()
            val modelGesture = category?.categoryName()
                ?.takeUnless { it == "None" || it.isBlank() }
            val confidence = category?.score() ?: 0f
            return RecognitionObservation(
                handDetected = result.landmarks().isNotEmpty(),
                modelGesture = modelGesture,
                signName = modelGesture?.let(StarterGestureVocabulary::toSignName),
                confidence = confidence
            )
        } finally {
            bitmap.recycle()
        }
    }

    override fun close() {
        recognizer.close()
    }

    private fun Bitmap.rotate(degrees: Int): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }

    private companion object {
        const val MODEL_ASSET = "gesture_recognizer.task"
    }
}

object StarterGestureVocabulary {
    fun toSignName(modelGesture: String): String? = when (modelGesture) {
        "Open_Palm" -> "Hello"
        "Closed_Fist" -> "Stop"
        "Thumb_Up" -> "Yes"
        "Thumb_Down" -> "No"
        "Pointing_Up" -> "One"
        "Victory" -> "Two"
        "ILoveYou" -> "Love"
        else -> null
    }
}
