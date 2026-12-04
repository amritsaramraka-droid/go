package com.example.ui.create

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.audio.VoiceRecorderHelper
import com.example.data.NovyraRepository
import com.example.ui.components.PermissionDialogType
import com.example.ui.components.PermissionExplanationDialog
import com.example.ui.theme.*

@Composable
fun CreatePostScreen(
    isArabic: Boolean,
    onPostCreated: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var postText by remember { mutableStateOf("") }
    var selectedTags by remember { mutableStateOf(setOf("نوفيرا", "الجيل_الجديد")) }
    var attachedImageUrl by remember { mutableStateOf<String?>(null) }
    var privacySetting by remember { mutableStateOf("عام للجميع") }

    // Voice Recording State
    val recorderHelper = remember { VoiceRecorderHelper(context) }
    val isRecording by recorderHelper.isRecording.collectAsState()
    val recordingDuration by recorderHelper.recordingDurationSec.collectAsState()
    val recordedWaveforms by recorderHelper.recordedAmplitudes.collectAsState()
    var savedAudioResult by remember { mutableStateOf<VoiceRecorderHelper.RecordedAudioResult?>(null) }

    // Permission handling
    var showExplanationDialog by remember { mutableStateOf<PermissionDialogType?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            recorderHelper.startRecording()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            attachedImageUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?w=800"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel) {
                Text(if (isArabic) "إلغاء" else "Cancel", color = NovyraTextSecondary)
            }

            Text(
                text = if (isArabic) "إنشاء منشور جديد ✍️" else "Create Post",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Button(
                onClick = {
                    if (postText.isNotBlank() || attachedImageUrl != null || savedAudioResult != null) {
                        NovyraRepository.createPost(
                            content = postText,
                            tags = selectedTags.toList(),
                            imageUrl = attachedImageUrl,
                            audioDurationSec = savedAudioResult?.durationSec
                        )
                        onPostCreated()
                    }
                },
                enabled = postText.isNotBlank() || attachedImageUrl != null || savedAudioResult != null,
                colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isArabic) "نشر 🚀" else "Publish",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Text input area
        OutlinedTextField(
            value = postText,
            onValueChange = { postText = it },
            placeholder = {
                Text(
                    if (isArabic) "ما الذي يدور في ذهنك؟ شارك العالم إبداعك وأفكارك على نوفيرا..."
                    else "What's on your mind? Share your thoughts on Novyra..."
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )

        // Attached Image Preview
        attachedImageUrl?.let { img ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .padding(bottom = 12.dp)
            ) {
                AsyncImage(
                    model = img,
                    contentDescription = "Attached Image",
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { attachedImageUrl = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = Color.White)
                }
            }
        }

        // Active Voice Recording Indicator Box
        if (isRecording) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NovyraPink.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(NovyraPink)
                        )
                        Text(
                            text = "جاري التسجيل: 0:${recordingDuration.toString().padStart(2, '0')}",
                            fontWeight = FontWeight.Bold,
                            color = NovyraPink
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { recorderHelper.cancelRecording() }
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Cancel", tint = Color.Gray)
                        }

                        IconButton(
                            onClick = {
                                savedAudioResult = recorderHelper.stopRecording()
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NovyraEmerald)
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "Done", tint = Color.White)
                        }
                    }
                }
            }
        } else if (savedAudioResult != null) {
            // Attached Audio Card Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = null, tint = NovyraGold)
                        Text(
                            text = "تسجيل صوتي مرفق (${savedAudioResult?.durationSec} ثانية) 🎙️",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = { savedAudioResult = null }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = Color.Gray)
                    }
                }
            }
        }

        // Hashtag suggestions
        Text(
            text = if (isArabic) "وسوم مقترحة:" else "Suggested Tags:",
            style = MaterialTheme.typography.labelSmall,
            color = NovyraTextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val suggestions = listOf("نوفيرا", "صناع_المحتوى", "بث_مباشر", "تقنية", "إبداع", "تريند")
            items(suggestions) { tag ->
                val isSelected = selectedTags.contains(tag)
                SuggestionChip(
                    onClick = {
                        selectedTags = if (isSelected) selectedTags - tag else selectedTags + tag
                    },
                    label = { Text("#$tag", color = if (isSelected) NovyraGoldLight else Color.White) },
                    border = SuggestionChipDefaults.suggestionChipBorder(
                        enabled = true,
                        borderColor = if (isSelected) NovyraGold else NovyraBorder
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Media Toolbar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Photo / Camera button
                    IconButton(
                        onClick = {
                            val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (hasCam) {
                                attachedImageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800"
                            } else {
                                showExplanationDialog = PermissionDialogType.CAMERA
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Camera", tint = NovyraGold)
                    }

                    // Gallery photo attach
                    IconButton(
                        onClick = {
                            attachedImageUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=800"
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Image, contentDescription = "Gallery", tint = NovyraPurpleLight)
                    }

                    // Voice Note Record Button (With respectful permission flow)
                    IconButton(
                        onClick = {
                            val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                recorderHelper.startRecording()
                            } else {
                                showExplanationDialog = PermissionDialogType.MICROPHONE
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice Memo", tint = NovyraPink)
                    }
                }

                // Privacy Chip
                FilledTonalButton(
                    onClick = {
                        privacySetting = if (privacySetting == "عام للجميع") "المتابعون فقط" else "عام للجميع"
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = NovyraSurfaceDark)
                ) {
                    Icon(imageVector = Icons.Default.Public, contentDescription = null, tint = NovyraGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = privacySetting, fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }

    // Permission Explanation Dialog before OS popup
    showExplanationDialog?.let { type ->
        PermissionExplanationDialog(
            permissionType = type,
            onConfirm = {
                showExplanationDialog = null
                if (type == PermissionDialogType.MICROPHONE) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onDismiss = { showExplanationDialog = null }
        )
    }
}
