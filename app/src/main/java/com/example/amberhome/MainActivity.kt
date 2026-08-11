package com.example.amberhome

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.amberhome.data.auth.AuthGateway
import com.example.amberhome.data.auth.DemoAuthStore
import com.example.amberhome.data.auth.FirebaseAuthStore
import com.example.amberhome.data.history.DemoHistoryRepository
import com.example.amberhome.data.history.FirestoreHistoryRepository
import com.example.amberhome.data.history.HistoryRepository
import com.example.amberhome.data.history.TranslationHistoryEntry
import com.example.amberhome.data.profile.ProfilePhotoStore
import com.example.amberhome.data.profile.UserProfileDetailsStore
import com.example.amberhome.data.sign.LocalSignRepository
import com.example.amberhome.data.sign.SignRepository
import com.example.amberhome.domain.assistant.HologramAssistantScript
import com.example.amberhome.domain.assistant.HologramPhase
import com.example.amberhome.ui.assistant.rememberAssistantVoice
import com.example.amberhome.ui.recognition.LiveSignCamera
import com.example.amberhome.ui.saved.SavedSignsScreen
import com.example.amberhome.ui.signlibrary.SignLanguageLibraryRoute
import com.example.amberhome.ui.signlibrary.SignLanguageSelectionScreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.speech.RecognizerIntent
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.example.amberhome.domain.assistant.AssistantLine
import com.example.amberhome.domain.sign.SignEntry

private val Cream = Color(0xFFFFF8ED)
private val Amber = Color(0xFFFF7A31)
private val Coral = Color(0xFFFFA071)
private val Ink = Color(0xFF27130D)
private val Glass = Color(0x24FFFFFF)
private val GlassBorder = Color(0x40FFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val auth: AuthGateway = if (BuildConfig.FIREBASE_ENABLED) {
            FirebaseAuthStore()
        } else {
            DemoAuthStore(this)
        }
        val history: HistoryRepository = if (BuildConfig.FIREBASE_ENABLED) {
            FirestoreHistoryRepository(true)
        } else {
            DemoHistoryRepository()
        }
        val signRepository: SignRepository = LocalSignRepository(this, BuildConfig.FIREBASE_ENABLED)
        val profilePhotoStore = ProfilePhotoStore(this)
        setContent {
            AmberTheme {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                var loggedIn by remember { mutableStateOf(auth.isSignedIn()) }
                var currentUser by remember { mutableStateOf(auth.currentUserName()) }
                var currentEmail by remember { mutableStateOf(auth.currentUserEmail()) }
                var profilePhotoUri by remember {
                    mutableStateOf(profilePhotoStore.load())
                }

                LaunchedEffect(loggedIn) {
                    if (loggedIn) {
                        signRepository.refresh()
                    }
                }

                LaunchedEffect(Unit) {
                    delay(1000)
                    showSplash = false
                }

                AnimatedContent(targetState = showSplash, label = "app launch") { splash ->
                    if (splash) {
                        SignSpeakSplash()
                    } else {
                        AnimatedContent(targetState = loggedIn, label = "session") { active ->
                            if (active) {
                                HomeScreen(
                                    name = currentUser.ifBlank { "Robbie" },
                                    email = currentEmail,
                                    profilePhotoUri = profilePhotoUri,
                                    firebaseEnabled = BuildConfig.FIREBASE_ENABLED,
                                    historyRepository = history,
                                    signRepository = signRepository,
                                    onProfilePhotoChanged = { uri ->
                                        profilePhotoUri = uri
                                        profilePhotoStore.save(uri)
                                    },
                                    onLogout = {
                                        auth.logout()
                                        loggedIn = false
                                    }
                                )
                            } else {
                                LoginScreen(
                                    firebaseEnabled = BuildConfig.FIREBASE_ENABLED,
                                    onSignIn = { email, password, callback ->
                                        auth.signIn(email, password) { result ->
                                            if (result == null) {
                                                currentUser = auth.currentUserName()
                                                currentEmail = auth.currentUserEmail()
                                                loggedIn = true
                                            }
                                            callback(result)
                                        }
                                    },
                                    onRegister = { name, email, password, callback ->
                                        auth.register(name, email, password) { result ->
                                            if (result == null) {
                                                currentUser = name.trim()
                                                currentEmail = email.trim().lowercase()
                                                loggedIn = true
                                            }
                                            callback(result)
                                        }
                                    },
                                    onResetPassword = { email, newPassword, callback ->
                                        auth.resetPassword(email, newPassword, callback)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignSpeakSplash() {
    val motion = rememberInfiniteTransition(label = "splash motion")
    var beginLoading by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { beginLoading = true }
    val loading by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (beginLoading) 1f else 0f,
        animationSpec = tween(2250, easing = FastOutSlowInEasing),
        label = "splash loading progress"
    )
    val pulse by motion.animateFloat(
        initialValue = .97f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo pulse"
    )
    val orbit by motion.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(5200)),
        label = "logo orbit"
    )
    val scan by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing)
        ),
        label = "hologram scan"
    )
    val wave by motion.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(animation = tween(1100)),
        label = "voice wave"
    )

    AmberBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 54.dp)
                    .background(
                        Color.Black.copy(alpha = .36f),
                        RoundedCornerShape(50)
                    )
                    .border(
                        1.dp,
                        Color(0xFF55DDD3).copy(alpha = .28f),
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 15.dp, vertical = 8.dp)
            ) {
                Text(
                    "PRIVATE  •  ON-DEVICE AI",
                    color = Color(0xFF91EEE7),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 280.dp, height = 300.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .shadow(
                            34.dp,
                            RoundedCornerShape(56.dp),
                            ambientColor = Color(0xFF3FD6C9)
                        )
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xD9141A21),
                                    Color(0xEA070A0E)
                                )
                            ),
                            RoundedCornerShape(56.dp)
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = .42f),
                                    Color(0xFF55DDD3).copy(alpha = .18f),
                                    Color(0xFFFF9955).copy(alpha = .28f)
                                )
                            ),
                            RoundedCornerShape(56.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .graphicsLayer { rotationZ = orbit },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            listOf(.46f, .36f, .27f).forEachIndexed { index, radius ->
                                drawCircle(
                                    color = if (index % 2 == 0) {
                                        Color(0xFF55DDD3).copy(alpha = .24f - index * .04f)
                                    } else {
                                        Color(0xFFFF9955).copy(alpha = .22f)
                                    },
                                    radius = size.minDimension * radius,
                                    style = Stroke(width = (1.2f - index * .2f).dp.toPx())
                                )
                            }
                            drawCircle(
                                color = Color(0xFFFF9955),
                                radius = 4.5.dp.toPx(),
                                center = Offset(size.width * .94f, center.y)
                            )
                            drawCircle(
                                color = Color(0xFF55DDD3),
                                radius = 3.dp.toPx(),
                                center = Offset(size.width * .20f, size.height * .18f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .shadow(30.dp, CircleShape, ambientColor = Color(0xFF596BFF))
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFF253140),
                                        Color(0xFF080C12)
                                    )
                                ),
                                CircleShape
                            )
                            .border(
                                1.dp,
                                Color.White.copy(alpha = .38f),
                                CircleShape
                            )
                            .padding(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.signspeak_logo),
                            contentDescription = "SignSpeak AI",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        Canvas(Modifier.fillMaxSize()) {
                            val y = size.height * (.15f + scan * .70f)
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xFF8FFFF5),
                                        Color.Transparent
                                    )
                                ),
                                start = Offset(size.width * .10f, y),
                                end = Offset(size.width * .90f, y),
                                strokeWidth = 1.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 25.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        repeat(9) { index ->
                            val amplitude = (
                                kotlin.math.sin(wave + index * .75f) + 1f
                            ) / 2f
                            Box(
                                Modifier
                                    .width(3.dp)
                                    .height((8f + amplitude * 18f).dp)
                                    .background(
                                        if (index < 5) Color(0xFF55DDD3)
                                        else Color(0xFFFF9955),
                                        RoundedCornerShape(50)
                                    )
                            )
                        }
                    }
                }

                Text(
                    "SignSpeak",
                    color = Cream,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-.8).sp,
                    modifier = Modifier.padding(top = 28.dp)
                )
                Text(
                    "AI",
                    color = Color(0xFFFFA06B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 5.sp,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Text(
                    "Giving every gesture a voice.",
                    color = Cream.copy(alpha = .68f),
                    fontSize = 14.sp,
                    letterSpacing = .4.sp,
                    modifier = Modifier.padding(top = 15.dp)
                )

                Box(
                    Modifier
                        .padding(top = 30.dp)
                        .width(210.dp)
                        .height(5.dp)
                        .background(
                            Color.White.copy(alpha = .13f),
                            RoundedCornerShape(50)
                        )
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(loading)
                            .height(4.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF3FD6C9), Color(0xFFFF943F))
                                ),
                                RoundedCornerShape(50)
                            )
                    )
                }
                Text(
                    when {
                        loading < .34f -> "Initializing visual intelligence"
                        loading < .72f -> "Preparing gesture recognition"
                        else -> "Ready to communicate"
                    },
                    color = Color(0xFF9AECE6),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = .6.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Text(
                "INDIAN SIGN LANGUAGE  •  OFFLINE READY",
                color = Cream.copy(alpha = .36f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 34.dp)
            )
            Canvas(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
                    .width(34.dp)
                    .height(2.dp)
            ) {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF55DDD3), Color(0xFFFF9955))
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = size.height,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun AmberTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Amber,
            secondary = Coral,
            background = Ink,
            surface = Color(0xFF38221B),
            onPrimary = Color.White,
            onBackground = Cream,
            onSurface = Cream
        ),
        content = content
    )
}

