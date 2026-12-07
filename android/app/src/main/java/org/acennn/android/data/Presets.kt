package org.acennn.android.data

data class LocalizedString(
    val en: String,
    val vi: String,
) {
    fun get(lang: String): String = if (lang == "vi") vi else en
}

data class HobbyPreset(
    val id: String,
    val emoji: String,
    val name: LocalizedString,
    val microAction: LocalizedString,
)

data class TriggerTag(
    val key: String,
    val emoji: String,
    val label: LocalizedString,
)

data class IfThenContextPreset(
    val id: String,
    val label: LocalizedString,
)

val HOBBY_PRESETS: List<HobbyPreset> = listOf(
    HobbyPreset(
        id = "guitar-music",
        emoji = "🎸",
        name = LocalizedString("Guitar / Music", "Đàn Guitar / Âm nhạc"),
        microAction = LocalizedString(
            "Play one C chord or hum a riff for 30 seconds",
            "Đánh một hợp âm C hoặc ngân nga 1 đoạn nhạc trong 30 giây",
        ),
    ),
    HobbyPreset(
        id = "movement",
        emoji = "🏃",
        name = LocalizedString("Quick Movement", "Vận động nhanh"),
        microAction = LocalizedString(
            "Do 10 jumping jacks or 5 pushups right now",
            "Làm 10 cái bật nhảy hoặc 5 cái chống đẩy ngay lúc này",
        ),
    ),
    HobbyPreset(
        id = "sketching",
        emoji = "✏️",
        name = LocalizedString("Sketching / Doodling", "Vẽ phác thảo"),
        microAction = LocalizedString(
            "Sketch one simple object near you in 30 seconds",
            "Vẽ nguệch ngoạc 1 đồ vật gần bạn trong 30 giây",
        ),
    ),
    HobbyPreset(
        id = "reading",
        emoji = "📖",
        name = LocalizedString("Reading", "Đọc sách"),
        microAction = LocalizedString(
            "Read just one paragraph of your current book",
            "Đọc đúng 1 đoạn ngắn trong cuốn sách bạn đang theo",
        ),
    ),
    HobbyPreset(
        id = "coding",
        emoji = "💻",
        name = LocalizedString("Side Project / Coding", "Code / Dự án cá nhân"),
        microAction = LocalizedString(
            "Jot down one tiny next step for your project",
            "Ghi chú đúng 1 bước nhỏ tiếp theo cho dự án của bạn",
        ),
    ),
    HobbyPreset(
        id = "hydration",
        emoji = "💧",
        name = LocalizedString("Water & Stretch", "Uống nước & Giãn cơ"),
        microAction = LocalizedString(
            "Drink a full glass of water and roll your shoulders 5 times",
            "Uống một cốc nước đầy và xoay vai thư giãn 5 vòng",
        ),
    ),
    HobbyPreset(
        id = "journal",
        emoji = "📝",
        name = LocalizedString("Micro-Journaling", "Viết nhật ký nhanh"),
        microAction = LocalizedString(
            "Write 2 honest sentences about what is on your mind",
            "Viết 2 câu thật lòng về điều đang làm bạn bận tâm",
        ),
    ),
    HobbyPreset(
        id = "language",
        emoji = "🗣️",
        name = LocalizedString("Language Practice", "Luyện ngoại ngữ"),
        microAction = LocalizedString(
            "Say 3 sentences aloud in the language you are learning",
            "Nói to 3 câu bằng ngôn ngữ bạn đang học",
        ),
    ),
    HobbyPreset(
        id = "tea-reset",
        emoji = "🍵",
        name = LocalizedString("Tea / Room Reset", "Pha trà / Dọn bàn"),
        microAction = LocalizedString(
            "Stand up, brew warm tea, or tidy 3 items near you",
            "Đứng dậy pha 1 tách trà ấm hoặc xếp gọn 3 món gần bạn",
        ),
    ),
)

val TRIGGER_TAGS: List<TriggerTag> = listOf(
    TriggerTag("bored", "🥱", LocalizedString("Bored", "Chán nản")),
    TriggerTag("stressed", "😵‍💫", LocalizedString("Stressed", "Căng thẳng")),
    TriggerTag("lonely", "🫂", LocalizedString("Lonely", "Cô đơn")),
    TriggerTag("tired", "😴", LocalizedString("Tired", "Mệt mỏi")),
    TriggerTag("autopilot", "🤖", LocalizedString("Autopilot", "Vô thức")),
    TriggerTag("anxious", "💭", LocalizedString("Anxious", "Lo âu")),
)

val IF_THEN_CONTEXTS: List<IfThenContextPreset> = listOf(
    IfThenContextPreset(
        id = "late-night-phone",
        label = LocalizedString(
            "I feel an urge late at night while scrolling",
            "mình thấy thôi thúc lúc khuya khi ngồi bấm điện thoại",
        ),
    ),
    IfThenContextPreset(
        id = "stress-break",
        label = LocalizedString(
            "I hit a stressful wall during work or study",
            "mình bị stress hoặc bí ý tưởng lúc làm việc/học",
        ),
    ),
    IfThenContextPreset(
        id = "bored-scrolling",
        label = LocalizedString(
            "I catch myself doomscrolling out of boredom",
            "mình bắt gặp bản thân đang lướt mạng trong vô thức vì chán",
        ),
    ),
    IfThenContextPreset(
        id = "alone-evening",
        label = LocalizedString(
            "I feel lonely or drained in the evening",
            "mình thấy cô đơn hoặc cạn năng lượng vào buổi tối",
        ),
    ),
)
