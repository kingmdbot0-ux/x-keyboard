package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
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
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.keyboard.KeyboardView
import com.example.ui.theme.*

@Composable
fun ActivationWizardScreen(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) }
    var testText by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf(preferences.activeLanguage) }
    var selectedThemeId by remember { mutableStateOf(preferences.activeThemeId) }

    fun isKeyboardEnabled(): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val enabledList = imm.enabledInputMethodList
        val myPackage = context.packageName
        return enabledList.any { it.packageName == myPackage }
    }

    // VIP FIX: the wizard used to mark setup complete without checking anything.
    fun isKeyboardSelected(): Boolean {
        val defaultIme = android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.DEFAULT_INPUT_METHOD
        ) ?: return false
        return defaultIme.startsWith(context.packageName)
    }

    var wizardHint by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BlackDeep)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Step indicators
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACTIVATION WIZARD",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Text(
                        text = "STEP $currentStep OF 5",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { currentStep / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ElectricPurple,
                    trackColor = BlackElevated
                )
            }

            // Step Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                when (currentStep) {
                    1 -> {
                        StepCard(
                            stepNumber = "1",
                            title = "Enable X-KEYBOARD",
                            description = "Activate X-KEYBOARD in Android Input Method Settings to allow it to run system-wide in any application.",
                            buttonText = "OPEN SETTINGS",
                            onAction = {
                                val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                context.startActivity(intent)
                            }
                        )
                    }
                    2 -> {
                        StepCard(
                            stepNumber = "2",
                            title = "Select X-KEYBOARD",
                            description = "Choose X-KEYBOARD as your active input method from the Android keyboard picker dialog.",
                            buttonText = "CHOOSE KEYBOARD",
                            onAction = {
                                val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.showInputMethodPicker()
                            }
                        )
                    }
                    3 -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Choose Primary Language",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "You can switch languages anytime while typing using the spacebar or globe key.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            val languages = listOf(
                                "en" to "English (US)",
                                "ur" to "Urdu (اردو)",
                                "ar" to "Arabic (العربية)"
                            )

                            languages.forEach { (code, name) ->
                                val isSelected = selectedLanguage == code
                                Surface(
                                    onClick = {
                                        selectedLanguage = code
                                        preferences.activeLanguage = code
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) ElectricPurple.copy(alpha = 0.2f) else BlackCard,
                                    border = BorderStroke(1.dp, if (isSelected) ElectricPurple else BlackBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .height(52.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = name, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        if (isSelected) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = ElectricPurple)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Select Starter Theme",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Choose from our premium dark and AMOLED themes. 100+ more are available in the gallery!",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))

                            val starterThemes = listOf(
                                "translucent_glass" to "Translucent Glass (Default)",
                                "amoled_obsidian" to "Obsidian Cyber (Premium)",
                                "amoled_pure" to "Pure AMOLED 0% (Pitch Black)",
                                "rgb_chroma" to "RGB Chroma Wave (Animated)"
                            )

                            starterThemes.forEach { (id, title) ->
                                val isSelected = selectedThemeId == id
                                Surface(
                                    onClick = {
                                        selectedThemeId = id
                                        preferences.activeThemeId = id
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) ElectricPurple.copy(alpha = 0.2f) else BlackCard,
                                    border = BorderStroke(1.dp, if (isSelected) ElectricPurple else BlackBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .height(52.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = title, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        if (isSelected) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = ElectricPurple)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    5 -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Start Typing!",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try typing below or tap inside the text box to test your custom X-KEYBOARD setup.",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            // Interactive test area
                            OutlinedTextField(
                                value = testText,
                                onValueChange = { testText = it },
                                placeholder = { Text("Tap keys below to test typing with X-KEYBOARD...", color = TextMuted) },
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(90.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricPurple,
                                    unfocusedBorderColor = BlackBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedContainerColor = BlackCard,
                                    unfocusedContainerColor = BlackCard
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Embedded Live Keyboard interactive preview
                            val activeTheme = themeRepository.getThemeById(selectedThemeId)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = BlackSurface,
                                border = BorderStroke(1.dp, BlackBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                KeyboardView(
                                    theme = activeTheme,
                                    preferences = preferences,
                                    onTextInput = { testText += it },
                                    onDelete = {
                                        if (testText.isNotEmpty()) {
                                            val it = java.text.BreakIterator.getCharacterInstance()
                                            it.setText(testText)
                                            val last = it.last()
                                            val prev = it.previous()
                                            testText = if (prev != java.text.BreakIterator.DONE) {
                                                testText.substring(0, prev)
                                            } else {
                                                testText.dropLast(1)
                                            }
                                        }
                                    },
                                    onEnter = { testText += "\n" },
                                    onSpace = { testText += " " }
                                )
                            }
                        }
                    }
                }
            }

            if (wizardHint.isNotEmpty()) {
                Text(
                    text = wizardHint,
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }

            // Bottom Navigation (Next / Finish)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                        border = BorderStroke(1.dp, BlackBorder)
                    ) {
                        Text("BACK")
                    }
                }

                Button(
                    onClick = {
                        if (currentStep < 5) {
                            currentStep++
                        } else if (!isKeyboardEnabled()) {
                            wizardHint = "Pehle keyboard ENABLE karein: Settings → General management → Keyboard list se X-Keyboard on karein, phir wapas aayein."
                            Toast.makeText(context, "Keyboard abhi enabled nahi hai!", Toast.LENGTH_LONG).show()
                        } else if (!isKeyboardSelected()) {
                            wizardHint = "Keyboard enabled hai lekin SELECTED nahi: keyboard switcher (globe key / input method picker) se X-Keyboard choose karein."
                            Toast.makeText(context, "Keyboard abhi selected nahi hai!", Toast.LENGTH_LONG).show()
                        } else {
                            preferences.isWizardCompleted = true
                            onFinished()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                    modifier = Modifier
                        .weight(if (currentStep > 1) 2f else 1f)
                        .height(50.dp)
                ) {
                    Text(
                        text = if (currentStep == 5) "FINISH SETUP" else "NEXT STEP",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun StepCard(
    stepNumber: String,
    title: String,
    description: String,
    buttonText: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, BlackBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(ElectricPurple.copy(alpha = 0.2f))
                    .border(1.5.dp, ElectricPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    color = ElectricPurple,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                color = TextSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onAction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = buttonText,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
