package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardLayoutHelper
import com.example.ui.theme.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import android.media.MediaPlayer
import java.io.File
import java.io.FileOutputStream
import org.json.JSONArray
import org.json.JSONObject

data class KeyCustomConfig(
    val id: String,
    val defaultLabel: String,
    val defaultOutput: String,
    var customLabel: String = defaultLabel,
    var customOutput: String = defaultOutput,
    var customLongPress: String = "",
    var customBgColor: Long? = null,
    var customBorderColor: Long? = null,
    var customTextColor: Long? = null,
    var sizeWeight: Float = 1.0f,
    var shape: String = "default",
    var galleryImagePath: String? = null,
    var imageAlpha: Float = 1.0f,
    var imageScale: Float = 1.0f,
    var imageOffsetX: Float = 0f,
    var imageOffsetY: Float = 0f,
    var imageFitMode: String = "fill",
    var targetScope: String = "current",
    var targetStyles: String = "all",
    var borderEnabled: Boolean? = null
)

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CustomKeyEditorScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedKeyCategory by remember { mutableStateOf("English (A-Z)") }
    var editingKey by remember { mutableStateOf<KeyCustomConfig?>(null) }
    var testText by remember { mutableStateOf("") }
    var reloadCount by remember { mutableIntStateOf(0) }

    // Border Control State
    var borderControlMode by remember { mutableStateOf("All Keys") }
    val selectedKeyIdsForBorder = remember { mutableStateListOf<String>() }
    var areAllBordersEnabled by remember { mutableStateOf(preferences.areKeyBordersEnabled) }

    // Parse overrides from preferences JSON
    val savedOverrides = remember(reloadCount, preferences.customKeyOverridesJson) {
        val map = mutableMapOf<String, KeyCustomConfig>()
        try {
            val json = JSONObject(preferences.customKeyOverridesJson)
            val keys = json.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val obj = json.getJSONObject(k)
                map[k] = KeyCustomConfig(
                    id = k,
                    defaultLabel = obj.optString("defLabel", k),
                    defaultOutput = obj.optString("defOutput", k),
                    customLabel = obj.optString("label", k),
                    customOutput = obj.optString("output", k),
                    customLongPress = obj.optString("longPress", ""),
                    customBgColor = if (obj.has("bgColor")) obj.getLong("bgColor") else null,
                    customBorderColor = if (obj.has("borderColor")) obj.getLong("borderColor") else null,
                    customTextColor = if (obj.has("textColor")) obj.getLong("textColor") else null,
                    sizeWeight = obj.optDouble("sizeWeight", 1.0).toFloat().coerceIn(0.5f, 2.5f),
                    shape = obj.optString("shape", "default"),
                    galleryImagePath = obj.optString("galleryImagePath", null).takeIf { !it.isNullOrBlank() },
                    imageAlpha = obj.optDouble("imageAlpha", 1.0).toFloat().coerceIn(0.1f, 1.0f),
                    imageScale = obj.optDouble("imageScale", 1.0).toFloat().coerceIn(0.5f, 3.0f),
                    imageOffsetX = obj.optDouble("imageOffsetX", 0.0).toFloat().coerceIn(-100f, 100f),
                    imageOffsetY = obj.optDouble("imageOffsetY", 0.0).toFloat().coerceIn(-100f, 100f),
                    imageFitMode = obj.optString("imageFitMode", "fill"),
                    targetScope = obj.optString("targetScope", "current"),
                    targetStyles = obj.optString("targetStyles", "all"),
                    borderEnabled = if (obj.has("borderEnabled")) obj.getBoolean("borderEnabled") else null
                )
            }
        } catch (_: Exception) {}
        map
    }

    // Helper to get effective config
    fun getEffectiveConfig(id: String, defLabel: String, defOutput: String): KeyCustomConfig {
        return savedOverrides[id]
            ?: savedOverrides[id.removePrefix("upper_")]
            ?: savedOverrides[id.removePrefix("lower_")]
            ?: savedOverrides[id.removePrefix("digit_")]
            ?: savedOverrides[id.removePrefix("urdu_")]
            ?: savedOverrides[id.removePrefix("symbol_")]
            ?: savedOverrides[id.removePrefix("func_")]
            ?: KeyCustomConfig(id, defLabel, defOutput)
    }

    // Save override permanently and apply to real keyboard without altering case or opposing letters
    fun saveOverride(config: KeyCustomConfig) {
        try {
            val root = JSONObject(preferences.customKeyOverridesJson)
            val obj = JSONObject().apply {
                put("defLabel", config.defaultLabel)
                put("defOutput", config.defaultOutput)
                put("label", config.customLabel)
                put("output", config.customOutput)
                put("longPress", config.customLongPress)
                config.customBgColor?.let { put("bgColor", it) }
                config.customBorderColor?.let { put("borderColor", it) }
                config.customTextColor?.let { put("textColor", it) }
                put("sizeWeight", config.sizeWeight.toDouble())
                put("shape", config.shape)
                config.galleryImagePath?.let { put("galleryImagePath", it) }
                put("imageAlpha", config.imageAlpha.toDouble())
                put("imageScale", config.imageScale.toDouble())
                put("imageOffsetX", config.imageOffsetX.toDouble())
                put("imageOffsetY", config.imageOffsetY.toDouble())
                put("imageFitMode", config.imageFitMode)
                put("targetScope", config.targetScope)
                put("targetStyles", config.targetStyles)
                config.borderEnabled?.let { put("borderEnabled", it) }
            }
            // Save under exact id preserving case
            root.put(config.id, obj)
            val raw = config.id.removePrefix("upper_").removePrefix("lower_").removePrefix("digit_").removePrefix("urdu_").removePrefix("symbol_").removePrefix("func_")
            if (raw.isNotEmpty() && raw != config.id) {
                root.put(raw, obj)
            }
            if (config.id == "func_backspace" || config.id == "backspace") {
                root.put("backspace", obj)
                root.put("func_backspace", obj)
            }

            preferences.customKeyOverridesJson = root.toString()
            reloadCount++
            Toast.makeText(context, "Key '${config.defaultLabel}' Applied to Live Keyboard!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error saving key: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Set Border ON/OFF for ALL keyboard keys
    fun setBordersForAll(enabled: Boolean) {
        try {
            preferences.areKeyBordersEnabled = enabled
            areAllBordersEnabled = enabled
            val root = JSONObject(preferences.customKeyOverridesJson)
            val keys = root.keys()
            val keyList = mutableListOf<String>()
            while (keys.hasNext()) {
                keyList.add(keys.next())
            }
            for (k in keyList) {
                val obj = root.getJSONObject(k)
                obj.put("borderEnabled", enabled)
            }
            preferences.customKeyOverridesJson = root.toString()
            reloadCount++
            Toast.makeText(context, if (enabled) "All Key Borders: ON (Visible)" else "All Key Borders: OFF (Invisible)", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error updating borders: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // Set Border ON/OFF only for selected keys
    fun setBordersForSelectedKeys(enabled: Boolean) {
        if (selectedKeyIdsForBorder.isEmpty()) {
            Toast.makeText(context, "Please tap keys in the grid to select them first", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val root = JSONObject(preferences.customKeyOverridesJson)
            for (id in selectedKeyIdsForBorder) {
                val obj = if (root.has(id)) root.getJSONObject(id) else JSONObject().apply {
                    put("defLabel", id)
                    put("defOutput", id)
                    put("label", id)
                    put("output", id)
                }
                obj.put("borderEnabled", enabled)
                root.put(id, obj)

                val raw = id.removePrefix("upper_").removePrefix("lower_").removePrefix("digit_").removePrefix("urdu_").removePrefix("symbol_").removePrefix("func_")
                if (raw.isNotEmpty() && raw != id) {
                    val rawObj = if (root.has(raw)) root.getJSONObject(raw) else JSONObject().apply {
                        put("defLabel", raw)
                        put("defOutput", raw)
                        put("label", raw)
                        put("output", raw)
                    }
                    rawObj.put("borderEnabled", enabled)
                    root.put(raw, rawObj)
                }
            }
            preferences.customKeyOverridesJson = root.toString()
            val count = selectedKeyIdsForBorder.size
            selectedKeyIdsForBorder.clear()
            reloadCount++
            Toast.makeText(context, "Border ${if (enabled) "ON" else "OFF"} applied to $count keys!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error setting borders: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun resetSingleKey(keyId: String) {
        try {
            val root = JSONObject(preferences.customKeyOverridesJson)
            root.remove(keyId)
            root.remove(keyId.removePrefix("key_"))
            root.remove("key_$keyId")
            if (keyId == "backspace" || keyId == "key_backspace") {
                root.remove("backspace")
                root.remove("key_backspace")
            }
            preferences.customKeyOverridesJson = root.toString()
            reloadCount++
            Toast.makeText(context, "Restored key to default", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {}
    }

    fun resetAllKeys() {
        preferences.resetCustomKeys()
        reloadCount++
        Toast.makeText(context, "All Keys & Positions Restored to Defaults!", Toast.LENGTH_SHORT).show()
    }

    // Swapping / Moving keys in row 1, 2, or 3
    fun moveKeyInRow(rowName: String, keyLetter: String, direction: Int) {
        try {
            val currentOrders = JSONObject(preferences.customKeyRowOrdersJson)
            val currentList = if (currentOrders.has(rowName)) {
                val arr = currentOrders.getJSONArray(rowName)
                (0 until arr.length()).map { arr.getString(it) }.toMutableList()
            } else {
                when (rowName) {
                    "row1" -> KeyboardLayoutHelper.qwertyRow1.toMutableList()
                    "row2" -> KeyboardLayoutHelper.qwertyRow2.toMutableList()
                    else -> KeyboardLayoutHelper.qwertyRow3.toMutableList()
                }
            }

            val idx = currentList.indexOf(keyLetter.lowercase())
            if (idx >= 0) {
                val targetIdx = idx + direction
                if (targetIdx in 0 until currentList.size) {
                    val temp = currentList[idx]
                    currentList[idx] = currentList[targetIdx]
                    currentList[targetIdx] = temp

                    val newArr = JSONArray()
                    currentList.forEach { newArr.put(it) }
                    currentOrders.put(rowName, newArr)
                    preferences.customKeyRowOrdersJson = currentOrders.toString()
                    reloadCount++
                    Toast.makeText(context, "Moved key position in real keyboard!", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (_: Exception) {}
    }

    val alphabetUpperKeys = remember(reloadCount) {
        ('A'..'Z').map { ch ->
            val id = "upper_$ch"
            getEffectiveConfig(id, ch.toString(), ch.toString())
        }
    }

    val alphabetLowerKeys = remember(reloadCount) {
        ('a'..'z').map { ch ->
            val id = "lower_$ch"
            getEffectiveConfig(id, ch.toString(), ch.toString())
        }
    }

    val numberKeys = remember(reloadCount) {
        (0..9).map { n ->
            val id = "digit_$n"
            getEffectiveConfig(id, n.toString(), n.toString())
        }
    }

    val urduAlphabetList = listOf(
        "ط", "ظ", "ئ", "ح", "ث", "ٹ", "ڑ", "غ", "ص", "ض",
        "پ", "ہ", "ی", "ء", "ے", "ت", "ر", "ع", "و", "ق",
        "ل", "ک", "ج", "ھ", "گ", "ف", "د", "ڈ", "س", "ا",
        "م", "ن", "ں", "ب", "چ", "خ", "ش", "ز", "ذ"
    )

    val urduKeys = remember(reloadCount) {
        urduAlphabetList.map { uChar ->
            getEffectiveConfig("urdu_$uChar", uChar, uChar)
        }
    }

    val symbolsList = listOf(
        "@", "#", "$", "_", "&", "-", "+", "(", ")", "/",
        "*", "\"", "'", ":", ";", "!", "?", "~", "`", "|",
        "•", "√", "π", "÷", "×", "§", "∆", "£", "¢", "€",
        "¥", "^", "°", "=", "{", "}", "\\", "%", "©", "®",
        "™", "✓", "[", "]", "<", ">"
    )

    val symbolKeys = remember(reloadCount) {
        symbolsList.map { sym ->
            getEffectiveConfig("symbol_$sym", sym, sym)
        }
    }

    val functionalKeys = remember(reloadCount) {
        listOf(
            getEffectiveConfig("func_space", "Spacebar", " "),
            getEffectiveConfig("func_enter", "Enter ⏎", "\n"),
            getEffectiveConfig("func_emoji", "Emoji 😊", "😊"),
            getEffectiveConfig("func_backspace", "Backspace ⌫", ""),
            getEffectiveConfig("func_shift", "Shift ⇧", ""),
            getEffectiveConfig("func_language", "Language 🌐", ""),
            getEffectiveConfig("func_symbols", "123/?#", ""),
            getEffectiveConfig("func_toolbar", "Toolbar ⚡", "")
        )
    }

    val currentKeys = when (selectedKeyCategory) {
        "English (A-Z)" -> alphabetUpperKeys
        "English (a-z)" -> alphabetLowerKeys
        "Numbers (0-9)" -> numberKeys
        "Urdu Keys" -> urduKeys
        "Symbols" -> symbolKeys
        else -> functionalKeys
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CUSTOM KEY EDITOR", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Size, shape, color, position & Unicode for real keyboard", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    TextButton(onClick = { resetAllKeys() }) {
                        Text("RESTORE ALL", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackDeep)
            )
        },
        containerColor = BlackDeep
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Live Interactive Key Testing Playground
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BlackCard,
                border = BorderStroke(1.dp, BlackBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE KEY TESTING PLAYGROUND",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Live IME Synced",
                            color = Color(0xFF4ADE80),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        placeholder = { Text("Tap customized keys below or type to test output...", color = TextMuted) },
                        trailingIcon = {
                            if (testText.isNotEmpty()) {
                                IconButton(onClick = { testText = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        ),
                        singleLine = true
                    )
                }
            }

            // ==================== BORDER VISIBILITY CONTROL CARD ====================
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BlackCard,
                border = BorderStroke(1.dp, if (borderControlMode == "Select Keys") GoldAccent.copy(alpha = 0.6f) else BlackBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BorderStyle,
                                contentDescription = null,
                                tint = if (borderControlMode == "Select Keys") GoldAccent else NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "KEY BORDER VISIBILITY",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // Mode Selector: All Keys vs Select Keys
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(BlackSurface)
                                .padding(2.dp)
                        ) {
                            listOf("All Keys", "Select Keys").forEach { mode ->
                                val isModeSelected = borderControlMode == mode
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isModeSelected) ElectricPurple else Color.Transparent)
                                        .clickable {
                                            borderControlMode = mode
                                            if (mode == "All Keys") selectedKeyIdsForBorder.clear()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = mode,
                                        color = if (isModeSelected) Color.White else TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = if (isModeSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (borderControlMode == "All Keys") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { setBordersForAll(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (areAllBordersEnabled) Color(0xFF16A34A) else BlackSurface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (areAllBordersEnabled) Color(0xFF22C55E) else BlackBorder),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Borders ON (All)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }

                            Button(
                                onClick = { setBordersForAll(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!areAllBordersEnabled) Color(0xFFDC2626) else BlackSurface
                                ),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (!areAllBordersEnabled) Color(0xFFEF4444) else BlackBorder),
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Borders OFF (All)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }
                    } else {
                        // Select Keys Mode
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tap keys below to select (${selectedKeyIdsForBorder.size} selected)",
                                    color = GoldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (selectedKeyIdsForBorder.isNotEmpty()) {
                                        Text(
                                            text = "Clear",
                                            color = TextMuted,
                                            fontSize = 11.sp,
                                            modifier = Modifier.clickable { selectedKeyIdsForBorder.clear() }
                                        )
                                    }
                                    Text(
                                        text = "Select Category",
                                        color = NeonCyan,
                                        fontSize = 11.sp,
                                        modifier = Modifier.clickable {
                                            currentKeys.forEach { k ->
                                                if (!selectedKeyIdsForBorder.contains(k.id)) {
                                                    selectedKeyIdsForBorder.add(k.id)
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { setBordersForSelectedKeys(true) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp),
                                    enabled = selectedKeyIdsForBorder.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF16A34A),
                                        disabledContainerColor = BlackSurface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selectedKeyIdsForBorder.isNotEmpty()) Color(0xFF22C55E) else BlackBorder),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Turn ON (${selectedKeyIdsForBorder.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                }

                                Button(
                                    onClick = { setBordersForSelectedKeys(false) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp),
                                    enabled = selectedKeyIdsForBorder.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFDC2626),
                                        disabledContainerColor = BlackSurface
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selectedKeyIdsForBorder.isNotEmpty()) Color(0xFFEF4444) else BlackBorder),
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Turn OFF (${selectedKeyIdsForBorder.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Category Selector
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("English (A-Z)", "English (a-z)", "Numbers (0-9)", "Urdu Keys", "Symbols", "Functional Keys")) { cat ->
                    val isSelected = cat == selectedKeyCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedKeyCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricPurple,
                            selectedLabelColor = Color.White,
                            containerColor = BlackCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) ElectricPurple else BlackBorder
                        )
                    )
                }
            }

            // Info Banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BlackSurface,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (borderControlMode == "Select Keys")
                            "Select Keys Mode: Tap keys to select/unselect for Border ON/OFF. Long press to open full key editor."
                        else
                            "Tap any key below to customize its label, output, background, border, audio, or shape.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Keys Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (selectedKeyCategory == "Functional Keys") 2 else if (selectedKeyCategory == "Symbols") 6 else 5),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(currentKeys) { keyConfig ->
                    val isOverridden = savedOverrides.containsKey(keyConfig.id) ||
                            savedOverrides.containsKey("key_${keyConfig.id}") ||
                            savedOverrides.containsKey(keyConfig.id.removePrefix("key_"))

                    val isKeySelectedForBorder = selectedKeyIdsForBorder.contains(keyConfig.id)
                    val effectiveBorderEnabled = keyConfig.borderEnabled ?: preferences.areKeyBordersEnabled

                    val keyBg = if (keyConfig.customBgColor != null) Color(keyConfig.customBgColor!!) else if (isOverridden) ElectricPurple.copy(alpha = 0.25f) else BlackCard
                    val keyTxtColor = if (keyConfig.customTextColor != null) Color(keyConfig.customTextColor!!) else TextPrimary

                    val shapeRadius = when (keyConfig.shape) {
                        "rounded" -> 16.dp
                        "squircle" -> 10.dp
                        "pill" -> 24.dp
                        "sharp" -> 2.dp
                        "circle" -> 32.dp
                        else -> 10.dp
                    }

                    val cardBorder = when {
                        borderControlMode == "Select Keys" && isKeySelectedForBorder -> BorderStroke(2.dp, GoldAccent)
                        !effectiveBorderEnabled -> BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f))
                        keyConfig.customBorderColor != null -> BorderStroke(1.dp, Color(keyConfig.customBorderColor!!))
                        isOverridden -> BorderStroke(1.dp, NeonCyan)
                        else -> BorderStroke(1.dp, BlackBorder)
                    }

                    Surface(
                        shape = RoundedCornerShape(shapeRadius),
                        color = keyBg,
                        border = cardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .combinedClickable(
                                onClick = {
                                    if (borderControlMode == "Select Keys") {
                                        if (isKeySelectedForBorder) {
                                            selectedKeyIdsForBorder.remove(keyConfig.id)
                                        } else {
                                            selectedKeyIdsForBorder.add(keyConfig.id)
                                        }
                                    } else {
                                        editingKey = keyConfig
                                    }
                                },
                                onLongClick = {
                                    editingKey = keyConfig
                                }
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = keyConfig.customLabel,
                                    color = keyTxtColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (borderControlMode == "Select Keys" && isKeySelectedForBorder) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(GoldAccent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                                    }
                                } else if (isOverridden) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(NeonCyan)
                                    )
                                }
                            }
                            Text(
                                text = "→ ${keyConfig.customOutput.replace("\n", "⏎")}",
                                color = if (isOverridden) NeonCyan else TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (effectiveBorderEnabled) Color(0xFF4ADE80) else Color(0xFFF87171))
                                )
                                Text(
                                    text = if (effectiveBorderEnabled) "Border ON" else "Border OFF",
                                    color = if (effectiveBorderEnabled) Color(0xFF4ADE80) else Color(0xFFF87171),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal to customize selected key
    editingKey?.let { keyConfig ->
        var labelInput by remember { mutableStateOf(keyConfig.customLabel) }
        var outputInput by remember { mutableStateOf(keyConfig.customOutput) }
        var longPressInput by remember { mutableStateOf(keyConfig.customLongPress) }
        var selectedBgColor by remember { mutableStateOf(keyConfig.customBgColor) }
        var selectedBorderColor by remember { mutableStateOf(keyConfig.customBorderColor) }
        var borderEnabledState by remember(keyConfig) { mutableStateOf(keyConfig.borderEnabled ?: preferences.areKeyBordersEnabled) }
        var selectedTextColor by remember { mutableStateOf(keyConfig.customTextColor) }
        var keyWeight by remember { mutableFloatStateOf(keyConfig.sizeWeight) }
        var keyShapeStyle by remember { mutableStateOf(keyConfig.shape) }

        var galleryImageUri by remember { mutableStateOf(keyConfig.galleryImagePath) }
        var imageAlpha by remember { mutableFloatStateOf(keyConfig.imageAlpha) }
        var imageScale by remember { mutableFloatStateOf(keyConfig.imageScale) }
        var imageOffsetX by remember { mutableFloatStateOf(keyConfig.imageOffsetX) }
        var imageOffsetY by remember { mutableFloatStateOf(keyConfig.imageOffsetY) }
        var imageFitMode by remember { mutableStateOf(keyConfig.imageFitMode) }
        var targetScope by remember(keyConfig) { mutableStateOf(keyConfig.targetScope) }
        var targetStyles by remember(keyConfig) { mutableStateOf(keyConfig.targetStyles) }

        // Undo / Redo history tracking for this key editing session
        val undoStack = remember { mutableStateListOf<KeyCustomConfig>() }
        val redoStack = remember { mutableStateListOf<KeyCustomConfig>() }

        fun snapshotCurrent() = keyConfig.copy(
            customLabel = labelInput,
            customOutput = outputInput,
            customLongPress = longPressInput,
            customBgColor = selectedBgColor,
            customBorderColor = selectedBorderColor,
            customTextColor = selectedTextColor,
            sizeWeight = keyWeight,
            shape = keyShapeStyle,
            galleryImagePath = galleryImageUri,
            imageAlpha = imageAlpha,
            imageScale = imageScale,
            imageOffsetX = imageOffsetX,
            imageOffsetY = imageOffsetY,
            imageFitMode = imageFitMode,
            targetScope = targetScope,
            targetStyles = targetStyles,
            borderEnabled = borderEnabledState
        )

        val imagePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                try {
                    undoStack.add(snapshotCurrent())
                    redoStack.clear()
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val dir = File(context.filesDir, "key_backgrounds").apply { mkdirs() }
                    val cleanId = keyConfig.id.replace(Regex("[^a-zA-Z0-9_]"), "_")
                    val destFile = File(dir, "key_${cleanId}.png")
                    val outputStream = FileOutputStream(destFile)
                    inputStream?.copyTo(outputStream)
                    inputStream?.close()
                    outputStream.close()
                    galleryImageUri = destFile.absolutePath
                    Toast.makeText(context, "Key background image selected!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to load image: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val isOverridden = savedOverrides.containsKey(keyConfig.id) ||
                savedOverrides.containsKey("key_${keyConfig.id}") ||
                savedOverrides.containsKey(keyConfig.id.removePrefix("key_"))

        // Determine which row this key belongs to for position moving
        val rowInfo = remember(keyConfig.id) {
            val raw = keyConfig.id.lowercase().removePrefix("key_")
            when {
                KeyboardLayoutHelper.qwertyRow1.contains(raw) -> "row1"
                KeyboardLayoutHelper.qwertyRow2.contains(raw) -> "row2"
                KeyboardLayoutHelper.qwertyRow3.contains(raw) -> "row3"
                else -> null
            }
        }

        AlertDialog(
            onDismissRequest = { editingKey = null },
            title = {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Customize: ${keyConfig.defaultLabel}", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Undo button
                            IconButton(
                                onClick = {
                                    if (undoStack.isNotEmpty()) {
                                        val prev = undoStack.removeAt(undoStack.lastIndex)
                                        redoStack.add(snapshotCurrent())
                                        labelInput = prev.customLabel
                                        outputInput = prev.customOutput
                                        selectedBgColor = prev.customBgColor
                                        selectedBorderColor = prev.customBorderColor
                                        selectedTextColor = prev.customTextColor
                                        keyWeight = prev.sizeWeight
                                        keyShapeStyle = prev.shape
                                        galleryImageUri = prev.galleryImagePath
                                        imageAlpha = prev.imageAlpha
                                        imageScale = prev.imageScale
                                        imageOffsetX = prev.imageOffsetX
                                        imageOffsetY = prev.imageOffsetY
                                        imageFitMode = prev.imageFitMode
                                        targetScope = prev.targetScope
                                        targetStyles = prev.targetStyles
                                        borderEnabledState = prev.borderEnabled ?: preferences.areKeyBordersEnabled
                                    }
                                },
                                enabled = undoStack.isNotEmpty(),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Undo, contentDescription = "Undo", tint = if (undoStack.isNotEmpty()) NeonCyan else TextMuted, modifier = Modifier.size(16.dp))
                            }

                            // Redo button
                            IconButton(
                                onClick = {
                                    if (redoStack.isNotEmpty()) {
                                        val next = redoStack.removeAt(redoStack.lastIndex)
                                        undoStack.add(snapshotCurrent())
                                        labelInput = next.customLabel
                                        outputInput = next.customOutput
                                        selectedBgColor = next.customBgColor
                                        selectedBorderColor = next.customBorderColor
                                        selectedTextColor = next.customTextColor
                                        keyWeight = next.sizeWeight
                                        keyShapeStyle = next.shape
                                        galleryImageUri = next.galleryImagePath
                                        imageAlpha = next.imageAlpha
                                        imageScale = next.imageScale
                                        imageOffsetX = next.imageOffsetX
                                        imageOffsetY = next.imageOffsetY
                                        imageFitMode = next.imageFitMode
                                        targetScope = next.targetScope
                                        targetStyles = next.targetStyles
                                        borderEnabledState = next.borderEnabled ?: preferences.areKeyBordersEnabled
                                    }
                                },
                                enabled = redoStack.isNotEmpty(),
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Redo, contentDescription = "Redo", tint = if (redoStack.isNotEmpty()) NeonCyan else TextMuted, modifier = Modifier.size(16.dp))
                            }

                            if (isOverridden) {
                                TextButton(
                                    onClick = {
                                        resetSingleKey(keyConfig.id)
                                        editingKey = null
                                    },
                                    contentPadding = PaddingValues(horizontal = 4.dp)
                                ) {
                                    Text("Reset", color = GoldAccent, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Display Label
                    item {
                        Text("Key Display Label:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = labelInput,
                            onValueChange = { labelInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = BlackBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = BlackSurface,
                                unfocusedContainerColor = BlackSurface
                            ),
                            singleLine = true
                        )
                    }

                    // Tapped Output
                    item {
                        Text("Tapped Output (Text / Unicode / Symbol):", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = outputInput,
                            onValueChange = { outputInput = it },
                            placeholder = { Text("What gets typed on tap...", color = TextMuted) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = BlackBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = BlackSurface,
                                unfocusedContainerColor = BlackSurface
                            )
                        )
                    }

                    // Quick Unicode presets to paste
                    item {
                        Text("Quick Unicode / Symbol Shortcuts:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("★", "✦", "❤️", "ツ", "✓", "⚡", "∞", "Ꮥ", "ɠ", "𓆩♡𓆪", "🔥", "✨", "🌸", "👑", "💎")) { sym ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BlackSurface,
                                    border = BorderStroke(1.dp, BlackBorder),
                                    modifier = Modifier.clickable {
                                        outputInput = sym
                                        labelInput = sym
                                    }
                                ) {
                                    Text(sym, color = NeonCyan, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }

                    // --- INDEPENDENT KEY LETTER/TEXT COLOR (PART 5A) ---
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF141322),
                            border = BorderStroke(1.dp, if (selectedTextColor != null) NeonCyan else BlackBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Key Letter / Text Color", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    if (selectedTextColor != null) {
                                        TextButton(
                                            onClick = { selectedTextColor = null },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Reset to Auto", color = NeonCyan, fontSize = 10.sp)
                                        }
                                    }
                                }
                                Text("Independent color specifically for this key's letter/symbol.", color = TextSecondary, fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = BlackSurface,
                                            border = BorderStroke(1.dp, if (selectedTextColor == null) NeonCyan else BlackBorder),
                                            modifier = Modifier.clickable { selectedTextColor = null }
                                        ) {
                                            Text("Auto", color = if (selectedTextColor == null) NeonCyan else TextMuted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    }
                                    items(listOf(
                                        0xFFFFFFFFL, 0xFF00E5FFL, 0xFFA855F7L, 0xFFEC4899L,
                                        0xFFFACC15L, 0xFF22C55EL, 0xFFF97316L, 0xFFEF4444L,
                                        0xFF38BDF8L, 0xFF84CC16L, 0xFFE0E7FFL, 0xFF000000L
                                    )) { hex ->
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(hex))
                                                .border(
                                                    BorderStroke(if (selectedTextColor == hex) 2.dp else 1.dp, if (selectedTextColor == hex) NeonCyan else Color.White.copy(alpha = 0.2f)),
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .clickable { selectedTextColor = hex }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // --- GALLERY BACKGROUND FOR THIS SPECIFIC KEY WITH ZOOM, PAN, FIT/FILL (PART 5B) ---
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF141322),
                            border = BorderStroke(1.dp, if (galleryImageUri != null) NeonCyan else BlackBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Key Gallery Background Image", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    if (galleryImageUri != null) {
                                        TextButton(
                                            onClick = { galleryImageUri = null },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Remove Image", color = Color(0xFFEF4444), fontSize = 10.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                if (galleryImageUri != null) {
                                    // Interactive Live Key Preview with Zoom & Offset applied
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(68.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (selectedBgColor != null) Color(selectedBgColor!!) else BlackCard)
                                                .border(BorderStroke(1.5.dp, if (selectedBorderColor != null) Color(selectedBorderColor!!) else NeonCyan), RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = File(galleryImageUri!!),
                                                contentDescription = "Key Background Preview",
                                                contentScale = if (imageFitMode == "fit") androidx.compose.ui.layout.ContentScale.Fit else androidx.compose.ui.layout.ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .alpha(imageAlpha)
                                                    .offset(x = imageOffsetX.dp, y = imageOffsetY.dp)
                                            )
                                            Text(
                                                text = labelInput.ifBlank { keyConfig.defaultLabel },
                                                color = if (selectedTextColor != null) Color(selectedTextColor!!) else Color.White,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Fit Mode:", color = TextSecondary, fontSize = 10.sp)
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = if (imageFitMode == "fill") ElectricPurple else BlackSurface,
                                                        border = BorderStroke(1.dp, if (imageFitMode == "fill") NeonCyan else BlackBorder),
                                                        modifier = Modifier.clickable { imageFitMode = "fill" }
                                                    ) {
                                                        Text("Fill / Crop", color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = if (imageFitMode == "fit") ElectricPurple else BlackSurface,
                                                        border = BorderStroke(1.dp, if (imageFitMode == "fit") NeonCyan else BlackBorder),
                                                        modifier = Modifier.clickable { imageFitMode = "fit" }
                                                    ) {
                                                        Text("Fit Inside", color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Zoom / Scale: ${(imageScale * 100).toInt()}%", color = TextSecondary, fontSize = 10.sp)
                                            Slider(
                                                value = imageScale,
                                                onValueChange = { imageScale = it },
                                                valueRange = 0.5f..3.0f,
                                                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Offset X / Y adjustments
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Pan X: ${imageOffsetX.toInt()}dp", color = TextSecondary, fontSize = 10.sp)
                                            Slider(
                                                value = imageOffsetX,
                                                onValueChange = { imageOffsetX = it },
                                                valueRange = -50f..50f,
                                                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Pan Y: ${imageOffsetY.toInt()}dp", color = TextSecondary, fontSize = 10.sp)
                                            Slider(
                                                value = imageOffsetY,
                                                onValueChange = { imageOffsetY = it },
                                                valueRange = -50f..50f,
                                                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Transparency: ${(imageAlpha * 100).toInt()}%", color = TextSecondary, fontSize = 10.sp)
                                        TextButton(
                                            onClick = {
                                                imageScale = 1.0f
                                                imageOffsetX = 0f
                                                imageOffsetY = 0f
                                                imageAlpha = 1.0f
                                                imageFitMode = "fill"
                                            },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Reset Adjustments", color = GoldAccent, fontSize = 10.sp)
                                        }
                                    }
                                    Slider(
                                        value = imageAlpha,
                                        onValueChange = { imageAlpha = it },
                                        valueRange = 0.1f..1.0f,
                                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }

                                Button(
                                    onClick = { imagePickerLauncher.launch("image/*") },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26243A)),
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (galleryImageUri == null) "Select Key Background from Gallery" else "Change Gallery Image",
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Key Size / Width Weight
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Key Width Size: ${String.format("%.1fx", keyWeight)}", color = TextSecondary, fontSize = 11.sp)
                            if (keyWeight != 1.0f) {
                                TextButton(
                                    onClick = { keyWeight = 1.0f },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Reset Size", color = NeonCyan, fontSize = 10.sp)
                                }
                            }
                        }
                        Slider(
                            value = keyWeight,
                            onValueChange = { keyWeight = it },
                            valueRange = 0.6f..2.0f,
                            steps = 7,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                        )
                    }

                    // Key Shape Style
                    item {
                        Text("Key Shape Style:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("default" to "Default", "rounded" to "Rounded", "squircle" to "Squircle", "pill" to "Pill", "sharp" to "Sharp", "circle" to "Circle")) { (styleKey, styleName) ->
                                val isSel = keyShapeStyle == styleKey
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSel) ElectricPurple else BlackSurface,
                                    border = BorderStroke(1.dp, if (isSel) NeonCyan else BlackBorder),
                                    modifier = Modifier.clickable { keyShapeStyle = styleKey }
                                ) {
                                    Text(
                                        text = styleName,
                                        color = if (isSel) Color.White else TextSecondary,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Key Background Color
                    item {
                        Text("Custom Background Color:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BlackSurface,
                                    border = BorderStroke(1.dp, if (selectedBgColor == null) NeonCyan else BlackBorder),
                                    modifier = Modifier.clickable { selectedBgColor = null }
                                ) {
                                    Text("Auto", color = if (selectedBgColor == null) NeonCyan else TextMuted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                                }
                            }
                            items(listOf(0xFF1E1C2BL, 0xFF31103FL, 0xFF0B2F3AL, 0xFF3D1E04L, 0xFF14241AL, 0xFF2A2A2AL, 0xFF4A154BL, 0xFFE11D48L)) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(hex))
                                        .border(BorderStroke(if (selectedBgColor == hex) 2.dp else 1.dp, if (selectedBgColor == hex) NeonCyan else Color.White.copy(alpha = 0.2f)), RoundedCornerShape(6.dp))
                                        .clickable { selectedBgColor = hex }
                                )
                            }
                        }
                    }

                    // Key Border Visibility (ON / OFF)
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF141322),
                            border = BorderStroke(1.dp, if (borderEnabledState) NeonCyan.copy(alpha = 0.5f) else Color(0xFFEF4444).copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Key Border Visibility", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (borderEnabledState) "Border is ON (Visible on Keyboard)" else "Border is OFF (Invisible on Keyboard)",
                                        color = if (borderEnabledState) Color(0xFF4ADE80) else Color(0xFFF87171),
                                        fontSize = 10.sp
                                    )
                                }
                                Switch(
                                    checked = borderEnabledState,
                                    onCheckedChange = { borderEnabledState = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF4ADE80),
                                        checkedTrackColor = Color(0xFF166534),
                                        uncheckedThumbColor = Color(0xFFF87171),
                                        uncheckedTrackColor = Color(0xFF7F1D1D)
                                    )
                                )
                            }
                        }
                    }

                    // Key Border Color
                    item {
                        Text("Custom Border / Glow Color:", color = TextSecondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BlackSurface,
                                    border = BorderStroke(1.dp, if (selectedBorderColor == null) NeonCyan else BlackBorder),
                                    modifier = Modifier.clickable { selectedBorderColor = null }
                                ) {
                                    Text("Auto", color = if (selectedBorderColor == null) NeonCyan else TextMuted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp))
                                }
                            }
                            items(listOf(0xFF00E5FFL, 0xFFA855F7L, 0xFFEC4899L, 0xFFFACC15L, 0xFF22C55EL, 0xFFFFFFFFL, 0xFFEF4444L)) { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(hex))
                                        .border(BorderStroke(if (selectedBorderColor == hex) 2.dp else 1.dp, if (selectedBorderColor == hex) Color.White else Color.Transparent), RoundedCornerShape(6.dp))
                                        .clickable { selectedBorderColor = hex }
                                )
                            }
                        }
                    }

                    // Key Position / Swapping (if key is in Row 1, 2, or 3)
                    if (rowInfo != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BlackSurface,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Move Position in Keyboard:", color = TextSecondary, fontSize = 11.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = {
                                                moveKeyInRow(rowInfo, keyConfig.id, -1)
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262438)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("◀ Move Left", fontSize = 10.sp, color = NeonCyan)
                                        }
                                        Button(
                                            onClick = {
                                                moveKeyInRow(rowInfo, keyConfig.id, 1)
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262438)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Move Right ▶", fontSize = 10.sp, color = NeonCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- TARGET SELECTION: SCOPE & FONT STYLES (IDEA 5) ---
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF16152B),
                            border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Target Scope",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "🎯 APPLY CUSTOMIZATION TO:",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Select target keys and typing styles to receive this customization.",
                                    color = TextSecondary,
                                    fontSize = 10.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Target Key Scope:", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))

                                val scopes = listOf(
                                    "current" to "Current Key",
                                    "all_upper" to "All English Capital Letters (A–Z)",
                                    "all_lower" to "All English Small Letters (a–z)",
                                    "all_digits" to "All Digits (0–9)",
                                    "all_urdu" to "All Urdu Characters",
                                    "all_func" to "All Functional Keys",
                                    "all_keys" to "All Keyboard Keys"
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    scopes.forEach { (scId, scLabel) ->
                                        val isSel = targetScope == scId
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSel) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                            border = BorderStroke(1.dp, if (isSel) NeonCyan else BlackBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { targetScope = scId }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSel,
                                                    onClick = { targetScope = scId },
                                                    colors = RadioButtonDefaults.colors(
                                                        selectedColor = NeonCyan,
                                                        unselectedColor = TextMuted
                                                    ),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = scLabel,
                                                    color = if (isSel) Color.White else TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Target Font Styles:", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))

                                val fontStyleOptions = listOf(
                                    "all" to "All Styles (63+ Styles)",
                                    "active" to "Active Style Only (${preferences.activeFontStyleId})",
                                    "normal" to "Normal / Default Style Only"
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    fontStyleOptions.forEach { (fsId, fsLabel) ->
                                        val isSel = (fsId == "all" && (targetStyles == "all" || targetStyles.isBlank())) ||
                                                (fsId == "active" && (targetStyles == "active" || targetStyles == preferences.activeFontStyleId)) ||
                                                (fsId == "normal" && targetStyles == "normal")
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSel) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                            border = BorderStroke(1.dp, if (isSel) NeonCyan else BlackBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    targetStyles = if (fsId == "active") preferences.activeFontStyleId else fsId
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSel,
                                                    onClick = {
                                                        targetStyles = if (fsId == "active") preferences.activeFontStyleId else fsId
                                                    },
                                                    colors = RadioButtonDefaults.colors(
                                                        selectedColor = NeonCyan,
                                                        unselectedColor = TextMuted
                                                    ),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = fsLabel,
                                                    color = if (isSel) Color.White else TextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val updated = keyConfig.copy(
                                customLabel = labelInput.ifBlank { keyConfig.defaultLabel },
                                customOutput = outputInput.ifBlank { keyConfig.defaultOutput },
                                customLongPress = longPressInput,
                                customBgColor = selectedBgColor,
                                customBorderColor = selectedBorderColor,
                                customTextColor = selectedTextColor,
                                sizeWeight = keyWeight,
                                shape = keyShapeStyle,
                                galleryImagePath = galleryImageUri,
                                imageAlpha = imageAlpha,
                                imageScale = imageScale,
                                imageOffsetX = imageOffsetX,
                                imageOffsetY = imageOffsetY,
                                imageFitMode = imageFitMode,
                                targetScope = targetScope,
                                targetStyles = targetStyles,
                                borderEnabled = borderEnabledState
                            )
                            saveOverride(updated)
                            editingKey = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("APPLY & SAVE", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = {
                        resetSingleKey(keyConfig.id)
                        editingKey = null
                    }) {
                        Text("RESTORE DEFAULT", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                    TextButton(onClick = { editingKey = null }) {
                        Text("CANCEL", color = TextSecondary)
                    }
                }
            },
            containerColor = BlackCard
        )
    }
}
