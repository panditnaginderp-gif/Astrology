package com.example.data

enum class ContentBlockType {
    PARAGRAPH,
    SUBHEADING,
    HIGHLIGHT,
    KEY_POINT,
}

data class ContentBlock(
    val type: ContentBlockType,
    val text: String,
    val label: String? = null,
)

data class Chapter(
    val id: String,
    val index: Int,
    val label: String,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    val blocks: List<ContentBlock>,
)

enum class YogaCategory(val labelHindi: String) {
    SHUBH("शुभ योग"),
    ASHUBH("चुनौतीपूर्ण योग"),
    MISHRIT("मिश्रित योग"),
}

data class SubYoga(
    val name: String,
    val planet: String,
    val rule: String,
    val effect: String,
)

data class YogaInfo(
    val id: String,
    val name: String,
    val shortTag: String,
    val category: YogaCategory,
    val chapterId: String,
    val planetsInvolved: List<String>,
    val highlightedHouses: List<Int>,
    val secondaryHouses: List<Int> = emptyList(),
    val formationRule: String,
    val indications: String,
    val classicalCaution: String,
    val subYogas: List<SubYoga> = emptyList(),
)

enum class GrahaNature(val labelHindi: String) {
    SHUBH("स्वाभाविक शुभ"),
    PAP("स्वाभाविक पाप"),
    VARIABLE("परिस्थितिनुसार"),
}

data class GrahaInfo(
    val id: String,
    val name: String,
    val shortSymbol: String,
    val sanskritQuality: String,
    val nature: GrahaNature,
    val natureNote: String,
    val significations: List<String>,
    val remedy: String? = null,
    val colorHex: Long,
)

data class StrengthPillar(
    val number: String,
    val title: String,
    val description: String,
)

data class ClassicalText(
    val orderLabel: String,
    val title: String,
    val author: String?,
    val description: String,
)

enum class ReaderThemeMode(val labelHindi: String) {
    IVORY("भोजपत्र"),
    SYSTEM("सामान्य"),
    NIGHT("रात्रि"),
}

data class UserReadingPrefs(
    val completedChapterIds: Set<String> = emptySet(),
    val bookmarkedChapterIds: Set<String> = emptySet(),
    val lastReadChapterId: String = "intro",
    val fontSizeSp: Float = 17f,
    val readerThemeMode: ReaderThemeMode = ReaderThemeMode.IVORY,
    val languageCode: String = AppLanguage.HINDI.code,
)

data class KundaliHouseInfo(
    val houseNumber: Int,
    val rashiName: String,
    val rashiNumber: Int,
    val bhavaTitle: String,
    val planets: List<String>,
    val note: String,
)

data class KundaliPreset(
    val id: String,
    val buttonLabel: String,
    val title: String,
    val category: YogaCategory,
    val lagnaLabel: String,
    val lagnaRashiNumber: Int = 9,
    val rule: String,
    val description: String,
    val caution: String,
    val activeHouses: Set<Int>,
    val secondaryHouses: Set<Int> = emptySet(),
    val axisPair: Pair<Int, Int>? = null,
    val housePlanets: Map<Int, List<String>>,
)

data class MandalaPlanetMeta(
    val id: String,
    val angleDeg: Float,
    val classicalNote: String,
    val accentHex: Long,
)

data class PhaladeshOption(
    val key: String,
    val label: String,
    val score: Int,
)

data class PhaladeshEvaluation(
    val scorePercent: Int,
    val statusBadge: String,
    val headline: String,
    val scoreLabel: String,
    val explanation: String,
    val kind: YogaCategory,
)

data class PanchamahapurushaRow(
    val yogaName: String,
    val planet: String,
    val rashis: String,
    val bhavaRule: String,
    val effect: String,
)

