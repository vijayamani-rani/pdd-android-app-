package com.example.amberhome.ui.saved

import android.content.Intent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.example.amberhome.data.sign.LocalSignRepository
import com.example.amberhome.data.sign.SignRepository
import com.example.amberhome.domain.sign.DifficultyLevel
import com.example.amberhome.domain.sign.SignEntry

private val SavedCream = Color(0xFFFFF8ED)
private val SavedTeal = Color(0xFF55DDD3)
private val SavedOrange = Color(0xFFFF9A55)
private val SavedGlass = Color(0xD51A1820)

@Composable
fun SavedSignsScreen(
    firebaseEnabled: Boolean,
    header: @Composable () -> Unit,
    onBrowseLibrary: () -> Unit,
    onPractice: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(firebaseEnabled) {
        LocalSignRepository(context, firebaseEnabled)
    }
    var refresh by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var viewerIndex by remember { mutableStateOf<Int?>(null) }
    var appeared by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "saved cards fade"
    )
    LaunchedEffect(repository) {
        appeared = true
        repository.refresh { refresh++ }
    }

    val favoriteIds = remember(refresh) { repository.favoriteIds() }
    val recentIds = remember(refresh) { repository.recentlySavedIds() }
    val savedSigns = remember(query, selectedFilter, refresh) {
        repository.allSigns()
            .filter { it.signId in favoriteIds }
            .filter { sign ->
                query.isBlank() ||
                    sign.name.contains(query, ignoreCase = true) ||
                    sign.keywords.any { it.contains(query, ignoreCase = true) }
            }
            .filter { sign ->
                when (selectedFilter) {
                    "All", "Favorites" -> true
                    "Recently Saved" -> sign.signId in recentIds
                    else -> sign.category.label == selectedFilter
                }
            }
            .sortedBy { sign ->
                recentIds.indexOf(sign.signId).takeIf { it >= 0 } ?: Int.MAX_VALUE
            }
    }

    val filters = listOf(
        "All",
        "Greetings",
        "Daily Needs",
        "Emergency",
        "Family",
        "Health",
        "Education",
        "Recently Saved",
        "Favorites"
    )
    val gridState = rememberLazyGridState()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 310.dp),
        state = gridState,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screenAlpha }
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 112.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                header()
                Text(
                    "Saved",
                    color = SavedCream,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 27.dp)
                )
                Text(
                    "Your saved signs and lessons",
                    color = SavedCream.copy(alpha = .58f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 18.dp)
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search saved signs...") },
                    leadingIcon = {
                        Text("⌕", color = SavedTeal, fontSize = 24.sp)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = SavedCream,
                        unfocusedTextColor = SavedCream,
                        focusedBorderColor = SavedTeal,
                        unfocusedBorderColor = Color.White.copy(alpha = .18f),
                        focusedContainerColor = Color.Black.copy(alpha = .25f),
                        unfocusedContainerColor = Color.Black.copy(alpha = .20f),
                        focusedPlaceholderColor = SavedCream.copy(alpha = .42f),
                        unfocusedPlaceholderColor = SavedCream.copy(alpha = .42f)
                    )
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 13.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        SavedFilterChip(
                            filter,
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter }
                        )
                    }
                }
            }
        }

        if (savedSigns.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                SavedEmptyState(onBrowseLibrary)
            }
        } else {
            items(savedSigns, key = { it.signId }) { sign ->
                SavedImageCard(
                    sign = sign,
                    repository = repository,
                    onImageClick = {
                        viewerIndex = savedSigns.indexOf(sign)
                    },
                    onLearn = {
                        viewerIndex = savedSigns.indexOf(sign)
                    },
                    onPractice = onPractice,
                    onFavorite = {
                        repository.toggleFavorite(sign.signId)
                        refresh++
                    },
                    onShare = {
                        shareSign(context, sign)
                    }
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            SavedStatistics(
                savedSigns = favoriteIds.mapNotNull(repository::signById),
                repository = repository
            )
        }
    }

    viewerIndex?.let { index ->
        if (savedSigns.isNotEmpty()) {
            SavedImageViewer(
                signs = savedSigns,
                initialIndex = index.coerceIn(savedSigns.indices),
                repository = repository,
                onClose = { viewerIndex = null },
                onFavoriteChanged = { refresh++ }
            )
        }
    }
}

