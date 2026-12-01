package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import com.example.ui.components.XLogoImage
import com.example.ui.components.LogoManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit,
    onNavigateToVisibilityManager: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var customLogoKey by remember { mutableIntStateOf(0) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = LogoManager.saveCustomLogoFromUri(context, uri)
            if (savedPath != null) {
                preferences.customLogoUri = savedPath
                customLogoKey++
                Toast.makeText(context, "Custom Logo applied across app and keyboard!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to import selected photo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var fontStyleBarEnabled by remember { mutableStateOf(preferences.isFontStyleBarEnabled) }
    var fontBarTransparency by remember { mutableFloatStateOf(preferences.fontBarTransparency) }
    var fontBarHeight by remember { mutableFloatStateOf(preferences.fontBarHeightDp.toFloat()) }
    var fontBarHighlight by remember { mutableStateOf(preferences.isFontBarHighlightEnabled) }

    var vibrationEnabled by remember { mutableStateOf(preferences.isVibrationEnabled) }
    var vibrationStrength by remember { mutableFloatStateOf(preferences.vibrationStrength.toFloat()) }
    var soundEnabled by remember { mutableStateOf(preferences.isSoundEnabled) }
    var keyboardHeight by remember { mutableFloatStateOf(preferences.keyboardHeightDp.toFloat()) }
    var numberRowEnabled by remember { mutableStateOf(preferences.isNumberRowEnabled) }
    var autoCapEnabled by remember { mutableStateOf(preferences.isAutoCapitalizationEnabled) }
    var doubleSpacePeriod by remember { mutableStateOf(preferences.isDoubleSpacePeriodEnabled) }
    var spacebarCursor by remember { mutableStateOf(preferences.isSpacebarCursorEnabled) }
    var romanUrdu by remember { mutableStateOf(preferences.isRomanUrduSuggestionsEnabled) }
    var autoTextColor by remember { mutableStateOf(preferences.isAutoTextColorEnabled) }
    var customKeyTextColor by remember { mutableLongStateOf(preferences.customKeyTextColor) }
    var customToolbarIconColor by remember { mutableLongStateOf(preferences.customToolbarIconColor) }
    var customSymbolColor by remember { mutableLongStateOf(preferences.customSymbolColor) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("KEYBOARD SETTINGS", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp)
        ) {
            // Haptics & Feedback
            item {
                Text("FEEDBACK & HAPTICS", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Keypress Vibration", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Haptic vibration on key touch", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = vibrationEnabled,
                                onCheckedChange = {
                                    vibrationEnabled = it
                                    preferences.isVibrationEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }

                        if (vibrationEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Vibration Strength: ${vibrationStrength.toInt()}ms", color = TextSecondary, fontSize = 12.sp)
                            Slider(
                                value = vibrationStrength,
                                onValueChange = {
                                    vibrationStrength = it
                                    preferences.vibrationStrength = it.toInt()
                                },
                                valueRange = 10f..80f,
                                colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
                            )
                        }

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Keypress Sound", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Audible click when tapping keys", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = soundEnabled,
                                onCheckedChange = {
                                    soundEnabled = it
                                    preferences.isSoundEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }
                    }
                }
            }

            // Keyboard Layout & Height
            item {
                Text("SIZE & LAYOUT", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Keyboard Height: ${keyboardHeight.toInt()} dp", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Adjust height for one-handed or large screen typing", color = TextSecondary, fontSize = 11.sp)
                        Slider(
                            value = keyboardHeight,
                            onValueChange = {
                                keyboardHeight = it
                                preferences.keyboardHeightDp = it.toInt()
                            },
                            valueRange = 200f..380f,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                        )

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dedicated Number Row", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Show 0-9 digits permanently on top", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = numberRowEnabled,
                                onCheckedChange = {
                                    numberRowEnabled = it
                                    preferences.isNumberRowEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Spacebar Cursor Navigation", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Slide across the spacebar to move typing cursor", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = spacebarCursor,
                                onCheckedChange = {
                                    spacebarCursor = it
                                    preferences.isSpacebarCursorEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }
                    }
                }
            }

            // DAY MODE, NIGHT MODE, AUTO MODE (Connected directly to real Android InputMethodService)
            item {
                Text("APPEARANCE MODE (DAY / NIGHT / AUTO)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrightnessAuto,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text("Automatic System Theme", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Adapts text & controls automatically to phone Dark/Light mode", color = TextSecondary, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val isSysDark = preferences.isSystemDark(context)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSysDark) ElectricPurple.copy(alpha = 0.15f) else GoldAccent.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, if (isSysDark) ElectricPurple.copy(alpha = 0.4f) else GoldAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSysDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = if (isSysDark) ElectricPurple else GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isSysDark) "Device in Dark Mode — White/Light foregrounds active" else "Device in Light Mode — Black/Dark foregrounds active",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Keyboard Color & Contrast
            item {
                Text("KEYBOARD COLOR & CONTRAST", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Automatic Text Color", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Intelligently ensures high contrast and prevents invisible text", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = autoTextColor,
                                onCheckedChange = {
                                    autoTextColor = it
                                    preferences.isAutoTextColorEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }

                        if (!autoTextColor) {
                            Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                            Text("Custom Key Text Color", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            val colorOptions = listOf(
                                "White" to 0xFFFFFFFFL,
                                "Dark" to 0xFF111115L,
                                "Purple" to 0xFFA855F7L,
                                "Cyan" to 0xFF00E5FFL,
                                "Gold" to 0xFFFFD700L,
                                "Emerald" to 0xFF10B981L
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorOptions) { (name, hex) ->
                                    val isSel = customKeyTextColor == hex
                                    Surface(
                                        onClick = {
                                            customKeyTextColor = hex
                                            preferences.customKeyTextColor = hex
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(hex),
                                        border = BorderStroke(2.dp, if (isSel) ElectricPurple else Color.White.copy(alpha = 0.3f)),
                                        modifier = Modifier.size(36.dp)
                                    ) {}
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Custom Toolbar Icon Color", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorOptions) { (name, hex) ->
                                    val isSel = customToolbarIconColor == hex
                                    Surface(
                                        onClick = {
                                            customToolbarIconColor = hex
                                            preferences.customToolbarIconColor = hex
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(hex),
                                        border = BorderStroke(2.dp, if (isSel) NeonCyan else Color.White.copy(alpha = 0.3f)),
                                        modifier = Modifier.size(36.dp)
                                    ) {}
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Custom Symbol & Number Color", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(colorOptions) { (name, hex) ->
                                    val isSel = customSymbolColor == hex
                                    Surface(
                                        onClick = {
                                            customSymbolColor = hex
                                            preferences.customSymbolColor = hex
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(hex),
                                        border = BorderStroke(2.dp, if (isSel) NeonCyan else Color.White.copy(alpha = 0.3f)),
                                        modifier = Modifier.size(36.dp)
                                    ) {}
                                }
                            }
                        }

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        OutlinedButton(
                            onClick = {
                                preferences.resetKeyColors()
                                autoTextColor = preferences.isAutoTextColorEnabled
                                customKeyTextColor = preferences.customKeyTextColor
                                customToolbarIconColor = preferences.customToolbarIconColor
                                customSymbolColor = preferences.customSymbolColor
                                Toast.makeText(context, "Colors reset to defaults", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset to Default Colors", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Typing Features
            item {
                Text("TEXT & INPUT RULES", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Double-Space Full Stop", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Inserts period and space when pressing space twice", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = doubleSpacePeriod,
                                onCheckedChange = {
                                    doubleSpacePeriod = it
                                    preferences.isDoubleSpacePeriodEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto Capitalization", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Capitalize the first letter of each sentence", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = autoCapEnabled,
                                onCheckedChange = {
                                    autoCapEnabled = it
                                    preferences.isAutoCapitalizationEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }

                        Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Roman Urdu Dictionary", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Suggests Roman Urdu terms alongside English", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = romanUrdu,
                                onCheckedChange = {
                                    romanUrdu = it
                                    preferences.isRomanUrduSuggestionsEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                            )
                        }
                    }
                }
            }

            // --- CUSTOM LOGO & PROFILE PHOTO ---
            item {
                Text("CUSTOM LOGO & PROFILE PHOTO", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .border(
                                        2.dp,
                                        androidx.compose.ui.graphics.Brush.linearGradient(listOf(ElectricPurple, NeonCyan)),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                key(customLogoKey) {
                                    XLogoImage(
                                        modifier = Modifier.fillMaxSize(),
                                        shape = RoundedCornerShape(14.dp),
                                        contentDescription = "Active X Logo"
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!preferences.customLogoUri.isNullOrBlank()) "Custom Gallery Photo" else "MR X Reference Photo Logo",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Applies across all app icons, toolbar badges, and logo displays without distortion.",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Change Photo
                            Button(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Change Photo", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Remove Photo
                            Button(
                                onClick = {
                                    LogoManager.removeCustomLogo(context)
                                    customLogoKey++
                                    Toast.makeText(context, "Custom photo removed", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlackSurface),
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Restore Default X Logo
                            OutlinedButton(
                                onClick = {
                                    LogoManager.removeCustomLogo(context)
                                    customLogoKey++
                                    Toast.makeText(context, "Restored default reference X logo", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restore Default", color = ElectricPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // --- FONT STYLE BAR SETTINGS ---
            item {
                Text("KEYBOARD LAYOUT → FONT STYLE BAR", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Show Font Style Bar", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Horizontal scrollable font bar directly below toolbar and above keys", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = fontStyleBarEnabled,
                                onCheckedChange = {
                                    fontStyleBarEnabled = it
                                    preferences.isFontStyleBarEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonCyan)
                            )
                        }

                        if (fontStyleBarEnabled) {
                            Divider(color = BlackBorder, modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Selected Font Highlight", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Visually highlights the currently active typing font", color = TextSecondary, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = fontBarHighlight,
                                    onCheckedChange = {
                                        fontBarHighlight = it
                                        preferences.isFontBarHighlightEnabled = it
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Font Bar Height: ${fontBarHeight.toInt()} dp", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Slider(
                                value = fontBarHeight,
                                onValueChange = {
                                    fontBarHeight = it
                                    preferences.fontBarHeightDp = it.toInt()
                                },
                                valueRange = 30f..50f,
                                steps = 10,
                                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Font Bar Transparency: ${(fontBarTransparency * 100).toInt()}%", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Slider(
                                value = fontBarTransparency,
                                onValueChange = {
                                    fontBarTransparency = it
                                    preferences.fontBarTransparency = it
                                },
                                valueRange = 0.2f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = ElectricPurple, activeTrackColor = ElectricPurple)
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    preferences.restoreDefaultFontStyleBarSettings()
                                    fontStyleBarEnabled = preferences.isFontStyleBarEnabled
                                    fontBarTransparency = preferences.fontBarTransparency
                                    fontBarHeight = preferences.fontBarHeightDp.toFloat()
                                    fontBarHighlight = preferences.isFontBarHighlightEnabled
                                    Toast.makeText(context, "Font bar restored to defaults", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Restore Default Appearance", color = NeonCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // --- SELECT TYPE STYLE & FONT VISIBILITY ---
            item {
                Text("SELECT TYPE STYLE → MANAGE FONT VISIBILITY", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Manage Font Visibility", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Individually hide or unhide any of the 63 font styles from the keyboard and bar.", color = TextSecondary, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                onNavigateToVisibilityManager?.invoke()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Font Visibility Manager", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
