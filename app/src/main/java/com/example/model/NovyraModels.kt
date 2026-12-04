package com.example.model

data class User(
    val id: String,
    val name: String,
    val username: String,
    val email: String = "",
    val avatarUrl: String,
    val coverUrl: String = "",
    val bio: String = "",
    val isVerified: Boolean = false,
    val isCreator: Boolean = false,
    val isAdmin: Boolean = false,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
    val coinsBalance: Long = 12500,
    val creatorEarnings: Double = 3450.00,
    val isPrivate: Boolean = false,
    val isFollowing: Boolean = false
)

data class Story(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val mediaUrl: String,
    val caption: String = "",
    val timestamp: String = "منذ ساعة",
    val viewsCount: Int = 1420,
    val isViewed: Boolean = false
)

data class Comment(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val isVerified: Boolean = false,
    val content: String,
    val timestamp: String = "الآن",
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

data class Post(
    val id: String,
    val author: User,
    val content: String,
    val tags: List<String> = emptyList(),
    val imageUrl: String? = null,
    val audioDurationSec: Int? = null,
    val audioWaveform: List<Float> = emptyList(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val giftsReceivedCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val timestamp: String = "الآن",
    val comments: List<Comment> = emptyList()
)

data class ShortVideo(
    val id: String,
    val author: User,
    val title: String,
    val description: String,
    val tags: List<String> = emptyList(),
    val videoGradientColors: List<Long> = listOf(0xFF2E0854, 0xFF120E22),
    val durationSec: Int = 45,
    val likesCount: Int = 34200,
    val commentsCount: Int = 1850,
    val sharesCount: Int = 620,
    val bookmarksCount: Int = 940,
    val soundTitle: String = "صوت نوفيرا الأصلي - أدهم",
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val subtitles: List<String> = listOf("مرحباً بكم في منصة نوفيرا العالمية", "أول منصة تدمج البث والهدايا الفاخرة", "انضم للمستقبل الآن!")
)

data class LiveStream(
    val id: String,
    val host: User,
    val title: String,
    val category: String = "بث مباشر ترفيهي",
    val viewersCount: Int = 4820,
    val isLive: Boolean = true,
    val previewGradient: List<Long> = listOf(0xFF4A0E4E, 0xFF1A0933),
    val liveMessages: List<Comment> = emptyList()
)

data class DigitalGift(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val coinValue: Long,
    val iconEmoji: String,
    val rarity: String, // "عادي", "نادر", "ملكي", "أسطوري"
    val accentColorHex: Long = 0xFFF59E0B,
    val isCustomMinted: Boolean = false,
    val creatorNote: String? = null
)

data class DirectMessage(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val text: String = "",
    val audioPath: String? = null,
    val audioDurationSec: Int? = null,
    val imageUrl: String? = null,
    val timestamp: String = "10:45 ص",
    val isRead: Boolean = true,
    val isSentByMe: Boolean = false
)

data class ChatConversation(
    val id: String,
    val participant: User,
    val lastMessage: String,
    val lastMessageTime: String,
    val unreadCount: Int = 0,
    val isOnline: Boolean = true,
    val messages: List<DirectMessage> = emptyList()
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String = "الآن",
    val type: NotificationType,
    val isRead: Boolean = false,
    val isBroadcast: Boolean = false,
    val actionUrl: String? = null
)

enum class NotificationType {
    LIKE,
    COMMENT,
    GIFT_RECEIVED,
    NEW_FOLLOWER,
    LIVE_STARTED,
    BROADCAST_SYSTEM,
    CREATOR_ALERT
}