@Composable
private fun SavedFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) SavedTeal else Color.White.copy(alpha = .08f),
                RoundedCornerShape(50)
            )
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = .34f)
                else Color.White.copy(alpha = .12f),
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color(0xFF111317)
            else SavedCream.copy(alpha = .72f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun SavedImageCard(
    sign: SignEntry,
    repository: SignRepository,
    onImageClick: () -> Unit,
    onLearn: () -> Unit,
    onPractice: () -> Unit,
    onFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) .975f else 1f,
        animationSpec = tween(180),
        label = "${sign.signId} card scale"
    )
    val accent = when (sign.difficulty) {
        DifficultyLevel.BEGINNER -> SavedTeal
        DifficultyLevel.INTERMEDIATE -> SavedOrange
        DifficultyLevel.ADVANCED -> Color(0xFFE779AE)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                20.dp,
                RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF4E85FF)
            )
            .border(
                1.dp,
                Color(0xFF6AA9FF).copy(alpha = .24f),
                RoundedCornerShape(24.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SavedGlass),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            Modifier
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onImageClick
                )
                .padding(12.dp)
        ) {
            SavedSignImage(
                sign = sign,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            )
            Row(
                Modifier.padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    sign.name,
                    color = SavedCream,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "♡",
                    color = SavedOrange,
                    fontSize = 22.sp
                )
            }
            Row(
                Modifier.padding(top = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                SavedBadge(sign.category.label, SavedTeal)
                SavedBadge(sign.difficulty.label, accent)
            }
            Text(
                sign.description,
                color = SavedCream.copy(alpha = .58f),
                fontSize = 11.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                modifier = Modifier
                    .height(40.dp)
                    .padding(top = 8.dp)
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                SavedAction("Learn", Modifier.weight(1f), onLearn)
                SavedAction("Practice", Modifier.weight(1f), onPractice)
                SavedAction("♥", Modifier.width(42.dp), onFavorite)
                SavedAction("↗", Modifier.width(42.dp), onShare)
            }
        }
    }
}

