package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

object NovyraRepository {

    // Master Secret Code requested by the user for VIP Gift Minting
    const val VIP_MASTER_MINT_CODE = "adhamdws123456789774904576"

    // Accounts for seamless switching & multi-user testing
    val creatorUser = User(
        id = "creator_adham_01",
        name = "أدهم (صانع المنصة)",
        username = "adham_creator",
        email = "dwsm6851@gmail.com",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
        coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1200",
        bio = "مطور ومؤسس منصة نوفيرا العالمية 👑 | الجيل القادم من المنصات الاجتماعية الفاخرة",
        isVerified = true,
        isCreator = true,
        isAdmin = true,
        followersCount = 485000,
        followingCount = 12,
        postsCount = 84,
        coinsBalance = 1500000,
        creatorEarnings = 48900.50,
        isPrivate = false
    )

    val vipUser = User(
        id = "vip_sarah_02",
        name = "سارة النور",
        username = "sarah_star",
        email = "sarah@novyra.com",
        avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400",
        coverUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=1200",
        bio = "صانعة محتوى مرئي وبثوث حية ✨ | سفيرة الهدايا الفاخرة في نوفيرا",
        isVerified = true,
        isCreator = true,
        isAdmin = false,
        followersCount = 192000,
        followingCount = 210,
        postsCount = 52,
        coinsBalance = 64200,
        creatorEarnings = 12400.00,
        isPrivate = false
    )

    val standardUser = User(
        id = "user_rayan_03",
        name = "ريان الأحمد",
        username = "rayan_live",
        email = "rayan@novyra.com",
        avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400",
        coverUrl = "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=1200",
        bio = "مهتم بالتقنية والذكاء الاصطناعي 🚀 مستكشف جديد في نوفيرا",
        isVerified = false,
        isCreator = false,
        isAdmin = false,
        followersCount = 1840,
        followingCount = 340,
        postsCount = 15,
        coinsBalance = 4500,
        creatorEarnings = 0.0,
        isPrivate = false
    )

    private val _currentUser = MutableStateFlow<User>(creatorUser)
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    private val _availableUsers = MutableStateFlow<List<User>>(listOf(creatorUser, vipUser, standardUser))
    val availableUsers: StateFlow<List<User>> = _availableUsers.asStateFlow()

    // Language setting: true = Arabic (RTL), false = English
    private val _isArabic = MutableStateFlow(true)
    val isArabic: StateFlow<Boolean> = _isArabic.asStateFlow()

    // Dark theme: true = Dark, false = Light
    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Global Active Broadcast Banner (for version updates & admin announcements)
    private val _activeBroadcastBanner = MutableStateFlow<AppNotification?>(
        AppNotification(
            id = "initial_launch",
            title = "أهلاً بكم في إطلاق نوفيرا v1.0 العالمي 👑",
            body = "منصة الجيل الجديد جاهزة بكافة الميزات: الفيديوهات، البث المباشر، الهدايا الملكية، ومساعد الذكاء الاصطناعي!",
            type = NotificationType.BROADCAST_SYSTEM,
            isBroadcast = true
        )
    )
    val activeBroadcastBanner: StateFlow<AppNotification?> = _activeBroadcastBanner.asStateFlow()

    // Master Minting Security System
    private val _failedMintAttempts = MutableStateFlow(0)
    val failedMintAttempts: StateFlow<Int> = _failedMintAttempts.asStateFlow()

    private val _isMintingLocked = MutableStateFlow(false)
    val isMintingLocked: StateFlow<Boolean> = _isMintingLocked.asStateFlow()

    // Official Luxury Gifts Catalog
    private val _giftsList = MutableStateFlow<List<DigitalGift>>(
        listOf(
            DigitalGift("g1", "نجمة نوفيرا", "Novyra Star", 50, "🌟", "عادي", 0xFFFBBF24),
            DigitalGift("g2", "الوردة المضيئة", "Luminous Rose", 100, "🌹", "نادر", 0xFFEC4899),
            DigitalGift("g3", "التاج الملكي", "Royal Crown", 500, "👑", "ملكي", 0xFFF59E0B),
            DigitalGift("g4", "الصقر الذهبي", "Golden Falcon", 1500, "🦅", "نادر", 0xFFD97706),
            DigitalGift("g5", "القصر الملكي", "Royal Palace", 5000, "🏰", "ملكي", 0xFFA855F7),
            DigitalGift("g6", "التنين الأسطوري", "Legendary Dragon", 10000, "🐉", "أسطوري", 0xFFEF4444),
            DigitalGift("g7", "المجرة الفلكية", "Cosmic Galaxy", 25000, "🌌", "أسطوري", 0xFF6366F1),
            DigitalGift("g8", "سفينة الفضاء", "Spaceship", 50000, "🚀", "أسطوري", 0xFF06B6D4),
            DigitalGift("g9", "جوهرة نوفيرا الفاخرة", "Novyra Gem", 100000, "💎", "أسطوري", 0xFF10B981)
        )
    )
    val giftsList: StateFlow<List<DigitalGift>> = _giftsList.asStateFlow()

