package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class UnicodeCategory(
    val name: String,
    val items: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnicodeExplorerScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    var inspectItem by remember { mutableStateOf<String?>("✦") }

    val categories = remember {
        listOf(
            UnicodeCategory("Stars & Sparkles", listOf("✦", "✧", "★", "☆", "✪", "✫", "✬", "✭", "✮", "✯", "✰", "✵", "✶", "✷", "✸", "✹", "❂", "☼", "❊", "❋", "✨", "💫", "⭐", "🌟")),
            UnicodeCategory("Hearts & Love", listOf("♥", "♡", "❥", "❣", "❦", "❧", "ღ", "დ", "💑", "💌", "💖", "💗", "💘", "💙", "💚", "💛", "💜", "🖤", "🤍", "🤎", "❤️‍🔥", "❤️‍🩹")),
            UnicodeCategory("Arrows & Vectors", listOf("➔", "➜", "➝", "➞", "➟", "➠", "➡", "➢", "➣", "➤", "➥", "➦", "➧", "➨", "➲", "🏹", "⟵", "⟶", "⟷", "⇦", "⇧", "⇨", "⇩", "↺", "↻")),
            UnicodeCategory("Currency", listOf("$", "€", "¥", "£", "₿", "₩", "₹", "₸", "₱", "₴", "֏", "₺", "₫", "₭", "₮", "₦", "₲", "₵", "₡")),
            UnicodeCategory("Enclosed Numbers", listOf("①", "②", "③", "④", "⑤", "⑥", "⑦", "⑧", "⑨", "⑩", "❶", "❷", "❸", "❹", "❺", "❻", "❼", "❽", "❾", "❿", "⓵", "⓶", "⓷", "⓸")),
            UnicodeCategory("Enclosed Letters", listOf("Ⓐ", "Ⓑ", "Ⓒ", "Ⓓ", "Ⓔ", "Ⓕ", "Ⓖ", "Ⓗ", "Ⓘ", "Ⓙ", "ⓐ", "ⓑ", "ⓒ", "ⓓ", "ⓔ", "ⓕ", "ⓖ", "ⓗ", "ⓘ", "ⓙ")),
            UnicodeCategory("Box & Borders", listOf("┌", "┐", "└", "┘", "├", "┤", "┬", "┴", "┼", "═", "║", "╒", "╓", "╔", "╕", "╖", "╗", "╘", "╙", "╚", "░", "▒", "▓", "█")),
            UnicodeCategory("Astrology & Runes", listOf("☽", "☾", "☿", "♀", "♁", "♂", "♃", "♄", "♅", "♆", "♇", "♈", "♉", "♊", "♋", "♌", "♍", "♎", "♏", "♐", "♑", "♒", "♓", "ᚠ", "ᚡ", "ᚢ", "ᚣ")),
            UnicodeCategory("Musical & Audio", listOf("♩", "♪", "♫", "♬", "♭", "♮", "♯", "𝄞", "𝄡", "𝄢", "🎧", "🎵", "🎶", "🎤", "📻", "🔊"))
        )
    }

    val currentItems = remember(searchQuery, selectedCategoryIndex) {
        if (searchQuery.isNotBlank()) {
            categories.flatMap { it.items }.filter {
                it.contains(searchQuery, ignoreCase = true) ||
                        String.format("U+%04X", it.codePointAt(0)).contains(searchQuery, ignoreCase = true)
            }.distinct()
        } else {
            categories[selectedCategoryIndex].items
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "UNICODE EXPLORER",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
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
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by symbol or hex (e.g. U+2728)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = BlackBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Category Bar
            if (searchQuery.isBlank()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories.indices.toList()) { index ->
                        val isSelected = selectedCategoryIndex == index
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) ElectricPurple else BlackCard,
                            border = BorderStroke(1.dp, if (isSelected) ElectricPurpleLight else BlackBorder),
                            modifier = Modifier.clickable { selectedCategoryIndex = index }
                        ) {
                            Text(
                                text = categories[index].name,
                                color = if (isSelected) Color.White else TextMuted,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Inspect Panel
            inspectItem?.let { sym ->
                val codePoint = try {
                    String.format("U+%04X", sym.codePointAt(0))
                } catch (_: Exception) {
                    "U+????"
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF141426)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(sym, fontSize = 28.sp, color = NeonCyan)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text("Selected Glyph: $sym", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Code Point: $codePoint", color = ElectricPurpleLight, fontSize = 12.sp)
                                Text("Tap any item below to copy or inspect", color = TextMuted, fontSize = 10.sp)
                            }
                        }

                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Unicode", sym))
                                Toast.makeText(context, "Copied '$sym' to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("COPY", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Grid of symbols
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 54.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(currentItems) { sym ->
                    val isInspected = inspectItem == sym
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInspected) Color(0xFF1E1E34) else BlackCard,
                        border = BorderStroke(1.dp, if (isInspected) NeonCyan else BlackBorder),
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clickable {
                                inspectItem = sym
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Unicode", sym))
                                Toast.makeText(context, "Copied '$sym'", Toast.LENGTH_SHORT).show()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = sym, fontSize = 22.sp, color = if (isInspected) NeonCyan else TextPrimary, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
