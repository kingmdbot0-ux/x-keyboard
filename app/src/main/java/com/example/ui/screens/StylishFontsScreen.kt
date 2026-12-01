package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UnicodeFontStyle
import com.example.data.repository.CustomCollectionRepository
import com.example.data.repository.CustomFontModel
import com.example.data.repository.FontRepository
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StylishFontsScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit,
    onOpenVisibilityManager: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val customRepo = remember { CustomCollectionRepository(context) }
    val themeRepo = remember { ThemeRepository(context) }

    var testInputText by remember { mutableStateOf("Type Without Limits") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All Styles") }
    var activeStyleId by remember { mutableStateOf(preferences.activeFontStyleId) }

    // State counters to trigger recomposition when styles are modified/added
    var reloadKey by remember { mutableIntStateOf(0) }
    val allStyles = remember(reloadKey) { FontRepository.getAllStyles(context) }
    val overrides = remember(reloadKey) { customRepo.getStyleOverrides() }

    // Dialog states
    var editingStyle by remember { mutableStateOf<UnicodeFontStyle?>(null) }
    var previewingStyle by remember { mutableStateOf<UnicodeFontStyle?>(null) }
    var showAddStyleDialog by remember { mutableStateOf(false) }

    val categories = listOf(
        "All Styles",
        "Built-in Styles",
        "My Custom Styles",
        "Favorites",
        "Recently Used",
        "Bold",
        "Italic",
        "Gothic",
        "Cursive",
        "Decorative",
        "Signature",
        "Small Letters",
        "Mathematical"
    )

    val filteredStyles = remember(searchQuery, selectedCategory, reloadKey, activeStyleId) {
        allStyles.filter { style ->
            val isCustom = style.category == "Custom Styles" || style.id.startsWith("custom_")
            val isFav = preferences.isStyleFavorite(style.id)
            val matchCat = when (selectedCategory) {
                "All Styles" -> true
                "Built-in Styles" -> !isCustom
                "My Custom Styles" -> isCustom
                "Favorites" -> isFav
                "Recently Used" -> {
                    val recent = preferences.recentlyUsedStylesJson
                    recent.contains("\"${style.id}\"")
                }
                else -> style.category.equals(selectedCategory, ignoreCase = true)
            }
            val matchSearch = searchQuery.isBlank() ||
                    style.name.contains(searchQuery, ignoreCase = true) ||
                    style.category.contains(searchQuery, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("SELECT TYPING STYLE", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${filteredStyles.size} styles • 100% editable character mappings", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    if (onOpenVisibilityManager != null) {
                        IconButton(
                            onClick = onOpenVisibilityManager,
                            modifier = Modifier.padding(end = 4.dp).size(34.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "Manage Font Visibility", tint = NeonCyan)
                        }
                    }

                    // Quick "+ Add Style" button
                    Button(
                        onClick = { showAddStyleDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp).height(34.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ADD STYLE", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
            // Live Test & Convert Box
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
                            text = "LIVE TYPING PREVIEW",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        val activeStyle = remember(activeStyleId, reloadKey) { FontRepository.getStyleById(activeStyleId, context) }
                        Text(
                            text = "Active: ${activeStyle.name}",
                            color = ElectricPurpleLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = testInputText,
                        onValueChange = { testInputText = it },
                        placeholder = { Text("Type here to test all font styles live...", color = TextMuted) },
                        trailingIcon = {
                            if (testInputText.isNotEmpty()) {
                                IconButton(onClick = { testInputText = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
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

            if (onOpenVisibilityManager != null) {
                Surface(
                    onClick = onOpenVisibilityManager,
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricPurpleDark.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Manage Font Visibility (Hide/Unhide Styles)", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search styles by name or category...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BlackBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = BlackCard,
                    unfocusedContainerColor = BlackCard
                ),
                singleLine = true
            )

            // Category Chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (cat == "My Custom Styles") NeonCyan else ElectricPurple,
                            selectedLabelColor = if (cat == "My Custom Styles") Color.Black else Color.White,
                            containerColor = BlackCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) (if (cat == "My Custom Styles") NeonCyan else ElectricPurple) else BlackBorder
                        )
                    )
                }
            }

            // Font Cards List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp)
            ) {
                items(filteredStyles, key = { it.id }) { style ->
                    val isActive = activeStyleId == style.id
                    val isFavorite = preferences.isStyleFavorite(style.id)
                    val isCustom = style.category == "Custom Styles" || style.id.startsWith("custom_")
                    val isModified = overrides.containsKey(style.id)
                    val sample = remember(testInputText, style.id, reloadKey) {
                        if (testInputText.isNotBlank()) {
                            FontRepository.transformText(testInputText, style.id, context)
                        } else {
                            style.previewText
                        }
                    }

                    // Translucent dark glass card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isActive) Color(0xFF1E1735) else BlackCard,
                        border = BorderStroke(
                            1.5.dp,
                            if (isActive) ElectricPurple else if (isFavorite) NeonPink.copy(alpha = 0.5f) else BlackBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Header Row: Name, Badges, Favorite & Action Icons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = style.name,
                                        color = if (isActive) ElectricPurpleLight else TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (isCustom) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = NeonCyan.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, NeonCyan)
                                        ) {
                                            Text(
                                                "CUSTOM",
                                                color = NeonCyan,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    if (isModified) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = GoldAccent.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, GoldAccent)
                                        ) {
                                            Text(
                                                "EDITED",
                                                color = GoldAccent,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Favorite Toggle
                                    IconButton(
                                        onClick = {
                                            preferences.toggleStyleFavorite(style.id)
                                            reloadKey++
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (isFavorite) NeonPink else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Copy text preview
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(sample))
                                            Toast.makeText(context, "Copied styled text!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Large Live Styled Text
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BlackSurface,
                                border = BorderStroke(1.dp, BlackBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = sample,
                                    color = TextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Controls Row: Preview, Edit, Duplicate, Reset / Delete, Apply
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // PREVIEW Button
                                OutlinedButton(
                                    onClick = { previewingStyle = style },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                    border = BorderStroke(1.dp, NeonCyan),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("PREVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                // EDIT MAPPING Button
                                OutlinedButton(
                                    onClick = { editingStyle = style },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricPurpleLight),
                                    border = BorderStroke(1.dp, ElectricPurple),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("EDIT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                // DUPLICATE Button
                                IconButton(
                                    onClick = {
                                        val newId = "custom_${System.currentTimeMillis()}"
                                        val upper = ('A'..'Z').map { style.charMappingTable[it] ?: it.toString() }
                                        val lower = ('a'..'z').map { style.charMappingTable[it] ?: it.toString() }
                                        val copy = CustomFontModel(
                                            id = newId,
                                            name = "Copy of ${style.name}",
                                            previewText = style.previewText,
                                            uppercaseList = upper,
                                            lowercaseList = lower
                                        )
                                        customRepo.saveCustomFont(copy)
                                        reloadKey++
                                        Toast.makeText(context, "Duplicated to My Custom Styles!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }

                                // RESET (if modified) or DELETE (if custom)
                                if (isModified) {
                                    OutlinedButton(
                                        onClick = {
                                            customRepo.resetStyleOverride(style.id)
                                            reloadKey++
                                            Toast.makeText(context, "Reset ${style.name} to default!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                                        border = BorderStroke(1.dp, GoldAccent),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("RESET", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isCustom) {
                                    IconButton(
                                        onClick = {
                                            customRepo.deleteCustomFont(style.id)
                                            if (activeStyleId == style.id) {
                                                preferences.activeFontStyleId = "normal"
                                                activeStyleId = "normal"
                                            }
                                            reloadKey++
                                            Toast.makeText(context, "Deleted custom style", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonPink, modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                // APPLY / ACTIVE Button
                                Button(
                                    onClick = {
                                        preferences.activeFontStyleId = style.id
                                        preferences.addRecentlyUsedStyle(style.id)
                                        activeStyleId = style.id
                                        Toast.makeText(context, "Keyboard set to type in ${style.name} everywhere!", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isActive) Color(0xFF22C55E) else ElectricPurple
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    if (isActive) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    } else {
                                        Text("APPLY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // 1. CHARACTER MAPPING EDITOR MODAL (Supports editing all A-Z, a-z, 0-9)
    // =========================================================================
    editingStyle?.let { style ->
        CharacterMappingEditorDialog(
            style = style,
            onDismiss = { editingStyle = null },
            onSave = { updatedMap ->
                val isCustom = style.category == "Custom Styles" || style.id.startsWith("custom_")
                if (isCustom) {
                    val upper = ('A'..'Z').map { updatedMap[it] ?: style.charMappingTable[it] ?: it.toString() }
                    val lower = ('a'..'z').map { updatedMap[it] ?: style.charMappingTable[it] ?: it.toString() }
                    val updated = CustomFontModel(
                        id = style.id,
                        name = style.name.replace("Style #\\d+ — ".toRegex(), ""),
                        previewText = style.previewText,
                        uppercaseList = upper,
                        lowercaseList = lower
                    )
                    customRepo.saveCustomFont(updated)
                } else {
                    customRepo.saveStyleOverride(style.id, updatedMap)
                }
                reloadKey++
                editingStyle = null
                Toast.makeText(context, "Character mappings saved for ${style.name}!", Toast.LENGTH_SHORT).show()
            },
            onResetAll = {
                customRepo.resetStyleOverride(style.id)
                reloadKey++
                editingStyle = null
                Toast.makeText(context, "Reset ${style.name} to defaults!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // =========================================================================
    // 2. ADD MY OWN FONT / STYLE MODAL
    // =========================================================================
    if (showAddStyleDialog) {
        AddNewStyleDialog(
            onDismiss = { showAddStyleDialog = false },
            onSave = { name, upperList, lowerList, digitsList, urduMap ->
                val newId = "custom_${System.currentTimeMillis()}"
                val preview = if (upperList.isNotEmpty()) upperList.take(5).joinToString(" ") else name
                val customFont = CustomFontModel(
                    id = newId,
                    name = name,
                    previewText = preview,
                    uppercaseList = upperList,
                    lowercaseList = lowerList,
                    digitsList = digitsList,
                    urduMap = urduMap
                )
                customRepo.saveCustomFont(customFont)
                preferences.activeFontStyleId = newId
                preferences.addRecentlyUsedStyle(newId)
                activeStyleId = newId
                reloadKey++
                showAddStyleDialog = false
                Toast.makeText(context, "Style \"$name\" Saved & Activated!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // =========================================================================
    // 3. FULL LIVE PREVIEW MODAL (Test actual typing on keyboard)
    // =========================================================================
    previewingStyle?.let { style ->
        val activeTheme = remember(preferences.activeThemeId) { themeRepo.getThemeById(preferences.activeThemeId) }
        var previewText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { previewingStyle = null },
            modifier = Modifier.fillMaxWidth(0.96f),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(style.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(style.category, fontSize = 11.sp, color = NeonCyan)
                    }
                    Button(
                        onClick = {
                            preferences.activeFontStyleId = style.id
                            preferences.addRecentlyUsedStyle(style.id)
                            activeStyleId = style.id
                            previewingStyle = null
                            Toast.makeText(context, "Applied ${style.name} to Keyboard!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("APPLY", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = previewText,
                        onValueChange = { previewText = it },
                        placeholder = { Text("Tap keys below to test ${style.name} live...", color = TextMuted) },
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(10.dp),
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

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BlackSurface,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        KeyboardView(
                            theme = activeTheme,
                            preferences = preferences,
                            onTextInput = { rawChar ->
                                val styled = FontRepository.transformText(rawChar, style.id, context)
                                previewText += styled
                            },
                            onDelete = { if (previewText.isNotEmpty()) previewText = previewText.dropLast(1) },
                            onEnter = { previewText += "\n" },
                            onSpace = { previewText += " " }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewingStyle = null }) {
                    Text("CLOSE", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }
}

/**
 * Full Character Mapping Editor:
 * Allows individual character replacement for A-Z, a-z, 0-9, etc.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterMappingEditorDialog(
    style: UnicodeFontStyle,
    onDismiss: () -> Unit,
    onSave: (Map<Char, String>) -> Unit,
    onResetAll: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: A-Z, 1: a-z, 2: 0-9
    val currentMap = remember { style.charMappingTable.toMutableMap() }

    // Dialog to edit single char
    var editingChar by remember { mutableStateOf<Char?>(null) }
    var charInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.96f),
        title = {
            Column {
                Text("EDIT CHARACTER MAPPINGS", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(style.name, color = NeonCyan, fontSize = 12.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Section Tabs: Uppercase, Lowercase, Digits
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = BlackSurface,
                    contentColor = NeonCyan,
                    divider = { HorizontalDivider(color = BlackBorder) }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("UPPERCASE (A–Z)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("LOWERCASE (a–z)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("NUMBERS (0–9)", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val charList = when (selectedTab) {
                    0 -> ('A'..'Z').toList()
                    1 -> ('a'..'z').toList()
                    else -> ('0'..'9').toList()
                }

                // Grid of character mapping buttons
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    items(charList) { ch ->
                        val mapped = currentMap[ch] ?: ch.toString()
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BlackSurface,
                            border = BorderStroke(1.dp, if (mapped != ch.toString()) NeonCyan else BlackBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable {
                                    editingChar = ch
                                    charInput = mapped
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(ch.toString(), color = TextSecondary, fontSize = 9.sp)
                                Text(
                                    text = mapped,
                                    color = if (mapped != ch.toString()) NeonCyan else TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Paste entire 26-letter alphabet helper
                OutlinedButton(
                    onClick = {
                        val clip = clipboardManager.getText()?.text ?: ""
                        if (clip.isNotBlank()) {
                            val tokens = clip.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                            val targetChars = if (selectedTab == 0) ('A'..'Z').toList() else ('a'..'z').toList()
                            tokens.forEachIndexed { idx, token ->
                                if (idx < targetChars.size) {
                                    currentMap[targetChars[idx]] = token
                                }
                            }
                            Toast.makeText(context, "Pasted ${minOf(tokens.size, 26)} characters into alphabet!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Clipboard is empty!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                    border = BorderStroke(1.dp, NeonCyan),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PASTE 26-LETTER ALPHABET FROM CLIPBOARD", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onResetAll,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccent),
                    border = BorderStroke(1.dp, GoldAccent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("RESET ALL", fontSize = 11.sp)
                }
                Button(
                    onClick = { onSave(currentMap) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("SAVE CHANGES", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        },
        containerColor = BlackCard
    )

    // Sub-dialog: Edit single character
    editingChar?.let { ch ->
        AlertDialog(
            onDismissRequest = { editingChar = null },
            title = { Text("Edit Character '$ch'", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter replacement Unicode character or symbol:", color = TextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = charInput,
                        onValueChange = { charInput = it },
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val clip = clipboardManager.getText()?.text ?: ""
                                if (clip.isNotEmpty()) charInput = clip
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Paste Clip", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { charInput = ch.toString() },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reset", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (charInput.isNotEmpty()) {
                            currentMap[ch] = charInput
                        }
                        editingChar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("OK", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingChar = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = BlackSurface
        )
    }
}

/**
 * Complete 4-Section Custom Typing Style Creator:
 * Section A: Capital Letters (A–Z)
 * Section B: Small Letters (a–z)
 * Section C: Digits (0–9)
 * Section D: Urdu Alphabet (according to existing Urdu keyboard layout)
 */
@Composable
fun AddNewStyleDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, upper: List<String>, lower: List<String>, digits: List<String>, urdu: Map<String, String>) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var styleName by remember { mutableStateOf("My Custom Style") }
    var selectedSection by remember { mutableStateOf("A. Capitals (A–Z)") }

    // 4 Editable Mapping Collections
    val upperMap = remember {
        mutableStateMapOf<Char, String>().apply {
            ('A'..'Z').forEach { put(it, it.toString()) }
        }
    }
    val lowerMap = remember {
        mutableStateMapOf<Char, String>().apply {
            ('a'..'z').forEach { put(it, it.toString()) }
        }
    }
    val digitsMap = remember {
        mutableStateMapOf<Char, String>().apply {
            ('0'..'9').forEach { put(it, it.toString()) }
        }
    }

    // Urdu Alphabet according to the existing keyboard layout
    val urduAlphabet = remember {
        listOf(
            "ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ",
            "ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل",
            "ز", "ش", "چ", "ط", "ب", "ن", "م",
            "ض", "ۃ", "ڑ", "ٹ", "ئ", "ؤ", "ى", "ھ",
            "آ", "ص", "ڈ", "غ", "خ", "ذ", "ژ", "ث", "ظ", "ں"
        )
    }
    val urduMap = remember {
        mutableStateMapOf<String, String>().apply {
            urduAlphabet.forEach { put(it, it) }
        }
    }

    var pastedText by remember { mutableStateOf("") }
    var editingCharTarget by remember { mutableStateOf<String?>(null) } // "A", "a", "1", "ق", etc.
    var charInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("+ CREATE CUSTOM TYPING STYLE", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("4-Section Mappings: Capitals, Small, Digits & Urdu", color = NeonCyan, fontSize = 11.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Style Name
                Text("Style Name:", color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = styleName,
                    onValueChange = { styleName = it },
                    placeholder = { Text("e.g. Cyber Royal Hybrid", color = TextMuted) },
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

                Spacer(modifier = Modifier.height(8.dp))

                // Section Tabs (A, B, C, D)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(listOf("A. Capitals (A–Z)", "B. Small (a–z)", "C. Digits (0–9)", "D. Urdu (اردو)")) { section ->
                        val isSel = selectedSection == section
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSel) ElectricPurple else BlackSurface,
                            border = BorderStroke(1.dp, if (isSel) NeonCyan else BlackBorder),
                            modifier = Modifier.clickable { selectedSection = section }
                        ) {
                            Text(
                                text = section,
                                color = if (isSel) Color.White else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Section Content
                when (selectedSection) {
                    "A. Capitals (A–Z)" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Capital Letters (A–Z):", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text ?: ""
                                    if (clip.isNotBlank()) {
                                        val tokens = if (clip.contains(" ")) clip.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                                        else {
                                            val list = mutableListOf<String>()
                                            var i = 0
                                            while (i < clip.length) {
                                                val cp = clip.codePointAt(i)
                                                val count = Character.charCount(cp)
                                                list.add(clip.substring(i, i + count))
                                                i += count
                                            }
                                            list
                                        }
                                        ('A'..'Z').forEachIndexed { idx, ch ->
                                            if (idx < tokens.size) upperMap[ch] = tokens[idx]
                                        }
                                        Toast.makeText(context, "Imported 26 Capital Letters!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Paste Alphabet", fontSize = 10.sp, color = NeonCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(6),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            items(('A'..'Z').toList()) { ch ->
                                val mapped = upperMap[ch] ?: ch.toString()
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (mapped != ch.toString()) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                    border = BorderStroke(1.dp, if (mapped != ch.toString()) NeonCyan else BlackBorder),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable {
                                            editingCharTarget = ch.toString()
                                            charInput = mapped
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mapped, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    "B. Small (a–z)" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Small Letters (a–z):", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text ?: ""
                                    if (clip.isNotBlank()) {
                                        val tokens = if (clip.contains(" ")) clip.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                                        else {
                                            val list = mutableListOf<String>()
                                            var i = 0
                                            while (i < clip.length) {
                                                val cp = clip.codePointAt(i)
                                                val count = Character.charCount(cp)
                                                list.add(clip.substring(i, i + count))
                                                i += count
                                            }
                                            list
                                        }
                                        ('a'..'z').forEachIndexed { idx, ch ->
                                            if (idx < tokens.size) lowerMap[ch] = tokens[idx]
                                        }
                                        Toast.makeText(context, "Imported 26 Small Letters!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Paste Alphabet", fontSize = 10.sp, color = NeonCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(6),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            items(('a'..'z').toList()) { ch ->
                                val mapped = lowerMap[ch] ?: ch.toString()
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (mapped != ch.toString()) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                    border = BorderStroke(1.dp, if (mapped != ch.toString()) NeonCyan else BlackBorder),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable {
                                            editingCharTarget = ch.toString()
                                            charInput = mapped
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mapped, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    "C. Digits (0–9)" -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Digits (0–9):", color = TextSecondary, fontSize = 11.sp)
                            OutlinedButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text ?: ""
                                    if (clip.isNotBlank()) {
                                        val digitsSample = listOf("𝟘", "𝟙", "𝟚", "𝟛", "𝟜", "𝟝", "𝟞", "𝟟", "𝟠", "𝟡")
                                        ('0'..'9').forEachIndexed { idx, ch ->
                                            if (idx < digitsSample.size) digitsMap[ch] = digitsSample[idx]
                                        }
                                        Toast.makeText(context, "Applied Stylish Math Digits!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Use Math Digits", fontSize = 10.sp, color = NeonCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(5),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                        ) {
                            items(('0'..'9').toList()) { ch ->
                                val mapped = digitsMap[ch] ?: ch.toString()
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (mapped != ch.toString()) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                    border = BorderStroke(1.dp, if (mapped != ch.toString()) NeonCyan else BlackBorder),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .clickable {
                                            editingCharTarget = ch.toString()
                                            charInput = mapped
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mapped, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Urdu Alphabet (${urduAlphabet.size} Letters):", color = TextSecondary, fontSize = 11.sp)
                            OutlinedButton(
                                onClick = {
                                    val clip = clipboardManager.getText()?.text ?: ""
                                    if (clip.isNotBlank()) {
                                        val tokens = if (clip.contains(" ")) clip.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
                                        else {
                                            val list = mutableListOf<String>()
                                            var i = 0
                                            while (i < clip.length) {
                                                val cp = clip.codePointAt(i)
                                                val count = Character.charCount(cp)
                                                list.add(clip.substring(i, i + count))
                                                i += count
                                            }
                                            list
                                        }
                                        urduAlphabet.forEachIndexed { idx, letter ->
                                            if (idx < tokens.size) urduMap[letter] = tokens[idx]
                                        }
                                        Toast.makeText(context, "Imported Urdu Mappings!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.height(26.dp)
                            ) {
                                Text("Paste Urdu Clip", fontSize = 10.sp, color = NeonCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(6),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            items(urduAlphabet) { letter ->
                                val mapped = urduMap[letter] ?: letter
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (mapped != letter) ElectricPurple.copy(alpha = 0.35f) else BlackSurface,
                                    border = BorderStroke(1.dp, if (mapped != letter) NeonCyan else BlackBorder),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clickable {
                                            editingCharTarget = letter
                                            charInput = mapped
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mapped, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live 4-Section Preview Banner
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BlackSurface,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("LIVE PREVIEW (ALL 4 SECTIONS):", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        val sampleUpper = listOf('X', 'M', 'R').map { upperMap[it] ?: it.toString() }.joinToString("")
                        val sampleLower = listOf('k', 'e', 'y').map { lowerMap[it] ?: it.toString() }.joinToString("")
                        val sampleDigit = listOf('1', '2', '3').map { digitsMap[it] ?: it.toString() }.joinToString("")
                        val sampleUrdu = listOf("ق", "و", "ت").map { urduMap[it] ?: it }.joinToString("")
                        Text(
                            text = "$sampleUpper-$sampleLower $sampleDigit [$sampleUrdu]",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (styleName.isBlank()) {
                        Toast.makeText(context, "Please enter a style name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val upperList = ('A'..'Z').map { upperMap[it] ?: it.toString() }
                    val lowerList = ('a'..'z').map { lowerMap[it] ?: it.toString() }
                    val digitsList = ('0'..'9').map { digitsMap[it] ?: it.toString() }
                    val savedUrdu = urduMap.toMap()

                    onSave(styleName.trim(), upperList, lowerList, digitsList, savedUrdu)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("SAVE ALL 4 & APPLY", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        },
        containerColor = BlackCard
    )

    // Sub-Dialog: Single Character Mapping Editor
    editingCharTarget?.let { targetKey ->
        AlertDialog(
            onDismissRequest = { editingCharTarget = null },
            title = { Text("Edit Character '$targetKey'", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter replacement Unicode character, symbol or sequence:", color = TextSecondary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = charInput,
                        onValueChange = { charInput = it },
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
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val clip = clipboardManager.getText()?.text ?: ""
                                if (clip.isNotEmpty()) charInput = clip
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Paste Clip", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { charInput = targetKey },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reset", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (charInput.isNotEmpty()) {
                            if (targetKey.length == 1 && targetKey[0] in 'A'..'Z') {
                                upperMap[targetKey[0]] = charInput
                            } else if (targetKey.length == 1 && targetKey[0] in 'a'..'z') {
                                lowerMap[targetKey[0]] = charInput
                            } else if (targetKey.length == 1 && targetKey[0] in '0'..'9') {
                                digitsMap[targetKey[0]] = charInput
                            } else {
                                urduMap[targetKey] = charInput
                            }
                        }
                        editingCharTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("OK", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCharTarget = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = BlackSurface
        )
    }
}

