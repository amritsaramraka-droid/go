package com.example.ui.shorts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.DigitalGift
import com.example.model.ShortVideo
import com.example.ui.home.PostCommentsDialog
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ShortsScreen(
    shorts: List<ShortVideo>,
    isArabic: Boolean,
    onSendGift: (DigitalGift) -> Unit,
    onOpenGiftsStore: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { shorts.size })
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var selectedQuality by remember { mutableStateOf("1080p HD") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val short = shorts[page]
            ShortVideoItem(
                short = short,
                isArabic = isArabic,
                selectedQuality = selectedQuality,
                onOpenComments = { showCommentsSheet = true },
                onOpenGifts = onOpenGiftsStore,
                onOpenQuality = { showQualityDialog = true }
            )
        }

        // Quality Selector Dialog
        if (showQualityDialog) {
            AlertDialog(
                onDismissRequest = { showQualityDialog = false },
                title = { Text(if (isArabic) "جودة تشغيل الفيديو" else "Playback Quality", color = Color.White) },
                text = {
                    Column {
                        listOf("4K Ultra HD", "1080p HD (موصى به)", "720p السريع", "تلقائي (حسب سرعة الاتصال)").forEach { q ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedQuality = q
                                        showQualityDialog = false
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = q, color = if (selectedQuality == q) NovyraGold else Color.White)
                                if (selectedQuality == q) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = NovyraGold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showQualityDialog = false }) {
                        Text(if (isArabic) "إغلاق" else "Close", color = NovyraGold)
                    }
                },
                containerColor = NovyraCardDarkElevated
            )
        }
    }
}

@Composable
fun ShortVideoItem(
    short: ShortVideo,
    isArabic: Boolean,
    selectedQuality: String,
    onOpenComments: () -> Unit,
    onOpenGifts: () -> Unit,
    onOpenQuality: () -> Unit
) {
    var isLiked by remember { mutableStateOf(short.isLiked) }
    var likesCount by remember { mutableStateOf(short.likesCount) }
    var isBookmarked by remember { mutableStateOf(short.isBookmarked) }
    var isFollowing by remember { mutableStateOf(false) }
    var showSubtitles by remember { mutableStateOf(true) }
    var subtitleIndex by remember { mutableStateOf(0) }
    var showHeartBurst by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    // Subtitles cycling simulation
    LaunchedEffect(showSubtitles) {
        if (showSubtitles && short.subtitles.isNotEmpty()) {
            while (true) {
                delay(3000)
                subtitleIndex = (subtitleIndex + 1) % short.subtitles.size
            }
        }
    }

    // Vinyl spinning rotation
    val infiniteTransition = rememberInfiniteTransition(label = "disc")
    val discRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "discRot"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (!isLiked) {
                            isLiked = true
                            likesCount += 1
                        }
                        showHeartBurst = true
                        coroutineScope.launch {
                            delay(900)
                            showHeartBurst = false
                        }
                    }
                )
            }
    ) {
        // Simulated Video Canvas with Rich Gradients & Poster
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(short.videoGradientColors.first()),
                            Color(0xFF130E26),
                            Color(short.videoGradientColors.last())
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "NOVYRA ULTRA PLAYER",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovyraGold.copy(alpha = 0.5f),
                    letterSpacing = 2.sp
                )
            }
        }

        // Subtitles Overlay (CC)
        if (showSubtitles && short.subtitles.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = short.subtitles[subtitleIndex],
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Double-Tap Heart Burst Animation
        if (showHeartBurst) {
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = NovyraPink,
                    modifier = Modifier
                        .size(110.dp)
                        .scale(1.2f)
                )
            }
        }

        // Top Controls: Quality Pill & Subtitles Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NOVYRA SHORTS",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = NovyraGoldLight,
                letterSpacing = 1.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Quality Button
                Surface(
                    onClick = onOpenQuality,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = selectedQuality.split(" ").first(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Subtitles [CC] Toggle
                Surface(
                    onClick = { showSubtitles = !showSubtitles },
                    shape = RoundedCornerShape(12.dp),
                    color = if (showSubtitles) NovyraPurplePrimary else Color.Black.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "CC",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Bottom Left/Right: Content Information
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, end = 16.dp, bottom = 95.dp)
        ) {
            // Author info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = short.author.avatarUrl,
                    contentDescription = short.author.name,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Text(
                    text = "@${short.author.username}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                if (short.author.isVerified) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = NovyraGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title & Description
            Text(
                text = short.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = short.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sound marquee
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = NovyraGoldLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = short.soundTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = NovyraGoldLight,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Right-Side Vertical Action Column
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 95.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Creator Avatar with Follow Button
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = short.author.avatarUrl,
                    contentDescription = short.author.name,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, NovyraGold, CircleShape),
                    contentScale = ContentScale.Crop
                )
                if (!isFollowing) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(NovyraPink)
                            .clickable { isFollowing = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Follow", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Like Action
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {
                        isLiked = !isLiked
                        likesCount += if (isLiked) 1 else -1
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) NovyraPink else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = formatCount(likesCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Comments Action
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubble,
                        contentDescription = "Comments",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = formatCount(short.commentsCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Send Gift Action
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenGifts,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(NovyraGoldContainer)
                ) {
                    Text(text = "👑", fontSize = 20.sp)
                }
                Text(
                    text = if (isArabic) "إهداء" else "Gift",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovyraGoldLight,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bookmark Action
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { isBookmarked = !isBookmarked },
                    modifier = Modifier.size(42.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isBookmarked) NovyraGold else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = formatCount(short.bookmarksCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            // Share Action
            IconButton(
                onClick = { /* share */ },
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Spinning Music Disc
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .rotate(discRotation)
                    .clip(CircleShape)
                    .background(Color(0xFF261D4A))
                    .border(2.dp, NovyraGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = NovyraGoldLight,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 1000000 -> "%.1fM".format(count / 1000000f)
        count >= 1000 -> "%.1fK".format(count / 1000f)
        else -> count.toString()
    }
}
