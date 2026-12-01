package com.example.data.model

data class KeyboardTheme(
    val id: String,
    val name: String,
    val category: String,
    val bgPrimaryColor: Long,
    val bgSecondaryColor: Long = bgPrimaryColor,
    val isGradient: Boolean = false,
    val keyBgColor: Long = 0xFF1E1C2B,
    val keyTextColor: Long = 0xFFFFFFFF,
    val keyBorderColor: Long = 0x33FFFFFF,
    val accentColor: Long = 0xFFA855F7,
    val keyCornerRadiusDp: Int = 8,
    val isRgbAnimated: Boolean = false,
    val photoUri: String? = null,
    val isVideo: Boolean = false,
    val backgroundBlur: Float = 0f,
    val backgroundBrightness: Float = 1.0f,
    val backgroundOpacity: Float = 1.0f,
    val isCustom: Boolean = false,
    val animatedEffect: String = "none",
    val keyStyle: String = "glass",
    val keyBorderWidthDp: Float = 1.0f,
    val keyShadow: Boolean = true,
    val isTransparent: Boolean = false,
    val isOnlineWallpaper: Boolean = false,
    val isDownloaded: Boolean = true
)

data class KeyStyleModel(
    val id: String,
    val name: String,
    val shape: String, // "rounded", "square", "capsule", "glass", "3d"
    val cornerRadiusDp: Int,
    val bgColor: Long,
    val borderColor: Long,
    val borderWidthDp: Float,
    val textColor: Long,
    val glowColor: Long,
    val hasShadow: Boolean,
    val opacity: Float,
    val pressedBgColor: Long
)

data class AnimatedWallpaperModel(
    val id: String,
    val name: String,
    val category: String,
    val effectType: String, // "particles", "stars", "galaxy", "rain", "flames", "gradients", "hearts", "neon_lines"
    val primaryColor: Long,
    val secondaryColor: Long,
    val speed: Float = 1.0f,
    val intensity: Float = 1.0f,
    val glow: Float = 1.0f
)

enum class ThemeCategory(val displayName: String, val iconName: String) {
    ANIME("Anime", "Animation"),
    AESTHETIC("Aesthetic", "AutoAwesome"),
    VIP("VIP", "Diamond"),
    ROMANTIC("Romantic", "Favorite"),
    LOVE("Love", "FavoriteBorder"),
    HEARTS("Hearts", "Favorite"),
    DARK("Dark", "DarkMode"),
    NEON("Neon", "Flash"),
    HACKER("Hacker", "Terminal"),
    GAMING("Gaming", "Gamepad"),
    NATURE("Nature", "Forest"),
    MOUNTAINS("Mountains", "Landscape"),
    SKY("Sky", "Cloud"),
    ISLAMIC("Islamic", "Mosque"),
    ABSTRACT("Abstract", "Palette"),
    THREE_D("3D", "Layers"),
    FUTURISTIC("Futuristic", "RocketLaunch"),
    MINIMAL("Minimal", "Clean"),
    PREMIUM_BLACK("Premium Black", "Dark"),
    AMOLED_BLACK("AMOLED Black", "Night"),
    IOS_INSPIRED("iOS Inspired", "Apple"),
    RGB_KEYBOARD("RGB Keyboard", "Wave"),
    CYBERPUNK("Cyberpunk", "Terminal"),
    FLOWERS("Flowers", "LocalFlorist"),
    LUXURY("Luxury", "Diamond"),
    GLASS("Glass", "Blur"),
    GRADIENT("Gradient", "Palette"),
    LIGHT("Light", "LightMode"),
    COLORFUL("Colorful", "ColorLens"),
    GEOMETRIC("Geometric", "Layers"),
    SOFT_AESTHETIC("Soft Aesthetic", "AutoAwesome"),
    CYBER_INSPIRED("Cyber-inspired", "Terminal"),
    ELEGANT_PATTERNS("Elegant Patterns", "FilterFrames"),
    ANIMATED("Animated Effects", "AutoAwesome")
}
