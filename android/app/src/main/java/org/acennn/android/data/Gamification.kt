package org.acennn.android.data

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import java.time.ZoneId
import kotlin.random.Random

@Serializable
data class DailyQuestsState(
    val dateKey: String = "",
    val caughtWave: Boolean = false,
    val clearedBlocks: Boolean = false,
    val completedRescue: Boolean = false,
    val claimedBonus: Boolean = false,
)

@Serializable
data class GamificationState(
    val xp: Int = 0,
    val completedRescues: Int = 0,
    val blockFitClears: Int = 0,
    val blockFitBestScore: Int = 0,
    val unlockedRewards: List<String> = listOf("palette_sage_forest"),
    val activePalette: String = "sage_forest",
    val soundEnabled: Boolean = false,
    val blockFitTutorialSeen: Boolean = false,
    val dailyQuests: DailyQuestsState = DailyQuestsState(),
)

data class RankSpec(
    val level: Int,
    val key: String,
    val minXp: Int,
    val name: LocalizedString,
)

data class RankProgress(
    val level: Int,
    val key: String,
    val name: LocalizedString,
    val xp: Int,
    val nextLevelXp: Int?,
    val progressFraction: Float,
)

data class SanctuaryStageSpec(
    val stage: Int,
    val minXp: Int,
    val name: LocalizedString,
)

data class SanctuaryProgress(
    val stage: Int,
    val totalStages: Int,
    val name: LocalizedString,
    val nextStageXp: Int?,
)

enum class RewardKind {
    ANIMAL,
    PALETTE,
    RARE_MEME,
    BADGE,
}

data class RewardItem(
    val id: String,
    val kind: RewardKind,
    val emoji: String,
    val title: LocalizedString,
    val subtitle: LocalizedString,
    val paletteId: String? = null,
)

data class SanctuaryPalette(
    val id: String,
    val name: LocalizedString,
    val skyTop: Color,
    val skyBottom: Color,
    val accent: Color,
    val accentSoft: Color,
    val glow: Color,
    val tiles: List<Color>,
)

data class MysteryDropResult(
    val reward: RewardItem,
    val isNew: Boolean,
    val bonusXp: Int,
)

data class XpAwardResult(
    val nextState: AceState,
    val xpGained: Int,
    val dailyBonusAwarded: Boolean,
    val drop: MysteryDropResult?,
    val rankedUp: Boolean,
    val newRank: RankProgress,
)

object XpRules {
    const val WAVE_CAUGHT = 15
    const val LATE_NIGHT_CLUTCH = 15
    const val BREATHE_DONE = 15
    const val BLOCK_FIT_DONE = 25
    const val BLOCK_FIT_LINE_BONUS = 10
    const val TRIGGER_LABELED = 15
    const val MICRO_ACTION_DONE = 60
    const val DAILY_QUEST_BONUS = 50
    const val DUPLICATE_SPARK_XP = 25
}

val RANKS: List<RankSpec> = listOf(
    RankSpec(1, "ember", 0, LocalizedString("Ember", "Tia Lửa")),
    RankSpec(2, "sprout", 120, LocalizedString("Sprout", "Mầm Xanh")),
    RankSpec(3, "wave_rider", 300, LocalizedString("Wave Rider", "Người Lướt Sóng")),
    RankSpec(4, "calm_blade", 600, LocalizedString("Calm Blade", "Tâm Tĩnh")),
    RankSpec(5, "sanctuary_keeper", 1000, LocalizedString("Sanctuary Keeper", "Người Giữ Vườn")),
    RankSpec(6, "zen_legend", 1600, LocalizedString("Zen Legend", "Huyền Thoại Tĩnh Tâm")),
)

