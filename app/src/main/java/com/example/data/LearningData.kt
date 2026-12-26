package com.example.data

import androidx.compose.runtime.Immutable

enum class LearningSection {
    HINDI,
    ENGLISH,
    COUNTING
}

@Immutable
data class HindiItem(
    val letter: String,
    val word: String,
    val speechText: String,
    val emoji: String,
    val groupLabel: String,
    val accentHex: Long
)

@Immutable
data class EnglishItem(
    val upper: String,
    val lower: String,
    val word: String,
    val hindiMeaning: String,
    val speechText: String,
    val emoji: String,
    val accentHex: Long
)

@Immutable
data class CountingItem(
    val number: Int,
    val hindiWord: String,
    val englishWord: String,
    val speechText: String,
    val accentHex: Long
)

object LearningRepository {

    val hindiLetters: List<HindiItem> = listOf(
        // स्वर (Swar)
        HindiItem("अ", "अनार", "अ, से अनार", "🍎", "स्वर", 0xFFE53935),
        HindiItem("आ", "आम", "आ, से आम", "🥭", "स्वर", 0xFFFF9800),
        HindiItem("इ", "इमली", "इ, से इमली", "🌿", "स्वर", 0xFF6D4C41),
        HindiItem("ई", "ईख", "ई, से ईख", "🎋", "स्वर", 0xFF43A047),
        HindiItem("उ", "उल्लू", "उ, से उल्लू", "🦉", "स्वर", 0xFF8D6E63),
        HindiItem("ऊ", "ऊन", "ऊ, से ऊन", "🧶", "स्वर", 0xFFAB47BC),
        HindiItem("ऋ", "ऋषि", "ऋ, से ऋषि", "🧘", "स्वर", 0xFFFB8C00),
        HindiItem("ए", "एड़ी", "ए, से एड़ी", "🦶", "स्वर", 0xFFF06292),
        HindiItem("ऐ", "ऐनक", "ऐ, से ऐनक", "👓", "स्वर", 0xFF1E88E5),
        HindiItem("ओ", "ओखली", "ओ, से ओखली", "🥣", "स्वर", 0xFF00897B),
        HindiItem("औ", "औरत", "औ, से औरत", "👩", "स्वर", 0xFFD81B60),
        HindiItem("अं", "अंगूर", "अं, से अंगूर", "🍇", "स्वर", 0xFF7E57C2),
        HindiItem("अः", "अः खाली", "अः, खाली", "✨", "स्वर", 0xFFFFB300),

        // व्यंजन (Vyanjan)
        HindiItem("क", "कबूतर", "क, से कबूतर", "🕊️", "व्यंजन", 0xFF26A69A),
        HindiItem("ख", "खरगोश", "ख, से खरगोश", "🐰", "व्यंजन", 0xFFEC407A),
        HindiItem("ग", "गमला", "ग, से गमला", "🪴", "व्यंजन", 0xFF43A047),
        HindiItem("घ", "घर", "घ, से घर", "🏠", "व्यंजन", 0xFFFF7043),
        HindiItem("ङ", "ङ खाली", "ङ, खाली", "🌸", "व्यंजन", 0xFFAB47BC),

        HindiItem("च", "चम्मच", "च, से चम्मच", "🥄", "व्यंजन", 0xFF5C6BC0),
        HindiItem("छ", "छतरी", "छ, से छतरी", "☂️", "व्यंजन", 0xFF7E57C2),
        HindiItem("ज", "जहाज", "ज, से जहाज", "🚢", "व्यंजन", 0xFF039BE5),
        HindiItem("झ", "झंडा", "झ, से झंडा", "🇮🇳", "व्यंजन", 0xFFFF8F00),
        HindiItem("ञ", "ञ खाली", "ञ, खाली", "⭐", "व्यंजन", 0xFFFFB300),

        HindiItem("ट", "टमाटर", "ट, से टमाटर", "🍅", "व्यंजन", 0xFFE53935),
        HindiItem("ठ", "ठेला", "ठ, से ठेला", "🛒", "व्यंजन", 0xFF00ACC1),
        HindiItem("ड", "डमरू", "ड, से डमरू", "🥁", "व्यंजन", 0xFF8D6E63),
        HindiItem("ढ", "ढोलक", "ढ, से ढोलक", "🪘", "व्यंजन", 0xFFD81B60),
        HindiItem("ण", "ण खाली", "ण, खाली", "🌼", "व्यंजन", 0xFF43A047),

        HindiItem("त", "तरबूज", "त, से तरबूज", "🍉", "व्यंजन", 0xFFE53935),
        HindiItem("थ", "थर्मस", "थ, से थर्मस", "🧴", "व्यंजन", 0xFF26A69A),
        HindiItem("द", "दवात", "द, से दवात", "🖋️", "व्यंजन", 0xFF3949AB),
        HindiItem("ध", "धनुष", "ध, से धनुष", "🏹", "व्यंजन", 0xFFFB8C00),
        HindiItem("न", "नल", "न, से नल", "🚰", "व्यंजन", 0xFF039BE5),

        HindiItem("प", "पतंग", "प, से पतंग", "🪁", "व्यंजन", 0xFFFF5722),
        HindiItem("फ", "फल", "फ, से फल", "🍓", "व्यंजन", 0xFFE91E63),
        HindiItem("ब", "बत्तख", "ब, से बत्तख", "🦆", "व्यंजन", 0xFFFFB300),
        HindiItem("भ", "भालू", "भ, से भालू", "🐻", "व्यंजन", 0xFF795548),
        HindiItem("म", "मछली", "म, से मछली", "🐟", "व्यंजन", 0xFF0288D1),

        HindiItem("य", "यज्ञ", "य, से यज्ञ", "🔥", "व्यंजन", 0xFFFF7043),
        HindiItem("र", "रथ", "र, से रथ", "🛞", "व्यंजन", 0xFF8E24AA),
        HindiItem("ल", "लट्टू", "ल, से लट्टू", "🎯", "व्यंजन", 0xFF00897B),
        HindiItem("व", "वन", "व, से वन", "🌳", "व्यंजन", 0xFF2E7D32),

        HindiItem("श", "शलजम", "श, से शलजम", "🥕", "व्यंजन", 0xFFEF6C00),
        HindiItem("ष", "षटकोण", "ष, से षटकोण", "⬡", "व्यंजन", 0xFF5E35B1),
        HindiItem("स", "सूरज", "स, से सूरज", "☀️", "व्यंजन", 0xFFFFA000),
        HindiItem("ह", "हाथी", "ह, से हाथी", "🐘", "व्यंजन", 0xFF546E7A),

        HindiItem("क्ष", "क्षत्रिय", "क्ष, से क्षत्रिय", "🛡️", "संयुक्त व्यंजन", 0xFFC62828),
        HindiItem("त्र", "त्रिशूल", "त्र, से त्रिशूल", "🔱", "संयुक्त व्यंजन", 0xFFF57C00),
        HindiItem("ज्ञ", "ज्ञानी", "ज्ञ, से ज्ञानी", "📚", "संयुक्त व्यंजन", 0xFF283593)
    )

