package com.example.data.repository

import android.content.Context
import com.example.data.model.AnimatedWallpaperModel
import com.example.data.model.KeyStyleModel
import com.example.data.model.KeyboardTheme
import org.json.JSONArray
import org.json.JSONObject

data class WallpaperItem(
    val id: String,
    val name: String,
    val category: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val isGradient: Boolean = true,
    val accentColor: Long,
    val patternType: String = "gradient", // "gradient", "mesh", "dots", "cyber", "stars", "abstract"
    val isDownloaded: Boolean = true
)

object WallpaperAndStyleRepository {

    val wallpaperCategories = listOf(
        "Anime", "Aesthetic", "VIP", "Romantic", "Love", "Hearts",
        "Dark", "Neon", "Hacker", "Gaming", "Nature", "Mountains",
        "Sky", "Islamic", "Abstract", "3D", "Futuristic", "Minimal"
    )

    // =========================================================================
    // 1,000+ BUILT-IN WALLPAPERS (1,080 DISTINCT PROCEDURAL & CURATED PRESETS)
    // =========================================================================

    val all1000Wallpapers: List<WallpaperItem> by lazy {
        generate1000Wallpapers()
    }

    private fun generate1000Wallpapers(): List<WallpaperItem> {
        val list = ArrayList<WallpaperItem>(1100)

        // Palette seeds for each category
        val categorySeeds = mapOf(
            "Anime" to listOf(
                Triple("Cyber Tokyo", 0xFF120826L, 0xFF4A1834L),
                Triple("Sakura Garden", 0xFF2B0E1EL, 0xFFF472B6L),
                Triple("Dragon Fire", 0xFF240A06L, 0xFFF97316L),
                Triple("Mecha Neon", 0xFF081426L, 0xFF00E5FFL),
                Triple("Cloud Skyway", 0xFF0A1828L, 0xFF38BDF8L),
                Triple("Ninja Midnight", 0xFF0A0714L, 0xFF9333EAL)
            ),
            "Aesthetic" to listOf(
                Triple("Lavender Haze", 0xFF160E29L, 0xFFA855F7L),
                Triple("Golden Hour", 0xFF241608L, 0xFFF59E0BL),
                Triple("Pastel Dream", 0xFF1F1426L, 0xFFF472B6L),
                Triple("Moody Emerald", 0xFF061A14L, 0xFF10B981L),
                Triple("Starscape Glow", 0xFF080914L, 0xFF6366F1L),
                Triple("Cloud Velvet", 0xFF1A1824L, 0xFFC084FCL)
            ),
            "VIP" to listOf(
                Triple("Royal Obsidian Gold", 0xFF0A0A0AL, 0xFFFBBF24L),
                Triple("Imperial Diamond", 0xFF12141AL, 0xFFE2E8F0L),
                Triple("Crown Platinum", 0xFF1A1B22L, 0xFF38BDF8L),
                Triple("Monarch Velvet", 0xFF170924L, 0xFFA855F7L),
                Triple("Black Diamond VIP", 0xFF050505L, 0xFFCA8A04L),
                Triple("Presidential Sapphire", 0xFF061022L, 0xFF2563EBL)
            ),
            "Romantic" to listOf(
                Triple("Velvet Rose", 0xFF200A15L, 0xFFEC4899L),
                Triple("Candlelit Wine", 0xFF260814L, 0xFFE11D48L),
                Triple("Blushing Petals", 0xFF2D1022L, 0xFFFB7185L),
                Triple("Twilight Kiss", 0xFF1B0B24L, 0xFFD946EFL),
                Triple("Silk Peony", 0xFF301026L, 0xFFF43F5EL),
                Triple("Enchanted Whisper", 0xFF1E0A1DL, 0xFFC084FCL)
            ),
            "Love" to listOf(
                Triple("Pure Love Heart", 0xFF240A18L, 0xFFF43F5EL),
                Triple("Sweet Romance", 0xFF2A0D20L, 0xFFFB7185L),
                Triple("Ruby Passion", 0xFF280710L, 0xFFEF4444L),
                Triple("Soft Blossom Love", 0xFF200E1CL, 0xFFF472B6L),
                Triple("Crimson Devotion", 0xFF1F060DL, 0xFFDC2626L),
                Triple("Love Letter Mist", 0xFF230E22L, 0xFFE879F9L)
            ),
            "Hearts" to listOf(
                Triple("Neon Hearts Glow", 0xFF18061AL, 0xFFFF007FL),
                Triple("Floating Angel Hearts", 0xFF210A24L, 0xFFC084FCL),
                Triple("Golden Hearts VIP", 0xFF1A1208L, 0xFFF59E0BL),
                Triple("Cyber Hearts", 0xFF0A1224L, 0xFF00E5FFL),
                Triple("Gothic Black Heart", 0xFF08080CL, 0xFFE11D48L),
                Triple("Sparkle Hearts", 0xFF1A0E22L, 0xFFA855F7L)
            ),
            "Dark" to listOf(
                Triple("Pitch Black Void", 0xFF000000L, 0xFF1A1A1AL),
                Triple("Charcoal Steel", 0xFF0D0E10L, 0xFF2D3438L),
                Triple("Midnight Shadow", 0xFF080B12L, 0xFF1B2846L),
                Triple("Smoked Obsidian", 0xFF09080EL, 0xFF201E31L),
                Triple("Abyssal Depths", 0xFF03070CL, 0xFF0E1C2CL),
                Triple("Matte Gunmetal", 0xFF111316L, 0xFF252B30L)
            ),
            "Neon" to listOf(
                Triple("Electric Purple Neon", 0xFF100720L, 0xFFA855F7L),
                Triple("Ultra Cyan Neon", 0xFF04121AL, 0xFF00E5FFL),
                Triple("Acid Lime Neon", 0xFF06150BL, 0xFF22C55EL),
                Triple("Tokyo Pink Pulse", 0xFF1A0614L, 0xFFF43F5EL),
                Triple("Amber Laser", 0xFF1A0F04L, 0xFFF59E0BL),
                Triple("Neon Matrix Wave", 0xFF080716L, 0xFF38BDF8L)
            ),
            "Hacker" to listOf(
                Triple("Matrix Green Terminal", 0xFF020B04L, 0xFF22C55EL),
                Triple("Cyber Breach Red", 0xFF0D0305L, 0xFFEF4444L),
                Triple("Kali Linux Cyan", 0xFF040A14L, 0xFF00E5FFL),
                Triple("Dark Web Anonymous", 0xFF060608L, 0xFF64748BL),
                Triple("Binary Glitch", 0xFF03080AL, 0xFF10B981L),
                Triple("Root Terminal Amber", 0xFF0D0802L, 0xFFF59E0BL)
            ),
            "Gaming" to listOf(
                Triple("Apex Viper Razer", 0xFF080D09L, 0xFF16A34AL),
                Triple("ROG Crimson Strike", 0xFF140709L, 0xFFDC2626L),
                Triple("Cyberpunk 2077", 0xFF181503L, 0xFFEAB308L),
                Triple("Alienware Ice Cyan", 0xFF04121CL, 0xFF00E5FFL),
                Triple("Corsair Void RGB", 0xFF0B0716L, 0xFFA855F7L),
                Triple("Stealth Controller", 0xFF0D0E10L, 0xFF475569L)
            ),
            "Nature" to listOf(
                Triple("Emerald Rain Forest", 0xFF04140BL, 0xFF10B981L),
                Triple("Bamboo Whisper", 0xFF07170EL, 0xFF22C55EL),
                Triple("Autumn Woodlands", 0xFF1C0D06L, 0xFFF97316L),
                Triple("Nordic Pines", 0xFF061214L, 0xFF14B8A6L),
                Triple("Misty Jungle", 0xFF071911L, 0xFF059669L),
                Triple("Golden Meadow", 0xFF181506L, 0xFFEAB308L)
            ),
            "Mountains" to listOf(
                Triple("Himalayan Dawn", 0xFF0A1020L, 0xFFF43F5EL),
                Triple("Alpine Summit Fog", 0xFF0B131CL, 0xFF38BDF8L),
                Triple("Rocky Mountain Sunset", 0xFF1F0D14L, 0xFFF97316L),
                Triple("Matterhorn Ice Peak", 0xFF071220L, 0xFF0284C7L),
                Triple("Misty Highlands", 0xFF0C1417L, 0xFF64748BL),
                Triple("K2 Moonlit Ridge", 0xFF060914L, 0xFF818CF8L)
            ),
            "Sky" to listOf(
                Triple("Deep Cosmic Sky", 0xFF060917L, 0xFF3B82F6L),
                Triple("Sunset Horizon", 0xFF1E0A24L, 0xFFF43F5EL),
                Triple("Aurora Night Sky", 0xFF04131CL, 0xFF2DD4BFL),
                Triple("Cloud Nine Twilight", 0xFF141026L, 0xFFA855F7L),
                Triple("Starry Midnight", 0xFF050711L, 0xFF60A5FAL),
                Triple("Golden Skybreak", 0xFF1A1308L, 0xFFFBBF24L)
            ),
            "Islamic" to listOf(
                Triple("Noor Royal Gold", 0xFF140F05L, 0xFFF59E0BL),
                Triple("Kaaba Kiswah Black", 0xFF080808L, 0xFFEAB308L),
                Triple("Medina Green Dome", 0xFF07170EL, 0xFF16A34AL),
                Triple("Ottoman Blue Mosque", 0xFF081524L, 0xFF0284C7L),
                Triple("Crescent Moon Midnight", 0xFF0D0F1AL, 0xFF3B82F6L),
                Triple("Alhambra Arabesque", 0xFF181109L, 0xFFD97706L)
            ),
            "Abstract" to listOf(
                Triple("Liquid Fluid Flow", 0xFF140B28L, 0xFF00E5FFL),
                Triple("Prismatic Glass", 0xFF0B1824L, 0xFFA855F7L),
                Triple("Geometric Polygons", 0xFF161426L, 0xFF38BDF8L),
                Triple("Acrylic Color Splash", 0xFF200922L, 0xFFF43F5EL),
                Triple("Fractal Waves", 0xFF09141EL, 0xFF2DD4BFL),
                Triple("Silk Chromatic", 0xFF1A0E2AL, 0xFFFB7185L)
            ),
            "3D" to listOf(
                Triple("Isometric Dark Tiles", 0xFF0D0F17L, 0xFF3B82F6L),
                Triple("Carbon 3D Grid", 0xFF111114L, 0xFF00E5FFL),
                Triple("Embossed Hexagons", 0xFF0E0E10L, 0xFFA855F7L),
                Triple("Beveled Cyber Glass", 0xFF0A0F1DL, 0xFF38BDF8L),
                Triple("Metallic Chrome 3D", 0xFF141518L, 0xFF94A3B8L),
                Triple("3D Neon Cubes", 0xFF0B1220L, 0xFF06B6D4L)
            ),
            "Futuristic" to listOf(
                Triple("Quantum Warp Drive", 0xFF070B18L, 0xFF00E5FFL),
                Triple("Orbital Space Station", 0xFF0A0E1AL, 0xFF38BDF8L),
                Triple("Hyperloop Tunnel", 0xFF140718L, 0xFFA855F7L),
                Triple("AI Neural Core", 0xFF041416L, 0xFF10B981L),
                Triple("Starship Cockpit", 0xFF0E1119L, 0xFFF59E0BL),
                Triple("Solar Sail Deep Space", 0xFF180A12L, 0xFFF43F5EL)
            ),
            "Minimal" to listOf(
                Triple("Nordic Studio Slate", 0xFF111111L, 0xFF888888L),
                Triple("Clean Ink Black", 0xFF0E1116L, 0xFF60A5FAL),
                Triple("Dark Chalkboard", 0xFF181C1BL, 0xFFA7F3D0L),
                Triple("Matte Obsidian Minimal", 0xFF0F0F11L, 0xFF71717AL),
                Triple("Clean Paper White", 0xFFF8FAFCL, 0xFF3B82F6L),
                Triple("Desert Sand Minimal", 0xFFFAF7F2L, 0xFFD97706L)
            )
        )

        // For each category (18 categories), generate exactly 60 distinct variations -> 1,080 wallpapers
        for ((category, seeds) in categorySeeds) {
            for (index in 1..60) {
                val seed = seeds[(index - 1) % seeds.size]
                val seedName = seed.first
                val basePrimary = seed.second
                val baseAccent = seed.third

                // Shift shades slightly across index to make every wallpaper distinct
                val offset = (index * 0x010203L) and 0x00FFFFFFL
                val primaryColor = (basePrimary and 0xFF000000L) or ((basePrimary and 0x00FFFFFFL) xor (offset % 0x1A1A1AL))
                val secondaryColor = (primaryColor + 0x0010141CL) or 0xFF000000L

                val isDownloadable = index > 45 // Clearly identified downloadable items (to keep initial APK compact)

                list.add(
                    WallpaperItem(
                        id = "wp_${category.lowercase()}_$index",
                        name = "$seedName #$index",
                        category = category,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        isGradient = true,
                        accentColor = baseAccent,
                        patternType = when (index % 5) {
                            0 -> "gradient"
                            1 -> "mesh"
                            2 -> "dots"
                            3 -> "cyber"
                            else -> "abstract"
                        },
                        isDownloaded = !isDownloadable
                    )
                )
            }
        }
        return list
    }

