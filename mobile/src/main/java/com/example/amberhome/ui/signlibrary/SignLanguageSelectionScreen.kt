package com.example.amberhome.ui.signlibrary

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.amberhome.data.profile.UserProfileDetailsStore

private data class SignLanguageOption(
    val name: String,
    val nativeName: String,
    val code: String,
    val region: String,
    val installed: Boolean,
    val colors: List<Color>
)

@Composable
fun SignLanguageSelectionScreen(
    firebaseEnabled: Boolean,
    onBack: () -> Unit,
    onOpenIndianLibrary: () -> Unit
) {
    val context = LocalContext.current
    val detailsStore = remember(firebaseEnabled) {
        UserProfileDetailsStore(context, firebaseEnabled)
    }
    var selected by remember {
        mutableStateOf(detailsStore.load().preferredSignLanguage)
    }
    val languages = remember {
        listOf(
            SignLanguageOption(
                "Indian Sign Language",
                "भारतीय सांकेतिक भाषा",
                "ISL",
                "India",
                true,
                listOf(Color(0xFFFF9A55), Color(0xFF45D8CF))
            ),
            SignLanguageOption(
                "American Sign Language",
                "American Sign Language",
                "ASL",
                "United States",
                false,
                listOf(Color(0xFF5A8CFF), Color(0xFF9A68F5))
            ),
            SignLanguageOption(
                "Japanese Sign Language",
                "日本手話",
                "JSL",
                "Japan",
                false,
                listOf(Color(0xFFFF6B84), Color(0xFFFFB36B))
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(Color.Black.copy(alpha = .30f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = .18f), CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text("‹", color = Color(0xFFFFF8ED), fontSize = 30.sp)
            }
            Column(Modifier.padding(start = 13.dp)) {
                Text(
                    "LANGUAGE",
                    color = Color(0xFFFF9A55),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "Choose your sign language",
                    color = Color(0xFFFFF8ED),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            "How would you like to communicate?",
            color = Color(0xFFFFF8ED),
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 35.sp,
            modifier = Modifier.padding(top = 34.dp)
        )
        Text(
            "Your selection is saved to your profile. Additional language packs can be added independently.",
            color = Color(0xFFFFF8ED).copy(alpha = .58f),
            fontSize = 13.sp,
            lineHeight = 19.sp,
            modifier = Modifier.padding(top = 9.dp, bottom = 24.dp)
        )

        languages.forEach { language ->
            LanguageOptionCard(
                option = language,
                selected = selected == language.name,
                onClick = {
                    selected = language.name
                    detailsStore.savePreferredSignLanguage(language.name)
                    if (language.installed) onOpenIndianLibrary()
                }
            )
            Spacer(Modifier.height(13.dp))
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = .27f), RoundedCornerShape(20.dp))
                .border(
                    1.dp,
                    Color(0xFF55DDD3).copy(alpha = .18f),
                    RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                if (selected == "Indian Sign Language") {
                    "ISL is installed and available offline."
                } else {
                    "$selected is saved as your preference. Its learning pack can be added in a future update."
                },
                color = Color(0xFF8DE9E2),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LanguageOptionCard(
    option: SignLanguageOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    if (selected) {
                        option.colors.map { it.copy(alpha = .27f) }
                    } else {
                        listOf(Color(0xD922202A), Color(0xC514151B))
                    }
                ),
                RoundedCornerShape(27.dp)
            )
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) option.colors.first().copy(alpha = .70f)
                else Color.White.copy(alpha = .12f),
                RoundedCornerShape(27.dp)
            )
            .clickable(onClick = onClick)
            .padding(17.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(66.dp)
                    .background(
                        Brush.linearGradient(option.colors),
                        RoundedCornerShape(21.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(34.dp)) {
                    drawCircle(
                        Color.White.copy(alpha = .22f),
                        radius = size.minDimension * .46f
                    )
                    drawLine(
                        Color.White,
                        Offset(size.width * .28f, size.height * .63f),
                        Offset(size.width * .28f, size.height * .28f),
                        3.dp.toPx(),
                        StrokeCap.Round
                    )
                    drawLine(
                        Color.White,
                        Offset(size.width * .48f, size.height * .67f),
                        Offset(size.width * .48f, size.height * .20f),
                        3.dp.toPx(),
                        StrokeCap.Round
                    )
                    drawLine(
                        Color.White,
                        Offset(size.width * .68f, size.height * .60f),
                        Offset(size.width * .68f, size.height * .34f),
                        3.dp.toPx(),
                        StrokeCap.Round
                    )
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 15.dp)
            ) {
                Text(
                    option.name,
                    color = Color(0xFFFFF8ED),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    option.nativeName,
                    color = Color(0xFFFFF8ED).copy(alpha = .56f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    "${option.code}  •  ${option.region}",
                    color = option.colors.first(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = .6.sp,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (selected) "✓" else "›",
                    color = if (selected) option.colors.first()
                    else Color.White.copy(alpha = .55f),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (option.installed) "INSTALLED" else "SELECT",
                    color = if (option.installed) Color(0xFF70E1D8)
                    else Color.White.copy(alpha = .35f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
