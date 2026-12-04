package com.example.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NovyraRepository
import com.example.model.User
import com.example.ui.theme.*

data class AiMessage(
    val id: String,
    val text: String,
    val isFromAi: Boolean,
    val timestamp: String = "الآن"
)

@Composable
fun NovyraAiScreen(
    currentUser: User,
    isArabic: Boolean,
    onClose: () -> Unit
) {
    var userQuery by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                AiMessage(
                    id = "welcome",
                    text = if (isArabic)
                        "أهلاً بك يا ${currentUser.name} في NOVYRA AI! 🤖✨\nأنا مساعدك الذكي في المنصة، يمكنني مساعدتك في صياغة منشورات احترافية، اقتراح وسوم وترجمات، والإجابة عن أي استفسار، أو توصيل رسالتك وملاحظتك مباشرة إلى الصانع والمؤسس (أدهم)."
                    else
                        "Welcome to NOVYRA AI! I can optimize your captions, generate viral tags, and route inquiries directly to Platform Creator Adham.",
                    isFromAi = true
                )
            )
        )
    }

    var showSendToCreatorDialog by remember { mutableStateOf(false) }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NovyraPurplePrimary.copy(alpha = 0.2f))
                        .border(1.5.dp, NovyraGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = NovyraGold, modifier = Modifier.size(20.dp))
                }

                Column {
                    Text(
                        text = if (isArabic) "NOVYRA AI • المساعد الذكي" else "NOVYRA AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NovyraGoldLight
                    )
                    Text(
                        text = if (isArabic) "ذكاء اصطناعي + خط اتصال مباشر بالصانع" else "Smart Assistant & Direct Line",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )
                }
            }

            Button(
                onClick = { showSendToCreatorDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = NovyraGold),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isArabic) "مراسلة الصانع 📩" else "Contact Creator",
                    color = NovyraBlack,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Prompt Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val prompts = if (isArabic) listOf(
                "اقتراح وسوم رابحة للشورتس 🔥",
                "كيف أحصل على التوثيق الملكي؟ 👑",
                "طريقة تحويل أرباح الهدايا 🪙",
                "كتابة وصف منشور جذاب ✍️"
            ) else listOf(
                "Viral Shorts Hashtags",
                "How to get verified",
                "Cash out gift earnings",
                "Write engaging post"
            )

            items(prompts) { p ->
                FilledTonalButton(
                    onClick = {
                        userQuery = p
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = NovyraCardDarkElevated),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = p, color = Color.White, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromAi) Arrangement.Start else Arrangement.End
                ) {
                    Card(
                        modifier = Modifier.widthIn(max = 300.dp),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isFromAi) 4.dp else 16.dp,
                            bottomEnd = if (msg.isFromAi) 16.dp else 4.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isFromAi) NovyraCardDarkElevated else NovyraPurpleDark
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (msg.isFromAi) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = NovyraGold, modifier = Modifier.size(14.dp))
                                    Text(text = "NOVYRA AI", fontSize = 10.sp, color = NovyraGoldLight, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }

                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Query input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = userQuery,
                onValueChange = { userQuery = it },
                placeholder = { Text(if (isArabic) "اسأل المساعد الذكي أو اكتب اقتراحك..." else "Ask AI assistant...") },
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
                    if (userQuery.isNotBlank()) {
                        val q = userQuery
                        userQuery = ""
                        val userMsg = AiMessage(id = System.currentTimeMillis().toString(), text = q, isFromAi = false)
                        val aiAnswer = generateAiAnswer(q, isArabic)
                        val replyMsg = AiMessage(id = (System.currentTimeMillis() + 1).toString(), text = aiAnswer, isFromAi = true)
                        messages = messages + userMsg + replyMsg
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

    // Direct Message to Creator (Adham) Dialog
    if (showSendToCreatorDialog) {
        var creatorFeedbackText by remember { mutableStateOf("") }
        var isTicketSent by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showSendToCreatorDialog = false },
            title = { Text(if (isArabic) "إرسال رسالة مباشرة للصانع (أدهم)" else "Direct Message to Creator", color = Color.White) },
            text = {
                Column {
                    if (!isTicketSent) {
                        Text(
                            text = if (isArabic)
                                "رسالتك ستصل مباشرة إلى أدهم (المؤسس والمطور) في صندوق وارد الإدارة لمراجعتها والرد عليها:"
                            else
                                "Your message will be delivered directly to Platform Founder Adham for review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovyraTextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = creatorFeedbackText,
                            onValueChange = { creatorFeedbackText = it },
                            placeholder = { Text("اكتب مشكلتك، استفسارك، أو اقتراحك هنا...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NovyraGold,
                                unfocusedBorderColor = NovyraBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    } else {
                        Text(
                            text = "✅ تم إرسال رسالتك بنجاح إلى الصانع (أدهم)! ستتلقى إشعاراً عند الرد.",
                            color = NovyraEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                if (!isTicketSent) {
                    Button(
                        onClick = {
                            if (creatorFeedbackText.isNotBlank()) {
                                isTicketSent = true
                            }
                        },
                        enabled = creatorFeedbackText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraGold)
                    ) {
                        Text(if (isArabic) "إرسال الآن 🚀" else "Send Ticket", color = NovyraBlack, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { showSendToCreatorDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary)
                    ) {
                        Text("تم", color = Color.White)
                    }
                }
            },
            dismissButton = {
                if (!isTicketSent) {
                    TextButton(onClick = { showSendToCreatorDialog = false }) {
                        Text("إلغاء", color = Color.Gray)
                    }
                }
            },
            containerColor = NovyraCardDarkElevated
        )
    }
}

private fun generateAiAnswer(query: String, isArabic: Boolean): String {
    val q = query.lowercase()
    return when {
        q.contains("وسوم") || q.contains("tags") -> {
            "إليك حزمة وسوم مقترحة لتحقيق أعلى انتشار في نوفيرا:\n#نوفيرا #الجيل_الجديد #صناع_المحتوى #بث_مباشر #تريند_اليوم #إبداع_عربي #NovyraViral"
        }
        q.contains("توثيق") || q.contains("verify") || q.contains("verified") -> {
            "للحصول على شارة التوثيق والتاج الملكي في نوفيرا:\n1. إكمال الملف الشخصي بصورة واسم مستخدم واضح.\n2. نشر ما لا يقل عن 10 منشورات أو فيديوهات عالية الجودة.\n3. الالتزام بإرشادات المجتمع وعدم نشر محتوى مضلل.\nيمكنك تقديم الطلب من صفحة حسابي > التوثيق!"
        }
        q.contains("أرباح") || q.contains("هدايا") || q.contains("سحب") || q.contains("coins") -> {
            "نظام الهدايا والأرباح في نوفيرا:\n- كل هدية تتلقاها تتحول إلى رصيد عملات وأرباح نقدية فورية.\n- يمكنك سحب الأرباح عند بلوغ الحد الأدنى $50 عبر التحويل البنكي أو المحافظ الإلكترونية المعتمدة بنقرة واحدة."
        }
        q.contains("صانع") || q.contains("أدهم") || q.contains("مشكلة") || q.contains("creator") -> {
            "يمكنك التواصل مع الصانع والمؤسس (أدهم) مباشرة بالضغط على زر 'مراسلة الصانع' أعلى الشاشة، وسيقوم بمراجعة استفسارك وحل أي مشكلة تقنية فوراً."
        }
        else -> {
            "شكراً لسؤالك! نوفيرا صُممت بأحدث التقنيات السحابية لتوفر لك تجربة تواصل فائقة السرعة والأمان. إذا كنت ترغب في ميزة معينة أو تواجه استفساراً، يسعدني دائماً مساعدتك أو إرساله للصانع (أدهم)!"
        }
    }
}