@Composable
private fun LoginScreen(
    firebaseEnabled: Boolean,
    onSignIn: (String, String, (String?) -> Unit) -> Unit,
    onRegister: (String, String, String, (String?) -> Unit) -> Unit,
    onResetPassword: (String, String?, (String?) -> Unit) -> Unit
) {
    var registerMode by rememberSaveable { mutableStateOf(false) }
    var resetMode by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        isLoading = true
        val completed: (String?) -> Unit = { result ->
            isLoading = false
            message = result ?: if (resetMode) {
                if (firebaseEnabled) {
                    "Password reset email sent. Check your inbox and spam folder."
                } else {
                    "Password updated. Return to sign in with your new password."
                }
            } else {
                null
            }
        }
        when {
            resetMode -> onResetPassword(
                email,
                password.takeIf { !firebaseEnabled },
                completed
            )
            registerMode -> onRegister(name, email, password, completed)
            else -> onSignIn(email, password, completed)
        }
    }

    AmberBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))
            BrandMark()
            Spacer(Modifier.height(22.dp))
            Text(
                text = when {
                    resetMode -> "Recover access"
                    registerMode -> "Create your account"
                    else -> "Welcome back"
                },
                color = Cream,
                fontSize = 34.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-0.7).sp
            )
            Text(
                text = when {
                    resetMode && firebaseEnabled -> "We’ll email you a secure password-reset link"
                    resetMode -> "Set a new password for your on-device account"
                    registerMode -> "Set up your secure SignSpeak profile"
                    else -> "Sign in to continue with SignSpeak AI"
                },
                color = Cream.copy(alpha = .68f),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 7.dp, bottom = 26.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(28.dp, RoundedCornerShape(34.dp), ambientColor = Color.Black)
                    .border(1.dp, GlassBorder, RoundedCornerShape(34.dp))
                    .animateContentSize(),
                colors = CardDefaults.cardColors(containerColor = Glass),
                shape = RoundedCornerShape(34.dp)
            ) {
                Column(Modifier.padding(horizontal = 22.dp, vertical = 24.dp)) {
                    if (resetMode) {
                        TextButton(
                            onClick = {
                                resetMode = false
                                password = ""
                                message = null
                            }
                        ) {
                            Text("← Back to sign in", color = Color(0xFF75E4DC))
                        }
                    } else {
                        ModeTabs(
                            registerMode = registerMode,
                            onChange = {
                                registerMode = it
                                password = ""
                                message = null
                            }
                        )
                    }
                    Spacer(Modifier.height(22.dp))

                    if (registerMode && !resetMode) {
                        LoginField(
                            value = name,
                            onValueChange = { name = it; message = null },
                            label = "Your name",
                            leading = "⌂",
                            imeAction = ImeAction.Next
                        )
                        Spacer(Modifier.height(13.dp))
                    }
                    LoginField(
                        value = email,
                        onValueChange = { email = it.trim(); message = null },
                        label = "Email address",
                        leading = "@",
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                    if (!resetMode || !firebaseEnabled) {
                        Spacer(Modifier.height(13.dp))
                        LoginField(
                            value = password,
                            onValueChange = { password = it; message = null },
                            label = if (resetMode) "New password" else "Password",
                            leading = "●",
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailing = if (passwordVisible) "Hide" else "Show",
                            onTrailingClick = { passwordVisible = !passwordVisible },
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            onDone = {
                                if (!isLoading) submit()
                            }
                        )
                    }

                    if (!registerMode && !resetMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = {
                                resetMode = true
                                password = ""
                                message = null
                            }) {
                                Text("Forgot password?", color = Coral, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Spacer(Modifier.height(18.dp))
                    }

                    message?.let {
                        val positive = it.startsWith("Account created") ||
                            it.startsWith("Password reset") ||
                            it.startsWith("Password updated")
                        Text(
                            text = it,
                            color = if (positive) Color(0xFFC6F4D6) else Color(0xFFFFC2B7),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 5.dp)
                        )
                    }

                    Button(
                        onClick = { submit() },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .padding(top = 5.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cream)
                    ) {
                        Text(
                            if (isLoading) "Please wait…"
                            else if (resetMode && firebaseEnabled) "Send reset email"
                            else if (resetMode) "Update password"
                            else if (registerMode) "Create account" else "Enter my home",
                            color = Ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text("  →", color = Amber, fontSize = 20.sp)
                    }
                }
            }

            Text(
                text = if (firebaseEnabled) {
                    "Secured by Firebase Authentication"
                } else {
                    "On-device account · password recovery works locally"
                },
                color = Cream.copy(alpha = .45f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 22.dp)
            )
        }
    }
}

