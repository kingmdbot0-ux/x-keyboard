package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences

class KeyboardPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("x_keyboard_prefs", Context.MODE_PRIVATE)

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    var isWizardCompleted: Boolean
        get() = prefs.getBoolean("wizard_done", false)
        set(value) = prefs.edit().putBoolean("wizard_done", value).apply()

    var activeThemeId: String
        get() = prefs.getString("active_theme_id", "vip_gold_glass") ?: "vip_gold_glass" // VIP: fresh installs start on VIP Gold Glass; saved user choice is untouched
        set(value) = prefs.edit().putString("active_theme_id", value).apply()

    var activeFontStyleId: String
        get() = prefs.getString("active_font_style_id", "normal") ?: "normal"
        set(value) = prefs.edit().putString("active_font_style_id", value).apply()

    var isVibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var vibrationStrength: Int
        get() = prefs.getInt("vibration_strength", 30)
        set(value) = prefs.edit().putInt("vibration_strength", value).apply()

    var isSoundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", false)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var keyboardHeightDp: Int
        get() = prefs.getInt("keyboard_height_dp", 260)
        set(value) = prefs.edit().putInt("keyboard_height_dp", value).apply()

    var areKeyBordersEnabled: Boolean
        get() = prefs.getBoolean("all_key_borders_enabled", true)
        set(value) = prefs.edit().putBoolean("all_key_borders_enabled", value).apply()

    var isNumberRowEnabled: Boolean
        get() = prefs.getBoolean("number_row_enabled", true)
        set(value) = prefs.edit().putBoolean("number_row_enabled", value).apply()

    var isAutoCapitalizationEnabled: Boolean
        get() = prefs.getBoolean("auto_cap_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_cap_enabled", value).apply()

    var isDoubleSpacePeriodEnabled: Boolean
        get() = prefs.getBoolean("double_space_period", true)
        set(value) = prefs.edit().putBoolean("double_space_period", value).apply()

    var isSpacebarCursorEnabled: Boolean
        get() = prefs.getBoolean("spacebar_cursor", true)
        set(value) = prefs.edit().putBoolean("spacebar_cursor", value).apply()

    var isRomanUrduSuggestionsEnabled: Boolean
        get() = prefs.getBoolean("roman_urdu_suggestions", true)
        set(value) = prefs.edit().putBoolean("roman_urdu_suggestions", value).apply()

    var activeLanguage: String
        get() = prefs.getString("active_language", "en") ?: "en"
        set(value) = prefs.edit().putString("active_language", value).apply()

    var isFloatingKeyboard: Boolean
        get() = prefs.getBoolean("is_floating_keyboard", false)
        set(value) = prefs.edit().putBoolean("is_floating_keyboard", value).apply()

    // --- AUTOMATIC SYSTEM THEME DETECTION (PART 2) ---
    fun isSystemDark(context: Context): Boolean {
        return (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    // --- CUSTOM PHOTO & VIDEO WALLPAPER (PART 4) ---
    var customWallpaperUri: String?
        get() = prefs.getString("custom_wallpaper_uri", null)
        set(value) = prefs.edit().putString("custom_wallpaper_uri", value).apply()

    var isCustomWallpaperVideo: Boolean
        get() = prefs.getBoolean("custom_wallpaper_is_video", false)
        set(value) = prefs.edit().putBoolean("custom_wallpaper_is_video", value).apply()

    var customWallpaperBlur: Float
        get() = prefs.getFloat("custom_wallpaper_blur", 0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_blur", value).apply()

    var customWallpaperOpacity: Float
        get() = prefs.getFloat("custom_wallpaper_opacity", 1.0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_opacity", value).apply()

    var customWallpaperBrightness: Float
        get() = prefs.getFloat("custom_wallpaper_brightness", 1.0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_brightness", value).apply()

    var customWallpaperScale: Float
        get() = prefs.getFloat("custom_wallpaper_scale", 1.0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_scale", value).apply()

    var customWallpaperOffsetX: Float
        get() = prefs.getFloat("custom_wallpaper_offset_x", 0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_offset_x", value).apply()

    var customWallpaperOffsetY: Float
        get() = prefs.getFloat("custom_wallpaper_offset_y", 0f)
        set(value) = prefs.edit().putFloat("custom_wallpaper_offset_y", value).apply()

    fun clearCustomWallpaper() {
        prefs.edit()
            .remove("custom_wallpaper_uri")
            .remove("custom_wallpaper_is_video")
            .remove("custom_wallpaper_blur")
            .remove("custom_wallpaper_opacity")
            .remove("custom_wallpaper_brightness")
            .remove("custom_wallpaper_scale")
            .remove("custom_wallpaper_offset_x")
            .remove("custom_wallpaper_offset_y")
            .apply()
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    // --- TRUE TRANSPARENT KEYBOARD MODE ---
    var isTransparentModeEnabled: Boolean
        get() = prefs.getBoolean("transparent_mode_enabled", true)
        set(value) = prefs.edit().putBoolean("transparent_mode_enabled", value).apply()

    var keyboardBackgroundTransparency: Float
        get() = prefs.getFloat("bg_transparency", 0.70f)
        set(value) = prefs.edit().putFloat("bg_transparency", value).apply()

    var keyTransparency: Float
        get() = prefs.getFloat("key_transparency", 0.35f)
        set(value) = prefs.edit().putFloat("key_transparency", value).apply()

    var keyLabelOpacity: Float
        get() = prefs.getFloat("key_label_opacity", 1.0f)
        set(value) = prefs.edit().putFloat("key_label_opacity", value).apply()

    var isGlassEffectKeys: Boolean
        get() = prefs.getBoolean("glass_effect_keys", true)
        set(value) = prefs.edit().putBoolean("glass_effect_keys", value).apply()

    // --- ONLINE / OFFLINE MODE ---
    var isOnlineMode: Boolean
        get() = prefs.getBoolean("online_mode", false)
        set(value) = prefs.edit().putBoolean("online_mode", value).apply()

    // --- STRICT USER-SUPPLIED API KEY POLICY (EMPTY BY DEFAULT) ---
    var aiProvider: String
        get() = prefs.getString("ai_provider", "Gemini") ?: "Gemini"
        set(value) = prefs.edit().putString("ai_provider", value).apply()

    var userApiKey: String
        get() = prefs.getString("user_supplied_api_key", "") ?: ""
        set(value) = prefs.edit().putString("user_supplied_api_key", value).apply()

    // --- ANIMATED WALLPAPERS ---
    var animatedWallpaperId: String
        get() = prefs.getString("animated_wallpaper_id", "none") ?: "none"
        set(value) = prefs.edit().putString("animated_wallpaper_id", value).apply()

    var isAnimationEnabled: Boolean
        get() = prefs.getBoolean("animation_enabled", true)
        set(value) = prefs.edit().putBoolean("animation_enabled", value).apply()

    var animationSpeed: String
        get() = prefs.getString("animation_speed", "normal") ?: "normal"
        set(value) = prefs.edit().putString("animation_speed", value).apply()

    var animationIntensity: Float
        get() = prefs.getFloat("animation_intensity", 1.0f)
        set(value) = prefs.edit().putFloat("animation_intensity", value).apply()

    var glowIntensity: Float
        get() = prefs.getFloat("glow_intensity", 1.0f)
        set(value) = prefs.edit().putFloat("glow_intensity", value).apply()

    // --- KEY STYLES & COLOR PALETTE ---
    var keyStyleId: String
        get() = prefs.getString("key_style_id", "glass") ?: "glass"
        set(value) = prefs.edit().putString("key_style_id", value).apply()

    // --- TYPING SOUNDS (10+ SOUNDS) & SPEAK CHARACTERS ---
    var keySoundType: String
        get() = prefs.getString("key_sound_type", "tak_tak") ?: "tak_tak"
        set(value) = prefs.edit().putString("key_sound_type", value).apply()

    var keySoundVolume: Float
        get() = prefs.getFloat("key_sound_volume", 0.7f)
        set(value) = prefs.edit().putFloat("key_sound_volume", value).apply()

    var isSpeakCharactersEnabled: Boolean
        get() = prefs.getBoolean("speak_characters_enabled", false)
        set(value) = prefs.edit().putBoolean("speak_characters_enabled", value).apply()

    var speakVoiceSpeed: Float
        get() = prefs.getFloat("speak_voice_speed", 1.0f)
        set(value) = prefs.edit().putFloat("speak_voice_speed", value).apply()

    var speakVolume: Float
        get() = prefs.getFloat("speak_volume", 1.0f)
        set(value) = prefs.edit().putFloat("speak_volume", value).apply()

    // --- PROFILES & APP-SPECIFIC THEMES ---
    var activeProfileId: String
        get() = prefs.getString("active_profile_id", "default") ?: "default"
        set(value) = prefs.edit().putString("active_profile_id", value).apply()

    var appThemesJson: String
        get() = prefs.getString("app_themes_json", "{}") ?: "{}"
        set(value) = prefs.edit().putString("app_themes_json", value).apply()

    // --- ACCESSIBILITY, INCOGNITO, STATS & BATTERY ---
    var isAccessibilityMode: Boolean
        get() = prefs.getBoolean("accessibility_mode", false)
        set(value) = prefs.edit().putBoolean("accessibility_mode", value).apply()

    var isIncognitoMode: Boolean
        get() = prefs.getBoolean("incognito_mode", false)
        set(value) = prefs.edit().putBoolean("incognito_mode", value).apply()

    var darkThemeMode: String
        get() = prefs.getString("dark_theme_mode", "follow_system") ?: "follow_system"
        set(value) = prefs.edit().putString("dark_theme_mode", value).apply()

    var performanceMode: String
        get() = prefs.getString("performance_mode", "balanced") ?: "balanced"
        set(value) = prefs.edit().putString("performance_mode", value).apply()

    var keystrokeCount: Long
        get() = prefs.getLong("keystroke_count", 0L)
        set(value) = prefs.edit().putLong("keystroke_count", value).apply()

    var wordsTypedCount: Long
        get() = prefs.getLong("words_typed_count", 0L)
        set(value) = prefs.edit().putLong("words_typed_count", value).apply()

    var textShortcutsJson: String
        get() = prefs.getString("text_shortcuts_json", "{\"gm\":\"Good morning! Have a wonderful day ❤️\",\"ty\":\"Thank you so much! ✨\",\"brb\":\"Be right back!\"}") ?: "{}"
        set(value) = prefs.edit().putString("text_shortcuts_json", value).apply()

    var favoriteTextsJson: String
        get() = prefs.getString("favorite_texts_json", "[\"Type Without Limits\",\"X-KEYBOARD ❤️\",\"Mr X Official\"]") ?: "[]"
        set(value) = prefs.edit().putString("favorite_texts_json", value).apply()

    var isToolbarEnabled: Boolean
        get() = prefs.getBoolean("toolbar_enabled", true)
        set(value) = prefs.edit().putBoolean("toolbar_enabled", value).apply()

    // --- EMOJI BUTTON POSITION (beside_spacebar vs toolbar) ---
    var emojiButtonPosition: String
        get() = prefs.getString("emoji_button_position", "beside_spacebar") ?: "beside_spacebar"
        set(value) = prefs.edit().putString("emoji_button_position", value).apply()

    // --- PERSONAL DICTIONARY WORDS ---
    var personalDictionaryWords: Set<String>
        get() = prefs.getStringSet("personal_dict_words", setOf("X-KEYBOARD", "Mr X", "Aliyan")) ?: emptySet()
        set(value) = prefs.edit().putStringSet("personal_dict_words", value).apply()

    // --- SWIPE TYPING & GESTURES ---
    var isSwipeTypingEnabled: Boolean
        get() = prefs.getBoolean("swipe_typing_enabled", true)
        set(value) = prefs.edit().putBoolean("swipe_typing_enabled", value).apply()

    var isSwipeTrailEnabled: Boolean
        get() = prefs.getBoolean("swipe_trail_enabled", true)
        set(value) = prefs.edit().putBoolean("swipe_trail_enabled", value).apply()

    var swipeTrailColor: Long
        get() = prefs.getLong("swipe_trail_color", 0xFFA855F7L)
        set(value) = prefs.edit().putLong("swipe_trail_color", value).apply()

    var isSpacebarSwipeCursorEnabled: Boolean
        get() = prefs.getBoolean("spacebar_swipe_cursor", true)
        set(value) = prefs.edit().putBoolean("spacebar_swipe_cursor", value).apply()

    var isSectionSwipeEnabled: Boolean
        get() = prefs.getBoolean("section_swipe_enabled", true)
        set(value) = prefs.edit().putBoolean("section_swipe_enabled", value).apply()

    var isSwipeDeleteEnabled: Boolean
        get() = prefs.getBoolean("swipe_delete_enabled", true)
        set(value) = prefs.edit().putBoolean("swipe_delete_enabled", value).apply()

    // --- AUTOMATIC TEXT CONTRAST & CUSTOM COLORS ---
    var isAutoTextColorEnabled: Boolean
        get() = prefs.getBoolean("auto_text_color_enabled", true)
        set(value) = prefs.edit().putBoolean("auto_text_color_enabled", value).apply()

    var customKeyTextColor: Long
        get() = prefs.getLong("custom_key_text_color", 0xFFFFFFFFL)
        set(value) = prefs.edit().putLong("custom_key_text_color", value).apply()

    var customToolbarIconColor: Long
        get() = prefs.getLong("custom_toolbar_icon_color", 0xFFFFFFFFL)
        set(value) = prefs.edit().putLong("custom_toolbar_icon_color", value).apply()

    var customSymbolColor: Long
        get() = prefs.getLong("custom_symbol_color", 0xFFFFFFFFL)
        set(value) = prefs.edit().putLong("custom_symbol_color", value).apply()

    fun resetKeyColors() {
        prefs.edit()
            .putBoolean("auto_text_color_enabled", true)
            .putLong("custom_key_text_color", 0xFFFFFFFFL)
            .putLong("custom_toolbar_icon_color", 0xFFFFFFFFL)
            .putLong("custom_symbol_color", 0xFFFFFFFFL)
            .apply()
    }

    // --- CUSTOM KEY OVERRIDES & STYLES ---
    var customKeyOverridesJson: String
        get() = prefs.getString("custom_key_overrides_json", "{}") ?: "{}"
        set(value) = prefs.edit().putString("custom_key_overrides_json", value).apply()

    var customKeyRowOrdersJson: String
        get() = prefs.getString("custom_key_row_orders_json", "{}") ?: "{}"
        set(value) = prefs.edit().putString("custom_key_row_orders_json", value).apply()

    fun resetCustomKeys() {
        prefs.edit()
            .putString("custom_key_overrides_json", "{}")
            .putString("custom_key_row_orders_json", "{}")
            .apply()
    }

    var favoriteStylesJson: String
        get() = prefs.getString("favorite_styles_json", "[\"normal\",\"bold_sans\",\"small_mr_x\"]") ?: "[\"normal\",\"bold_sans\",\"small_mr_x\"]"
        set(value) = prefs.edit().putString("favorite_styles_json", value).apply()

    var recentlyUsedStylesJson: String
        get() = prefs.getString("recently_used_styles_json", "[\"normal\",\"bold_sans\"]") ?: "[\"normal\",\"bold_sans\"]"
        set(value) = prefs.edit().putString("recently_used_styles_json", value).apply()

    fun addRecentlyUsedStyle(styleId: String) {
        val current = try {
            val arr = org.json.JSONArray(recentlyUsedStylesJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) list.add(arr.getString(i))
            list
        } catch (_: Exception) {
            mutableListOf()
        }
        current.remove(styleId)
        current.add(0, styleId)
        val arr = org.json.JSONArray()
        current.take(15).forEach { arr.put(it) }
        recentlyUsedStylesJson = arr.toString()
    }

    fun isStyleFavorite(styleId: String): Boolean {
        return try {
            val arr = org.json.JSONArray(favoriteStylesJson)
            for (i in 0 until arr.length()) {
                if (arr.getString(i) == styleId) return true
            }
            false
        } catch (_: Exception) {
            false
        }
    }

    fun toggleStyleFavorite(styleId: String) {
        val current = try {
            val arr = org.json.JSONArray(favoriteStylesJson)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) list.add(arr.getString(i))
            list
        } catch (_: Exception) {
            mutableListOf()
        }
        if (current.contains(styleId)) {
            current.remove(styleId)
        } else {
            current.add(styleId)
        }
        val arr = org.json.JSONArray()
        current.forEach { arr.put(it) }
        favoriteStylesJson = arr.toString()
    }

    // --- CUSTOM LOGO ---
    var customLogoUri: String?
        get() = prefs.getString("custom_logo_uri", null)
        set(value) = prefs.edit().putString("custom_logo_uri", value).apply()

    // --- FONT STYLES BAR SETTINGS (PART 7) ---
    var isFontStyleBarEnabled: Boolean
        get() = prefs.getBoolean("font_style_bar_enabled", true)
        set(value) = prefs.edit().putBoolean("font_style_bar_enabled", value).apply()

    var fontBarHeightDp: Int
        get() = prefs.getInt("font_bar_height_dp", 44)
        set(value) = prefs.edit().putInt("font_bar_height_dp", value).apply()

    var fontBarTransparency: Float
        get() = prefs.getFloat("font_bar_transparency", 0.85f)
        set(value) = prefs.edit().putFloat("font_bar_transparency", value).apply()

    var isFontBarHighlightEnabled: Boolean
        get() = prefs.getBoolean("font_bar_highlight_enabled", true)
        set(value) = prefs.edit().putBoolean("font_bar_highlight_enabled", value).apply()

    var hiddenFontStylesJson: String
        get() = prefs.getString("hidden_font_styles_json", "[]") ?: "[]"
        set(value) = prefs.edit().putString("hidden_font_styles_json", value).apply()

    fun getHiddenFontStyleIds(): Set<String> {
        return try {
            val arr = org.json.JSONArray(hiddenFontStylesJson)
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) set.add(arr.getString(i))
            set
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun showAllFontStyles() {
        hiddenFontStylesJson = "[]"
    }

    fun hideAllFontStyles(allIds: List<String>) {
        val arr = org.json.JSONArray()
        allIds.forEach { arr.put(it) }
        hiddenFontStylesJson = arr.toString()
    }

    fun restoreDefaultFontVisibility() {
        hiddenFontStylesJson = "[]"
    }

    fun setFontStyleHidden(styleId: String, hidden: Boolean) {
        val current = getHiddenFontStyleIds().toMutableSet()
        if (hidden) {
            current.add(styleId)
        } else {
            current.remove(styleId)
        }
        val arr = org.json.JSONArray()
        current.forEach { arr.put(it) }
        hiddenFontStylesJson = arr.toString()
    }

    fun restoreDefaultFontStyleBarSettings() {
        isFontStyleBarEnabled = true
        fontBarHeightDp = 44
        fontBarTransparency = 0.85f
        isFontBarHighlightEnabled = true
    }

    // --- CYBER VISUAL EFFECTS (OFF BY DEFAULT) ---
    var isWaterRippleEnabled: Boolean
        get() = prefs.getBoolean("water_ripple_enabled", false)
        set(value) = prefs.edit().putBoolean("water_ripple_enabled", value).apply()

    var isGalaxyParticlesEnabled: Boolean
        get() = prefs.getBoolean("galaxy_particles_enabled", false)
        set(value) = prefs.edit().putBoolean("galaxy_particles_enabled", value).apply()

    var isReactiveNeonEnabled: Boolean
        get() = prefs.getBoolean("reactive_neon_enabled", false)
        set(value) = prefs.edit().putBoolean("reactive_neon_enabled", value).apply()

    var is3DBubbleEnabled: Boolean
        get() = prefs.getBoolean("three_d_bubble_enabled", false)
        set(value) = prefs.edit().putBoolean("three_d_bubble_enabled", value).apply()

    var isHolographicEnabled: Boolean
        get() = prefs.getBoolean("holographic_enabled", false)
        set(value) = prefs.edit().putBoolean("holographic_enabled", value).apply()

    var isMusicReactiveEnabled: Boolean
        get() = prefs.getBoolean("music_reactive_enabled", false)
        set(value) = prefs.edit().putBoolean("music_reactive_enabled", value).apply()

    var isSplitKeyboardEnabled: Boolean
        get() = prefs.getBoolean("split_keyboard_enabled", false)
        set(value) = prefs.edit().putBoolean("split_keyboard_enabled", value).apply()

    var isLivingKeyboardEnabled: Boolean
        get() = prefs.getBoolean("living_keyboard_enabled", false)
        set(value) = prefs.edit().putBoolean("living_keyboard_enabled", value).apply()

    var isInvisibleKeyboardEnabled: Boolean
        get() = prefs.getBoolean("invisible_keyboard_enabled", false)
        set(value) = prefs.edit().putBoolean("invisible_keyboard_enabled", value).apply()

    var isEmotionKeyboardEnabled: Boolean
        get() = prefs.getBoolean("emotion_keyboard_enabled", false)
        set(value) = prefs.edit().putBoolean("emotion_keyboard_enabled", value).apply()

    var activeMood: String
        get() = prefs.getString("active_mood", "cyber") ?: "cyber"
        set(value) = prefs.edit().putString("active_mood", value).apply()

    companion object {
        val DEFAULT_TOOLBAR_TOOLS = listOf(
            "fonts", "language", "emoji", "symbols", "characters", "custom_lib", "unicode", "clipboard", "themes", "transparent", "unicode_explorer", "control_center", "macro_studio", "scenes", "settings", "floating"
        )
        val REMOVED_TOOLS = setOf("voice", "ai", "translate", "text_vault", "one_handed", "dp_editing")
    }

    var toolbarTools: List<String>
        get() {
            val raw = prefs.getString("custom_toolbar_tools", null) ?: return DEFAULT_TOOLBAR_TOOLS
            if (raw == "__EMPTY__") return emptyList()
            val list = raw.split(",").filter { it.isNotBlank() && it !in REMOVED_TOOLS }
            return if (list.isEmpty()) DEFAULT_TOOLBAR_TOOLS else list
        }
        set(value) {
            val toSave = if (value.isEmpty()) "__EMPTY__" else value.joinToString(",")
            prefs.edit().putString("custom_toolbar_tools", toSave).apply()
        }

    fun resetToolbarTools() {
        toolbarTools = DEFAULT_TOOLBAR_TOOLS
    }
}