    val englishLetters: List<EnglishItem> = listOf(
        EnglishItem("A", "a", "Apple", "सेब", "A, for Apple", "🍎", 0xFFE53935),
        EnglishItem("B", "b", "Ball", "गेंद", "B, for Ball", "⚽", 0xFF1E88E5),
        EnglishItem("C", "c", "Cat", "बिल्ली", "C, for Cat", "🐱", 0xFFFB8C00),
        EnglishItem("D", "d", "Dog", "कुत्ता", "D, for Dog", "🐶", 0xFF8D6E63),
        EnglishItem("E", "e", "Elephant", "हाथी", "E, for Elephant", "🐘", 0xFF546E7A),
        EnglishItem("F", "f", "Fish", "मछली", "F, for Fish", "🐟", 0xFF00ACC1),
        EnglishItem("G", "g", "Grapes", "अंगूर", "G, for Grapes", "🍇", 0xFF7E57C2),
        EnglishItem("H", "h", "Horse", "घोड़ा", "H, for Horse", "🐴", 0xFF795548),
        EnglishItem("I", "i", "Ice Cream", "आइसक्रीम", "I, for Ice Cream", "🍦", 0xFFEC407A),
        EnglishItem("J", "j", "Joker", "जोकर", "J, for Joker", "🃏", 0xFFFF7043),
        EnglishItem("K", "k", "Kite", "पतंग", "K, for Kite", "🪁", 0xFF26A69A),
        EnglishItem("L", "l", "Lion", "शेर", "L, for Lion", "🦁", 0xFFFFA000),
        EnglishItem("M", "m", "Mango", "आम", "M, for Mango", "🥭", 0xFFFFB300),
        EnglishItem("N", "n", "Nest", "घोंसला", "N, for Nest", "🪺", 0xFF6D4C41),
        EnglishItem("O", "o", "Orange", "संतरा", "O, for Orange", "🍊", 0xFFFF6D00),
        EnglishItem("P", "p", "Parrot", "तोता", "P, for Parrot", "🦜", 0xFF43A047),
        EnglishItem("Q", "q", "Queen", "रानी", "Q, for Queen", "👑", 0xFFAB47BC),
        EnglishItem("R", "r", "Rabbit", "खरगोश", "R, for Rabbit", "🐰", 0xFFF06292),
        EnglishItem("S", "s", "Sun", "सूरज", "S, for Sun", "☀️", 0xFFFFB300),
        EnglishItem("T", "t", "Tiger", "बाघ", "T, for Tiger", "🐯", 0xFFEF6C00),
        EnglishItem("U", "u", "Umbrella", "छतरी", "U, for Umbrella", "☂️", 0xFF5C6BC0),
        EnglishItem("V", "v", "Van", "वैन", "V, for Van", "🚐", 0xFF039BE5),
        EnglishItem("W", "w", "Watch", "घड़ी", "W, for Watch", "⌚", 0xFF3949AB),
        EnglishItem("X", "x", "Xylophone", "ज़ाएलोफ़ोन", "X, for Xylophone", "🎹", 0xFF8E24AA),
        EnglishItem("Y", "y", "Yak", "याक", "Y, for Yak", "🐂", 0xFF6D4C41),
        EnglishItem("Z", "z", "Zebra", "ज़ेबरा", "Z, for Zebra", "🦓", 0xFF455A64)
    )