    // Stories List
    private val _stories = MutableStateFlow<List<Story>>(
        listOf(
            Story("s1", creatorUser.id, creatorUser.name, creatorUser.avatarUrl, "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800", "كواليس تطوير خوارزمية التوصيات الجديدة في نوفيرا ⚡", "منذ ساعتين", 3840),
            Story("s2", vipUser.id, vipUser.name, vipUser.avatarUrl, "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=800", "استعدوا لأكبر بث مباشر الليلة الساعة 9 بتوقيت مكة! 🎙️", "منذ 4 ساعات", 2150),
            Story("s3", "u_tech", "نادي المطورين", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=400", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=800", "أول نظرة على ميزة الهدايا الرقمية ثلاثية الأبعاد 💎", "منذ 6 ساعات", 1890)
        )
    )
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()

    // Posts Feed
    private val _posts = MutableStateFlow<List<Post>>(
        listOf(
            Post(
                id = "p1",
                author = creatorUser,
                content = "يسعدني الإعلان رسميًا عن إطلاق منصة NOVYRA الاجتماعية العالمية! 🚀\nتصميم فاخر، فيديوهات قصيرة وشاملة، بثوث حية مع أروع الهدايا الرقمية، وبنية سحابية فائقة الأمان. مرحبًا بكل المبدعين وصناع المحتوى حول العالم! 👑",
                tags = listOf("نوفيرا", "الجيل_الجديد", "صناع_المحتوى", "بث_مباشر"),
                imageUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1000",
                likesCount = 2840,
                commentsCount = 312,
                sharesCount = 145,
                giftsReceivedCount = 89,
                timestamp = "منذ 35 دقيقة",
                comments = listOf(
                    Comment("c1", vipUser.id, vipUser.name, vipUser.avatarUrl, true, "ألف مبروك هذا الإنجاز الأسطوري! تجربة الاستخدام تفوق الخيال 👑🔥", "منذ 20 دقيقة", 45),
                    Comment("c2", standardUser.id, standardUser.name, standardUser.avatarUrl, false, "السرعة والتصميم الأسود والذهبي فخم جداً! بالتوفيق يا مبدع", "منذ 10 دقائق", 18)
                )
            ),
            Post(
                id = "p2",
                author = vipUser,
                content = "أجواء البث المباشر أمس كانت أسطورية! شكراً لكل من أهداني التاج الملكي والصقر الذهبي 🦅👑\nنلتقي اليوم في تمام الساعة التاسعة في بث مباشر حصري لأعضاء نادي نوفيرا.",
                tags = listOf("بثوث_نوفيرا", "هدايا_فاخرة", "لايف"),
                imageUrl = "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=1000",
                likesCount = 1420,
                commentsCount = 98,
                sharesCount = 67,
                giftsReceivedCount = 54,
                timestamp = "منذ 3 ساعات",
                comments = listOf(
                    Comment("c3", creatorUser.id, creatorUser.name, creatorUser.avatarUrl, true, "بث رائع ومحتوى راقٍ دائماً يا سارة! تستحقين كل الدعم", "منذ ساعتين", 32)
                )
            ),
            Post(
                id = "p3",
                author = standardUser,
                content = "سجلت رسالة صوتية تجريبية باستخدام ميكروفون التطبيق، ونقاء الصوت مع معالجة الضوضاء خيالية! استمعوا إليها وشاركوني رأيكم 🎙️",
                tags = listOf("رسائل_صوتية", "نوفيرا_صوت", "بودكاست"),
                audioDurationSec = 28,
                audioWaveform = listOf(0.3f, 0.5f, 0.8f, 0.4f, 0.9f, 0.7f, 0.4f, 0.6f, 0.85f, 0.5f, 0.2f, 0.7f, 0.95f, 0.6f, 0.4f, 0.8f, 0.3f),
                likesCount = 420,
                commentsCount = 26,
                sharesCount = 12,
                giftsReceivedCount = 8,
                timestamp = "منذ 5 ساعات"
            )
        )
    )
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()

