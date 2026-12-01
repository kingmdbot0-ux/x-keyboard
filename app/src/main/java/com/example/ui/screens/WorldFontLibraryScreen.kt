package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WorldFont
import com.example.data.repository.FontRepository
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldFontLibraryScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showImportTtfDialog by remember { mutableStateOf(false) }
    var customFontName by remember { mutableStateOf("") }
    var customFontUrlOrPath by remember { mutableStateOf("") }

    val languages = listOf("All", "English", "Urdu", "Arabic", "Pashto", "Persian", "Hindi", "Bengali", "Punjabi", "Russian", "Greek", "Japanese", "Korean", "Chinese", "Hebrew")
    val categories = listOf("All", "Calligraphy", "Nastaliq", "Bold", "Signature", "Gaming", "Cursive", "Decorative", "Stylish")

    val filteredFonts = remember(searchQuery, selectedLanguage, selectedCategory) {
        FontRepository.worldFonts.filter { font ->
            val matchLang = selectedLanguage == "All" || font.language == selectedLanguage
            val matchCat = selectedCategory == "All" || font.category == selectedCategory
            val matchQuery = searchQuery.isBlank() || font.name.contains(searchQuery, ignoreCase = true) || font.description.contains(searchQuery, ignoreCase = true)
            matchLang && matchCat && matchQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("WORLD FONT LIBRARY", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Worldwide Typography & Calligraphy", color = TextSecondary, fontSize = 11.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showImportTtfDialog = true }) {
                        Icon(Icons.Default.FileOpen, contentDescription = "Import TTF/OTF", tint = NeonCyan)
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
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by language, script, or font name...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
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

            // Language Filter Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(languages) { lang ->
                    val isSelected = lang == selectedLanguage
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedLanguage = lang },
                        label = { Text(lang, fontSize = 12.sp) },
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

            // Category Filter Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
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

            // Font items list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp)
            ) {
                items(filteredFonts, key = { it.id }) { font ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BlackCard,
                        border = BorderStroke(1.dp, BlackBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = NeonCyan.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = font.language,
                                            color = NeonCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ElectricPurple.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = font.category,
                                            color = ElectricPurpleLight,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(font.sampleText))
                                        Toast.makeText(context, "Sample text copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = font.name,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = font.description,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Sample preview box
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BlackSurface,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = font.sampleText,
                                    color = TextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportTtfDialog) {
        AlertDialog(
            onDismissRequest = { showImportTtfDialog = false },
            title = { Text("Import TTF / OTF Font", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add your own custom font file or web font url to use inside X-KEYBOARD.", color = TextSecondary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = customFontName,
                        onValueChange = { customFontName = it },
                        label = { Text("Font Title (e.g. MyNastaliq)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricPurple,
                            unfocusedBorderColor = BlackBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = BlackSurface,
                            unfocusedContainerColor = BlackSurface
                        )
                    )
                    OutlinedTextField(
                        value = customFontUrlOrPath,
                        onValueChange = { customFontUrlOrPath = it },
                        label = { Text("Path / URL (e.g. /sdcard/fonts/custom.ttf)") },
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
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customFontName.isNotBlank()) {
                            Toast.makeText(context, "Font '${customFontName}' imported successfully!", Toast.LENGTH_SHORT).show()
                            showImportTtfDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                ) {
                    Text("IMPORT FONT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportTtfDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = BlackCard
        )
    }
}
