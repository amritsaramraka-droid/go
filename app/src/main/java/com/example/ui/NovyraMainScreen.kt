package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.NovyraRepository
import com.example.model.DigitalGift
import com.example.model.Post
import com.example.ui.ai.NovyraAiScreen
import com.example.ui.components.*
import com.example.ui.create.CreatePostScreen
import com.example.ui.gifts.GiftsStoreScreen
import com.example.ui.home.HomeScreen
import com.example.ui.live.LiveScreen
import com.example.ui.messages.MessagesScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.shorts.ShortsScreen

@Composable
fun NovyraMainScreen() {
    val currentUser by NovyraRepository.currentUser.collectAsState()
    val availableUsers by NovyraRepository.availableUsers.collectAsState()
    val posts by NovyraRepository.posts.collectAsState()
    val stories by NovyraRepository.stories.collectAsState()
    val shorts by NovyraRepository.shorts.collectAsState()
    val liveStreams by NovyraRepository.liveStreams.collectAsState()
    val gifts by NovyraRepository.giftsList.collectAsState()
    val conversations by NovyraRepository.conversations.collectAsState()
    val notifications by NovyraRepository.notifications.collectAsState()
    val activeBanner by NovyraRepository.activeBroadcastBanner.collectAsState()
    val isArabic by NovyraRepository.isArabic.collectAsState()

    var currentTab by remember { mutableStateOf(NovyraTab.HOME) }

    // Dialog & overlay states
    var showGiftsStore by remember { mutableStateOf(false) }
    var showAiScreen by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }

    // Celebratory gift animation overlay state
    var activeGiftCelebration by remember { mutableStateOf<DigitalGift?>(null) }

    // Back handling
    BackHandler(enabled = currentTab != NovyraTab.HOME || showGiftsStore || showAiScreen) {
        when {
            showGiftsStore -> showGiftsStore = false
            showAiScreen -> showAiScreen = false
            currentTab != NovyraTab.HOME -> currentTab = NovyraTab.HOME
        }
    }

    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Scaffold(
                topBar = {
                    if (currentTab != NovyraTab.SHORTS) {
                        NovyraTopBar(
                            currentUser = currentUser,
                            isArabic = isArabic,
                            isDarkTheme = true,
                            unreadNotificationsCount = notifications.count { !it.isRead },
                            onToggleLanguage = { NovyraRepository.toggleLanguage() },
                            onToggleTheme = { NovyraRepository.toggleTheme() },
                            onOpenAi = { showAiScreen = true },
                            onOpenNotifications = { showNotificationsDialog = true },
                            onOpenSearch = { showSearchDialog = true },
                            onOpenBroadcastAdmin = { showBroadcastDialog = true }
                        )
                    }
                },
                bottomBar = {
                    NovyraBottomNavigation(
                        selectedTab = currentTab,
                        isArabic = isArabic,
                        onTabSelected = { tab ->
                            currentTab = tab
                        }
                    )
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // System Broadcast Announcement Banner (if any)
                    activeBanner?.let { banner ->
                        if (currentTab != NovyraTab.SHORTS) {
                            BroadcastNotificationBanner(
                                notification = banner,
                                isArabic = isArabic,
                                onDismiss = { NovyraRepository.dismissBroadcastBanner() }
                            )
                        }
                    }

                    // Main Content Switcher
                    Crossfade(
                        targetState = currentTab,
                        label = "tab_fade",
                        modifier = Modifier.fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            NovyraTab.HOME -> {
                                HomeScreen(
                                    posts = posts,
                                    stories = stories,
                                    isArabic = isArabic,
                                    onLikePost = { postId -> NovyraRepository.togglePostLike(postId) },
                                    onAddComment = { postId, text -> NovyraRepository.addPostComment(postId, text) },
                                    onSendGiftToPost = { post ->
                                        // Pick first gift or open store
                                        gifts.firstOrNull()?.let { g ->
                                            if (NovyraRepository.sendGift(post.author.id, g)) {
                                                activeGiftCelebration = g
                                            } else {
                                                showGiftsStore = true
                                            }
                                        }
                                    },
                                    onOpenGiftsStore = { showGiftsStore = true }
                                )
                            }
                            NovyraTab.SHORTS -> {
                                ShortsScreen(
                                    shorts = shorts,
                                    isArabic = isArabic,
                                    onSendGift = { g ->
                                        if (NovyraRepository.sendGift("creator", g)) {
                                            activeGiftCelebration = g
                                        } else {
                                            showGiftsStore = true
                                        }
                                    },
                                    onOpenGiftsStore = { showGiftsStore = true }
                                )
                            }
                            NovyraTab.CREATE -> {
                                CreatePostScreen(
                                    isArabic = isArabic,
                                    onPostCreated = {
                                        currentTab = NovyraTab.HOME
                                    },
                                    onCancel = {
                                        currentTab = NovyraTab.HOME
                                    }
                                )
                            }
                            NovyraTab.LIVE -> {
                                LiveScreen(
                                    currentUser = currentUser,
                                    liveStreams = liveStreams,
                                    gifts = gifts,
                                    isArabic = isArabic,
                                    onSendGift = { g ->
                                        if (NovyraRepository.sendGift("live_host", g)) {
                                            activeGiftCelebration = g
                                        } else {
                                            showGiftsStore = true
                                        }
                                    },
                                    onOpenGiftsStore = { showGiftsStore = true }
                                )
                            }
                            NovyraTab.MESSAGES -> {
                                MessagesScreen(
                                    currentUser = currentUser,
                                    conversations = conversations,
                                    isArabic = isArabic
                                )
                            }
                            NovyraTab.PROFILE -> {
                                ProfileScreen(
                                    currentUser = currentUser,
                                    availableUsers = availableUsers,
                                    isArabic = isArabic,
                                    onOpenGiftsStore = { showGiftsStore = true },
                                    onOpenBroadcastAdmin = { showBroadcastDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            // Fullscreen Gift Celebration Overlay
            activeGiftCelebration?.let { gift ->
                GiftAnimationOverlay(
                    gift = gift,
                    recipientName = if (isArabic) "صانع المحتوى الملكي" else "Royal Creator",
                    onDismiss = { activeGiftCelebration = null }
                )
            }

            // Gifts Store Fullscreen Dialog / Screen
            if (showGiftsStore) {
                GiftsStoreScreen(
                    currentUser = currentUser,
                    gifts = gifts,
                    isArabic = isArabic,
                    onSendGift = { g ->
                        if (NovyraRepository.sendGift("creator", g)) {
                            activeGiftCelebration = g
                        }
                    },
                    onClose = { showGiftsStore = false }
                )
            }

            // AI Assistant Screen
            if (showAiScreen) {
                NovyraAiScreen(
                    currentUser = currentUser,
                    isArabic = isArabic,
                    onClose = { showAiScreen = false }
                )
            }

            // Broadcast Admin Dialog
            if (showBroadcastDialog) {
                BroadcastAdminDialog(
                    isArabic = isArabic,
                    onSendBroadcast = { title, body, isUpdate ->
                        NovyraRepository.broadcastToAllUsers(title, body, isUpdate)
                    },
                    onDismiss = { showBroadcastDialog = false }
                )
            }

            // Notifications Sheet
            if (showNotificationsDialog) {
                NotificationsDialog(
                    notifications = notifications,
                    isArabic = isArabic,
                    onDismiss = { showNotificationsDialog = false }
                )
            }

            // Search Dialog
            if (showSearchDialog) {
                SearchDialog(
                    users = availableUsers,
                    posts = posts,
                    isArabic = isArabic,
                    onDismiss = { showSearchDialog = false }
                )
            }
        }
    }
}