@Composable
private fun SavedSignImage(sign: SignEntry, modifier: Modifier = Modifier) {
    if (sign.imageUrl != null) {
        AsyncImage(
            model = sign.imageUrl,
            contentDescription = sign.name,
            modifier = modifier
                .background(Color.Black.copy(alpha = .2f))
                .clip(RoundedCornerShape(19.dp))
                .border(
                    1.dp,
                    SavedTeal.copy(alpha = .27f),
                    RoundedCornerShape(19.dp)
                ),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF243A47),
                            Color(0xFF11151D),
                            Color(0xFF080A0E)
                        )
                    ),
                    RoundedCornerShape(19.dp)
                )
                .border(
                    1.dp,
                    SavedTeal.copy(alpha = .27f),
                    RoundedCornerShape(19.dp)
                )
                .clip(RoundedCornerShape(19.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(SavedTeal.copy(alpha = .34f), Color.Transparent),
                        center = center,
                        radius = size.minDimension * .48f
                    ),
                    radius = size.minDimension * .48f,
                    center = center
                )
                repeat(18) { index ->
                    val x = size.width * ((index * 37 % 100) / 100f)
                    val y = size.height * ((index * 53 % 100) / 100f)
                    drawCircle(
                        if (index % 2 == 0) SavedTeal.copy(alpha = .45f)
                        else SavedOrange.copy(alpha = .38f),
                        radius = if (index % 3 == 0) 2.5f else 1.5f,
                        center = Offset(x, y)
                    )
                }
                val palm = Offset(center.x, center.y + size.height * .08f)
                drawCircle(
                    brush = Brush.linearGradient(
                        listOf(SavedOrange, SavedTeal)
                    ),
                    radius = size.minDimension * .15f,
                    center = palm
                )
                val fingerX = listOf(-.13f, -.065f, 0f, .065f, .13f)
                fingerX.forEachIndexed { index, x ->
                    drawLine(
                        color = Color(0xFFE9FFFD),
                        start = Offset(
                            palm.x + size.width * x,
                            palm.y - size.height * .05f
                        ),
                        end = Offset(
                            palm.x + size.width * x,
                            size.height * (.22f + kotlin.math.abs(index - 2) * .035f)
                        ),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawRoundRect(
                    color = Color.White.copy(alpha = .18f),
                    topLeft = Offset(size.width * .08f, size.height * .09f),
                    size = androidx.compose.ui.geometry.Size(
                        size.width * .84f,
                        size.height * .82f
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text(
                "ISL  •  ${sign.name.uppercase()}",
                color = SavedCream.copy(alpha = .70f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = .8.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(13.dp)
            )
        }
    }
}

@Composable
private fun SavedBadge(label: String, color: Color) {
    Text(
        label.uppercase(),
        color = color,
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(color.copy(alpha = .13f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 5.dp)
    )
}

@Composable
private fun SavedAction(
    label: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .background(Color.White.copy(alpha = .08f), RoundedCornerShape(12.dp))
            .border(
                1.dp,
                Color.White.copy(alpha = .11f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = SavedCream,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SavedEmptyState(onBrowseLibrary: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(140.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            SavedTeal.copy(alpha = .24f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(82.dp)) {
                val bookmark = Path().apply {
                    moveTo(size.width * .25f, size.height * .12f)
                    lineTo(size.width * .75f, size.height * .12f)
                    lineTo(size.width * .75f, size.height * .86f)
                    lineTo(size.width * .50f, size.height * .67f)
                    lineTo(size.width * .25f, size.height * .86f)
                    close()
                }
                drawPath(
                    bookmark,
                    brush = Brush.verticalGradient(
                        listOf(SavedTeal, SavedOrange)
                    ),
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    SavedOrange,
                    radius = 5.dp.toPx(),
                    center = Offset(size.width * .72f, size.height * .20f)
                )
            }
        }
        Text(
            "No saved signs yet",
            color = SavedCream,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Save signs while learning to access them quickly.",
            color = SavedCream.copy(alpha = .55f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Box(
            Modifier
                .padding(top = 20.dp)
                .background(
                    Brush.horizontalGradient(listOf(SavedTeal, SavedOrange)),
                    RoundedCornerShape(16.dp)
                )
                .clickable(onClick = onBrowseLibrary)
                .padding(horizontal = 22.dp, vertical = 13.dp)
        ) {
            Text(
                "Browse Sign Library",
                color = Color(0xFF111317),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SavedStatistics(
    savedSigns: List<SignEntry>,
    repository: SignRepository
) {
    val completed = savedSigns.count { repository.usageCount(it.signId) >= 3 }
    val totalUses = savedSigns.sumOf { repository.usageCount(it.signId) }
    val favoriteCategory = savedSigns
        .groupingBy { it.category.label }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
        ?: "—"

    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .background(SavedGlass, RoundedCornerShape(24.dp))
            .border(
                1.dp,
                Color.White.copy(alpha = .12f),
                RoundedCornerShape(24.dp)
            )
            .padding(17.dp)
    ) {
        Text(
            "Learning statistics",
            color = SavedCream,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatisticTile("Saved Signs", savedSigns.size.toString(), Modifier.weight(1f))
            StatisticTile("Completed", completed.toString(), Modifier.weight(1f))
            StatisticTile(
                "Practice Time",
                "${totalUses * 2} min",
                Modifier.weight(1f)
            )
        }
        StatisticTile(
            "Favorite Category",
            favoriteCategory,
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
    }
}

@Composable
private fun StatisticTile(
    label: String,
    value: String,
    modifier: Modifier
) {
    Column(
        modifier
            .background(Color.White.copy(alpha = .07f), RoundedCornerShape(15.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp)
    ) {
        Text(
            value,
            color = SavedTeal,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            label,
            color = SavedCream.copy(alpha = .48f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun SavedImageViewer(
    signs: List<SignEntry>,
    initialIndex: Int,
    repository: SignRepository,
    onClose: () -> Unit,
    onFavoriteChanged: () -> Unit
) {
    var index by remember(initialIndex) { mutableIntStateOf(initialIndex) }
    val sign = signs[index]
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xF508090C))
                .padding(horizontal = 20.dp, vertical = 34.dp)
        ) {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "SIGN PREVIEW",
                        color = SavedTeal,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "CLOSE  ×",
                        color = SavedCream,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onClose)
                            .padding(10.dp)
                    )
                }
                SavedSignImage(
                    sign,
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                        .padding(top = 24.dp)
                )
                Text(
                    sign.name,
                    color = SavedCream,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp)
                )
                Text(
                    sign.meaning,
                    color = SavedCream.copy(alpha = .68f),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 9.dp)
                )
                SavedBadge(sign.category.label, SavedTeal)
                Text(
                    sign.exampleSentences.firstOrNull().orEmpty(),
                    color = SavedOrange,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    SavedAction(
                        "← Previous",
                        Modifier.weight(1f)
                    ) {
                        index = if (index == 0) signs.lastIndex else index - 1
                    }
                    SavedAction(
                        "♥ Favorite",
                        Modifier.weight(1f)
                    ) {
                        repository.toggleFavorite(sign.signId)
                        onFavoriteChanged()
                    }
                    SavedAction(
                        "Next →",
                        Modifier.weight(1f)
                    ) {
                        index = if (index == signs.lastIndex) 0 else index + 1
                    }
                }
            }
        }
    }
}

private fun shareSign(context: android.content.Context, sign: SignEntry) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(
            Intent.EXTRA_TEXT,
            "${sign.name} — ${sign.meaning}\n${sign.exampleSentences.firstOrNull().orEmpty()}"
        )
    context.startActivity(Intent.createChooser(intent, "Share saved sign"))
}