    // Shorts List
    private val _shorts = MutableStateFlow<List<ShortVideo>>(
        listOf(
            ShortVideo(
                id = "sh1",
                author = creatorUser,
                title = "كيف تصنع هوية رقمية خارقة في نوفيرا 👑",
                description = "نصائح حصرية لصناع المحتوى في المنصة الجديدة لتحقيق أعلى انتشار وتفاعل!",
                tags = listOf("شورتس", "نصائح_تقنية", "نوفيرا_كريتور"),
                videoGradientColors = listOf(0xFF2E0854, 0xFF120E22),
                likesCount = 89400,
                commentsCount = 4210,
                soundTitle = "نوفيرا الملكي - أدهم"
            ),
            ShortVideo(
                id = "sh2",
                author = vipUser,
                title = "فتح الهدايا الملكية: التنين والصقر الذهبي 🐉🦅",
                description = "شاهدوا مؤثرات الإهداء الفاخرة أثناء البث المباشر، شيء مبهر بصرياً!",
                tags = listOf("هدايا", "بث_مباشر", "تريند"),
                videoGradientColors = listOf(0xFF4A0E4E, 0xFF17082A),
                likesCount = 64300,
                commentsCount = 3150,
                soundTitle = "موسيقى التنين الأسطوري"
            ),
            ShortVideo(
                id = "sh3",
                author = standardUser,
                title = "تحدي 60 ثانية: تجربة كل ميزات المنصة ⚡",
                description = "من الرسائل المشفرة وحتى الاستكشاف الذكي والقصص التفاعلية!",
                tags = listOf("تحدي", "استكشاف", "نوفيرا"),
                videoGradientColors = listOf(0xFF0F172A, 0xFF1E1B4B),
                likesCount = 31200,
                commentsCount = 1420,
                soundTitle = "إيقاع السرعة الإلكتروني"
            )
        )
    )
    val shorts: StateFlow<List<ShortVideo>> = _shorts.asStateFlow()

