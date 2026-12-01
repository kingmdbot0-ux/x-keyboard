package com.example.data.model

data class UnicodeFontStyle(
    val id: String,
    val name: String,
    val previewText: String,
    val uppercaseMap: String = "",
    val lowercaseMap: String = "",
    val digitsMap: String = "",
    val category: String = "Stylish",
    val uppercaseList: List<String> = emptyList(),
    val lowercaseList: List<String> = emptyList(),
    val digitsList: List<String> = emptyList(),
    val urduCharMap: Map<String, String> = emptyMap(),
    val explicitCharMap: Map<Char, String> = emptyMap()
) {
    val charMappingTable: Map<Char, String> by lazy {
        val map = HashMap<Char, String>(140)
        map.putAll(explicitCharMap)

        if (uppercaseList.isNotEmpty()) {
            for (i in 0 until minOf(26, uppercaseList.size)) {
                val ch = 'A' + i
                if (!map.containsKey(ch)) {
                    map[ch] = uppercaseList[i]
                }
            }
        }

        if (lowercaseList.isNotEmpty()) {
            for (i in 0 until minOf(26, lowercaseList.size)) {
                val ch = 'a' + i
                if (!map.containsKey(ch)) {
                    map[ch] = lowercaseList[i]
                }
            }
        }

        if (digitsList.isNotEmpty()) {
            for (i in 0 until minOf(10, digitsList.size)) {
                val ch = '0' + i
                if (!map.containsKey(ch)) {
                    map[ch] = digitsList[i]
                }
            }
        }

        for ((urduKey, mappedUnicode) in urduCharMap) {
            if (urduKey.isNotEmpty()) {
                map[urduKey[0]] = mappedUnicode
            }
        }

        map
    }
}

data class WorldFont(
    val id: String,
    val name: String,
    val language: String,
    val category: String,
    val sampleText: String,
    val scriptType: String,
    val isDownloaded: Boolean = true,
    val description: String = ""
)
