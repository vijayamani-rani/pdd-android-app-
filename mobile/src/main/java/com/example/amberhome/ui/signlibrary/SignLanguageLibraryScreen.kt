package com.example.amberhome.ui.signlibrary

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.amberhome.data.sign.LocalSignRepository
import com.example.amberhome.data.sign.SignRepository
import com.example.amberhome.domain.sign.DifficultyLevel
import com.example.amberhome.domain.sign.SignCategory
import com.example.amberhome.domain.sign.SignEntry
import com.example.amberhome.domain.sign.SignFilter
import com.example.amberhome.domain.sign.matches
import com.example.amberhome.ui.assistant.rememberAssistantVoice
import java.util.Locale

private val LibraryCream = Color(0xFFFFF8ED)
private val LibraryTeal = Color(0xFF55DDD3)
private val LibraryOrange = Color(0xFFFF9A55)
private val LibraryInk = Color(0xFF120D12)
private val LibraryGlass = Color(0xB322202A)

@Composable
fun SignLanguageLibraryRoute(
    firebaseEnabled: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(firebaseEnabled) {
        LocalSignRepository(context, firebaseEnabled)
    }
    var selectedSignId by remember { mutableStateOf<String?>(null) }

    selectedSignId?.let { signId ->
        repository.signById(signId)?.let { sign ->
            SignDetailsScreen(
                sign = sign,
                repository = repository,
                onBack = { selectedSignId = null },
                onRelatedSign = { selectedSignId = it }
            )
        }
    } ?: SignLibraryScreen(
        repository = repository,
        onBack = onBack,
        onSignSelected = { selectedSignId = it }
    )
}

