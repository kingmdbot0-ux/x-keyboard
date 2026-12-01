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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnimatedWallpaperModel
import com.example.data.model.KeyboardTheme
import com.example.data.model.ThemeCategory
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.data.repository.WallpaperAndStyleRepository
import com.example.keyboard.AnimatedKeyboardBackground
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemesGalleryScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    initialTab: Int = 0,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedAnimCategory by remember { mutableStateOf("All") }
    var previewingTheme by remember { mutableStateOf<KeyboardTheme?>(null) }
    var previewingAnim by remember { mutableStateOf<AnimatedWallpaperModel?>(null) }
    var testText by remember { mutableStateOf("") }

    var activeThemeId by remember { mutableStateOf(preferences.activeThemeId) }
    var activeAnimId by remember { mutableStateOf(preferences.animatedWallpaperId) }

    val allThemes = remember { themeRepository.getAllThemes() }
    val categories = remember {
        listOf("All") + ThemeCategory.values().map { it.displayName }
    }

    val allAnimatedWallpapers = remember { WallpaperAndStyleRepository.all100AnimatedWallpapers }
    val animCategories = remember {
        listOf("All", "Particles", "Stars", "Galaxy", "Rain", "Flames", "Gradients", "Hearts", "Neon Lines", "Anime Motion", "Aurora")
    }

    val filteredThemes = remember(searchQuery, selectedCategory, activeThemeId) {
        allThemes.filter { theme ->
            val matchCategory = selectedCategory == "All" || theme.category == selectedCategory
            val matchSearch = searchQuery.isBlank() || theme.name.contains(searchQuery, ignoreCase = true)
            matchCategory && matchSearch
        }
    }

    val filteredAnimated = remember(searchQuery, selectedAnimCategory, activeAnimId) {
        allAnimatedWallpapers.filter { anim ->
            val matchCategory = if (selectedAnimCategory == "All") true else {
                val key = selectedAnimCategory.lowercase().replace(" ", "_")
                anim.effectType.contains(key) || anim.name.contains(selectedAnimCategory, ignoreCase = true)
            }
            val matchSearch = searchQuery.isBlank() || anim.name.contains(searchQuery, ignoreCase = true)
            matchCategory && matchSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (selectedTab == 0) "200+ FREE THEMES & WALLPAPERS" else "100+ LIVE ANIMATED WALLPAPERS",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (selectedTab == 0) "${filteredThemes.size} themes available" else "${filteredAnimated.size} animated effects available",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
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
            // Segmented Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = BlackSurface,
                contentColor = NeonCyan,
                divider = { HorizontalDivider(color = BlackBorder) }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("STATIC (220+)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    selectedContentColor = ElectricPurpleLight,
                    unselectedContentColor = TextSecondary
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ANIMATED (100+)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    selectedContentColor = NeonCyan,
                    unselectedContentColor = TextSecondary
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        if (selectedTab == 0) "Search 200+ static wallpapers..." else "Search 100+ animated wallpapers...",
                        color = TextMuted
                    )
                },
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
                    focusedBorderColor = if (selectedTab == 0) ElectricPurple else NeonCyan,
                    unfocusedBorderColor = BlackBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = BlackCard,
                    unfocusedContainerColor = BlackCard
                ),
                singleLine = true
            )

            if (selectedTab == 0) {
                // Category Chips for Static Themes
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = category == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(category, fontSize = 12.sp) },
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

                // Theme List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(filteredThemes, key = { it.id }) { theme ->
                        val isApplied = activeThemeId == theme.id

                        ThemeCardItem(
                            theme = theme,
                            isApplied = isApplied,
                            onApply = {
                                preferences.activeThemeId = theme.id
                                activeThemeId = theme.id
                                Toast.makeText(context, "${theme.name} Applied!", Toast.LENGTH_SHORT).show()
                            },
                            onPreview = {
                                previewingTheme = theme
                            }
                        )
                    }
                }
            } else {
                // Tab 1: Live Animated Wallpapers (100+)
                // Status banner & clear option
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlackSurface,
                    border = BorderStroke(1.dp, if (activeAnimId != "none") NeonCyan.copy(alpha = 0.5f) else BlackBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Active Animation:", color = TextSecondary, fontSize = 11.sp)
                            Text(
                                if (activeAnimId == "none") "None (Static Glass)" else activeAnimId.replace("_", " ").uppercase(),
                                color = if (activeAnimId == "none") TextMuted else NeonCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (activeAnimId != "none") {
                            OutlinedButton(
                                onClick = {
                                    preferences.animatedWallpaperId = "none"
                                    activeAnimId = "none"
                                    Toast.makeText(context, "Animated Wallpaper Disabled", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonPink),
                                border = BorderStroke(1.dp, NeonPink),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("DISABLE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Category Chips for Animated Wallpapers
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(animCategories) { cat ->
                        val isSelected = cat == selectedAnimCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedAnimCategory = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = BlackCard,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) NeonCyan else BlackBorder
                            )
                        )
                    }
                }

                // Animated Wallpapers List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                ) {
                    items(filteredAnimated, key = { it.id }) { anim ->
                        val isApplied = activeAnimId == anim.effectType

                        AnimatedWallpaperCardItem(
                            anim = anim,
                            isApplied = isApplied,
                            onApply = {
                                preferences.animatedWallpaperId = anim.effectType
                                preferences.animationSpeed = when {
                                    anim.speed < 0.9f -> "slow"
                                    anim.speed > 1.2f -> "fast"
                                    else -> "normal"
                                }
                                preferences.animationIntensity = anim.intensity
                                activeAnimId = anim.effectType
                                Toast.makeText(context, "${anim.name} Applied to Keyboard!", Toast.LENGTH_SHORT).show()
                            },
                            onPreview = {
                                previewingAnim = anim
                            }
                        )
                    }
                }
            }
        }
    }

    // Full interactive Preview Modal for Static Theme
    previewingTheme?.let { theme ->
        AlertDialog(
            onDismissRequest = { previewingTheme = null },
            modifier = Modifier.fillMaxWidth(0.96f),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(theme.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(theme.category, fontSize = 11.sp, color = NeonCyan)
                    }
                    if (theme.isRgbAnimated) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ElectricPurple.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, ElectricPurple)
                        ) {
                            Text(
                                "RGB ANIMATED",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricPurpleLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        placeholder = { Text("Type here to test this theme live...", color = TextMuted) },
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
                            theme = theme,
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
                Button(
                    onClick = {
                        preferences.activeThemeId = theme.id
                        activeThemeId = theme.id
                        previewingTheme = null
                        Toast.makeText(context, "${theme.name} Applied!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Text("APPLY THEME", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { previewingTheme = null }) {
                    Text("CLOSE", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }

    // Full interactive Preview Modal for Live Animated Wallpaper
    previewingAnim?.let { anim ->
        val activeTheme = remember(preferences.activeThemeId) { themeRepository.getThemeById(preferences.activeThemeId) }
        AlertDialog(
            onDismissRequest = { previewingAnim = null },
            modifier = Modifier.fillMaxWidth(0.96f),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(anim.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Live Animated Wallpaper • ${anim.effectType}", fontSize = 11.sp, color = NeonCyan)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonCyan.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, NeonCyan)
                    ) {
                        Text(
                            "LIVE CANVAS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        placeholder = { Text("Type here to test animated background live...", color = TextMuted) },
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)), RoundedCornerShape(12.dp))
                    ) {
                        // Live animation behind keys
                        AnimatedKeyboardBackground(
                            effectType = anim.effectType,
                            primaryColor = Color(anim.primaryColor),
                            secondaryColor = Color(anim.secondaryColor),
                            speed = when {
                                anim.speed < 0.9f -> "slow"
                                anim.speed > 1.2f -> "fast"
                                else -> "normal"
                            },
                            intensity = anim.intensity,
                            modifier = Modifier.matchParentSize()
                        )

                        KeyboardView(
                            theme = activeTheme,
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
                Button(
                    onClick = {
                        preferences.animatedWallpaperId = anim.effectType
                        preferences.animationSpeed = when {
                            anim.speed < 0.9f -> "slow"
                            anim.speed > 1.2f -> "fast"
                            else -> "normal"
                        }
                        preferences.animationIntensity = anim.intensity
                        activeAnimId = anim.effectType
                        previewingAnim = null
                        Toast.makeText(context, "${anim.name} Applied to Keyboard!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                ) {
                    Text("APPLY ANIMATION", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { previewingAnim = null }) {
                    Text("CLOSE", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }
}

@Composable
fun ThemeCardItem(
    theme: KeyboardTheme,
    isApplied: Boolean,
    onApply: () -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, if (isApplied) ElectricPurple else BlackBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreview() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Theme mini preview swatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .then(
                        if (theme.isGradient) {
                            Modifier.background(
                                Brush.horizontalGradient(
                                    listOf(Color(theme.bgPrimaryColor), Color(theme.bgSecondaryColor))
                                )
                            )
                        } else {
                            Modifier.background(Color(theme.bgPrimaryColor))
                        }
                    )
                    .border(BorderStroke(1.dp, Color(theme.keyBorderColor)), RoundedCornerShape(10.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Q", "W", "E", "R", "T", "Y").forEach { keyChar ->
                        Box(
                            modifier = Modifier
                                .size(width = 30.dp, height = 28.dp)
                                .clip(RoundedCornerShape(theme.keyCornerRadiusDp.dp))
                                .background(Color(theme.keyBgColor))
                                .border(BorderStroke(1.dp, Color(theme.keyBorderColor)), RoundedCornerShape(theme.keyCornerRadiusDp.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = keyChar,
                                color = Color(theme.keyTextColor),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 28.dp)
                            .clip(RoundedCornerShape(theme.keyCornerRadiusDp.dp))
                            .background(Color(theme.accentColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "X",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Info row + Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = theme.name,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = theme.category,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onApply,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApplied) Color(0xFF22C55E) else ElectricPurple
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    if (isApplied) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("APPLIED", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Text("APPLY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedWallpaperCardItem(
    anim: AnimatedWallpaperModel,
    isApplied: Boolean,
    onApply: () -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, if (isApplied) NeonCyan else BlackBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPreview() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Live miniature Animated Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF0A0814))
                    .border(BorderStroke(1.dp, Color(anim.primaryColor).copy(alpha = 0.4f)), RoundedCornerShape(10.dp))
            ) {
                AnimatedKeyboardBackground(
                    effectType = anim.effectType,
                    primaryColor = Color(anim.primaryColor),
                    secondaryColor = Color(anim.secondaryColor),
                    speed = when {
                        anim.speed < 0.9f -> "slow"
                        anim.speed > 1.2f -> "fast"
                        else -> "normal"
                    },
                    intensity = anim.intensity,
                    modifier = Modifier.fillMaxSize()
                )

                // Label badge over animation
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        anim.effectType.replace("_", " ").uppercase(),
                        color = NeonCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details and Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = anim.name,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(anim.primaryColor))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(anim.secondaryColor))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Speed: ${if (anim.speed < 0.9f) "Slow" else if (anim.speed > 1.2f) "Fast" else "Normal"}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Button(
                    onClick = onApply,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isApplied) Color(0xFF22C55E) else NeonCyan
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    if (isApplied) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ACTIVE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    } else {
                        Text("APPLY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}
