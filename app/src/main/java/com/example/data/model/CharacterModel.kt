package com.example.data.model

data class MrXCharacter(
    val character: String,
    val category: String,
    val label: String = ""
)

data class AlphabetMapEntry(
    val standardChar: Char,
    val stylishVariants: List<String>
)

data class KaomojiItem(
    val id: String,
    val kaomoji: String,
    val category: String,
    val name: String = ""
)

data class EmojiItem(
    val emoji: String,
    val name: String,
    val category: String
)

data class ClipboardRecord(
    val id: Long = System.currentTimeMillis(),
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false
)

data class SavedDesignItem(
    val id: String,
    val title: String,
    val category: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