val SANCTUARY_STAGES: List<SanctuaryStageSpec> = listOf(
    SanctuaryStageSpec(0, 0, LocalizedString("Moss Stone", "Phiến Đá Rêu")),
    SanctuaryStageSpec(1, 60, LocalizedString("Warm Lantern", "Đèn Lồng Ấm")),
    SanctuaryStageSpec(2, 180, LocalizedString("Bonsai Sapling", "Mầm Bonsai")),
    SanctuaryStageSpec(3, 360, LocalizedString("Stepping Stones", "Lối Đá Tĩnh Tâm")),
    SanctuaryStageSpec(4, 600, LocalizedString("Glowing Fireflies", "Đom Đóm Đêm")),
    SanctuaryStageSpec(5, 950, LocalizedString("Moonlit Pond", "Hồ Trăng Yên Bình")),
    SanctuaryStageSpec(6, 1400, LocalizedString("Starry Aurora", "Cực Quang Rực Rỡ")),
)

val PALETTES: Map<String, SanctuaryPalette> = linkedMapOf(
    "sage_forest" to SanctuaryPalette(
        id = "sage_forest",
        name = LocalizedString("Sage Forest", "Rừng Xô Thơm"),
        skyTop = Color(0xFF10211B),
        skyBottom = Color(0xFF1B3B2E),
        accent = Color(0xFF5CC995),
        accentSoft = Color(0xFFA7F3D0),
        glow = Color(0xFFF2B872),
        tiles = listOf(Color(0xFF5CC995), Color(0xFF39A874), Color(0xFFF2B872), Color(0xFF74D9A8)),
    ),
    "amber_lantern" to SanctuaryPalette(
        id = "amber_lantern",
        name = LocalizedString("Amber Lantern", "Đèn Lồng Hổ Phách"),
        skyTop = Color(0xFF241913),
        skyBottom = Color(0xFF3D291C),
        accent = Color(0xFFF2B872),
        accentSoft = Color(0xFFFDE68A),
        glow = Color(0xFFEA9072),
        tiles = listOf(Color(0xFFF2B872), Color(0xFFD97757), Color(0xFFFBBF24), Color(0xFF5CC995)),
    ),
    "midnight_aurora" to SanctuaryPalette(
        id = "midnight_aurora",
        name = LocalizedString("Midnight Aurora", "Cực Quang Đêm"),
        skyTop = Color(0xFF0F172A),
        skyBottom = Color(0xFF1E293B),
        accent = Color(0xFF38BDF8),
        accentSoft = Color(0xFF7DD3FC),
        glow = Color(0xFF5CC995),
        tiles = listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFF5CC995), Color(0xFF2DD4BF)),
    ),
    "sakura_dusk" to SanctuaryPalette(
        id = "sakura_dusk",
        name = LocalizedString("Sakura Dusk", "Hoàng Hôn Anh Đào"),
        skyTop = Color(0xFF241827),
        skyBottom = Color(0xFF3B243E),
        accent = Color(0xFFF472B6),
        accentSoft = Color(0xFFFBCFE8),
        glow = Color(0xFFF2B872),
        tiles = listOf(Color(0xFFF472B6), Color(0xFFC084FC), Color(0xFFF2B872), Color(0xFFFB7185)),
    ),
)

