package com.example.amberhome.data.sign

import com.example.amberhome.domain.sign.DifficultyLevel
import com.example.amberhome.domain.sign.SignCategory
import com.example.amberhome.domain.sign.SignEntry

object IslSignSeedData {
    val signs: List<SignEntry> by lazy {
        buildList {
            commonSigns.distinct().forEachIndexed { index, name ->
                add(createCommonSign(name, index))
            }
            ('A'..'Z').forEach { letter -> add(createAlphabetSign(letter)) }
            (0..100).forEach { number ->
                if (number in 11..16) {
                    listOf("A", "B", "C", "D").forEach { variant ->
                        add(createNumberVariantSign(number, variant))
                    }
                } else {
                    add(createNumberSign(number))
                }
            }
        }
    }

    private val commonSigns = listOf(
        "Hello", "Hi", "Good Morning", "Good Afternoon", "Good Evening",
        "Good Night", "Thank You", "Please", "Sorry", "Excuse Me", "Welcome",
        "Yes", "No", "Maybe", "I", "You", "We", "They",
        "Help", "Emergency", "Fire", "Hospital", "Doctor", "Medicine", "Pain",
        "Police", "Ambulance", "Accident", "Danger", "Call Family",
        "Family", "Mother", "Father", "Brother", "Sister", "Friend",
        "Teacher", "Student", "School", "Book", "Learn", "Office", "Work",
        "Home", "Bathroom", "Market", "Station",
        "Water", "Food", "Rice", "Milk", "Coffee", "Tea", "Juice",
        "Hungry", "Thirsty", "Sleep", "Sit", "Stand", "Walk", "Run",
        "Come", "Go", "Stop", "Wait", "Left", "Right", "Up", "Down",
        "Open", "Close", "Good", "Bad", "Happy", "Sad", "Angry", "Love",
        "Goodbye", "Today", "Tomorrow", "Yesterday", "Morning", "Night",
        "Bus", "Train", "Ticket", "Airport",
        "What", "Where", "When", "Who", "Why", "How",
        "Dog", "Cat", "Cow", "Bird",
        "Red", "Blue", "Green", "Yellow", "Black", "White",
        "How are you", "I am fine", "What is your name", "I need water",
        "I need food", "Please help me", "Where is the bathroom"
    )

    private val pinterestSigns = setOf(
        "Hi", "Excuse Me", "Welcome", "Maybe", "Good Morning", "Good Night", "Goodbye"
    )

    private val resolvedLetters = setOf(
        'A', 'B', 'C', 'D', 'F', 'G', 'H', 'I', 'M', 'N', 'O', 'P', 'S', 'T', 'U', 'V', 'W', 'Y', 'Z'
    )

    private fun createCommonSign(name: String, index: Int): SignEntry {
        val category = categoryFor(name)
        val id = idFor(name)
        val difficulty = when {
            name.split(' ').size >= 4 -> DifficultyLevel.ADVANCED
            name.split(' ').size >= 2 || category in setOf(
                SignCategory.HEALTH,
                SignCategory.EMERGENCY
            ) -> DifficultyLevel.INTERMEDIATE
            else -> DifficultyLevel.BEGINNER
        }
        val imgUrl = if (name in pinterestSigns) {
            val filename = name.lowercase().replace(" ", "-")
            "file:///android_asset/isl/images/$filename.jpg"
        } else {
            null
        }
        val related = commonSigns
            .filter { it != name && categoryFor(it) == category }
            .take(4)
            .map(::idFor)

        return SignEntry(
            signId = id,
            name = name,
            category = category,
            description = "An ISL gesture used to communicate “$name” clearly.",
            meaning = meaningFor(name),
            difficulty = difficulty,
            imageUrl = imgUrl,
            keywords = buildList {
                add(name.lowercase())
                addAll(name.lowercase().split(' '))
                add(category.label.lowercase())
                add("isl")
            }.distinct(),
            animationAsset = "isl/animations/${id.lowercase()}.glb",
            videoAsset = "isl/videos/${id.lowercase()}.mp4",
            imageAsset = "isl/images/${id.lowercase()}.webp",
            exampleSentences = examplesFor(name),
            voicePronunciation = name,
            relatedSignIds = related,
            offlineBundled = true
        )
    }

    private fun createAlphabetSign(letter: Char): SignEntry {
        val id = "ISL-ALPHA-$letter"
        val imgUrl = if (letter in resolvedLetters) {
            "file:///android_asset/isl/alphabet/${letter.lowercase()}.jpg"
        } else {
            null
        }
        return SignEntry(
            signId = id,
            name = letter.toString(),
            category = SignCategory.ALPHABET,
            description = "The Indian Sign Language fingerspelling gesture for $letter.",
            meaning = "Represents the letter $letter in ISL fingerspelling.",
            difficulty = DifficultyLevel.BEGINNER,
            imageUrl = imgUrl,
            keywords = listOf(letter.lowercase(), "alphabet", "letter", "fingerspelling"),
            animationAsset = "isl/alphabet/${letter.lowercase()}.glb",
            videoAsset = "isl/alphabet/${letter.lowercase()}.mp4",
            imageAsset = "isl/alphabet/${letter.lowercase()}.webp",
            exampleSentences = listOf("$letter is used while fingerspelling a name."),
            voicePronunciation = letter.toString(),
            relatedSignIds = listOfNotNull(
                (letter - 1).takeIf { it in 'A'..'Z' }?.let { "ISL-ALPHA-$it" },
                (letter + 1).takeIf { it in 'A'..'Z' }?.let { "ISL-ALPHA-$it" }
            ),
            offlineBundled = true
        )
    }

