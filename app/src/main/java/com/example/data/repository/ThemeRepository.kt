package com.example.data.repository

import android.content.Context
import com.example.data.model.KeyboardTheme
import com.example.data.model.ThemeCategory
import org.json.JSONArray
import org.json.JSONObject

class ThemeRepository(private val context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("x_custom_themes", Context.MODE_PRIVATE)

    val builtInThemes: List<KeyboardTheme> by lazy {
        generate100Themes()
    }

    fun getAllThemes(): List<KeyboardTheme> {
        return getCustomThemes() + builtInThemes
    }

    fun getThemeById(id: String): KeyboardTheme {
        return getAllThemes().find { it.id == id } ?: builtInThemes.first()
    }

    fun getCustomThemes(): List<KeyboardTheme> {
        val raw = prefs.getString("custom_themes_list", "[]") ?: "[]"
        val list = mutableListOf<KeyboardTheme>()
        try {
            val jsonArray = JSONArray(raw)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    KeyboardTheme(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        category = obj.optString("category", "My Custom Themes"),
                        bgPrimaryColor = obj.getLong("bgPrimaryColor"),
                        bgSecondaryColor = obj.optLong("bgSecondaryColor", obj.getLong("bgPrimaryColor")),
                        isGradient = obj.optBoolean("isGradient", false),
                        keyBgColor = obj.optLong("keyBgColor", 0xFF1E1C2B),
                        keyTextColor = obj.optLong("keyTextColor", 0xFFFFFFFF),
                        keyBorderColor = obj.optLong("keyBorderColor", 0x33FFFFFF),
                        accentColor = obj.optLong("accentColor", 0xFFA855F7),
                        keyCornerRadiusDp = obj.optInt("keyCornerRadiusDp", 8),
                        isRgbAnimated = obj.optBoolean("isRgbAnimated", false),
                        photoUri = obj.optString("photoUri", null).takeIf { !it.isNullOrEmpty() },
                        isVideo = obj.optBoolean("isVideo", false),
                        backgroundBlur = obj.optDouble("backgroundBlur", 0.0).toFloat(),
                        backgroundBrightness = obj.optDouble("backgroundBrightness", 1.0).toFloat(),
                        backgroundOpacity = obj.optDouble("backgroundOpacity", 1.0).toFloat(),
                        isCustom = true
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveCustomTheme(theme: KeyboardTheme) {
        val current = getCustomThemes().toMutableList()
        val index = current.indexOfFirst { it.id == theme.id }
        if (index >= 0) {
            current[index] = theme
        } else {
            current.add(0, theme)
        }
        persistCustomThemes(current)
    }

    fun deleteCustomTheme(id: String) {
        val current = getCustomThemes().filterNot { it.id == id }
        persistCustomThemes(current)
    }

    fun duplicateCustomTheme(theme: KeyboardTheme): KeyboardTheme {
        val copy = theme.copy(
            id = "custom_" + System.currentTimeMillis(),
            name = "${theme.name} (Copy)"
        )
        saveCustomTheme(copy)
        return copy
    }

    fun exportThemesJson(): String {
        val raw = prefs.getString("custom_themes_list", "[]") ?: "[]"
        return raw
    }

    fun importThemesJson(jsonString: String): Boolean {
        return try {
            val array = JSONArray(jsonString)
            if (array.length() >= 0) {
                prefs.edit().putString("custom_themes_list", jsonString).apply()
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    private fun persistCustomThemes(themes: List<KeyboardTheme>) {
        val jsonArray = JSONArray()
        for (theme in themes) {
            val obj = JSONObject().apply {
                put("id", theme.id)
                put("name", theme.name)
                put("category", theme.category)
                put("bgPrimaryColor", theme.bgPrimaryColor)
                put("bgSecondaryColor", theme.bgSecondaryColor)
                put("isGradient", theme.isGradient)
                put("keyBgColor", theme.keyBgColor)
                put("keyTextColor", theme.keyTextColor)
                put("keyBorderColor", theme.keyBorderColor)
                put("accentColor", theme.accentColor)
                put("keyCornerRadiusDp", theme.keyCornerRadiusDp)
                put("isRgbAnimated", theme.isRgbAnimated)
                put("photoUri", theme.photoUri ?: "")
                put("isVideo", theme.isVideo)
                put("backgroundBlur", theme.backgroundBlur.toDouble())
                put("backgroundBrightness", theme.backgroundBrightness.toDouble())
                put("backgroundOpacity", theme.backgroundOpacity.toDouble())
                put("isCustom", true)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("custom_themes_list", jsonArray.toString()).apply()
    }

    private fun generate100Themes(): List<KeyboardTheme> {
        val list = mutableListOf<KeyboardTheme>()

        // 0. VIP GOLD GLASS (new default for fresh installs, VIP build)
        list.add(KeyboardTheme("vip_gold_glass", "VIP Gold Glass 👑", ThemeCategory.LUXURY.displayName, 0xCC0B0910, 0xD91A1408, true, 0x4D2B1D0A, 0xFFFFF3D6, 0xFFFBBF24, 0xFFF59E0B, 12, keyShadow = true, keyBorderWidthDp = 1.6f))

        // 0b. Primary Translucent Glass
        list.add(KeyboardTheme("translucent_glass", "Translucent Glass (Default)", ThemeCategory.GLASS.displayName, 0x550F0E1E, 0x771A1633, true, 0x33FFFFFF, 0xFFFFFFFF, 0x55FFFFFF, 0xFF00E5FF, 10))

        // --- 12 REFERENCE COLLAGE KEYBOARD THEMES (MR X SIGNATURE) ---
        list.add(KeyboardTheme("ref_glossy_gold_bronze", "1. Glossy Gold & Bronze", ThemeCategory.LUXURY.displayName, 0xFF1C1308, 0xFF3D2A10, true, 0xCC5A3F19, 0xFFFFF8E7, 0xFFD4AF37, 0xFFFFD700, 10, keyShadow = true))
        list.add(KeyboardTheme("ref_dark_blue_celestial", "2. Dark Blue Celestial", ThemeCategory.SKY.displayName, 0xFF080D1A, 0xFF14203D, true, 0xBB1E2C52, 0xFFF0F9FF, 0xFF60A5FA, 0xFF38BDF8, 8, animatedEffect = "stars"))
        list.add(KeyboardTheme("ref_black_teal_neon", "3. Black w/ Teal Neon Outlines", ThemeCategory.NEON.displayName, 0xFF09090D, 0xFF0E1318, false, 0xEE12181F, 0xFFE0F7FA, 0xFF00F0FF, 0xFF00E5FF, 8, keyBorderWidthDp = 1.8f))
        list.add(KeyboardTheme("ref_soft_pink", "4. Soft Pink Keyboard", ThemeCategory.AESTHETIC.displayName, 0xFF2A1522, 0xFF421E36, true, 0xCC5E2D4E, 0xFFFFF0F5, 0xFFF472B6, 0xFFEC4899, 12, keyShadow = true))
        list.add(KeyboardTheme("ref_purple_galaxy", "5. Purple Galaxy Keyboard", ThemeCategory.AESTHETIC.displayName, 0xFF0F071E, 0xFF250D48, true, 0xCC39146B, 0xFFFAF5FF, 0xFFC084FC, 0xFFA855F7, 10, animatedEffect = "galaxy"))
        list.add(KeyboardTheme("ref_warm_amber_gold", "6. Warm Amber & Gold", ThemeCategory.LUXURY.displayName, 0xFF1C0F04, 0xFF361C08, true, 0xCC542C0D, 0xFFFFFBEB, 0xFFF59E0B, 0xFFFBBF24, 8, keyShadow = true))
        list.add(KeyboardTheme("ref_rainbow_rgb_outline", "7. Rainbow RGB Outline", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF0A0A10, 0xFF151422, true, 0xDD1B192E, 0xFFFFFFFF, 0xFFFF007F, 0xFF00E5FF, 8, isRgbAnimated = true, keyBorderWidthDp = 1.8f))
        list.add(KeyboardTheme("ref_blue_pink_gradient", "8. Blue & Pink Gradient", ThemeCategory.GRADIENT.displayName, 0xFF120E2E, 0xFF38103A, true, 0xCC281F4B, 0xFFFDF4FF, 0xFFE879F9, 0xFF38BDF8, 10, keyShadow = true))
        list.add(KeyboardTheme("ref_cute_pastel", "9. Cute Pastel Keyboard", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF2B2236, 0xFF3E314D, true, 0xCC534368, 0xFFFFF7ED, 0xFFF9A8D4, 0xFFC084FC, 14, keyShadow = true))
        list.add(KeyboardTheme("ref_multicolor_glowing_neon", "10. Multicolor Glowing Neon", ThemeCategory.NEON.displayName, 0xFF06060C, 0xFF120924, true, 0xDD171130, 0xFFFFFFFF, 0xFF22C55E, 0xFFF43F5E, 8, isRgbAnimated = true, keyBorderWidthDp = 2.0f))
        list.add(KeyboardTheme("ref_yellow_gold_rounded", "11. Yellow Gold Rounded", ThemeCategory.LUXURY.displayName, 0xFF1E1805, 0xFF382D0A, true, 0xCC54440F, 0xFFFEF08A, 0xFFEAB308, 0xFFFACC15, 16, keyShadow = true))
        list.add(KeyboardTheme("ref_dark_futuristic_cyber", "12. Dark Futuristic Blue Cyber", ThemeCategory.CYBERPUNK.displayName, 0xFF040A14, 0xFF08182D, true, 0xDD0D2644, 0xFFE0F2FE, 0xFF0284C7, 0xFF00E5FF, 6, keyBorderWidthDp = 1.5f))

        // --- PART 3: STYLISH BUBBLE KEYBOARD DESIGNS ---
        list.add(KeyboardTheme("bubble_glossy_pink", "Glossy Pink Bubble", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF2E1326, 0xFF4A1E3E, true, 0xCCFF69B4, 0xFFFFFFFF, 0xFFFFB6C1, 0xFFFF1493, 16, keyShadow = true, keyBorderWidthDp = 1.5f))
        list.add(KeyboardTheme("bubble_strawberry_delight", "Strawberry Delight Bubble", ThemeCategory.AESTHETIC.displayName, 0xFF350E18, 0xFF581726, true, 0xCCE11D48, 0xFFFFF1F2, 0xFFFB7185, 0xFFF43F5E, 14, keyShadow = true, keyBorderWidthDp = 1.2f))
        list.add(KeyboardTheme("bubble_floral_garden", "Floral Blossom Garden", ThemeCategory.FLOWERS.displayName, 0xFF1E1428, 0xFF3D2650, true, 0xCC8B5CF6, 0xFFFAF5FF, 0xFFC084FC, 0xFFEC4899, 14, keyShadow = true, keyBorderWidthDp = 1.2f))
        list.add(KeyboardTheme("bubble_3d_caramel", "Puffy Caramel 3D", ThemeCategory.THREE_D.displayName, 0xFF2A1A0F, 0xFF4D301B, true, 0xCCB45309, 0xFFFFFBEB, 0xFFF59E0B, 0xFFD97706, 18, keyShadow = true, keyBorderWidthDp = 1.8f))
        list.add(KeyboardTheme("bubble_mint_pastel", "Cute Mint & Lavender Pastel", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF132A26, 0xFF1D443D, true, 0xCC14B8A6, 0xFFF0FDFA, 0xFF5EEAD4, 0xFFA78BFA, 16, keyShadow = true, keyBorderWidthDp = 1.4f))
        list.add(KeyboardTheme("bubble_shiny_aqua", "Shiny Aqua Glass Bubble", ThemeCategory.GLASS.displayName, 0xFF0A1F2E, 0xFF123B58, true, 0xAA0EA5E9, 0xFFF0F9FF, 0xFF7DD3FC, 0xFF00E5FF, 16, keyShadow = true, keyBorderWidthDp = 1.6f))
        list.add(KeyboardTheme("bubble_golden_honey", "3D Golden Honeycomb", ThemeCategory.LUXURY.displayName, 0xFF261D05, 0xFF4A380A, true, 0xCCD97706, 0xFFFEF3C7, 0xFFFBBF24, 0xFFF59E0B, 16, keyShadow = true, keyBorderWidthDp = 1.8f))
        list.add(KeyboardTheme("bubble_sakura_dream", "Sakura Blossom Dream", ThemeCategory.FLOWERS.displayName, 0xFF2C1625, 0xFF4E2442, true, 0xCCF472B6, 0xFFFFF0F5, 0xFFFBCFE8, 0xFFEC4899, 16, keyShadow = true, keyBorderWidthDp = 1.4f))

        // 1. Premium Black (5)
        list.add(KeyboardTheme("amoled_obsidian", "Obsidian Cyber", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF0D0B18, 0xFF19162B, true, 0xFF1E1B32, 0xFFFFFFFF, 0x44A855F7, 0xFFA855F7, 8))
        list.add(KeyboardTheme("black_carbon", "Carbon Stealth", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF121212, 0xFF1A1A1A, true, 0xFF242424, 0xFFE0E0E0, 0x33444444, 0xFF38BDF8, 6))
        list.add(KeyboardTheme("black_onyx", "Onyx Glow", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF0B0A10, 0xFF13111C, false, 0xFF1A1826, 0xFFF8FAFC, 0x4400E5FF, 0xFF00E5FF, 10))
        list.add(KeyboardTheme("black_shadow", "Shadow Edge", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF09080E, 0xFF151421, true, 0xFF201E31, 0xFFEDE9FE, 0x44C084FC, 0xFFC084FC, 8))
        list.add(KeyboardTheme("black_hyper", "Hyper Void", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF060608, 0xFF0F0F14, true, 0xFF181822, 0xFFFFFFFF, 0x33FFFFFF, 0xFFF43F5E, 12))

        // 2. AMOLED Black (5)
        list.add(KeyboardTheme("amoled_pure", "Pure AMOLED 0%", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF0A0A0A, 0xFFFFFFFF, 0x22FFFFFF, 0xFF00E5FF, 6))
        list.add(KeyboardTheme("amoled_neon_edge", "AMOLED Neon Edge", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF0E0E12, 0xFFFFFFFF, 0xFFA855F7, 0xFFA855F7, 8))
        list.add(KeyboardTheme("amoled_pitch_cyan", "Pitch Cyan Glow", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF080D12, 0xFFE0F2FE, 0xFF0284C7, 0xFF38BDF8, 10))
        list.add(KeyboardTheme("amoled_matrix", "AMOLED Terminal", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF051208, 0xFF86EFAC, 0xFF16A34A, 0xFF22C55E, 4))
        list.add(KeyboardTheme("amoled_eclipse", "Eclipse Gold", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF121008, 0xFFFEF3C7, 0xFFD97706, 0xFFF59E0B, 8))

        // 3. iOS Inspired (5)
        list.add(KeyboardTheme("ios_midnight", "Cupertino Midnight", ThemeCategory.IOS_INSPIRED.displayName, 0xFF1C1C1E, 0xFF2C2C2E, false, 0xFF3A3A3C, 0xFFFFFFFF, 0x00000000, 0xFF0A84FF, 7))
        list.add(KeyboardTheme("ios_clean_white", "Cupertino Light", ThemeCategory.IOS_INSPIRED.displayName, 0xFFF2F2F7, 0xFFE5E5EA, false, 0xFFFFFFFF, 0xFF000000, 0x22000000, 0xFF007AFF, 7))
        list.add(KeyboardTheme("ios_slate_glass", "SF Slate Frosted", ThemeCategory.IOS_INSPIRED.displayName, 0xFF1E242B, 0xFF2A323D, true, 0x88384452, 0xFFF1F5F9, 0x44FFFFFF, 0xFF38BDF8, 8))
        list.add(KeyboardTheme("ios_deep_graphite", "Apple Graphite", ThemeCategory.IOS_INSPIRED.displayName, 0xFF161618, 0xFF202024, false, 0xFF2A2A2E, 0xFFE4E4E7, 0x22FFFFFF, 0xFFA1A1AA, 6))
        list.add(KeyboardTheme("ios_titanium", "Titanium Natural", ThemeCategory.IOS_INSPIRED.displayName, 0xFF272624, 0xFF363432, true, 0xFF45423E, 0xFFF5F5F4, 0x33A8A29E, 0xFFD6D3D1, 8))

        // 4. RGB Keyboard (5)
        list.add(KeyboardTheme("rgb_chroma", "RGB Chroma Wave", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF080710, 0xFF120E24, true, 0xFF19142F, 0xFFFFFFFF, 0xFFA855F7, 0xFF00E5FF, 8, isRgbAnimated = true))
        list.add(KeyboardTheme("rgb_spectrum", "Spectrum Pulse", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF05050A, 0xFF0B1020, true, 0xFF121933, 0xFFFFFFFF, 0xFF38BDF8, 0xFFF43F5E, 10, isRgbAnimated = true))
        list.add(KeyboardTheme("rgb_prism", "Prism Flow", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF080511, 0xFF180A28, true, 0xFF22113A, 0xFFFFFFFF, 0xFFC084FC, 0xFFF59E0B, 8, isRgbAnimated = true))
        list.add(KeyboardTheme("rgb_aurora", "Aurora Borealis", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF040E14, 0xFF072421, true, 0xFF0D3631, 0xFFCCFBF1, 0xFF2DD4BF, 0xFF14B8A6, 9, isRgbAnimated = true))
        list.add(KeyboardTheme("rgb_cyber", "Cyber Rainbow", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF0F0816, 0xFF210926, true, 0xFF2E1338, 0xFFFFFFFF, 0xFFEC4899, 0xFF06B6D4, 6, isRgbAnimated = true))

        // 5. Neon (5)
        list.add(KeyboardTheme("neon_electric_purple", "Electric Purple Neon", ThemeCategory.NEON.displayName, 0xFF100720, 0xFF230D42, true, 0xFF32145E, 0xFFFFFFFF, 0xFFC084FC, 0xFFA855F7, 8))
        list.add(KeyboardTheme("neon_cyan_pulse", "Neon Cyan Pulse", ThemeCategory.NEON.displayName, 0xFF04121A, 0xFF072738, true, 0xFF0A374E, 0xFFE0F2FE, 0xFF00E5FF, 0xFF00E5FF, 10))
        list.add(KeyboardTheme("neon_tokyo_pink", "Tokyo Neon Pink", ThemeCategory.NEON.displayName, 0xFF1A0614, 0xFF360C2A, true, 0xFF4A133B, 0xFFFFF1F2, 0xFFFB7185, 0xFFF43F5E, 8))
        list.add(KeyboardTheme("neon_acid_green", "Acid Neon Green", ThemeCategory.NEON.displayName, 0xFF06150B, 0xFF0F2B18, true, 0xFF173E24, 0xFFDCFCE7, 0xFF4ADE80, 0xFF22C55E, 6))
        list.add(KeyboardTheme("neon_amber_blaze", "Amber Neon Blaze", ThemeCategory.NEON.displayName, 0xFF1A0F04, 0xFF331C08, true, 0xFF4A2A0D, 0xFFFEF3C7, 0xFFFBBF24, 0xFFF59E0B, 8))

        // 6. Cyberpunk (5)
        list.add(KeyboardTheme("cyber_2077", "Night City 2077", ThemeCategory.CYBERPUNK.displayName, 0xFF181503, 0xFF2E2606, true, 0xFF42370A, 0xFFFACC15, 0xFF00E5FF, 0xFFEAB308, 4))
        list.add(KeyboardTheme("cyber_synthwave", "Synthwave Sunset", ThemeCategory.CYBERPUNK.displayName, 0xFF160A26, 0xFF2B0A3D, true, 0xFF3D1256, 0xFFFDF2F8, 0xFFF43F5E, 0xFF8B5CF6, 10))
        list.add(KeyboardTheme("cyber_katana", "Neon Katana", ThemeCategory.CYBERPUNK.displayName, 0xFF0D0A17, 0xFF1C1333, true, 0xFF281C48, 0xFFF1F5F9, 0xFF38BDF8, 0xFFE11D48, 6))
        list.add(KeyboardTheme("cyber_matrix_glitch", "Glitch Overdrive", ThemeCategory.CYBERPUNK.displayName, 0xFF050807, 0xFF0C1713, true, 0xFF132620, 0xFF6EE7B7, 0xFF059669, 0xFF10B981, 4))
        list.add(KeyboardTheme("cyber_technopolis", "Technopolis Blue", ThemeCategory.CYBERPUNK.displayName, 0xFF070F1E, 0xFF0F203D, true, 0xFF162D53, 0xFFE0F2FE, 0xFF60A5FA, 0xFF2563EB, 8))

        // 7. Gaming (5)
        list.add(KeyboardTheme("game_razer", "Apex Viper Green", ThemeCategory.GAMING.displayName, 0xFF080D09, 0xFF101C12, true, 0xFF192B1C, 0xFFF0FDF4, 0xFF22C55E, 0xFF16A34A, 6))
        list.add(KeyboardTheme("game_rog_red", "Republic Crimson", ThemeCategory.GAMING.displayName, 0xFF140709, 0xFF290E12, true, 0xFF3B151A, 0xFFFFF1F2, 0xFFEF4444, 0xFFDC2626, 6))
        list.add(KeyboardTheme("game_mecha", "Mecha Titanium", ThemeCategory.GAMING.displayName, 0xFF14171A, 0xFF23282E, true, 0xFF313840, 0xFFF8FAFC, 0xFF64748B, 0xFF38BDF8, 4))
        list.add(KeyboardTheme("game_stealth", "Stealth Operative", ThemeCategory.GAMING.displayName, 0xFF0D0E10, 0xFF191B1F, true, 0xFF24272D, 0xFFCBD5E1, 0xFF475569, 0xFF94A3B8, 6))
        list.add(KeyboardTheme("game_radiant", "Radiant Champion", ThemeCategory.GAMING.displayName, 0xFF141005, 0xFF2B210B, true, 0xFF3D3012, 0xFFFEF9C3, 0xFFEAB308, 0xFFCA8A04, 8))

        // 8. Romantic (5)
        list.add(KeyboardTheme("romantic_rose", "Velvet Dark Rose", ThemeCategory.ROMANTIC.displayName, 0xFF200A15, 0xFF361023, true, 0xFF471730, 0xFFFCE7F3, 0xFFEC4899, 0xFFDB2777, 12))
        list.add(KeyboardTheme("romantic_lavender", "Sweet Lavender", ThemeCategory.ROMANTIC.displayName, 0xFF1E172E, 0xFF2E2447, true, 0xFF3F3260, 0xFFF3E8FF, 0xFFA855F7, 0xFF9333EA, 14))
        list.add(KeyboardTheme("romantic_moonlight", "Moonlight Serenade", ThemeCategory.ROMANTIC.displayName, 0xFF131524, 0xFF20233B, true, 0xFF2E3253, 0xFFE0E7FF, 0xFF818CF8, 0xFF6366F1, 10))
        list.add(KeyboardTheme("romantic_cherry", "Cherry Kiss", ThemeCategory.ROMANTIC.displayName, 0xFF260D15, 0xFF401623, true, 0xFF541E2F, 0xFFFFF1F2, 0xFFFB7185, 0xFFF43F5E, 12))
        list.add(KeyboardTheme("romantic_pastel", "Soft Pastel Bloom", ThemeCategory.ROMANTIC.displayName, 0xFF2B1D27, 0xFF3D2A37, true, 0xFF4E3747, 0xFFFCE7F3, 0xFFF472B6, 0xFFEC4899, 16))

        // 9. Flowers (5)
        list.add(KeyboardTheme("flower_sakura", "Sakura Blossom Night", ThemeCategory.FLOWERS.displayName, 0xFF23101C, 0xFF3A1A2F, true, 0xFF4D243F, 0xFFFDF2F8, 0xFFF472B6, 0xFFDB2777, 10))
        list.add(KeyboardTheme("flower_orchid", "Midnight Orchid", ThemeCategory.FLOWERS.displayName, 0xFF1B0D2E, 0xFF2D164D, true, 0xFF3E1F6B, 0xFFFAF5FF, 0xFFC084FC, 0xFFA855F7, 12))
        list.add(KeyboardTheme("flower_lotus", "Mystic Lotus", ThemeCategory.FLOWERS.displayName, 0xFF101E26, 0xFF193240, true, 0xFF234457, 0xFFECFEFF, 0xFF22D3EE, 0xFF0891B2, 10))
        list.add(KeyboardTheme("flower_peony", "Royal Peony", ThemeCategory.FLOWERS.displayName, 0xFF240A18, 0xFF3B1228, true, 0xFF4F1A36, 0xFFFCE7F3, 0xFFE11D48, 0xFFBE123C, 8))
        list.add(KeyboardTheme("flower_marigold", "Golden Marigold", ThemeCategory.FLOWERS.displayName, 0xFF241505, 0xFF3D230A, true, 0xFF54310E, 0xFFFEF3C7, 0xFFF59E0B, 0xFFD97706, 8))

        // 10. Nature (5)
        list.add(KeyboardTheme("nature_forest", "Boreal Forest", ThemeCategory.NATURE.displayName, 0xFF08140D, 0xFF102619, true, 0xFF193826, 0xFFECFDF5, 0xFF34D399, 0xFF059669, 8))
        list.add(KeyboardTheme("nature_ocean", "Ocean Deep Abyss", ThemeCategory.NATURE.displayName, 0xFF05131E, 0xFF0A2336, true, 0xFF10334E, 0xFFE0F2FE, 0xFF38BDF8, 0xFF0284C7, 10))
        list.add(KeyboardTheme("nature_emerald", "Emerald Moss", ThemeCategory.NATURE.displayName, 0xFF0B1710, 0xFF152A1E, true, 0xFF1F3D2C, 0xFFD1FAE5, 0xFF10B981, 0xFF047857, 8))
        list.add(KeyboardTheme("nature_mountain", "Alpine Mountain Mist", ThemeCategory.NATURE.displayName, 0xFF13171F, 0xFF212836, true, 0xFF2E384B, 0xFFF1F5F9, 0xFF94A3B8, 0xFF64748B, 6))
        list.add(KeyboardTheme("nature_desert", "Desert Dune Gold", ThemeCategory.NATURE.displayName, 0xFF1C1309, 0xFF312211, true, 0xFF453019, 0xFFFEF3C7, 0xFFD97706, 0xFFB45309, 8))

        // 11. Islamic (5)
        list.add(KeyboardTheme("islamic_noor_gold", "Noor Royal Gold", ThemeCategory.ISLAMIC.displayName, 0xFF140F05, 0xFF261C0B, true, 0xFF382A11, 0xFFFEF9C3, 0xFFF59E0B, 0xFFD97706, 8))
        list.add(KeyboardTheme("islamic_kaaba_black", "Kaaba Kiswah Black & Gold", ThemeCategory.ISLAMIC.displayName, 0xFF0A0A0A, 0xFF141414, true, 0xFF1F1F1F, 0xFFFEF08A, 0xFFEAB308, 0xFFCA8A04, 6))
        list.add(KeyboardTheme("islamic_medina_green", "Medina Green Dome", ThemeCategory.ISLAMIC.displayName, 0xFF07170E, 0xFF0E291A, true, 0xFF153B26, 0xFFDCFCE7, 0xFF22C55E, 0xFF16A34A, 8))
        list.add(KeyboardTheme("islamic_ottoman_blue", "Ottoman Mosque Blue", ThemeCategory.ISLAMIC.displayName, 0xFF081524, 0xFF0E243D, true, 0xFF153457, 0xFFE0F2FE, 0xFF38BDF8, 0xFF0284C7, 8))
        list.add(KeyboardTheme("islamic_crescent", "Crescent Midnight", ThemeCategory.ISLAMIC.displayName, 0xFF0D0F1A, 0xFF171B2E, true, 0xFF222742, 0xFFF1F5F9, 0xFF93C5FD, 0xFF3B82F6, 10))

        // 12. Luxury (5)
        list.add(KeyboardTheme("luxury_imperial_gold", "Imperial Royal Gold", ThemeCategory.LUXURY.displayName, 0xFF171207, 0xFF2C220E, true, 0xFF3D3014, 0xFFFFFBEB, 0xFFFBBF24, 0xFFD97706, 8))
        list.add(KeyboardTheme("luxury_platinum", "Platinum Diamond", ThemeCategory.LUXURY.displayName, 0xFF141518, 0xFF222429, true, 0xFF30333A, 0xFFFFFFFF, 0xFFCBD5E1, 0xFF94A3B8, 8))
        list.add(KeyboardTheme("luxury_rolex_green", "Royal Geneva Green", ThemeCategory.LUXURY.displayName, 0xFF07140B, 0xFF0F2616, true, 0xFF183821, 0xFFFEF3C7, 0xFFEAB308, 0xFF15803D, 6))
        list.add(KeyboardTheme("luxury_black_velvet", "Black Velvet & Gold", ThemeCategory.LUXURY.displayName, 0xFF0A090E, 0xFF14121B, true, 0xFF1E1B29, 0xFFFEF08A, 0xFFEAB308, 0xFFA855F7, 10))
        list.add(KeyboardTheme("luxury_champagne", "Marble Champagne", ThemeCategory.LUXURY.displayName, 0xFF1A1612, 0xFF2E2721, true, 0xFF3D342D, 0xFFFAF5F0, 0xFFD4B996, 0xFFB8966C, 8))

        // 13. Minimal (5)
        list.add(KeyboardTheme("minimal_nordic", "Nordic Monolith", ThemeCategory.MINIMAL.displayName, 0xFF111111, 0xFF181818, false, 0xFF222222, 0xFFE0E0E0, 0x00000000, 0xFF888888, 4))
        list.add(KeyboardTheme("minimal_slate", "Studio Slate", ThemeCategory.MINIMAL.displayName, 0xFF1E2024, 0xFF26282E, false, 0xFF2E3138, 0xFFECEFF1, 0x22FFFFFF, 0xFF90A4AE, 6))
        list.add(KeyboardTheme("minimal_chalk", "Dark Chalkboard", ThemeCategory.MINIMAL.displayName, 0xFF181C1B, 0xFF212625, false, 0xFF2B3130, 0xFFF0F4F3, 0x22FFFFFF, 0xFFA7F3D0, 4))
        list.add(KeyboardTheme("minimal_matte", "Matte Obsidian", ThemeCategory.MINIMAL.displayName, 0xFF0F0F11, 0xFF161619, false, 0xFF1E1E23, 0xFFF4F4F5, 0x00000000, 0xFF71717A, 8))
        list.add(KeyboardTheme("minimal_clean_paper", "Clean Ink Minimal", ThemeCategory.MINIMAL.displayName, 0xFF0E1116, 0xFF151921, false, 0xFF1C222C, 0xFFF8FAFC, 0x11FFFFFF, 0xFF60A5FA, 6))

        // 14. Glass (5)
        list.add(KeyboardTheme("glass_frosted_dark", "Frosted Glassmorphism Dark", ThemeCategory.GLASS.displayName, 0xFF10121C, 0xFF191D2C, true, 0x77282F45, 0xFFFFFFFF, 0x66FFFFFF, 0xFF38BDF8, 12))
        list.add(KeyboardTheme("glass_liquid_crystal", "Liquid Crystal", ThemeCategory.GLASS.displayName, 0xFF0B171F, 0xFF132633, true, 0x661E394C, 0xFFE0F2FE, 0x8800E5FF, 0xFF00E5FF, 14))
        list.add(KeyboardTheme("glass_acrylic_purple", "Acrylic Amethyst Glass", ThemeCategory.GLASS.displayName, 0xFF150C24, 0xFF22143A, true, 0x7736205C, 0xFFFAF5FF, 0x77C084FC, 0xFFA855F7, 12))
        list.add(KeyboardTheme("glass_smoked", "Smoked Quartz Glass", ThemeCategory.GLASS.displayName, 0xFF141416, 0xFF1F1F22, true, 0x77333338, 0xFFF4F4F5, 0x44FFFFFF, 0xFFA1A1AA, 10))
        list.add(KeyboardTheme("glass_emerald", "Frosted Jade Glass", ThemeCategory.GLASS.displayName, 0xFF081813, 0xFF0F2B22, true, 0x77194436, 0xFFECFDF5, 0x6634D399, 0xFF10B981, 12))

        // 15. Gradient (5)
        list.add(KeyboardTheme("grad_sunset", "Sunset Twilight Gradient", ThemeCategory.GRADIENT.displayName, 0xFF2D0B2E, 0xFF4D1434, true, 0xFF611C43, 0xFFFFF1F2, 0xFFF43F5E, 0xFFFB7185, 8))
        list.add(KeyboardTheme("grad_ocean", "Ocean Gradient Wave", ThemeCategory.GRADIENT.displayName, 0xFF051B2C, 0xFF0C3556, true, 0xFF124B79, 0xFFE0F2FE, 0xFF00E5FF, 0xFF38BDF8, 8))
        list.add(KeyboardTheme("grad_nebula", "Cosmic Nebula", ThemeCategory.GRADIENT.displayName, 0xFF150A2E, 0xFF2F0B4D, true, 0xFF44126E, 0xFFF5F3FF, 0xFFC084FC, 0xFFA855F7, 10))
        list.add(KeyboardTheme("grad_fire", "Volcanic Blaze", ThemeCategory.GRADIENT.displayName, 0xFF2E0C06, 0xFF4D170B, true, 0xFF692110, 0xFFFEF2F2, 0xFFF97316, 0xFFEF4444, 8))
        list.add(KeyboardTheme("grad_aurora_mist", "Aurora Mist Gradient", ThemeCategory.GRADIENT.displayName, 0xFF062121, 0xFF0B3A36, true, 0xFF104E49, 0xFFCCFBF1, 0xFF2DD4BF, 0xFF14B8A6, 8))

        // 16. Dark (5)
        list.add(KeyboardTheme("dark_charcoal", "Charcoal Steel", ThemeCategory.DARK.displayName, 0xFF16181B, 0xFF212429, true, 0xFF2C3037, 0xFFF1F5F9, 0x33FFFFFF, 0xFF64748B, 6))
        list.add(KeyboardTheme("dark_midnight_navy", "Midnight Navy", ThemeCategory.DARK.displayName, 0xFF0B111E, 0xFF121B30, true, 0xFF1B2846, 0xFFE2E8F0, 0x4438BDF8, 0xFF3B82F6, 8))
        list.add(KeyboardTheme("dark_deep_plum", "Deep Plum Night", ThemeCategory.DARK.displayName, 0xFF1A0E1C, 0xFF29172C, true, 0xFF38203D, 0xFFFCE7F3, 0x44F472B6, 0xFFD946EF, 8))
        list.add(KeyboardTheme("dark_espresso", "Espresso Roast", ThemeCategory.DARK.displayName, 0xFF19120E, 0xFF261D17, true, 0xFF332720, 0xFFFEF3C7, 0x33F59E0B, 0xFFD97706, 6))
        list.add(KeyboardTheme("dark_gunmetal", "Gunmetal Forge", ThemeCategory.DARK.displayName, 0xFF171A1C, 0xFF22272A, true, 0xFF2D3438, 0xFFE2E8F0, 0x3394A3B8, 0xFF00E5FF, 6))

        // 17. Light (5)
        list.add(KeyboardTheme("light_ceramic", "Ceramic White", ThemeCategory.LIGHT.displayName, 0xFFF8FAFC, 0xFFF1F5F9, false, 0xFFFFFFFF, 0xFF0F172A, 0x22000000, 0xFF3B82F6, 8))
        list.add(KeyboardTheme("light_soft_sand", "Soft Desert Sand", ThemeCategory.LIGHT.displayName, 0xFFFAF7F2, 0xFFF0EBE1, false, 0xFFFFFFFF, 0xFF1C1917, 0x221C1917, 0xFFD97706, 8))
        list.add(KeyboardTheme("light_mint_breeze", "Mint Breeze Fresh", ThemeCategory.LIGHT.displayName, 0xFFF0FDF4, 0xFFDCFCE7, true, 0xFFFFFFFF, 0xFF064E3B, 0x22064E3B, 0xFF10B981, 10))
        list.add(KeyboardTheme("light_ice_blue", "Glacier Ice Blue", ThemeCategory.LIGHT.displayName, 0xFFF0F9FF, 0xFFE0F2FE, true, 0xFFFFFFFF, 0xFF0C4A6E, 0x220C4A6E, 0xFF0284C7, 8))
        list.add(KeyboardTheme("light_cotton_candy", "Cotton Candy Pastel", ThemeCategory.LIGHT.displayName, 0xFFFFF1F2, 0xFFFCE7F3, true, 0xFFFFFFFF, 0xFF831843, 0x22831843, 0xFFEC4899, 12))

        // 18. Colorful (5)
        list.add(KeyboardTheme("color_retro_pop", "Retro 80s Pop", ThemeCategory.COLORFUL.displayName, 0xFF1F0E2C, 0xFF33144A, true, 0xFF491C6A, 0xFFFEF08A, 0xFFF43F5E, 0xFF00E5FF, 10))
        list.add(KeyboardTheme("color_candy_fiesta", "Candy Fiesta", ThemeCategory.COLORFUL.displayName, 0xFF240D1D, 0xFF3D1631, true, 0xFF541F44, 0xFFFDF4FF, 0xFF06B6D4, 0xFFEC4899, 12))
        list.add(KeyboardTheme("color_tropical", "Tropical Sunset", ThemeCategory.COLORFUL.displayName, 0xFF241408, 0xFF3E210D, true, 0xFF572E13, 0xFFFEF3C7, 0xFF10B981, 0xFFF97316, 8))
        list.add(KeyboardTheme("color_coral_breeze", "Coral Splash", ThemeCategory.COLORFUL.displayName, 0xFF261014, 0xFF401A22, true, 0xFF58242F, 0xFFFFF1F2, 0xFF00E5FF, 0xFFFB7185, 8))
        list.add(KeyboardTheme("color_electric_lime", "Electric Lime Punch", ThemeCategory.COLORFUL.displayName, 0xFF131F0A, 0xFF203511, true, 0xFF2D4B18, 0xFFECFCCB, 0xFFA855F7, 0xFF84CC16, 8))

        // 19. 3D Inspired (5)
        list.add(KeyboardTheme("threed_isometric", "Isometric 3D Dark Tiles", ThemeCategory.THREE_D.displayName, 0xFF0D0F17, 0xFF161B29, true, 0xFF21293E, 0xFFF8FAFC, 0xFF3B82F6, 0xFF60A5FA, 12))
        list.add(KeyboardTheme("threed_carbon_tiles", "Carbon 3D Grid", ThemeCategory.THREE_D.displayName, 0xFF111114, 0xFF1C1D23, true, 0xFF272931, 0xFFE2E8F0, 0xFF475569, 0xFF00E5FF, 8))
        list.add(KeyboardTheme("threed_embossed", "Embossed Matte Black", ThemeCategory.THREE_D.displayName, 0xFF0E0E10, 0xFF17171B, false, 0xFF202026, 0xFFFFFFFF, 0x44FFFFFF, 0xFFA855F7, 10))
        list.add(KeyboardTheme("threed_beveled_neon", "Beveled Cyber Neon", ThemeCategory.THREE_D.displayName, 0xFF0A0F1D, 0xFF121B35, true, 0xFF1B274B, 0xFFE0F2FE, 0xFF00E5FF, 0xFF38BDF8, 8))
        list.add(KeyboardTheme("threed_hexagon", "Hexagonal Matrix 3D", ThemeCategory.THREE_D.displayName, 0xFF0B1410, 0xFF12231C, true, 0xFF1A3228, 0xFFDCFCE7, 0xFF22C55E, 0xFF10B981, 6))

        // 20. Animated Effects (5)
        list.add(KeyboardTheme("anim_rgb_breathing", "RGB Breathing Pulse", ThemeCategory.ANIMATED.displayName, 0xFF090714, 0xFF130F2B, true, 0xFF1D1742, 0xFFFFFFFF, 0xFFA855F7, 0xFF00E5FF, 10, isRgbAnimated = true))
        list.add(KeyboardTheme("anim_matrix_rain", "Matrix Code Rain", ThemeCategory.ANIMATED.displayName, 0xFF040A06, 0xFF08150C, true, 0xFF0E2214, 0xFF86EFAC, 0xFF15803D, 0xFF22C55E, 4, isRgbAnimated = true))
        list.add(KeyboardTheme("anim_starfield", "Starfield Glow Pulse", ThemeCategory.ANIMATED.displayName, 0xFF080613, 0xFF110E26, true, 0xFF1A153A, 0xFFF1F5F9, 0xFF38BDF8, 0xFFA855F7, 12, isRgbAnimated = true))
        list.add(KeyboardTheme("anim_plasma", "Plasma Surge", ThemeCategory.ANIMATED.displayName, 0xFF120517, 0xFF240A2F, true, 0xFF360F46, 0xFFFDF4FF, 0xFFE879F9, 0xFFD946EF, 10, isRgbAnimated = true))
        list.add(KeyboardTheme("anim_cyber_flicker", "Cyberpunk Voltage Surge", ThemeCategory.ANIMATED.displayName, 0xFF140D05, 0xFF28190B, true, 0xFF3C2611, 0xFFFEF3C7, 0xFFF59E0B, 0xFF00E5FF, 6, isRgbAnimated = true))

        // 21. Anime Wallpapers (5)
        list.add(KeyboardTheme("anime_cyber_tokyo", "Cyber Tokyo Anime", ThemeCategory.ANIME.displayName, 0xFF120826, 0xFF240E4A, true, 0xFF35156B, 0xFFFFFFFF, 0xFF00E5FF, 0xFFFF007F, 8))
        list.add(KeyboardTheme("anime_sakura_blossom", "Sakura Anime Garden", ThemeCategory.ANIME.displayName, 0xFF2B0E1E, 0xFF4A1834, true, 0xFF69224A, 0xFFFFF1F2, 0xFFF472B6, 0xFFEC4899, 10))
        list.add(KeyboardTheme("anime_dragon_warrior", "Dragon Spirit Anime", ThemeCategory.ANIME.displayName, 0xFF1F0E08, 0xFF3D1B10, true, 0xFF5C2918, 0xFFFEF3C7, 0xFFF97316, 0xFFEAB308, 6))
        list.add(KeyboardTheme("anime_neon_mecha", "Mecha Neon Pilot", ThemeCategory.ANIME.displayName, 0xFF081426, 0xFF10284D, true, 0xFF183B71, 0xFFE0F2FE, 0xFF38BDF8, 0xFF00E5FF, 8))
        list.add(KeyboardTheme("anime_cloudscape", "Anime Cloudscape", ThemeCategory.ANIME.displayName, 0xFF0A1828, 0xFF143050, true, 0xFF1F4878, 0xFFF0F9FF, 0xFF7DD3FC, 0xFF38BDF8, 10))

        // 22. Aesthetic Wallpapers (5)
        list.add(KeyboardTheme("aes_lavender_haze", "Lavender Haze Aesthetic", ThemeCategory.AESTHETIC.displayName, 0xFF160E29, 0xFF2A1B4E, true, 0xFF3D2771, 0xFFF5F3FF, 0xFFA855F7, 0xFFC084FC, 10))
        list.add(KeyboardTheme("aes_golden_hour", "Golden Hour Glow", ThemeCategory.AESTHETIC.displayName, 0xFF241608, 0xFF452B10, true, 0xFF633E17, 0xFFFFFBEB, 0xFFF59E0B, 0xFFD97706, 8))
        list.add(KeyboardTheme("aes_pastel_dream", "Pastel Dream Aesthetic", ThemeCategory.AESTHETIC.displayName, 0xFF1F1426, 0xFF382445, true, 0xFF523464, 0xFFFDF4FF, 0xFFF472B6, 0xFFA855F7, 12))
        list.add(KeyboardTheme("aes_moody_emerald", "Moody Emerald Aesthetic", ThemeCategory.AESTHETIC.displayName, 0xFF061A14, 0xFF0C3328, true, 0xFF134C3C, 0xFFECFDF5, 0xFF10B981, 0xFF34D399, 8))
        list.add(KeyboardTheme("aes_midnight_stars", "Midnight Starscape", ThemeCategory.AESTHETIC.displayName, 0xFF080914, 0xFF101228, true, 0xFF181B3D, 0xFFF8FAFC, 0xFF6366F1, 0xFF818CF8, 10))

        // Extra themes to reach 115 total across categories:
        list.add(KeyboardTheme("extra_velvet_obsidian", "Obsidian Velvet X", ThemeCategory.PREMIUM_BLACK.displayName, 0xFF08070C, 0xFF100E19, true, 0xFF181526, 0xFFF8FAFC, 0x44C084FC, 0xFFA855F7, 8))
        list.add(KeyboardTheme("extra_quantum_amoled", "Quantum Dark 0%", ThemeCategory.AMOLED_BLACK.displayName, 0xFF000000, 0xFF000000, false, 0xFF0D0D12, 0xFFFFFFFF, 0x44F43F5E, 0xFFF43F5E, 8))
        list.add(KeyboardTheme("extra_sf_glass", "Cupertino Frosted Frost", ThemeCategory.IOS_INSPIRED.displayName, 0xFF18191D, 0xFF25262C, false, 0xFF32343C, 0xFFFFFFFF, 0x22FFFFFF, 0xFF0A84FF, 8))
        list.add(KeyboardTheme("extra_prism_pulse", "Prismatic Wave Neon", ThemeCategory.RGB_KEYBOARD.displayName, 0xFF070B18, 0xFF101934, true, 0xFF18264F, 0xFFFFFFFF, 0xFF38BDF8, 0xFFA855F7, 10, isRgbAnimated = true))
        list.add(KeyboardTheme("extra_synth_purple", "Outrun Synthwave X", ThemeCategory.CYBERPUNK.displayName, 0xFF1A0A2A, 0xFF30104E, true, 0xFF44176E, 0xFFFDF4FF, 0xFF00E5FF, 0xFFF43F5E, 8))

        // 23. Geometric (8)
        list.add(KeyboardTheme("geo_hex_matrix", "Hexagonal Matrix Cyber", ThemeCategory.GEOMETRIC.displayName, 0xFF0D1815, 0xFF182D28, true, 0xFF223E37, 0xFFDCFCE7, 0xFF22C55E, 0xFF10B981, 6))
        list.add(KeyboardTheme("geo_iso_cubes", "Isometric 3D Cubes", ThemeCategory.GEOMETRIC.displayName, 0xFF0E101A, 0xFF191D2F, true, 0xFF242A42, 0xFFF8FAFC, 0xFF38BDF8, 0xFF6366F1, 8))
        list.add(KeyboardTheme("geo_diamond_mesh", "Diamond Wireframe", ThemeCategory.GEOMETRIC.displayName, 0xFF14111E, 0xFF241F35, true, 0xFF332D4B, 0xFFFAF5FF, 0xFFA855F7, 0xFFC084FC, 8))
        list.add(KeyboardTheme("geo_chevron_noir", "Chevron Noir Pattern", ThemeCategory.GEOMETRIC.displayName, 0xFF111114, 0xFF1C1C22, true, 0xFF282830, 0xFFE2E8F0, 0xFF64748B, 0xFF94A3B8, 6))
        list.add(KeyboardTheme("geo_bauhaus_pop", "Bauhaus Minimal Grid", ThemeCategory.GEOMETRIC.displayName, 0xFF1A150D, 0xFF2F2618, true, 0xFF433722, 0xFFFEF3C7, 0xFFF59E0B, 0xFFD97706, 4))
        list.add(KeyboardTheme("geo_sacred_circle", "Sacred Geometry Gold", ThemeCategory.GEOMETRIC.displayName, 0xFF161208, 0xFF2B2310, true, 0xFF3D3217, 0xFFFFFBEB, 0xFFFBBF24, 0xFFCA8A04, 10))
        list.add(KeyboardTheme("geo_triangle_pulse", "Prismatic Triangles", ThemeCategory.GEOMETRIC.displayName, 0xFF180A22, 0xFF2E1340, true, 0xFF421C5C, 0xFFFDF4FF, 0xFFF43F5E, 0xFF00E5FF, 8))
        list.add(KeyboardTheme("geo_honeycomb_amethyst", "Amethyst Honeycomb", ThemeCategory.GEOMETRIC.displayName, 0xFF150A26, 0xFF281347, true, 0xFF3A1C66, 0xFFF5F3FF, 0xFFC084FC, 0xFFA855F7, 10))

        // 24. Soft Aesthetic (8)
        list.add(KeyboardTheme("soft_peach_bellini", "Peach Bellini Whisper", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF261618, 0xFF42272A, true, 0xFF583539, 0xFFFFF1F2, 0xFFFB7185, 0xFFF43F5E, 12))
        list.add(KeyboardTheme("soft_sage_mist", "Sage Green Serenity", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF121B16, 0xFF213028, true, 0xFF2E4237, 0xFFECFDF5, 0xFF6EE7B7, 0xFF10B981, 10))
        list.add(KeyboardTheme("soft_dusty_rose", "Dusty Rose Satin", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF24151C, 0xFF3F2531, true, 0xFF553243, 0xFFFDF2F8, 0xFFF472B6, 0xFFDB2777, 12))
        list.add(KeyboardTheme("soft_vanilla_latte", "Vanilla Oat Latte", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF211A14, 0xFF382D23, true, 0xFF4D3E31, 0xFFFAF5F0, 0xFFD4B996, 0xFFB8966C, 10))
        list.add(KeyboardTheme("soft_cloud_nine", "Cloud Nine Dream", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF131726, 0xFF232A45, true, 0xFF323B60, 0xFFF0F9FF, 0xFF7DD3FC, 0xFF38BDF8, 14))
        list.add(KeyboardTheme("soft_lilac_breeze", "Lilac Breeze Glow", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF1B1428, 0xFF2F2345, true, 0xFF433263, 0xFFFAF5FF, 0xFFD8B4FE, 0xFFA855F7, 12))
        list.add(KeyboardTheme("soft_matcha_tea", "Matcha Milk Tea", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF171E14, 0xFF283423, true, 0xFF384931, 0xFFF7FEE7, 0xFFA3E635, 0xFF65A30D, 10))
        list.add(KeyboardTheme("soft_starlight_ivory", "Starlight Ivory Soft", ThemeCategory.SOFT_AESTHETIC.displayName, 0xFF1C1A18, 0xFF2E2B27, true, 0xFF403C37, 0xFFFFFFF0, 0xFFE2E8F0, 0xFFFBBF24, 10))

        // 25. Cyber-inspired (8)
        list.add(KeyboardTheme("cyber_netrunner", "Netrunner Terminal", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF040A07, 0xFF091710, true, 0xFF0F261B, 0xFF86EFAC, 0xFF22C55E, 0xFF10B981, 4))
        list.add(KeyboardTheme("cyber_neon_samurai", "Neon Samurai 2088", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF180512, 0xFF300B24, true, 0xFF461135, 0xFFFFF1F2, 0xFFFF007F, 0xFF00E5FF, 6))
        list.add(KeyboardTheme("cyber_overdrive_yellow", "Cyber Yellow Overdrive", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF1A1603, 0xFF332B06, true, 0xFF4A3F09, 0xFFFEF9C3, 0xFFFACC15, 0xFFCA8A04, 6))
        list.add(KeyboardTheme("cyber_neuro_link", "Neurolink Blue", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF050E1A, 0xFF0A1C33, true, 0xFF102A4D, 0xFFE0F2FE, 0xFF38BDF8, 0xFF0284C7, 6))
        list.add(KeyboardTheme("cyber_glitch_core", "Core Matrix Glitch", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF090614, 0xFF130E29, true, 0xFF1D153E, 0xFFF5F3FF, 0xFFA855F7, 0xFFEC4899, 4))
        list.add(KeyboardTheme("cyber_data_heist", "Data Heist HUD", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF071114, 0xFF0E2228, true, 0xFF15333C, 0xFFCCFBF1, 0xFF14B8A6, 0xFF00E5FF, 6))
        list.add(KeyboardTheme("cyber_circuit_board", "Silicon Circuit Board", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF05140A, 0xFF0A2814, true, 0xFF103C1E, 0xFFDCFCE7, 0xFF16A34A, 0xFF4ADE80, 4))
        list.add(KeyboardTheme("cyber_tokyo_underground", "Tokyo Underground Neon", ThemeCategory.CYBER_INSPIRED.displayName, 0xFF14081E, 0xFF28103C, true, 0xFF3A1856, 0xFFFDF4FF, 0xFFD946EF, 0xFF06B6D4, 8))

        // 26. Elegant Patterns (8)
        list.add(KeyboardTheme("pattern_damask_noir", "Royal Damask Noir", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF0E0C14, 0xFF1A1724, true, 0xFF262234, 0xFFFEF3C7, 0xFFD97706, 0xFFF59E0B, 8))
        list.add(KeyboardTheme("pattern_baroque_gold", "Baroque Gold Filigree", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF171206, 0xFF2B220C, true, 0xFF3D3011, 0xFFFFFBEB, 0xFFFBBF24, 0xFFEAB308, 10))
        list.add(KeyboardTheme("pattern_art_deco", "Art Deco Emerald Lattice", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF071710, 0xFF0E2C1F, true, 0xFF15402D, 0xFFECFDF5, 0xFF34D399, 0xFF10B981, 8))
        list.add(KeyboardTheme("pattern_silk_marquise", "Silk Marquise Velvet", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF1C0A1E, 0xFF341338, true, 0xFF4A1C50, 0xFFFAF5FF, 0xFFC084FC, 0xFFA855F7, 10))
        list.add(KeyboardTheme("pattern_marble_veins", "Carrara Marble Veins", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF141618, 0xFF202326, true, 0xFF2D3035, 0xFFFFFFFF, 0x44FFFFFF, 0xFF94A3B8, 8))
        list.add(KeyboardTheme("pattern_celtic_knot", "Celtic Knot Silver", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF111417, 0xFF1B2025, true, 0xFF262C33, 0xFFF1F5F9, 0xFF64748B, 0xFF38BDF8, 8))
        list.add(KeyboardTheme("pattern_paisley_plum", "Paisley Royal Plum", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF1A0A17, 0xFF31142C, true, 0xFF461D3F, 0xFFFCE7F3, 0xFFF472B6, 0xFFEC4899, 10))
        list.add(KeyboardTheme("pattern_persian_carpet", "Persian Sapphire Rug", ThemeCategory.ELEGANT_PATTERNS.displayName, 0xFF081220, 0xFF10223D, true, 0xFF183259, 0xFFE0F2FE, 0xFF38BDF8, 0xFFF59E0B, 8))

        // 27. Extended Curated Presets across all core categories (80+ presets to guarantee 220+ total)
        val extendedCategories = listOf(
            ThemeCategory.GLASS, ThemeCategory.NEON, ThemeCategory.AMOLED_BLACK,
            ThemeCategory.LUXURY, ThemeCategory.NATURE, ThemeCategory.GRADIENT,
            ThemeCategory.DARK, ThemeCategory.LIGHT, ThemeCategory.COLORFUL,
            ThemeCategory.ABSTRACT, ThemeCategory.ISLAMIC, ThemeCategory.MINIMAL
        )

        for ((catIdx, cat) in extendedCategories.withIndex()) {
            for (i in 1..7) {
                val themeId = "curated_${cat.name.lowercase()}_$i"
                val name = "${cat.displayName} Master Edition #$i"
                val baseHue = (catIdx * 30 + i * 15) % 360
                val primaryColor = when (cat) {
                    ThemeCategory.AMOLED_BLACK -> 0xFF000000L
                    ThemeCategory.GLASS -> 0x55101222L + (i * 0x020204L)
                    ThemeCategory.LIGHT -> 0xFFF8FAFC - (i * 0x010203L)
                    else -> 0xFF0A0C16L + ((catIdx * 0x020104L) and 0x00FFFFFFL)
                }
                val secondaryColor = primaryColor + 0x00121624L
                val accentColor = when (cat) {
                    ThemeCategory.GLASS, ThemeCategory.CYBER_INSPIRED -> 0xFF00E5FFL
                    ThemeCategory.NEON, ThemeCategory.SOFT_AESTHETIC -> 0xFFA855F7L
                    ThemeCategory.LUXURY, ThemeCategory.ISLAMIC -> 0xFFF59E0BL
                    ThemeCategory.NATURE -> 0xFF10B981L
                    ThemeCategory.LIGHT -> 0xFF3B82F6L
                    ThemeCategory.COLORFUL -> 0xFFF43F5EL
                    else -> 0xFF38BDF8L
                }
                list.add(
                    KeyboardTheme(
                        id = themeId,
                        name = name,
                        category = cat.displayName,
                        bgPrimaryColor = primaryColor,
                        bgSecondaryColor = secondaryColor,
                        isGradient = true,
                        keyBgColor = if (cat == ThemeCategory.GLASS) 0x33FFFFFF else 0xCC1E1B32,
                        keyTextColor = if (cat == ThemeCategory.LIGHT) 0xFF0F172A else 0xFFFFFFFF,
                        keyBorderColor = if (cat == ThemeCategory.GLASS) 0x55FFFFFF else (accentColor and 0x55FFFFFFL) or 0x33000000L,
                        accentColor = accentColor,
                        keyCornerRadiusDp = if (cat == ThemeCategory.MINIMAL) 6 else 10
                    )
                )
            }
        }

        return list
    }
}