    private val hindiNumbers1To100 = arrayOf(
        "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ", "दस",
        "ग्यारह", "बारह", "तेरह", "चौदह", "पंद्रह", "सोलह", "सत्रह", "अठारह", "उन्नीस", "बीस",
        "इक्कीस", "बाईस", "तेईस", "चौबीस", "पच्चीस", "छब्बीस", "सत्ताईस", "अट्ठाईस", "उनतीस", "तीस",
        "इकतीस", "बत्तीस", "तैंतीस", "चौंतीस", "पैंतीस", "छत्तीस", "सैंतीस", "अड़तीस", "उनतालीस", "चालीस",
        "इकतालीस", "बयालीस", "तैंतालीस", "चवालीस", "पैंतालीस", "छियालीस", "सैंतालीस", "अड़तालीस", "उनचास", "पचास",
        "इक्यावन", "बावन", "तिरपन", "चौवन", "पचपन", "छप्पन", "सत्तावन", "अट्ठावन", "उनसठ", "साठ",
        "इकसठ", "बासठ", "तिरसठ", "चौंसठ", "पैंसठ", "छियासठ", "सड़सठ", "अड़सठ", "उनहत्तर", "सत्तर",
        "इकहत्तर", "बहत्तर", "तिहत्तर", "चौहत्तर", "पचहत्तर", "छिहत्तर", "सतहत्तर", "अठहत्तर", "उनासी", "अस्सी",
        "इक्यासी", "बयासी", "तिरासी", "चौरासी", "पचासी", "छियासी", "सत्तासी", "अट्ठासी", "नवासी", "नब्बे",
        "इक्यानवे", "बानवे", "तिरानवे", "चौरानवे", "पचानवे", "छियानवे", "सत्तानवे", "अट्ठानवे", "निन्यानवे", "सौ"
    )

    private val countingColors = longArrayOf(
        0xFF1FC16B, 0xFF2693FF, 0xFFFF7A2F, 0xFF7E57C2,
        0xFFE53935, 0xFF00ACC1, 0xFFFFA000, 0xFFEC407A
    )

    val countingNumbers: List<CountingItem> = (1..100).map { n ->
        val hindi = hindiNumbers1To100[n - 1]
        CountingItem(
            number = n,
            hindiWord = hindi,
            englishWord = numberToEnglish(n),
            speechText = "$n, $hindi",
            accentHex = countingColors[(n - 1) % countingColors.size]
        )
    }

    private fun numberToEnglish(n: Int): String {
        val ones = arrayOf(
            "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
            "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen",
            "Sixteen", "Seventeen", "Eighteen", "Nineteen"
        )
        val tens = arrayOf(
            "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
        )
        return when {
            n == 100 -> "One Hundred"
            n < 20 -> ones[n]
            n % 10 == 0 -> tens[n / 10]
            else -> "${tens[n / 10]} ${ones[n % 10]}"
        }
    }
}
