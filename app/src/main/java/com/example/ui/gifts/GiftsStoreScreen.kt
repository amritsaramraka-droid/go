package com.example.ui.gifts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.NovyraRepository
import com.example.model.DigitalGift
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun GiftsStoreScreen(
    currentUser: User,
    gifts: List<DigitalGift>,
    isArabic: Boolean,
    onSendGift: (DigitalGift) -> Unit,
    onClose: () -> Unit
) {
    var showMintDialog by remember { mutableStateOf(false) }
    var selectedGiftForDetails by remember { mutableStateOf<DigitalGift?>(null) }
    var showRechargeDialog by remember { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column {
                    Text(
                        text = if (isArabic) "متجر الهدايا الفاخرة 👑" else "Novyra Luxury Gifts",
                        style = MaterialTheme.typography.titleLarge,
                        color = NovyraGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isArabic) "ابتكر وشارك أرقى الهدايا الرقمية الملكية" else "Send & mint exclusive royal gifts",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )
                }
            }

            // Button to open Master Minting Studio
            FilledTonalButton(
                onClick = { showMintDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = NovyraPurplePrimary),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(imageVector = Icons.Default.AutoFixHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isArabic) "إنشاء هدايا 👑" else "Mint Gift",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Balance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(NovyraGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🪙", fontSize = 24.sp)
                    }

                    Column {
                        Text(
                            text = if (isArabic) "رصيد عملاتك الذهبية" else "Your Gold Coins",
                            style = MaterialTheme.typography.bodySmall,
                            color = NovyraTextSecondary
                        )
                        Text(
                            text = "${currentUser.coinsBalance} عملة",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = NovyraGoldLight
                        )
                    }
                }

                Button(
                    onClick = { showRechargeDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isArabic) "شحن الرصيد +" else "Recharge +",
                        color = NovyraBlack,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isArabic) "مجموعة الهدايا الملكية المتاحة (${gifts.size})" else "Royal Gift Collection (${gifts.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Gifts Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(gifts) { gift ->
                GiftItemCard(
                    gift = gift,
                    isArabic = isArabic,
                    onClick = {
                        selectedGiftForDetails = gift
                    }
                )
            }
        }
    }

    // Gift Details / Send Dialog
    selectedGiftForDetails?.let { gift ->
        GiftDetailsDialog(
            gift = gift,
            userCoins = currentUser.coinsBalance,
            isArabic = isArabic,
            onSend = {
                onSendGift(gift)
                selectedGiftForDetails = null
            },
            onDismiss = { selectedGiftForDetails = null }
        )
    }

    // VIP Master Gift Minting Dialog
    if (showMintDialog) {
        MasterMintGiftDialog(
            isArabic = isArabic,
            onDismiss = { showMintDialog = false }
        )
    }

    // Recharge Dialog
    if (showRechargeDialog) {
        RechargeCoinsDialog(
            isArabic = isArabic,
            onDismiss = { showRechargeDialog = false }
        )
    }
}

