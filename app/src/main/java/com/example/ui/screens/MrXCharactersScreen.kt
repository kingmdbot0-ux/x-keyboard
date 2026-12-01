package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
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
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.MrXCharacterRepository
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MrXCharactersScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var composedText by remember { mutableStateOf("") }
    val categories = listOf(
        "Custom Small",
        "Greek & Math",
        "Stylish Characters",
        "Decorative Symbols",
        "Urdu & Arabic Marks",
        "A-Z Mapping"
    )
    var selectedCategory by remember { mutableStateOf("Custom Small") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MR X ORIGINAL CHARACTERS", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Authentic Unicode Symbols & Marks", color = NeonCyan, fontSize = 11.sp)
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
            // Text Composer Box
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BlackCard,
                border = BorderStroke(1.dp, BlackBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("COMPOSER (TAP TO INSERT)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row {
                            if (composedText.isNotEmpty()) {
                                IconButton(onClick = { composedText = "" }, modifier = Modifier.size(30.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (composedText.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(composedText))
                                        Toast.makeText(context, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ElectricPurpleLight, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = composedText,
                        onValueChange = { composedText = it },
                        placeholder = { Text("Characters you tap will appear here...", color = TextMuted) },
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
                }
            }

            // Categories Row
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

            // Grid or List of Characters
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                if (selectedCategory == "A-Z Mapping") {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
                    ) {
                        items(MrXCharacterRepository.alphabetMappings) { entry ->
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${entry.standardChar} →",
                                        color = ElectricPurpleLight,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(44.dp)
                                    )

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        items(entry.stylishVariants) { variant ->
                                            Surface(
                                                onClick = {
                                                    composedText += variant
                                                    clipboardManager.setText(AnnotatedString(variant))
                                                    Toast.makeText(context, "Added $variant (Copied)", Toast.LENGTH_SHORT).show()
                                                },
                                                shape = RoundedCornerShape(8.dp),
                                                color = BlackSurface,
                                                border = BorderStroke(1.dp, BlackBorder),
                                                modifier = Modifier.size(width = 44.dp, height = 40.dp)
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Text(variant, color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val characters = when (selectedCategory) {
                        "Custom Small" -> MrXCharacterRepository.customSmallLetters
                        "Greek & Math" -> MrXCharacterRepository.greekAndMath
                        "Stylish Characters" -> MrXCharacterRepository.stylishCharacters
                        "Decorative Symbols" -> MrXCharacterRepository.decorativeSymbols
                        "Urdu & Arabic Marks" -> MrXCharacterRepository.urduAndArabicMarks
                        else -> emptyList()
                    }

                    val minCellWidth = if (selectedCategory == "Decorative Symbols" || selectedCategory == "Urdu & Arabic Marks") 80.dp else 52.dp

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minCellWidth),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
                    ) {
                        items(characters) { char ->
                            Surface(
                                onClick = {
                                    composedText += char
                                    clipboardManager.setText(AnnotatedString(char))
                                    Toast.makeText(context, "Inserted & Copied!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = BlackCard,
                                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.35f)),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = char,
                                        color = TextPrimary,
                                        fontSize = if (char.length > 3) 14.sp else 18.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
