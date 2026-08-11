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
            (0..100).forEach { number -> add(createNumberSign(number)) }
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

    private val imageUrlMap = mapOf(
        "Hello" to "https://i.ytimg.com/vi/yBQA3coUjH0/hqdefault.jpg",
        "Thank You" to "https://i.ytimg.com/vi/Yz4vZ5ALDfw/hqdefault.jpg",
        "Please" to "https://i.ytimg.com/vi/ucFQ8RTTV4A/hqdefault.jpg",
        "Sorry" to "https://i.ytimg.com/vi/TiPPYhh323E/hqdefault.jpg",
        "Yes" to "https://i.ytimg.com/vi/LAT-u9Ww5ZU/hqdefault.jpg",
        "No" to "https://i.ytimg.com/vi/rvjY9vlX_H4/hqdefault.jpg",
        "I" to "https://i.ytimg.com/vi/0klM2u7dV9M/hqdefault.jpg",
        "You" to "https://i.ytimg.com/vi/phRNBxqNuFQ/hqdefault.jpg",
        "We" to "https://i.ytimg.com/vi/ajlN6H1IeNQ/hqdefault.jpg",
        "Water" to "https://i.ytimg.com/vi/6tq9K5bCLNw/hqdefault.jpg",
        "Food" to "https://i.ytimg.com/vi/okkkPNVcTfQ/hqdefault.jpg",
        "Hungry" to "https://i.ytimg.com/vi/Hx_qIWAYD-g/hqdefault.jpg",
        "Thirsty" to "https://i.ytimg.com/vi/wNm_sRMVOME/hqdefault.jpg",
        "Sleep" to "https://i.ytimg.com/vi/nIBj-sIAi3s/hqdefault.jpg",
        "Help" to "https://i.ytimg.com/vi/0iE1wBnQ7JY/hqdefault.jpg",
        "Emergency" to "https://i.ytimg.com/vi/hnwJMWsU8tg/hqdefault.jpg",
        "Police" to "https://i.ytimg.com/vi/NmPpZgrECW0/hqdefault.jpg",
        "Ambulance" to "https://i.ytimg.com/vi/eSiRWk0b_og/hqdefault.jpg",
        "Fire" to "https://i.ytimg.com/vi/Bw5ArWRzpAY/hqdefault.jpg",
        "Danger" to "https://i.ytimg.com/vi/YFrtVUeFoe4/hqdefault.jpg",
        "Mother" to "https://i.ytimg.com/vi/1sZ4BSOC8nc/hqdefault.jpg",
        "Father" to "https://i.ytimg.com/vi/iFW5Yv8aqcw/hqdefault.jpg",
        "Brother" to "https://i.ytimg.com/vi/zEhEGpPHGLE/hqdefault.jpg",
        "Sister" to "https://i.ytimg.com/vi/YCnpEJTrtb4/hqdefault.jpg",
        "Friend" to "https://i.ytimg.com/vi/T8g7H3Ie5YU/hqdefault.jpg",
        "Home" to "https://i.ytimg.com/vi/CW7GMWIBuvg/hqdefault.jpg",
        "School" to "https://i.ytimg.com/vi/OvDIlDiFmnU/hqdefault.jpg",
        "Teacher" to "https://i.ytimg.com/vi/tcHUMXaIuw0/hqdefault.jpg",
        "Student" to "https://i.ytimg.com/vi/Y66DFt19PyE/hqdefault.jpg",
        "Book" to "https://i.ytimg.com/vi/iCZL3lk119A/hqdefault.jpg",
        "Doctor" to "https://i.ytimg.com/vi/gh-j3RfTA4M/hqdefault.jpg",
        "Medicine" to "https://i.ytimg.com/vi/YQ-O-pVHqcE/hqdefault.jpg",
        "Pain" to "https://i.ytimg.com/vi/B71wV1k7n4M/hqdefault.jpg",
        "Walk" to "https://i.ytimg.com/vi/dnsRlHbxskg/hqdefault.jpg",
        "Stop" to "https://i.ytimg.com/vi/Vl5FZxkx3IQ/hqdefault.jpg",
        "Left" to "https://i.ytimg.com/vi/CpYIKn7qaIY/hqdefault.jpg",
        "Right" to "https://i.ytimg.com/vi/7P9YL1tEnVs/hqdefault.jpg",
        "Good" to "https://i.ytimg.com/vi/Ef0Ur3KN16M/hqdefault.jpg",
        "Bad" to "https://i.ytimg.com/vi/Wi0iDXiVO3Q/hqdefault.jpg",
        "Happy" to "https://i.ytimg.com/vi/p9SdpeHMkZ0/hqdefault.jpg",
        "Sad" to "https://i.ytimg.com/vi/-8lsoySXlPg/hqdefault.jpg",
        "Angry" to "https://i.ytimg.com/vi/x5VIvDZhXNg/hqdefault.jpg",
        "Love" to "https://i.ytimg.com/vi/BjsGSvt1mxA/hqdefault.jpg",
        "Afraid" to "https://i.ytimg.com/vi/1wTikbR4vsE/hqdefault.jpg",
        "Tired" to "https://i.ytimg.com/vi/r9DiSHym81k/hqdefault.jpg",
        "Eat" to "https://i.ytimg.com/vi/t729MGitv94/hqdefault.jpg",
        "1" to "https://i.ytimg.com/vi/HWrzrrE8-lY/hqdefault.jpg",
        "2" to "https://i.ytimg.com/vi/rK412FrGOxY/hqdefault.jpg",
        "3" to "https://i.ytimg.com/vi/MPCAeXe2E0c/hqdefault.jpg",
        "4" to "https://i.ytimg.com/vi/Ht6fXw6roFc/hqdefault.jpg"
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
            imageUrl = imageUrlMap[name],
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
            offlineBundled = index < 45 || category in setOf(
                SignCategory.EMERGENCY,
                SignCategory.GREETINGS
            )
        )
    }

    private fun createAlphabetSign(letter: Char): SignEntry {
        val id = "ISL-ALPHA-$letter"
        return SignEntry(
            signId = id,
            name = letter.toString(),
            category = SignCategory.ALPHABET,
            description = "The Indian Sign Language fingerspelling gesture for $letter.",
            meaning = "Represents the letter $letter in ISL fingerspelling.",
            difficulty = DifficultyLevel.BEGINNER,
            imageUrl = imageUrlMap[letter.toString()],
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
        return SignEntry(
            signId = id,
            name = number.toString(),
            category = SignCategory.NUMBERS,
            description = "The Indian Sign Language number gesture for $number.",
            meaning = "Represents the number $number.",
            difficulty = difficulty,
            imageUrl = imageUrlMap[number.toString()],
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
            offlineBundled = number <= 10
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