@Composable
private fun ModeTabs(registerMode: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = .16f), RoundedCornerShape(18.dp))
            .padding(4.dp)
    ) {
        listOf(false to "Sign in", true to "Register").forEach { (mode, label) ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (registerMode == mode) Cream else Color.Transparent)
                    .clickable { onChange(mode) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (registerMode == mode) Ink else Cream.copy(alpha = .65f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leading: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    onDone: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        leadingIcon = { Text(leading, color = Coral, fontWeight = FontWeight.Bold) },
        trailingIcon = trailing?.let {
            {
                Text(
                    text = it,
                    color = Cream.copy(alpha = .66f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTrailingClick?.invoke() }
                        .padding(6.dp)
                )
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream,
            unfocusedTextColor = Cream,
            focusedBorderColor = Coral,
            unfocusedBorderColor = Color.White.copy(alpha = .20f),
            focusedLabelColor = Coral,
            unfocusedLabelColor = Cream.copy(alpha = .55f),
            cursorColor = Coral,
            focusedContainerColor = Color.Black.copy(alpha = .13f),
            unfocusedContainerColor = Color.Black.copy(alpha = .10f)
        )
    )
}

@Composable
private fun BrandMark() {
    Box(
        Modifier
            .size(82.dp)
            .shadow(24.dp, CircleShape, ambientColor = Color(0xFF6A62FF))
            .background(Color(0xFF160F18), CircleShape)
            .border(1.dp, Color(0xFF8F79FF).copy(alpha = .55f), CircleShape)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.signspeak_logo),
            contentDescription = "SignSpeak AI logo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

enum class SignAiMode {
    SIGN_TO_SPEECH,
    SPEECH_TO_SIGN
}

@Composable
private fun HomeScreen(
    name: String,
    email: String,
    profilePhotoUri: String?,
    firebaseEnabled: Boolean,
    historyRepository: HistoryRepository,
    signRepository: SignRepository,
    onProfilePhotoChanged: (String?) -> Unit,
    onLogout: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf("HOME") }
    var signAiMode by rememberSaveable { mutableStateOf(SignAiMode.SIGN_TO_SPEECH) }

    AmberBackground {
        Box(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            AnimatedContent(
                targetState = activeTab,
                label = "main screen",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    "HOME" -> HomeContent(
                        name,
                        profilePhotoUri,
                        onStartRecognition = {
                            signAiMode = SignAiMode.SIGN_TO_SPEECH
                            activeTab = "SIGN AI"
                        },
                        onStartTranslation = {
                            signAiMode = SignAiMode.SPEECH_TO_SIGN
                            activeTab = "SIGN AI"
                        },
                        onOpenLibrary = { activeTab = "LIBRARY" },
                        onProfile = { activeTab = "PROFILE" }
                    )
                    "SIGN AI" -> SignAiContent(
                        name,
                        profilePhotoUri,
                        mode = signAiMode,
                        historyRepository = historyRepository,
                        signRepository = signRepository,
                        onProfile = { activeTab = "PROFILE" }
                    )
                    "LIBRARY" -> SignLanguageSelectionScreen(
                        firebaseEnabled = firebaseEnabled,
                        onBack = { activeTab = "HOME" },
                        onOpenIndianLibrary = { activeTab = "ISL_LIBRARY" }
                    )
                    "ISL_LIBRARY" -> SignLanguageLibraryRoute(
                        firebaseEnabled = firebaseEnabled,
                        onBack = { activeTab = "LIBRARY" }
                    )
                    "HISTORY" -> HistoryContent(
                        name = name,
                        profilePhotoUri = profilePhotoUri,
                        historyRepository = historyRepository,
                        onProfile = { activeTab = "PROFILE" }
                    )
                    "SAVED" -> SavedSignsScreen(
                        firebaseEnabled = firebaseEnabled,
                        header = {
                            HomeHeader(
                                name = name,
                                profilePhotoUri = profilePhotoUri,
                                onProfile = { activeTab = "PROFILE" }
                            )
                        },
                        onBrowseLibrary = { activeTab = "LIBRARY" },
                        onPractice = {
                            signAiMode = SignAiMode.SIGN_TO_SPEECH
                            activeTab = "SIGN AI"
                        }
                    )
                    "PROFILE" -> ProfileContent(
                        name = name,
                        email = email,
                        profilePhotoUri = profilePhotoUri,
                        firebaseEnabled = firebaseEnabled,
                        onProfilePhotoChanged = onProfilePhotoChanged,
                        onLogout = onLogout
                    )
                    else -> EmptySection(
                        title = tab.lowercase().replaceFirstChar { it.uppercase() },
                        message = "This feature will be available in a future update.",
                        name = name,
                        profilePhotoUri = profilePhotoUri,
                        onProfile = { activeTab = "PROFILE" }
                    )
                }
            }

            BottomNavigation(
                activeTab = when (activeTab) {
                    "LIBRARY", "ISL_LIBRARY" -> "HOME"
                    else -> activeTab
                },
                onTabSelected = { activeTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun HomeContent(
    name: String,
    profilePhotoUri: String?,
    onStartRecognition: () -> Unit,
    onStartTranslation: () -> Unit,
    onOpenLibrary: () -> Unit,
    onProfile: () -> Unit
) {
    val capabilities = listOf(
        Capability("✋", "Sign to Speech or Text", "Synthesize voice and text from signs", Color(0xFFFFC680)),
        Capability("MIC", "Speech or Text to Sign", "Translate speech or text to signs", Color(0xFFFF8C55)),
        Capability("!", "Emergency", "Critical assistance", Color(0xFFFF766B)),
        Capability("文", "Language", "Global sign support", Color(0xFFFFB04A))
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 120.dp)
    ) {
        HomeHeader(
            name = name,
            profilePhotoUri = profilePhotoUri,
            onProfile = onProfile
        )
        Spacer(Modifier.height(28.dp))

        RecognitionLaunchCard(onStartRecognition = onStartRecognition)
        Spacer(Modifier.height(34.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Capabilities", color = Cream, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                "4 AVAILABLE",
                color = Coral,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = .7.sp
            )
        }
        Spacer(Modifier.height(20.dp))
        capabilities.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowItems.forEach { item ->
                    CapabilityCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = if (item.title == "Language") {
                            onOpenLibrary
                        } else if (item.title == "Sign to Speech or Text") {
                            onStartRecognition
                        } else if (item.title == "Speech or Text to Sign") {
                            onStartTranslation
                        } else {
                            {}
                        }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun RecognitionLaunchCard(
    onStartRecognition: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "recognition card pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "camera pulse"
    )
    val cyan = Color(0xFF55E5DD)
    val cardShape = RoundedCornerShape(40.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .shadow(28.dp, cardShape, ambientColor = Color.Black)
            .border(1.dp, GlassBorder, cardShape),
        colors = CardDefaults.cardColors(containerColor = Color(0x2BFFFFFF)),
        shape = cardShape
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x161DD8D0),
                            Color.Transparent,
                            Color(0x22FF7A31)
                        )
                    )
                )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val orbCenter = Offset(size.width * .5f, size.height * .39f)
                glow(
                    Offset(size.width * .17f, size.height * .12f),
                    size.width * .48f,
                    cyan.copy(alpha = .72f)
                )
                glow(
                    Offset(size.width * .86f, size.height * .75f),
                    size.width * .62f,
                    Amber.copy(alpha = .78f)
                )
                drawCircle(
                    color = cyan.copy(alpha = .10f - pulse * .035f),
                    radius = size.width * (.19f + pulse * .025f),
                    center = orbCenter,
                    style = Stroke(width = 1.2f)
                )
                drawCircle(
                    color = Cream.copy(alpha = .08f),
                    radius = size.width * .245f,
                    center = orbCenter,
                    style = Stroke(width = 1f)
                )
                drawLine(
                    color = cyan.copy(alpha = .18f),
                    start = Offset(size.width * .20f, orbCenter.y),
                    end = Offset(size.width * .80f, orbCenter.y),
                    strokeWidth = 1f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = .22f), RoundedCornerShape(50))
                            .border(
                                1.dp,
                                cyan.copy(alpha = .26f),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .shadow(8.dp, CircleShape, ambientColor = cyan)
                                .background(cyan, CircleShape)
                        )
                        Text(
                            "SIGN AI READY",
                            color = cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = .8.sp,
                            modifier = Modifier.padding(start = 7.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "PRIVATE",
                        color = Cream.copy(alpha = .54f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier.size(154.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size((132 + pulse * 6).dp)
                            .border(
                                1.dp,
                                cyan.copy(alpha = .16f + pulse * .10f),
                                CircleShape
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .shadow(30.dp, CircleShape, ambientColor = Amber)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF9C58), Amber)
                                ),
                                CircleShape
                            )
                            .border(1.dp, Cream.copy(alpha = .55f), CircleShape)
                            .clickable { onStartRecognition() },
                        contentAlignment = Alignment.Center
                    ) {
                        CameraGlyph(Color.White)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(25.dp)
                                .background(Color(0xFF181318), CircleShape)
                                .border(1.dp, cyan.copy(alpha = .65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "AI",
                                color = cyan,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    "Start Recognizing",
                    color = Cream,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Show your sign. SignSpeak will translate it\ninto a clear voice in real time.",
                    color = Cream.copy(alpha = .66f),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = 9.dp)
                )
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = .22f), RoundedCornerShape(18.dp))
                        .border(
                            1.dp,
                            Cream.copy(alpha = .09f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 15.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "CAMERA",
                        color = Coral,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .8.sp
                    )
                    Text("  •  ", color = Cream.copy(alpha = .30f), fontSize = 10.sp)
                    Text(
                        "ON-DEVICE AI",
                        color = cyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .8.sp
                    )
                    Text("  •  ", color = Cream.copy(alpha = .30f), fontSize = 10.sp)
                    Text(
                        "REAL-TIME",
                        color = Cream.copy(alpha = .62f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    name: String,
    profilePhotoUri: String?,
    onProfile: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .shadow(18.dp, CircleShape, ambientColor = Color(0xFF6D63FF))
                .background(Color(0xFF160F18), CircleShape)
                .border(1.dp, Color(0xFF8F79FF).copy(alpha = .55f), CircleShape)
                .padding(7.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.signspeak_logo),
                contentDescription = "SignSpeak AI",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        Column(Modifier.padding(start = 14.dp)) {
            Text(
                "SIGNSPEAK AI",
                color = Coral,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                "Good morning, $name",
                color = Cream,
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = .20f), CircleShape)
                .border(1.dp, GlassBorder, CircleShape)
                .clickable { onProfile() },
            contentAlignment = Alignment.Center
        ) {
            ProfileAvatar(
                name = name,
                profilePhotoUri = profilePhotoUri,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(9.dp)
                    .background(Amber, CircleShape)
            )
        }
    }
}

private data class Capability(
    val symbol: String,
    val title: String,
    val subtitle: String,
    val accent: Color
)

@Composable
private fun CapabilityCard(
    item: Capability,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .height(174.dp)
            .border(1.dp, GlassBorder, RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x24FFFFFF))
    ) {
        Column(Modifier.padding(20.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(16.dp, RoundedCornerShape(18.dp), ambientColor = item.accent)
                    .background(
                        Brush.linearGradient(listOf(item.accent, item.accent.copy(alpha = .65f))),
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    item.symbol,
                    color = Ink,
                    fontSize = if (item.symbol.length > 1) 11.sp else 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.weight(1f))
            Text(item.title, color = Cream, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                item.subtitle,
                color = Cream.copy(alpha = .55f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun CameraGlyph(color: Color) {
    Canvas(Modifier.size(40.dp)) {
        val stroke = size.width * .09f
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * .10f, size.height * .23f),
            size = androidx.compose.ui.geometry.Size(size.width * .58f, size.height * .55f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
        )
        val cameraLens = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * .70f, size.height * .40f)
            lineTo(size.width * .91f, size.height * .28f)
            lineTo(size.width * .91f, size.height * .73f)
            lineTo(size.width * .70f, size.height * .61f)
            close()
        }
        drawPath(cameraLens, color)
    }
}

@Composable
private fun SignAiContent(
    name: String,
    profilePhotoUri: String?,
    mode: SignAiMode,
    historyRepository: HistoryRepository,
    signRepository: SignRepository,
    onProfile: () -> Unit
) {
    val voice = rememberAssistantVoice()
    var phase by remember { mutableStateOf(HologramPhase.WELCOME) }
    var assistantLine by remember {
        mutableStateOf(HologramAssistantScript.welcome)
    }
    var cameraStarted by rememberSaveable { mutableStateOf(true) }
    var recognitionEvent by remember { mutableStateOf(0) }
    var pendingRecognition by remember { mutableStateOf<String?>(null) }
    var pendingConfidence by remember { mutableStateOf(0f) }
    var handVisible by remember { mutableStateOf(false) }
    var modelGesture by remember { mutableStateOf<String?>(null) }
    var modelConfidence by remember { mutableStateOf(0f) }
    var recognitionError by remember { mutableStateOf<String?>(null) }

    // Speech to Sign translation states
    var matchedSign by remember { mutableStateOf<SignEntry?>(null) }
    var translationText by remember { mutableStateOf("") }

    val handleTranslationInput: (String) -> Unit = { input ->
        val matched = signRepository.allSigns().firstOrNull {
            it.name.equals(input.trim(), ignoreCase = true) ||
            it.keywords.contains(input.trim().lowercase())
        }
        if (matched != null) {
            matchedSign = matched
            val detailSentence = "This is the sign for ${matched.name}. ${matched.meaning}"
            translationText = "${matched.name}: ${matched.meaning}"

            // Record usage
            val signId = matched.signId
            historyRepository.addEntry(signId, matched.name, 1f)
            signRepository.recordUse(signId)

            // Speak and update phase
            phase = HologramPhase.SPEAKING
            assistantLine = AssistantLine(
                text = translationText,
                voice = detailSentence
            )
            voice.speak(detailSentence)
        } else {
            matchedSign = null
            val errorMsg = "Sorry, I couldn't find the sign language translation for “$input”."
            translationText = errorMsg
            phase = HologramPhase.ERROR
            assistantLine = AssistantLine(
                text = errorMsg,
                voice = errorMsg
            )
            voice.speak(errorMsg)
        }
    }

    val voiceSearch = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spokenText = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        if (spokenText.isNotBlank()) {
            handleTranslationInput(spokenText)
        }
    }

    LaunchedEffect(Unit) {
        voice.speak(HologramAssistantScript.welcome.voice)
    }

    LaunchedEffect(cameraStarted) {
        if (mode == SignAiMode.SIGN_TO_SPEECH && cameraStarted) {
            phase = HologramPhase.CAMERA_READY
            assistantLine = HologramAssistantScript.cameraReady
            voice.speak(assistantLine.voice)
            delay(1900)
            phase = HologramPhase.WAITING
            assistantLine = HologramAssistantScript.waiting
            voice.stop()
        }
    }

    LaunchedEffect(recognitionEvent) {
        if (recognitionEvent == 0) return@LaunchedEffect

        phase = HologramPhase.HAND_DETECTED
        assistantLine = HologramAssistantScript.handDetected
        voice.speak(assistantLine.voice)
        delay(1100)

        phase = HologramPhase.RECOGNIZING
        assistantLine = HologramAssistantScript.recognizing
        voice.speak(assistantLine.voice)
        delay(1900)

        val result = pendingRecognition
        if (result == null) {
            phase = HologramPhase.ERROR
            assistantLine = HologramAssistantScript.error
            voice.speak(assistantLine.voice)
            delay(2900)
        } else {
            // Record to Firestore and Library stats
            val signId = "ISL-" + result.uppercase()
                .replace(Regex("[^A-Z0-9]+"), "-")
                .trim('-')
            historyRepository.addEntry(signId, result, pendingConfidence)
            signRepository.recordUse(signId)

            phase = HologramPhase.SUCCESS
            assistantLine = HologramAssistantScript.success
            voice.speak(assistantLine.voice)
            delay(1250)

            phase = HologramPhase.SPEAKING
            assistantLine = HologramAssistantScript.recognitionResult(result)
            voice.speak(assistantLine.voice)
            delay(maxOf(1800L, assistantLine.voice.orEmpty().length * 58L))
        }

        phase = HologramPhase.READY
        assistantLine = HologramAssistantScript.ready
        voice.speak(assistantLine.voice)
        delay(1900)

        phase = HologramPhase.WAITING
        assistantLine = HologramAssistantScript.waiting
        voice.stop()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 120.dp)
    ) {
        HomeHeader(
            name = name,
            profilePhotoUri = profilePhotoUri,
            onProfile = onProfile
        )
        Spacer(Modifier.height(26.dp))
        Text(
            if (mode == SignAiMode.SIGN_TO_SPEECH) "Sign AI" else "Speech to Sign",
            color = Cream,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            if (mode == SignAiMode.SIGN_TO_SPEECH) "Your visual sign-language assistant" else "Translate speech or text to sign language",
            color = Cream.copy(alpha = .60f),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp)
                .shadow(30.dp, RoundedCornerShape(40.dp), ambientColor = Color.Black)
                .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(40.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xE8080710)),
            shape = RoundedCornerShape(40.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (mode == SignAiMode.SIGN_TO_SPEECH) {
                    LiveSignCamera(
                        active = cameraStarted,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(40.dp)),
                        onObservation = { observation ->
                            handVisible = observation.handDetected
                            modelGesture = observation.modelGesture
                            modelConfidence = observation.confidence
                            if (observation.handDetected) recognitionError = null
                        },
                        onSignRecognized = { sign, confidence ->
                            if (
                                sign.isNotBlank() &&
                                phase == HologramPhase.WAITING
                            ) {
                                pendingRecognition = sign
                                pendingConfidence = confidence
                                recognitionEvent += 1
                            }
                        },
                        onError = { recognitionError = it }
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = .08f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = .88f)
                                )
                            )
                        )
                        drawRoundRect(
                            color = if (handVisible) {
                                Color(0xFF55DDD3).copy(alpha = .72f)
                            } else {
                                Color.White.copy(alpha = .22f)
                            },
                            topLeft = Offset(size.width * .10f, size.height * .15f),
                            size = androidx.compose.ui.geometry.Size(
                                size.width * .80f,
                                size.height * .53f
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                22.dp.toPx()
                            ),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                } else {
                    if (matchedSign != null) {
                        if (matchedSign?.imageUrl != null) {
                            AsyncImage(
                                model = matchedSign?.imageUrl,
                                contentDescription = matchedSign?.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(40.dp))
                                    .background(Color.Black.copy(alpha = 0.2f)),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(40.dp))
                                    .background(Color(0xFF0D0C16)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign image: ${matchedSign?.name}",
                                    color = Cream,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(40.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(0xFF1E1738),
                                            Color(0xFF09070F)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "Ready to Translate",
                                    color = Cream.copy(alpha = 0.6f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "Tap 'Speak or Type' below to begin",
                                    color = Cream.copy(alpha = 0.4f),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(18.dp)
                        .background(
                            Color.Black.copy(alpha = .58f),
                            RoundedCornerShape(50)
                        )
                        .border(
                            1.dp,
                            if (mode == SignAiMode.SIGN_TO_SPEECH && handVisible) Color(0xFF55DDD3).copy(alpha = .55f)
                            else Color.White.copy(alpha = .18f),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (mode == SignAiMode.SPEECH_TO_SIGN) "● TRANSLATION READY"
                        else if (handVisible) "● HAND DETECTED"
                        else "○ SHOW BOTH HANDS",
                        color = if (mode == SignAiMode.SPEECH_TO_SIGN || handVisible) Color(0xFF75E8DF)
                        else Color.White.copy(alpha = .68f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .7.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 4.dp)
                ) {
                    HologramOrb(phase, 116.dp)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Color.Black.copy(alpha = .58f),
                            RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (mode == SignAiMode.SPEECH_TO_SIGN) {
                            if (translationText.isNotBlank()) translationText else "Awaiting speech or text..."
                        } else {
                            recognitionError ?: assistantLine.text
                        },
                        color = Color(0xFFE8E6F5),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 25.dp)
                    )
                    Text(
                        if (mode == SignAiMode.SPEECH_TO_SIGN) {
                            if (matchedSign != null) "TRANSLATED SIGN" else "SPEECH OR TEXT TO SIGN"
                        } else {
                            when {
                                recognitionError != null -> "CAMERA STATUS"
                                modelGesture != null && modelConfidence > 0f ->
                                    "${modelGesture.orEmpty().replace('_', ' ')} · " +
                                        "${(modelConfidence * 100).toInt()}%"
                                else -> phase.name.replace('_', ' ')
                            }
                        },
                        color = if (mode == SignAiMode.SPEECH_TO_SIGN || handVisible) Color(0xFF75E8DF)
                        else Color.White.copy(alpha = .42f),
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }

        if (mode == SignAiMode.SIGN_TO_SPEECH) {
            Button(
                onClick = {
                    cameraStarted = !cameraStarted
                    if (!cameraStarted) {
                        voice.stop()
                        phase = HologramPhase.WELCOME
                        assistantLine = HologramAssistantScript.welcome
                        handVisible = false
                        modelGesture = null
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .padding(top = 14.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cream)
            ) {
                Text(
                    if (cameraStarted) "Stop camera" else "Start camera",
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "On-device recognition stays private and works offline. Keep your hand inside the guide.",
                color = Cream.copy(alpha = .48f),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            )
        } else {
            var showInputDialog by remember { mutableStateOf(false) }
            var textInput by remember { mutableStateOf("") }

            Button(
                onClick = { showInputDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .padding(top = 14.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Cream)
            ) {
                Text(
                    "Speak or Type",
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(16.dp))

            if (showInputDialog) {
                Dialog(onDismissRequest = { showInputDialog = false }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1C24))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Enter Word or Phrase",
                                color = Cream,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(
                                value = textInput,
                                onValueChange = { textInput = it },
                                placeholder = { Text("e.g. water, hello", color = Cream.copy(alpha = 0.4f)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Cream,
                                    unfocusedTextColor = Cream,
                                    focusedBorderColor = Coral,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a word")
                                        }
                                        voiceSearch.launch(intent)
                                        showInputDialog = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                                ) {
                                    Text("Voice", color = Cream)
                                }
                                Button(
                                    onClick = {
                                        if (textInput.isNotBlank()) {
                                            handleTranslationInput(textInput)
                                            textInput = ""
                                            showInputDialog = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Coral)
                                ) {
                                    Text("Translate", color = Ink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HologramOrb(
    phase: HologramPhase,
    diameter: androidx.compose.ui.unit.Dp = 250.dp
) {
    val transition = rememberInfiniteTransition(label = "hologram animation")
    val breath by transition.animateFloat(
        initialValue = .97f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hologram breath"
    )
    val wave by transition.animateFloat(
        initialValue = .35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(430, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speech wave"
    )
    val isDetecting = phase == HologramPhase.HAND_DETECTED ||
        phase == HologramPhase.RECOGNIZING
    val isSpeaking = phase != HologramPhase.WAITING
    val isBright = phase == HologramPhase.SUCCESS ||
        phase == HologramPhase.SPEAKING
    val detectingScale = if (isDetecting || isBright) 1.08f else 1f
    val tilt by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (phase == HologramPhase.ERROR) 8f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "hologram error tilt"
    )

    Box(
        modifier = Modifier
            .size(diameter)
            .graphicsLayer {
                scaleX = breath
                scaleY = breath
                rotationZ = tilt
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = center
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xFF7B5CE0).copy(alpha = if (isBright) .72f else .44f),
                        Color(0xFF3FD6C9).copy(alpha = if (isBright) .56f else .31f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * .48f
                ),
                radius = size.minDimension * .48f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(
                    alpha = if (isDetecting || isBright) .72f else .30f
                ),
                radius = size.minDimension * .35f * detectingScale,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        Color.White.copy(alpha = .43f),
                        Color(0xFF39264E),
                        Color(0xFF171122),
                        Color(0xFF3FD6C9).copy(alpha = .50f)
                    ),
                    center = Offset(size.width * .38f, size.height * .34f),
                    radius = size.minDimension * .38f
                ),
                radius = size.minDimension * .31f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = .16f),
                radius = size.minDimension * .31f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        if (isSpeaking) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(.45f, .78f, 1f, .70f, .40f).forEachIndexed { index, height ->
                    Box(
                        Modifier
                            .width(6.dp)
                            .height((36f * height * if (index % 2 == 0) wave else 1.25f - wave / 2).dp)
                            .background(Color(0xFFEFF2FF), RoundedCornerShape(6.dp))
                    )
                }
            }
        } else {
            val eyeHeight = 14.dp
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(2) {
                    Box(
                        Modifier
                            .width(9.dp)
                            .height(eyeHeight)
                            .background(Color(0xFFEFF2FF), RoundedCornerShape(8.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileContent(
    name: String,
    email: String,
    profilePhotoUri: String?,
    firebaseEnabled: Boolean,
    onProfilePhotoChanged: (String?) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val detailsStore = remember(firebaseEnabled) {
        UserProfileDetailsStore(context, firebaseEnabled)
    }
    var profileDetails by remember { mutableStateOf(detailsStore.load()) }
    var draftDetails by remember { mutableStateOf(profileDetails) }
    var editingDetails by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(detailsStore) {
        detailsStore.refresh { details, _ ->
            profileDetails = details
            if (!editingDetails) draftDetails = details
        }
    }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onProfilePhotoChanged(uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Your profile",
            color = Cream,
            fontSize = 31.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            "Account details and sign-in information",
            color = Cream.copy(alpha = .58f),
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(top = 7.dp, bottom = 30.dp)
        )

        Box(
            modifier = Modifier
                .size(104.dp)
                .shadow(28.dp, CircleShape, ambientColor = Color(0xFF7B5CE0))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF7B5CE0), Color(0xFF3FD6C9))
                    ),
                    CircleShape
                )
                .border(2.dp, Color.White.copy(alpha = .50f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            ProfileAvatar(
                name = name,
                profilePhotoUri = profilePhotoUri,
                modifier = Modifier.fillMaxSize(),
                fallbackFontSize = 39
            )
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .background(Color(0xFF56D58B), CircleShape)
                    .border(4.dp, Ink, CircleShape)
            )
        }
        Text(
            name.ifBlank { "SignSpeak user" },
            color = Cream,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 18.dp)
        )
        Text(
            email.ifBlank { "No email available" },
            color = Cream.copy(alpha = .60f),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 28.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlossyProfileAction(
                label = if (profilePhotoUri == null) "Upload photo" else "Change photo",
                symbol = "＋",
                colors = listOf(Color(0xFF43D9D0), Color(0xFF2875E8)),
                modifier = Modifier.weight(1f),
                onClick = { photoPicker.launch(arrayOf("image/*")) }
            )
            GlossyProfileAction(
                label = "Remove photo",
                symbol = "−",
                colors = listOf(Color(0xFFFFA06C), Color(0xFFD64F62)),
                modifier = Modifier.weight(1f),
                enabled = profilePhotoUri != null,
                onClick = { onProfilePhotoChanged(null) }
            )
        }
        Text(
            "Choose a profile picture from your device or restore your initials.",
            color = Cream.copy(alpha = .48f),
            fontSize = 11.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp, bottom = 20.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorder, RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0x24FFFFFF)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 8.dp)) {
                ProfileDetail("Display name", name.ifBlank { "Not set" })
                ProfileDetail("Email address", email.ifBlank { "Not available" })
                ProfileDetail(
                    "Account storage",
                    if (firebaseEnabled) "Firebase cloud account" else "On-device demo account"
                )
                ProfileDetail("Status", "Signed in")
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = .10f))
                )
                if (editingDetails) {
                    ProfileEditableField(
                        label = "Phone number",
                        value = draftDetails.phone,
                        onValueChange = {
                            draftDetails = draftDetails.copy(phone = it)
                        }
                    )
                    ProfileEditableField(
                        label = "Date of birth",
                        value = draftDetails.dateOfBirth,
                        onValueChange = {
                            draftDetails = draftDetails.copy(dateOfBirth = it)
                        }
                    )
                    ProfileEditableField(
                        label = "Location",
                        value = draftDetails.location,
                        onValueChange = {
                            draftDetails = draftDetails.copy(location = it)
                        }
                    )
                    ProfileEditableField(
                        label = "Communication preference",
                        value = draftDetails.communicationPreference,
                        onValueChange = {
                            draftDetails = draftDetails.copy(
                                communicationPreference = it
                            )
                        }
                    )
                    ProfileEditableField(
                        label = "Emergency contact",
                        value = draftDetails.emergencyContact,
                        onValueChange = {
                            draftDetails = draftDetails.copy(emergencyContact = it)
                        }
                    )
                    ProfileEditableField(
                        label = "About you",
                        value = draftDetails.bio,
                        onValueChange = {
                            draftDetails = draftDetails.copy(bio = it)
                        },
                        singleLine = false
                    )
                } else {
                    ProfileDetail(
                        "Phone number",
                        profileDetails.phone.ifBlank { "Add phone number" }
                    )
                    ProfileDetail(
                        "Date of birth",
                        profileDetails.dateOfBirth.ifBlank { "Add date of birth" }
                    )
                    ProfileDetail(
                        "Location",
                        profileDetails.location.ifBlank { "Add your location" }
                    )
                    ProfileDetail(
                        "Preferred sign language",
                        profileDetails.preferredSignLanguage
                    )
                    ProfileDetail(
                        "Communication preference",
                        profileDetails.communicationPreference.ifBlank {
                            "Sign language and text"
                        }
                    )
                    ProfileDetail(
                        "Emergency contact",
                        profileDetails.emergencyContact.ifBlank {
                            "Add emergency contact"
                        }
                    )
                    ProfileDetail(
                        "About",
                        profileDetails.bio.ifBlank { "Tell us about yourself" }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        if (editingDetails) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyProfileAction(
                    label = "Save details",
                    symbol = "✓",
                    colors = listOf(Color(0xFF43D9D0), Color(0xFF2875E8)),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        profileDetails = draftDetails
                        detailsStore.save(draftDetails)
                        editingDetails = false
                    }
                )
                GlossyProfileAction(
                    label = "Cancel",
                    symbol = "×",
                    colors = listOf(Color(0xFF6D6672), Color(0xFF3B363E)),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        draftDetails = profileDetails
                        editingDetails = false
                    }
                )
            }
        } else {
            GlossyProfileAction(
                label = "Edit profile details",
                symbol = "✎",
                colors = listOf(Color(0xFF7B5CE0), Color(0xFF3FD6C9)),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    profileDetails = detailsStore.load()
                    draftDetails = detailsStore.load()
                    editingDetails = true
                }
            )
        }

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(top = 14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFE2D7)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text("Sign out", color = Color(0xFF9C2E20), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ProfileEditableField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream,
            unfocusedTextColor = Cream,
            focusedBorderColor = Color(0xFF55DDD3),
            unfocusedBorderColor = Color.White.copy(alpha = .18f),
            focusedLabelColor = Color(0xFF55DDD3),
            unfocusedLabelColor = Cream.copy(alpha = .50f),
            cursorColor = Color(0xFF55DDD3),
            focusedContainerColor = Color.Black.copy(alpha = .18f),
            unfocusedContainerColor = Color.Black.copy(alpha = .12f)
        )
    )
}

@Composable
private fun ProfileDetail(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = Coral, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(
                value,
                color = Cream,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
        }
    }
}

@Composable
private fun GlossyProfileAction(
    label: String,
    symbol: String,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(58.dp)
            .graphicsLayer { alpha = if (enabled) 1f else .38f }
            .shadow(18.dp, RoundedCornerShape(20.dp), ambientColor = colors.first())
            .background(Brush.linearGradient(colors), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = .48f), RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = .34f), Color.Transparent)
                ),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * .55f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx())
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(symbol, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(
                label,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 7.dp)
            )
        }
    }
}

