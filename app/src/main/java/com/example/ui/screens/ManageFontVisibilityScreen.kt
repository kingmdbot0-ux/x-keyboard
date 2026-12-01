package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.UnicodeFontStyle
import com.example.data.repository.FontRepository
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageFontVisibilityScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var updateTrigger by remember { mutableIntStateOf(0) }

    val allStyles = remember(updateTrigger) { FontRepository.getAllStyles(context) }
    val hiddenSet = remember(preferences.hiddenFontStylesJson, updateTrigger) {
        preferences.getHiddenFontStyleIds()
    }

    val visibleCount = allStyles.size - hiddenSet.size

    val filteredStyles = remember(allStyles, hiddenSet, searchQuery) {
        if (searchQuery.isBlank()) {
            allStyles
        } else {
            allStyles.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true) ||
                it.previewText.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "MANAGE FONT VISIBILITY",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Visible: $visibleCount / ${allStyles.size} Styles",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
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
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp)
        ) {
            // Bulk Controls Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "BULK VISIBILITY CONTROLS",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Show All
                            Button(
                                onClick = {
                                    preferences.showAllFontStyles()
                                    updateTrigger++
                                    Toast.makeText(context, "All 63 font styles are now visible!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Show All", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Hide All
                            Button(
                                onClick = {
                                    // Hide all except "normal" standard so basic typing remains intact
                                    val optionalIds = allStyles.filter { it.id != "normal" }.map { it.id }
                                    preferences.hideAllFontStyles(optionalIds)
                                    // If active style was hidden, reset to normal
                                    if (preferences.activeFontStyleId != "normal") {
                                        preferences.activeFontStyleId = "normal"
                                    }
                                    updateTrigger++
                                    Toast.makeText(context, "All optional font styles hidden from live keyboard", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BlackSurface),
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hide All", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Restore Default
                            OutlinedButton(
                                onClick = {
                                    preferences.restoreDefaultFontVisibility()
                                    updateTrigger++
                                    Toast.makeText(context, "Default font visibility restored", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.6f)),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restore", color = ElectricPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search font styles...", color = TextMuted, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextMuted)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BlackCard,
                        unfocusedContainerColor = BlackCard,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = BlackBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Styles List
            items(filteredStyles, key = { it.id }) { style ->
                val isHidden = hiddenSet.contains(style.id)
                val isVisible = !isHidden

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isVisible) BlackCard else BlackCard.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (isVisible) BlackBorder else BlackBorder.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = style.name,
                                    color = if (isVisible) TextPrimary else TextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                // Visibility Badge
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isVisible) NeonCyan.copy(alpha = 0.15f) else Color(0x33F43F5E),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isVisible) NeonCyan.copy(alpha = 0.5f) else Color(0x88F43F5E)
                                    )
                                ) {
                                    Text(
                                        text = if (isVisible) "VISIBLE" else "HIDDEN",
                                        color = if (isVisible) NeonCyan else Color(0xFFFF5252),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Sample preview
                            val sample = if (style.previewText.isNotBlank()) style.previewText else style.name
                            Text(
                                text = sample,
                                color = if (isVisible) ElectricPurpleLight else TextMuted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )

                            Text(
                                text = "Category: ${style.category}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }

                        // Toggle Switch
                        Switch(
                            checked = isVisible,
                            onCheckedChange = { makeVisible ->
                                val willBeHidden = !makeVisible
                                preferences.setFontStyleHidden(style.id, willBeHidden)
                                // If the currently active style is hidden, fallback to normal or next visible
                                if (willBeHidden && preferences.activeFontStyleId == style.id) {
                                    val remainingVisible = FontRepository.getVisibleStyles(context)
                                    val fallback = remainingVisible.firstOrNull()?.id ?: "normal"
                                    preferences.activeFontStyleId = fallback
                                }
                                updateTrigger++
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = NeonCyan,
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = BlackSurface
                            )
                        )
                    }
                }
            }
        }
    }
}
