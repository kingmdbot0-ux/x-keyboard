package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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

data class LanguageOption(
    val code: String,
    val name: String,
    val nativeName: String,
    val layoutType: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagesScreen(
    preferences: KeyboardPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeLanguage by remember { mutableStateOf(preferences.activeLanguage) }
    var romanUrduEnabled by remember { mutableStateOf(preferences.isRomanUrduSuggestionsEnabled) }

    val languages = listOf(
        LanguageOption("en", "English (US)", "English", "QWERTY"),
        LanguageOption("ur", "Urdu", "اردو", "Phonetic Nastaliq"),
        LanguageOption("ar", "Arabic", "العربية", "Standard Arabic"),
        LanguageOption("hi", "Hindi", "हिन्दी", "InScript / Devanagari"),
        LanguageOption("es", "Spanish", "Español", "QWERTY (ñ)"),
        LanguageOption("fr", "French", "Français", "AZERTY"),
        LanguageOption("de", "German", "Deutsch", "QWERTZ"),
        LanguageOption("ru", "Russian", "Русский", "JCUKEN"),
        LanguageOption("tr", "Turkish", "Türkçe", "Turkish Q")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("LANGUAGES & LAYOUTS", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Select active keyboard input layout", color = TextSecondary, fontSize = 11.sp)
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp)
        ) {
            item {
                // Roman Urdu Suggestion Toggle Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Roman Urdu Word Suggestions", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Smart dictionary for words like 'kya, bhai, shukriya, theek'", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = romanUrduEnabled,
                            onCheckedChange = {
                                romanUrduEnabled = it
                                preferences.isRomanUrduSuggestionsEnabled = it
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = ElectricPurple
                            )
                        )
                    }
                }
            }

            item {
                Text(
                    text = "AVAILABLE KEYBOARD LAYOUTS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(languages, key = { it.code }) { lang ->
                val isSelected = activeLanguage == lang.code
                Surface(
                    onClick = {
                        activeLanguage = lang.code
                        preferences.activeLanguage = lang.code
                        Toast.makeText(context, "Active keyboard set to ${lang.name}!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, if (isSelected) ElectricPurple else BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(lang.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("• ${lang.nativeName}", color = NeonCyan, fontSize = 13.sp)
                            }
                            Text("Layout: ${lang.layoutType}", color = TextSecondary, fontSize = 11.sp)
                        }

                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ElectricPurple,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Check, contentDescription = "Active", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
