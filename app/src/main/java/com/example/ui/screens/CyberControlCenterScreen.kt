package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.KeyboardPreferences
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberControlCenterScreen(
    preferences: KeyboardPreferences,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var waterRipple by remember { mutableStateOf(preferences.isWaterRippleEnabled) }
    var galaxyParticles by remember { mutableStateOf(preferences.isGalaxyParticlesEnabled) }
    var reactiveNeon by remember { mutableStateOf(preferences.isReactiveNeonEnabled) }
    var threeDBubble by remember { mutableStateOf(preferences.is3DBubbleEnabled) }
    var holographic by remember { mutableStateOf(preferences.isHolographicEnabled) }
    var splitKeyboard by remember { mutableStateOf(preferences.isSplitKeyboardEnabled) }
    var floatingKeyboard by remember { mutableStateOf(preferences.isFloatingKeyboard) }
    var livingKeyboard by remember { mutableStateOf(preferences.isLivingKeyboardEnabled) }
    var invisibleKeyboard by remember { mutableStateOf(preferences.isInvisibleKeyboardEnabled) }
    var emotionKeyboard by remember { mutableStateOf(preferences.isEmotionKeyboardEnabled) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "MR X CYBER CONTROL CENTER",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
        ) {
            // Master Banner
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = BlackCard,
                    border = BorderStroke(1.5.dp, Brush.horizontalGradient(listOf(ElectricPurple, NeonCyan))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "SYSTEM ACTIVE // X-OS CORE 2.0",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "COMMAND & TELEMETRY",
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Centralized real-time toggles for next-generation keyboard features, visual shaders, and stealth protocols.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Quick Hub Navigation Cards
            item {
                Text("SPECIALIZED MODULES", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModuleButton(
                        title = "Unicode Explorer",
                        subtitle = "Universal Glyphs",
                        icon = Icons.Default.Category,
                        accentColor = NeonPink,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("unicode_explorer") }
                    )
                    ModuleButton(
                        title = "Key Studio",
                        subtitle = "1000+ Shapes",
                        icon = Icons.Default.Widgets,
                        accentColor = GoldAccent,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("key_styles") }
                    )
                }
            }

            // Visual FX & Shaders Section
            item {
                Text("CYBER VISUAL EFFECTS & SHADERS", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ControlToggleCard(
                    title = "3D Bubble Key Press",
                    subtitle = "Gives keys dynamic vertical extrusion and physical 3D elevation during taps.",
                    icon = Icons.Default.Layers,
                    accentColor = ElectricPurple,
                    checked = threeDBubble,
                    onCheckedChange = {
                        threeDBubble = it
                        preferences.is3DBubbleEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Water Ripple Touch",
                    subtitle = "Emits fluid aquatic ripples across keys upon touch impact.",
                    icon = Icons.Default.Water,
                    accentColor = NeonCyan,
                    checked = waterRipple,
                    onCheckedChange = {
                        waterRipple = it
                        preferences.isWaterRippleEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Galaxy Star Particles",
                    subtitle = "Renders cosmic starfield particles swirling behind transparent keys.",
                    icon = Icons.Default.AutoAwesome,
                    accentColor = NeonPink,
                    checked = galaxyParticles,
                    onCheckedChange = {
                        galaxyParticles = it
                        preferences.isGalaxyParticlesEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Reactive Neon Aura",
                    subtitle = "Interactive neon illumination reacting dynamically around the active fingertip position.",
                    icon = Icons.Default.FlashOn,
                    accentColor = NeonBlue,
                    checked = reactiveNeon,
                    onCheckedChange = {
                        reactiveNeon = it
                        preferences.isReactiveNeonEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Holographic Glass Mode",
                    subtitle = "Iridescent cyan-magenta holographic edges on keyboard borders.",
                    icon = Icons.Default.LensBlur,
                    accentColor = ElectricPurpleLight,
                    checked = holographic,
                    onCheckedChange = {
                        holographic = it
                        preferences.isHolographicEnabled = it
                    }
                )
            }

            // Layout & Ergonomics
            item {
                Text("ERGONOMICS & ADVANCED MODES", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))

                ControlToggleCard(
                    title = "Split Keyboard Layout",
                    subtitle = "Splits QWERTY into dual ergonomic thumb clusters for landscape and tablet typing.",
                    icon = Icons.Default.VerticalSplit,
                    accentColor = NeonCyan,
                    checked = splitKeyboard,
                    onCheckedChange = {
                        splitKeyboard = it
                        preferences.isSplitKeyboardEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Floating Mini Keyboard",
                    subtitle = "Draggable compact keyboard window movable to any corner of the screen.",
                    icon = Icons.Default.OpenInNew,
                    accentColor = ElectricPurple,
                    checked = floatingKeyboard,
                    onCheckedChange = {
                        floatingKeyboard = it
                        preferences.isFloatingKeyboard = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Living Keyboard Gestures",
                    subtitle = "Swipe three fingers up/down or across the spacebar to instantly alternate layouts.",
                    icon = Icons.Default.TouchApp,
                    accentColor = GoldAccent,
                    checked = livingKeyboard,
                    onCheckedChange = {
                        livingKeyboard = it
                        preferences.isLivingKeyboardEnabled = it
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                ControlToggleCard(
                    title = "Invisible Stealth Keys",
                    subtitle = "Hides key labels while retaining muscle-memory touch targets for complete stealth.",
                    icon = Icons.Default.VisibilityOff,
                    accentColor = TextSecondary,
                    checked = invisibleKeyboard,
                    onCheckedChange = {
                        invisibleKeyboard = it
                        preferences.isInvisibleKeyboardEnabled = it
                    }
                )
            }
        }
    }
}

@Composable
private fun ModuleButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, BlackBorder),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextSecondary, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ControlToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, if (checked) accentColor.copy(alpha = 0.5f) else BlackBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (checked) accentColor.copy(alpha = 0.2f) else Color(0xFF1E1E2C)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (checked) accentColor else TextMuted, modifier = Modifier.size(20.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(subtitle, color = TextSecondary, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = accentColor,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = Color(0xFF26263A)
                )
            )
        }
    }
}
