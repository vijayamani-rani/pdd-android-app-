package com.example.amberhome.ui.recognition

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.amberhome.data.recognition.MediaPipeSignRecognitionEngine
import com.example.amberhome.data.recognition.RecognitionObservation
import java.util.concurrent.Executors

@Composable
fun LiveSignCamera(
    active: Boolean,
    modifier: Modifier = Modifier,
    onObservation: (RecognitionObservation) -> Unit,
    onSignRecognized: (String, Float) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraPermission = granted
        if (!granted) onError("Camera permission is required for sign recognition.")
    }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }
    val stabilizer = remember { GestureStabilizer() }
    val recognitionEngine = remember {
        runCatching { MediaPipeSignRecognitionEngine(context) }
            .onFailure {
                onError("The on-device recognition model could not start.")
            }
            .getOrNull()
    }

    LaunchedEffect(active) {
        if (active && !cameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(active, cameraPermission, lifecycleOwner) {
        var provider: ProcessCameraProvider? = null
        if (active && cameraPermission && recognitionEngine != null) {
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener(
                {
                    runCatching {
                        provider = providerFuture.get()
                        var lastInferenceAt = 0L
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                            )
                            .build()
                            .also { useCase ->
                                useCase.setAnalyzer(analysisExecutor) { image ->
                                    val now = SystemClock.elapsedRealtime()
                                    if (now - lastInferenceAt < INFERENCE_INTERVAL_MS) {
                                        image.close()
                                        return@setAnalyzer
                                    }
                                    lastInferenceAt = now
                                    try {
                                        val observation =
                                            recognitionEngine.analyze(image)
                                        mainExecutor.execute {
                                            onObservation(observation)
                                        }
                                        stabilizer.accept(observation)?.let { stable ->
                                            mainExecutor.execute {
                                                onSignRecognized(
                                                    stable.signName.orEmpty(),
                                                    stable.confidence
                                                )
                                            }
                                        }
                                    } catch (_: Exception) {
                                        mainExecutor.execute {
                                            onError("Recognition paused. Please try again.")
                                        }
                                    } finally {
                                        image.close()
                                    }
                                }
                            }
                        provider?.unbindAll()
                        provider?.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            analysis
                        )
                    }.onFailure {
                        onError("The camera could not start on this device.")
                    }
                },
                mainExecutor
            )
        }

        onDispose {
            provider?.unbindAll()
            stabilizer.reset()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
            recognitionEngine?.close()
        }
    }

    Box(
        modifier = modifier
            .background(Color(0xFF080A0E), RoundedCornerShape(34.dp))
            .border(
                1.dp,
                Color.White.copy(alpha = .16f),
                RoundedCornerShape(34.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (active && cameraPermission && recognitionEngine != null) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (!cameraPermission) "Camera permission needed"
                    else "Camera paused",
                    color = Color.White,
                    fontSize = 15.sp
                )
                if (!cameraPermission) {
                    Text(
                        "Allow camera",
                        color = Color(0xFF55DDD3),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .clickable {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

private const val INFERENCE_INTERVAL_MS = 100L

private class GestureStabilizer {
    private var candidate: String? = null
    private var consecutiveFrames = 0
    private var lastEmissionAt = 0L
    private var lastAnalysisAt = 0L

    fun accept(observation: RecognitionObservation): RecognitionObservation? {
        val now = SystemClock.elapsedRealtime()
        if (now - lastAnalysisAt < ANALYSIS_INTERVAL_MS) return null
        lastAnalysisAt = now

        val current = observation.signName
        if (current == null || observation.confidence < MIN_CONFIDENCE) {
            candidate = null
            consecutiveFrames = 0
            return null
        }
        if (current == candidate) {
            consecutiveFrames++
        } else {
            candidate = current
            consecutiveFrames = 1
        }
        if (
            consecutiveFrames >= REQUIRED_STABLE_FRAMES &&
            now - lastEmissionAt >= EMISSION_COOLDOWN_MS
        ) {
            lastEmissionAt = now
            consecutiveFrames = 0
            return observation
        }
        return null
    }

    fun reset() {
        candidate = null
        consecutiveFrames = 0
        lastEmissionAt = 0L
        lastAnalysisAt = 0L
    }

    private companion object {
        const val MIN_CONFIDENCE = .50f
        const val REQUIRED_STABLE_FRAMES = 2
        const val ANALYSIS_INTERVAL_MS = 0L
        const val EMISSION_COOLDOWN_MS = 2000L
    }
}
