package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.EmojiRepository
import com.example.data.repository.KaomojiRepository
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiKaomojiScreen(
    initialTabIsEmoji: Boolean = true,
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var isEmojiTab by remember { mutableStateOf(initialTabIsEmoji) }
    var searchQuery by remember { mutableStateOf("") }
    var comboMakerText by remember { mutableStateOf("") }

    val emojiCategories = EmojiRepository.categories.keys.toList()
    var selectedEmojiCategory by remember { mutableStateOf(emojiCategories.first()) }

    val kaomojiCategories = KaomojiRepository.categories.keys.toList()
    var selectedKaomojiCategory by remember { mutableStateOf(kaomojiCategories.first()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { isEmojiTab = true },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isEmojiTab) ElectricPurple else Color.Transparent,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                "IOS EMOJIS",
                                color = if (isEmojiTab) Color.White else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        Surface(
                            onClick = { isEmojiTab = false },
                            shape = RoundedCornerShape(8.dp),
                            color = if (!isEmojiTab) ElectricPurple else Color.Transparent
                        ) {
                            Text(
                                "MASSIVE KAOMOJI",
                                color = if (!isEmojiTab) Color.White else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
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
            // Combination Maker Bar
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BlackCard,
                border = BorderStroke(1.dp, BlackBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("EMOJI COMBINATION MAKER", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (comboMakerText.isBlank()) "Tap emojis below to build combos..." else comboMakerText,
                            color = if (comboMakerText.isBlank()) TextMuted else TextPrimary,
                            fontSize = 17.sp,
                            maxLines = 1
                        )
                    }
                    if (comboMakerText.isNotEmpty()) {
                        IconButton(onClick = { comboMakerText = "" }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(comboMakerText))
                            Toast.makeText(context, "Combo Copied!", Toast.LENGTH_SHORT).show()
                        }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (isEmojiTab) {
                // Category row for emojis
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(emojiCategories) { cat ->
                        val isSelected = cat == selectedEmojiCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedEmojiCategory = cat },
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

                val emojis = EmojiRepository.categories[selectedEmojiCategory] ?: emptyList()
                val isComboCat = selectedEmojiCategory == "Combos & Aesthetics"

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(if (isComboCat) 80.dp else 46.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    items(emojis) { emoji ->
                        Surface(
                            onClick = {
                                comboMakerText += emoji
                                clipboardManager.setText(AnnotatedString(emoji))
                                Toast.makeText(context, "Copied $emoji", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = BlackCard,
                            border = BorderStroke(1.dp, BlackBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = if (isComboCat) 15.sp else 23.sp)
                            }
                        }
                    }
                }
            } else {
                // Category row for Kaomoji
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(kaomojiCategories) { cat ->
                        val isSelected = cat == selectedKaomojiCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedKaomojiCategory = cat },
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

                val kaomojis = KaomojiRepository.categories[selectedKaomojiCategory] ?: emptyList()
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(140.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
                ) {
                    items(kaomojis) { km ->
                        Surface(
                            onClick = {
                                comboMakerText += " $km"
                                clipboardManager.setText(AnnotatedString(km))
                                Toast.makeText(context, "Copied $km", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = BlackCard,
                            border = BorderStroke(1.dp, BlackBorder),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = km,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
