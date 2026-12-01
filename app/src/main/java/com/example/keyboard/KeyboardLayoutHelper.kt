package com.example.keyboard

object KeyboardLayoutHelper {

    val numberRow = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val urduNumberRow = listOf("۱", "۲", "۳", "۴", "۵", "۶", "۷", "۸", "۹", "۰")

    // --- English QWERTY ---
    val qwertyRow1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    val qwertyRow2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val qwertyRow3 = listOf("z", "x", "c", "v", "b", "n", "m")

    // --- Pakistani Urdu Phonetic Keyboard (Base Layer) ---
    // Every standard Urdu character placed according to the official Pakistani Urdu phonetic standard
    val urduRow1 = listOf("ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ")
    val urduRow2 = listOf("ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل")
    val urduRow3 = listOf("ز", "ش", "چ", "ط", "ب", "ن", "م")

    // --- Pakistani Urdu Phonetic Keyboard (Shift Layer) ---
    val urduShiftRow1 = listOf("ض", "ۃ", "ؑ", "ڑ", "ٹ", "ئ", "ؤ", "ى", "ھ", "ُ")
    val urduShiftRow2 = listOf("آ", "ص", "ڈ", "ٖ", "غ", "ۂ", "ۓ", "خ", "ؒ") // VIP FIX: "ح" (already in base row 2) and "ض" (already in shift row 1) duplicates replaced with missing "ۂ" and "ۓ"
    val urduShiftRow3 = listOf("ذ", "ژ", "ث", "ظ", "ً", "ں", "ّ")

    // --- Urdu Diacritics (Zer, Zabar, Pesh, Tashdeed, Tanween, etc.) ---
    val urduDiacritics = listOf(
        "َ", "ِ", "ُ", "ً", "ٍ", "ٌ", "ّ", "ْ",
        "ٰ", "ٖ", "ٗ", "٘", "ٔ", "ٕ", "ٓ", "ـ",
        "؟", "!", "۔", "،", "؛"
    )

    // --- Arabic Keyboard ---
    val arabicRow1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د")
    val arabicRow2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط")
    val arabicRow3 = listOf("ئ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ")

    // --- Pashto Keyboard ---
    val pashtoRow1 = listOf("ښ", "و", "ع", "ر", "ت", "ټ", "ي", "ې", "ه", "پ")
    val pashtoRow2 = listOf("ا", "س", "د", "ډ", "ګ", "ح", "ج", "چ", "ک", "ل")
    val pashtoRow3 = listOf("ز", "ږ", "ش", "ط", "ب", "ن", "ڼ", "م")

    // --- Symbols Layouts ---
    val symbols1Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val symbols1Row2 = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/")
    val symbols1Row3 = listOf("*", "\"", "'", ":", ";", "!", "?")

    val symbols2Row1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val symbols2Row2 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆")
    val symbols2Row3 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
    val symbols2Row4 = listOf("%", "©", "®", "™", "✓", "[", "]", "<", ">")

    // --- Long-Press Alternatives (for quick access to alternate letters without switching layers) ---
    val longPressAlternatives: Map<String, List<String>> = mapOf(
        // Urdu letters
        "ت" to listOf("ٹ", "ث", "ۃ"),
        "د" to listOf("ڈ", "ذ"),
        "ر" to listOf("ڑ", "ز", "ژ"),
        "ہ" to listOf("ھ", "ۃ", "ۂ"),
        "ی" to listOf("ے", "ئ", "ى"),
        "ن" to listOf("ں"),
        "ا" to listOf("آ", "إ", "أ", "ء"),
        "ک" to listOf("گ"),
        "ج" to listOf("چ", "ح", "خ"),
        "س" to listOf("ش", "ص", "ض"),
        "ط" to listOf("ظ"),
        "ع" to listOf("غ"),
        "ف" to listOf("ق"),
        "و" to listOf("ؤ"),
        "ب" to listOf("پ"),
        "ح" to listOf("خ"),
        "ز" to listOf("ژ", "ذ"),
        "ص" to listOf("ض"),
        "؟" to listOf("؟", "!", "،", "؛", "۔"),
        // English letters
        "a" to listOf("á", "à", "â", "ä", "ã", "å"),
        "e" to listOf("é", "è", "ê", "ë"),
        "i" to listOf("í", "ì", "î", "ï"),
        "o" to listOf("ó", "ò", "ô", "ö", "õ"),
        "u" to listOf("ú", "ù", "û", "ü"),
        "c" to listOf("ç"),
        "n" to listOf("ñ"),
        "s" to listOf("ß")
    )

    // Supported languages
    data class LanguageInfo(val code: String, val name: String, val nativeName: String, val isRtl: Boolean = false)
    val supportedLanguages = listOf(
        LanguageInfo("en", "English", "English", isRtl = false),
        LanguageInfo("ur", "Urdu", "اردو", isRtl = true),
        LanguageInfo("ru", "Roman Urdu", "Roman Urdu", isRtl = false),
        LanguageInfo("ar", "Arabic", "العربية", isRtl = true),
        LanguageInfo("ps", "Pashto", "پښتو", isRtl = true),
        LanguageInfo("hi", "Hindi", "हिन्दी", isRtl = false)
    )

    val commonRomanUrduAndEnglishSuggestions = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
        "kya", "kar", "rahe", "ho", "bhai", "shukriya", "salaam", "theek",
        "kaise", "acha", "bohot", "mujhe", "ap", "tum", "hum", "sab",
        "chalo", "zaroor", "yaar", "zabardast", "awesome", "hello",
        "keyboard", "stylish", "font", "mr x", "love", "good", "thanks",
        "کیا", "ہے", "اور", "میں", "نہیں", "آپ", "ہم", "تھا", "ہوں", "کو"
    )

    fun getSuggestions(currentWord: String): List<String> {
        if (currentWord.isBlank()) {
            return listOf("X-KEYBOARD", "Mr X", "❤️", "Type Without Limits", "Style")
        }
        val lower = currentWord.lowercase()
        val matches = commonRomanUrduAndEnglishSuggestions.filter {
            it.lowercase().startsWith(lower) && !it.equals(lower, ignoreCase = true)
        }.take(3)

        return if (matches.isNotEmpty()) {
            listOf(currentWord) + matches
        } else {
            listOf(currentWord, "${currentWord}❤️", "${currentWord}🔥", "${currentWord}✨")
        }
    }
}