@Composable
private fun SignLibraryScreen(
    repository: SignRepository,
    onBack: () -> Unit,
    onSignSelected: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<SignCategory?>(null) }
    var selectedFilter by remember { mutableStateOf(SignFilter.ALL) }
    var refresh by remember { mutableIntStateOf(0) }
    LaunchedEffect(repository) {
        repository.refresh { refresh++ }
    }

    val voiceSearch = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        query = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
    }

    val favorites = remember(refresh) { repository.favoriteIds() }
    val recent = remember(refresh) { repository.recentlyUsedIds() }
    val downloaded = remember(refresh) { repository.downloadedCategories() }
    val filteredSigns = remember(
        query,
        selectedCategory,
        selectedFilter,
        refresh
    ) {
        repository.allSigns()
            .asSequence()
            .filter { sign ->
                selectedCategory == null || sign.category == selectedCategory
            }
            .filter { sign ->
                query.isBlank() || sign.matches(query)
            }
            .filter { sign ->
                when (selectedFilter) {
                    SignFilter.ALL -> true
                    SignFilter.BEGINNER ->
                        sign.difficulty == DifficultyLevel.BEGINNER
                    SignFilter.INTERMEDIATE ->
                        sign.difficulty == DifficultyLevel.INTERMEDIATE
                    SignFilter.ADVANCED ->
                        sign.difficulty == DifficultyLevel.ADVANCED
                    SignFilter.RECENTLY_USED -> sign.signId in recent
                    SignFilter.FAVORITES -> sign.signId in favorites
                    SignFilter.MOST_USED -> repository.usageCount(sign.signId) > 0
                    SignFilter.OFFLINE_AVAILABLE ->
                        repository.isOfflineAvailable(sign)
                }
            }
            .let { signs ->
                if (selectedFilter == SignFilter.MOST_USED) {
                    signs.sortedByDescending { repository.usageCount(it.signId) }
                } else if (selectedCategory == SignCategory.NUMBERS) {
                    signs.sortedBy { it.name.toIntOrNull() ?: Int.MAX_VALUE }
                } else {
                    signs.sortedBy { it.name }
                }
            }
            .toList()
    }
    val suggestions = remember(query, filteredSigns) {
        if (query.isBlank() || filteredSigns.isNotEmpty()) emptyList()
        else repository.allSigns()
            .sortedBy { levenshtein(it.name.lowercase(), query.lowercase()) }
            .take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LibraryHeader(onBack)
            Text(
                "Indian Sign Language",
                color = LibraryCream,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp)
            )
            Text(
                "${repository.allSigns().size} signs · dictionary and learning library",
                color = LibraryCream.copy(alpha = .58f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search name, keyword, category or letter") },
                leadingIcon = { Text("⌕", color = LibraryTeal, fontSize = 25.sp) },
                trailingIcon = {
                    Text(
                        "VOICE",
                        color = LibraryOrange,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                                    .putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    .putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a sign name")
                                voiceSearch.launch(intent)
                            }
                            .padding(8.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = LibraryCream,
                    unfocusedTextColor = LibraryCream,
                    focusedBorderColor = LibraryTeal,
                    unfocusedBorderColor = Color.White.copy(alpha = .20f),
                    focusedContainerColor = Color.Black.copy(alpha = .28f),
                    unfocusedContainerColor = Color.Black.copy(alpha = .22f),
                    focusedPlaceholderColor = LibraryCream.copy(alpha = .44f),
                    unfocusedPlaceholderColor = LibraryCream.copy(alpha = .44f)
                )
            )
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xC422202A),
                                Color(0xA914151B)
                            )
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = .12f),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(vertical = 15.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Browse topics",
                        color = LibraryCream,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${SignCategory.entries.size} CATEGORIES",
                        color = LibraryTeal,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LibraryChip(
                        label = "All signs",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    SignCategory.entries.forEach { category ->
                        LibraryChip(
                            label = category.label,
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category }
                        )
                    }
                }
                Text(
                    "Learning filters",
                    color = LibraryCream.copy(alpha = .52f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = .7.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp)
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SignFilter.entries.forEach { filter ->
                        LibraryChip(
                            label = filter.label,
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            accent = LibraryOrange
                        )
                    }
                }
            }
        }

        selectedCategory?.let { category ->
            item {
                val installed = category in downloaded
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Color.Black.copy(alpha = .26f),
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            1.dp,
                            LibraryTeal.copy(alpha = .20f),
                            RoundedCornerShape(18.dp)
                        )
                        .clickable(enabled = !installed) {
                            repository.downloadCategory(category)
                            refresh++
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (installed) "✓" else "↓",
                            color = LibraryTeal,
                            fontSize = 20.sp
                        )
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(
                                if (installed) {
                                    "${category.label} pack available offline"
                                } else {
                                    "Download ${category.label} sign pack"
                                },
                                color = LibraryCream,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Animations, video references and previews",
                                color = LibraryCream.copy(alpha = .48f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (suggestions.isEmpty()) "Signs" else "Closest matches",
                    color = LibraryCream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${if (suggestions.isEmpty()) filteredSigns.size else suggestions.size} RESULTS",
                    color = LibraryTeal,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(
            items = if (suggestions.isEmpty()) filteredSigns else suggestions,
            key = { it.signId }
        ) { sign ->
            SignListCard(
                sign = sign,
                favorite = sign.signId in favorites,
                offline = repository.isOfflineAvailable(sign),
                usageCount = repository.usageCount(sign.signId),
                onFavorite = {
                    repository.toggleFavorite(sign.signId)
                    refresh++
                },
                onOpen = {
                    repository.recordUse(sign.signId)
                    onSignSelected(sign.signId)
                }
            )
        }

        if (filteredSigns.isEmpty() && suggestions.isEmpty()) {
            item {
                Text(
                    "No matching ISL sign is available yet.",
                    color = LibraryCream.copy(alpha = .65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 34.dp)
                )
            }
        }
    }
}

@Composable
private fun LibraryHeader(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(42.dp)
                .background(Color.Black.copy(alpha = .28f), CircleShape)
                .border(1.dp, Color.White.copy(alpha = .18f), CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Text("‹", color = LibraryCream, fontSize = 30.sp)
        }
        Column(Modifier.padding(start = 13.dp)) {
            Text(
                "SIGN LANGUAGE",
                color = LibraryOrange,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                "ISL Learning Library",
                color = LibraryCream,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LibraryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = LibraryTeal
) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) accent else Color.White.copy(alpha = .08f),
                RoundedCornerShape(50)
            )
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = .32f)
                else Color.White.copy(alpha = .12f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) LibraryInk else LibraryCream.copy(alpha = .76f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun SignListCard(
    sign: SignEntry,
    favorite: Boolean,
    offline: Boolean,
    usageCount: Int,
    onFavorite: () -> Unit,
    onOpen: () -> Unit
) {
    val accent = when (sign.difficulty) {
        DifficultyLevel.BEGINNER -> LibraryTeal
        DifficultyLevel.INTERMEDIATE -> LibraryOrange
        DifficultyLevel.ADVANCED -> Color(0xFFE171A8)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                14.dp,
                RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = .50f)
            )
            .border(1.dp, Color.White.copy(alpha = .12f), RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = Color(0xD91A1820)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(76.dp)
                    .background(
                        accent,
                        RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
                    )
            )
            Row(
                Modifier.padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (sign.imageUrl != null) {
                    AsyncImage(
                        model = sign.imageUrl,
                        contentDescription = sign.name,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = .2f)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    SignMotionPreview(
                        sign = sign,
                        mode = "3D",
                        playing = true,
                        slowMotion = false,
                        frame = 0f,
                        compact = true,
                        modifier = Modifier.size(72.dp)
                    )
                }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 14.dp, end = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            sign.name,
                            color = LibraryCream,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            Modifier
                                .background(
                                    accent.copy(alpha = .14f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                sign.difficulty.label.uppercase(),
                                color = accent,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        sign.meaning,
                        color = LibraryCream.copy(alpha = .57f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                    Row(
                        modifier = Modifier.padding(top = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            sign.category.label.uppercase(),
                            color = LibraryTeal.copy(alpha = .88f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = .5.sp
                        )
                        if (offline) {
                            Text(
                                "  •  ↓ OFFLINE",
                                color = LibraryCream.copy(alpha = .40f),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (usageCount > 0) {
                            Text(
                                "  •  $usageCount USES",
                                color = LibraryCream.copy(alpha = .32f),
                                fontSize = 8.sp
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color.White.copy(alpha = .07f), CircleShape)
                        .clickable(onClick = onFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (favorite) "♥" else "♡",
                        color = if (favorite) LibraryOrange
                        else LibraryCream.copy(alpha = .62f),
                        fontSize = 21.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SignDetailsScreen(
    sign: SignEntry,
    repository: SignRepository,
    onBack: () -> Unit,
    onRelatedSign: (String) -> Unit
) {
    val context = LocalContext.current
    val voice = rememberAssistantVoice()
    var refresh by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    var slowMotion by remember { mutableStateOf(false) }
    var frame by remember { mutableStateOf(0f) }
    var mediaMode by remember { mutableStateOf("3D") }
    val favorite = remember(refresh) { sign.signId in repository.favoriteIds() }
    val offline = remember(refresh) { repository.isOfflineAvailable(sign) }
    val related = remember(sign.signId) {
        sign.relatedSignIds.mapNotNull(repository::signById)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { LibraryHeader(onBack) }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        LibraryTeal.copy(alpha = .24f),
                        RoundedCornerShape(32.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xDB080B10)
                ),
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(
                    Modifier.padding(17.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        listOf("3D", "VIDEO", "IMAGE").forEach { mode ->
                            LibraryChip(
                                label = mode,
                                selected = mediaMode == mode,
                                onClick = { mediaMode = mode }
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                    }
                    SignMotionPreview(
                        sign = sign,
                        mode = mediaMode,
                        playing = playing,
                        slowMotion = slowMotion,
                        frame = frame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .padding(top = 12.dp)
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailAction(
                            if (playing) "Pause" else "Play",
                            Modifier.weight(1f)
                        ) { playing = !playing }
                        DetailAction("Replay", Modifier.weight(1f)) {
                            frame = 0f
                            playing = true
                        }
                        DetailAction(
                            if (slowMotion) "Normal" else "Slow",
                            Modifier.weight(1f)
                        ) { slowMotion = !slowMotion }
                    }
                    Text(
                        "Frame-by-frame view · ${(frame * 100).toInt()}%",
                        color = LibraryCream.copy(alpha = .50f),
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 16.dp)
                    )
                    Slider(
                        value = frame,
                        onValueChange = {
                            frame = it
                            playing = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = LibraryTeal,
                            activeTrackColor = LibraryOrange,
                            inactiveTrackColor = Color.White.copy(alpha = .16f)
                        )
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        sign.name,
                        color = LibraryCream,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        sign.signId,
                        color = LibraryTeal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .8.sp
                    )
                }
                Text(
                    if (favorite) "♥" else "♡",
                    color = if (favorite) LibraryOrange else LibraryCream,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = .08f))
                        .clickable {
                            repository.toggleFavorite(sign.signId)
                            refresh++
                        }
                        .padding(11.dp)
                )
            }
        }

        item {
            DetailCard("Meaning", sign.meaning)
            Spacer(Modifier.height(10.dp))
            DetailCard("Description", sign.description)
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LibraryChip(sign.category.label, true, {})
                LibraryChip(sign.difficulty.label, true, {}, LibraryOrange)
                LibraryChip(if (offline) "Offline" else "Online", true, {})
                LibraryChip("ISL", true, {}, LibraryOrange)
            }
        }

        item {
            Text(
                "Examples",
                color = LibraryCream,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            sign.exampleSentences.forEachIndexed { index, sentence ->
                Text(
                    "${index + 1}. $sentence",
                    color = LibraryCream.copy(alpha = .72f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DetailAction("Pronounce", Modifier.weight(1f)) {
                    voice.speak(sign.voicePronunciation)
                }
                DetailAction(if (favorite) "Saved" else "Favorite", Modifier.weight(1f)) {
                    repository.toggleFavorite(sign.signId)
                    refresh++
                }
                DetailAction("Share", Modifier.weight(1f)) {
                    val share = Intent(Intent.ACTION_SEND)
                        .setType("text/plain")
                        .putExtra(
                            Intent.EXTRA_TEXT,
                            "${sign.name} — ${sign.meaning}\nIndian Sign Language · SignSpeak AI"
                        )
                    context.startActivity(Intent.createChooser(share, "Share ISL sign"))
                }
            }
        }

        if (!offline) {
            item {
                DetailAction(
                    label = "Download ${sign.category.label} offline pack",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repository.downloadCategory(sign.category)
                    refresh++
                }
            }
        }

        if (related.isNotEmpty()) {
            item {
                Text(
                    "Related signs",
                    color = LibraryCream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            items(related, key = { it.signId }) { relatedSign ->
                SignListCard(
                    sign = relatedSign,
                    favorite = relatedSign.signId in repository.favoriteIds(),
                    offline = repository.isOfflineAvailable(relatedSign),
                    usageCount = repository.usageCount(relatedSign.signId),
                    onFavorite = {
                        repository.toggleFavorite(relatedSign.signId)
                        refresh++
                    },
                    onOpen = {
                        repository.recordUse(relatedSign.signId)
                        onRelatedSign(relatedSign.signId)
                    }
                )
            }
        }

        item {
            Text(
                "Assets: ${sign.animationAsset} · ${sign.videoAsset} · ${sign.imageAsset}",
                color = LibraryCream.copy(alpha = .28f),
                fontSize = 9.sp,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
private fun DetailCard(title: String, value: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = .07f), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = .10f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            title.uppercase(),
            color = LibraryOrange,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = .8.sp
        )
        Text(
            value,
            color = LibraryCream,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun DetailAction(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        LibraryTeal.copy(alpha = .82f),
                        LibraryOrange.copy(alpha = .84f)
                    )
                ),
                RoundedCornerShape(15.dp)
            )
            .border(1.dp, Color.White.copy(alpha = .30f), RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = LibraryInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SignMotionPreview(
    sign: SignEntry,
    mode: String,
    playing: Boolean,
    slowMotion: Boolean,
    frame: Float,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val motion = rememberInfiniteTransition(label = "${sign.signId} motion")
    val animated by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                if (slowMotion) 2600 else 1200,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "${sign.signId} progress"
    )
    val progress = if (playing) animated else frame
    val rotation = if (mode == "3D") (progress - .5f) * 26f else 0f

    Box(
        modifier = modifier
            .graphicsLayer { rotationY = rotation }
            .background(
                Brush.radialGradient(
                    listOf(
                        LibraryTeal.copy(alpha = .24f),
                        Color(0xFF10141B),
                        Color(0xFF090A0E)
                    )
                ),
                RoundedCornerShape(24.dp)
            )
            .border(
                1.dp,
                LibraryTeal.copy(alpha = .22f),
                RoundedCornerShape(24.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (mode == "IMAGE" && sign.imageUrl != null) {
            AsyncImage(
                model = sign.imageUrl,
                contentDescription = sign.name,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        } else if (compact) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (sign.category in setOf(
                            SignCategory.NUMBERS,
                            SignCategory.ALPHABET
                        )
                    ) {
                        sign.name.take(3)
                    } else {
                        sign.name.take(1).uppercase()
                    },
                    color = LibraryCream,
                    fontSize = if (sign.name.length <= 3) 24.sp else 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "ISL",
                    color = LibraryTeal,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        } else Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            val shift = size.width * .05f * (progress - .5f)
            val palmCenter = Offset(center.x + shift, size.height * .61f)
            val strokeWidth = (size.minDimension * .035f).coerceAtLeast(2.5f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(LibraryOrange.copy(alpha = .82f), LibraryTeal.copy(alpha = .48f)),
                    center = palmCenter,
                    radius = size.minDimension * .25f
                ),
                radius = size.minDimension * .19f,
                center = palmCenter
            )
            val fingerHeights = listOf(.38f, .48f, .52f, .44f, .30f)
            fingerHeights.forEachIndexed { index, height ->
                val x = center.x + size.width * (-.18f + index * .09f) + shift
                val base = Offset(x, palmCenter.y - size.height * .08f)
                val tip = Offset(
                    x + if (mode == "VIDEO") kotlin.math.sin(progress * 3.14f) * 5f else 0f,
                    size.height * (1f - height) - progress * size.height * .025f
                )
                drawLine(
                    color = Color(0xFFD9FFFB),
                    start = base,
                    end = tip,
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = LibraryTeal,
                    radius = strokeWidth * .75f,
                    center = tip
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = .28f),
                radius = size.minDimension * (.30f + progress * .02f),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        if (!compact) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.weight(1f))
                Text(
                    if (mode == "IMAGE") "IMAGE PREVIEW" else "$mode DEMONSTRATION",
                    color = LibraryCream.copy(alpha = .42f),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = .8.sp,
                    modifier = Modifier.padding(bottom = 9.dp)
                )
            }
        }
    }
}


private fun levenshtein(left: String, right: String): Int {
    if (left.isEmpty()) return right.length
    if (right.isEmpty()) return left.length
    val previous = IntArray(right.length + 1) { it }
    val current = IntArray(right.length + 1)
    left.forEachIndexed { leftIndex, leftChar ->
        current[0] = leftIndex + 1
        right.forEachIndexed { rightIndex, rightChar ->
            val insertion = current[rightIndex] + 1
            val deletion = previous[rightIndex + 1] + 1
            val substitution = previous[rightIndex] +
                if (leftChar == rightChar) 0 else 1
            current[rightIndex + 1] = minOf(insertion, deletion, substitution)
        }
        current.copyInto(previous)
    }
    return previous[right.length]
}