    // =========================================================================
    // 100+ ANIMATED WALLPAPERS
    // =========================================================================

    val all100AnimatedWallpapers: List<AnimatedWallpaperModel> by lazy {
        generate100AnimatedWallpapers()
    }

    private fun generate100AnimatedWallpapers(): List<AnimatedWallpaperModel> {
        val list = ArrayList<AnimatedWallpaperModel>(120)

        val effects = listOf(
            "particles" to "Neon Particles",
            "stars" to "Glowing Stars",
            "galaxy" to "Galaxy Spiral",
            "rain" to "Matrix Digital Rain",
            "flames" to "Volcanic Flames",
            "gradients" to "Moving Gradients",
            "hearts" to "Floating Hearts",
            "neon_lines" to "Futuristic Glowing Lines",
            "anime_motion" to "Anime Speed Lines",
            "aurora" to "Cosmic Aurora Wave"
        )

        val baseColors = listOf(
            0xFFA855F7L to 0xFF00E5FFL,
            0xFFF43F5EL to 0xFFFB7185L,
            0xFF22C55EL to 0xFF10B981L,
            0xFF38BDF8L to 0xFF6366F1L,
            0xFFF59E0BL to 0xFFEF4444L,
            0xFFE879F9L to 0xFFC084FCL,
            0xFF2DD4BFL to 0xFF06B6D4L,
            0xFFFF007FL to 0xFF00E5FFL,
            0xFFFBBF24L to 0xFFD97706L,
            0xFF94A3B8L to 0xFF38BDF8L
        )

        var idCount = 1
        for ((effectKey, effectName) in effects) {
            for ((colorIdx, colors) in baseColors.withIndex()) {
                list.add(
                    AnimatedWallpaperModel(
                        id = "anim_${effectKey}_$idCount",
                        name = "$effectName Variant #$idCount",
                        category = "Animated Wallpapers",
                        effectType = effectKey,
                        primaryColor = colors.first,
                        secondaryColor = colors.second,
                        speed = when (idCount % 3) {
                            0 -> 0.7f  // slow
                            1 -> 1.0f  // normal
                            else -> 1.5f // fast
                        },
                        intensity = 0.8f + (colorIdx * 0.04f),
                        glow = 1.0f
                    )
                )
                idCount++
            }
        }
        return list
    }

