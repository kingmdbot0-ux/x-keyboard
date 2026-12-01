package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.CustomCollectionItem
import com.example.data.repository.CustomCollectionRepository
import com.example.data.repository.CustomFontModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCustomCollectionScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val repo = remember { CustomCollectionRepository(context) }
    var itemsList by remember { mutableStateOf(repo.getItems()) }
    var customFonts by remember { mutableStateOf(repo.getCustomFonts()) }

    var topTabIndex by remember { mutableStateOf(0) } // 0 = Items, 1 = Font Creator, 2 = Backup & Restore

    val categories = remember { listOf("All") + repo.defaultCategories }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog state for Single Item
    var showItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<CustomCollectionItem?>(null) }
    var itemTitle by remember { mutableStateOf("") }
    var itemContent by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf(repo.defaultCategories.first()) }
    var itemNotes by remember { mutableStateOf("") }

    // Dialog state for Bulk Import
    var showBulkDialog by remember { mutableStateOf(false) }
    var bulkText by remember { mutableStateOf("") }
    var bulkCategory by remember { mutableStateOf(repo.defaultCategories.first()) }

    // Dialog state for Font Creator
    var showFontDialog by remember { mutableStateOf(false) }
    var editingFont by remember { mutableStateOf<CustomFontModel?>(null) }
    var fontName by remember { mutableStateOf("") }
    var fontPreview by remember { mutableStateOf("") }
    val upperMapState = remember { mutableStateMapOf<Char, String>() }
    val lowerMapState = remember { mutableStateMapOf<Char, String>() }

    fun openNewFontDialog() {
        editingFont = null
        fontName = ""
        fontPreview = ""
        upperMapState.clear()
        lowerMapState.clear()
        ('A'..'Z').forEach { ch ->
            upperMapState[ch] = ""
            lowerMapState[ch.lowercaseChar()] = ""
        }
        showFontDialog = true
    }

    fun openEditFontDialog(font: CustomFontModel) {
        editingFont = font
        fontName = font.name
        fontPreview = font.previewText
        upperMapState.clear()
        lowerMapState.clear()
        ('A'..'Z').forEachIndexed { idx, ch ->
            upperMapState[ch] = if (idx in font.uppercaseList.indices) font.uppercaseList[idx] else ""
            lowerMapState[ch.lowercaseChar()] = if (idx in font.lowercaseList.indices) font.lowercaseList[idx] else ""
        }
        showFontDialog = true
    }

    fun openAddItemDialog() {
        editingItem = null
        itemTitle = ""
        itemContent = ""
        itemCategory = repo.defaultCategories.first()
        itemNotes = ""
        showItemDialog = true
    }

    fun openEditItemDialog(item: CustomCollectionItem) {
        editingItem = item
        itemTitle = item.title
        itemContent = item.content
        itemCategory = item.category
        itemNotes = item.notes
        showItemDialog = true
    }

    fun saveItem() {
        if (itemContent.isBlank()) {
            Toast.makeText(context, "Content cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }
        val item = CustomCollectionItem(
            id = editingItem?.id ?: "item_${System.currentTimeMillis()}",
            title = itemTitle.ifBlank { "Custom Symbol" },
            content = itemContent,
            category = itemCategory,
            notes = itemNotes
        )
        repo.saveItem(item)
        itemsList = repo.getItems()
        showItemDialog = false
        Toast.makeText(context, if (editingItem != null) "Item Updated!" else "Saved to Custom Library!", Toast.LENGTH_SHORT).show()
    }

    fun saveCustomFont() {
        if (fontName.isBlank()) {
            Toast.makeText(context, "Please enter a font name", Toast.LENGTH_SHORT).show()
            return
        }
        val uList = ('A'..'Z').map { ch -> upperMapState[ch]?.ifBlank { ch.toString() } ?: ch.toString() }
        val lList = ('a'..'z').map { ch -> lowerMapState[ch]?.ifBlank { ch.toString() } ?: ch.toString() }

        val font = CustomFontModel(
            id = editingFont?.id ?: "custom_font_${System.currentTimeMillis()}",
            name = fontName,
            previewText = fontPreview.ifBlank { "${uList.take(3).joinToString(" ")}" },
            uppercaseList = uList,
            lowercaseList = lList
        )
        repo.saveCustomFont(font)
        customFonts = repo.getCustomFonts()
        showFontDialog = false
        Toast.makeText(context, "Custom Font Saved! Immediately available in X-KEYBOARD.", Toast.LENGTH_LONG).show()
    }

    val filteredItems = remember(itemsList, selectedCategory, searchQuery) {
        val base = if (selectedCategory == "All") itemsList else itemsList.filter { it.category == selectedCategory }
        if (searchQuery.isBlank()) base else base.filter { it.title.contains(searchQuery, true) || it.content.contains(searchQuery, true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MY CUSTOM LIBRARY", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Add Your Own Fonts, Characters & Symbols", color = NeonCyan, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    if (topTabIndex == 0) {
                        IconButton(onClick = { showBulkDialog = true }) {
                            Icon(Icons.Default.PostAdd, contentDescription = "Bulk Paste", tint = NeonCyan)
                        }
                        IconButton(onClick = { openAddItemDialog() }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item", tint = ElectricPurple)
                        }
                    } else if (topTabIndex == 1) {
                        IconButton(onClick = { openNewFontDialog() }) {
                            Icon(Icons.Default.Add, contentDescription = "New Font", tint = NeonCyan)
                        }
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
            // Main Top Tabs
            TabRow(
                selectedTabIndex = topTabIndex,
                containerColor = BlackCard,
                contentColor = ElectricPurple
            ) {
                Tab(
                    selected = topTabIndex == 0,
                    onClick = { topTabIndex = 0 },
                    text = { Text("Custom Items", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = topTabIndex == 1,
                    onClick = { topTabIndex = 1 },
                    text = { Text("Font Creator", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = topTabIndex == 2,
                    onClick = { topTabIndex = 2 },
                    text = { Text("Backup & Restore", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }

            when (topTabIndex) {
                0 -> {
                    // TAB 0: CUSTOM ITEMS
                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search custom items...", fontSize = 12.sp, color = TextMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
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

                    // Category Filter
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(categories) { cat ->
                            val isSelected = cat == selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricPurple,
                                    selectedLabelColor = Color.White,
                                    containerColor = BlackCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No Custom Items Found", color = TextSecondary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Tap + above to add custom characters, emoji combos or designs.", color = TextMuted, fontSize = 13.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BlackCard,
                                    border = BorderStroke(1.dp, BlackBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text(item.category, color = NeonCyan, fontSize = 10.sp)
                                            }

                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(item.content))
                                                        Toast.makeText(context, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = Color.White, modifier = Modifier.size(16.dp))
                                                }

                                                IconButton(
                                                    onClick = { openEditItemDialog(item) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                                }

                                                IconButton(
                                                    onClick = {
                                                        repo.deleteItem(item.id)
                                                        itemsList = repo.getItems()
                                                        Toast.makeText(context, "Item Deleted", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonPink, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = BlackSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = item.content,
                                                color = TextPrimary,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }

                                        if (item.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(item.notes, color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: CUSTOM FONT CREATOR (A–Z)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BlackCard,
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("CUSTOM FONT CREATOR", color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Create full A–Z custom styles. Each letter can accept a full Unicode character, combining mark, or custom sequence. Automatically active inside X-KEYBOARD!",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { openNewFontDialog() },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, tint = BlackDeep, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Create New Custom Font", color = BlackDeep, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        items(customFonts) { font ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BlackCard,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(font.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Text("26 Letters Mapped • Active in Keyboard", color = NeonCyan, fontSize = 10.sp)
                                        }

                                        Row {
                                            IconButton(
                                                onClick = { openEditFontDialog(font) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                            }

                                            IconButton(
                                                onClick = {
                                                    repo.deleteCustomFont(font.id)
                                                    customFonts = repo.getCustomFonts()
                                                    Toast.makeText(context, "Font Deleted", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonPink, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BlackSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = font.previewText,
                                            color = TextPrimary,
                                            fontSize = 15.sp,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 2: BACKUP & RESTORE
                    var restoreJson by remember { mutableStateOf("") }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BlackCard,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("EXPORT & BACKUP", color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Export your entire custom library (custom fonts, emojis, characters, symbols) as a UTF-8 JSON backup.",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            val backup = repo.exportBackupJson()
                                            clipboardManager.setText(AnnotatedString(backup))
                                            Toast.makeText(context, "Backup JSON Copied to Clipboard!", Toast.LENGTH_LONG).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = BlackDeep, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Copy Backup to Clipboard", color = BlackDeep, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BlackCard,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("RESTORE BACKUP", color = ElectricPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Paste a previously exported backup JSON string below to restore all your custom fonts, emojis, and characters.",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = restoreJson,
                                        onValueChange = { restoreJson = it },
                                        placeholder = { Text("Paste JSON backup here...", color = TextMuted, fontSize = 11.sp) },
                                        modifier = Modifier.fillMaxWidth().height(120.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ElectricPurple,
                                            unfocusedBorderColor = BlackBorder,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedContainerColor = BlackSurface,
                                            unfocusedContainerColor = BlackSurface
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = {
                                            if (restoreJson.isNotBlank()) {
                                                val success = repo.importBackupJson(restoreJson)
                                                if (success) {
                                                    itemsList = repo.getItems()
                                                    customFonts = repo.getCustomFonts()
                                                    restoreJson = ""
                                                    Toast.makeText(context, "Backup Restored Successfully!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "Invalid JSON Backup format", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                                    ) {
                                        Icon(Icons.Default.Restore, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Restore Custom Library", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG: ADD/EDIT SINGLE ITEM
    if (showItemDialog) {
        AlertDialog(
            onDismissRequest = { showItemDialog = false },
            title = {
                Text(
                    text = if (editingItem != null) "Edit Custom Item" else "Add Custom Character / Sequence",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = itemTitle,
                        onValueChange = { itemTitle = it },
                        label = { Text("Title / Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )

                    OutlinedTextField(
                        value = itemContent,
                        onValueChange = { itemContent = it },
                        label = { Text("Unicode / Emoji / Symbol / Sequence") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )

                    Text("Category:", color = TextSecondary, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(repo.defaultCategories) { cat ->
                            val isSelected = cat == itemCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { itemCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricPurple,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = itemNotes,
                        onValueChange = { itemNotes = it },
                        label = { Text("Optional Notes / Meaning") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { saveItem() },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Text("SAVE", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showItemDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }

    // DIALOG: BULK PASTE IMPORT
    if (showBulkDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            title = {
                Text("Bulk Paste Characters / Sequences", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste a list of characters or sequences separated by space or newlines:", color = TextSecondary, fontSize = 11.sp)
                    OutlinedTextField(
                        value = bulkText,
                        onValueChange = { bulkText = it },
                        placeholder = { Text("e.g. 𐙚 𓆩♡𓆪 ᥫ᭡ ⋆˚࿔", color = TextMuted, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )

                    Text("Assign Category:", color = TextSecondary, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(repo.defaultCategories) { cat ->
                            val isSelected = cat == bulkCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = { bulkCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan,
                                    selectedLabelColor = BlackDeep
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val tokens = bulkText.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                        if (tokens.isNotEmpty()) {
                            tokens.forEachIndexed { idx, token ->
                                repo.saveItem(
                                    CustomCollectionItem(
                                        id = "bulk_${System.currentTimeMillis()}_$idx",
                                        title = "Symbol $token",
                                        content = token,
                                        category = bulkCategory
                                    )
                                )
                            }
                            itemsList = repo.getItems()
                            showBulkDialog = false
                            bulkText = ""
                            Toast.makeText(context, "Imported ${tokens.size} items!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("IMPORT ALL", fontWeight = FontWeight.Bold, color = BlackDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }

    // DIALOG: 26-LETTER CUSTOM FONT CREATOR
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = {
                Text(
                    text = if (editingFont != null) "Edit Custom Font" else "Create Custom A–Z Font",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 450.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = fontName,
                        onValueChange = { fontName = it },
                        label = { Text("Font Name") },
                        modifier = Modifier.fillMaxWidth(),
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

                    OutlinedTextField(
                        value = fontPreview,
                        onValueChange = { fontPreview = it },
                        label = { Text("Preview Sample Text") },
                        modifier = Modifier.fillMaxWidth(),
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

                    Text("Letter Mappings (Full Unicode strings allowed per letter):", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(('A'..'Z').toList()) { letter ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("$letter:", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                                OutlinedTextField(
                                    value = upperMapState[letter] ?: "",
                                    onValueChange = { upperMapState[letter] = it },
                                    placeholder = { Text("Map $letter", fontSize = 11.sp, color = TextMuted) },
                                    modifier = Modifier.weight(1f).height(48.dp),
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

                                val lower = letter.lowercaseChar()
                                Text("$lower:", color = ElectricPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                                OutlinedTextField(
                                    value = lowerMapState[lower] ?: "",
                                    onValueChange = { lowerMapState[lower] = it },
                                    placeholder = { Text("Map $lower", fontSize = 11.sp, color = TextMuted) },
                                    modifier = Modifier.weight(1f).height(48.dp),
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
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { saveCustomFont() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("SAVE FONT", fontWeight = FontWeight.Bold, color = BlackDeep)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }
}
