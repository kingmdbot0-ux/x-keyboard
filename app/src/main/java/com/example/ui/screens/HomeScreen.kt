package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import com.example.ui.components.XLogoImage
import com.example.ui.components.LogoManager

data class HomeMenuItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color
)

@Composable
fun HomeScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var testInputText by remember { mutableStateOf("") }
    var showLiveTestKeyboard by remember { mutableStateOf(false) }
    var showLogoDialog by remember { mutableStateOf(false) }
    var logoKey by remember { mutableIntStateOf(0) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = LogoManager.saveCustomLogoFromUri(context, uri)
            if (savedPath != null) {
                preferences.customLogoUri = savedPath
                logoKey++
                Toast.makeText(context, "Custom photo applied to all X logos!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not load selected photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun isKeyboardEnabled(): Boolean {
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val enabledList = imm.enabledInputMethodList
            val myPackage = context.packageName
            enabledList.any { it.packageName == myPackage }
        } catch (_: Exception) {
            false
        }
    }

    val menuItems = listOf(
        HomeMenuItem("cyber_control_center", "Cyber Control Center", "MR X Command & Feature Toggles", Icons.Default.Tune, ElectricPurple),
        HomeMenuItem("themes", "Translucent Glass & Themes", "200+ Glass & Wallpapers", Icons.Default.Palette, ElectricPurple),
        HomeMenuItem("animated_wallpapers", "100+ Live Animated Wallpapers", "Real Particles, Galaxy & Waves", Icons.Default.AutoAwesome, NeonCyan),
        HomeMenuItem("key_styles", "1000+ Key Shape Styles", "Glass, 3D, Neon & Luxury", Icons.Default.Widgets, ElectricPurple),
        HomeMenuItem("custom_keys", "Custom Key Editor", "Individual Labels, Unicode & Colors", Icons.Default.Tune, NeonCyan),
        HomeMenuItem("toolbar_editor", "Toolbar Editor", "Rearrange, Add, Remove & Toggle Tools", Icons.Default.ViewStream, NeonCyan),
        HomeMenuItem("fonts", "Select Typing Style", "63+ Built-in & Custom Fonts", Icons.Default.TextFields, NeonPink),
        HomeMenuItem("manage_fonts", "Manage Font Visibility", "Hide/Unhide 63 Styles from Keyboard & Bar", Icons.Default.Visibility, NeonCyan),
        HomeMenuItem("custom_logo", "Custom Logo / Profile Photo", "Gallery Photo, Default & Removal", Icons.Default.AccountCircle, NeonPink),
        HomeMenuItem("unicode_explorer", "Unicode Explorer", "Universal Glyphs & Astronomy", Icons.Default.Category, NeonPink),
        HomeMenuItem("swipe_settings", "Swipe & Gestures", "Glide Typing, Trail & Spacebar Cursor", Icons.Default.Gesture, NeonPink),
        HomeMenuItem("world_fonts", "World Font Library", "Multilingual Scripts", Icons.Default.Language, NeonBlue),
        HomeMenuItem("mr_x", "Mr X Collection", "Original Characters", Icons.Default.Star, GoldAccent),
        HomeMenuItem("exclusive_unicode", "X Exclusive Unicode 💗", "Rare & Aesthetic Symbols", Icons.Default.AutoAwesome, NeonPink),
        HomeMenuItem("emojis", "iOS Emojis", "Thousands of Emojis", Icons.Default.Mood, Color(0xFFFACC15)),
        HomeMenuItem("kaomoji", "Kaomoji", "Japanese Emoticons", Icons.Default.SentimentSatisfiedAlt, Color(0xFF34D399)),
        HomeMenuItem("languages", "Languages", "Worldwide Layouts", Icons.Default.Translate, Color(0xFF38BDF8)),
        HomeMenuItem("clipboard", "Clipboard", "Pins & Copied History", Icons.Default.ContentPaste, Color(0xFFA78BFA)),
        HomeMenuItem("custom_collection", "My Custom Library", "Add Your Own Fonts & Symbols", Icons.Default.CollectionsBookmark, NeonCyan),
        HomeMenuItem("saved_designs", "My Saved Designs", "X Stylish Designer", Icons.Default.Brush, Color(0xFF4ADE80)),
        HomeMenuItem("settings", "Keyboard Settings", "Haptics, Height & Typing", Icons.Default.Settings, TextSecondary),
        HomeMenuItem("about", "About Mr X", "Creator & Story", Icons.Default.Info, ElectricPurpleLight),
        HomeMenuItem("support", "Official Support", "Help & Official Email", Icons.Default.HeadsetMic, NeonCyan)
    )

    Scaffold(
        containerColor = BlackDeep,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                // Top Header Branding
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    1.5.dp,
                                    Brush.linearGradient(listOf(ElectricPurple, NeonCyan)),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { showLogoDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            XLogoImage(
                                modifier = Modifier.fillMaxSize(),
                                contentDescription = "X Logo Profile Photo (Tap to change)",
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "X-KEYBOARD",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Type Without Limits",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }

                    // By Mr X Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ElectricPurpleDark.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "Mr X ❤️",
                            color = ElectricPurpleLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Quick Activation Dual Banner: Step 1 Enable, Step 2 Select
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Enable Keyboard
                    Surface(
                        onClick = {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, if (isKeyboardEnabled()) Color(0xFF22C55E).copy(alpha = 0.5f) else ElectricPurple.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isKeyboardEnabled()) Color(0xFF22C55E).copy(alpha = 0.2f) else ElectricPurple.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isKeyboardEnabled()) Icons.Default.Check else Icons.Default.ToggleOn,
                                    contentDescription = null,
                                    tint = if (isKeyboardEnabled()) Color(0xFF22C55E) else ElectricPurple,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "1. Enable",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isKeyboardEnabled()) "Enabled ✓" else "In Settings",
                                    color = if (isKeyboardEnabled()) Color(0xFF22C55E) else TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // 2. Select Keyboard
                    Surface(
                        onClick = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.showInputMethodPicker()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(NeonCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Keyboard,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "2. Select",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Switch IME",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Live Playground Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Live Typing Playground",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            TextButton(
                                onClick = {
                                    focusManager.clearFocus(force = true)
                                    showLiveTestKeyboard = !showLiveTestKeyboard
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (showLiveTestKeyboard) "Hide Keyboard" else "Test Here",
                                    color = ElectricPurpleLight,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = testInputText,
                            onValueChange = { testInputText = it },
                            placeholder = { Text("Tap to test typing in real-time...", color = TextMuted) },
                            readOnly = showLiveTestKeyboard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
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

                        if (showLiveTestKeyboard) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val activeTheme = themeRepository.getThemeById(preferences.activeThemeId)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BlackSurface,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                KeyboardView(
                                    theme = activeTheme,
                                    preferences = preferences,
                                    onTextInput = { testInputText += it },
                                    onDelete = { if (testInputText.isNotEmpty()) testInputText = testInputText.dropLast(1) },
                                    onEnter = { testInputText += "\n" },
                                    onSpace = { testInputText += " " }
                                )
                            }
                        }
                    }
                }
            }

            // Section Title
            item {
                Text(
                    text = "KEYBOARD EXPLORER",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Grid of 14 core modules
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val chunked = menuItems.chunked(2)
                    chunked.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                Surface(
                                    onClick = {
                                        focusManager.clearFocus(force = true)
                                        if (item.id == "custom_logo") {
                                            showLogoDialog = true
                                        } else {
                                            onNavigate(item.id)
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = BlackCard,
                                    border = BorderStroke(1.dp, BlackBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(120.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(item.iconTint.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = item.iconTint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = item.title,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.subtitle,
                                                color = TextSecondary.copy(alpha = 0.9f),
                                                fontSize = 10.5.sp,
                                                lineHeight = 13.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showLogoDialog) {
        AlertDialog(
            onDismissRequest = { showLogoDialog = false },
            title = {
                Text(
                    text = "CUSTOM LOGO / PROFILE PHOTO",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .border(
                                2.5.dp,
                                Brush.linearGradient(listOf(ElectricPurple, NeonCyan)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        key(logoKey) {
                            XLogoImage(
                                modifier = Modifier.fillMaxSize(),
                                shape = CircleShape,
                                contentDescription = "Custom Logo Preview"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (!preferences.customLogoUri.isNullOrBlank()) "Custom Gallery Photo Active" else "MR X Reference Photo Logo Active",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Upload your own picture from phone gallery to apply to all X logo locations in the app and keyboard without distortion.",
                        color = TextSecondary,
                        fontSize = 11.5.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Change Photo Button
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo (From Gallery)", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Remove Photo Button
                    Button(
                        onClick = {
                            LogoManager.removeCustomLogo(context)
                            logoKey++
                            Toast.makeText(context, "Custom photo removed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BlackSurface),
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove Photo", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Restore Default X Logo Button
                    OutlinedButton(
                        onClick = {
                            LogoManager.removeCustomLogo(context)
                            logoKey++
                            Toast.makeText(context, "Restored default reference X logo", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restore Default X Logo", color = ElectricPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLogoDialog = false }) {
                    Text("Done", color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = BlackCard,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