val CUTE_ANIMAL_SPECS: List<BuiltInMemeSpec> = listOf(
    BuiltInMemeSpec(
        id = "animal_shiba",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Sunny Shiba thinks you nailed that reset!", "Shiba Nắng Ấm bảo bạn vừa bẻ lái quá đỉnh!"),
        punchline = LocalizedString(
            "Tail wagging at 100 Hz. Research shows 30s of cute imagery sharpens mindful focus (Nittono et al., 2012).",
            "Đuôi vẫy tít mù! Nghiên cứu cho thấy ngắm hình đáng yêu giúp tăng tập trung có chủ đích (Nittono et al., 2012).",
        ),
    ),
    BuiltInMemeSpec(
        id = "animal_red_panda",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Cozy Red Panda saved you a warm bamboo tea.", "Gấu Trúc Đỏ pha sẵn tách trà ấm cho bạn rồi nè."),
        punchline = LocalizedString(
            "Soft paws, zero rush. Taking one breath slows the brainstem alarm (Balban et al., 2023).",
            "Nhịp thở sâu giúp làm dịu tín hiệu căng thẳng tức thì (Balban et al., 2023).",
        ),
    ),
    BuiltInMemeSpec(
        id = "animal_otter",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Otterly proud of you for riding that wave!", "Chú Rái Cá cực kỳ tự hào vì bạn đã vượt sóng!"),
        punchline = LocalizedString(
            "Holding onto your peace like a favorite pebble. Cravings rise and melt back into calm water.",
            "Nâng niu sự bình yên như viên sỏi nhỏ. Mọi cơn thôi thúc rồi cũng tan vào mặt nước êm.",
        ),
    ),
    BuiltInMemeSpec(
        id = "animal_duckling",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Raincoat Duckling salutes your micro-action!", "Vịt Con Áo Mưa vỗ cánh khen bạn quá xịn!"),
        punchline = LocalizedString(
            "Small yellow duck, zero brain fog. One 30-second win beats waiting for a 'perfect streak'.",
            "Nhỏ xíu nhưng cực kỳ tỉnh táo. Một chiến thắng 30 giây hơn hẳn việc chờ đợi sự hoàn hảo.",
        ),
    ),
    BuiltInMemeSpec(
        id = "animal_bunny",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Mochi Bunny brought calm cloud energy.", "Thỏ Mochi mang tới năng lượng dịu êm."),
        punchline = LocalizedString(
            "Soft focus beats hard self-criticism every single time.",
            "Sự dịu dàng với bản thân luôn bền bỉ hơn sự tự trách móc.",
        ),
    ),
    BuiltInMemeSpec(
        id = "animal_cat_loaf",
        tag = LocalizedString("CUTE FRIEND UNLOCKED", "BẠN NHỎ ĐÁNG YÊU MỚI"),
        headline = LocalizedString("Matcha Cat Loaf approves this peaceful pause.", "Mèo Bánh Mì Trà Xanh gật gù khen ngợi."),
        punchline = LocalizedString(
            "Zero paws, maximum cozy loaves. You chose real life over autopilot.",
            "Thu gọn bốn chân như ổ bánh mì ấm áp. Bạn đã chọn cuộc sống thật thay vì vô thức.",
        ),
    ),
)

val RARE_SECRET_MEME_SPECS: List<BuiltInMemeSpec> = listOf(
    BuiltInMemeSpec(
        id = "rare_meme_monk_frog",
        tag = LocalizedString("RARE SECRET MEME", "MEME HIẾM ĐÃ MỞ KHOÁ"),
        headline = LocalizedString("Zen Frog says: 'Croak no to cheap clicks.'", "Ếch Thiền Sư phán: 'Hôm nay tâm bất biến giữa dòng đời vạn thính.'"),
        punchline = LocalizedString(
            "You unlocked this rare card by showing up for yourself. No perfection needed.",
            "Bạn đã mở khoá thẻ hiếm này bằng sự kiên trì rất nhẹ nhàng của mình.",
        ),
    ),
    BuiltInMemeSpec(
        id = "rare_meme_pixel_hero",
        tag = LocalizedString("RARE SECRET MEME", "MEME HIẾM ĐÃ MỞ KHOÁ"),
        headline = LocalizedString("Working memory hijacked! Craving buffer: 0%.", "Đã chiếm quyền bộ nhớ đệm! Cơn thèm: 0%."),
        punchline = LocalizedString(
            "Every Block-Fit snap weakens intrusive imagery by competing for visuospatial bandwidth.",
            "Mỗi mảnh Block-Fit đều chiếm dụng băng thông thị giác khiến hình ảnh gây xao nhãng tự biến mất.",
        ),
    ),
    BuiltInMemeSpec(
        id = "rare_meme_tea_dragon",
        tag = LocalizedString("RARE SECRET MEME", "MEME HIẾM ĐÃ MỞ KHOÁ"),
        headline = LocalizedString("Pocket Tea Dragon guards your late-night hours.", "Rồng Trà Xanh đang canh gác giấc ngủ khuya cho bạn."),
        punchline = LocalizedString(
            "No fire-breathing lectures—just warm oolong and steady prefrontal control.",
            "Không khạc lửa cằn nhằn—chỉ có trà ấm và sự tỉnh táo nhẹ nhàng.",
        ),
    ),
    BuiltInMemeSpec(
        id = "rare_meme_star_whale",
        tag = LocalizedString("RARE SECRET MEME", "MEME HIẾM ĐÃ MỞ KHOÁ"),
        headline = LocalizedString("Cosmic Whale says: Every wave ends in open sky.", "Cá Voi Vũ Trụ nhắn nhủ: Mọi con sóng rồi sẽ mở ra bầu trời."),
        punchline = LocalizedString(
            "Cumulative progress never resets to Day 0. You are building lasting identity change.",
            "Tiến trình tích luỹ không bao giờ bị xoá về Ngày 0. Bạn đang thực sự thay đổi.",
        ),
    ),
)