@Composable
fun GiftItemCard(
    gift: DigitalGift,
    isArabic: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .border(1.dp, Color(gift.accentColorHex).copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = NovyraCardDark),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Emoji or Avatar
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(gift.accentColorHex).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = gift.iconEmoji, fontSize = 28.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isArabic) gift.nameAr else gift.nameEn,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${gift.coinValue} 🪙",
                style = MaterialTheme.typography.labelSmall,
                color = NovyraGoldLight,
                fontWeight = FontWeight.Bold
            )

            if (gift.isCustomMinted) {
                Spacer(modifier = Modifier.height(4.dp))
                Badge(containerColor = NovyraPurplePrimary) {
                    Text("إصدار خاص", fontSize = 9.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun GiftDetailsDialog(
    gift: DigitalGift,
    userCoins: Long,
    isArabic: Boolean,
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    val canAfford = userCoins >= gift.coinValue

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = gift.iconEmoji,
                    fontSize = 60.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isArabic) gift.nameAr else gift.nameEn,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NovyraGoldLight
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "فئة الهدية: ${gift.rarity}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(gift.accentColorHex)
                )

                if (gift.creatorNote != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = gift.creatorNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "سعر الإهداء: ${gift.coinValue} عملة ذهبية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )

                if (!canAfford) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "رصيدك غير كافٍ، يمكنك شحن العملات للاستمتاع بالإهداء",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovyraPink
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isArabic) "إغلاق" else "Close")
                    }

                    Button(
                        onClick = onSend,
                        enabled = canAfford,
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isArabic) "إرسال الهدية ✨" else "Send Gift",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Master Minting Dialog with Secret Verification
@Composable
fun MasterMintGiftDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    var secretCode by remember { mutableStateOf("") }
    var isAuthenticated by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Form fields for minting
    var giftNameAr by remember { mutableStateOf("") }
    var giftNameEn by remember { mutableStateOf("") }
    var giftValueStr by remember { mutableStateOf("1500") }
    var giftEmoji by remember { mutableStateOf("🏆") }
    var rarity by remember { mutableStateOf("ملكي") }
    var creatorSignature by remember { mutableStateOf("أدهم - صانع نوفيرا") }

    val isLocked by NovyraRepository.isMintingLocked.collectAsState()
    val failedAttempts by NovyraRepository.failedMintAttempts.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "👑", fontSize = 24.sp)
                        Text(
                            text = if (isArabic) "ستوديو إنشاء الهدايا الملكية" else "VIP Gift Minting Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NovyraGoldLight
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isLocked) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = NovyraPink.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "⛔ تم قفل الاستوديو لأسباب أمنية!",
                                fontWeight = FontWeight.Bold,
                                color = NovyraPink
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "تم استنفاد المحاولات لحماية حقوق الصانع والمنصة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                } else if (!isAuthenticated) {
                    Text(
                        text = if (isArabic)
                            "هذه الميزة مخصصة للصانع فقط لسك هدايا جديدة للمنصة. يتطلب الأمر رمز التحقق السري الخاص بك:"
                        else
                            "Creator-only feature. Enter your private master minting key:",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraTextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = secretCode,
                        onValueChange = { secretCode = it },
                        label = { Text("رمز التحقق السري للصانع") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NovyraGold,
                            unfocusedBorderColor = NovyraBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = NovyraPink
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (secretCode.trim() == NovyraRepository.VIP_MASTER_MINT_CODE) {
                                isAuthenticated = true
                                errorMessage = null
                            } else {
                                val res = NovyraRepository.mintMasterGift(
                                    secretCode = secretCode,
                                    nameAr = "",
                                    nameEn = "",
                                    coinValue = 0,
                                    iconEmoji = "",
                                    rarity = "",
                                    colorHex = 0,
                                    creatorSignature = ""
                                )
                                if (res is NovyraRepository.MintResult.Error) {
                                    errorMessage = res.message
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isArabic) "تحقق وفتح الاستوديو 🔓" else "Verify Master Code",
                            color = NovyraBlack,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // Authenticated: Show Minting Creation Form
                    Text(
                        text = "✅ تم التحقق من هوية الصانع! يمكنك الآن سك هدية ملكية جديدة:",
                        style = MaterialTheme.typography.bodySmall,
                        color = NovyraEmerald
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = giftNameAr,
                        onValueChange = { giftNameAr = it },
                        label = { Text("اسم الهدية بالعربية (مثال: سيف المجد)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NovyraPurplePrimary,
                            unfocusedBorderColor = NovyraBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = giftEmoji,
                            onValueChange = { giftEmoji = it },
                            label = { Text("الأيقونة/إيموجي") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NovyraPurplePrimary,
                                unfocusedBorderColor = NovyraBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        OutlinedTextField(
                            value = giftValueStr,
                            onValueChange = { giftValueStr = it.filter { ch -> ch.isDigit() } },
                            label = { Text("القيمة بالعملات") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NovyraPurplePrimary,
                                unfocusedBorderColor = NovyraBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = creatorSignature,
                        onValueChange = { creatorSignature = it },
                        label = { Text("توقيع الصانع الرسمي") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NovyraPurplePrimary,
                            unfocusedBorderColor = NovyraBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            val value = giftValueStr.toLongOrNull() ?: 1000L
                            NovyraRepository.mintMasterGift(
                                secretCode = NovyraRepository.VIP_MASTER_MINT_CODE,
                                nameAr = if (giftNameAr.isBlank()) "هدية المجد الملكية" else giftNameAr,
                                nameEn = "Glory Royal Gift",
                                coinValue = value,
                                iconEmoji = if (giftEmoji.isBlank()) "🏆" else giftEmoji,
                                rarity = rarity,
                                colorHex = 0xFFF59E0B,
                                creatorSignature = creatorSignature
                            )
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isArabic) "سك ونشر الهدية فوراً في المتجر 🚀" else "Mint & Publish Live",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RechargeCoinsDialog(
    isArabic: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🪙 شحن باقات العملات الذهبية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NovyraGoldLight
                )

                Spacer(modifier = Modifier.height(12.dp))

                listOf(
                    Pair("5,000 عملة", "$4.99"),
                    Pair("15,000 عملة + 2000 بونص", "$12.99"),
                    Pair("50,000 عملة + تاج مجاني", "$39.99"),
                    Pair("150,000 عملة ملكية VIP", "$99.99")
                ).forEach { pack ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = NovyraCardDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = pack.first, color = Color.White, fontWeight = FontWeight.Bold)
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = NovyraGold),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = pack.second, color = NovyraBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        }
    }
}
