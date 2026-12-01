package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KeyboardTheme
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomThemeEditorScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var customThemesList by remember { mutableStateOf(themeRepository.getCustomThemes()) }
    var isEditing by remember { mutableStateOf(false) }

    // Editor state
    var editingThemeId by remember { mutableStateOf<String?>(null) }
    var themeName by remember { mutableStateOf("My Photo Theme") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var isVideo by remember { mutableStateOf(false) }
    var backgroundBlur by remember { mutableFloatStateOf(0f) }
    var backgroundBrightness by remember { mutableFloatStateOf(1.0f) }
    var backgroundOpacity by remember { mutableFloatStateOf(1.0f) }
    var wallpaperScale by remember { mutableFloatStateOf(preferences.customWallpaperScale) }
    var wallpaperOffsetX by remember { mutableFloatStateOf(preferences.customWallpaperOffsetX) }
    var wallpaperOffsetY by remember { mutableFloatStateOf(preferences.customWallpaperOffsetY) }
    var keyCornerRadius by remember { mutableIntStateOf(8) }
    var selectedKeyBgColor by remember { mutableLongStateOf(0xBB1E1C2B) }
    var selectedKeyTextColor by remember { mutableLongStateOf(0xFFFFFFFF) }
    var selectedAccentColor by remember { mutableLongStateOf(0xFFA855F7) }
    var selectedBorderColor by remember { mutableLongStateOf(0x44FFFFFF) }
    var isGradient by remember { mutableStateOf(false) }
    var testText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            selectedPhotoUri = it.toString()
            isVideo = false
            preferences.customWallpaperUri = it.toString()
            preferences.isCustomWallpaperVideo = false
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            selectedPhotoUri = it.toString()
            isVideo = true
            preferences.customWallpaperUri = it.toString()
            preferences.isCustomWallpaperVideo = true
        }
    }

    fun startNewTheme() {
        editingThemeId = "custom_${System.currentTimeMillis()}"
        themeName = "My Custom Theme ${customThemesList.size + 1}"
        selectedPhotoUri = null
        isVideo = false
        backgroundBlur = 0f
        backgroundBrightness = 1.0f
        backgroundOpacity = 1.0f
        wallpaperScale = 1.0f
        wallpaperOffsetX = 0f
        wallpaperOffsetY = 0f
        keyCornerRadius = 8
        selectedKeyBgColor = 0xCC1E1C2B
        selectedKeyTextColor = 0xFFFFFFFF
        selectedAccentColor = 0xFFA855F7
        selectedBorderColor = 0x44FFFFFF
        isGradient = false
        isEditing = true
    }

    fun editTheme(theme: KeyboardTheme) {
        editingThemeId = theme.id
        themeName = theme.name
        selectedPhotoUri = theme.photoUri
        isVideo = theme.isVideo
        backgroundBlur = theme.backgroundBlur
        backgroundBrightness = theme.backgroundBrightness
        backgroundOpacity = theme.backgroundOpacity
        wallpaperScale = preferences.customWallpaperScale
        wallpaperOffsetX = preferences.customWallpaperOffsetX
        wallpaperOffsetY = preferences.customWallpaperOffsetY
        keyCornerRadius = theme.keyCornerRadiusDp
        selectedKeyBgColor = theme.keyBgColor
        selectedKeyTextColor = theme.keyTextColor
        selectedAccentColor = theme.accentColor
        selectedBorderColor = theme.keyBorderColor
        isGradient = theme.isGradient
        isEditing = true
    }

    fun saveTheme() {
        val theme = KeyboardTheme(
            id = editingThemeId ?: "custom_${System.currentTimeMillis()}",
            name = themeName.ifBlank { "Custom Theme" },
            category = "My Custom Themes",
            bgPrimaryColor = 0xFF0D0B18,
            bgSecondaryColor = 0xFF19162B,
            isGradient = isGradient,
            keyBgColor = selectedKeyBgColor,
            keyTextColor = selectedKeyTextColor,
            keyBorderColor = selectedBorderColor,
            accentColor = selectedAccentColor,
            keyCornerRadiusDp = keyCornerRadius,
            photoUri = selectedPhotoUri,
            isVideo = isVideo,
            backgroundBlur = backgroundBlur,
            backgroundBrightness = backgroundBrightness,
            backgroundOpacity = backgroundOpacity,
            isCustom = true
        )
        themeRepository.saveCustomTheme(theme)
        customThemesList = themeRepository.getCustomThemes()
        preferences.activeThemeId = theme.id

        // Synchronize wallpaper properties for instant live apply across all keyboard views
        preferences.customWallpaperUri = selectedPhotoUri
        preferences.isCustomWallpaperVideo = isVideo
        preferences.customWallpaperBlur = backgroundBlur
        preferences.customWallpaperBrightness = backgroundBrightness
        preferences.customWallpaperOpacity = backgroundOpacity
        preferences.customWallpaperScale = wallpaperScale
        preferences.customWallpaperOffsetX = wallpaperOffsetX
        preferences.customWallpaperOffsetY = wallpaperOffsetY

        isEditing = false
        Toast.makeText(context, "Theme & Wallpaper Saved & Applied Live!", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "CUSTOM THEME EDITOR" else "MY CUSTOM THEMES",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isEditing) isEditing = false else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    if (isEditing) {
                        TextButton(onClick = { saveTheme() }) {
                            Text("SAVE", color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        IconButton(onClick = {
                            val json = themeRepository.exportThemesJson()
                            clipboardManager.setText(AnnotatedString(json))
                            Toast.makeText(context, "Themes JSON Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.Share, contentDescription = "Export", tint = TextSecondary)
                        }
                        IconButton(onClick = { showImportDialog = true }) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Import", tint = TextSecondary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackDeep)
            )
        },
        containerColor = BlackDeep
    ) { paddingValues ->
        if (isEditing) {
            // Theme Editor Screen
            val currentPreviewTheme = KeyboardTheme(
                id = editingThemeId ?: "temp",
                name = themeName,
                category = "Custom",
                bgPrimaryColor = 0xFF0D0B18,
                bgSecondaryColor = 0xFF19162B,
                isGradient = isGradient,
                keyBgColor = selectedKeyBgColor,
                keyTextColor = selectedKeyTextColor,
                keyBorderColor = selectedBorderColor,
                accentColor = selectedAccentColor,
                keyCornerRadiusDp = keyCornerRadius,
                photoUri = selectedPhotoUri,
                isVideo = isVideo,
                backgroundBlur = backgroundBlur,
                backgroundBrightness = backgroundBrightness,
                backgroundOpacity = backgroundOpacity,
                isCustom = true
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Text("LIVE PREVIEW", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = testText,
                        onValueChange = { testText = it },
                        placeholder = { Text("Type here to test your custom theme...", color = TextMuted) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackCard,
                            unfocusedContainerColor = BlackCard
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BlackSurface,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        KeyboardView(
                            theme = currentPreviewTheme,
                            preferences = preferences,
                            onTextInput = { testText += it },
                            onDelete = { if (testText.isNotEmpty()) testText = testText.dropLast(1) },
                            onEnter = { testText += "\n" },
                            onSpace = { testText += " " }
                        )
                    }
                }

                // Photo Selection
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("PHOTO & VIDEO BACKGROUND", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PHOTO", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        videoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("VIDEO", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                }

                                if (selectedPhotoUri != null) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedPhotoUri = null
                                            isVideo = false
                                            preferences.clearCustomWallpaper()
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonPink),
                                        border = BorderStroke(1.dp, NeonPink)
                                    ) {
                                        Text("REMOVE", fontSize = 11.sp)
                                    }
                                }
                            }

                            if (selectedPhotoUri != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isVideo) "Active Background: Looping Custom Video" else "Active Background: Custom Photo",
                                    color = if (isVideo) NeonCyan else ElectricPurpleLight,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (selectedPhotoUri != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text("Zoom & Scale: ${(wallpaperScale * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                                Slider(
                                    value = wallpaperScale,
                                    onValueChange = {
                                        wallpaperScale = it
                                        preferences.customWallpaperScale = it
                                    },
                                    valueRange = 0.5f..3.0f,
                                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pan X: ${wallpaperOffsetX.toInt()}dp", color = TextSecondary, fontSize = 11.sp)
                                        Slider(
                                            value = wallpaperOffsetX,
                                            onValueChange = {
                                                wallpaperOffsetX = it
                                                preferences.customWallpaperOffsetX = it
                                            },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pan Y: ${wallpaperOffsetY.toInt()}dp", color = TextSecondary, fontSize = 11.sp)
                                        Slider(
                                            value = wallpaperOffsetY,
                                            onValueChange = {
                                                wallpaperOffsetY = it
                                                preferences.customWallpaperOffsetY = it
                                            },
                                            valueRange = -100f..100f,
                                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricPurple)
                                        )
                                    }
                                }

                                Text("Blur: ${backgroundBlur.toInt()}dp", color = TextSecondary, fontSize = 12.sp)
                                Slider(
                                    value = backgroundBlur,
                                    onValueChange = { backgroundBlur = it },
                                    valueRange = 0f..25f,
                                    colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
                                )

                                Text("Brightness: ${(backgroundBrightness * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                                Slider(
                                    value = backgroundBrightness,
                                    onValueChange = { backgroundBrightness = it },
                                    valueRange = 0.2f..1.5f,
                                    colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
                                )

                                Text("Opacity: ${(backgroundOpacity * 100).toInt()}%", color = TextSecondary, fontSize = 12.sp)
                                Slider(
                                    value = backgroundOpacity,
                                    onValueChange = { backgroundOpacity = it },
                                    valueRange = 0.2f..1.0f,
                                    colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
                                )
                            }
                        }
                    }
                }

                // Key Shapes
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("KEY SHAPE", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val shapes = listOf(
                                    "Sharp" to 2,
                                    "Rounded" to 8,
                                    "Squircle" to 14,
                                    "Pill" to 24
                                )
                                shapes.forEach { (name, radius) ->
                                    val isSelected = keyCornerRadius == radius
                                    Surface(
                                        onClick = { keyCornerRadius = radius },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) ElectricPurple else BlackElevated,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Key Colors Palette
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("KEY COLOR & ACCENT", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))

                            val keyPalette = listOf(
                                0xCC1E1C2B, 0xCC000000, 0xCC2A2A2E, 0xCC1A3228,
                                0xCC153457, 0xCC3E1F6B, 0xCC4D1434, 0xCC45423E
                            )

                            Text("Key Background:", color = TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(keyPalette) { colorHex ->
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorHex))
                                            .border(
                                                2.dp,
                                                if (selectedKeyBgColor == colorHex) NeonCyan else Color.Transparent,
                                                CircleShape
                                            )
                                            .clickable { selectedKeyBgColor = colorHex }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val accentPalette = listOf(
                                0xFFA855F7, 0xFF00E5FF, 0xFFF43F5E, 0xFF22C55E,
                                0xFFF59E0B, 0xFF38BDF8, 0xFFFFFFFF, 0xFFEC4899
                            )

                            Text("Accent & Enter Color:", color = TextSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(accentPalette) { colorHex ->
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorHex))
                                            .border(
                                                2.dp,
                                                if (selectedAccentColor == colorHex) Color.White else Color.Transparent,
                                                CircleShape
                                            )
                                            .clickable { selectedAccentColor = colorHex }
                                    )
                                }
                            }
                        }
                    }
                }

                // Theme Name Input
                item {
                    OutlinedTextField(
                        value = themeName,
                        onValueChange = { themeName = it },
                        label = { Text("Theme Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackCard,
                            unfocusedContainerColor = BlackCard
                        )
                    )
                }

                item {
                    Button(
                        onClick = { saveTheme() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("SAVE & APPLY THEME", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        } else {
            // Custom Themes List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                item {
                    // Create New Custom Theme Banner
                    Surface(
                        onClick = { startNewTheme() },
                        shape = RoundedCornerShape(16.dp),
                        color = ElectricPurpleDark.copy(alpha = 0.25f),
                        border = BorderStroke(1.5.dp, ElectricPurple),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(76.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(ElectricPurple),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("CREATE PHOTO KEYBOARD", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Use your favorite picture & colors", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = ElectricPurple)
                        }
                    }
                }

                if (customThemesList.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = TextMuted, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No Custom Themes Yet", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tap the banner above to create your first photo theme!", color = TextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(customThemesList, key = { it.id }) { theme ->
                        val isApplied = preferences.activeThemeId == theme.id
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BlackCard,
                            border = BorderStroke(1.dp, if (isApplied) ElectricPurple else BlackBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(theme.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Text(if (theme.photoUri != null) "Photo Background" else "Custom Palette", color = NeonCyan, fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = {
                                            preferences.activeThemeId = theme.id
                                            Toast.makeText(context, "Theme Applied!", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isApplied) Color(0xFF22C55E) else ElectricPurple
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(if (isApplied) "APPLIED ✓" else "APPLY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { editTheme(theme) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = TextSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = {
                                        val duplicated = themeRepository.duplicateCustomTheme(theme)
                                        customThemesList = themeRepository.getCustomThemes()
                                        Toast.makeText(context, "Theme Duplicated!", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", modifier = Modifier.size(16.dp), tint = TextSecondary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Duplicate", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = {
                                        themeRepository.deleteCustomTheme(theme.id)
                                        customThemesList = themeRepository.getCustomThemes()
                                        Toast.makeText(context, "Theme Deleted", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = NeonPink)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Delete", color = NeonPink, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Themes Preset JSON", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    placeholder = { Text("Paste exported JSON here...", color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = themeRepository.importThemesJson(importJsonText)
                        if (success) {
                            customThemesList = themeRepository.getCustomThemes()
                            Toast.makeText(context, "Imported successfully!", Toast.LENGTH_SHORT).show()
                            showImportDialog = false
                        } else {
                            Toast.makeText(context, "Invalid JSON format", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Text("IMPORT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }
}