private val ANIMAL_EMOJIS = mapOf(
    "animal_shiba" to "🐕",
    "animal_red_panda" to "🐼",
    "animal_otter" to "🦦",
    "animal_duckling" to "🐥",
    "animal_bunny" to "🐰",
    "animal_cat_loaf" to "🐱",
)

private val ANIMAL_NAMES = mapOf(
    "animal_shiba" to LocalizedString("Sunny Shiba", "Cún Shiba Nắng Ấm"),
    "animal_red_panda" to LocalizedString("Cozy Red Panda", "Gấu Trúc Đỏ Ấm Áp"),
    "animal_otter" to LocalizedString("Floating Sea Otter", "Rái Cá Lướt Sóng"),
    "animal_duckling" to LocalizedString("Raincoat Duckling", "Vịt Con Áo Mưa"),
    "animal_bunny" to LocalizedString("Mochi Cloud Bunny", "Thỏ Mochi Đám Mây"),
    "animal_cat_loaf" to LocalizedString("Matcha Cat Loaf", "Mèo Bánh Mì Trà Xanh"),
)

private val RARE_EMOJIS = mapOf(
    "rare_meme_monk_frog" to "🐸",
    "rare_meme_pixel_hero" to "🕹️",
    "rare_meme_tea_dragon" to "🐉",
    "rare_meme_star_whale" to "🐋",
)

val REWARD_CATALOG: List<RewardItem> = buildList {
    for (a in CUTE_ANIMAL_SPECS) {
        add(
            RewardItem(
                id = a.id,
                kind = RewardKind.ANIMAL,
                emoji = ANIMAL_EMOJIS[a.id] ?: "🐾",
                title = ANIMAL_NAMES[a.id] ?: a.headline,
                subtitle = a.headline,
            ),
        )
    }
    add(
        RewardItem(
            id = "palette_sage_forest",
            kind = RewardKind.PALETTE,
            emoji = "🌿",
            title = PALETTES.getValue("sage_forest").name,
            subtitle = LocalizedString("Calming emerald sanctuary & tiles", "Bảng màu xanh xô thơm dịu mắt"),
            paletteId = "sage_forest",
        ),
    )
    add(
        RewardItem(
            id = "palette_amber_lantern",
            kind = RewardKind.PALETTE,
            emoji = "🏮",
            title = PALETTES.getValue("amber_lantern").name,
            subtitle = LocalizedString("Warm dusk lantern sanctuary & tiles", "Bảng màu đèn lồng hổ phách ấm áp"),
            paletteId = "amber_lantern",
        ),
    )
    add(
        RewardItem(
            id = "palette_midnight_aurora",
            kind = RewardKind.PALETTE,
            emoji = "🌌",
            title = PALETTES.getValue("midnight_aurora").name,
            subtitle = LocalizedString("Cool night aurora sanctuary & tiles", "Bảng màu cực quang đêm sâu lắng"),
            paletteId = "midnight_aurora",
        ),
    )
    add(
        RewardItem(
            id = "palette_sakura_dusk",
            kind = RewardKind.PALETTE,
            emoji = "🌸",
            title = PALETTES.getValue("sakura_dusk").name,
            subtitle = LocalizedString("Gentle blossom dusk sanctuary & tiles", "Bảng màu hoàng hôn anh đào"),
            paletteId = "sakura_dusk",
        ),
    )
    for (m in RARE_SECRET_MEME_SPECS) {
        add(
            RewardItem(
                id = m.id,
                kind = RewardKind.RARE_MEME,
                emoji = RARE_EMOJIS[m.id] ?: "✨",
                title = m.headline,
                subtitle = m.tag,
            ),
        )
    }
    add(
        RewardItem(
            id = "badge_wave_catcher",
            kind = RewardKind.BADGE,
            emoji = "🌊",
            title = LocalizedString("Wave Catcher", "Bắt Sóng Kịp Thời"),
            subtitle = LocalizedString("Interrupted autopilot before reacting.", "Đã ngắt chế độ vô thức kịp lúc."),
        ),
    )
    add(
        RewardItem(
            id = "badge_brain_hacker",
            kind = RewardKind.BADGE,
            emoji = "🧩",
            title = LocalizedString("Visuospatial Hacker", "Bẻ Khoá Trí Nhớ"),
            subtitle = LocalizedString("Outsmarted craving imagery via Block-Fit.", "Vượt qua cơn thèm bằng Block-Fit."),
        ),
    )
    add(
        RewardItem(
            id = "badge_night_owl_shield",
            kind = RewardKind.BADGE,
            emoji = "🦉",
            title = LocalizedString("Night Owl Shield", "Khiên Canh Đêm"),
            subtitle = LocalizedString("Stayed grounded during late hours.", "Giữ vững tay lái vào giờ khuya."),
        ),
    )
    add(
        RewardItem(
            id = "badge_zen_architect",
            kind = RewardKind.BADGE,
            emoji = "🏯",
            title = LocalizedString("Zen Architect", "Kiến Trúc Sư Tĩnh Tâm"),
            subtitle = LocalizedString("Completed a full 4-step science reset.", "Hoàn thành trọn vẹn chu trình 4 bước."),
        ),
    )
}

