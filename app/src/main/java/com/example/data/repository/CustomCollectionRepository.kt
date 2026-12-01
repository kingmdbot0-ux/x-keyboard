package com.example.data.repository

import android.content.Context
import com.example.data.model.UnicodeFontStyle
import org.json.JSONArray
import org.json.JSONObject

data class CustomCollectionItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: String,
    val notes: String = "",
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class CustomFontModel(
    val id: String,
    val name: String,
    val previewText: String,
    val uppercaseList: List<String>,
    val lowercaseList: List<String>,
    val digitsList: List<String> = emptyList(),
    val urduMap: Map<String, String> = emptyMap(),
    val isCustom: Boolean = true
)

class CustomCollectionRepository(private val context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("x_custom_collections", Context.MODE_PRIVATE)
    private val keyboardPrefs = KeyboardPreferences(context)

    val defaultCategories = listOf(
        "Master Decorative Sequences",
        "Unicode Characters",
        "Symbols & Special",
        "Emojis & Sequences",
        "Decorative & Combining",
        "Urdu & Arabic Glyphs",
        "Custom Text Designs",
        "Custom Fonts",
        "Kaomoji & Emoticons"
    )

    // =========================================================================
    // 1. CUSTOM ITEMS (Characters, Symbols, Emojis, Sequences)
    // =========================================================================

    fun getItems(): List<CustomCollectionItem> {
        val raw = prefs.getString("collection_items", null)
        if (raw.isNullOrBlank()) {
            val starterList = getInitialStarterItems()
            saveItems(starterList)
            return starterList
        }
        val list = mutableListOf<CustomCollectionItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    CustomCollectionItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        content = obj.getString("content"),
                        category = obj.getString("category"),
                        notes = obj.optString("notes", ""),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveItem(item: CustomCollectionItem) {
        val current = getItems().toMutableList()
        val index = current.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            current[index] = item
        } else {
            current.add(0, item)
        }
        saveItems(current)
    }

    fun addItem(item: CustomCollectionItem) = saveItem(item)

    fun deleteItem(id: String) {
        val current = getItems().filterNot { it.id == id }
        saveItems(current)
    }

    fun toggleItemFavorite(id: String) {
        val current = getItems().toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            val item = current[index]
            current[index] = item.copy(isFavorite = !item.isFavorite)
            saveItems(current)
        }
    }

    private fun saveItems(items: List<CustomCollectionItem>) {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("content", item.content)
                put("category", item.category)
                put("notes", item.notes)
                put("isFavorite", item.isFavorite)
                put("timestamp", item.timestamp)
            }
            array.put(obj)
        }
        prefs.edit().putString("collection_items", array.toString()).apply()
    }

    // =========================================================================
    // 2. STYLE OVERRIDES FOR ALL 63 BUILT-IN TYPING STYLES
    // =========================================================================

    /**
     * Returns custom letter overrides for any style id.
     * key: styleId -> (char -> replacement)
     */
    fun getStyleOverrides(): Map<String, Map<Char, String>> {
        val raw = prefs.getString("font_style_overrides", "{}") ?: "{}"
        val result = mutableMapOf<String, MutableMap<Char, String>>()
        try {
            val root = JSONObject(raw)
            val keys = root.keys()
            while (keys.hasNext()) {
                val styleId = keys.next()
                val styleObj = root.getJSONObject(styleId)
                val charMap = mutableMapOf<Char, String>()
                val charKeys = styleObj.keys()
                while (charKeys.hasNext()) {
                    val k = charKeys.next()
                    if (k.isNotEmpty()) {
                        charMap[k[0]] = styleObj.getString(k)
                    }
                }
                result[styleId] = charMap
            }
        } catch (_: Exception) {}
        return result
    }

    fun saveStyleOverride(styleId: String, charMap: Map<Char, String>) {
        FontRepository.clearCache()
        val current = getStyleOverrides().mapValues { it.value.toMutableMap() }.toMutableMap()
        current[styleId] = charMap.toMutableMap()

        val root = JSONObject()
        for ((sId, map) in current) {
            val obj = JSONObject()
            for ((char, replacement) in map) {
                obj.put(char.toString(), replacement)
            }
            root.put(sId, obj)
        }
        prefs.edit().putString("font_style_overrides", root.toString()).apply()
    }

    fun resetStyleOverride(styleId: String) {
        FontRepository.clearCache()
        val current = getStyleOverrides().mapValues { it.value.toMutableMap() }.toMutableMap()
        current.remove(styleId)

        val root = JSONObject()
        for ((sId, map) in current) {
            val obj = JSONObject()
            for ((char, replacement) in map) {
                obj.put(char.toString(), replacement)
            }
            root.put(sId, obj)
        }
        prefs.edit().putString("font_style_overrides", root.toString()).apply()
    }

    // =========================================================================
    // 3. UNLIMITED CUSTOM TYPING STYLES (Style #64, Style #65, ...)
    // =========================================================================

    fun getCustomFonts(): List<CustomFontModel> {
        val raw = prefs.getString("custom_fonts", null) ?: return getStarterCustomFont()
        val list = mutableListOf<CustomFontModel>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val uArr = obj.getJSONArray("uppercase")
                val lArr = obj.getJSONArray("lowercase")
                val dArr = obj.optJSONArray("digits") ?: JSONArray()
                val uList = (0 until uArr.length()).map { uArr.getString(it) }
                val lList = (0 until lArr.length()).map { lArr.getString(it) }
                val dList = (0 until dArr.length()).map { dArr.getString(it) }
                val urduMap = mutableMapOf<String, String>()
                if (obj.has("urdu")) {
                    val uObj = obj.getJSONObject("urdu")
                    val uKeys = uObj.keys()
                    while (uKeys.hasNext()) {
                        val k = uKeys.next()
                        urduMap[k] = uObj.getString(k)
                    }
                }
                list.add(
                    CustomFontModel(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        previewText = obj.optString("previewText", "Custom Style"),
                        uppercaseList = uList,
                        lowercaseList = lList,
                        digitsList = dList,
                        urduMap = urduMap
                    )
                )
            }
        } catch (_: Exception) {}
        return if (list.isEmpty()) getStarterCustomFont() else list
    }

    fun saveCustomFont(font: CustomFontModel) {
        FontRepository.clearCache()
        val fonts = getCustomFonts().toMutableList()
        val idx = fonts.indexOfFirst { it.id == font.id }
        if (idx >= 0) {
            fonts[idx] = font
        } else {
            fonts.add(font)
        }
        saveCustomFonts(fonts)
    }

    fun deleteCustomFont(id: String) {
        FontRepository.clearCache()
        val fonts = getCustomFonts().filterNot { it.id == id }
        saveCustomFonts(fonts)
    }

    private fun saveCustomFonts(fonts: List<CustomFontModel>) {
        val array = JSONArray()
        for (f in fonts) {
            val obj = JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("previewText", f.previewText)
                val uArr = JSONArray()
                f.uppercaseList.forEach { uArr.put(it) }
                put("uppercase", uArr)
                val lArr = JSONArray()
                f.lowercaseList.forEach { lArr.put(it) }
                put("lowercase", lArr)
                val dArr = JSONArray()
                f.digitsList.forEach { dArr.put(it) }
                put("digits", dArr)
                val urduObj = JSONObject()
                f.urduMap.forEach { (k, v) -> urduObj.put(k, v) }
                put("urdu", urduObj)
            }
            array.put(obj)
        }
        prefs.edit().putString("custom_fonts", array.toString()).apply()
    }

    fun getCustomFontsAsUnicodeStyles(): List<UnicodeFontStyle> {
        val customFonts = getCustomFonts()
        return customFonts.mapIndexed { index, cf ->
            val styleNumber = 64 + index
            UnicodeFontStyle(
                id = cf.id,
                name = if (cf.name.startsWith("Style #")) cf.name else "Style #$styleNumber — ${cf.name}",
                previewText = cf.previewText,
                category = "Custom Styles",
                uppercaseList = cf.uppercaseList,
                lowercaseList = cf.lowercaseList,
                digitsList = cf.digitsList,
                urduCharMap = cf.urduMap
            )
        }
    }

    // =========================================================================
    // 4. THREE SEPARATE PERSISTENT HISTORIES (Emoji, Symbols, Characters)
    // =========================================================================

    private fun getHistory(key: String): List<String> {
        val raw = prefs.getString(key, "[]") ?: "[]"
        val list = mutableListOf<String>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                list.add(arr.getString(i))
            }
        } catch (_: Exception) {}
        return list
    }

    private fun saveHistory(key: String, list: List<String>) {
        val arr = JSONArray()
        list.distinct().take(100).forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun addToHistory(key: String, item: String) {
        if (keyboardPrefs.isIncognitoMode) return // Never save in incognito
        val list = getHistory(key).toMutableList()
        list.remove(item)
        list.add(0, item)
        saveHistory(key, list)
    }

    private fun removeFromHistory(key: String, item: String) {
        val list = getHistory(key).toMutableList()
        list.remove(item)
        saveHistory(key, list)
    }

    // Recent Emojis
    fun getRecentEmojis(): List<String> = getHistory("recent_emojis")
    fun addRecentEmoji(emoji: String) = addToHistory("recent_emojis", emoji)
    fun deleteRecentEmoji(emoji: String) = removeFromHistory("recent_emojis", emoji)
    fun clearRecentEmojis() = prefs.edit().remove("recent_emojis").apply()

    // Recent Symbols
    fun getRecentSymbols(): List<String> = getHistory("recent_symbols")
    fun addRecentSymbol(symbol: String) = addToHistory("recent_symbols", symbol)
    fun deleteRecentSymbol(symbol: String) = removeFromHistory("recent_symbols", symbol)
    fun clearRecentSymbols() = prefs.edit().remove("recent_symbols").apply()

    // Recent Characters
    fun getRecentCharacters(): List<String> = getHistory("recent_characters")
    fun addRecentCharacter(char: String) = addToHistory("recent_characters", char)
    fun deleteRecentCharacter(char: String) = removeFromHistory("recent_characters", char)
    fun clearRecentCharacters() = prefs.edit().remove("recent_characters").apply()

    // =========================================================================
    // 5. PERSISTENT FAVOURITES COLLECTIONS
    // =========================================================================

    fun getFavourites(category: String): List<String> {
        return getHistory("fav_$category")
    }

    fun toggleFavourite(category: String, item: String): Boolean {
        val list = getFavourites(category).toMutableList()
        val isFav = if (list.contains(item)) {
            list.remove(item)
            false
        } else {
            list.add(0, item)
            true
        }
        saveHistory("fav_$category", list)
        return isFav
    }

    fun isFavourite(category: String, item: String): Boolean {
        return getFavourites(category).contains(item)
    }

    // =========================================================================
    // 6. BACKUP & RESTORE JSON
    // =========================================================================

    fun exportBackupJson(): String {
        val root = JSONObject()
        val itemsArr = JSONArray()
        for (item in getItems()) {
            itemsArr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("content", item.content)
                put("category", item.category)
                put("notes", item.notes)
                put("isFavorite", item.isFavorite)
                put("timestamp", item.timestamp)
            })
        }
        root.put("items", itemsArr)

        val fontsArr = JSONArray()
        for (f in getCustomFonts()) {
            fontsArr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("previewText", f.previewText)
                val uArr = JSONArray()
                f.uppercaseList.forEach { uArr.put(it) }
                put("uppercase", uArr)
                val lArr = JSONArray()
                f.lowercaseList.forEach { lArr.put(it) }
                put("lowercase", lArr)
                val dArr = JSONArray()
                f.digitsList.forEach { dArr.put(it) }
                put("digits", dArr)
            })
        }
        root.put("fonts", fontsArr)
        root.put("style_overrides", JSONObject(prefs.getString("font_style_overrides", "{}") ?: "{}"))
        return root.toString(2)
    }

    fun importBackupJson(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)
            if (root.has("items")) {
                val itemsArr = root.getJSONArray("items")
                val newItems = mutableListOf<CustomCollectionItem>()
                for (i in 0 until itemsArr.length()) {
                    val obj = itemsArr.getJSONObject(i)
                    newItems.add(
                        CustomCollectionItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            content = obj.getString("content"),
                            category = obj.getString("category"),
                            notes = obj.optString("notes", ""),
                            isFavorite = obj.optBoolean("isFavorite", false),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
                saveItems(newItems)
            }
            if (root.has("fonts")) {
                val fontsArr = root.getJSONArray("fonts")
                val newFonts = mutableListOf<CustomFontModel>()
                for (i in 0 until fontsArr.length()) {
                    val obj = fontsArr.getJSONObject(i)
                    val uArr = obj.getJSONArray("uppercase")
                    val lArr = obj.getJSONArray("lowercase")
                    val dArr = obj.optJSONArray("digits") ?: JSONArray()
                    newFonts.add(
                        CustomFontModel(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            previewText = obj.optString("previewText", "Custom Style"),
                            uppercaseList = (0 until uArr.length()).map { uArr.getString(it) },
                            lowercaseList = (0 until lArr.length()).map { lArr.getString(it) },
                            digitsList = (0 until dArr.length()).map { dArr.getString(it) }
                        )
                    )
                }
                saveCustomFonts(newFonts)
            }
            if (root.has("style_overrides")) {
                prefs.edit().putString("font_style_overrides", root.getJSONObject("style_overrides").toString()).apply()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun getStarterCustomFont(): List<CustomFontModel> {
        val lettersUpper = ('A'..'Z').map { "⋆$it⋆" }
        val lettersLower = ('a'..'z').map { "⋆$it⋆" }
        return listOf(
            CustomFontModel(
                id = "custom_star_letters",
                name = "My Star Font ⋆",
                previewText = "⋆A⋆ ⋆B⋆ ⋆C⋆",
                uppercaseList = lettersUpper,
                lowercaseList = lettersLower
            )
        )
    }

    private fun getInitialStarterItems(): List<CustomCollectionItem> {
        return listOf(
            CustomCollectionItem("init_master_1", "Master Sequence 1", "⎯꯭᪳𝆺𝅥⃝", "Master Decorative Sequences", "Decorative emblem"),
            CustomCollectionItem("init_master_2", "Master Sequence 2", "✯⤹⎯꯭ 𝆭⸙", "Master Decorative Sequences", "Star flourish sequence"),
            CustomCollectionItem("init_master_3", "Master Sequence 3", "𓂃 ⃝ ⃟᭄ٖ", "Master Decorative Sequences", "Aesthetic ribbon box"),
            CustomCollectionItem("init_master_4", "Master Sequence 4", "⎯꯭᪳𓆪⤸", "Master Decorative Sequences", "Eagle flourish frame"),
            CustomCollectionItem("init_master_5", "Master Sequence 5", "⎯꯭᪳ᥫ᭡", "Master Decorative Sequences", "Love flourish bar"),
            CustomCollectionItem("init_1", "Angel Ribbon", "𐙚 𓆩♡𓆪", "Decorative & Combining", "Aesthetic ribbon combination"),
            CustomCollectionItem("init_2", "Pastel Heart Combo", "ᥫ᭡🌷✨", "Emojis & Sequences", "Flower love combo"),
            CustomCollectionItem("init_3", "Cute Winged Heart", "꒰ঌ♡໒꒱", "Decorative & Combining", "Winged heart frame"),
            CustomCollectionItem("init_4", "Cozy Bow", "⋆˚࿔💌 ୨୧", "Decorative & Combining", "Love letter and bow"),
            CustomCollectionItem("init_5", "Joy Bear", "ʕ •ᴥ• ʔو ̑̑", "Kaomoji & Emoticons", "Cheering bear kaomoji"),
            CustomCollectionItem("init_6", "Urdu Floral Duo", "؁ گلاب ؁", "Urdu & Arabic Glyphs", "Decorative Urdu flower"),
            CustomCollectionItem("init_7", "Cyber Monarch Tag", "亗 ＭＲ Ｘ 亗", "Custom Text Designs", "Exclusive aesthetic gaming badge"),
            CustomCollectionItem("init_8", "Sparkle Bow", "˚₊‧꒰ა ♡ ໒꒱‧₊˚", "Unicode Characters", "Special aesthetic winged frame")
        )
    }
}
