package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.NovyraRepository
import com.example.model.User
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    currentUser: User,
    availableUsers: List<User>,
    isArabic: Boolean,
    onOpenGiftsStore: () -> Unit,
    onOpenBroadcastAdmin: () -> Unit
) {
    var showAccountSwitchDialog by remember { mutableStateOf(false) }
    var showGoogleSignInDialog by remember { mutableStateOf(false) }
    var showEarningsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 95.dp)
    ) {
        // Cover & Avatar Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                if (currentUser.coverUrl.isNotBlank()) {
                    AsyncImage(
                        model = currentUser.coverUrl,
                        contentDescription = "Cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(NovyraPurpleDark, NovyraSurfaceDark)
                                )
                            )
                    )
                }

                // Top right actions: Switch account & Google Sign-In
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { showGoogleSignInDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.Black.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("G Google", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    FilledTonalButton(
                        onClick = { showAccountSwitchDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = NovyraPurplePrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(if (isArabic) "تبديل الحساب" else "Switch", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }

        // Profile Details & Stats
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .offset(y = (-45).dp)
            ) {
                // Avatar + Verification
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .border(3.dp, NovyraGold, CircleShape)
                            .background(NovyraCardDark)
                    ) {
                        AsyncImage(
                            model = currentUser.avatarUrl,
                            contentDescription = currentUser.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenGiftsStore,
                            colors = ButtonDefaults.buttonColors(containerColor = NovyraGoldContainer),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(text = "👑 متجر الهدايا", color = NovyraGoldLight, fontWeight = FontWeight.Bold)
                        }

                        if (currentUser.isAdmin || currentUser.isCreator) {
                            IconButton(
                                onClick = onOpenBroadcastAdmin,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(NovyraPurplePrimary)
                            ) {
                                Icon(imageVector = Icons.Default.Campaign, contentDescription = "Broadcast", tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Name & Handle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentUser.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    if (currentUser.isVerified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Badge",
                            tint = NovyraGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (currentUser.isCreator) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(containerColor = NovyraPurplePrimary) {
                            Text(text = "CREATOR 👑", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "@${currentUser.username} • UID: ${currentUser.id}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NovyraTextSecondary
                )

                if (currentUser.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentUser.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats Cards
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = NovyraCardDarkElevated)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(title = if (isArabic) "المتابعون" else "Followers", value = formatCount(currentUser.followersCount))
                        ProfileStatItem(title = if (isArabic) "أتابعهم" else "Following", value = formatCount(currentUser.followingCount))
                        ProfileStatItem(title = if (isArabic) "المنشورات" else "Posts", value = currentUser.postsCount.toString())
                        ProfileStatItem(title = if (isArabic) "العملات" else "Coins", value = "${currentUser.coinsBalance} 🪙")
                    }
                }

                // Creator Earnings Card (if Creator)
                if (currentUser.isCreator) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEarningsDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NovyraGoldContainer),
                        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NovyraGold, NovyraPurplePrimary)))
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
                                Text(text = "💎", fontSize = 26.sp)
                                Column {
                                    Text(
                                        text = if (isArabic) "أرباح صانع المحتوى المؤهلة" else "Creator Royalty Earnings",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NovyraGoldLight
                                    )
                                    Text(
                                        text = "$${currentUser.creatorEarnings} USD",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }

                            Button(
                                onClick = { showEarningsDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NovyraGold),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(if (isArabic) "سحب الأرباح" else "Withdraw", color = NovyraBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Settings & Options List
                Text(
                    text = if (isArabic) "إعدادات المنصة والأمان 🛡️" else "Platform & Privacy Settings",
                    style = MaterialTheme.typography.titleSmall,
                    color = NovyraGoldLight,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                ProfileSettingTile(
                    icon = Icons.Default.Security,
                    title = if (isArabic) "الحماية والتشفير السحابي" else "Cloud Security & E2EE",
                    subtitle = if (isArabic) "الحساب محمي بنظام الأمان العالمي" else "Active zero-trust shield"
                )

                ProfileSettingTile(
                    icon = Icons.Default.Lock,
                    title = if (isArabic) "نوع الحساب (عام / خاص)" else "Account Privacy",
                    subtitle = if (currentUser.isPrivate) "خاص بالمتابعين فقط" else "عام لجميع المستخدمين"
                )

                ProfileSettingTile(
                    icon = Icons.Default.VerifiedUser,
                    title = if (isArabic) "شروط التوثيق وصناع المحتوى" else "Verification & Creator Program",
                    subtitle = if (currentUser.isVerified) "حساب موثق رسميًا بالتاج الملكي" else "مؤهل لتقديم طلب التوثيق"
                )
            }
        }
    }

    // Switch Account Modal
    if (showAccountSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showAccountSwitchDialog = false },
            title = { Text(if (isArabic) "تبديل حساب المستخدم (اختبار متعدد)" else "Switch User Profile", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableUsers.forEach { user ->
                        val isCurrent = user.id == currentUser.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    NovyraRepository.switchUser(user)
                                    showAccountSwitchDialog = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) NovyraPurpleDark else NovyraCardDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = user.avatarUrl,
                                    contentDescription = user.name,
                                    modifier = Modifier.size(36.dp).clip(CircleShape)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = user.name, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(text = "@${user.username}", color = NovyraTextSecondary, fontSize = 11.sp)
                                }
                                if (isCurrent) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = NovyraGold)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAccountSwitchDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel", color = NovyraGold)
                }
            },
            containerColor = NovyraCardDarkElevated
        )
    }

    // Google Sign-In Dialog
    if (showGoogleSignInDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleSignInDialog = false },
            title = { Text("تسجيل الدخول باستخدام Google", color = Color.White) },
            text = {
                Column {
                    Text(
                        text = "نظام المتابعة باستخدام حساب Google يدعم أي حساب شخصي مستقل لكل مستخدم، مع حفظ البيانات والصلاحيات بأمان تام.",
                        color = NovyraTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "الحساب الحالي المسجل: ${currentUser.email.ifBlank { "Google ID: " + currentUser.username }}",
                        color = NovyraGoldLight,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGoogleSignInDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NovyraPurplePrimary)
                ) {
                    Text("تم التسجيل والمزامنة", color = Color.White)
                }
            },
            containerColor = NovyraCardDarkElevated
        )
    }

    // Earnings Dialog
    if (showEarningsDialog) {
        AlertDialog(
            onDismissRequest = { showEarningsDialog = false },
            title = { Text("سحب أرباح الهدايا والاشتراكات 💵", color = Color.White) },
            text = {
                Column {
                    Text(text = "رصيدك المتاح للسحب الفوري:", color = NovyraTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "$${currentUser.creatorEarnings} USD", style = MaterialTheme.typography.titleLarge, color = NovyraGoldLight, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "طرق التحويل المدعومة: الحساب البنكي المباشر، PayPal، أو محفظة العملات الرقمية.", color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { showEarningsDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = NovyraGold)) {
                    Text("تأكيد طلب التحويل", color = NovyraBlack, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = NovyraCardDarkElevated
        )
    }
}

@Composable
fun ProfileStatItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = NovyraTextSecondary)
    }
}

@Composable
fun ProfileSettingTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = NovyraGold, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Text(text = subtitle, color = NovyraTextSecondary, style = MaterialTheme.typography.labelSmall)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = NovyraTextSecondary, modifier = Modifier.size(18.dp))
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