fun getPaletteOrDefault(id: String?): SanctuaryPalette {
    return PALETTES[id] ?: PALETTES.getValue("sage_forest")
}

fun normalizeGamification(raw: GamificationState, fallbackDateKey: String = toDateKey()): GamificationState {
    val unlocked = raw.unlockedRewards.distinct().toMutableList()
    if (!unlocked.contains("palette_sage_forest")) {
        unlocked.add(0, "palette_sage_forest")
    }
    val paletteId = if (PALETTES.containsKey(raw.activePalette)) raw.activePalette else "sage_forest"
    val dq = raw.dailyQuests
    val safeDate = dq.dateKey.ifBlank { fallbackDateKey }
    return raw.copy(
        xp = raw.xp.coerceAtLeast(0),
        completedRescues = raw.completedRescues.coerceAtLeast(0),
        blockFitClears = raw.blockFitClears.coerceAtLeast(0),
        blockFitBestScore = raw.blockFitBestScore.coerceAtLeast(0),
        unlockedRewards = unlocked,
        activePalette = paletteId,
        dailyQuests = dq.copy(dateKey = safeDate),
    )
}

fun getRankForXp(xp: Int): RankProgress {
    val safeXp = xp.coerceAtLeast(0)
    var current = RANKS.first()
    var next: RankSpec? = RANKS.getOrNull(1)
    for (i in RANKS.indices) {
        if (safeXp >= RANKS[i].minXp) {
            current = RANKS[i]
            next = RANKS.getOrNull(i + 1)
        }
    }
    val span = if (next != null) (next.minXp - current.minXp).coerceAtLeast(1) else 1
    val fraction = if (next != null) {
        ((safeXp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    return RankProgress(
        level = current.level,
        key = current.key,
        name = current.name,
        xp = safeXp,
        nextLevelXp = next?.minXp,
        progressFraction = fraction,
    )
}

fun getSanctuaryStage(xp: Int): SanctuaryProgress {
    val safeXp = xp.coerceAtLeast(0)
    var current = SANCTUARY_STAGES.first()
    var next: SanctuaryStageSpec? = SANCTUARY_STAGES.getOrNull(1)
    for (i in SANCTUARY_STAGES.indices) {
        if (safeXp >= SANCTUARY_STAGES[i].minXp) {
            current = SANCTUARY_STAGES[i]
            next = SANCTUARY_STAGES.getOrNull(i + 1)
        }
    }
    return SanctuaryProgress(
        stage = current.stage,
        totalStages = SANCTUARY_STAGES.size,
        name = current.name,
        nextStageXp = next?.minXp,
    )
}

fun isLateNightHour(hour: Int): Boolean = hour >= 22 || hour < 6

fun refreshDailyQuests(dq: DailyQuestsState, todayKey: String): DailyQuestsState {
    return if (dq.dateKey != todayKey) {
        DailyQuestsState(dateKey = todayKey)
    } else {
        dq
    }
}

fun rollMysteryDrop(unlockedIds: List<String>, random: Random = Random.Default): MysteryDropResult {
    val owned = unlockedIds.toSet()
    val locked = REWARD_CATALOG.filter { it.id !in owned }
    if (locked.isEmpty()) {
        val animals = REWARD_CATALOG.filter { it.kind == RewardKind.ANIMAL }
        val chosen = animals[random.nextInt(animals.size)]
        return MysteryDropResult(chosen, isNew = false, bonusXp = XpRules.DUPLICATE_SPARK_XP)
    }
    val lockedAnimals = locked.filter { it.kind == RewardKind.ANIMAL }
    val pool = if (lockedAnimals.isNotEmpty() && owned.size < 4) lockedAnimals else locked
    val chosen = pool[random.nextInt(pool.size)]
    return MysteryDropResult(chosen, isNew = true, bonusXp = 0)
}

fun awardRescueXp(
    state: AceState,
    amount: Int = 0,
    questFlag: String? = null,
    blockFitScore: Int = 0,
    blockFitCleared: Boolean = false,
    isRescueComplete: Boolean = false,
    nowMillis: Long = System.currentTimeMillis(),
    zoneId: ZoneId = ZoneId.systemDefault(),
    random: Random = Random.Default,
): XpAwardResult {
    val todayKey = toDateKey(nowMillis, zoneId)
    val prevGami = normalizeGamification(state.gamification, todayKey)
    val prevRank = getRankForXp(prevGami.xp)

    var quests = refreshDailyQuests(prevGami.dailyQuests, todayKey)
    quests = when (questFlag) {
        "caughtWave" -> quests.copy(caughtWave = true)
        "clearedBlocks" -> quests.copy(clearedBlocks = true)
        "completedRescue" -> quests.copy(completedRescue = true)
        else -> quests
    }

    var xpGained = amount.coerceAtLeast(0)
    var dailyBonusAwarded = false
    if (quests.caughtWave && quests.clearedBlocks && quests.completedRescue && !quests.claimedBonus) {
        quests = quests.copy(claimedBonus = true)
        xpGained += XpRules.DAILY_QUEST_BONUS
        dailyBonusAwarded = true
    }

    val unlocked = prevGami.unlockedRewards.toMutableList()
    var drop: MysteryDropResult? = null
    if (isRescueComplete) {
        drop = rollMysteryDrop(unlocked, random)
        if (drop.isNew) {
            unlocked.add(drop.reward.id)
        } else {
            xpGained += drop.bonusXp
        }
    }

    val nextXp = prevGami.xp + xpGained
    val newRank = getRankForXp(nextXp)

    val nextGami = prevGami.copy(
        xp = nextXp,
        completedRescues = prevGami.completedRescues + if (isRescueComplete) 1 else 0,
        blockFitClears = prevGami.blockFitClears + if (blockFitCleared) 1 else 0,
        blockFitBestScore = maxOf(prevGami.blockFitBestScore, blockFitScore),
        unlockedRewards = unlocked,
        dailyQuests = quests,
    )

    return XpAwardResult(
        nextState = state.copy(gamification = nextGami),
        xpGained = xpGained,
        dailyBonusAwarded = dailyBonusAwarded,
        drop = drop,
        rankedUp = newRank.level > prevRank.level,
        newRank = newRank,
    )
}