    // =========================================================================
    // 1000+ BUILT-IN KEY SHAPE STYLES (1,050 DISTINCT PRESETS ACROSS 21 CATEGORIES)
    // =========================================================================

    // =========================================================================
    // 20,000+ EXPANDED KEY DESIGN PRESETS (SCALABLE COMBINATION ENGINE)
    // =========================================================================

    val keyDesignFamilies = listOf(
        // Bubble Collection (12)
        "Classic Bubble", "3D Bubble", "Glossy Bubble", "Transparent Bubble",
        "Crystal Bubble", "Neon Bubble", "Soft Bubble", "Metallic Bubble",
        "Gradient Bubble", "Cute Bubble", "Heart Bubble", "Glass Bubble",
        // Additional Design Families (23)
        "Gold", "Bronze", "Diamond", "Glassmorphism", "Crystal", "Neon",
        "Rainbow RGB", "Cyber", "Gaming", "Holographic", "Metallic", "Cartoon",
        "Cute", "Love", "Aesthetic", "Minimal", "Transparent", "Rounded",
        "Square", "Pill", "Heart", "Gradient", "Futuristic"
    )

    val materialFinishes = listOf(
        "Standard", "Glass Frosted", "Neon Pulse", "Glossy 3D", "Matte Metallic",
        "Holographic Glaze", "Crystal Faceted", "Deep Shadow", "Outline Glow",
        "Prismatic Aura", "Velvet Dark", "Cyber Matrix", "Liquid Gloss",
        "Chrome Bevel", "Soft Pastel", "Gold Leaf"
    )

