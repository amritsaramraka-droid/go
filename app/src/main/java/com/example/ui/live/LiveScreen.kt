package com.example.ui.live

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.NovyraRepository
import com.example.model.DigitalGift
import com.example.model.LiveStream
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun LiveScreen(
    currentUser: User,
    liveStreams: List<LiveStream>,
    gifts: List<DigitalGift>,
    isArabic: Boolean,
    onSendGift: (DigitalGift) -> Unit,
    onOpenGiftsStore: () -> Unit
) {
    var activeStreamRoom by remember { mutableStateOf<LiveStream?>(null) }
    var isHostMode by remember { mutableStateOf(false) }

    if (activeStreamRoom != null) {
        LiveRoomScreen(
            liveStream = activeStreamRoom!!,
            currentUser = currentUser,
            gifts = gifts,
            isArabic = isArabic,
            onSendGift = onSendGift,
            onClose = { activeStreamRoom = null }
        )
    } else if (isHostMode) {
        HostLiveStudioScreen(
            currentUser = currentUser,
            isArabic = isArabic,
            onEndBroadcast = { isHostMode = false }
        )
    } else {
        // Live Streams Directory
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NovyraRed)
                        )
                        Text(
                            text = if (isArabic) "NOVYRA LIVE • البث المباشر" else "NOVYRA LIVE",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = NovyraGoldLight
                        )
                    }
                    Text(
                        text = if (isArabic) "شاهد صناع المحتوى وتفاعل معهم مباشرة بالهدايا" else "Watch & interact with creators live",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )
                }

                // Go Live Button
                Button(
                    onClick = { isHostMode = true },
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Sensors, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArabic) "بدء بث مباشر" else "Go Live",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Streams List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(liveStreams) { stream ->
                    LiveStreamCard(
                        stream = stream,
                        isArabic = isArabic,
                        onClick = { activeStreamRoom = stream }
                    )
                }
            }
        }
    }
}

@Composable
fun LiveStreamCard(
    stream: LiveStream,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Live Preview Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(stream.previewGradient.first()), Color(stream.previewGradient.last()))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Live indicator badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NovyraRed)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "LIVE • مباشر", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Viewers badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(imageVector = Icons.Default.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text(text = stream.viewersCount.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = NovyraGoldLight.copy(alpha = 0.8f),
                    modifier = Modifier.size(54.dp)
                )
            }

            // Info row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = stream.host.avatarUrl,
                    contentDescription = stream.host.name,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, NovyraGold, CircleShape),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stream.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${stream.host.name} • ${stream.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )
                }

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(text = if (isArabic) "دخول" else "Join", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun LiveRoomScreen(
    liveStream: LiveStream,
    currentUser: User,
    gifts: List<DigitalGift>,
    isArabic: Boolean,
    onSendGift: (DigitalGift) -> Unit,
    onClose: () -> Unit
) {
    var liveInputText by remember { mutableStateOf("") }
    var showGuestDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Stream Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(liveStream.previewGradient.first()), Color(0xFF0F0B1E), Color.Black)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = liveStream.host.avatarUrl,
                    contentDescription = liveStream.host.name,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .border(3.dp, NovyraGold, CircleShape)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = liveStream.host.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "NOVYRA LIVE BROADCAST",
                    style = MaterialTheme.typography.labelSmall,
                    color = NovyraGoldLight,
                    letterSpacing = 2.sp
                )
            }
        }

        // Top Stream Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                AsyncImage(
                    model = liveStream.host.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                )
                Column {
                    Text(text = liveStream.host.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${liveStream.viewersCount} مشاهد", color = NovyraGoldLight, fontSize = 10.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { showGuestDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.GroupAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = if (isArabic) "طلب ضيف" else "Guest", fontSize = 11.sp, color = Color.White)
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        // Bottom Chat Stream & Actions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Live Messages Ticker (last few messages)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(liveStream.liveMessages) { msg ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${msg.userName}:",
                            color = NovyraGoldLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = msg.content,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Gifts Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                gifts.take(4).forEach { gift ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSendGift(gift) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = gift.iconEmoji, fontSize = 20.sp)
                            Text(text = "${gift.coinValue} 🪙", fontSize = 9.sp, color = NovyraGoldLight, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Message Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = liveInputText,
                    onValueChange = { liveInputText = it },
                    placeholder = { Text(if (isArabic) "اكتب في الدردشة المباشرة..." else "Live chat...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NovyraPurplePrimary,
                        unfocusedBorderColor = NovyraBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                IconButton(
                    onClick = {
                        if (liveInputText.isNotBlank()) {
                            NovyraRepository.sendLiveMessage(liveStream.id, liveInputText)
                            liveInputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NovyraPurplePrimary)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Guest Request Dialog
        if (showGuestDialog) {
            AlertDialog(
                onDismissRequest = { showGuestDialog = false },
                title = { Text(if (isArabic) "طلب الانضمام كضيف في البث" else "Join as Guest", color = Color.White) },
                text = {
                    Text(
                        if (isArabic) "سيتم إرسال إشعار لصاحب البث (${liveStream.host.name}). عند موافقته ستتمكن من فتح الكاميرا والصوت مباشرة معه!"
                        else "A guest request has been sent to the host. Once accepted, your audio & camera will join live!",
                        color = NovyraTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showGuestDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary)
                    ) {
                        Text(if (isArabic) "إرسال الطلب الآن 🎙️" else "Send Request", color = Color.White)
                    }
                },
                containerColor = NovyraCardDarkElevated
            )
        }
    }
}

@Composable
fun HostLiveStudioScreen(
    currentUser: User,
    isArabic: Boolean,
    onEndBroadcast: () -> Unit
) {
    var isMuted by remember { mutableStateOf(false) }
    var isCameraFlipped by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0B1E))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(NovyraRed)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                    Text(text = "أنت على الهواء مباشرة! 🔴", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = onEndBroadcast,
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraPink),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = if (isArabic) "إنهاء البث" else "End Live", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Center Preview
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(NovyraPurplePrimary.copy(alpha = 0.2f))
                        .border(2.dp, NovyraGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Sensors, contentDescription = null, tint = NovyraGoldLight, modifier = Modifier.size(54.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "استوديو البث الخاص بك نشط",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "جودة البث: 1080p 60FPS • التشفير السحابي مفعل",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovyraTextSecondary
                )
            }

            // Bottom Host Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) NovyraRed else NovyraCardDarkElevated)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = Color.White
                    )
                }

                IconButton(
                    onClick = { isCameraFlipped = !isCameraFlipped },
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(NovyraCardDarkElevated)
                ) {
                    Icon(
                        imageVector = Icons.Default.FlipCameraAndroid,
                        contentDescription = "Flip Camera",
                        tint = NovyraGoldLight
                    )
                }
            }
        }
    }
}