@Composable
private fun ProfileAvatar(
    name: String,
    profilePhotoUri: String?,
    modifier: Modifier = Modifier,
    fallbackFontSize: Int = 16
) {
    val context = LocalContext.current
    val bitmap: ImageBitmap? = remember(profilePhotoUri) {
        profilePhotoUri?.let { savedUri ->
            runCatching {
                MediaStore.Images.Media.getBitmap(
                    context.contentResolver,
                    android.net.Uri.parse(savedUri)
                ).asImageBitmap()
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier.clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "$name profile photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                name.take(1).uppercase().ifBlank { "U" },
                color = Cream,
                fontSize = fallbackFontSize.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun EmptySection(
    title: String,
    message: String,
    name: String,
    profilePhotoUri: String?,
    onProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 120.dp)
    ) {
        HomeHeader(name, profilePhotoUri, onProfile)
        Spacer(Modifier.height(44.dp))
        Text(title, color = Cream, fontSize = 31.sp, fontWeight = FontWeight.Bold)
        Text(
            message,
            color = Cream.copy(alpha = .58f),
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
private fun BottomNavigation(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("HOME", "HISTORY", "SIGN AI", "SAVED", "PROFILE")
    val pulseTransition = rememberInfiniteTransition(label = "active navigation pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = .18f,
        targetValue = .48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "active glow"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .height(76.dp)
    ) {
        val horizontalInset = 8.dp
        val indicatorSize = 58.dp
        val cellWidth = (maxWidth - horizontalInset * 2) / tabs.size
        val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
        val targetX = horizontalInset +
            cellWidth * selectedIndex +
            (cellWidth - indicatorSize) / 2
        val indicatorX by animateDpAsState(
            targetValue = targetX,
            animationSpec = tween(520, easing = FastOutSlowInEasing),
            label = "navigation spotlight position"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(28.dp, RoundedCornerShape(38.dp), ambientColor = Color.Black)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xE64B3027),
                            Color(0xF22C1B1B),
                            Color(0xE64B3027)
                        )
                    ),
                    RoundedCornerShape(38.dp)
                )
                .border(1.dp, Cream.copy(alpha = .16f), RoundedCornerShape(38.dp))
        ) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .align(Alignment.CenterStart)
                    .size(indicatorSize)
                    .graphicsLayer {
                        scaleX = 1f + pulse * .08f
                        scaleY = 1f + pulse * .08f
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF6A63FF),
                        spotColor = Color(0xFFFF8A4C)
                    )
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF3D79FF),
                                Color(0xFF7A5CFF),
                                Color(0xFFFF7A45)
                            )
                        ),
                        CircleShape
                    )
                    .border(1.dp, Color.White.copy(alpha = .45f), CircleShape)
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .padding(top = 2.dp)
                    .size(width = indicatorSize, height = 3.dp)
                    .background(Cream, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalInset),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { label ->
                    val selected = label == activeTab
                    val iconColor by animateColorAsState(
                        targetValue = if (selected) Color.White else Cream.copy(alpha = .48f),
                        animationSpec = tween(360),
                        label = "$label icon color"
                    )
                    val iconScale by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                        label = "$label icon scale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable { onTabSelected(label) },
                        contentAlignment = Alignment.Center
                    ) {
                        NavGlyph(
                            tab = label,
                            color = iconColor,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavGlyph(tab: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(27.dp)) {
        val stroke = Stroke(
            width = 2.35.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (tab) {
            "HOME" -> {
                val roof = Path().apply {
                    moveTo(size.width * .13f, size.height * .48f)
                    lineTo(size.width * .50f, size.height * .17f)
                    lineTo(size.width * .87f, size.height * .48f)
                }
                drawPath(roof, color, style = stroke)
                val house = Path().apply {
                    moveTo(size.width * .24f, size.height * .42f)
                    lineTo(size.width * .24f, size.height * .84f)
                    lineTo(size.width * .76f, size.height * .84f)
                    lineTo(size.width * .76f, size.height * .42f)
                }
                drawPath(house, color, style = stroke)
            }
            "HISTORY" -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * .15f, size.height * .14f),
                    size = androidx.compose.ui.geometry.Size(
                        size.width * .70f,
                        size.height * .72f
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        size.width * .10f
                    ),
                    style = stroke
                )
                listOf(.34f, .51f, .68f).forEachIndexed { index, y ->
                    drawCircle(
                        color,
                        radius = stroke.width * .58f,
                        center = Offset(size.width * .28f, size.height * y)
                    )
                    drawLine(
                        color,
                        Offset(size.width * .39f, size.height * y),
                        Offset(
                            size.width * if (index == 1) .68f else .73f,
                            size.height * y
                        ),
                        stroke.width,
                        StrokeCap.Round
                    )
                }
            }
            "SIGN AI" -> {
                val heights = listOf(.24f, .46f, .72f, .50f, .28f)
                heights.forEachIndexed { index, height ->
                    val x = size.width * (.18f + index * .16f)
                    drawLine(
                        color,
                        Offset(x, size.height * (.5f - height / 2)),
                        Offset(x, size.height * (.5f + height / 2)),
                        stroke.width,
                        StrokeCap.Round
                    )
                }
            }
            "SAVED" -> {
                val bookmark = Path().apply {
                    moveTo(size.width * .25f, size.height * .14f)
                    lineTo(size.width * .75f, size.height * .14f)
                    lineTo(size.width * .75f, size.height * .86f)
                    lineTo(size.width * .50f, size.height * .68f)
                    lineTo(size.width * .25f, size.height * .86f)
                    close()
                }
                drawPath(bookmark, color, style = stroke)
            }
            "LIBRARY" -> {
                val bookmark = Path().apply {
                    moveTo(size.width * .25f, size.height * .14f)
                    lineTo(size.width * .75f, size.height * .14f)
                    lineTo(size.width * .75f, size.height * .86f)
                    lineTo(size.width * .50f, size.height * .68f)
                    lineTo(size.width * .25f, size.height * .86f)
                    close()
                }
                drawPath(bookmark, color, style = stroke)
                drawLine(
                    color,
                    Offset(size.width * .38f, size.height * .34f),
                    Offset(size.width * .62f, size.height * .34f),
                    stroke.width,
                    StrokeCap.Round
                )
                drawLine(
                    color,
                    Offset(size.width * .38f, size.height * .48f),
                    Offset(size.width * .58f, size.height * .48f),
                    stroke.width,
                    StrokeCap.Round
                )
            }
            else -> {
                drawCircle(color, size.width * .17f, Offset(center.x, size.height * .31f), style = stroke)
                drawArc(
                    color = color,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(size.width * .18f, size.height * .48f),
                    size = androidx.compose.ui.geometry.Size(size.width * .64f, size.height * .42f),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun HistoryContent(
    name: String,
    profilePhotoUri: String?,
    historyRepository: HistoryRepository,
    onProfile: () -> Unit
) {
    var history by remember { mutableStateOf<List<TranslationHistoryEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        historyRepository.getHistory {
            history = it
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 120.dp)
    ) {
        HomeHeader(name, profilePhotoUri, onProfile)
        Spacer(Modifier.height(28.dp))
        Text("Translation History", color = Cream, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(
            "Recent signs recognized by SignSpeak AI",
            color = Cream.copy(alpha = .58f),
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
        )

        if (isLoading) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Text("Loading history...", color = Coral)
            }
        } else if (history.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No translations yet. Try Sign AI!",
                    color = Cream.copy(alpha = .4f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                history.forEach { entry ->
                    HistoryItem(entry)
                }
            }
        }
    }
}

@Composable
private fun HistoryItem(entry: TranslationHistoryEntry) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val date = remember(entry.timestamp) { entry.timestamp.toDate() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorder, RoundedCornerShape(22.dp)),
        colors = CardDefaults.cardColors(containerColor = Glass),
        shape = RoundedCornerShape(22.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFF55DDD3).copy(alpha = .15f), CircleShape)
                    .border(1.dp, Color(0xFF55DDD3).copy(alpha = .3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✋", fontSize = 20.sp)
            }
            Column(Modifier.padding(start = 16.dp).weight(1f)) {
                Text(
                    entry.signName,
                    color = Cream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Confidence: ${(entry.confidence * 100).toInt()}%",
                    color = Coral,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(timeFormat.format(date), color = Cream, fontSize = 13.sp)
                Text(
                    dateFormat.format(date),
                    color = Cream.copy(alpha = .45f),
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Preview(
    name = "SignSpeak AI Home",
    showBackground = true,
    backgroundColor = 0xFF27130D,
    widthDp = 430,
    heightDp = 932
)
@Composable
private fun HomeScreenPreview() {
    AmberTheme {
        HomeScreen(
            name = "Alex",
            email = "alex@example.com",
            profilePhotoUri = null,
            firebaseEnabled = false,
            historyRepository = DemoHistoryRepository(),
            signRepository = LocalSignRepository(LocalContext.current, false),
            onProfilePhotoChanged = {},
            onLogout = {}
        )
    }
}

@Composable
private fun AmberBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF160E1A),
                        Color(0xFF0F0B13),
                        Color(0xFF070A0F)
                    )
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF55DDD3).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.15f),
                    radius = size.width * 0.7f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF7A31).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.75f),
                    radius = size.width * 0.8f
                )
            )
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.35f),
                        Color.Black.copy(alpha = 0.10f),
                        Color(0xFF071012).copy(alpha = 0.40f)
                    )
                )
            )
        }
        content()
    }
}

private fun DrawScope.glow(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = .65f), color.copy(alpha = .17f), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}
