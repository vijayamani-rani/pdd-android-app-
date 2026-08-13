package com.example.amberhome.domain.sign

enum class SignCategory(val label: String) {
    GREETINGS("Greetings"),
    DAILY_NEEDS("Daily Needs"),
    EMERGENCY("Emergency"),
    FAMILY("Family"),
    FOOD("Food"),
    HEALTH("Health"),
    TRAVEL("Travel"),
    EDUCATION("Education"),
    WORK("Work"),
    EMOTIONS("Emotions"),
    NUMBERS("Numbers"),
    ALPHABET("Alphabet"),
    QUESTIONS("Questions"),
    TIME("Time"),
    PLACES("Places"),
    ANIMALS("Animals"),
    COLORS("Colors"),
    COMMON_SENTENCES("Common Sentences")
}

enum class DifficultyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class SignFilter(val label: String) {
    ALL("All"),
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    RECENTLY_USED("Recently Used"),
    FAVORITES("Favorites"),
    MOST_USED("Most Used"),
    OFFLINE_AVAILABLE("Offline Available")
}

data class SignEntry(
    val signId: String,
    val name: String,
    val category: SignCategory,
    val description: String,
    val meaning: String,
    val difficulty: DifficultyLevel,
    val imageUrl: String? = null,
    val language: String = "Indian Sign Language (ISL)",
    val keywords: List<String>,
    val animationAsset: String,
    val videoAsset: String,
    val imageAsset: String,
    val exampleSentences: List<String>,
    val voicePronunciation: String,
    val relatedSignIds: List<String>,
    val offlineBundled: Boolean = true
)

fun SignEntry.matches(rawQuery: String): Boolean {
    val query = rawQuery.trim().lowercase(java.util.Locale.getDefault())
    return name.lowercase().contains(query) ||
        signId.lowercase().contains(query) ||
        category.label.lowercase().contains(query) ||
        keywords.any { it.contains(query) } ||
        (query.length == 1 && name.startsWith(query, ignoreCase = true))
}
