package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NovyraGold
import com.example.ui.theme.NovyraPink
import com.example.ui.theme.NovyraPurplePrimary

enum class NovyraTab(val titleAr: String, val titleEn: String) {
    HOME("الرئيسية", "Home"),
    SHORTS("شورتس", "Shorts"),
    CREATE("نشر", "Post"),
    LIVE("مباشر", "Live"),
    MESSAGES("الرسائل", "Chats"),
    PROFILE("حسابي", "Profile")
}

@Composable
fun NovyraBottomNavigation(
    selectedTab: NovyraTab,
    isArabic: Boolean,
    onTabSelected: (NovyraTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 6.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NovyraTab.values().forEach { tab ->
                val isSelected = tab == selectedTab

                if (tab == NovyraTab.CREATE) {
                    // Center Floating Highlight Button for Create / Post
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(NovyraPurplePrimary, NovyraPink)
                                )
                            )
                            .clickable { onTabSelected(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Create",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    val icon = getTabIcon(tab, isSelected)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(tab) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = if (isArabic) tab.titleAr else tab.titleEn,
                            tint = if (isSelected) NovyraGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isArabic) tab.titleAr else tab.titleEn,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) NovyraGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

private fun getTabIcon(tab: NovyraTab, isSelected: Boolean): ImageVector {
    return when (tab) {
        NovyraTab.HOME -> if (isSelected) Icons.Filled.Home else Icons.Outlined.Home
        NovyraTab.SHORTS -> if (isSelected) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle
        NovyraTab.CREATE -> Icons.Filled.Add
        NovyraTab.LIVE -> if (isSelected) Icons.Filled.LiveTv else Icons.Outlined.LiveTv
        NovyraTab.MESSAGES -> if (isSelected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
        NovyraTab.PROFILE -> if (isSelected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
    }
}
