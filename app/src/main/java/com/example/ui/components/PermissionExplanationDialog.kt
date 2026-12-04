package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.NovyraCardDarkElevated
import com.example.ui.theme.NovyraGold
import com.example.ui.theme.NovyraPurplePrimary

@Composable
fun PermissionExplanationDialog(
    permissionType: PermissionDialogType,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(NovyraPurplePrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (permissionType == PermissionDialogType.MICROPHONE) Icons.Default.Mic else Icons.Default.Videocam,
                        contentDescription = null,
                        tint = NovyraGold,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (permissionType == PermissionDialogType.MICROPHONE)
                        "إذن تسجيل الصوت والميكروفون 🎙️"
                    else
                        "إذن استخدام الكاميرا 📷",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (permissionType == PermissionDialogType.MICROPHONE)
                        "تطلب نوفيرا إذن الميكروفون فقط عندما ترغب في تسجيل رسالة صوتية أو بدء بث مباشر. لا نقوم بالاستماع في الخلفية مطلقاً، وبياناتك محمية بالكامل."
                    else
                        "تطلب نوفيرا إذن الكاميرا فقط لالتقاط صورة جديدة، تسجيل شورتس، أو بدء بث مرئي مباشر مع جمهورك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("إلغاء", color = Color(0xFF94A3B8))
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("متابعة وسماح", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

enum class PermissionDialogType {
    MICROPHONE,
    CAMERA
}