    val keyStyleCategories: List<String> by lazy {
        listOf("All") + keyDesignFamilies
    }

    val presetPalettes = listOf(
        Triple(0xFF1E1C2BL, 0xFFA855F7L, 0xFFA855F7L),
        Triple(0xFF0D1117L, 0xFF00E5FFL, 0xFF00E5FFL),
        Triple(0xFF180A16L, 0xFFF43F5EL, 0xFFF43F5EL),
        Triple(0xFF08150CL, 0xFF22C55EL, 0xFF22C55EL),
        Triple(0xFF1A1408L, 0xFFF59E0BL, 0xFFF59E0BL),
        Triple(0xFF10141EL, 0xFF38BDF8L, 0xFF38BDF8L),
        Triple(0xFF150A20L, 0xFFE879F9L, 0xFFE879F9L),
        Triple(0xFF071916L, 0xFF10B981L, 0xFF10B981L),
        Triple(0xFF220810L, 0xFFFB7185L, 0xFFFB7185L),
        Triple(0xFF1A1824L, 0xFFC084FCL, 0xFFC084FCL),
        Triple(0xFF0A101AL, 0xFF60A5FAL, 0xFF60A5FAL),
        Triple(0xFF1B0E1EL, 0xFFF472B6L, 0xFFF472B6L),
        Triple(0xFF161208L, 0xFFFBBF24L, 0xFFFBBF24L),
        Triple(0xFF091414L, 0xFF2DD4BFL, 0xFF2DD4BFL),
        Triple(0xFF180808L, 0xFFEF4444L, 0xFFEF4444L),
        Triple(0xFF0E0E14L, 0xFF94A3B8L, 0xFF94A3B8L),
        Triple(0xFF1C1322L, 0xFFD946EFL, 0xFFD946EFL),
        Triple(0xFF0A1812L, 0xFF34D399L, 0xFF34D399L),
        Triple(0xFF14141EL, 0xFF818CF8L, 0xFF818CF8L),
        Triple(0xFF1E100AL, 0xFFFB923CL, 0xFFFB923CL),
        Triple(0xFF0F172AL, 0xFF38BDF8L, 0xFF0284C7L),
        Triple(0xFF18181BL, 0xFFE4E4E7L, 0xFF71717AL),
        Triple(0xFF1C1917L, 0xFFE7E5E4L, 0xFFA8A29EL),
        Triple(0xFF052E16L, 0xFF4ADE80L, 0xFF16A34AL),
        Triple(0xFF312E81L, 0xFFA5B4FCL, 0xFF4F46E5L),
        Triple(0xFF4C1D95L, 0xFFC4B5FDL, 0xFF7C3AEDL),
        Triple(0xFF581C87L, 0xFFE9D5FFL, 0xFF9333EAL),
        Triple(0xFF701A75L, 0xFFF5D0FEL, 0xFFC026D3L),
        Triple(0xFF831843L, 0xFFFBCFE8L, 0xFFDB2777L),
        Triple(0xFF881337L, 0xFFFECDD3L, 0xFFE11D48L),
        Triple(0xFF7F1D1DL, 0xFFFECACAL, 0xFFDC2626L),
        Triple(0xFF78350FL, 0xFFFDE68AL, 0xFFD97706L),
        Triple(0xFF713F12L, 0xFFFEF08AL, 0xFFCA8A04L),
        Triple(0xFF365314L, 0xFFD9F99DL, 0xFF65A30DL),
        Triple(0xFF14532DL, 0xFFBBF7D0L, 0xFF16A34AL),
        Triple(0xFF064E3BL, 0xFFA7F3D0L, 0xFF059669L),
        Triple(0xFF134E4AL, 0xFF99F6E4L, 0xFF0D9488L),
        Triple(0xFF164E63L, 0xFFA5F3FCL, 0xFF0891B2L),
        Triple(0xFF0C4A6EL, 0xFFBAE6FDL, 0xFF0284C7L),
        Triple(0xFF1E3A8AL, 0xFFBFDBFEL, 0xFF2563EBL),
        Triple(0xFF1E1B4BL, 0xFFC7D2FEL, 0xFF4F46E5L),
        Triple(0xFF050505L, 0xFFFBBF24L, 0xFFD97706L)
    )