    private fun createNumberSign(number: Int): SignEntry {
        val id = "ISL-NUM-$number"
        val difficulty = when {
            number <= 10 -> DifficultyLevel.BEGINNER
            number <= 50 -> DifficultyLevel.INTERMEDIATE
            else -> DifficultyLevel.ADVANCED
        }
        val imgUrl = when {
            number in 1..9 -> "file:///android_asset/isl/numbers/$number.jpg"
            number == 10 -> "file:///android_asset/isl/numbers/10.gif"
            else -> null
        }
        return SignEntry(
            signId = id,
            name = number.toString(),
            category = SignCategory.NUMBERS,
            description = "The Indian Sign Language number gesture for $number.",
            meaning = "Represents the number $number.",
            difficulty = difficulty,
            imageUrl = imgUrl,
            keywords = listOf(number.toString(), numberName(number), "number", "counting"),
            animationAsset = "isl/numbers/$number.glb",
            videoAsset = "isl/numbers/$number.mp4",
            imageAsset = "isl/numbers/$number.webp",
            exampleSentences = listOf("The number is $number."),
            voicePronunciation = numberName(number),
            relatedSignIds = listOfNotNull(
                (number - 1).takeIf { it >= 0 }?.let { "ISL-NUM-$it" },
                (number + 1).takeIf { it <= 100 }?.let { "ISL-NUM-$it" }
            ),
            offlineBundled = true
        )
    }

    private fun createNumberVariantSign(number: Int, variant: String): SignEntry {
        val id = "ISL-NUM-$number-$variant"
        val lowercaseVariant = variant.lowercase()
        return SignEntry(
            signId = id,
            name = "$number ($variant)",
            category = SignCategory.NUMBERS,
            description = "The Indian Sign Language number gesture for $number (Variant $variant).",
            meaning = "Represents the number $number (Variant $variant).",
            difficulty = DifficultyLevel.INTERMEDIATE,
            imageUrl = "file:///android_asset/isl/numbers/$number$lowercaseVariant.jpg",
            keywords = listOf(number.toString(), "number", "counting", "variant $lowercaseVariant"),
            animationAsset = "isl/numbers/$number.glb",
            videoAsset = "isl/numbers/$number.mp4",
            imageAsset = "isl/numbers/$number$lowercaseVariant.webp",
            exampleSentences = listOf("The number is $number."),
            voicePronunciation = "$number $lowercaseVariant",
            relatedSignIds = listOf("ISL-NUM-$number"),
            offlineBundled = true
        )
    }

    private fun categoryFor(name: String): SignCategory = when (name) {
        "Hello", "Hi", "Good Morning", "Good Afternoon", "Good Evening",
        "Good Night", "Thank You", "Please", "Sorry", "Excuse Me",
        "Welcome", "Goodbye" -> SignCategory.GREETINGS
        "Help", "Emergency", "Fire", "Police", "Ambulance", "Accident",
        "Danger", "Call Family" -> SignCategory.EMERGENCY
        "Hospital", "Doctor", "Medicine", "Pain" -> SignCategory.HEALTH
        "Family", "Mother", "Father", "Brother", "Sister", "Friend" ->
            SignCategory.FAMILY
        "Water", "Food", "Rice", "Milk", "Coffee", "Tea", "Juice",
        "Hungry", "Thirsty" -> SignCategory.FOOD
        "Teacher", "Student", "School", "Book", "Learn" -> SignCategory.EDUCATION
        "Office", "Work" -> SignCategory.WORK
        "Bus", "Train", "Ticket", "Airport", "Left", "Right", "Go",
        "Come", "Walk", "Run" -> SignCategory.TRAVEL
        "Happy", "Sad", "Angry", "Love", "Good", "Bad" -> SignCategory.EMOTIONS
        "Today", "Tomorrow", "Yesterday", "Morning", "Night", "Wait" ->
            SignCategory.TIME
        "Home", "Bathroom", "Market", "Station" -> SignCategory.PLACES
        "What", "Where", "When", "Who", "Why", "How" -> SignCategory.QUESTIONS
        "Dog", "Cat", "Cow", "Bird" -> SignCategory.ANIMALS
        "Red", "Blue", "Green", "Yellow", "Black", "White" -> SignCategory.COLORS
        "How are you", "I am fine", "What is your name", "I need water",
        "I need food", "Please help me", "Where is the bathroom" ->
            SignCategory.COMMON_SENTENCES
        else -> SignCategory.DAILY_NEEDS
    }

    private fun meaningFor(name: String): String = when (name) {
        "Help" -> "A request for immediate assistance."
        "Hospital" -> "A request or reference to a medical facility."
        "Medicine" -> "A reference to required medication."
        "Water" -> "A request or reference to drinking water."
        "Food" -> "A request or reference to something to eat."
        else -> "Communicates the word or phrase “$name”."
    }

    private fun examplesFor(name: String): List<String> = when (name) {
        "Help" -> listOf("Please help me.", "I need help now.")
        "Hospital" -> listOf("Please take me to the hospital.")
        "Medicine" -> listOf("I need my medicine.")
        "Water" -> listOf("I need water.", "Please give me water.")
        "Food" -> listOf("I need food.", "The food is ready.")
        else -> listOf("Use “$name” in a conversation.", "I signed “$name” clearly.")
    }

    private fun idFor(name: String): String =
        "ISL-" + name.uppercase()
            .replace(Regex("[^A-Z0-9]+"), "-")
            .trim('-')

    private fun numberName(number: Int): String = when (number) {
        0 -> "zero"
        1 -> "one"
        2 -> "two"
        3 -> "three"
        4 -> "four"
        5 -> "five"
        6 -> "six"
        7 -> "seven"
        8 -> "eight"
        9 -> "nine"
        10 -> "ten"
        else -> number.toString()
    }
}