    // Live Streams
    private val _liveStreams = MutableStateFlow<List<LiveStream>>(
        listOf(
            LiveStream(
                id = "live_01",
                host = vipUser,
                title = "ليلة الإطلاق الكبرى 👑 احتفال وصول أول 100 ألف مستخدم!",
                category = "حفلات وبثوث مباشرة",
                viewersCount = 14850,
                previewGradient = listOf(0xFF4A0E4E, 0xFF17082A),
                liveMessages = listOf(
                    Comment("lm1", "u1", "أحمد علي", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200", false, "منورين يا جماعة البث أسطوري! 🚀"),
                    Comment("lm2", "u2", "ليلى خالد", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200", true, "أرسلت لك وردة مضيئة الآن 🌹✨"),
                    Comment("lm3", creatorUser.id, creatorUser.name, creatorUser.avatarUrl, true, "تحية خاصة لكل الحاضرين في بث نوفيرا الرسمي 👑")
                )
            ),
            LiveStream(
                id = "live_02",
                host = standardUser,
                title = "حوار مفتوح: مستقبل شبكات التواصل والذكاء الاصطناعي 🤖",
                category = "تقنية ونقاشات",
                viewersCount = 3420,
                previewGradient = listOf(0xFF0B2545, 0xFF134074)
            )
        )
    )
    val liveStreams: StateFlow<List<LiveStream>> = _liveStreams.asStateFlow()

    // Conversations / Direct Messages
    private val _conversations = MutableStateFlow<List<ChatConversation>>(
        listOf(
            ChatConversation(
                id = "conv_sarah",
                participant = vipUser,
                lastMessage = "شكراً جزيلاً! جربت ميزة الهدايا الفاخرة وكانت ممتازة 👑",
                lastMessageTime = "10:45 ص",
                unreadCount = 1,
                messages = listOf(
                    DirectMessage("m1", vipUser.id, creatorUser.id, "مرحباً أدهم، المنصة تبدو رائعة للغاية!", timestamp = "10:30 ص", isSentByMe = false),
                    DirectMessage("m2", creatorUser.id, vipUser.id, "أهلاً سارة، تسعدني مشاركتك ودعمك المستمر لنوفيرا!", timestamp = "10:35 ص", isSentByMe = true),
                    DirectMessage("m3", vipUser.id, creatorUser.id, "شكراً جزيلاً! جربت ميزة الهدايا الفاخرة وكانت ممتازة 👑", timestamp = "10:45 ص", isSentByMe = false)
                )
            ),
            ChatConversation(
                id = "conv_rayan",
                participant = standardUser,
                lastMessage = "هل يمكنني الانضمام كصانع محتوى معتمد؟",
                lastMessageTime = "أمس",
                unreadCount = 0,
                messages = listOf(
                    DirectMessage("m4", standardUser.id, creatorUser.id, "السلام عليكم، هل يمكنني الانضمام كصانع محتوى معتمد؟", timestamp = "أمس", isSentByMe = false),
                    DirectMessage("m5", creatorUser.id, standardUser.id, "وعليكم السلام ريان، بالتأكيد! يمكنك تقديم طلب التوثيق من إعدادات حسابك.", timestamp = "أمس", isSentByMe = true)
                )
            )
        )
    )
    val conversations: StateFlow<List<ChatConversation>> = _conversations.asStateFlow()

    // Notifications List
    private val _notifications = MutableStateFlow<List<AppNotification>>(
        listOf(
            AppNotification("n1", "هدية ملكية جديدة! 👑", "أرسلت سارة النور هدية 'التاج الملكي' إليك.", "منذ 15 دقيقة", NotificationType.GIFT_RECEIVED),
            AppNotification("n2", "إشعار نظام رسمي", "تم تفعيل حماية الحسابات والتحقق الثنائي لجميع صناع المحتوى.", "منذ ساعة", NotificationType.BROADCAST_SYSTEM, isBroadcast = true),
            AppNotification("n3", "متابع جديد", "بدأ ريان الأحمد بمتابعة حسابك.", "منذ 3 ساعات", NotificationType.NEW_FOLLOWER),
            AppNotification("n4", "بث مباشر الآن", "بدأت سارة النور بثاً مباشراً بعنوان 'ليلة الإطلاق الكبرى'.", "منذ 4 ساعات", NotificationType.LIVE_STARTED)
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    // Switch current user profile (Google login simulation / profile switch)
    fun switchUser(user: User) {
        _currentUser.value = user
    }

    fun toggleLanguage() {
        _isArabic.value = !_isArabic.value
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun dismissBroadcastBanner() {
        _activeBroadcastBanner.value = null
    }

    // Creator Broadcast Announcement Function (User Requirement: يوصل لكل المستخدمين)
    fun broadcastToAllUsers(title: String, body: String, isUpdateAlert: Boolean = false) {
        val newNotif = AppNotification(
            id = UUID.randomUUID().toString(),
            title = title,
            body = body,
            timestamp = "الآن",
            type = if (isUpdateAlert) NotificationType.BROADCAST_SYSTEM else NotificationType.CREATOR_ALERT,
            isBroadcast = true
        )
        _notifications.value = listOf(newNotif) + _notifications.value
        _activeBroadcastBanner.value = newNotif
    }

    // Toggle Post Like
    fun togglePostLike(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val newLiked = !post.isLiked
                val newCount = if (newLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
                post.copy(isLiked = newLiked, likesCount = newCount)
            } else post
        }
    }

    // Add Comment to Post
    fun addPostComment(postId: String, commentText: String) {
        if (commentText.isBlank()) return
        val user = _currentUser.value
        val newComment = Comment(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            userName = user.name,
            userAvatar = user.avatarUrl,
            isVerified = user.isVerified,
            content = commentText,
            timestamp = "الآن"
        )
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                post.copy(
                    comments = listOf(newComment) + post.comments,
                    commentsCount = post.commentsCount + 1
                )
            } else post
        }
    }

    // Create New Post
    fun createPost(content: String, tags: List<String>, imageUrl: String?, audioDurationSec: Int?) {
        val user = _currentUser.value
        val newPost = Post(
            id = UUID.randomUUID().toString(),
            author = user,
            content = content,
            tags = tags,
            imageUrl = imageUrl,
            audioDurationSec = audioDurationSec,
            audioWaveform = if (audioDurationSec != null) listOf(0.4f, 0.7f, 0.9f, 0.5f, 0.8f, 0.6f, 0.3f, 0.9f, 0.6f, 0.4f) else emptyList(),
            timestamp = "الآن"
        )
        _posts.value = listOf(newPost) + _posts.value
    }

    // Send Digital Gift
    fun sendGift(recipientId: String, gift: DigitalGift): Boolean {
        val user = _currentUser.value
        if (user.coinsBalance < gift.coinValue) {
            return false // Insufficient balance
        }
        // Deduct coins
        _currentUser.value = user.copy(coinsBalance = user.coinsBalance - gift.coinValue)

        // Add notification
        val notif = AppNotification(
            id = UUID.randomUUID().toString(),
            title = "تم إرسال هدية بنجاح! ${gift.iconEmoji}",
            body = "أرسلت هدية '${gift.nameAr}' بقيمة ${gift.coinValue} عملة.",
            type = NotificationType.GIFT_RECEIVED
        )
        _notifications.value = listOf(notif) + _notifications.value
        return true
    }

    // VIP Master Gift Minting Protected by exact user secret code "adhamdws123456789774904576"
    sealed class MintResult {
        object Success : MintResult()
        data class Error(val message: String) : MintResult()
        object Locked : MintResult()
    }

    fun mintMasterGift(
        secretCode: String,
        nameAr: String,
        nameEn: String,
        coinValue: Long,
        iconEmoji: String,
        rarity: String,
        colorHex: Long,
        creatorSignature: String
    ): MintResult {
        if (_isMintingLocked.value) {
            return MintResult.Locked
        }

        if (secretCode.trim() != VIP_MASTER_MINT_CODE) {
            val attempts = _failedMintAttempts.value + 1
            _failedMintAttempts.value = attempts
            if (attempts >= 3) {
                _isMintingLocked.value = true
                return MintResult.Locked
            }
            return MintResult.Error("الرمز السري غير صحيح! المحاولات المتبقية: ${3 - attempts}")
        }

        // Code correct! Reset attempts and mint
        _failedMintAttempts.value = 0
        val newGift = DigitalGift(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            nameAr = nameAr,
            nameEn = nameEn,
            coinValue = coinValue,
            iconEmoji = iconEmoji,
            rarity = rarity,
            accentColorHex = colorHex,
            isCustomMinted = true,
            creatorNote = "تم سك الهدية الملكية بتوقيع الصانع: $creatorSignature"
        )

        _giftsList.value = _giftsList.value + newGift

        // Broadcast announcement to all users!
        broadcastToAllUsers(
            title = "✨ هدية ملكية حصرية جديدة في المتجر!",
            body = "أعلن الصانع عن إطلاق هدية '${newGift.nameAr}' (${newGift.iconEmoji}) بقيمة ${newGift.coinValue} عملة."
        )

        return MintResult.Success
    }

    // Send Message in Chat
    fun sendMessage(conversationId: String, text: String, audioPath: String? = null, audioDurationSec: Int? = null) {
        val user = _currentUser.value
        val newMsg = DirectMessage(
            id = UUID.randomUUID().toString(),
            senderId = user.id,
            recipientId = "recipient",
            text = text,
            audioPath = audioPath,
            audioDurationSec = audioDurationSec,
            timestamp = "الآن",
            isRead = false,
            isSentByMe = true
        )

        _conversations.value = _conversations.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    lastMessage = if (audioPath != null) "🎙️ رسالة صوتية (${audioDurationSec ?: 0} ث)" else text,
                    lastMessageTime = "الآن",
                    messages = conv.messages + newMsg
                )
            } else conv
        }
    }

    // Send Live Stream Message
    fun sendLiveMessage(liveStreamId: String, messageText: String) {
        val user = _currentUser.value
        val newComment = Comment(
            id = UUID.randomUUID().toString(),
            userId = user.id,
            userName = user.name,
            userAvatar = user.avatarUrl,
            isVerified = user.isVerified,
            content = messageText,
            timestamp = "الآن"
        )

        _liveStreams.value = _liveStreams.value.map { stream ->
            if (stream.id == liveStreamId) {
                stream.copy(liveMessages = stream.liveMessages + newComment)
            } else stream
        }
    }
}