    fun getTotalKeyPresetCount(): Int = keyDesignFamilies.size * materialFinishes.size * presetPalettes.size // 35 * 16 * 42 = 23,520

    fun getKeyPresetByIndex(index: Int): KeyStyleModel {
        val total = getTotalKeyPresetCount()
        val safeIdx = (index % total + total) % total

        val numPalettes = presetPalettes.size
        val numFinishes = materialFinishes.size

        val palIdx = safeIdx % numPalettes
        val finishIdx = (safeIdx / numPalettes) % numFinishes
        val famIdx = (safeIdx / (numPalettes * numFinishes)) % keyDesignFamilies.size

        val family = keyDesignFamilies[famIdx]
        val finish = materialFinishes[finishIdx]
        val pal = presetPalettes[palIdx]

        val corner = when {
            family.contains("Square") -> 3
            family.contains("Pill") -> 22
            family.contains("Bubble") -> 16
            family.contains("Heart") -> 14
            family.contains("Minimal") -> 4
            family.contains("Cyber") || family.contains("Gaming") -> 6
            family.contains("Gold") || family.contains("Diamond") -> 8
            else -> 10
        }

        val isGlass = family.contains("Glass") || finish.contains("Glass")
        val isTransparent = family.contains("Transparent")
        val isNeon = family.contains("Neon") || finish.contains("Neon") || family.contains("RGB")
        val isGold = family.contains("Gold") || family.contains("Bronze") || finish.contains("Gold")
        val is3D = family.contains("3D") || finish.contains("3D") || finish.contains("Bevel")

        val bg = when {
            isTransparent -> 0x18000000L
            isGlass -> (pal.first and 0x00FFFFFFL) or 0x38000000L
            isGold -> 0xFF2B1D0AL
            isNeon -> (pal.first and 0x00FFFFFFL) or 0x44000000L
            else -> pal.first
        }

        val border = when {
            isGold -> 0xFFFBBF24L
            isNeon -> pal.second
            isGlass -> 0x66FFFFFFL
            else -> (pal.second and 0x00FFFFFFL) or 0x66000000L
        }

        val borderWidth = if (isNeon || is3D) 1.8f else 1.1f
        val glow = if (isNeon) pal.second else 0x00000000L
        val textColor = if (isGold) 0xFFFFFBEBL else 0xFFFFFFFFL

        return KeyStyleModel(
            id = "key_preset_${safeIdx + 1}",
            name = "$family - $finish #${safeIdx + 1}",
            shape = family.lowercase().replace(" ", "_"),
            cornerRadiusDp = corner,
            bgColor = bg,
            borderColor = border,
            borderWidthDp = borderWidth,
            textColor = textColor,
            glowColor = glow,
            hasShadow = is3D || isGold,
            opacity = if (isTransparent) 0.35f else 1.0f,
            pressedBgColor = pal.third
        )
    }

