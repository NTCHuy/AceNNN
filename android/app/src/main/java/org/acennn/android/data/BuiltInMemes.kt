package org.acennn.android.data

import kotlin.random.Random

enum class MemeSourceKind {
    BUILTIN_ART,
    CUSTOM_IMAGE,
    CUSTOM_TEXT,
    COMMUNITY_IMAGE,
    COMMUNITY_TEXT,
}

data class RescueMeme(
    val id: String,
    val sourceId: String,
    val kind: MemeSourceKind,
    val tag: String,
    val headline: String,
    val punchline: String,
    val localImagePath: String? = null,
    val imageUrl: String? = null,
    val imageDataUrl: String? = null,
)

data class BuiltInMemeSpec(
    val id: String,
    val tag: LocalizedString,
    val headline: LocalizedString,
    val punchline: LocalizedString,
)

val BUILTIN_MEMES: List<BuiltInMemeSpec> = listOf(
    BuiltInMemeSpec(
        id = "autopilot-caught",
        tag = LocalizedString("AUTOPILOT DISENGAGED", "ĐÃ NGẮT CHẾ ĐỘ VÔ THỨC"),
        headline = LocalizedString(
            "Whoa there, Captain Autopilot!",
            "Ấy khoan nào, Cơ trưởng Vô Thức!",
        ),
        punchline = LocalizedString(
            "Your thumb reached that app before your prefrontal cortex even loaded. Good catch—no shame, just a quick plot twist.",
            "Ngón tay bạn nhanh hơn cả lúc não kịp nghĩ. Bắt bài kịp rồi—không có gì phải áy náy, đổi kịch bản thôi!",
        ),
    ),
    BuiltInMemeSpec(
        id = "capybara-surf",
        tag = LocalizedString("URGE SURFING 101", "LƯỚT SÓNG CẢM XÚC"),
        headline = LocalizedString(
            "Be like the zen capybara.",
            "Bình tĩnh như chú Capybara này nhé.",
        ),
        punchline = LocalizedString(
            "Cravings are just ocean waves: they peak in ~10 minutes and crash on their own if you don't feed them.",
            "Cơn thôi thúc chỉ giống một con sóng thôi: lên đỉnh khoảng 10 phút rồi tự tan nếu mình không chạy theo nó.",
        ),
    ),
    BuiltInMemeSpec(
        id = "cat-on-keyboard",
        tag = LocalizedString("EMERGENCY INTERVENTION", "CAN THIỆP KHẨN CẤP"),
        headline = LocalizedString(
            "The council of cats has paused your scroll.",
            "Hội đồng Mèo đã tạm dừng màn hình này.",
        ),
        punchline = LocalizedString(
            "You're probably just tired, bored, or needing a 30-second reset. Stand up, stretch, and claim an easy win.",
            "Khả năng cao là bạn chỉ đang hơi mệt, hơi chán, hoặc cần đổi không khí 30 giây thôi. Đứng dậy vươn vai làm 1 bước nhỏ nhé!",
        ),
    ),
    BuiltInMemeSpec(
        id = "dopamine-upgrade",
        tag = LocalizedString("BRAIN TRADE OFFER", "KÈO ĐỔI DOPAMINE"),
        headline = LocalizedString(
            "Trade cheap dopamine for the good stuff?",
            "Đổi dopamine rẻ tiền lấy cảm giác tự hào thật không?",
        ),
        punchline = LocalizedString(
            "5 minutes from now, Future You is going to feel SO much better knowing you spent 30 seconds on your actual hobby.",
            "Chỉ 5 phút nữa thôi, phiên bản tương lai của bạn sẽ cực kỳ vui vì bạn đã chọn dành 30 giây cho sở thích của chính mình.",
        ),
    ),
    BuiltInMemeSpec(
        id = "side-quest",
        tag = LocalizedString("NEW SIDE QUEST", "NHIỆM VỤ PHỤ MỚI"),
        headline = LocalizedString(
            "Plot twist: a 30-second side quest appeared!",
            "Bẻ lái nhẹ: Một nhiệm vụ phụ 30 giây vừa xuất hiện!",
        ),
        punchline = LocalizedString(
            "You don't need to be a monk today. Just do one tiny 30-second micro-action and collect +100 Resilience XP.",
            "Không cần phải gồng làm thánh nhân đâu. Chỉ cần làm đúng 1 hành động tí hon trong 30 giây để nhận +100 XP bản lĩnh.",
        ),
    ),
    BuiltInMemeSpec(
        id = "sleepy-owl",
        tag = LocalizedString("HALT CHECK-IN", "KIỂM TRA NHANH"),
        headline = LocalizedString(
            "Quick check: Are you actually just HALT?",
            "Khoan đã: Bạn có đang Đói, Giận, Cô đơn hay Mệt không?",
        ),
        punchline = LocalizedString(
            "Hungry, Angry, Lonely, or Tired—9 out of 10 urges are just a disguised signal asking for water, rest, or fresh air.",
            "9 trên 10 cơn thôi thúc thật ra chỉ là tín hiệu ngụy trang cho việc bạn đang cần một cốc nước, nghỉ ngơi, hoặc hít thở.",
        ),
    ),
    BuiltInMemeSpec(
        id = "sprout-win",
        tag = LocalizedString("TINY HABIT SCIENCE", "KHOA HỌC THÓI QUEN NHỎ"),
        headline = LocalizedString(
            "Every panic rescue rewires the path.",
            "Mỗi lần rẽ hướng là một lần não tạo đường mòn mới.",
        ),
        punchline = LocalizedString(
            "Perfection is overrated. Redirecting right now—even for 30 seconds—counts as a real win in your corner.",
            "Không cần hoàn hảo 100%. Chỉ riêng việc bấm Panic và rẽ hướng 30 giây ngay lúc này đã là một chiến thắng thật sự rồi.",
        ),
    ),
    BuiltInMemeSpec(
        id = "friendly-bouncer",
        tag = LocalizedString("VIP HOBBY CLUB", "CLB SỞ THÍCH XỊN"),
        headline = LocalizedString(
            "Wrong door! Your cool hobby is right over here.",
            "Nhầm cửa rồi bạn ơi! Góc sở thích xịn của bạn ở ngay đây.",
        ),
        punchline = LocalizedString(
            "Zero lectures, zero guilt trips. Just a friendly nudge back to the person you're proud of becoming.",
            "Không giáo điều, không phán xét. Chỉ là một cú huých nhẹ nhàng đưa bạn về với phiên bản mà bạn tự hào.",
        ),
    ),
)

