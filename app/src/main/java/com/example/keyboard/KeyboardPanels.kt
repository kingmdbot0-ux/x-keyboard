package com.example.keyboard

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.*
import kotlinx.coroutines.launch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ClipboardRepository
import com.example.data.repository.CompleteUnicodeRepository
import com.example.data.repository.FontRepository
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.LetterVariationsRepository
import com.example.data.repository.ThemeRepository
import com.example.data.repository.OfflineAiEngine
import com.example.data.repository.RewriteMode
import com.example.data.repository.CustomCollectionRepository
import com.example.data.repository.CustomCollectionItem
import com.example.data.repository.CustomFontModel
import com.example.data.model.KeyboardTheme

/**
 * Complete Unicode Panel implementing all 20+ requested categories and official Unicode blocks
 * with search, filtering, and dedicated advanced formatting marks.
 */
@Composable
fun CompleteUnicodePanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectChar: (String) -> Unit,
    onBack: () -> Unit
) {
    val categoriesMap = remember { CompleteUnicodeRepository.getAllCategories() }
    val categoryNames = remember { listOf("All") + categoriesMap.keys.toList() + listOf("Formatting (Advanced)") }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val displayedChars = remember(selectedCategory, searchQuery) {
        if (selectedCategory == "Formatting (Advanced)") {
            emptyList()
        } else {
            val baseList = if (selectedCategory == "All") {
                categoriesMap.values.flatten().distinct()
            } else {
                categoriesMap[selectedCategory] ?: emptyList()
            }
            if (searchQuery.isBlank()) {
                baseList
            } else {
                baseList.filter { it.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header with Back button and Category row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(34.dp)
                    .padding(end = 6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categoryNames) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                cat,
                                fontSize = 11.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (selectedCategory == "Formatting (Advanced)") {
            // Advanced formatting marks section with clear explanations
            Text(
                text = "USEFUL FORMATTING MARKS (ZWNJ, ZWJ, LTR, RTL, KASHIDA)",
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(CompleteUnicodeRepository.advancedFormattingMarks) { mark ->
                    Surface(
                        onClick = { onSelectChar(mark.symbol) },
                        shape = RoundedCornerShape(8.dp),
                        color = keyBgColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mark.label,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mark.description,
                                    color = keyTextColor.copy(alpha = 0.7f),
                                    fontSize = 10.sp
                                )
                            }
                            Button(
                                onClick = { onSelectChar(mark.symbol) },
                                shape = RoundedCornerShape(6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor.copy(alpha = 0.3f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("Insert", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        } else {
            // Character Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(48.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(displayedChars) { char ->
                    Surface(
                        onClick = { onSelectChar(char) },
                        shape = RoundedCornerShape(8.dp),
                        color = keyBgColor.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                color = keyTextColor,
                                fontSize = if (char.length > 2) 13.sp else 17.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Language Selection Panel
 * Allows instant multilingual switching directly inside the active keyboard.
 */
@Composable
fun LanguagePickerPanel(
    activeLanguage: String,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectLanguage: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SELECT LANGUAGE",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("Done", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(KeyboardLayoutHelper.supportedLanguages) { lang ->
                val isSelected = lang.code == activeLanguage
                Surface(
                    onClick = { onSelectLanguage(lang.code) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) accentColor.copy(alpha = 0.25f) else keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = lang.name,
                                color = if (isSelected) accentColor else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = lang.nativeName,
                                color = keyTextColor.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active",
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Clipboard Manager
 * View copied items, pin, and paste directly into active input connection.
 */
@Composable
fun InKeyboardClipboardPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectText: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardRepo = remember { ClipboardRepository(context) }
    var records by remember { mutableStateOf(clipboardRepo.getRecords()) }

    // History stack for in-keyboard Undo and Redo operations
    val undoStack = remember { mutableStateListOf<List<com.example.data.model.ClipboardRecord>>() }
    val redoStack = remember { mutableStateListOf<List<com.example.data.model.ClipboardRecord>>() }

    fun applyRecordsWithHistory(newRecords: List<com.example.data.model.ClipboardRecord>) {
        undoStack.add(records)
        redoStack.clear()
        records = newRecords
        clipboardRepo.replaceRecords(newRecords)
    }

    fun handleUndo() {
        if (undoStack.isNotEmpty()) {
            val previousState = undoStack.removeAt(undoStack.lastIndex)
            redoStack.add(records)
            records = previousState
            clipboardRepo.replaceRecords(previousState)
        }
    }

    fun handleRedo() {
        if (redoStack.isNotEmpty()) {
            val nextState = redoStack.removeAt(redoStack.lastIndex)
            undoStack.add(records)
            records = nextState
            clipboardRepo.replaceRecords(nextState)
        }
    }

    LaunchedEffect(Unit) {
        clipboardRepo.captureSystemClipboard(context)
        records = clipboardRepo.getRecords()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ContentPaste,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CLIPBOARD",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // In-keyboard Undo, Redo, Clear All, and ABC actions
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // UNDO BUTTON
                IconButton(
                    onClick = { handleUndo() },
                    enabled = undoStack.isNotEmpty(),
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Undo,
                        contentDescription = "Undo",
                        tint = if (undoStack.isNotEmpty()) accentColor else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // REDO BUTTON
                IconButton(
                    onClick = { handleRedo() },
                    enabled = redoStack.isNotEmpty(),
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Redo,
                        contentDescription = "Redo",
                        tint = if (redoStack.isNotEmpty()) accentColor else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (records.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            val pinnedOnly = records.filter { it.isPinned }
                            applyRecordsWithHistory(pinnedOnly)
                        },
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text("Clear", fontSize = 11.sp, color = Color(0xFFEF4444))
                    }
                }

                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.height(30.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clipboard is empty\nCopied text will appear here",
                    color = keyTextColor.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(records, key = { it.id }) { clip ->
                    Surface(
                        onClick = { onSelectText(clip.text) },
                        shape = RoundedCornerShape(8.dp),
                        color = keyBgColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, if (clip.isPinned) accentColor else Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = clip.text,
                                color = Color.White,
                                fontSize = 13.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )

                            // Item Actions: Pin / Unpin and Delete
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (clip.isPinned) {
                                    // UNPIN BUTTON
                                    IconButton(
                                        onClick = {
                                            val updated = records.map {
                                                if (it.id == clip.id) it.copy(isPinned = false) else it
                                            }
                                            applyRecordsWithHistory(updated)
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = "Unpin",
                                            tint = accentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    // PIN BUTTON
                                    IconButton(
                                        onClick = {
                                            val updated = records.map {
                                                if (it.id == clip.id) it.copy(isPinned = true) else it
                                            }
                                            applyRecordsWithHistory(updated)
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PushPin,
                                            contentDescription = "Pin",
                                            tint = keyTextColor.copy(alpha = 0.45f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // DELETE BUTTON
                                IconButton(
                                    onClick = {
                                        val updated = records.filterNot { it.id == clip.id }
                                        applyRecordsWithHistory(updated)
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF4444).copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Quick Settings Panel
 * Change vibration, sound, number row, and theme without leaving the current app.
 */
@Composable
fun InKeyboardSettingsPanel(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onBack: () -> Unit
) {
    var vibrationEnabled by remember { mutableStateOf(preferences.isVibrationEnabled) }
    var soundEnabled by remember { mutableStateOf(preferences.isSoundEnabled) }
    var numberRowEnabled by remember { mutableStateOf(preferences.isNumberRowEnabled) }
    var autoCapEnabled by remember { mutableStateOf(preferences.isAutoCapitalizationEnabled) }
    var autoTextColor by remember { mutableStateOf(preferences.isAutoTextColorEnabled) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "QUICK KEYBOARD SETTINGS",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("Done", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Haptic Feedback (Vibration)", color = Color.White, fontSize = 13.sp)
                            Switch(
                                checked = vibrationEnabled,
                                onCheckedChange = {
                                    vibrationEnabled = it
                                    preferences.isVibrationEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Key Press Sound", color = Color.White, fontSize = 13.sp)
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = {
                                    soundEnabled = it
                                    preferences.isSoundEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Top Number Row", color = Color.White, fontSize = 13.sp)
                            Switch(
                                checked = numberRowEnabled,
                                onCheckedChange = {
                                    numberRowEnabled = it
                                    preferences.isNumberRowEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Auto-Capitalization", color = Color.White, fontSize = 13.sp)
                            Switch(
                                checked = autoCapEnabled,
                                onCheckedChange = {
                                    autoCapEnabled = it
                                    preferences.isAutoCapitalizationEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("System Theme Contrast", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Adapts text & controls automatically to phone Dark/Light mode", color = Color.LightGray, fontSize = 10.sp)
                            }
                            Icon(
                                imageVector = Icons.Default.BrightnessAuto,
                                contentDescription = "System Theme Contrast",
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Automatic Text Color", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Adapts text color to prevent invisible keys", color = Color.LightGray, fontSize = 10.sp)
                            }
                            Switch(
                                checked = autoTextColor,
                                onCheckedChange = {
                                    autoTextColor = it
                                    preferences.isAutoTextColorEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Direct In-Keyboard Name & Text Designer Studio.
 * Allows typing name, generating hundreds of stylish variations, and one-tap insertion.
 */
@Composable
fun InKeyboardNameDesignerPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertDesign: (String) -> Unit,
    onBack: () -> Unit
) {
    var inputName by remember { mutableStateOf("Mr X") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember {
        listOf(
            "All",
            "Unicode Designs",
            "Small Encoded",
            "Hearts & Flowers",
            "Gaming & Bio",
            "Decorative",
            "Mr X Originals"
        )
    }

    val allDesigns = remember(inputName) {
        com.example.data.repository.NameDesignerEngine.generateAllDesigns(inputName)
    }

    val filtered = remember(allDesigns, selectedCategory) {
        if (selectedCategory == "All") {
            allDesigns
        } else {
            allDesigns.filter { it.category == selectedCategory }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header with Back button and input field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(34.dp)
                    .padding(end = 4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("← ABC", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = inputName,
                onValueChange = { inputName = it },
                placeholder = { Text("Enter name to style...", fontSize = 11.sp, color = keyTextColor.copy(alpha = 0.5f)) },
                singleLine = true,
                trailingIcon = {
                    if (inputName.isNotEmpty()) {
                        IconButton(onClick = { inputName = "" }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = keyTextColor.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = keyTextColor.copy(alpha = 0.2f),
                    focusedTextColor = keyTextColor,
                    unfocusedTextColor = keyTextColor,
                    focusedContainerColor = keyBgColor.copy(alpha = 0.8f),
                    unfocusedContainerColor = keyBgColor.copy(alpha = 0.8f)
                )
            )
        }

        // Category Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Surface(
                    onClick = { selectedCategory = cat },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) accentColor else keyBgColor.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else keyTextColor,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Results
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(filtered, key = { it.id }) { design ->
                Surface(
                    onClick = {
                        onInsertDesign(design.styledText)
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = design.styleTitle,
                                color = accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = design.styledText,
                                color = keyTextColor,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = accentColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Text(
                                text = "INSERT",
                                color = accentColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * PART 4: In-Keyboard EDITING Panel
 * Allows selecting any letter (A–Z uppercase/lowercase, or Urdu characters)
 * to view and directly insert all available variations from the complete font and Unicode library.
 */
@Composable
fun InKeyboardEditingPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertVariation: (String) -> Unit,
    onBack: () -> Unit
) {
    var scriptMode by remember { mutableIntStateOf(0) } // 0 = English, 1 = Urdu, 2 = 123 Numbers
    var isUppercase by remember { mutableStateOf(true) }
    var selectedEnglishLetter by remember { mutableStateOf('A') }
    var selectedUrduLetter by remember { mutableStateOf("ت") }
    var selectedDigit by remember { mutableStateOf('1') }

    val englishList = if (isUppercase) LetterVariationsRepository.englishAlphabetUpper else LetterVariationsRepository.englishAlphabetLower
    val urduList = LetterVariationsRepository.urduAlphabet
    val digitsList = LetterVariationsRepository.digitsList

    val currentVariations = remember(scriptMode, isUppercase, selectedEnglishLetter, selectedUrduLetter, selectedDigit) {
        when (scriptMode) {
            1 -> LetterVariationsRepository.getUrduVariations(selectedUrduLetter)
            2 -> LetterVariationsRepository.getNumberVariations(selectedDigit)
            else -> LetterVariationsRepository.getEnglishVariations(if (isUppercase) selectedEnglishLetter.uppercaseChar() else selectedEnglishLetter.lowercaseChar())
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top control bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(32.dp)
                    .padding(end = 4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            // Script toggle: English vs Urdu vs 123
            FilterChip(
                selected = scriptMode == 0,
                onClick = { scriptMode = 0 },
                label = { Text("A–Z", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.padding(end = 3.dp)
            )

            FilterChip(
                selected = scriptMode == 1,
                onClick = { scriptMode = 1 },
                label = { Text("اردو", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.padding(end = 3.dp)
            )

            FilterChip(
                selected = scriptMode == 2,
                onClick = { scriptMode = 2 },
                label = { Text("123", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.padding(end = 3.dp)
            )

            if (scriptMode == 0) {
                // Case toggle
                Surface(
                    onClick = { isUppercase = !isUppercase },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.height(30.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isUppercase) "AA" else "aa",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Horizontal selection row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (scriptMode) {
                1 -> {
                    items(urduList) { letter ->
                        val isSelected = letter == selectedUrduLetter
                        Surface(
                            onClick = { selectedUrduLetter = letter },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) accentColor else keyBgColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .width(38.dp)
                                .height(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    color = if (isSelected) Color.White else keyTextColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                2 -> {
                    items(digitsList) { digit ->
                        val isSelected = digit == selectedDigit
                        Surface(
                            onClick = { selectedDigit = digit },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) accentColor else keyBgColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .width(36.dp)
                                .height(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit.toString(),
                                    color = if (isSelected) Color.White else keyTextColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                else -> {
                    items(englishList) { letter ->
                        val isSelected = letter.uppercaseChar() == selectedEnglishLetter.uppercaseChar()
                        Surface(
                            onClick = { selectedEnglishLetter = letter },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) accentColor else keyBgColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)),
                            modifier = Modifier
                                .width(36.dp)
                                .height(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter.toString(),
                                    color = if (isSelected) Color.White else keyTextColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        val subtitle = when (scriptMode) {
            1 -> "حروف کی تمام اشکال و خطوط (ٹچ کر کے درج کریں):"
            2 -> "ALL 123 STYLED VARIATIONS OF NUMBER '$selectedDigit' (TAP TO INSERT):"
            else -> "ALL STYLED VARIATIONS OF '${if (isUppercase) selectedEnglishLetter.uppercaseChar() else selectedEnglishLetter.lowercaseChar()}' (TAP TO INSERT):"
        }

        Text(
            text = subtitle,
            color = accentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )

        // Grid of variations for the selected letter
        LazyVerticalGrid(
            columns = GridCells.Adaptive(48.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(currentVariations) { variation ->
                Surface(
                    onClick = { onInsertVariation(variation) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.height(44.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = variation,
                            color = keyTextColor,
                            fontSize = if (variation.length > 2) 14.sp else 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Text Editing & Cursor Navigation Panel
 */
@Composable
fun InKeyboardTextEditingPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onMoveCursor: (Int) -> Unit,
    onSelectAll: () -> Unit,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onDelete: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("TEXT EDITING & CURSOR CONTROL", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("Done", fontSize = 11.sp, color = Color.White)
            }
        }

        // Action row 1: Select All, Cut, Copy, Paste, Undo, Redo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = onSelectAll,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.weight(1f).height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Select All", fontSize = 11.sp, color = Color.White)
            }
            Button(
                onClick = onCut,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.weight(0.8f).height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Cut", fontSize = 11.sp, color = Color.White)
            }
            Button(
                onClick = onCopy,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.weight(0.8f).height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Copy", fontSize = 11.sp, color = Color.White)
            }
            Button(
                onClick = onPaste,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, accentColor),
                modifier = Modifier.weight(0.8f).height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Paste", fontSize = 11.sp, color = accentColor, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Action row 2: Undo, Redo, Home, End, Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = onUndo,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Undo, contentDescription = "Undo", tint = keyTextColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Undo", fontSize = 11.sp, color = keyTextColor)
                }
            }
            Button(
                onClick = onRedo,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                modifier = Modifier.weight(1f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Redo, contentDescription = "Redo", tint = keyTextColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Redo", fontSize = 11.sp, color = keyTextColor)
                }
            }
            Button(
                onClick = { onMoveCursor(-1000) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                modifier = Modifier.weight(0.9f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Home", fontSize = 11.sp, color = keyTextColor)
            }
            Button(
                onClick = { onMoveCursor(1000) },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = keyBgColor),
                modifier = Modifier.weight(0.9f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("End", fontSize = 11.sp, color = keyTextColor)
            }
            Button(
                onClick = onDelete,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626).copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, Color(0xFFDC2626)),
                modifier = Modifier.weight(0.9f).height(36.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // D-Pad Arrow Navigation
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = { onMoveCursor(-50) },
                    modifier = Modifier.size(46.dp).background(keyBgColor, RoundedCornerShape(10.dp)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = accentColor, modifier = Modifier.size(28.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    IconButton(
                        onClick = { onMoveCursor(-1) },
                        modifier = Modifier.size(46.dp).background(keyBgColor, RoundedCornerShape(10.dp)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Left", tint = accentColor, modifier = Modifier.size(28.dp))
                    }
                    IconButton(
                        onClick = { onMoveCursor(1) },
                        modifier = Modifier.size(46.dp).background(keyBgColor, RoundedCornerShape(10.dp)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    ) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Right", tint = accentColor, modifier = Modifier.size(28.dp))
                    }
                }
                IconButton(
                    onClick = { onMoveCursor(50) },
                    modifier = Modifier.size(46.dp).background(keyBgColor, RoundedCornerShape(10.dp)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = accentColor, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

/**
 * In-Keyboard Live Theme Switcher
 */
@Composable
fun InKeyboardThemesPanel(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onThemeSelected: (KeyboardTheme) -> Unit,
    onBack: () -> Unit
) {
    val themes = remember { themeRepository.getAllThemes() }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("SWITCH THEME (INSTANT LIVE PREVIEW)", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("Done", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(themes) { th ->
                val isSelected = th.id == preferences.activeThemeId
                Surface(
                    onClick = {
                        preferences.activeThemeId = th.id
                        onThemeSelected(th)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = Color(th.bgPrimaryColor),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) Color(th.accentColor) else Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.height(54.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(th.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(th.category, color = Color(th.accentColor), fontSize = 10.sp)
                        }
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Active", tint = Color(th.accentColor), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Translator Tool
 */
@Composable
fun InKeyboardTranslatePanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertText: (String) -> Unit,
    onBack: () -> Unit
) {
    var sourceText by remember { mutableStateOf("") }
    var sourceLang by remember { mutableStateOf("English") }
    var targetLang by remember { mutableStateOf("Urdu") }
    // VIP FIX: real translation state (MyMemory free API) — panel used to only
    // insert 9 hardcoded phrases and never translated the typed text.
    var translatedText by remember { mutableStateOf("") }
    var translateStatus by remember { mutableStateOf("") }
    val langCodes = mapOf(
        "English" to "en", "Urdu" to "ur", "Arabic" to "ar", "Hindi" to "hi",
        "Spanish" to "es", "French" to "fr", "Turkish" to "tr", "Pashto" to "ps"
    )

    val languages = listOf("English", "Urdu", "Arabic", "Hindi", "Spanish", "French", "Turkish", "Pashto")

    // Common instant phrase translations dictionary
    val phrases = listOf(
        "Hello / سلام" to "السلام علیکم",
        "How are you? / آپ کیسے ہیں؟" to "آپ کیسے ہیں؟",
        "Thank you! / شکریہ" to "بہت بہت شکریہ!",
        "Welcome! / خوش آمدید" to "خوش آمدید!",
        "Good morning / صبح بخیر" to "صبح بخیر!",
        "Good night / شب بخیر" to "شب بخیر!",
        "I love X-Keyboard" to "مجھے ایکس کی بورڈ بہت پسند ہے",
        "Type without limits" to "حدود کے بغیر ٹائپ کریں",
        "Have a great day!" to "آپ کا دن اچھا گزرے!"
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("IN-KEYBOARD TRANSLATOR", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = keyBgColor) {
                Text("$sourceLang → $targetLang", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
            IconButton(
                onClick = {
                    val tmp = sourceLang
                    sourceLang = targetLang
                    targetLang = tmp
                },
                modifier = Modifier.size(30.dp)
            ) {
                Icon(Icons.Default.SwapHoriz, contentDescription = "Swap", tint = accentColor)
            }
        }

        OutlinedTextField(
            value = sourceText,
            onValueChange = { sourceText = it },
            placeholder = { Text("Type phrase or tap quick template below...", fontSize = 11.sp, color = keyTextColor.copy(alpha = 0.5f)) },
            modifier = Modifier.fillMaxWidth().height(42.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedContainerColor = keyBgColor.copy(alpha = 0.8f),
                unfocusedContainerColor = keyBgColor.copy(alpha = 0.8f)
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        // VIP FIX: TRANSLATE button — translates the typed text for real via the
        // free keyless MyMemory API; on network failure it says so and the quick
        // phrases below remain as the offline fallback.
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = {
                    val text = sourceText.trim()
                    if (text.isEmpty()) {
                        translateStatus = "Pehle upar text likhein"
                    } else {
                        translateStatus = "Translating..."
                        val src = langCodes[sourceLang] ?: "en"
                        val tgt = langCodes[targetLang] ?: "ur"
                        kotlin.concurrent.thread {
                            var result: String? = null
                            try {
                                val q = java.net.URLEncoder.encode(text, "UTF-8")
                                val url = java.net.URL("https://api.mymemory.translated.net/get?q=$q&langpair=$src|$tgt")
                                val conn = url.openConnection() as java.net.HttpURLConnection
                                conn.connectTimeout = 8000
                                conn.readTimeout = 8000
                                val body = conn.inputStream.bufferedReader().readText()
                                val json = org.json.JSONObject(body)
                                val translated = json.optJSONObject("responseData")?.optString("translatedText", "") ?: ""
                                if (translated.isNotBlank()) result = translated
                            } catch (_: Exception) {
                                result = null
                            }
                            val finalResult = result
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                if (finalResult != null) {
                                    translatedText = finalResult
                                    translateStatus = "Tap result to insert"
                                } else {
                                    translateStatus = "Offline — neeche quick phrases use karein"
                                }
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(32.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("TRANSLATE", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            if (translateStatus.isNotEmpty()) {
                Text(translateStatus, color = keyTextColor.copy(alpha = 0.8f), fontSize = 10.sp)
            }
        }

        if (translatedText.isNotEmpty()) {
            Surface(
                onClick = { onInsertText(translatedText) },
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Text(
                    translatedText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }

        Text("QUICK TRANSLATED PHRASES (TAP TO INSERT):", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 6.dp)
        ) {
            items(phrases) { (label, translated) ->
                Surface(
                    onClick = { onInsertText(translated) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp)
                        Text(translated, color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard GIF & Meme Browser Panel
 */
@Composable
fun InKeyboardGifBrowserPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertGif: (String) -> Unit,
    onBack: () -> Unit
) {
    val gifCategories = listOf("All", "Reaction", "Love", "Gaming", "Cyber", "Funny", "Fire", "Dance")
    var selectedCat by remember { mutableStateOf("All") }

    val gifs = listOf(
        "✨ Type Without Limits 🚀" to "Cyber",
        "🔥 Mr X Super Fire 🔥" to "Fire",
        "💖 Sending Pure Love 💖" to "Love",
        "👑 Crown Monarch Victory 👑" to "Gaming",
        "🤣 Ultimate Laugh Reaction 😂" to "Funny",
        "⚡️ Venom Cyber Strike ⚡️" to "Cyber",
        "💃 Epic Victory Dance 🕺" to "Dance",
        "👏 Standing Ovation 👏" to "Reaction",
        "💀 Mind Blown Skull 💀" to "Reaction",
        "🎮 GG Well Played 🎮" to "Gaming",
        "❤️‍🔥 Passionate Fire Love ❤️‍🔥" to "Love",
        "⭐ Superstar Aura ⭐" to "Reaction"
    )

    val filtered = if (selectedCat == "All") gifs else gifs.filter { it.second == selectedCat }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("GIF & REACTION BROWSER", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyRow(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(gifCategories) { cat ->
                val isSelected = selectedCat == cat
                Surface(
                    onClick = { selectedCat = cat },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) accentColor else keyBgColor,
                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f))
                ) {
                    Text(cat, color = if (isSelected) Color.White else keyTextColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(filtered) { (text, tag) ->
                Surface(
                    onClick = { onInsertGif(text) },
                    shape = RoundedCornerShape(10.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.height(50.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
                        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Stickers Panel
 */
@Composable
fun InKeyboardStickersPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertSticker: (String) -> Unit,
    onBack: () -> Unit
) {
    val stickers = listOf(
        "𓆩♡𓆪", "𐙚", "ᥫ᭡🌷", "⋆˚࿔💌", "୨୧🫶🏻", "𓂃🌻", "꒰ঌ💗໒꒱",
        "˚₊‧꒰ა 𐙚 ໒꒱‧₊˚", "ᯓ★🧸", "⋆｡˚ ☁︎ ˚｡⋆", "𓍢ִ໋🌷͙֒ ✧˚ ༘ ⋆｡♡˚",
        "˗ˏˋ ★ ˎˊ˗", "𐙚₊˚⊹♡", "✧˚ ༘ ⋆｡♡˚", "✨🦋✨", "👑💎", "🖤🥀", "⚡️🚀",
        "亗 ＭＲ Ｘ 亗", "꧁༺MR X༻꧂", "★彡[KING]彡★", "⚡️VENOM⚡️", "👑 QUEEN 👑"
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("STICKERS & AESTHETIC BADGES", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(72.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(stickers) { sticker ->
                Surface(
                    onClick = { onInsertSticker(sticker) },
                    shape = RoundedCornerShape(10.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.height(52.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(4.dp), contentAlignment = Alignment.Center) {
                        Text(sticker, color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard Height & Resize Adjustment Panel
 */
@Composable
fun InKeyboardResizePanel(
    preferences: KeyboardPreferences,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onHeightChanged: (Int) -> Unit,
    onBack: () -> Unit
) {
    var heightDp by remember { mutableStateOf(preferences.keyboardHeightDp) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("KEYBOARD RESIZE & SCALE", color = accentColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("Save", fontSize = 11.sp, color = Color.White)
            }
        }

        Text("Current Height: ${heightDp}dp", color = Color.White, fontSize = 13.sp)

        Slider(
            value = heightDp.toFloat(),
            onValueChange = {
                val newH = it.toInt()
                heightDp = newH
                preferences.keyboardHeightDp = newH
                onHeightChanged(newH)
            },
            valueRange = 200f..380f,
            steps = 14,
            colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Compact" to 220, "Normal" to 260, "Tall" to 290, "Extra Tall" to 330).forEach { (label, h) ->
                Button(
                    onClick = {
                        heightDp = h
                        preferences.keyboardHeightDp = h
                        onHeightChanged(h)
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (heightDp == h) accentColor else keyBgColor),
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(label, fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}

/**
 * In-Keyboard Features Launcher Grid (Quick Launcher for all 15 Features)
 */
@Composable
fun InKeyboardMoreFeaturesGrid(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    isFloating: Boolean,
    onFeatureSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val items = listOf(
        Triple("unicode_explorer", "Glyph Explorer", Icons.Default.Category),
        Triple("control_center", "Control Center", Icons.Default.Tune),
        Triple("macro_studio", "Macro Studio", Icons.Default.PlayArrow),
        Triple("scenes", "Scenes", Icons.Default.Brightness4),
        Triple("editing", "Editing A–Z", Icons.Default.Edit),
        Triple("custom_lib", "Custom Library", Icons.Default.CollectionsBookmark),
        Triple("text_edit", "Text Cursor", Icons.Default.VerticalAlignTop),
        Triple("themes", "Themes", Icons.Default.Palette),
        Triple("floating", if (isFloating) "Dock Keyboard" else "Floating", Icons.Default.OpenInNew),
        Triple("gif", "GIF Reactions", Icons.Default.Animation),
        Triple("stickers", "Stickers", Icons.Default.Mood),
        Triple("autofill", "Autofill", Icons.Default.Lock),
        Triple("resize", "Resize", Icons.Default.Height),
        Triple("clipboard", "Clipboard", Icons.Default.ContentPaste),
        Triple("unicode", "Unicode", Icons.Default.Language),
        Triple("fonts", "Fonts Bar", Icons.Default.FormatSize),
        Triple("designer", "Bio Designer", Icons.Default.AutoFixHigh)
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("X-KEYBOARD TOOLS & FEATURES", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(30.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(items) { (id, title, icon) ->
                Surface(
                    onClick = { onFeatureSelected(id) },
                    shape = RoundedCornerShape(10.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.height(56.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(title, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard AI Name Studio & Stylizer (MR X ❤️)
 * Exclusively dedicated to Name Editing, Bio Decoration, and Artistic Names.
 * Strict user-supplied API key policy: zero preloaded keys, default field empty.
 * Works 100% offline via local engine, or with user-provided Gemini/Groq/OpenRouter keys.
 */
@Composable
fun InKeyboardAiNameEditorPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertText: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { KeyboardPreferences(context) }
    val coroutineScope = rememberCoroutineScope()

    var inputName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("VIP King") }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Offline Generator, 1 = Online AI Key & Connect, 2 = Decorative Borders

    var generatedNames by remember { mutableStateOf<List<String>>(emptyList()) }
    var connectionStatus by remember { mutableStateOf<String?>(null) }
    var isTestingConnection by remember { mutableStateOf(false) }
    var userKeyInput by remember { mutableStateOf(prefs.userApiKey) }
    var selectedProvider by remember { mutableStateOf(prefs.aiProvider) }

    val categories = remember {
        listOf("VIP King", "Aesthetic", "Gaming/Clan", "Urdu/Arabic", "Hearts & Love", "Hacker", "Neon", "Cyberpunk", "Minimal")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI NAME STUDIO • MR X", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = accentColor,
            modifier = Modifier.height(32.dp)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Offline Studio", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 0) accentColor else keyTextColor)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("API Connect", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 1) accentColor else keyTextColor)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text("Border Styles", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 2) accentColor else keyTextColor)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (selectedTab) {
            0 -> {
                // Tab 0: Offline Name Generator (100% Offline, Instant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        placeholder = { Text("Enter name (e.g. MR X, Alex, Buland)", fontSize = 10.sp, color = keyTextColor.copy(alpha = 0.5f)) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val target = if (inputName.isBlank()) "MR X" else inputName.trim()
                            val designs = com.example.data.repository.NameDesignerEngine.generateAllDesigns(target)
                            generatedNames = designs.map { it.styledText }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier.height(46.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Text("Stylize", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Category chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            onClick = {
                                selectedCategory = cat
                                val target = if (inputName.isBlank()) "MR X" else inputName.trim()
                                val designs = com.example.data.repository.NameDesignerEngine.generateAllDesigns(target)
                                generatedNames = designs.map { it.styledText }
                            },
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) accentColor else keyBgColor,
                            border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.12f))
                        ) {
                            Text(cat, color = if (isSelected) Color.White else keyTextColor, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (generatedNames.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Type any name above and tap Stylize for 500+ artistic variations", color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(generatedNames) { styled ->
                            Surface(
                                onClick = {
                                    onInsertText(styled)
                                    onBack()
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = keyBgColor.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth().height(44.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(styled, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text("TAP TO INSERT", color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Tab 1: API Connect (Strict user-supplied API key policy, default empty)
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF141320),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "🔒 STRICT ZERO-STORAGE API POLICY\nDefault key is empty. No preloaded or hardcoded keys. Your key is saved locally in private SharedPreferences only.",
                                color = Color.Gray,
                                fontSize = 9.sp,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }

                    item {
                        // Provider selector
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Gemini", "Groq", "OpenRouter").forEach { prov ->
                                val isSelected = selectedProvider == prov
                                Surface(
                                    onClick = {
                                        selectedProvider = prov
                                        prefs.aiProvider = prov
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) accentColor else keyBgColor,
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.12f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(prov, color = if (isSelected) Color.White else keyTextColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = userKeyInput,
                            onValueChange = { userKeyInput = it },
                            placeholder = { Text("Enter your personal $selectedProvider API key", fontSize = 10.sp, color = keyTextColor.copy(alpha = 0.5f)) },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        isTestingConnection = true
                                        val (ok, msg) = com.example.data.repository.AiNameEditorEngine.testConnection(selectedProvider, userKeyInput)
                                        connectionStatus = msg
                                        if (ok) {
                                            prefs.userApiKey = userKeyInput
                                            prefs.aiProvider = selectedProvider
                                        }
                                        isTestingConnection = false
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                                modifier = Modifier.weight(1f).height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(if (isTestingConnection) "Testing..." else "Test & Connect", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    prefs.userApiKey = userKeyInput
                                    prefs.aiProvider = selectedProvider
                                    connectionStatus = "API key saved locally."
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A283B)),
                                modifier = Modifier.weight(1f).height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Save Key", fontSize = 10.sp, color = Color.White)
                            }

                            Button(
                                onClick = {
                                    userKeyInput = ""
                                    prefs.userApiKey = ""
                                    connectionStatus = "API key cleared."
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F1B22)),
                                modifier = Modifier.weight(1f).height(34.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Clear Key", fontSize = 10.sp, color = Color(0xFFFF5252))
                            }
                        }
                    }

                    if (connectionStatus != null) {
                        item {
                            Text(connectionStatus ?: "", color = Color(0xFF00E5FF), fontSize = 10.sp, modifier = Modifier.padding(2.dp))
                        }
                    }
                }
            }

            2 -> {
                // Tab 2: Master Decorative Borders & Frames
                val borders = remember {
                    listOf(
                        "⎯꯭᪳𝆺𝅥⃝", "✯⤹⎯꯭ 𝆭⸙", "𓂃 ⃝ ⃟᭄ٖ", "༎ࠫ𝆺꯭𝅥", "⎯꯭᪳𓆪⤸",
                        "⃪꯭⃜ 𝅦𝆺𝅥𝆬𓍢ִ໋͙˺", "ࠫ༎", "𝆺𝅥⃝", "⤹⎯꯭", "⃪꯭⃜",
                        "𓍢ִ໋🌷͙֒", "✧˚ ༘ ⋆｡♡˚", "𐙚₊˚⊹♡", "˗ˏˋ ★ ˎˊ˗", "˚₊‧꒰ა 𐙚 ໒꒱‧₊˚"
                    )
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(borders) { b ->
                        Surface(
                            onClick = {
                                onInsertText(b)
                                onBack()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = keyBgColor.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                                Text(b, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Backward-compatible alias for InKeyboardAiNameEditorPanel.
 */
@Composable
fun InKeyboardOfflineAiPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertText: (String) -> Unit,
    onBack: () -> Unit
) {
    InKeyboardAiNameEditorPanel(
        accentColor = accentColor,
        keyBgColor = keyBgColor,
        keyTextColor = keyTextColor,
        onInsertText = onInsertText,
        onBack = onBack
    )
}

/**
 * In-Keyboard "My Custom Library — Add Your Own" Panel
 * Directly available inside the real keyboard with 1-tap insertion into any app!
 */
@Composable
fun InKeyboardCustomLibraryPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertText: (String) -> Unit,
    onSelectFont: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val customRepo = remember { CustomCollectionRepository(context) }
    var itemsList by remember { mutableStateOf(customRepo.getItems()) }
    var customFonts by remember { mutableStateOf(customRepo.getCustomFonts()) }

    val categories = remember {
        listOf("All", "Custom Fonts") + customRepo.defaultCategories
    }
    var selectedCat by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredItems = remember(selectedCat, searchQuery, itemsList) {
        val base = if (selectedCat == "All" || selectedCat == "Custom Fonts") itemsList else itemsList.filter { it.category == selectedCat }
        if (searchQuery.isBlank()) base else base.filter { it.title.contains(searchQuery, true) || it.content.contains(searchQuery, true) }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Custom Characters") }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CollectionsBookmark, contentDescription = "Custom", tint = accentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("MY CUSTOM LIBRARY", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = { showAddDialog = !showAddDialog },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (showAddDialog) Color(0xFFF43F5E) else Color(0xFF2A283B)),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text(if (showAddDialog) "Cancel" else "+ Add Item", fontSize = 10.sp, color = Color.White)
                }
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("ABC", fontSize = 11.sp, color = Color.White)
                }
            }
        }

        if (showAddDialog) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF1B192A),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Custom Characters", "Custom Symbols", "Custom Emojis").forEach { cat ->
                            val isSel = newCategory == cat
                            Surface(
                                onClick = { newCategory = cat },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSel) accentColor else keyBgColor,
                                modifier = Modifier.weight(1f).height(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(cat.replace("Custom ", ""), fontSize = 9.sp, color = if (isSel) Color.White else keyTextColor)
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            placeholder = { Text("Label", fontSize = 9.sp, color = Color.Gray) },
                            modifier = Modifier.weight(1f).height(42.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(6.dp)
                        )
                        OutlinedTextField(
                            value = newContent,
                            onValueChange = { newContent = it },
                            placeholder = { Text("Content/Glyph", fontSize = 9.sp, color = Color.Gray) },
                            modifier = Modifier.weight(1.5f).height(42.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(6.dp)
                        )
                        Button(
                            onClick = {
                                if (newContent.isNotBlank()) {
                                    val title = if (newTitle.isBlank()) newContent.take(5) else newTitle
                                    customRepo.addItem(CustomCollectionItem(title = title, content = newContent, category = newCategory))
                                    itemsList = customRepo.getItems()
                                    newTitle = ""
                                    newContent = ""
                                    showAddDialog = false
                                }
                            },
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier.height(42.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Save", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Category Filter row
        LazyRow(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(categories) { cat ->
                val isSelected = selectedCat == cat
                Surface(
                    onClick = { selectedCat = cat },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) accentColor else keyBgColor,
                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f))
                ) {
                    Text(cat, color = if (isSelected) Color.White else keyTextColor, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }

        if (selectedCat == "Custom Fonts") {
            // Display custom fonts with 1-tap activation
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(customFonts) { cf ->
                    Surface(
                        onClick = {
                            onSelectFont(cf.id)
                            onBack()
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = keyBgColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(cf.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(cf.previewText, color = accentColor, fontSize = 10.sp)
                            }
                            Text("USE FONT", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Display custom items with 1-tap insertion
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(filteredItems) { item ->
                    Surface(
                        onClick = {
                            onInsertText(item.content)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = keyBgColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(item.title, color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.content, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

/**
 * In-Keyboard True Transparent Mode & Glass Keys Panel
 * Controls 0–100% background transparency, key transparency, label opacity,
 * glass effect keys, animated wallpapers, and preset profiles.
 */
@Composable
fun InKeyboardTransparentModePanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { KeyboardPreferences(context) }

    var isTransparent by remember { mutableStateOf(prefs.isTransparentModeEnabled) }
    var bgAlpha by remember { mutableStateOf(prefs.keyboardBackgroundTransparency) }
    var keyAlpha by remember { mutableStateOf(prefs.keyTransparency) }
    var labelAlpha by remember { mutableStateOf(prefs.keyLabelOpacity) }
    var isGlass by remember { mutableStateOf(prefs.isGlassEffectKeys) }
    var activeAnim by remember { mutableStateOf(prefs.animatedWallpaperId) }
    var activeProfile by remember { mutableStateOf(prefs.activeProfileId) }

    val animOptions = remember {
        listOf(
            "None" to "none",
            "Particles" to "neon_particles",
            "Stars" to "starfield",
            "Rain" to "matrix_rain",
            "Flames" to "cyber_flames",
            "Hearts" to "floating_hearts",
            "Galaxy" to "galaxy_swirl"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("TRANSPARENT MODE & GLASS", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("ABC", fontSize = 11.sp, color = Color.White)
                }
            }
        }

        // Master toggle
        item {
            Surface(
                onClick = {
                    isTransparent = !isTransparent
                    prefs.isTransparentModeEnabled = isTransparent
                },
                shape = RoundedCornerShape(8.dp),
                color = if (isTransparent) accentColor.copy(alpha = 0.25f) else keyBgColor,
                border = BorderStroke(1.dp, if (isTransparent) accentColor else Color.White.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Enable Transparent Mode", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("See your underlying apps or wallpaper through keyboard", color = Color.Gray, fontSize = 9.sp)
                    }
                    Switch(
                        checked = isTransparent,
                        onCheckedChange = {
                            isTransparent = it
                            prefs.isTransparentModeEnabled = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                    )
                }
            }
        }

        // Sliders
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF161424), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Background Transparency
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Keyboard BG Opacity", color = Color.White, fontSize = 10.sp)
                    Text("${(bgAlpha * 100).toInt()}%", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = bgAlpha,
                    onValueChange = {
                        bgAlpha = it
                        prefs.keyboardBackgroundTransparency = it
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // Key Transparency
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Key Surface Opacity", color = Color.White, fontSize = 10.sp)
                    Text("${(keyAlpha * 100).toInt()}%", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = keyAlpha,
                    onValueChange = {
                        keyAlpha = it
                        prefs.keyTransparency = it
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // Key Label Opacity
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Label / Font Contrast", color = Color.White, fontSize = 10.sp)
                    Text("${(labelAlpha * 100).toInt()}%", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = labelAlpha,
                    onValueChange = {
                        labelAlpha = it
                        prefs.keyLabelOpacity = it
                    },
                    valueRange = 0.2f..1f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }
        }

        // Glass keys toggle
        item {
            Surface(
                onClick = {
                    isGlass = !isGlass
                    prefs.isGlassEffectKeys = isGlass
                },
                shape = RoundedCornerShape(8.dp),
                color = if (isGlass) accentColor.copy(alpha = 0.2f) else keyBgColor,
                border = BorderStroke(1.dp, if (isGlass) accentColor else Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Frosted Glass Keys", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Smooth translucent border with subtle specular reflection", color = Color.Gray, fontSize = 9.sp)
                    }
                    Switch(
                        checked = isGlass,
                        onCheckedChange = {
                            isGlass = it
                            prefs.isGlassEffectKeys = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                    )
                }
            }
        }

        // Live Animated Wallpapers
        item {
            Text("LIVE ANIMATED WALLPAPERS (CANVAS)", color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            LazyRow(modifier = Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items(animOptions) { (title, id) ->
                    val isSelected = activeAnim == id
                    Surface(
                        onClick = {
                            activeAnim = id
                            prefs.animatedWallpaperId = id
                        },
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) accentColor else keyBgColor,
                        border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(title, color = if (isSelected) Color.White else keyTextColor, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }

        // Reset
        item {
            Button(
                onClick = {
                    prefs.isTransparentModeEnabled = false
                    prefs.keyboardBackgroundTransparency = 0.5f
                    prefs.keyTransparency = 0.3f
                    prefs.keyLabelOpacity = 1.0f
                    prefs.isGlassEffectKeys = true
                    prefs.animatedWallpaperId = "none"
                    isTransparent = false
                    bgAlpha = 0.5f
                    keyAlpha = 0.3f
                    labelAlpha = 1.0f
                    isGlass = true
                    activeAnim = "none"
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF262435)),
                modifier = Modifier.fillMaxWidth().height(32.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("Reset Transparency to Default", fontSize = 10.sp, color = Color.LightGray)
            }
        }
    }
}

/**
 * Functional Android Voice Typing Panel using SpeechRecognizer with
 * English, Urdu, and Pashto language selection and online/offline awareness.
 */
@Composable
fun InKeyboardVoiceTypingPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsertText: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { KeyboardPreferences(context) }

    var isListening by remember { mutableStateOf(false) }
    var recognizedStatus by remember { mutableStateOf("Tap microphone to start speaking...") }
    var speechRecognizer by remember { mutableStateOf<android.speech.SpeechRecognizer?>(null) }
    var selectedLanguage by remember { mutableStateOf(prefs.activeLanguage) }

    val languages = remember {
        listOf(
            "English" to "en-US",
            "اردو" to "ur-PK",
            "پښتو" to "ps-AF"
        )
    }

    fun startListening() {
        try {
            if (!android.speech.SpeechRecognizer.isRecognitionAvailable(context)) {
                recognizedStatus = "Speech recognition is not available on this device"
                return
            }
            speechRecognizer?.destroy()
            val recognizer = android.speech.SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer

            val targetTag = languages.firstOrNull { it.first == selectedLanguage || it.second.startsWith(selectedLanguage) }?.second ?: "en-US"

            val intent = android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE, targetTag)
                putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, targetTag)
                putExtra(android.speech.RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, targetTag)
                putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            }

            recognizer.setRecognitionListener(object : android.speech.RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) {
                    isListening = true
                    recognizedStatus = "Listening ($targetTag)... speak now"
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }
                override fun onError(error: Int) {
                    isListening = false
                    recognizedStatus = "Listening paused (tap mic to speak again)"
                }
                override fun onResults(results: android.os.Bundle?) {
                    isListening = false
                    val matches = results?.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val text = matches[0]
                        recognizedStatus = "Recognized: \"$text\""
                        onInsertText("$text ")
                    }
                }
                override fun onPartialResults(partialResults: android.os.Bundle?) {
                    val matches = partialResults?.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        recognizedStatus = matches[0]
                    }
                }
                override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
            })

            recognizer.startListening(intent)
            isListening = true
            recognizedStatus = "Listening ($targetTag)..."
        } catch (e: Exception) {
            isListening = false
            recognizedStatus = "Audio permission or recognition error"
        }
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        isListening = false
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("X-KEYBOARD VOICE TYPING", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (prefs.isOnlineMode) "● Online" else "● Device Speech",
                    color = if (prefs.isOnlineMode) Color(0xFF00E5FF) else Color.Gray,
                    fontSize = 9.sp
                )
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        // Language selector: English, Urdu, Pashto
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            languages.forEach { (label, tag) ->
                val isSelected = selectedLanguage == label || selectedLanguage == tag.substring(0, 2)
                Surface(
                    onClick = {
                        selectedLanguage = tag.substring(0, 2)
                        prefs.activeLanguage = tag.substring(0, 2)
                        if (isListening) {
                            stopListening()
                            startListening()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) accentColor else keyBgColor,
                    border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.weight(1f).height(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label, color = if (isSelected) Color.White else keyTextColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live listening status text
        Text(
            text = recognizedStatus,
            color = if (isListening) Color(0xFF00E5FF) else Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        // Pulsing Mic Button
        Surface(
            onClick = {
                if (isListening) stopListening() else startListening()
            },
            shape = CircleShape,
            color = if (isListening) Color(0xFFF43F5E) else accentColor,
            border = BorderStroke(2.dp, if (isListening) Color.White else Color(0xFF00E5FF)),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicNone,
                    contentDescription = "Microphone",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Text(
            text = if (isListening) "Tap to pause" else "Tap mic to speak",
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

/**
 * Functional Toolbar Customization Panel
 */
@Composable
fun InKeyboardToolbarCustomizationPanel(
    preferences: KeyboardPreferences,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onBack: () -> Unit
) {
    var isToolbarVisible by remember { mutableStateOf(preferences.isToolbarEnabled) }
    var activeTools by remember { mutableStateOf(preferences.toolbarTools) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("TOOLBAR CUSTOMIZATION", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = {
                        val empty = emptyList<String>()
                        activeTools = empty
                        preferences.toolbarTools = empty
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B151A)),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text("Clear All", fontSize = 9.sp, color = Color(0xFFF43F5E))
                }
                Button(
                    onClick = {
                        preferences.resetToolbarTools()
                        activeTools = preferences.toolbarTools
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333044)),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("Reset", fontSize = 10.sp, color = Color.White)
                }
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("Done", fontSize = 11.sp, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Toggle Toolbar Visibility
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF1E1C2B),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth().height(36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Show Toolbar on Keyboard", color = Color.White, fontSize = 11.sp)
                Switch(
                    checked = isToolbarVisible,
                    onCheckedChange = {
                        isToolbarVisible = it
                        preferences.isToolbarEnabled = it
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Active Shortcuts (${activeTools.size}) — Reorder or Remove:",
            color = Color.LightGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
        ) {
            if (activeTools.isEmpty()) {
                item {
                    Text(
                        "Toolbar is empty. Add shortcuts below.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            } else {
                items(activeTools.size) { index ->
                    val toolId = activeTools[index]
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF262438),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (index > 0) {
                                Text(
                                    "◀",
                                    color = Color(0xFF00E5FF),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 2.dp).clickable {
                                        val mutable = activeTools.toMutableList()
                                        val temp = mutable[index]
                                        mutable[index] = mutable[index - 1]
                                        mutable[index - 1] = temp
                                        activeTools = mutable
                                        preferences.toolbarTools = mutable
                                    }
                                )
                            }
                            Text(
                                text = toolId.replace("_", " ").uppercase(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (index < activeTools.size - 1) {
                                Text(
                                    "▶",
                                    color = Color(0xFF00E5FF),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 2.dp).clickable {
                                        val mutable = activeTools.toMutableList()
                                        val temp = mutable[index]
                                        mutable[index] = mutable[index + 1]
                                        mutable[index + 1] = temp
                                        activeTools = mutable
                                        preferences.toolbarTools = mutable
                                    }
                                )
                            }
                            Text(
                                "✕",
                                color = Color(0xFFF43F5E),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp).clickable {
                                    val updated = activeTools.filterIndexed { i, _ -> i != index }
                                    activeTools = updated
                                    preferences.toolbarTools = updated
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Available to Add:",
            color = Color.LightGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )

        val unselected = KeyboardPreferences.DEFAULT_TOOLBAR_TOOLS.filterNot { activeTools.contains(it) }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
        ) {
            items(unselected) { toolId ->
                Surface(
                    onClick = {
                        val updated = activeTools + toolId
                        activeTools = updated
                        preferences.toolbarTools = updated
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF161522),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.height(32.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("+", color = Color(0xFF22C55E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = toolId.replace("_", " ").uppercase(),
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}


/**
 * FEATURE 50: IN-KEYBOARD UNICODE EXPLORER
 */
@Composable
fun InKeyboardUnicodeExplorerPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsert: (String) -> Unit,
    onBack: () -> Unit
) {
    val groups = listOf(
        "Stars" to listOf("✦", "✧", "★", "☆", "✪", "✫", "✬", "✭", "✮", "✯", "✰", "✵", "✶", "✷", "✨", "💫", "⭐"),
        "Hearts" to listOf("♥", "♡", "❥", "❣", "❦", "❧", "ღ", "დ", "💖", "💗", "💘", "💙", "💛", "💜", "🖤", "🤍"),
        "Arrows" to listOf("➔", "➜", "➝", "➞", "➟", "➠", "➡", "➢", "➣", "➤", "➥", "➦", "➧", "➨", "➲", "🏹", "⟵", "⟶", "⟷"),
        "Currency" to listOf("$", "€", "¥", "£", "₿", "₩", "₹", "₸", "₱", "₴", "֏", "₺", "₫", "₭"),
        "Enclosed" to listOf("①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩", "Ⓐ", "Ⓑ", "Ⓒ", "Ⓓ", "Ⓔ", "Ⓕ"),
        "Runes" to listOf("ᚠ", "ᚡ", "ᚢ", "ᚣ", "ᚤ", "ᚥ", "ᚦ", "ᚧ", "ᚨ", "ᚩ", "ᚪ", "ᚫ", "░", "▒", "▓", "█")
    )
    var selectedGroupIndex by remember { mutableIntStateOf(0) }
    val currentChars = groups[selectedGroupIndex].second

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Category, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("GLYPH EXPLORER", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
            items(groups.indices.toList()) { idx ->
                val isSel = selectedGroupIndex == idx
                Surface(
                    onClick = { selectedGroupIndex = idx },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSel) accentColor else keyBgColor.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, if (isSel) accentColor else Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.height(26.dp)
                ) {
                    Text(
                        text = groups[idx].first,
                        color = if (isSel) Color.White else Color.LightGray,
                        fontSize = 10.sp,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(currentChars) { ch ->
                Surface(
                    onClick = { onInsert(ch) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(ch, fontSize = 18.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * FEATURE 41: IN-KEYBOARD CYBER CONTROL CENTER QUICK TOGGLES
 */
@Composable
fun InKeyboardControlCenterPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    var bubble by remember { mutableStateOf(preferences.is3DBubbleEnabled) }
    var ripple by remember { mutableStateOf(preferences.isWaterRippleEnabled) }
    var galaxy by remember { mutableStateOf(preferences.isGalaxyParticlesEnabled) }
    var neon by remember { mutableStateOf(preferences.isReactiveNeonEnabled) }
    var split by remember { mutableStateOf(preferences.isSplitKeyboardEnabled) }
    var stealth by remember { mutableStateOf(preferences.isInvisibleKeyboardEnabled) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("CYBER CONTROL TOGGLES", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxSize()) {
            item {
                ControlRowItem("3D Bubble Press", "Tactile depth extrusion", bubble, accentColor) {
                    bubble = it
                    preferences.is3DBubbleEnabled = it
                }
            }
            item {
                ControlRowItem("Water Ripple Touch", "Fluid touch impact", ripple, Color(0xFF00E5FF)) {
                    ripple = it
                    preferences.isWaterRippleEnabled = it
                }
            }
            item {
                ControlRowItem("Galaxy Particles", "Cosmic starfield canvas", galaxy, Color(0xFFEC4899)) {
                    galaxy = it
                    preferences.isGalaxyParticlesEnabled = it
                }
            }
            item {
                ControlRowItem("Reactive Neon Glow", "Finger tracking light aura", neon, Color(0xFF3B82F6)) {
                    neon = it
                    preferences.isReactiveNeonEnabled = it
                }
            }
            item {
                ControlRowItem("Split Keyboard Layout", "Dual thumb cluster mode", split, accentColor) {
                    split = it
                    preferences.isSplitKeyboardEnabled = it
                }
            }
            item {
                ControlRowItem("Invisible Stealth Keys", "Hidden labels mode", stealth, Color.Gray) {
                    stealth = it
                    preferences.isInvisibleKeyboardEnabled = it
                }
            }
        }
    }
}

@Composable
private fun ControlRowItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF141322),
        border = BorderStroke(1.dp, if (checked) accentColor.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.Gray, fontSize = 9.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentColor),
                modifier = Modifier.height(28.dp)
            )
        }
    }
}

/**
 * FEATURE 51: IN-KEYBOARD MACRO STUDIO
 */
@Composable
fun InKeyboardMacroStudioPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onInsert: (String) -> Unit,
    onBack: () -> Unit
) {
    val macros = listOf(
        "MR X Tag" to "⚡ [MR X // TYPE WITHOUT LIMITS] ⚡",
        "Aesthetic Line" to "━━━━━━━ ✦ ━━━━━━━",
        "Heartbeat" to "♡ ﮩـﮩﮩ٨ـ🫀ﮩ٨ـﮩﮩ♡",
        "Sparkle Frame" to "✧･ﾟ: *✧･ﾟ:* *:･ﾟ✧*:･ﾟ✧",
        "Urdu Greeting" to "السلام علیکم و رحمۃ اللہ و برکاتہ ✨",
        "English Signature" to "Best regards & have a wonderful day! ❤️",
        "Cyber Code Block" to "```\n// X-KEYBOARD CORE\n```"
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("MACRO STUDIO (ONE-TAP)", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxSize()) {
            items(macros) { (label, expansion) ->
                Surface(
                    onClick = { onInsert(expansion) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(expansion, color = accentColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/**
 * FEATURE 70: IN-KEYBOARD SCENES PRESET SELECTOR
 */
@Composable
fun InKeyboardScenesPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onBack: () -> Unit
) {
    val scenes = listOf(
        "🌙 Night Owl" to "translucent_glass",
        "⚡ Gaming Rush" to "neon_cyan",
        "💻 Code Terminal" to "deep_matrix",
        "📖 Poetry & Urdu" to "gold_luxury"
    )

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Brightness4, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("KEYBOARD SCENES PRESETS", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text("ABC", fontSize = 11.sp, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(scenes) { (label, themeId) ->
                val isSel = preferences.activeThemeId == themeId
                Surface(
                    onClick = { preferences.activeThemeId = themeId },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSel) accentColor.copy(alpha = 0.3f) else keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, if (isSel) accentColor else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.height(52.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(if (isSel) "Active ✓" else "Tap to apply", color = if (isSel) accentColor else Color.Gray, fontSize = 9.sp)
                    }
                }
            }
        }
    }
}



