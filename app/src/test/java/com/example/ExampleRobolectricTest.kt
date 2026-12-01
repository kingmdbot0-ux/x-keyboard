package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.FontRepository
import com.example.data.repository.MrXCharacterRepository
import com.example.data.repository.ThemeRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("X-KEYBOARD", appName)
    }

    @Test
    fun `verify font transformation engine`() {
        val transformed = FontRepository.transformText("ABC", "bold_sans")
        assertEquals("𝗔𝗕𝗖", transformed)
    }

    @Test
    fun `verify Mr X characters are present and preserved`() {
        assertTrue(MrXCharacterRepository.customSmallLetters.contains("𝛂"))
        assertTrue(MrXCharacterRepository.customSmallLetters.contains("ʑ፝֟"))
        assertTrue(MrXCharacterRepository.decorativeSymbols.contains("𓆩֓⤹⤸֓𓆪"))
        assertTrue(MrXCharacterRepository.urduAndArabicMarks.contains("ــّْــ"))
    }

    @Test
    fun `verify at least 100 themes available`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ThemeRepository(context)
        val themes = repo.getAllThemes()
        assertTrue("Theme count should be >= 100, was ${themes.size}", themes.size >= 100)
    }

    @Test
    fun `verify exclusive small encoded A-Z mapping`() {
        val encoded = com.example.data.repository.NameDesignerEngine.toSmallEncoded("Mr X", false)
        assertTrue(encoded.isNotEmpty())
        assertTrue(encoded.contains("𝚳") || encoded.contains("ϻ֟፝"))
        assertTrue(encoded.contains("✗"))
    }

    @Test
    fun `verify name designer generates multiple categories`() {
        val designs = com.example.data.repository.NameDesignerEngine.generateAllDesigns("Aliyan")
        assertTrue(designs.size >= 30)
        assertTrue(designs.any { it.category == "Unicode Designs" })
        assertTrue(designs.any { it.category == "Small Encoded" })
        assertTrue(designs.any { it.category == "Hearts & Flowers" })
        assertTrue(designs.any { it.category == "Gaming & Bio" })
    }

    @Test
    fun `test Fix 1 - custom key overrides apply with size, shape, color and output`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.repository.KeyboardPreferences(context)

        // Save custom override for key 'q'
        val json = org.json.JSONObject().apply {
            put("q", org.json.JSONObject().apply {
                put("label", "★Q★")
                put("output", "★")
                put("bgColor", 0xFF1E1C2BL)
                put("borderColor", 0xFF00E5FFL)
                put("sizeWeight", 1.5)
                put("shape", "squircle")
            })
            put("space", org.json.JSONObject().apply {
                put("label", "Custom Space")
                put("output", "   ")
                put("sizeWeight", 2.0)
            })
        }
        prefs.customKeyOverridesJson = json.toString()

        val parsed = org.json.JSONObject(prefs.customKeyOverridesJson)
        assertTrue(parsed.has("q"))
        assertEquals("★Q★", parsed.getJSONObject("q").getString("label"))
        assertEquals("★", parsed.getJSONObject("q").getString("output"))
        assertEquals(1.5, parsed.getJSONObject("q").getDouble("sizeWeight"), 0.01)
        assertEquals("squircle", parsed.getJSONObject("q").getString("shape"))
        assertEquals(0xFF1E1C2BL, parsed.getJSONObject("q").getLong("bgColor"))

        assertTrue(parsed.has("space"))
        assertEquals("Custom Space", parsed.getJSONObject("space").getString("label"))
    }

    @Test
    fun `test Fix 2 - toolbar tools customization add remove reorder reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = com.example.data.repository.KeyboardPreferences(context)

        // Default toolbar contains language, fonts, etc.
        val defaultTools = prefs.toolbarTools
        assertTrue(defaultTools.contains("language"))
        assertTrue(defaultTools.contains("fonts"))

        // Reorder & customize toolbar
        val customLayout = listOf("fonts", "clipboard", "emoji")
        prefs.toolbarTools = customLayout
        assertEquals(listOf("fonts", "clipboard", "emoji"), prefs.toolbarTools)

        // Clear all
        prefs.toolbarTools = emptyList()
        assertTrue(prefs.toolbarTools.isEmpty())

        // Reset to default
        prefs.resetToolbarTools()
        assertEquals(com.example.data.repository.KeyboardPreferences.DEFAULT_TOOLBAR_TOOLS, prefs.toolbarTools)

        // Toggle toolbar visibility
        prefs.isToolbarEnabled = false
        assertEquals(false, prefs.isToolbarEnabled)
        prefs.isToolbarEnabled = true
        assertEquals(true, prefs.isToolbarEnabled)
    }

    @Test
    fun `test Fix 3 - custom typing style creator with Capital, Small, Digits and Urdu mappings`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val customRepo = com.example.data.repository.CustomCollectionRepository(context)

        val customUpper = ('A'..'Z').map { "⋆$it⋆" }
        val customLower = ('a'..'z').map { "•$it•" }
        val customDigits = ('0'..'9').map { "𝟘" }
        val customUrdu = mapOf(
            "ق" to "قً",
            "و" to "وَ",
            "ت" to "تّ"
        )

        val styleId = "custom_test_quad"
        val customFont = com.example.data.repository.CustomFontModel(
            id = styleId,
            name = "Test Quad Style",
            previewText = "⋆A⋆ •a• 𝟘 قً",
            uppercaseList = customUpper,
            lowercaseList = customLower,
            digitsList = customDigits,
            urduMap = customUrdu
        )
        customRepo.saveCustomFont(customFont)

        // Verify font repository loads it as a UnicodeFontStyle
        val loadedStyle = FontRepository.getStyleById(styleId, context)
        assertEquals("Test Quad Style", loadedStyle.name.substringAfter(" — "))
        assertEquals("⋆A⋆", loadedStyle.uppercaseList[0])
        assertEquals("•a•", loadedStyle.lowercaseList[0])
        assertEquals("𝟘", loadedStyle.digitsList[0])
        assertEquals("قً", loadedStyle.urduCharMap["ق"])

        // Verify FontRepository.transformText applies across all 4 sections
        val capitalTransformed = FontRepository.transformText("A", styleId, context)
        assertEquals("⋆A⋆", capitalTransformed)

        val smallTransformed = FontRepository.transformText("a", styleId, context)
        assertEquals("•a•", smallTransformed)

        val digitTransformed = FontRepository.transformText("0", styleId, context)
        assertEquals("𝟘", digitTransformed)

        val urduTransformed = FontRepository.transformText("ق", styleId, context)
        assertEquals("قً", urduTransformed)
    }
}