fun buildMemePool(state: AceState, cache: MemeCacheState): List<RescueMeme> {
    val lang = state.language
    val pool = mutableListOf<RescueMeme>()

    val includeBuiltin = state.settings.memeSync.includeBuiltin
    if (includeBuiltin) {
        for (spec in BUILTIN_MEMES) {
            pool.add(
                RescueMeme(
                    id = spec.id,
                    sourceId = "builtin",
                    kind = MemeSourceKind.BUILTIN_ART,
                    tag = spec.tag.get(lang),
                    headline = spec.headline.get(lang),
                    punchline = spec.punchline.get(lang),
                ),
            )
        }
    }

    val unlockedSet = state.gamification.unlockedRewards.toSet()
    for (spec in RARE_SECRET_MEME_SPECS + CUTE_ANIMAL_SPECS) {
        if (spec.id in unlockedSet) {
            pool.add(
                RescueMeme(
                    id = spec.id,
                    sourceId = "unlocked_reward",
                    kind = MemeSourceKind.BUILTIN_ART,
                    tag = spec.tag.get(lang),
                    headline = spec.headline.get(lang),
                    punchline = spec.punchline.get(lang),
                ),
            )
        }
    }

    for (custom in state.customMemes) {
        if (custom.headline.isBlank()) continue
        val hasImage = !custom.localImagePath.isNullOrBlank() || !custom.imageDataUrl.isNullOrBlank()
        pool.add(
            RescueMeme(
                id = custom.id,
                sourceId = "custom",
                kind = if (hasImage) MemeSourceKind.CUSTOM_IMAGE else MemeSourceKind.CUSTOM_TEXT,
                tag = custom.tag.ifBlank {
                    if (lang == "vi") "MEME TỰ TẠO" else "YOUR CUSTOM MEME"
                },
                headline = custom.headline,
                punchline = custom.punchline,
                localImagePath = custom.localImagePath,
                imageDataUrl = custom.imageDataUrl,
            ),
        )
    }

    val onlineEnabled = state.androidSettings.onlineMemesEnabled || state.settings.memeSync.enabled
    if (onlineEnabled) {
        for (item in cache.items) {
            if (item.headline.isBlank()) continue
            val hasImg = !item.localImagePath.isNullOrBlank() || !item.imageUrl.isNullOrBlank()
            pool.add(
                RescueMeme(
                    id = item.id,
                    sourceId = item.sourceId,
                    kind = if (hasImg) MemeSourceKind.COMMUNITY_IMAGE else MemeSourceKind.COMMUNITY_TEXT,
                    tag = item.tag.ifBlank { "COMMUNITY" },
                    headline = item.headline,
                    punchline = item.punchline,
                    localImagePath = item.localImagePath,
                    imageUrl = item.imageUrl,
                ),
            )
        }
    }

    if (pool.isEmpty()) {
        val fallback = BUILTIN_MEMES.first()
        pool.add(
            RescueMeme(
                id = fallback.id,
                sourceId = "builtin",
                kind = MemeSourceKind.BUILTIN_ART,
                tag = fallback.tag.get(lang),
                headline = fallback.headline.get(lang),
                punchline = fallback.punchline.get(lang),
            ),
        )
    }

    return pool
}

fun pickRandomMeme(
    pool: List<RescueMeme>,
    excludeId: String? = null,
    random: Random = Random.Default,
): RescueMeme {
    val candidates = if (excludeId != null && pool.size > 1) {
        pool.filter { it.id != excludeId }
    } else {
        pool
    }
    val list = candidates.ifEmpty { pool }
    return list[random.nextInt(list.size)]
}
