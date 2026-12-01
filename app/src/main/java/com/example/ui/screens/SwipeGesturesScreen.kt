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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeGesturesScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isSwipeTyping by remember { mutableStateOf(preferences.isSwipeTypingEnabled) }
    var isSwipeTrail by remember { mutableStateOf(preferences.isSwipeTrailEnabled) }
    var trailColor by remember { mutableLongStateOf(preferences.swipeTrailColor) }
    var isSpacebarCursor by remember { mutableStateOf(preferences.isSpacebarSwipeCursorEnabled) }
    var isSectionSwipe by remember { mutableStateOf(preferences.isSectionSwipeEnabled) }
    var isSwipeDelete by remember { mutableStateOf(preferences.isSwipeDeleteEnabled) }
    var testText by remember { mutableStateOf("") }

    val trailColors = listOf(
        0xFFA855F7L to "Neon Purple",
        0xFF00E5FFL to "Neon Cyan",
        0xFFF43F5EL to "Rose Pink",
        0xFF10B981L to "Emerald",
        0xFFF59E0BL to "Electric Amber",
        0xFF38BDF8L to "Sky Blue",
        0xFFFFFFFFL to "Pure White"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("SWIPE & GESTURES SETTINGS", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Swipe Typing, Spacebar Cursor & Section Switching", color = TextSecondary, fontSize = 11.sp)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            // Live Test Area
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "GESTURE TEST PLAYGROUND",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = testText,
                            onValueChange = { testText = it },
                            placeholder = { Text("Slide across keys below to test swipe typing live...", color = TextMuted) },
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

                        Spacer(modifier = Modifier.height(10.dp))

                        // Interactive Mini Keyboard for Swipe Testing
                        val theme = remember { themeRepository.getThemeById(preferences.activeThemeId) }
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
                }
            }

            // 1. Swipe Typing (Glide Typing) — VIP FIX: there is no glide decoder
            // in the keyboard yet, so this is honestly labelled Coming Soon and
            // disabled instead of pretending to work.
            item {
                GestureSettingCard(
                    title = "Swipe Typing (Glide Typing) — Coming Soon",
                    subtitle = "Ye feature abhi keyboard mein maujood nahi hai. Jald aa raha hai — switch is liye band hai taake koi ghalat fehmi na ho.",
                    checked = false,
                    onCheckedChange = {
                        Toast.makeText(context, "Swipe Typing: Coming Soon", Toast.LENGTH_SHORT).show()
                    },
                    enabled = false
                )
            }

            // 2. Visual Swipe Trail
            item {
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
                                Text("Visual Swipe Trail", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Display a smooth glowing colored trail following your finger path.", color = TextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = isSwipeTrail,
                                onCheckedChange = {
                                    isSwipeTrail = it
                                    preferences.isSwipeTrailEnabled = it
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = ElectricPurple
                                )
                            )
                        }

                        if (isSwipeTrail) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Trail Color:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(trailColors) { (colorLong, colorName) ->
                                    val isSelected = trailColor == colorLong
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorLong))
                                            .border(
                                                BorderStroke(if (isSelected) 2.5.dp else 1.dp, if (isSelected) Color.White else BlackBorder),
                                                CircleShape
                                            )
                                            .clickable {
                                                trailColor = colorLong
                                                preferences.swipeTrailColor = colorLong
                                                Toast.makeText(context, "Trail Color: $colorName", Toast.LENGTH_SHORT).show()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Spacebar Swipe Cursor Control
            item {
                GestureSettingCard(
                    title = "Spacebar Swipe Cursor Control",
                    subtitle = "Slide left or right across the spacebar to smoothly position the text cursor without typing spaces.",
                    checked = isSpacebarCursor,
                    onCheckedChange = {
                        isSpacebarCursor = it
                        preferences.isSpacebarSwipeCursorEnabled = it
                    }
                )
            }

            // 4. Keyboard Section Swipe Navigation
            item {
                GestureSettingCard(
                    title = "Keyboard Section Swipe",
                    subtitle = "Swipe horizontally across the keyboard to transition between Letters, Numbers, and Symbols.",
                    checked = isSectionSwipe,
                    onCheckedChange = {
                        isSectionSwipe = it
                        preferences.isSectionSwipeEnabled = it
                    }
                )
            }

            // 5. Swipe Backspace for Word Deletion
            item {
                GestureSettingCard(
                    title = "Swipe Backspace for Word Deletion",
                    subtitle = "Slide left from the backspace key to delete entire words at once.",
                    checked = isSwipeDelete,
                    onCheckedChange = {
                        isSwipeDelete = it
                        preferences.isSwipeDeleteEnabled = it
                    }
                )
            }

            // Reset Defaults Button
            item {
                Button(
                    onClick = {
                        // Swipe typing stays off (Coming Soon — no decoder yet)
                        preferences.isSwipeTrailEnabled = true
                        preferences.swipeTrailColor = 0xFFA855F7L
                        preferences.isSpacebarSwipeCursorEnabled = true
                        preferences.isSectionSwipeEnabled = true
                        preferences.isSwipeDeleteEnabled = true
                        isSwipeTyping = false
                        isSwipeTrail = true
                        trailColor = 0xFFA855F7L
                        isSpacebarCursor = true
                        isSectionSwipe = true
                        isSwipeDelete = true
                        Toast.makeText(context, "Gestures reset to default!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlackCard),
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("RESTORE DEFAULT GESTURE SETTINGS", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GestureSettingCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, if (checked) ElectricPurple.copy(alpha = 0.5f) else BlackBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = TextSecondary, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = ElectricPurple
                )
            )
        }
    }
}