    val all1000KeyStyles: List<KeyStyleModel> by lazy {
        (0 until 1200).map { getKeyPresetByIndex(it) }
    }

    val all100KeyStyles: List<KeyStyleModel>
        get() = all1000KeyStyles

    fun getPagedKeyPresets(
        category: String,
        search: String,
        offset: Int,
        limit: Int
    ): List<KeyStyleModel> {
        val total = getTotalKeyPresetCount()
        val results = mutableListOf<KeyStyleModel>()
        var scanned = 0
        var i = 0

        while (i < total && results.size < limit) {
            val preset = getKeyPresetByIndex(i)
            val matchCat = category == "All" || preset.name.contains(category, ignoreCase = true) || preset.shape.contains(category.lowercase().replace(" ", "_"))
            val matchSearch = search.isBlank() || preset.name.contains(search, ignoreCase = true) || preset.shape.contains(search, ignoreCase = true)

            if (matchCat && matchSearch) {
                if (scanned >= offset) {
                    results.add(preset)
                }
                scanned++
            }
            i++
        }
        return results
    }

    // =========================================================================
    // CUSTOM COLOR PALETTE STORAGE
    // =========================================================================

    fun getCustomColorPalettes(context: Context): List<Long> {
        val prefs = context.getSharedPreferences("x_color_palettes", Context.MODE_PRIVATE)
        val raw = prefs.getString("saved_palette_colors", null)
        val defaultColors = listOf(
            0xFFA855F7L, 0xFF00E5FFL, 0xFFF43F5EL, 0xFF22C55EL, 0xFFF59E0BL,
            0xFF38BDF8L, 0xFFE879F9L, 0xFF10B981L, 0xFFFB7185L, 0xFFFFFFFFL
        )
        if (raw.isNullOrBlank()) return defaultColors

        val list = mutableListOf<Long>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                list.add(arr.getLong(i))
            }
        } catch (_: Exception) {}
        return if (list.isEmpty()) defaultColors else list
    }

    fun saveColorToPalette(context: Context, color: Long) {
        val current = getCustomColorPalettes(context).toMutableList()
        current.remove(color)
        current.add(0, color)
        val arr = JSONArray()
        current.take(20).forEach { arr.put(it) }
        context.getSharedPreferences("x_color_palettes", Context.MODE_PRIVATE)
            .edit()
            .putString("saved_palette_colors", arr.toString())
            .apply()
    }
}
