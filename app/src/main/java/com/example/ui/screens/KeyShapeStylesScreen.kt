package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KeyStyleModel
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.data.repository.WallpaperAndStyleRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyShapeStylesScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeKeyStyleId by remember { mutableStateOf(preferences.keyStyleId) }

    var previewingStyle by remember { mutableStateOf<KeyStyleModel?>(null) }
    var customizingStyle by remember { mutableStateOf<KeyStyleModel?>(null) }
    var testText by remember { mutableStateOf("") }

    val totalPresets = remember { WallpaperAndStyleRepository.getTotalKeyPresetCount() }
    val categories = remember { WallpaperAndStyleRepository.keyStyleCategories }

    var displayLimit by remember { mutableIntStateOf(60) }

    val filteredStyles = remember(searchQuery, selectedCategory, activeKeyStyleId, displayLimit) {
        WallpaperAndStyleRepository.getPagedKeyPresets(
            category = selectedCategory,
            search = searchQuery,
            offset = 0,
            limit = displayLimit
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("20,000+ KEY DESIGN PRESETS", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("$totalPresets combinations • Bubble, Gold, Neon, 3D & Cyber", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        preferences.keyStyleId = "glass"
                        activeKeyStyleId = "glass"
                        Toast.makeText(context, "Reset to Default Key Style", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset", tint = TextSecondary)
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
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 1000+ key styles by name or shape...", color = TextMuted) },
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
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricPurple,
                    unfocusedBorderColor = BlackBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = BlackCard,
                    unfocusedContainerColor = BlackCard
                ),
                singleLine = true
            )

            // VIP: 4 new named key shapes (wired into KeyboardView via resolveCustomShape)
            Text(
                text = "VIP SHAPES",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("pill_xl" to "Pill XL", "square_sharp" to "Square Sharp", "neon_outline" to "Neon Outline", "glass_bubble" to "Glass Bubble")) { (shapeId, label) ->
                    val isSel = activeKeyStyleId == shapeId
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            preferences.keyStyleId = shapeId
                            activeKeyStyleId = shapeId
                            Toast.makeText(context, "Key shape: $label", Toast.LENGTH_SHORT).show()
                        },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricPurple,
                            selectedLabelColor = Color.White,
                            containerColor = BlackCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSel,
                            borderColor = if (isSel) ElectricPurple else BlackBorder
                        )
                    )
                }
            }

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

            // Key Styles List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 32.dp)
            ) {
                items(filteredStyles, key = { it.id }) { style ->
                    val isActive = activeKeyStyleId == style.id

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isActive) Color(0xFF1E1735) else BlackCard,
                        border = BorderStroke(1.5.dp, if (isActive) ElectricPurple else BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Mini key demonstration row
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(68.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0C0A17))
                                    .border(BorderStroke(1.dp, BlackBorder), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("Q", "W", "E", "R", "T").forEach { ch ->
                                        val shape = RoundedCornerShape(style.cornerRadiusDp.dp)
                                        Box(
                                            modifier = Modifier
                                                .size(width = 38.dp, height = 38.dp)
                                                .then(if (style.hasShadow) Modifier.shadow(4.dp, shape) else Modifier)
                                                .clip(shape)
                                                .background(Color(style.bgColor).copy(alpha = style.opacity))
                                                .border(BorderStroke(style.borderWidthDp.dp, Color(style.borderColor)), shape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ch,
                                                color = Color(style.textColor),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Special Action Key Preview (Enter)
                                    val enterShape = RoundedCornerShape(style.cornerRadiusDp.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(width = 50.dp, height = 38.dp)
                                            .clip(enterShape)
                                            .background(Color(style.pressedBgColor))
                                            .border(BorderStroke(style.borderWidthDp.dp, Color(style.borderColor)), enterShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "⏎",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Name, Shape Info and Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = style.name,
                                        color = if (isActive) ElectricPurpleLight else TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${style.shape.uppercase()} • Radius: ${style.cornerRadiusDp}dp • Border: ${style.borderWidthDp}dp",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    val isFav = preferences.isStyleFavorite(style.id)
                                    IconButton(
                                        onClick = {
                                            preferences.toggleStyleFavorite(style.id)
                                            Toast.makeText(context, if (preferences.isStyleFavorite(style.id)) "Added to Favorites" else "Removed from Favorites", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (isFav) NeonPink else TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { previewingStyle = style },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                        border = BorderStroke(1.dp, NeonCyan),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("PREVIEW", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            preferences.keyStyleId = style.id
                                            activeKeyStyleId = style.id
                                            Toast.makeText(context, "${style.name} Applied to Keyboard!", Toast.LENGTH_SHORT).show()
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

                item {
                    Button(
                        onClick = { displayLimit += 60 },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .height(46.dp)
                    ) {
                        Text("LOAD MORE PRESETS (+60 OF $totalPresets)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Full interactive Preview Modal
    previewingStyle?.let { style ->
        val activeTheme = remember(preferences.activeThemeId) { themeRepository.getThemeById(preferences.activeThemeId) }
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
                        Text("${style.shape.uppercase()} • Interactive Keyboard Test", fontSize = 11.sp, color = NeonCyan)
                    }
                    Button(
                        onClick = {
                            preferences.keyStyleId = style.id
                            activeKeyStyleId = style.id
                            previewingStyle = null
                            Toast.makeText(context, "${style.name} Applied!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("APPLY STYLE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        placeholder = { Text("Type here to test this key style live...", color = TextMuted) },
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
                            theme = activeTheme.copy(keyCornerRadiusDp = style.cornerRadiusDp),
                            preferences = preferences,
                            onTextInput = { testText += it },
                            onDelete = { if (testText.isNotEmpty()) testText = testText.dropLast(1) },
                            onEnter = { testText += "\n" },
                            onSpace = { testText += " " }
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
