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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

data class ToolbarToolMeta(
    val id: String,
    val name: String,
    val badge: String,
    val icon: ImageVector,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolbarEditorScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isToolbarEnabled by remember { mutableStateOf(preferences.isToolbarEnabled) }
    var activeTools by remember { mutableStateOf(preferences.toolbarTools) }
    var testInputText by remember { mutableStateOf("") }

    val allToolsCatalog = remember {
        listOf(
            ToolbarToolMeta("language", "Languages", "🌐", Icons.Default.Language, "Switch English, Urdu, Arabic & more"),
            ToolbarToolMeta("fonts", "Typing Style", "𝔈", Icons.Default.TextFields, "63+ Unicode & custom fonts"),
            ToolbarToolMeta("editing", "Smart Editing", "✎", Icons.Default.Edit, "Character variations & cursive styles"),
            ToolbarToolMeta("emoji", "iOS Emojis", "😊", Icons.Default.Mood, "Categorized emojis with skin tones"),
            ToolbarToolMeta("symbols", "Symbols ?123", "#+", Icons.Default.Numbers, "Fast access to secondary symbols"),
            ToolbarToolMeta("characters", "Mr X Characters", "★", Icons.Default.Star, "Aesthetic original symbols"),
            ToolbarToolMeta("custom_lib", "Custom Library", "📚", Icons.Default.CollectionsBookmark, "User fonts & symbols"),
            ToolbarToolMeta("unicode", "Exclusive Unicode", "💗", Icons.Default.AutoAwesome, "Rare aesthetic typography"),
            ToolbarToolMeta("clipboard", "Clipboard", "📋", Icons.Default.ContentPaste, "Pins, recent copies & search"),
            ToolbarToolMeta("themes", "Themes & Bubbles", "🎨", Icons.Default.Palette, "Stylish bubble & glass themes"),
            ToolbarToolMeta("transparent", "Glass Level", "💎", Icons.Default.Opacity, "Adjust live transparency blur"),
            ToolbarToolMeta("unicode_explorer", "Unicode Explorer", "🪐", Icons.Default.Category, "Glyphs & Unicode code-points"),
            ToolbarToolMeta("control_center", "Cyber Controls", "⚡", Icons.Default.Tune, "Feature switches & FX"),
            ToolbarToolMeta("macro_studio", "Macro Studio", "🎯", Icons.Default.PlayArrow, "Automated keystroke macros"),
            ToolbarToolMeta("scenes", "Context Scenes", "🎬", Icons.Default.MovieFilter, "Gaming, Coding, Stealth scenes"),
            ToolbarToolMeta("settings", "Keyboard Settings", "⚙️", Icons.Default.Settings, "Haptics, height & colors"),
            ToolbarToolMeta("floating", "Floating Keyboard", "📱", Icons.Default.OpenInFull, "Movable floating window")
        )
    }

    fun saveLayout(updatedList: List<String>, showToast: Boolean = true) {
        activeTools = updatedList
        preferences.toolbarTools = updatedList
        preferences.isToolbarEnabled = isToolbarEnabled
        if (showToast) {
            Toast.makeText(context, "Toolbar Updated & Applied to Live Keyboard!", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TOOLBAR EDITOR", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Fully customize buttons, order & visibility", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        preferences.resetToolbarTools()
                        activeTools = preferences.toolbarTools
                        isToolbarEnabled = true
                        preferences.isToolbarEnabled = true
                        Toast.makeText(context, "Toolbar Restored to Default!", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("RESET", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
            contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp)
        ) {
            // Live Testing & Preview Area
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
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
                            Text(
                                "LIVE TOOLBAR PREVIEW",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isToolbarEnabled) "${activeTools.size} Active Tools" else "Toolbar Hidden",
                                color = if (isToolbarEnabled) Color(0xFF4ADE80) else Color(0xFFF43F5E),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isToolbarEnabled && activeTools.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BlackSurface)
                                    .border(BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.4f)), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(activeTools) { toolId ->
                                    val meta = allToolsCatalog.find { it.id == toolId }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = BlackCard,
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(meta?.badge ?: "⚙️", fontSize = 13.sp)
                                            Text(
                                                text = meta?.name ?: toolId.replace("_", " ").uppercase(),
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (!isToolbarEnabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF261214))
                                    .border(BorderStroke(1.dp, Color(0xFFE11D48).copy(alpha = 0.4f)), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Toolbar is disabled. Toggle switch below to show it.", color = Color(0xFFFDA4AF), fontSize = 11.sp)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BlackSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Toolbar is empty. Add buttons from below.", color = TextMuted, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = testInputText,
                            onValueChange = { testInputText = it },
                            placeholder = { Text("Tap tools to test or type here...", color = TextMuted) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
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
                }
            }

            // Master Toolbar Visibility Toggle
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Toolbar on Keyboard", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Displays quick shortcuts bar above key rows", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isToolbarEnabled,
                            onCheckedChange = {
                                isToolbarEnabled = it
                                preferences.isToolbarEnabled = it
                                Toast.makeText(context, if (it) "Toolbar Enabled on Live Keyboard" else "Toolbar Hidden", Toast.LENGTH_SHORT).show()
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricPurple)
                        )
                    }
                }
            }

            // Active Tools Section Header & Remove All
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "ACTIVE BUTTONS (${activeTools.size}) — REORDER OR REMOVE",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (activeTools.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    saveLayout(emptyList())
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("REMOVE ALL", color = Color(0xFFF43F5E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Active Tools List with Reordering & Deletion
            if (activeTools.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No active buttons on toolbar.\nChoose from the list below to add buttons.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(activeTools) { index, toolId ->
                    val meta = allToolsCatalog.find { it.id == toolId }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Badge & Icon
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricPurple.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(meta?.badge ?: "⚙️", fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Name & Description
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meta?.name ?: toolId.replace("_", " ").uppercase(),
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = meta?.description ?: "Quick keyboard shortcut",
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }

                            // Rearrange ◀ (Left / Up)
                            IconButton(
                                onClick = {
                                    if (index > 0) {
                                        val mutable = activeTools.toMutableList()
                                        val temp = mutable[index]
                                        mutable[index] = mutable[index - 1]
                                        mutable[index - 1] = temp
                                        saveLayout(mutable, showToast = false)
                                    }
                                },
                                enabled = index > 0,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    contentDescription = "Move Left",
                                    tint = if (index > 0) NeonCyan else Color.DarkGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Rearrange ▶ (Right / Down)
                            IconButton(
                                onClick = {
                                    if (index < activeTools.size - 1) {
                                        val mutable = activeTools.toMutableList()
                                        val temp = mutable[index]
                                        mutable[index] = mutable[index + 1]
                                        mutable[index + 1] = temp
                                        saveLayout(mutable, showToast = false)
                                    }
                                },
                                enabled = index < activeTools.size - 1,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.ArrowForward,
                                    contentDescription = "Move Right",
                                    tint = if (index < activeTools.size - 1) NeonCyan else Color.DarkGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Remove (✕)
                            IconButton(
                                onClick = {
                                    val updated = activeTools.filterIndexed { i, _ -> i != index }
                                    saveLayout(updated)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color(0xFFF43F5E),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Available to Add Section
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "AVAILABLE BUTTONS TO ADD",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            val unselectedTools = allToolsCatalog.filterNot { activeTools.contains(it.id) }
            if (unselectedTools.isEmpty()) {
                item {
                    Text("All available tools are already added to your toolbar!", color = TextMuted, fontSize = 11.sp)
                }
            } else {
                items(unselectedTools) { toolMeta ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BlackSurface,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.05f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(toolMeta.badge, fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(toolMeta.name, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(toolMeta.description, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
                            }

                            Button(
                                onClick = {
                                    val updated = activeTools + toolMeta.id
                                    saveLayout(updated)
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("ADD", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
