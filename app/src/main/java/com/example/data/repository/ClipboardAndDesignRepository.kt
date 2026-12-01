package com.example.data.repository

import android.content.Context
import com.example.data.model.ClipboardRecord
import com.example.data.model.SavedDesignItem
import org.json.JSONArray
import org.json.JSONObject

class ClipboardRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("x_clipboard_store", Context.MODE_PRIVATE)

    // VIP FIX: promotional starter clips removed — clipboard history now only
    // ever contains clips the user actually copied. No seeding anywhere.

    fun captureSystemClipboard(context: Context) {
        if (isPrivateMode) return
        try {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            val clip = cm?.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0)?.coerceToText(context)?.toString()
                if (!text.isNullOrBlank()) {
                    addRecord(text)
                }
            }
        } catch (_: Exception) {}
    }

    var isPrivateMode: Boolean
        get() = prefs.getBoolean("private_clipboard_mode", false)
        set(value) = prefs.edit().putBoolean("private_clipboard_mode", value).apply()

    fun getRecords(): List<ClipboardRecord> {
        val raw = prefs.getString("records", "[]") ?: "[]"
        val list = mutableListOf<ClipboardRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ClipboardRecord(
                        id = obj.getLong("id"),
                        text = obj.getString("text"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    private fun getRecordsInternal(): List<ClipboardRecord> {
        val raw = prefs.getString("records", "[]") ?: "[]"
        val list = mutableListOf<ClipboardRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    ClipboardRecord(
                        id = obj.getLong("id"),
                        text = obj.getString("text"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun addRecord(text: String) {
        if (isPrivateMode || text.isBlank()) return
        val current = getRecords().toMutableList()
        current.removeAll { it.text == text }
        current.add(0, ClipboardRecord(text = text))
        saveRecords(current.take(50))
    }

    fun setPinned(id: Long, isPinned: Boolean) {
        val current = getRecords().map {
            if (it.id == id) it.copy(isPinned = isPinned) else it
        }
        saveRecords(current)
    }

    fun togglePin(id: Long) {
        val current = getRecords().map {
            if (it.id == id) it.copy(isPinned = !it.isPinned) else it
        }
        saveRecords(current)
    }

    fun deleteRecord(id: Long) {
        val current = getRecords().filterNot { it.id == id }
        saveRecords(current)
    }

    fun clearAll() {
        val pinned = getRecords().filter { it.isPinned }
        saveRecords(pinned)
    }

    fun replaceRecords(records: List<ClipboardRecord>) {
        saveRecords(records)
    }

    fun saveRecords(records: List<ClipboardRecord>) {
        // VIP FIX: hard cap — history never grows past 50 entries (oldest unpinned dropped first)
        val capped = if (records.size <= 50) records else {
            val pinned = records.filter { it.isPinned }
            val rest = records.filter { !it.isPinned }
            (pinned + rest).take(50)
        }
        val array = JSONArray()
        for (r in capped) {
            val obj = JSONObject().apply {
                put("id", r.id)
                put("text", r.text)
                put("timestamp", r.timestamp)
                put("isPinned", r.isPinned)
            }
            array.put(obj)
        }
        prefs.edit().putString("records", array.toString()).apply()
    }
}

class SavedDesignRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("x_saved_designs", Context.MODE_PRIVATE)

    fun getDesigns(): List<SavedDesignItem> {
        val raw = prefs.getString("designs", "[]") ?: "[]"
        val list = mutableListOf<SavedDesignItem>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SavedDesignItem(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        category = obj.getString("category"),
                        content = obj.getString("content"),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun saveDesign(design: SavedDesignItem) {
        val current = getDesigns().toMutableList()
        current.removeAll { it.id == design.id }
        current.add(0, design)
        persist(current)
    }

    fun deleteDesign(id: String) {
        val current = getDesigns().filterNot { it.id == id }
        persist(current)
    }

    private fun persist(list: List<SavedDesignItem>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("category", item.category)
                put("content", item.content)
                put("timestamp", item.timestamp)
            }
            array.put(obj)
        }
        prefs.edit().putString("designs", array.toString()).apply()
    }
}
