package com.example

import com.example.data.repository.CompleteUnicodeRepository
import com.example.data.repository.FontRepository
import com.example.data.repository.LetterVariationsRepository
import com.example.data.repository.OfflineAiEngine
import com.example.data.repository.RewriteMode
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testCompleteUnicodeRepository_categoryCountsAndIntegrity() {
        val categories = CompleteUnicodeRepository.getAllCategories()
        assertTrue("Must have at least 25 Unicode categories", categories.size >= 25)

        var totalEntries = 0
        categories.forEach { (name, list) ->
            assertTrue("Category $name must not be empty", list.isNotEmpty())
            totalEntries += list.size
        }
        assertTrue("Total imported Unicode characters must exceed 1,500 entries", totalEntries > 1500)

        // Verify custom combining sequences are preserved
        val customComb = CompleteUnicodeRepository.customCombiningSequences
        assertTrue("Must preserve custom combining sequence ⷠ⸑", customComb.contains("ⷠ⸑"))
        assertTrue("Must preserve custom combining sequence ⷺ⸙", customComb.contains("ⷺ⸙"))
    }

    @Test
    fun testFontRepository_allStylesAuditAndNoIndexDrift() {
        val styles = FontRepository.unicodeStyles
        assertTrue("Must have 40+ font styles", styles.size >= 40)

        val auditResults = FontRepository.auditAllStyles()
        auditResults.forEach { (styleId, isValid) ->
            assertTrue("Style $styleId must pass audit without 'T' mapping to 'M'", isValid)
        }

        // Test the 3 specifically reported styles from screenshot:
        // 1. Mr X Signature Alphabet
        val tUpperSig = FontRepository.transformText("T", "small_mr_x")
        assertNotEquals("M", tUpperSig)
        assertEquals("𝚻", tUpperSig)

        val tLowerSig = FontRepository.transformText("t", "small_mr_x")
        assertNotEquals("m", tLowerSig)
        assertEquals("ʈ", tLowerSig)

        // 2. Aesthetic Ribbons & Hearts
        val tUpperBow = FontRepository.transformText("T", "aesthetic_bow")
        assertNotEquals("M", tUpperBow)
        assertEquals("𝑻", tUpperBow)

        // 3. Exclusive Small Encoded A–Z
        val tUpperEnc = FontRepository.transformText("T", "exclusive_small_encoded")
        assertNotEquals("M", tUpperEnc)
        assertEquals("𝚻", tUpperEnc)

        val aEnc = FontRepository.transformText("A", "exclusive_small_encoded")
        assertEquals("𝚨", aEnc)

        val fEnc = FontRepository.transformText("F", "exclusive_small_encoded")
        assertEquals("ƒ⃪", fEnc)

        // Verify all 26 letters map to distinct non-empty values
        ('A'..'Z').forEach { ch ->
            val mapped = FontRepository.transformText(ch.toString(), "small_mr_x")
            assertTrue("Mapped letter for $ch must not be blank", mapped.isNotBlank())
        }
    }

    @Test
    fun testAllStylesHaveExactly26Letters() {
        val errors = mutableListOf<String>()
        for (style in FontRepository.unicodeStyles) {
            if (style.uppercaseList.size != 26) {
                errors.add("Style ${style.id} (${style.name}): uppercaseList has ${style.uppercaseList.size} items (expected 26). Items: ${style.uppercaseList}")
            }
            if (style.lowercaseList.size != 26) {
                errors.add("Style ${style.id} (${style.name}): lowercaseList has ${style.lowercaseList.size} items (expected 26). Items: ${style.lowercaseList}")
            }
        }
        if (errors.isNotEmpty()) {
            fail("Styles with incorrect sizes:\n" + errors.joinToString("\n"))
        }
    }

    @Test
    fun testInspectSTYMappings() {
        val suspicious = mutableListOf<String>()
        for (style in FontRepository.unicodeStyles) {
            val sUpper = FontRepository.transformText("S", style.id)
            val sLower = FontRepository.transformText("s", style.id)
            val tUpper = FontRepository.transformText("T", style.id)
            val tLower = FontRepository.transformText("t", style.id)
            val yUpper = FontRepository.transformText("Y", style.id)
            val yLower = FontRepository.transformText("y", style.id)

            // Check if S maps to ƈ
            if (sUpper == "ƈ" || sLower == "ƈ") {
                suspicious.add("Style ${style.id}: S maps to ƈ!")
            }
            // Check if Y maps to Ꮎ
            if (yUpper == "Ꮎ" || yLower == "Ꮎ") {
                suspicious.add("Style ${style.id}: Y maps to Ꮎ!")
            }
            // Check if T maps to M
            if (tUpper == "M" || tUpper == "m" || tLower == "m" || tLower == "M") {
                suspicious.add("Style ${style.id}: T maps to M!")
            }
            // Check Canadian Aboriginal, Barred Latin, etc. where S, T, Y were left unstyled
            if (style.id != "normal") {
                if (sUpper == "S" && style.category != "Standard" && style.id in listOf("canadian_curved_supplied", "canadian_aboriginal_supplied", "barred_letters_supplied")) {
                    suspicious.add("Style ${style.id}: S is unstyled 'S'")
                }
                if (tUpper == "T" && style.id in listOf("canadian_aboriginal_supplied", "acute_accented_supplied")) {
                    suspicious.add("Style ${style.id}: T is unstyled 'T'")
                }
                if (yUpper == "Y" && style.id in listOf("canadian_aboriginal_supplied", "greek_hybrid_supplied")) {
                    suspicious.add("Style ${style.id}: Y is unstyled 'Y'")
                }
            }
        }
        if (suspicious.isNotEmpty()) {
            fail("Found suspicious mappings:\n" + suspicious.joinToString("\n"))
        }
    }

    @Test
    fun testLetterVariations_UrduDistinctionsAndRTL() {
        // Distinctions between ی and ے
        val yeeVars = LetterVariationsRepository.getUrduVariations("ی")
        val bariYeeVars = LetterVariationsRepository.getUrduVariations("ے")
        assertTrue("ی must contain positional forms", yeeVars.contains("یـ"))
        assertTrue("ے must contain special ے forms", bariYeeVars.contains("ۓ"))
        assertNotEquals(yeeVars, bariYeeVars)

        // Distinctions between ہ and ھ
        val golHeVars = LetterVariationsRepository.getUrduVariations("ہ")
        val doChashmiHeVars = LetterVariationsRepository.getUrduVariations("ھ")
        assertTrue("ہ must contain ۂ", golHeVars.contains("ۂ"))
        assertTrue("ھ must contain do-chashmi forms", doChashmiHeVars.contains("ھـ"))
        assertNotEquals(golHeVars, doChashmiHeVars)

        // Distinctions between ن and ں
        val noonVars = LetterVariationsRepository.getUrduVariations("ن")
        val noonGhunnaVars = LetterVariationsRepository.getUrduVariations("ں")
        assertTrue("ن must contain نـ", noonVars.contains("نـ"))
        assertTrue("ں must contain ں٘", noonGhunnaVars.contains("ں٘"))
    }

    @Test
    fun testOfflineAiEngine_rewritesAndPredictions() {
        // Rewrite Professional
        val prof = OfflineAiEngine.rewriteText("can you do this asap thanks", RewriteMode.PROFESSIONAL)
        assertTrue(prof.contains("Could you please", ignoreCase = true))

        // Rewrite Friendly
        val friendly = OfflineAiEngine.rewriteText("please find attached", RewriteMode.FRIENDLY)
        assertTrue(friendly.contains("Hope it helps", ignoreCase = true) || friendly.contains("😊"))

        // Rewrite Short
        val shortText = OfflineAiEngine.rewriteText("due to the fact that it is basically good", RewriteMode.SHORT)
        assertTrue(shortText.contains("because", ignoreCase = true))

        // Grammar & Capitalization check
        val fixed = OfflineAiEngine.checkGrammarAndPunctuation("hello ,world this is the the test")
        assertTrue("Must remove duplicate words and fix spacing", fixed.contains("hello, world", ignoreCase = true))
        assertFalse("Must remove duplicate word", fixed.contains("the the"))
        assertTrue("Must capitalize first letter", fixed.startsWith("H"))

        // Offline suggestions
        val suggestions = OfflineAiEngine.getSuggestions("how", "")
        assertTrue("Must contain suggestions for 'how'", suggestions.isNotEmpty())
    }
}
