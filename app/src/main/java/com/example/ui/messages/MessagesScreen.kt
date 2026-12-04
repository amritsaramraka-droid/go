package com.example.ui.messages

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.audio.VoiceRecorderHelper
import com.example.data.NovyraRepository
import com.example.model.ChatConversation
import com.example.model.DirectMessage
import com.example.model.User
import com.example.ui.components.PermissionDialogType
import com.example.ui.components.PermissionExplanationDialog
import com.example.ui.theme.*

@Composable
fun MessagesScreen(
    currentUser: User,
    conversations: List<ChatConversation>,
    isArabic: Boolean
) {
    var activeConversation by remember { mutableStateOf<ChatConversation?>(null) }

    if (activeConversation != null) {
        ChatDetailScreen(
            conversation = activeConversation!!,
            currentUser = currentUser,
            isArabic = isArabic,
            onBack = { activeConversation = null }
        )
    } else {
        // Conversations List
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isArabic) "NOVYRA MESSAGES • الرسائل" else "NOVYRA MESSAGES",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = NovyraGoldLight
                    )
                    Text(
                        text = if (isArabic) "محادثات خاصة مشفرة من طرف إلى طرف 🔒" else "End-to-End Encrypted Direct Chats",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )
                }

                IconButton(onClick = { /* new message */ }) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "New Chat", tint = NovyraGold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(conversations) { conv ->
                    ConversationItemCard(
                        conversation = conv,
                        isArabic = isArabic,
                        onClick = { activeConversation = conv }
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationItemCard(
    conversation: ChatConversation,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar with Online dot
            Box(modifier = Modifier.size(50.dp)) {
                AsyncImage(
                    model = conversation.participant.avatarUrl,
                    contentDescription = conversation.participant.name,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                if (conversation.isOnline) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(NovyraEmerald)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.participant.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = conversation.lastMessageTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = NovyraTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.lastMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (conversation.unreadCount > 0) {
                        Badge(containerColor = NovyraPurplePrimary) {
                            Text(text = conversation.unreadCount.toString(), color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatDetailScreen(
    conversation: ChatConversation,
    currentUser: User,
    isArabic: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var messageText by remember { mutableStateOf("") }

    val recorderHelper = remember { VoiceRecorderHelper(context) }
    val isRecording by recorderHelper.isRecording.collectAsState()
    val recordingDuration by recorderHelper.recordingDurationSec.collectAsState()

    var showMicExplanation by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            recorderHelper.startRecording()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Chat Header
        Surface(
            color = NovyraCardDarkElevated,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    AsyncImage(
                        model = conversation.participant.avatarUrl,
                        contentDescription = conversation.participant.name,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                    )

                    Column {
                        Text(
                            text = conversation.participant.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = NovyraEmerald, modifier = Modifier.size(10.dp))
                            Text(
                                text = if (conversation.isOnline) "متصل الآن • مشفر" else "مشفر من طرف لطرف",
                                style = MaterialTheme.typography.labelSmall,
                                color = NovyraEmerald
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = { /* audio call */ }) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Call", tint = NovyraGold)
                    }
                    IconButton(onClick = { /* video call */ }) {
                        Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Call", tint = NovyraGoldLight)
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(conversation.messages) { msg ->
                val isMe = msg.isSentByMe
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 4.dp,
                            bottomEnd = if (isMe) 4.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) NovyraPurpleDark else NovyraCardDarkElevated
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.audioDurationSec != null) {
                                // Voice note bubble
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, tint = NovyraGoldLight)
                                    Text(
                                        text = "رسالة صوتية (0:${msg.audioDurationSec.toString().padStart(2, '0')})",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = msg.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NovyraTextSecondary,
                                    fontSize = 9.sp
                                )
                                if (isMe) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "Read",
                                        tint = NovyraGoldLight,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Recording Bar
        if (isRecording) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = NovyraPink.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "جاري تسجيل رسالة صوتية: 0:${recordingDuration.toString().padStart(2, '0')} 🎙️",
                        color = NovyraPink,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = { recorderHelper.cancelRecording() }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel", tint = Color.Gray)
                        }
                        IconButton(onClick = {
                            val result = recorderHelper.stopRecording()
                            if (result != null) {
                                NovyraRepository.sendMessage(
                                    conversationId = conversation.id,
                                    text = "",
                                    audioPath = result.filePath,
                                    audioDurationSec = result.durationSec
                                )
                            }
                        }) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Send", tint = NovyraEmerald)
                        }
                    }
                }
            }
        }

        // Bottom Input Row
        Surface(
            color = NovyraSurfaceDark,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = { /* camera */ }) {
                    Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Camera", tint = NovyraGold)
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text(if (isArabic) "اكتب رسالة خاصة..." else "Type message...") },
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

                if (messageText.isNotBlank()) {
                    IconButton(
                        onClick = {
                            NovyraRepository.sendMessage(conversation.id, messageText)
                            messageText = ""
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NovyraPurplePrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                } else {
                    // Voice Recorder Button with permission check
                    IconButton(
                        onClick = {
                            val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                recorderHelper.startRecording()
                            } else {
                                showMicExplanation = true
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NovyraPink)
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = "Record Audio", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (showMicExplanation) {
        PermissionExplanationDialog(
            permissionType = PermissionDialogType.MICROPHONE,
            onConfirm = {
                showMicExplanation = false
                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = { showMicExplanation = false }
        )
    }
}
