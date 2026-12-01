package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences

enum class RewriteMode {
    PROFESSIONAL,
    FRIENDLY,
    SHORT,
    FORMAL
}

object OfflineAiEngine {

    // Common English dictionary with frequencies
    private val englishWords = setOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
        "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
        "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
        "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
        "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
        "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
        "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
        "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
        "great", "hello", "thanks", "thank", "please", "welcome", "keyboard", "typing",
        "awesome", "love", "friend", "family", "message", "today", "tomorrow", "tonight",
        "morning", "night", "happy", "beautiful", "amazing", "wonderful", "perfect", "always"
    )

    // Common Roman Urdu dictionary
    private val romanUrduWords = setOf(
        "aap", "kese", "kaise", "hain", "ho", "main", "hum", "tum", "mera", "meri", "mere",
        "apna", "apni", "apne", "kya", "kyun", "kab", "kahan", "kaise", "shukriya", "bohot",
        "boht", "acha", "achi", "ache", "theek", "shandar", "zabardast", "bhai", "yaar",
        "dost", "khuda", "hafiz", "salam", "walekum", "karo", "karein", "hoga", "hogi",
        "raha", "rahi", "rahe", "thoda", "thori", "ziada", "zaroor", "bilkul", "pyara", "khoob"
    )

    // Common Urdu dictionary
    private val urduWords = setOf(
        "السلام", "علیکم", "شکریہ", "آپ", "کیسے", "ہیں", "خیریت", "خوش", "آمدید", "صبح", "بخیر",
        "شب", "میں", "ہم", "تم", "کیا", "کیوں", "کہاں", "کب", "کون", "اچھا", "بہت", "پیارا",
        "خوبصورت", "محبت", "زندگی", "دوست", "بھائی", "اللہ", "حافظ", "انشاءاللہ", "ماشاءاللہ",
        "کیبورڈ", "ٹائپنگ", "مبارک", "سلامت", "رہیں", "کامیابی", "دل", "جان", "یقین", "امید"
    )

    // Common Pashto dictionary
    private val pashtoWords = setOf(
        "سلام", "مننه", "ښه", "راغلاست", "څنګه", "یاست", "ورور", "ژبه", "پښتو", "ډیر", "خوندور",
        "ښایسته", "ورځ", "شپه", "خدای", "پامان", "ملګری", "کور", "مینه", "وطن", "بریالیتوب"
    )

    // Next-word prediction bigrams
    private val nextWordMap: Map<String, List<String>> = mapOf(
        "how" to listOf("are", "is", "was", "can", "do"),
        "how are" to listOf("you", "things", "we", "your"),
        "thank" to listOf("you", "so", "very", "god"),
        "thank you" to listOf("so", "very", "much", "for"),
        "i" to listOf("am", "will", "have", "would", "love", "think", "can", "need"),
        "i am" to listOf("good", "fine", "happy", "here", "waiting", "ready"),
        "i will" to listOf("be", "do", "call", "send", "come", "help"),
        "what" to listOf("is", "are", "do", "happened", "about"),
        "where" to listOf("are", "is", "were", "did", "can"),
        "good" to listOf("morning", "night", "afternoon", "evening", "job", "luck"),
        "have a" to listOf("great", "nice", "wonderful", "good", "blessed"),
        "nice to" to listOf("meet", "see", "hear"),
        "please" to listOf("let", "find", "check", "call", "send", "help"),
        "type" to listOf("without", "fast", "here", "stylish"),
        "type without" to listOf("limits", "delay", "fear"),

        // Roman Urdu predictions
        "aap" to listOf("kaise", "kese", "kahan", "kya", "kab", "ko"),
        "aap kaise" to listOf("hain", "ho", "the"),
        "bohot" to listOf("shukriya", "acha", "pyara", "khoobsurat", "zabardast"),
        "boht" to listOf("shukriya", "acha", "pyara"),
        "kya" to listOf("haal", "baat", "hai", "karein", "socha"),
        "kya haal" to listOf("hai", "hain"),
        "khuda" to listOf("hafiz", "ka", "shukar"),
        "subha" to listOf("bakhair", "ka"),
        "shab" to listOf("bakhair"),

        // Urdu predictions
        "السلام" to listOf("علیکم", "علیکم ورحمۃ اللہ"),
        "آپ" to listOf("کیسے", "کا", "کی", "کو", "کہاں"),
        "آپ کیسے" to listOf("ہیں", "ہو"),
        "بہت" to listOf("بہت", "شکریہ", "اچھا", "پیارا", "خوبصورت"),
        "خوش" to listOf("آمدید", "رہیں", "قسمت"),
        "صبح" to listOf("بخیر"),
        "شب" to listOf("بخیر"),
        "اللہ" to listOf("حافظ", "کا شکر", "نگہبان"),
        "انشاء" to listOf("اللہ"),
        "ماشاء" to listOf("اللہ")
    )

    // Common spelling mistakes corrections
    private val typoCorrections = mapOf(
        "teh" to "the",
        "taht" to "that",
        "thsi" to "this",
        "waht" to "what",
        "whta" to "what",
        "recieved" to "received",
        "recieve" to "receive",
        "seperate" to "separate",
        "seperated" to "separated",
        "definately" to "definitely",
        "definatly" to "definitely",
        "becuase" to "because",
        "becasue" to "because",
        "untill" to "until",
        "tommorrow" to "tomorrow",
        "tomorow" to "tomorrow",
        "alot" to "a lot",
        "thx" to "thanks",
        "pls" to "please",
        "plz" to "please",
        "u" to "you",
        "ur" to "your",
        "r" to "are",
        "hru" to "how are you",
        "wru" to "where are you",
        "idk" to "I don't know",
        "tbh" to "to be honest",
        "omw" to "on my way",
        "ty" to "thank you",
        "tyvm" to "thank you very much",
        "np" to "no problem"
    )

    /**
     * Get offline suggestions for the current prefix or word.
     */
    fun getSuggestions(
        currentWord: String,
        previousWords: String = "",
        language: String = "en",
        context: Context? = null
    ): List<String> {
        val trimmedWord = currentWord.trim().lowercase()
        val trimmedPrev = previousWords.trim().lowercase()
        val results = LinkedHashSet<String>()

        // 1. Direct typo check
        typoCorrections[trimmedWord]?.let { correction ->
            results.add(correction)
        }

        // 2. Next-word prediction if currentWord is empty and previous words exist
        if (trimmedWord.isEmpty() && trimmedPrev.isNotEmpty()) {
            val lastTwoWords = trimmedPrev.split(" ").takeLast(2).joinToString(" ")
            val lastOneWord = trimmedPrev.split(" ").lastOrNull() ?: ""

            nextWordMap[lastTwoWords]?.let { results.addAll(it) }
            if (results.size < 4) {
                nextWordMap[lastOneWord]?.let { results.addAll(it) }
            }
        }

        // 3. Prefix matching from vocabulary
        if (trimmedWord.isNotEmpty()) {
            // Check learned words first
            if (context != null) {
                val learned = getLearnedWords(context)
                learned.filter { it.startsWith(trimmedWord, ignoreCase = true) }
                    .take(3)
                    .forEach { results.add(it) }
            }

            when (language) {
                "ur" -> {
                    urduWords.filter { it.startsWith(trimmedWord) }.take(5).forEach { results.add(it) }
                }
                "ps" -> {
                    pashtoWords.filter { it.startsWith(trimmedWord) }.take(5).forEach { results.add(it) }
                }
                else -> {
                    // English & Roman Urdu
                    englishWords.filter { it.startsWith(trimmedWord) }.take(4).forEach { results.add(it) }
                    romanUrduWords.filter { it.startsWith(trimmedWord) }.take(3).forEach { results.add(it) }

                    // Fuzzy match (distance <= 1) if no direct prefix matches
                    if (results.isEmpty() && trimmedWord.length >= 3) {
                        englishWords.filter { levenshteinDistance(trimmedWord, it) <= 1 }
                            .take(3)
                            .forEach { results.add(it) }
                    }
                }
            }
        }

        // 4. Default helpful suggestions if still empty
        if (results.isEmpty()) {
            if (trimmedWord.isNotEmpty()) {
                results.add(currentWord)
                results.add(currentWord.replaceFirstChar { it.uppercase() })
            } else {
                when (language) {
                    "ur" -> results.addAll(listOf("السلام علیکم", "شکریہ", "آپ کیسے ہیں؟", "ماشاءاللہ"))
                    "ps" -> results.addAll(listOf("سلام", "مننه", "ښه راغلاست", "څنګه یاست"))
                    else -> results.addAll(listOf("the", "I", "you", "and", "hello"))
                }
            }
        }

        return results.take(6).toList()
    }

    /**
     * Local AI text rewriting engine.
     * Works 100% locally and offline without external API calls or internet connection.
     */
    fun rewriteText(input: String, mode: RewriteMode): String {
        if (input.isBlank()) return input

        var text = input.trim()

        // 1. Expand common abbreviations
        typoCorrections.forEach { (abbr, full) ->
            val regex = "\\b$abbr\\b".toRegex(RegexOption.IGNORE_CASE)
            text = text.replace(regex, full)
        }

        return when (mode) {
            RewriteMode.PROFESSIONAL -> {
                var res = text
                res = res.replace(Regex("\\bcan you\\b", RegexOption.IGNORE_CASE), "Could you please")
                res = res.replace(Regex("\\bdo this\\b", RegexOption.IGNORE_CASE), "assist with this task")
                res = res.replace(Regex("\\basap\\b", RegexOption.IGNORE_CASE), "at your earliest convenience")
                res = res.replace(Regex("\\bthanks\\b", RegexOption.IGNORE_CASE), "Thank you very much")
                res = res.replace(Regex("\\blet me know\\b", RegexOption.IGNORE_CASE), "Please keep me informed")
                res = res.replace(Regex("\\bsorry for the delay\\b", RegexOption.IGNORE_CASE), "Thank you for your patience")
                res = res.replace(Regex("\\bi want\\b", RegexOption.IGNORE_CASE), "I would appreciate")
                res = res.replace(Regex("\\bgimme\\b", RegexOption.IGNORE_CASE), "Please provide me with")
                res = res.replace(Regex("\\btell me\\b", RegexOption.IGNORE_CASE), "Kindly advise")
                res = res.replaceFirstChar { it.uppercase() }
                if (!res.endsWith(".") && !res.endsWith("?") && !res.endsWith("!")) res += "."
                res
            }

            RewriteMode.FRIENDLY -> {
                var res = text
                res = res.replace(Regex("\\bplease find attached\\b", RegexOption.IGNORE_CASE), "Here is the file you needed! Hope it helps")
                res = res.replace(Regex("\\backnowledged\\b", RegexOption.IGNORE_CASE), "Got it, thank you so much! ✨")
                res = res.replace(Regex("\\bi will do it\\b", RegexOption.IGNORE_CASE), "Sure thing, I'll take care of it right away! 👍")
                res = res.replace(Regex("\\bregards\\b", RegexOption.IGNORE_CASE), "Warm wishes and take care! ❤️")
                res = res.replace(Regex("\\bhello\\b", RegexOption.IGNORE_CASE), "Hey there! 👋")
                res = res.replace(Regex("\\bthanks\\b", RegexOption.IGNORE_CASE), "Thanks a million! 😊")
                res = res.replaceFirstChar { it.uppercase() }
                if (!res.contains("!") && !res.contains("😊") && !res.contains("✨") && !res.contains("👍")) {
                    res += " 😊✨"
                }
                res
            }

            RewriteMode.SHORT -> {
                var res = text
                res = res.replace(Regex("\\bdue to the fact that\\b", RegexOption.IGNORE_CASE), "because")
                res = res.replace(Regex("\\bat the present time\\b", RegexOption.IGNORE_CASE), "now")
                res = res.replace(Regex("\\bin order to\\b", RegexOption.IGNORE_CASE), "to")
                res = res.replace(Regex("\\bbasically\\b", RegexOption.IGNORE_CASE), "")
                res = res.replace(Regex("\\bactually\\b", RegexOption.IGNORE_CASE), "")
                res = res.replace(Regex("\\bto be honest\\b", RegexOption.IGNORE_CASE), "")
                res = res.replace(Regex("\\s+"), " ").trim()
                res = res.replaceFirstChar { it.uppercase() }
                res
            }

            RewriteMode.FORMAL -> {
                var res = text
                res = res.replace(Regex("\\bhi\\b|\\bhey\\b", RegexOption.IGNORE_CASE), "Dear Sir/Madam,")
                res = res.replace(Regex("\\bbye\\b", RegexOption.IGNORE_CASE), "Yours sincerely,")
                res = res.replace(Regex("\\bcheck this\\b", RegexOption.IGNORE_CASE), "Please review the following information")
                res = res.replace(Regex("\\bgive me\\b", RegexOption.IGNORE_CASE), "Kindly furnish me with")
                res = res.replace(Regex("\\bneed help\\b", RegexOption.IGNORE_CASE), "I would welcome your valuable assistance")
                res = res.replaceFirstChar { it.uppercase() }
                if (!res.endsWith(".") && !res.endsWith("?")) res += "."
                res
            }
        }
    }

    /**
     * Local offline grammar and punctuation check.
     */
    fun checkGrammarAndPunctuation(input: String): String {
        if (input.isBlank()) return input

        var text = input.trim()

        // 1. Remove duplicate words (e.g. "the the" -> "the")
        text = text.replace(Regex("\\b(\\w+)\\s+\\1\\b", RegexOption.IGNORE_CASE), "$1")

        // 2. Fix spacing before punctuation (e.g. "hello ," -> "hello,")
        text = text.replace(Regex("\\s+([.,!?;:])"), "$1")

        // 3. Ensure space after punctuation (e.g. "hello,world" -> "hello, world")
        text = text.replace(Regex("([.,!?;:])([a-zA-Z])"), "$1 $2")

        // 4. Capitalize standalone 'i'
        text = text.replace(Regex("\\bi\\b"), "I")

        // 5. Capitalize first letter of sentences
        val sentences = text.split(Regex("([.!?]\\s*)"))
        val delimiterMatches = Regex("([.!?]\\s*)").findAll(text).map { it.value }.toList()

        val sb = StringBuilder()
        for (i in sentences.indices) {
            val s = sentences[i].trim()
            if (s.isNotEmpty()) {
                sb.append(s.replaceFirstChar { it.uppercase() })
            }
            if (i < delimiterMatches.size) {
                sb.append(delimiterMatches[i])
            }
        }

        var result = sb.toString().trim()
        if (result.isNotEmpty() && !result.endsWith(".") && !result.endsWith("?") && !result.endsWith("!")) {
            result += "."
        }

        return result
    }

    /**
     * Save user typed word locally for personalized suggestion learning.
     * Never called on password fields.
     */
    fun learnWord(context: Context, word: String) {
        val clean = word.trim().lowercase()
        if (clean.length in 3..25 && clean.all { it.isLetter() }) {
            val prefs = getPrefs(context)
            val learned = getLearnedWords(context).toMutableSet()
            if (learned.size > 200) {
                learned.remove(learned.first())
            }
            learned.add(clean)
            prefs.edit().putStringSet("learned_words", learned).apply()
        }
    }

    private fun getLearnedWords(context: Context): Set<String> {
        return getPrefs(context).getStringSet("learned_words", emptySet()) ?: emptySet()
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences("x_offline_ai_prefs", Context.MODE_PRIVATE)
    }

    /**
     * Genuine gesture swipe typing recognition.
     * Matches user touch-drag path across keyboard keys to vocabulary words.
     */
    fun recognizeSwipeGesture(
        pathKeys: List<String>,
        language: String = "en",
        context: Context? = null
    ): List<String> {
        if (pathKeys.size < 2) return emptyList()

        val cleanPath = pathKeys.map { it.lowercase() }.filter { it.length == 1 && it[0].isLetter() }
        if (cleanPath.isEmpty()) return emptyList()

        val startChar = cleanPath.first()[0]
        val endChar = cleanPath.last()[0]

        val dictionary = when (language) {
            "ur" -> urduWords
            "ps" -> pashtoWords
            "ru" -> romanUrduWords
            else -> englishWords + (context?.let { getLearnedWords(it) } ?: emptySet())
        }

        val candidates = mutableListOf<Pair<String, Int>>()

        for (word in dictionary) {
            if (word.length < 2) continue
            val lowerWord = word.lowercase()
            // Check start and end letter matching
            if (lowerWord.first() != startChar || lowerWord.last() != endChar) continue

            // Check if letters of word appear sequentially in cleanPath
            var pathIdx = 0
            var wordIdx = 0
            while (pathIdx < cleanPath.size && wordIdx < lowerWord.length) {
                if (cleanPath[pathIdx][0] == lowerWord[wordIdx]) {
                    wordIdx++
                }
                pathIdx++
            }

            if (wordIdx == lowerWord.length) {
                val diff = kotlin.math.abs(cleanPath.size - lowerWord.length)
                candidates.add(word to diff)
            }
        }

        candidates.sortBy { it.second }
        return candidates.map { it.first }.distinct().take(5)
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j

        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,      // deletion
                    dp[i][j - 1] + 1,      // insertion
                    dp[i - 1][j - 1] + cost // substitution
                )
            }
        }
        return dp[a.length][b.length]
    }
}
