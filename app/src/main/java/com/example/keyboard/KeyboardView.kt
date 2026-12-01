package com.example.keyboard

import android.content.Context
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.widget.VideoView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import coil.compose.AsyncImage
import com.example.data.model.KeyboardTheme
import com.example.data.repository.*
import kotlinx.coroutines.delay

enum class KeyboardMode {
    ALPHA,
    SYMBOLS1,
    SYMBOLS2,
    EMOJI,
    KAOMOJI,
    MR_X,
    EXCLUSIVE_UNICODE,
    COMPLETE_UNICODE,
    FONTS_BAR,
    CLIPBOARD,
    SETTINGS_PANEL,
    LANGUAGE_PICKER,
    NAME_DESIGNER,
    EDITING_LETTER_VARIATIONS,
    TEXT_EDITING,
    THEMES_PICKER,
    GIF_BROWSER,
    STICKERS,
    KEYBOARD_RESIZE,
    MORE_FEATURES,
    MY_CUSTOM_LIBRARY,
    TRANSPARENT_MODE,
    TOOLBAR_CUSTOMIZATION,
    UNICODE_EXPLORER,
    CYBER_CONTROL,
    MACRO_STUDIO,
    KEYBOARD_SCENES
}

@Composable
fun KeyboardView(
    theme: KeyboardTheme,
    preferences: KeyboardPreferences,
    onTextInput: (String) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    onSpace: () -> Unit,
    onCursorMove: ((Int) -> Unit)? = null,
    onUndo: (() -> Unit)? = null,
    onRedo: (() -> Unit)? = null,
    onSelectAll: (() -> Unit)? = null,
    onCut: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null,
    onPaste: (() -> Unit)? = null,
    editorInfo: EditorInfo? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentMode by remember { mutableStateOf(KeyboardMode.ALPHA) }
    var isShifted by remember { mutableStateOf(false) }
    var isCapsLock by remember { mutableStateOf(false) }
    var activeFontStyleId by remember { mutableStateOf(preferences.activeFontStyleId) }
    var activeLanguage by remember { mutableStateOf(preferences.activeLanguage) }
    var lastTypedWord by remember { mutableStateOf("") }
    var isFloating by remember { mutableStateOf(preferences.isFloatingKeyboard) }
    var currentHeightDp by remember { mutableIntStateOf(preferences.keyboardHeightDp) }
    var areBordersGloballyEnabled by remember { mutableStateOf(preferences.areKeyBordersEnabled) }
    var keyOverridesVersion by remember { mutableIntStateOf(0) }

    DisposableEffect(preferences) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            activeFontStyleId = preferences.activeFontStyleId
            activeLanguage = preferences.activeLanguage
            isFloating = preferences.isFloatingKeyboard
            currentHeightDp = preferences.keyboardHeightDp
            areBordersGloballyEnabled = preferences.areKeyBordersEnabled
            keyOverridesVersion++
        }
        preferences.registerListener(listener)
        onDispose {
            preferences.unregisterListener(listener)
        }
    }

    val isPasswordField = remember(editorInfo) {
        val type = editorInfo?.inputType ?: 0
        val cls = type and InputType.TYPE_MASK_CLASS
        val variation = type and InputType.TYPE_MASK_VARIATION
        (cls == InputType.TYPE_CLASS_TEXT && (
            variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        )) || (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }

    val isNumericField = remember(editorInfo) {
        val type = editorInfo?.inputType ?: 0
        val cls = type and InputType.TYPE_MASK_CLASS
        cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE || cls == InputType.TYPE_CLASS_DATETIME
    }

    // Automatically display numbers layout when input type is numeric
    LaunchedEffect(editorInfo) {
        if (isNumericField) {
            currentMode = KeyboardMode.SYMBOLS1
        }
    }

    val imeAction = remember(editorInfo) {
        when {
            editorInfo == null -> EditorInfo.IME_ACTION_NONE
            editorInfo.actionId != 0 -> editorInfo.actionId
            (editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION) != EditorInfo.IME_ACTION_NONE ->
                editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
            else -> EditorInfo.IME_ACTION_NONE
        }
    }

    val isMultiLine = remember(editorInfo) {
        editorInfo != null && (editorInfo.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
    }

    // RGB Animation transition
    val infiniteTransition = rememberInfiniteTransition(label = "rgb_anim")
    val rgbAnimatedColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFA855F7),
        targetValue = Color(0xFF00E5FF),
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rgb_color"
    )

    // VIP FIX: the view no longer owns a SoundAndSpeechHelper. Key sound/vibration
    // is played ONLY by XInputMethodService (single owner) — previously both fired
    // on every keypress, doubling the click + vibration and running two TTS engines.

    // VIP FIX: auto-capitalisation state (driven by KeyboardPreferences toggles)
    var autoCapNext by remember { mutableStateOf(true) }
    var pendingSentenceEnd by remember { mutableStateOf(false) }
    // Set when a space was just committed right after a word (for double-space -> ". ")
    var lastSpaceAfterWord by remember { mutableStateOf(false) }

    fun handleCharInput(char: String) {
        if (char.isEmpty() || char == "\b" || char == "\u0008" || char == "\uFFFD") {
            return
        }
        // VIP FIX: repeated letters are NEVER dropped (old 45ms debounce removed).

        // Auto-capitalise: first letter of a sentence when the preference is on
        var effectiveChar = char
        if (preferences.isAutoCapitalizationEnabled && autoCapNext &&
            char.length == 1 && char[0] in 'a'..'z'
        ) {
            effectiveChar = char.uppercase()
        }

        // Never apply styled decorative fonts to password fields for security and accuracy
        val styled = if (isPasswordField) effectiveChar else FontRepository.transformText(effectiveChar, activeFontStyleId, context)
        onTextInput(styled)
        if (effectiveChar == " " || effectiveChar == "\n") {
            lastTypedWord = ""
        } else {
            lastTypedWord += effectiveChar
        }
        // Sentence-boundary tracking for auto-capitalisation
        when {
            effectiveChar == "." || effectiveChar == "!" || effectiveChar == "?" -> pendingSentenceEnd = true
            effectiveChar == " " -> {
                if (pendingSentenceEnd) {
                    autoCapNext = true
                    pendingSentenceEnd = false
                }
            }
            effectiveChar.length == 1 && effectiveChar[0].isLetter() -> {
                autoCapNext = false
                pendingSentenceEnd = false
            }
        }
        lastSpaceAfterWord = false
        if (isShifted && !isCapsLock) {
            isShifted = false
        }
    }

    // VIP FIX: shared space handling — double space after a word becomes ". "
    // when the (previously dead) double-space-period preference is on.
    fun handleSpaceInput() {
        if (preferences.isDoubleSpacePeriodEnabled && lastSpaceAfterWord) {
            onDelete() // remove the single space committed a moment ago
            onTextInput(". ")
            lastSpaceAfterWord = false
            autoCapNext = true
            pendingSentenceEnd = false
        } else {
            onSpace()
            lastSpaceAfterWord = lastTypedWord.isNotEmpty()
        }
        lastTypedWord = ""
    }

    val isTransparent = preferences.isTransparentModeEnabled
    val isAutoTextColor = preferences.isAutoTextColorEnabled
    val isSystemDark = preferences.isSystemDark(context)
    val hasCustomWallpaper = !preferences.customWallpaperUri.isNullOrBlank() || !theme.photoUri.isNullOrBlank()

    val bgAlpha = if (isTransparent) preferences.keyboardBackgroundTransparency else if (hasCustomWallpaper) 0.35f else 1.0f
    val keyAlpha = if (isTransparent) preferences.keyTransparency else if (hasCustomWallpaper) 0.68f else 1.0f
    val labelAlpha = if (isTransparent) preferences.keyLabelOpacity else 1.0f

    val effectiveKeyBg = Color(theme.keyBgColor)
    val effectiveBgPrimary = Color(theme.bgPrimaryColor)
    val effectiveBgSecondary = Color(theme.bgSecondaryColor)

    // Compute key background luminance to ensure high-contrast readability and prevent invisible text
    val keyLuminance = (0.299f * effectiveKeyBg.red + 0.587f * effectiveKeyBg.green + 0.114f * effectiveKeyBg.blue)

    // Intelligent contrast: in Dark Mode, light foregrounds; in Light Mode, dark foregrounds
    val resolvedKeyTextColor = when {
        preferences.customKeyTextColor != 0xFFFFFFFFL -> Color(preferences.customKeyTextColor)
        theme.isCustom -> Color(theme.keyTextColor)
        isAutoTextColor -> if (isSystemDark || keyLuminance < 0.5f) Color(0xFFFFFFFF) else Color(0xFF111827)
        isSystemDark -> Color(0xFFFFFFFF)
        else -> if (keyLuminance > 0.6f) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    }

    val resolvedToolbarColor = when {
        preferences.customToolbarIconColor != 0xFFFFFFFFL -> Color(preferences.customToolbarIconColor)
        isAutoTextColor -> if (isSystemDark || keyLuminance < 0.5f) Color(0xFFFFFFFF) else Color(0xFF111827)
        isSystemDark -> Color(0xFFE5E7EB)
        else -> if (keyLuminance > 0.6f) Color(0xFF334155) else Color(0xFFFFFFFF)
    }

    val resolvedBorderColor = when {
        isTransparent && preferences.isGlassEffectKeys -> Color.White.copy(alpha = 0.25f)
        theme.isRgbAnimated -> rgbAnimatedColor
        else -> Color(theme.keyBorderColor)
    }

    val bgModifier = Modifier
        .fillMaxWidth()
        .then(
            if (isTransparent && preferences.keyboardBackgroundTransparency == 0f) {
                Modifier.background(Color.Transparent)
            } else if (theme.isGradient) {
                Modifier.background(
                    Brush.verticalGradient(
                        listOf(effectiveBgPrimary.copy(alpha = bgAlpha), effectiveBgSecondary.copy(alpha = bgAlpha))
                    )
                )
            } else {
                Modifier.background(effectiveBgPrimary.copy(alpha = bgAlpha))
            }
        )

    val keyBgColor = effectiveKeyBg.copy(alpha = keyAlpha)
    val keyTextColor = resolvedKeyTextColor.copy(alpha = labelAlpha)
    val accentColor = if (theme.isRgbAnimated) rgbAnimatedColor else Color(theme.accentColor)
    val borderColor = resolvedBorderColor
    val baseKeyShape = RoundedCornerShape(theme.keyCornerRadiusDp.dp)
    // VIP FIX: the key style chosen in Key Shape Styles was saved to
    // preferences.keyStyleId but never read here — selection did nothing.
    // Now preset ids (key_preset_N) use that preset's corner radius and named
    // shapes resolve through resolveCustomShape().
    val keyShape = when {
        preferences.keyStyleId.startsWith("key_preset_") -> {
            val idx = preferences.keyStyleId.removePrefix("key_preset_").toIntOrNull()?.minus(1)
            if (idx != null) {
                RoundedCornerShape(WallpaperAndStyleRepository.getKeyPresetByIndex(idx).cornerRadiusDp.dp)
            } else {
                baseKeyShape
            }
        }
        preferences.keyStyleId == "glass" -> baseKeyShape
        else -> resolveCustomShape(preferences.keyStyleId, baseKeyShape)
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val screenHeightDp = configuration.screenHeightDp.dp

    // Direct live DP-controlled height calculation (Immediate live resize)
    val targetKeyboardHeight = if (isLandscape) {
        (currentHeightDp.dp * 0.72f).coerceIn(180.dp, (screenHeightDp * 0.75f))
    } else {
        currentHeightDp.dp.coerceIn(190.dp, 380.dp)
    }

    val toolbarHeight = if (preferences.isToolbarEnabled) (if (isLandscape) 34.dp else 38.dp) else 0.dp
    val fontBarHeight = if (preferences.isFontStyleBarEnabled && currentMode in listOf(KeyboardMode.ALPHA, KeyboardMode.SYMBOLS1, KeyboardMode.SYMBOLS2)) {
        if (isLandscape) 28.dp else preferences.fontBarHeightDp.dp.coerceIn(26.dp, 44.dp)
    } else 0.dp

    val hasNumberRow = (currentMode == KeyboardMode.ALPHA && preferences.isNumberRowEnabled)
    val rowCount = if (hasNumberRow) 5 else 4
    val rowSpacing = if (isLandscape) 3.dp else 4.dp
    val totalRowSpacing = rowSpacing * (rowCount - 1)
    val verticalPadding = if (isLandscape) 4.dp else 8.dp

    val fixedHeaderHeight = toolbarHeight + fontBarHeight + verticalPadding + totalRowSpacing
    val availableHeightForKeys = (targetKeyboardHeight - fixedHeaderHeight).coerceAtLeast(120.dp)
    val dynamicKeyHeight = availableHeightForKeys / rowCount
    val totalComputedHeight = fixedHeaderHeight + (dynamicKeyHeight * rowCount)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalComputedHeight)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .then(bgModifier)
    ) {
        // Canvas Live Animated Background & Cyber Control Center Effects
        val cyberEffectType = when {
            preferences.isWaterRippleEnabled -> "water_ripple"
            preferences.isGalaxyParticlesEnabled -> "galaxy_stars"
            preferences.isReactiveNeonEnabled -> "reactive_neon"
            preferences.isHolographicEnabled -> "holographic"
            preferences.animatedWallpaperId != "none" -> preferences.animatedWallpaperId
            theme.animatedEffect != "none" -> theme.animatedEffect
            else -> null
        }

        if (cyberEffectType != null) {
            AnimatedKeyboardBackground(
                effectType = cyberEffectType,
                primaryColor = accentColor,
                secondaryColor = Color(theme.bgSecondaryColor),
                speed = preferences.animationSpeed,
                intensity = preferences.animationIntensity,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Custom Photo & Video Wallpaper (PART 4: looper video or photo with zoom, pan, and blur)
        val activeWallpaperUri = preferences.customWallpaperUri ?: theme.photoUri
        val isWallpaperVideo = if (preferences.customWallpaperUri != null) preferences.isCustomWallpaperVideo else theme.isVideo
        val wallpaperBlur = if (preferences.customWallpaperUri != null) preferences.customWallpaperBlur else theme.backgroundBlur
        val wallpaperOpacity = if (preferences.customWallpaperUri != null) preferences.customWallpaperOpacity else theme.backgroundOpacity
        val wallpaperBrightness = if (preferences.customWallpaperUri != null) preferences.customWallpaperBrightness else theme.backgroundBrightness
        val wallpaperScale = preferences.customWallpaperScale
        val wallpaperOffsetX = preferences.customWallpaperOffsetX
        val wallpaperOffsetY = preferences.customWallpaperOffsetY

        if (!activeWallpaperUri.isNullOrEmpty()) {
            if (isWallpaperVideo) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            tag = activeWallpaperUri
                            setVideoURI(Uri.parse(activeWallpaperUri))
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                mp.setVolume(0f, 0f) // muted background
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                true // handled gracefully
                            }
                        }
                    },
                    // VIP FIX: changing the video wallpaper while the keyboard is
                    // alive now actually switches the video (was: old video kept playing)
                    update = { view ->
                        if (view.tag != activeWallpaperUri && !activeWallpaperUri.isNullOrEmpty()) {
                            view.tag = activeWallpaperUri
                            view.setVideoURI(Uri.parse(activeWallpaperUri))
                        }
                    },
                    // VIP FIX: release the MediaPlayer when the keyboard view goes away
                    onRelease = { view ->
                        try { view.stopPlayback() } catch (_: Exception) {}
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(wallpaperOpacity)
                        // VIP FIX: saved wallpaper scale is now actually applied
                        .graphicsLayer(scaleX = wallpaperScale, scaleY = wallpaperScale)
                        .offset(x = wallpaperOffsetX.dp, y = wallpaperOffsetY.dp)
                )
            } else {
                AsyncImage(
                    model = activeWallpaperUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(wallpaperOpacity)
                        // VIP FIX: saved wallpaper scale applies to photo wallpapers too
                        .graphicsLayer(scaleX = wallpaperScale, scaleY = wallpaperScale)
                        .blur(if (wallpaperBlur > 0f) wallpaperBlur.dp else 0.dp)
                        .offset(x = wallpaperOffsetX.dp, y = wallpaperOffsetY.dp)
                )
            }
            // Tint overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (1.0f - wallpaperBrightness.coerceIn(0.2f, 1f) * 0.5f).coerceIn(0f, 0.8f)))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp, vertical = 2.dp)
        ) {
            // Top Toolbar: Suggestions & Mode shortcuts
            if (preferences.isToolbarEnabled) {
                KeyboardTopBar(
                    preferences = preferences,
                    currentWord = if (isPasswordField) "" else lastTypedWord,
                    currentMode = currentMode,
                    activeLanguage = activeLanguage,
                    activeFontStyle = activeFontStyleId,
                    accentColor = accentColor,
                    keyBgColor = keyBgColor,
                    keyTextColor = resolvedToolbarColor,
                    onModeChange = { currentMode = it },
                    onLanguageChange = {
                        activeLanguage = it
                        preferences.activeLanguage = it
                    },
                    onSwitchKeyboard = {
                        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.showInputMethodPicker()
                    },
                    onSelectSuggestion = { suggestion ->
                        // Replace the word being typed, don't just append after it
                        repeat(lastTypedWord.length) { onDelete() }
                        onTextInput("$suggestion ")
                        lastTypedWord = ""
                    },
                    onSelectStyle = { styleId ->
                        activeFontStyleId = styleId
                        preferences.activeFontStyleId = styleId
                    }
                )
            }

            // NEW Horizontal Live Font Style Bar (Directly below existing toolbar and above keyboard keys)
            if (preferences.isFontStyleBarEnabled && currentMode in listOf(KeyboardMode.ALPHA, KeyboardMode.SYMBOLS1, KeyboardMode.SYMBOLS2)) {
                LiveFontStyleBar(
                    preferences = preferences,
                    activeFontStyleId = activeFontStyleId,
                    accentColor = accentColor,
                    keyBgColor = keyBgColor,
                    keyTextColor = resolvedToolbarColor,
                    onSelectStyle = { styleId ->
                        activeFontStyleId = styleId
                        preferences.activeFontStyleId = styleId
                    }
                )
            }

            // Keyboard Body depending on currentMode
            when (currentMode) {
                KeyboardMode.ALPHA -> {
                    AlphaKeyboardLayout(
                        preferences = preferences,
                        activeLanguage = activeLanguage,
                        showNumberRow = preferences.isNumberRowEnabled,
                        isShifted = isShifted || isCapsLock,
                        isCapsLock = isCapsLock,
                        activeFontStyleId = activeFontStyleId,
                        keyHeight = dynamicKeyHeight,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        keyBorderColor = borderColor,
                        accentColor = accentColor,
                        keyShape = keyShape,
                        imeAction = imeAction,
                        isMultiLine = isMultiLine,
                        onChar = { handleCharInput(it) },
                        onDelete = {
                            if (lastTypedWord.isNotEmpty()) {
                                lastTypedWord = lastTypedWord.dropLast(1)
                            }
                            onDelete()
                        },
                        onShift = {
                            if (isShifted) {
                                isCapsLock = !isCapsLock
                                if (!isCapsLock) isShifted = false
                            } else {
                                isShifted = true
                            }
                        },
                        onModeChange = {
                            currentMode = it
                        },
                        onLanguageChange = {
                            activeLanguage = it
                            preferences.activeLanguage = it
                        },
                        onSwitchKeyboard = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        onSpace = {
                            handleSpaceInput()
                        },
                        onEnter = {
                            onEnter()
                            lastTypedWord = ""
                        },
                        onCursorMove = { offset ->
                            onCursorMove?.invoke(offset)
                        },
                        soundSpeechHelper = null
                    )
                }
                KeyboardMode.SYMBOLS1 -> {
                    Symbols1KeyboardLayout(
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        keyBorderColor = borderColor,
                        accentColor = accentColor,
                        keyShape = keyShape,
                        keyHeight = dynamicKeyHeight,
                        activeFontStyleId = activeFontStyleId,
                        imeAction = imeAction,
                        isMultiLine = isMultiLine,
                        preferences = preferences,
                        soundSpeechHelper = null,
                        onChar = { handleCharInput(it) },
                        onDelete = {
                            onDelete()
                        },
                        onModeChange = {
                            currentMode = it
                        },
                        onSwitchKeyboard = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        onSpace = {
                            handleSpaceInput()
                        },
                        onEnter = {
                            onEnter()
                        }
                    )
                }
                KeyboardMode.SYMBOLS2 -> {
                    Symbols2KeyboardLayout(
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        keyBorderColor = borderColor,
                        accentColor = accentColor,
                        keyShape = keyShape,
                        keyHeight = dynamicKeyHeight,
                        activeFontStyleId = activeFontStyleId,
                        imeAction = imeAction,
                        isMultiLine = isMultiLine,
                        preferences = preferences,
                        soundSpeechHelper = null,
                        onChar = { handleCharInput(it) },
                        onDelete = {
                            onDelete()
                        },
                        onModeChange = {
                            currentMode = it
                        },
                        onSwitchKeyboard = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        onSpace = {
                            handleSpaceInput()
                        },
                        onEnter = {
                            onEnter()
                        }
                    )
                }
                KeyboardMode.EMOJI -> {
                    EmojiPickerPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        onSelectEmoji = { emoji ->
                            onTextInput(emoji)
                        },
                        onDelete = {
                            onDelete()
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.KAOMOJI -> {
                    KaomojiPickerPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectKaomoji = { km ->
                            onTextInput(km)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.MR_X -> {
                    MrXCharactersPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectChar = { char ->
                            onTextInput(char)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.EXCLUSIVE_UNICODE, KeyboardMode.COMPLETE_UNICODE -> {
                    CompleteUnicodePanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectChar = { char ->
                            onTextInput(char)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.CLIPBOARD -> {
                    InKeyboardClipboardPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectText = { text ->
                            onTextInput(text)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.SETTINGS_PANEL -> {
                    InKeyboardSettingsPanel(
                        preferences = preferences,
                        themeRepository = ThemeRepository(context),
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.LANGUAGE_PICKER -> {
                    LanguagePickerPanel(
                        activeLanguage = activeLanguage,
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectLanguage = { lang ->
                            activeLanguage = lang
                            preferences.activeLanguage = lang
                            currentMode = KeyboardMode.ALPHA
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.FONTS_BAR -> {
                    FontPickerPanel(
                        activeStyle = activeFontStyleId,
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onSelectStyle = { styleId ->
                            activeFontStyleId = styleId
                            preferences.activeFontStyleId = styleId
                            currentMode = KeyboardMode.ALPHA
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.NAME_DESIGNER -> {
                    InKeyboardNameDesignerPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsertDesign = { text ->
                            onTextInput(text)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.EDITING_LETTER_VARIATIONS -> {
                    InKeyboardEditingPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsertVariation = { char ->
                            onTextInput(char)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.TEXT_EDITING -> {
                    InKeyboardTextEditingPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onMoveCursor = { offset ->
                            onCursorMove?.invoke(offset)
                        },
                        onSelectAll = { onSelectAll?.invoke() },
                        onCut = { onCut?.invoke() },
                        onCopy = { onCopy?.invoke() },
                        onPaste = { onPaste?.invoke() },
                        onDelete = {
                            onDelete()
                        },
                        onUndo = { onUndo?.invoke() },
                        onRedo = { onRedo?.invoke() },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.THEMES_PICKER -> {
                    InKeyboardThemesPanel(
                        preferences = preferences,
                        themeRepository = ThemeRepository(context),
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onThemeSelected = { newTheme ->
                            preferences.activeThemeId = newTheme.id
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.GIF_BROWSER -> {
                    InKeyboardGifBrowserPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsertGif = { gifText ->
                            onTextInput(gifText)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.STICKERS -> {
                    InKeyboardStickersPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsertSticker = { sticker ->
                            onTextInput(sticker)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.KEYBOARD_RESIZE -> {
                    InKeyboardResizePanel(
                        preferences = preferences,
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onHeightChanged = { newH ->
                            currentHeightDp = newH
                            preferences.keyboardHeightDp = newH
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.MORE_FEATURES -> {
                    InKeyboardMoreFeaturesGrid(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        isFloating = isFloating,
                        onFeatureSelected = { featureId ->
                            when (featureId) {
                                "editing" -> currentMode = KeyboardMode.EDITING_LETTER_VARIATIONS
                                "text_edit" -> currentMode = KeyboardMode.TEXT_EDITING
                                "themes" -> currentMode = KeyboardMode.THEMES_PICKER
                                "floating" -> {
                                    isFloating = !isFloating
                                    preferences.isFloatingKeyboard = isFloating
                                }
                                "custom_lib" -> currentMode = KeyboardMode.MY_CUSTOM_LIBRARY
                                "gif" -> currentMode = KeyboardMode.GIF_BROWSER
                                "stickers" -> currentMode = KeyboardMode.STICKERS
                                "autofill" -> {
                                    currentMode = KeyboardMode.ALPHA
                                }
                                "resize" -> currentMode = KeyboardMode.KEYBOARD_RESIZE
                                "transparent" -> currentMode = KeyboardMode.TRANSPARENT_MODE
                                "toolbar_custom" -> currentMode = KeyboardMode.TOOLBAR_CUSTOMIZATION
                                "clipboard" -> currentMode = KeyboardMode.CLIPBOARD
                                "unicode" -> currentMode = KeyboardMode.COMPLETE_UNICODE
                                "fonts" -> currentMode = KeyboardMode.FONTS_BAR
                                "designer" -> currentMode = KeyboardMode.NAME_DESIGNER
                                "unicode_explorer" -> currentMode = KeyboardMode.UNICODE_EXPLORER
                                "control_center" -> currentMode = KeyboardMode.CYBER_CONTROL
                                "macro_studio" -> currentMode = KeyboardMode.MACRO_STUDIO
                                "scenes" -> currentMode = KeyboardMode.KEYBOARD_SCENES
                                else -> currentMode = KeyboardMode.ALPHA
                            }
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.TRANSPARENT_MODE -> {
                    InKeyboardTransparentModePanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.TOOLBAR_CUSTOMIZATION -> {
                    InKeyboardToolbarCustomizationPanel(
                        preferences = preferences,
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.MY_CUSTOM_LIBRARY -> {
                    InKeyboardCustomLibraryPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsertText = { text ->
                            onTextInput(text)
                        },
                        onSelectFont = { fontId ->
                            activeFontStyleId = fontId
                            preferences.activeFontStyleId = fontId
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.UNICODE_EXPLORER -> {
                    InKeyboardUnicodeExplorerPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsert = { text ->
                            onTextInput(text)
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.CYBER_CONTROL -> {
                    InKeyboardControlCenterPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        preferences = preferences,
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.MACRO_STUDIO -> {
                    InKeyboardMacroStudioPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        onInsert = { text ->
                            onTextInput(text)
                            currentMode = KeyboardMode.ALPHA
                        },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
                KeyboardMode.KEYBOARD_SCENES -> {
                    InKeyboardScenesPanel(
                        accentColor = accentColor,
                        keyBgColor = keyBgColor,
                        keyTextColor = keyTextColor,
                        preferences = preferences,
                        themeRepository = remember { ThemeRepository(context) },
                        onBack = { currentMode = KeyboardMode.ALPHA }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyboardTopBar(
    preferences: KeyboardPreferences,
    currentWord: String,
    currentMode: KeyboardMode,
    activeLanguage: String,
    activeFontStyle: String,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onModeChange: (KeyboardMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSwitchKeyboard: () -> Unit,
    onSelectSuggestion: (String) -> Unit,
    onSelectStyle: (String) -> Unit
) {
    val context = LocalContext.current
    val activeTools = remember(preferences.toolbarTools.joinToString(",")) { preferences.toolbarTools }

    // VIP FIX: real suggestion strip — currentWord/onSelectSuggestion were
    // previously accepted but never rendered, so suggestions never appeared.
    val suggestions = remember(currentWord, preferences.isRomanUrduSuggestionsEnabled) {
        if (preferences.isRomanUrduSuggestionsEnabled) {
            KeyboardLayoutHelper.getSuggestions(currentWord)
                .filter { !it.equals(currentWord, ignoreCase = true) }
                .take(3)
        } else {
            emptyList()
        }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        if (suggestions.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                suggestions.forEach { suggestion ->
                    Surface(
                        onClick = { onSelectSuggestion(suggestion) },
                        shape = RoundedCornerShape(8.dp),
                        color = keyBgColor.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = suggestion,
                            color = keyTextColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(activeTools) { toolId ->
            when (toolId) {
                "language" -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentMode == KeyboardMode.LANGUAGE_PICKER) accentColor.copy(alpha = 0.35f) else keyBgColor.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, if (currentMode == KeyboardMode.LANGUAGE_PICKER) accentColor else Color.White.copy(alpha = 0.15f)),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .combinedClickable(
                                    onClick = {
                                        val langs = listOf("en", "ur", "ru", "ar", "ps", "hi")
                                        val next = langs[(langs.indexOf(activeLanguage) + 1) % langs.size]
                                        onLanguageChange(next)
                                    },
                                    onLongClick = { onModeChange(KeyboardMode.LANGUAGE_PICKER) }
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🌐", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = activeLanguage.uppercase(),
                                color = accentColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                "switch" -> {
                    IconButton(onClick = onSwitchKeyboard, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Keyboard, contentDescription = "Switch Keyboard", tint = keyTextColor, modifier = Modifier.size(19.dp))
                    }
                }
                "editing" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.EDITING_LETTER_VARIATIONS) KeyboardMode.ALPHA else KeyboardMode.EDITING_LETTER_VARIATIONS) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "𝔈", color = if (currentMode == KeyboardMode.EDITING_LETTER_VARIATIONS) accentColor else keyTextColor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                "custom_lib" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.MY_CUSTOM_LIBRARY) KeyboardMode.ALPHA else KeyboardMode.MY_CUSTOM_LIBRARY) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.CollectionsBookmark, contentDescription = "My Custom Library", tint = if (currentMode == KeyboardMode.MY_CUSTOM_LIBRARY) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "fonts" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.FONTS_BAR) KeyboardMode.ALPHA else KeyboardMode.FONTS_BAR) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "𝔉", color = if (currentMode == KeyboardMode.FONTS_BAR) accentColor else keyTextColor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                "unicode" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.COMPLETE_UNICODE) KeyboardMode.ALPHA else KeyboardMode.COMPLETE_UNICODE) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "Ω", color = if (currentMode == KeyboardMode.COMPLETE_UNICODE) accentColor else keyTextColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                "characters" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.MR_X) KeyboardMode.ALPHA else KeyboardMode.MR_X) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "𝛂", color = if (currentMode == KeyboardMode.MR_X) accentColor else keyTextColor, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                }
                "emoji" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.EMOJI) KeyboardMode.ALPHA else KeyboardMode.EMOJI) }, modifier = Modifier.size(34.dp)) {
                        Text("😀", fontSize = 16.sp)
                    }
                }
                "symbols" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.SYMBOLS1) KeyboardMode.ALPHA else KeyboardMode.SYMBOLS1) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "?123", color = if (currentMode == KeyboardMode.SYMBOLS1) accentColor else keyTextColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                "kaomoji" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.KAOMOJI) KeyboardMode.ALPHA else KeyboardMode.KAOMOJI) }, modifier = Modifier.size(34.dp)) {
                        Text(text = "^_^", color = if (currentMode == KeyboardMode.KAOMOJI) accentColor else keyTextColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                "clipboard" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.CLIPBOARD) KeyboardMode.ALPHA else KeyboardMode.CLIPBOARD) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Clipboard", tint = if (currentMode == KeyboardMode.CLIPBOARD) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "themes" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.THEMES_PICKER) KeyboardMode.ALPHA else KeyboardMode.THEMES_PICKER) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = "Themes", tint = if (currentMode == KeyboardMode.THEMES_PICKER) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "transparent" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.TRANSPARENT_MODE) KeyboardMode.ALPHA else KeyboardMode.TRANSPARENT_MODE) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Opacity, contentDescription = "Transparent Glass Mode", tint = if (currentMode == KeyboardMode.TRANSPARENT_MODE) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "settings" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.SETTINGS_PANEL) KeyboardMode.ALPHA else KeyboardMode.SETTINGS_PANEL) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = if (currentMode == KeyboardMode.SETTINGS_PANEL) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "unicode_explorer" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.UNICODE_EXPLORER) KeyboardMode.ALPHA else KeyboardMode.UNICODE_EXPLORER) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Category, contentDescription = "Unicode Explorer", tint = if (currentMode == KeyboardMode.UNICODE_EXPLORER) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "control_center" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.CYBER_CONTROL) KeyboardMode.ALPHA else KeyboardMode.CYBER_CONTROL) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Control Center", tint = if (currentMode == KeyboardMode.CYBER_CONTROL) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "macro_studio" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.MACRO_STUDIO) KeyboardMode.ALPHA else KeyboardMode.MACRO_STUDIO) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Macro Studio", tint = if (currentMode == KeyboardMode.MACRO_STUDIO) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                "scenes" -> {
                    IconButton(onClick = { onModeChange(if (currentMode == KeyboardMode.KEYBOARD_SCENES) KeyboardMode.ALPHA else KeyboardMode.KEYBOARD_SCENES) }, modifier = Modifier.size(34.dp)) {
                        Icon(imageVector = Icons.Default.Brightness4, contentDescription = "Scenes", tint = if (currentMode == KeyboardMode.KEYBOARD_SCENES) accentColor else keyTextColor, modifier = Modifier.size(18.dp))
                    }
                }
                else -> {}
            }
        }

        // Always provide the 4-dots grid Apps icon to access all features & toolbar customizer
        item {
            IconButton(
                onClick = { onModeChange(if (currentMode == KeyboardMode.MORE_FEATURES) KeyboardMode.ALPHA else KeyboardMode.MORE_FEATURES) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Apps,
                    contentDescription = "All Tools & Features",
                    tint = if (currentMode == KeyboardMode.MORE_FEATURES) accentColor else keyTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

    }
    }
}

private data class KeyOverrideInfo(
    val label: String,
    val output: String,
    val longPress: String,
    val bgColor: Long?,
    val borderColor: Long?,
    val textColor: Long? = null,
    val sizeWeight: Float = 1.0f,
    val shape: String = "default",
    val galleryImagePath: String? = null,
    val imageAlpha: Float = 1.0f,
    val imageScale: Float = 1.0f,
    val imageOffsetX: Float = 0.0f,
    val imageOffsetY: Float = 0.0f,
    val imageFitMode: String = "fill",
    val customAudioPath: String? = null,
    val audioVolume: Float = 1.0f,
    val audioLoop: Boolean = false,
    val audioOffsetMs: Int = 0,
    val targetScope: String = "current",
    val targetStyles: String = "all",
    val borderEnabled: Boolean? = null
)

private fun resolveEffectiveKeyBorder(
    override: KeyOverrideInfo?,
    baseBorderColor: Color,
    globalBordersEnabled: Boolean
): Color {
    val isBorderOn = override?.borderEnabled ?: globalBordersEnabled
    if (!isBorderOn) return Color.Transparent
    return if (override?.borderColor != null) Color(override.borderColor) else baseBorderColor
}

private fun matchesTargetStyle(targetStyles: String, activeStyleId: String): Boolean {
    if (targetStyles == "all" || targetStyles.isBlank()) return true
    val list = targetStyles.split(",").map { it.trim() }
    return activeStyleId in list
}

private fun resolveKeyVisualOverride(
    keyId: String,
    category: String, // "upper", "lower", "digit", "urdu", "func", "symbol"
    activeStyleId: String,
    overrides: Map<String, KeyOverrideInfo>
): KeyOverrideInfo? {
    // 1. Direct exact key match (preserves case, e.g. "upper_H", "lower_h", "digit_5", "urdu_ط", "func_backspace")
    val direct = overrides[keyId]
        ?: (if (category == "upper") (overrides[keyId.removePrefix("upper_")] ?: overrides["key_${keyId.removePrefix("upper_")}"]) else null)
        ?: (if (category == "lower") (overrides[keyId.removePrefix("lower_")] ?: overrides["key_${keyId.removePrefix("lower_")}"]) else null)
        ?: (if (category == "digit") (overrides[keyId.removePrefix("digit_")] ?: overrides["num_${keyId.removePrefix("digit_")}"]) else null)
        ?: (if (category == "urdu") (overrides[keyId.removePrefix("urdu_")] ?: overrides["key_${keyId.removePrefix("urdu_")}"]) else null)
        ?: (if (category == "func") (overrides[keyId.removePrefix("func_")] ?: overrides["key_${keyId.removePrefix("func_")}"]) else null)

    if (direct != null && matchesTargetStyle(direct.targetStyles, activeStyleId)) {
        return direct
    }

    // 2. Category / Scope match (e.g. targetScope = "all_upper", "all_lower", "all_digits", "all_urdu", "all_func", "all_keys")
    val scopeMatches = overrides.values.filter { override ->
        matchesTargetStyle(override.targetStyles, activeStyleId) && when (override.targetScope) {
            "all_upper" -> category == "upper"
            "all_lower" -> category == "lower"
            "all_digits" -> category == "digit"
            "all_urdu" -> category == "urdu"
            "all_func" -> category == "func"
            "all_keys" -> true
            else -> false
        }
    }
    return scopeMatches.firstOrNull()
}

fun resolveCustomShape(shapeName: String, baseShape: RoundedCornerShape): RoundedCornerShape {
    return when (shapeName.lowercase()) {
        "rounded" -> RoundedCornerShape(16.dp)
        "squircle" -> RoundedCornerShape(10.dp)
        "pill" -> RoundedCornerShape(24.dp)
        "sharp" -> RoundedCornerShape(2.dp)
        "circle" -> RoundedCornerShape(32.dp)
        "pill_xl" -> RoundedCornerShape(28.dp)
        "square_sharp" -> RoundedCornerShape(0.dp)
        "neon_outline" -> RoundedCornerShape(12.dp)
        "glass_bubble" -> RoundedCornerShape(20.dp)
        else -> baseShape
    }
}

@Composable
fun AlphaKeyboardLayout(
    preferences: KeyboardPreferences,
    activeLanguage: String,
    showNumberRow: Boolean,
    isShifted: Boolean,
    isCapsLock: Boolean,
    activeFontStyleId: String = "normal",
    keyHeight: androidx.compose.ui.unit.Dp = 46.dp,
    keyBgColor: Color,
    keyTextColor: Color,
    keyBorderColor: Color,
    accentColor: Color,
    keyShape: RoundedCornerShape,
    imeAction: Int = EditorInfo.IME_ACTION_NONE,
    isMultiLine: Boolean = false,
    soundSpeechHelper: SoundAndSpeechHelper? = null,
    onChar: (String) -> Unit,
    onDelete: () -> Unit,
    onShift: () -> Unit,
    onModeChange: (KeyboardMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onSwitchKeyboard: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onCursorMove: ((Int) -> Unit)?
) {
    val context = LocalContext.current
    val enterIcon = getEnterIcon(imeAction, isMultiLine)
    var showUrduDiacritics by remember { mutableStateOf(false) }

    val keyOverrides = remember(preferences.customKeyOverridesJson) {
        val map = mutableMapOf<String, KeyOverrideInfo>()
        try {
            val json = org.json.JSONObject(preferences.customKeyOverridesJson)
            val keys = json.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val obj = json.getJSONObject(k)
                val info = KeyOverrideInfo(
                    label = obj.optString("label", k),
                    output = obj.optString("output", k),
                    longPress = obj.optString("longPress", ""),
                    bgColor = if (obj.has("bgColor")) obj.getLong("bgColor") else null,
                    borderColor = if (obj.has("borderColor")) obj.getLong("borderColor") else null,
                    textColor = if (obj.has("textColor")) obj.getLong("textColor") else null,
                    sizeWeight = obj.optDouble("sizeWeight", 1.0).toFloat().coerceIn(0.4f, 3.0f),
                    shape = obj.optString("shape", "default"),
                    galleryImagePath = obj.optString("galleryImagePath", null).takeIf { !it.isNullOrBlank() },
                    imageAlpha = obj.optDouble("imageAlpha", 1.0).toFloat().coerceIn(0.1f, 1.0f),
                    imageScale = obj.optDouble("imageScale", 1.0).toFloat().coerceIn(0.5f, 3.0f),
                    imageOffsetX = obj.optDouble("imageOffsetX", 0.0).toFloat(),
                    imageOffsetY = obj.optDouble("imageOffsetY", 0.0).toFloat(),
                    imageFitMode = obj.optString("imageFitMode", "fill"),
                    targetScope = obj.optString("targetScope", "current"),
                    targetStyles = obj.optString("targetStyles", "all"),
                    borderEnabled = if (obj.has("borderEnabled")) obj.getBoolean("borderEnabled") else null
                )
                map[k] = info
            }
        } catch (_: Exception) {}
        map
    }

    val baseRow1 = when (activeLanguage) {
        "ur" -> if (isShifted) KeyboardLayoutHelper.urduShiftRow1 else KeyboardLayoutHelper.urduRow1
        "ar" -> KeyboardLayoutHelper.arabicRow1
        "ps" -> KeyboardLayoutHelper.pashtoRow1
        else -> KeyboardLayoutHelper.qwertyRow1
    }
    val baseRow2 = when (activeLanguage) {
        "ur" -> if (isShifted) KeyboardLayoutHelper.urduShiftRow2 else KeyboardLayoutHelper.urduRow2
        "ar" -> KeyboardLayoutHelper.arabicRow2
        "ps" -> KeyboardLayoutHelper.pashtoRow2
        else -> KeyboardLayoutHelper.qwertyRow2
    }
    val baseRow3 = when (activeLanguage) {
        "ur" -> if (isShifted) KeyboardLayoutHelper.urduShiftRow3 else KeyboardLayoutHelper.urduRow3
        "ar" -> KeyboardLayoutHelper.arabicRow3
        "ps" -> KeyboardLayoutHelper.pashtoRow3
        else -> KeyboardLayoutHelper.qwertyRow3
    }

    // Support rearranged custom row orders
    val (row1, row2, row3) = remember(preferences.customKeyRowOrdersJson, activeLanguage, isShifted) {
        if (activeLanguage == "en") {
            try {
                val json = org.json.JSONObject(preferences.customKeyRowOrdersJson)
                val r1 = if (json.has("row1")) {
                    val arr = json.getJSONArray("row1")
                    (0 until arr.length()).map { arr.getString(it) }
                } else baseRow1
                val r2 = if (json.has("row2")) {
                    val arr = json.getJSONArray("row2")
                    (0 until arr.length()).map { arr.getString(it) }
                } else baseRow2
                val r3 = if (json.has("row3")) {
                    val arr = json.getJSONArray("row3")
                    (0 until arr.length()).map { arr.getString(it) }
                } else baseRow3
                Triple(r1, r2, r3)
            } catch (_: Exception) {
                Triple(baseRow1, baseRow2, baseRow3)
            }
        } else {
            Triple(baseRow1, baseRow2, baseRow3)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Optional Number Row
        if (showNumberRow) {
            val numRow = if (activeLanguage == "ur") KeyboardLayoutHelper.urduNumberRow else KeyboardLayoutHelper.numberRow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                numRow.forEach { num ->
                    val keyId = "digit_$num"
                    val override = resolveKeyVisualOverride(keyId, "digit", activeFontStyleId, keyOverrides)
                    val display = if (override != null && override.targetScope == "current" && override.label.isNotBlank() && override.label != num) override.label else num
                    val output = if (override != null && override.targetScope == "current" && override.output.isNotBlank() && override.output != num) override.output else num
                    val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor.copy(alpha = 0.6f)
                    val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences.areKeyBordersEnabled)
                    val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor.copy(alpha = 0.85f)
                    val finalWeight = (override?.sizeWeight ?: 1.0f).coerceIn(0.5f, 2.5f)
                    val finalShape = if (override != null) resolveCustomShape(override.shape, keyShape) else keyShape

                    KeyItem(
                        text = display,
                        keyHeight = keyHeight,
                        modifier = Modifier.weight(finalWeight),
                        keyBgColor = finalBg,
                        keyTextColor = finalTextColor,
                        borderColor = finalBorder,
                        keyShape = finalShape,
                        galleryImagePath = override?.galleryImagePath,
                        imageAlpha = override?.imageAlpha ?: 1.0f,
                        customAudioPath = override?.customAudioPath,
                        audioVolume = override?.audioVolume ?: 1.0f,
                        audioLoop = override?.audioLoop ?: false,
                        audioOffsetMs = override?.audioOffsetMs ?: 0,
                        soundHelper = soundSpeechHelper,
                        onClick = { onChar(output) }
                    )
                }
            }
        }

        // Dedicated Urdu Diacritics Strip (Toggled by َُِ button in Urdu mode)
        if (activeLanguage == "ur" && showUrduDiacritics) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(keyBgColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(KeyboardLayoutHelper.urduDiacritics) { mark ->
                    Surface(
                        onClick = { onChar(mark) },
                        shape = RoundedCornerShape(6.dp),
                        color = keyBgColor.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, resolveEffectiveKeyBorder(null, accentColor.copy(alpha = 0.5f), preferences.areKeyBordersEnabled)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(mark, color = keyTextColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            row1.forEachIndexed { index, letter ->
                if (preferences.isSplitKeyboardEnabled && index == row1.size / 2) {
                    Spacer(modifier = Modifier.weight(0.75f))
                }
                val isUpper = activeLanguage == "en" && isShifted
                val category = if (activeLanguage == "en") (if (isShifted) "upper" else "lower") else "urdu"
                val keyId = if (activeLanguage == "en") (if (isShifted) "upper_${letter.uppercase()}" else "lower_${letter.lowercase()}") else "urdu_$letter"
                val nativeChar = if (activeLanguage == "en" && isShifted) letter.uppercase() else if (activeLanguage == "en") letter.lowercase() else letter
                val override = resolveKeyVisualOverride(keyId, category, activeFontStyleId, keyOverrides)
                val defaultDisplay = nativeChar
                val display = if (override != null && override.targetScope == "current" && override.label.isNotBlank() && override.label != letter.uppercase() && override.label != letter.lowercase()) {
                    if (isShifted) override.label.uppercase() else override.label
                } else defaultDisplay
                val output = if (override != null && override.targetScope == "current" && override.output.isNotBlank() && override.output != letter.uppercase() && override.output != letter.lowercase()) {
                    if (isShifted) override.output.uppercase() else override.output
                } else display

                val fontStyledChar = if (activeFontStyleId != "normal") {
                    FontRepository.transformText(display, activeFontStyleId, context)
                } else {
                    display
                }
                val rawAlts = KeyboardLayoutHelper.longPressAlternatives[letter] ?: emptyList()
                val alts = if (override != null && override.longPress.isNotBlank()) {
                    listOf(override.longPress) + rawAlts
                } else rawAlts

                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences.areKeyBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1.0f).coerceIn(0.5f, 2.5f)
                val finalShape = if (override != null) resolveCustomShape(override.shape, keyShape) else keyShape

                KeyItem(
                    text = fontStyledChar,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = finalShape,
                    fontSize = if (fontStyledChar.length > 2) 13.sp else 18.sp,
                    alternatives = if (fontStyledChar != display && alts.isEmpty()) listOf(display) else alts,
                    is3DBubble = preferences.is3DBubbleEnabled,
                    isInvisible = preferences.isInvisibleKeyboardEnabled,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onSelectAlternative = { onChar(it) },
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 2 (with slight horizontal inset for standard layout)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            row2.forEachIndexed { index, letter ->
                if (preferences.isSplitKeyboardEnabled && index == row2.size / 2) {
                    Spacer(modifier = Modifier.weight(0.75f))
                }
                val isUpper = activeLanguage == "en" && isShifted
                val category = if (activeLanguage == "en") (if (isShifted) "upper" else "lower") else "urdu"
                val keyId = if (activeLanguage == "en") (if (isShifted) "upper_${letter.uppercase()}" else "lower_${letter.lowercase()}") else "urdu_$letter"
                val nativeChar = if (activeLanguage == "en" && isShifted) letter.uppercase() else if (activeLanguage == "en") letter.lowercase() else letter
                val override = resolveKeyVisualOverride(keyId, category, activeFontStyleId, keyOverrides)
                val defaultDisplay = nativeChar
                val display = if (override != null && override.targetScope == "current" && override.label.isNotBlank() && override.label != letter.uppercase() && override.label != letter.lowercase()) {
                    if (isShifted) override.label.uppercase() else override.label
                } else defaultDisplay
                val output = if (override != null && override.targetScope == "current" && override.output.isNotBlank() && override.output != letter.uppercase() && override.output != letter.lowercase()) {
                    if (isShifted) override.output.uppercase() else override.output
                } else display

                val fontStyledChar = if (activeFontStyleId != "normal") {
                    FontRepository.transformText(display, activeFontStyleId, context)
                } else {
                    display
                }
                val rawAlts = KeyboardLayoutHelper.longPressAlternatives[letter] ?: emptyList()
                val alts = if (override != null && override.longPress.isNotBlank()) {
                    listOf(override.longPress) + rawAlts
                } else rawAlts

                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences.areKeyBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1.0f).coerceIn(0.5f, 2.5f)
                val finalShape = if (override != null) resolveCustomShape(override.shape, keyShape) else keyShape

                KeyItem(
                    text = fontStyledChar,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = finalShape,
                    fontSize = if (fontStyledChar.length > 2) 13.sp else 18.sp,
                    alternatives = if (fontStyledChar != display && alts.isEmpty()) listOf(display) else alts,
                    is3DBubble = preferences.is3DBubbleEnabled,
                    isInvisible = preferences.isInvisibleKeyboardEnabled,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onSelectAlternative = { onChar(it) },
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 3 (Shift + letters + Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shift Key
            val shiftOverride = resolveKeyVisualOverride("func_shift", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("shift", "func", activeFontStyleId, keyOverrides)
            val shiftShape = if (shiftOverride != null) resolveCustomShape(shiftOverride.shape, keyShape) else keyShape
            val shiftBg = if (shiftOverride?.bgColor != null) Color(shiftOverride.bgColor) else (if (isShifted) keyBgColor.copy(alpha = 0.9f) else keyBgColor.copy(alpha = 0.7f))
            val shiftBorder = resolveEffectiveKeyBorder(shiftOverride, if (isShifted) accentColor else keyBorderColor, preferences.areKeyBordersEnabled)
            val shiftWeight = (1.4f * (shiftOverride?.sizeWeight ?: 1.0f)).coerceIn(0.6f, 3.0f)
            val shiftTextColor = if (shiftOverride?.textColor != null) Color(shiftOverride.textColor) else (if (isShifted) accentColor else keyTextColor)

            KeyItem(
                icon = {
                    Icon(
                        imageVector = if (isCapsLock) Icons.Default.VerticalAlignTop else Icons.Default.ArrowUpward,
                        contentDescription = "Shift",
                        tint = shiftTextColor,
                        modifier = Modifier.size(20.dp)
                    )
                },
                keyHeight = keyHeight,
                modifier = Modifier.weight(shiftWeight),
                keyBgColor = shiftBg,
                borderColor = shiftBorder,
                keyShape = shiftShape,
                is3DBubble = preferences.is3DBubbleEnabled,
                isInvisible = preferences.isInvisibleKeyboardEnabled,
                galleryImagePath = shiftOverride?.galleryImagePath,
                imageAlpha = shiftOverride?.imageAlpha ?: 1.0f,
                customAudioPath = shiftOverride?.customAudioPath,
                audioVolume = shiftOverride?.audioVolume ?: 1.0f,
                audioLoop = shiftOverride?.audioLoop ?: false,
                audioOffsetMs = shiftOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = onShift
            )

            row3.forEachIndexed { index, letter ->
                if (preferences.isSplitKeyboardEnabled && index == row3.size / 2) {
                    Spacer(modifier = Modifier.weight(0.75f))
                }
                val isUpper = activeLanguage == "en" && isShifted
                val category = if (activeLanguage == "en") (if (isShifted) "upper" else "lower") else "urdu"
                val keyId = if (activeLanguage == "en") (if (isShifted) "upper_${letter.uppercase()}" else "lower_${letter.lowercase()}") else "urdu_$letter"
                val nativeChar = if (activeLanguage == "en" && isShifted) letter.uppercase() else if (activeLanguage == "en") letter.lowercase() else letter
                val override = resolveKeyVisualOverride(keyId, category, activeFontStyleId, keyOverrides)
                val defaultDisplay = nativeChar
                val display = if (override != null && override.targetScope == "current" && override.label.isNotBlank() && override.label != letter.uppercase() && override.label != letter.lowercase()) {
                    if (isShifted) override.label.uppercase() else override.label
                } else defaultDisplay
                val output = if (override != null && override.targetScope == "current" && override.output.isNotBlank() && override.output != letter.uppercase() && override.output != letter.lowercase()) {
                    if (isShifted) override.output.uppercase() else override.output
                } else display

                val fontStyledChar = if (activeFontStyleId != "normal") {
                    FontRepository.transformText(display, activeFontStyleId, context)
                } else {
                    display
                }
                val rawAlts = KeyboardLayoutHelper.longPressAlternatives[letter] ?: emptyList()
                val alts = if (override != null && override.longPress.isNotBlank()) {
                    listOf(override.longPress) + rawAlts
                } else rawAlts

                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences.areKeyBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1.0f).coerceIn(0.5f, 2.5f)
                val finalShape = if (override != null) resolveCustomShape(override.shape, keyShape) else keyShape

                KeyItem(
                    text = fontStyledChar,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = finalShape,
                    fontSize = if (fontStyledChar.length > 2) 13.sp else 18.sp,
                    alternatives = if (fontStyledChar != display && alts.isEmpty()) listOf(display) else alts,
                    is3DBubble = preferences.is3DBubbleEnabled,
                    isInvisible = preferences.isInvisibleKeyboardEnabled,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onSelectAlternative = { onChar(it) },
                    onClick = { onChar(output) }
                )
            }

            // Backspace Key with continuous repeating delete on hold
            val backspaceOverride = resolveKeyVisualOverride("func_backspace", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("backspace", "func", activeFontStyleId, keyOverrides)
            val backspaceBg = if (backspaceOverride?.bgColor != null) Color(backspaceOverride.bgColor) else keyBgColor
            val backspaceBorder = resolveEffectiveKeyBorder(backspaceOverride, keyBorderColor, preferences.areKeyBordersEnabled)
            val backspaceTextColor = if (backspaceOverride?.textColor != null) Color(backspaceOverride.textColor) else keyTextColor
            val backspaceShape = if (backspaceOverride != null) resolveCustomShape(backspaceOverride.shape, keyShape) else keyShape
            val backspaceWeight = (1.4f * (backspaceOverride?.sizeWeight ?: 1.0f)).coerceIn(0.6f, 3.0f)

            BackspaceKeyItem(
                modifier = Modifier.weight(backspaceWeight),
                keyHeight = keyHeight,
                keyBgColor = backspaceBg,
                borderColor = backspaceBorder,
                keyTextColor = backspaceTextColor,
                keyShape = backspaceShape,
                label = backspaceOverride?.label,
                is3DBubble = preferences.is3DBubbleEnabled,
                isInvisible = preferences.isInvisibleKeyboardEnabled,
                galleryImagePath = backspaceOverride?.galleryImagePath,
                imageAlpha = backspaceOverride?.imageAlpha ?: 1.0f,
                customAudioPath = backspaceOverride?.customAudioPath,
                audioVolume = backspaceOverride?.audioVolume ?: 1.0f,
                audioLoop = backspaceOverride?.audioLoop ?: false,
                audioOffsetMs = backspaceOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onDelete = onDelete
            )
        }

        // Row 4 (Mode switch, Globe, Diacritics toggle, Spacebar with swipe, Period, Enter)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ?123 Switch
            val symSwitchOverride = resolveKeyVisualOverride("func_symbols", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("symbols", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("?123", "func", activeFontStyleId, keyOverrides)
            val symSwitchBg = if (symSwitchOverride?.bgColor != null) Color(symSwitchOverride.bgColor) else keyBgColor.copy(alpha = 0.75f)
            val symSwitchBorder = resolveEffectiveKeyBorder(symSwitchOverride, keyBorderColor, preferences.areKeyBordersEnabled)
            val symSwitchTextColor = if (symSwitchOverride?.textColor != null) Color(symSwitchOverride.textColor) else keyTextColor
            val symSwitchShape = if (symSwitchOverride != null) resolveCustomShape(symSwitchOverride.shape, keyShape) else keyShape
            val symSwitchWeight = (1.2f * (symSwitchOverride?.sizeWeight ?: 1.0f)).coerceIn(0.5f, 2.5f)

            KeyItem(
                text = symSwitchOverride?.label?.ifBlank { "?123" } ?: "?123",
                keyHeight = keyHeight,
                modifier = Modifier.weight(symSwitchWeight),
                keyBgColor = symSwitchBg,
                keyTextColor = symSwitchTextColor,
                borderColor = symSwitchBorder,
                keyShape = symSwitchShape,
                fontSize = 13.sp,
                galleryImagePath = symSwitchOverride?.galleryImagePath,
                imageAlpha = symSwitchOverride?.imageAlpha ?: 1.0f,
                customAudioPath = symSwitchOverride?.customAudioPath,
                audioVolume = symSwitchOverride?.audioVolume ?: 1.0f,
                audioLoop = symSwitchOverride?.audioLoop ?: false,
                audioOffsetMs = symSwitchOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.SYMBOLS1) }
            )

            // Emoji or Globe button beside Spacebar by default (?123 | Emoji | Wide Spacebar | Punctuation | Enter)
            val emojiOverride = resolveKeyVisualOverride("func_emoji", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("emoji", "func", activeFontStyleId, keyOverrides)
            val emojiDisplay = emojiOverride?.label?.ifBlank { "😊" } ?: "😊"
            val emojiBg = if (emojiOverride?.bgColor != null) Color(emojiOverride.bgColor) else keyBgColor.copy(alpha = 0.75f)
            val emojiBorder = resolveEffectiveKeyBorder(emojiOverride, keyBorderColor, preferences.areKeyBordersEnabled)
            val emojiTextColor = if (emojiOverride?.textColor != null) Color(emojiOverride.textColor) else keyTextColor
            val emojiWeight = (emojiOverride?.sizeWeight ?: 1.0f).coerceIn(0.5f, 2.5f)
            val emojiShape = if (emojiOverride != null) resolveCustomShape(emojiOverride.shape, keyShape) else keyShape

            if (preferences.emojiButtonPosition == "beside_spacebar") {
                KeyItem(
                    text = emojiDisplay,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(emojiWeight),
                    keyBgColor = emojiBg,
                    keyTextColor = emojiTextColor,
                    borderColor = emojiBorder,
                    keyShape = emojiShape,
                    fontSize = 16.sp,
                    galleryImagePath = emojiOverride?.galleryImagePath,
                    imageAlpha = emojiOverride?.imageAlpha ?: 1.0f,
                    customAudioPath = emojiOverride?.customAudioPath,
                    audioVolume = emojiOverride?.audioVolume ?: 1.0f,
                    audioLoop = emojiOverride?.audioLoop ?: false,
                    audioOffsetMs = emojiOverride?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onModeChange(KeyboardMode.EMOJI) },
                    onLongClick = { onModeChange(KeyboardMode.LANGUAGE_PICKER) }
                )
            } else {
                KeyItem(
                    text = "🌐",
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(1.0f),
                    keyBgColor = keyBgColor.copy(alpha = 0.75f),
                    keyTextColor = keyTextColor,
                    borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences.areKeyBordersEnabled),
                    keyShape = keyShape,
                    fontSize = 16.sp,
                    soundHelper = soundSpeechHelper,
                    onClick = {
                        val langs = listOf("en", "ur", "ru", "ar", "ps", "hi")
                        val nextLang = langs[(langs.indexOf(activeLanguage) + 1) % langs.size]
                        onLanguageChange(nextLang)
                    },
                    onLongClick = { onModeChange(KeyboardMode.LANGUAGE_PICKER) }
                )
            }

            // Dedicated Urdu Diacritics button (َُِ) when Urdu language is active
            if (activeLanguage == "ur") {
                KeyItem(
                    text = "َُِ",
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(0.9f),
                    keyBgColor = if (showUrduDiacritics) accentColor.copy(alpha = 0.35f) else keyBgColor.copy(alpha = 0.75f),
                    keyTextColor = if (showUrduDiacritics) accentColor else keyTextColor,
                    borderColor = resolveEffectiveKeyBorder(null, if (showUrduDiacritics) accentColor else keyBorderColor, preferences.areKeyBordersEnabled),
                    keyShape = keyShape,
                    fontSize = 15.sp,
                    soundHelper = soundSpeechHelper,
                    onClick = { showUrduDiacritics = !showUrduDiacritics }
                )
            }

            // Dedicated always-visible Keyboard Switch key (⌨️ icon) directly beside Spacebar
            KeyItem(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Switch Keyboard",
                        tint = keyTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                },
                keyHeight = keyHeight,
                modifier = Modifier.weight(0.9f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences.areKeyBordersEnabled),
                keyShape = keyShape,
                soundHelper = soundSpeechHelper,
                onClick = onSwitchKeyboard
            )

            // Spacebar with drag gestures for cursor navigation
            var totalDrag by remember { mutableFloatStateOf(0f) }
            val spaceOverride = resolveKeyVisualOverride("func_space", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("space", "func", activeFontStyleId, keyOverrides)
            val spaceLabel = when {
                spaceOverride != null && spaceOverride.label.isNotBlank() -> spaceOverride.label
                activeLanguage == "ur" -> "اردو • X-KEYBOARD"
                activeLanguage == "ar" -> "العربية • X-KEYBOARD"
                activeLanguage == "ps" -> "پښتو • X-KEYBOARD"
                activeLanguage == "ru" -> "Roman Urdu • X-KEYBOARD"
                activeLanguage == "hi" -> "हिन्दी • X-KEYBOARD"
                else -> "English • X-KEYBOARD"
            }
            val spaceBg = if (spaceOverride?.bgColor != null) Color(spaceOverride.bgColor) else keyBgColor
            val spaceBorder = resolveEffectiveKeyBorder(spaceOverride, keyBorderColor, preferences.areKeyBordersEnabled)
            val spaceTextColor = if (spaceOverride?.textColor != null) Color(spaceOverride.textColor) else keyTextColor.copy(alpha = 0.45f)
            val spaceShape = if (spaceOverride != null) resolveCustomShape(spaceOverride.shape, keyShape) else keyShape
            val baseSpaceWeight = if (activeLanguage == "ur") 3.0f else 3.8f
            val spaceWeight = (baseSpaceWeight * (spaceOverride?.sizeWeight ?: 1.0f)).coerceIn(1.5f, 6.0f)
            val spaceAction = {
                if (spaceOverride != null && spaceOverride.output.isNotBlank()) {
                    onChar(spaceOverride.output)
                } else {
                    onSpace()
                }
            }

            Box(
                modifier = Modifier
                    .weight(spaceWeight)
                    .height(keyHeight)
                    .clip(spaceShape)
                    .background(spaceBg)
                    .border(BorderStroke(1.dp, spaceBorder), spaceShape)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, dragAmount ->
                                change.consume()
                                totalDrag += dragAmount.x
                                if (totalDrag > 35f) {
                                    onCursorMove?.invoke(1)
                                    totalDrag = 0f
                                } else if (totalDrag < -35f) {
                                    onCursorMove?.invoke(-1)
                                    totalDrag = 0f
                                }
                            },
                            onDragEnd = { totalDrag = 0f },
                            onDragCancel = { totalDrag = 0f }
                        )
                    }
                    .clickable { spaceAction() },
                contentAlignment = Alignment.Center
            ) {
                if (!spaceOverride?.galleryImagePath.isNullOrBlank()) {
                    val file = remember(spaceOverride?.galleryImagePath) { java.io.File(spaceOverride!!.galleryImagePath!!) }
                    if (file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = null,
                            contentScale = if (spaceOverride.imageFitMode == "fit") ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = spaceOverride.imageOffsetX.dp, y = spaceOverride.imageOffsetY.dp)
                                .graphicsLayer(scaleX = spaceOverride.imageScale, scaleY = spaceOverride.imageScale)
                                .alpha(spaceOverride.imageAlpha)
                        )
                    }
                }
                Text(
                    text = spaceLabel,
                    color = spaceTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }

            // Period or language punctuation with long-press alternatives
            val periodOverride = resolveKeyVisualOverride("symbol_period", "symbol", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride(".", "symbol", activeFontStyleId, keyOverrides)
            val defaultPeriod = if (activeLanguage == "ur") "۔" else "."
            val periodDisplay = periodOverride?.label?.ifBlank { defaultPeriod } ?: defaultPeriod
            val periodOutput = periodOverride?.output?.ifBlank { defaultPeriod } ?: defaultPeriod
            val periodBg = if (periodOverride?.bgColor != null) Color(periodOverride.bgColor) else keyBgColor
            val periodBorder = resolveEffectiveKeyBorder(periodOverride, keyBorderColor, preferences.areKeyBordersEnabled)
            val periodTextColor = if (periodOverride?.textColor != null) Color(periodOverride.textColor) else keyTextColor
            val periodWeight = (periodOverride?.sizeWeight ?: 0.9f).coerceIn(0.5f, 2.5f)
            val periodShape = if (periodOverride != null) resolveCustomShape(periodOverride.shape, keyShape) else keyShape

            KeyItem(
                text = periodDisplay,
                keyHeight = keyHeight,
                modifier = Modifier.weight(periodWeight),
                keyBgColor = periodBg,
                keyTextColor = periodTextColor,
                borderColor = periodBorder,
                keyShape = periodShape,
                fontSize = 18.sp,
                alternatives = if (activeLanguage == "ur") listOf("؟", "!", "،", "؛", ".") else listOf(",", "?", "!", "-", "'"),
                galleryImagePath = periodOverride?.galleryImagePath,
                imageAlpha = periodOverride?.imageAlpha ?: 1.0f,
                customAudioPath = periodOverride?.customAudioPath,
                audioVolume = periodOverride?.audioVolume ?: 1.0f,
                audioLoop = periodOverride?.audioLoop ?: false,
                audioOffsetMs = periodOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onSelectAlternative = { onChar(it) },
                onClick = { onChar(periodOutput) }
            )

            // Enter Key
            val enterOverride = resolveKeyVisualOverride("func_enter", "func", activeFontStyleId, keyOverrides) ?: resolveKeyVisualOverride("enter", "func", activeFontStyleId, keyOverrides)
            val enterIconTint = if (accentColor.red * 0.299f + accentColor.green * 0.587f + accentColor.blue * 0.114f > 0.6f) Color(0xFF1E1F24) else Color.White
            val enterBg = if (enterOverride?.bgColor != null) Color(enterOverride.bgColor) else accentColor
            val enterBorder = resolveEffectiveKeyBorder(enterOverride, accentColor, preferences.areKeyBordersEnabled)
            val enterTextColor = if (enterOverride?.textColor != null) Color(enterOverride.textColor) else enterIconTint
            val enterWeight = (enterOverride?.sizeWeight ?: 1.3f).coerceIn(0.5f, 3.0f)
            val enterShape = if (enterOverride != null) resolveCustomShape(enterOverride.shape, keyShape) else keyShape
            val enterAction = {
                if (enterOverride != null && enterOverride.output.isNotBlank()) {
                    onChar(enterOverride.output)
                } else {
                    onEnter()
                }
            }

            KeyItem(
                icon = if (enterOverride != null && enterOverride.label.isNotBlank()) null else {
                    {
                        Icon(
                            imageVector = enterIcon,
                            contentDescription = "Enter",
                            tint = enterTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                text = if (enterOverride != null && enterOverride.label.isNotBlank()) enterOverride.label else null,
                keyHeight = keyHeight,
                modifier = Modifier.weight(enterWeight),
                keyBgColor = enterBg,
                keyTextColor = enterTextColor,
                borderColor = enterBorder,
                keyShape = enterShape,
                galleryImagePath = enterOverride?.galleryImagePath,
                imageAlpha = enterOverride?.imageAlpha ?: 1.0f,
                customAudioPath = enterOverride?.customAudioPath,
                audioVolume = enterOverride?.audioVolume ?: 1.0f,
                audioLoop = enterOverride?.audioLoop ?: false,
                audioOffsetMs = enterOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = enterAction
            )
        }
    }
}

@Composable
fun Symbols1KeyboardLayout(
    keyBgColor: Color,
    keyTextColor: Color,
    keyBorderColor: Color,
    accentColor: Color,
    keyShape: RoundedCornerShape,
    keyHeight: androidx.compose.ui.unit.Dp = 46.dp,
    activeFontStyleId: String = "normal",
    imeAction: Int = EditorInfo.IME_ACTION_NONE,
    isMultiLine: Boolean = false,
    preferences: KeyboardPreferences? = null,
    soundSpeechHelper: SoundAndSpeechHelper? = null,
    onChar: (String) -> Unit,
    onDelete: () -> Unit,
    onModeChange: (KeyboardMode) -> Unit,
    onSwitchKeyboard: () -> Unit = {},
    onSpace: () -> Unit,
    onEnter: () -> Unit
) {
    val enterIcon = getEnterIcon(imeAction, isMultiLine)

    val keyOverrides = remember(preferences?.customKeyOverridesJson) {
        val map = mutableMapOf<String, KeyOverrideInfo>()
        if (preferences != null) {
            try {
                val json = org.json.JSONObject(preferences.customKeyOverridesJson)
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val obj = json.getJSONObject(k)
                    val info = KeyOverrideInfo(
                        label = obj.optString("label", k),
                        output = obj.optString("output", k),
                        longPress = obj.optString("longPress", ""),
                        bgColor = if (obj.has("bgColor")) obj.getLong("bgColor") else null,
                        borderColor = if (obj.has("borderColor")) obj.getLong("borderColor") else null,
                        textColor = if (obj.has("textColor")) obj.getLong("textColor") else null,
                        sizeWeight = obj.optDouble("sizeWeight", 1.0).toFloat().coerceIn(0.4f, 3.0f),
                        shape = obj.optString("shape", "default"),
                        galleryImagePath = obj.optString("galleryImagePath", null).takeIf { !it.isNullOrBlank() },
                        imageAlpha = obj.optDouble("imageAlpha", 1.0).toFloat().coerceIn(0.1f, 1.0f),
                        imageScale = obj.optDouble("imageScale", 1.0).toFloat().coerceIn(0.5f, 3.0f),
                        imageOffsetX = obj.optDouble("imageOffsetX", 0.0).toFloat(),
                        imageOffsetY = obj.optDouble("imageOffsetY", 0.0).toFloat(),
                        imageFitMode = obj.optString("imageFitMode", "fill"),
                        targetScope = obj.optString("targetScope", "current"),
                        targetStyles = obj.optString("targetStyles", "all"),
                        borderEnabled = if (obj.has("borderEnabled")) obj.getBoolean("borderEnabled") else null
                    )
                    map[k] = info
                }
            } catch (_: Exception) {}
        }
        map
    }

    fun getKeyOverride(key: String): KeyOverrideInfo? {
        val category = if (key.length == 1 && key[0] in '0'..'9') "digit" else "symbol"
        val keyId = if (category == "digit") "digit_$key" else "symbol_$key"
        return resolveKeyVisualOverride(keyId, category, activeFontStyleId, keyOverrides)
            ?: resolveKeyVisualOverride(key, category, activeFontStyleId, keyOverrides)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: 1 2 3 4 5 6 7 8 9 0
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            KeyboardLayoutHelper.symbols1Row1.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences?.areKeyBordersEnabled ?: true)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 2: @ # $ _ & - + ( ) /
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            KeyboardLayoutHelper.symbols1Row2.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences?.areKeyBordersEnabled ?: true)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 3: =\\< switch, * " ' : ; ! ?, Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyItem(
                text = "=\\<",
                keyHeight = keyHeight,
                modifier = Modifier.weight(1.3f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = accentColor,
                borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                fontSize = 13.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.SYMBOLS2) }
            )

            KeyboardLayoutHelper.symbols1Row3.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val finalBorder = resolveEffectiveKeyBorder(override, keyBorderColor, preferences?.areKeyBordersEnabled ?: true)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    keyHeight = keyHeight,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }

            val backspaceOverride = getKeyOverride("backspace") ?: getKeyOverride("key_backspace")
            val backspaceBg = if (backspaceOverride?.bgColor != null) Color(backspaceOverride.bgColor) else keyBgColor
            val backspaceBorder = resolveEffectiveKeyBorder(backspaceOverride, keyBorderColor, preferences?.areKeyBordersEnabled ?: true)
            val backspaceTextColor = if (backspaceOverride?.textColor != null) Color(backspaceOverride.textColor) else keyTextColor
            val backspaceShape = if (backspaceOverride != null) resolveCustomShape(backspaceOverride.shape, keyShape) else keyShape
            val backspaceWeight = (1.3f * (backspaceOverride?.sizeWeight ?: 1.0f)).coerceIn(0.6f, 3.0f)

            BackspaceKeyItem(
                modifier = Modifier.weight(backspaceWeight),
                keyHeight = keyHeight,
                keyBgColor = backspaceBg,
                borderColor = backspaceBorder,
                keyTextColor = backspaceTextColor,
                keyShape = backspaceShape,
                label = backspaceOverride?.label,
                is3DBubble = preferences?.is3DBubbleEnabled ?: false,
                isInvisible = preferences?.isInvisibleKeyboardEnabled ?: false,
                galleryImagePath = backspaceOverride?.galleryImagePath,
                imageAlpha = backspaceOverride?.imageAlpha ?: 1.0f,
                customAudioPath = backspaceOverride?.customAudioPath,
                audioVolume = backspaceOverride?.audioVolume ?: 1.0f,
                audioLoop = backspaceOverride?.audioLoop ?: false,
                audioOffsetMs = backspaceOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onDelete = onDelete
            )
        }

        // Row 4: ABC, 😊, ,, SPACE, ., Enter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyItem(
                text = "ABC",
                keyHeight = keyHeight,
                modifier = Modifier.weight(1.3f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = keyTextColor,
                borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                fontSize = 13.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.ALPHA) }
            )

            KeyItem(
                text = "😊",
                keyHeight = keyHeight,
                modifier = Modifier.weight(1.0f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = keyTextColor,
                borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                fontSize = 17.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.EMOJI) }
            )

            val commaOverride = getKeyOverride(",")
            KeyItem(
                text = commaOverride?.label?.ifBlank { "," } ?: ",",
                keyHeight = keyHeight,
                modifier = Modifier.weight(commaOverride?.sizeWeight ?: 0.9f),
                keyBgColor = if (commaOverride?.bgColor != null) Color(commaOverride.bgColor) else keyBgColor,
                keyTextColor = if (commaOverride?.textColor != null) Color(commaOverride.textColor) else keyTextColor,
                borderColor = resolveEffectiveKeyBorder(commaOverride, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                fontSize = 18.sp,
                galleryImagePath = commaOverride?.galleryImagePath,
                imageAlpha = commaOverride?.imageAlpha ?: 1.0f,
                imageScale = commaOverride?.imageScale ?: 1.0f,
                imageOffsetX = commaOverride?.imageOffsetX ?: 0.0f,
                imageOffsetY = commaOverride?.imageOffsetY ?: 0.0f,
                imageFitMode = commaOverride?.imageFitMode ?: "fill",
                soundHelper = soundSpeechHelper,
                onClick = { onChar(commaOverride?.output?.ifBlank { "," } ?: ",") }
            )

            // PART 6: Dedicated always-visible Keyboard Switch key (⌨️ icon) directly beside Spacebar
            KeyItem(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Switch Keyboard",
                        tint = keyTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                },
                keyHeight = keyHeight,
                modifier = Modifier.weight(0.9f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                borderColor = resolveEffectiveKeyBorder(null, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                soundHelper = soundSpeechHelper,
                onClick = onSwitchKeyboard
            )

            val spaceOverride = getKeyOverride("space") ?: getKeyOverride("key_space")
            val spaceBg = if (spaceOverride?.bgColor != null) Color(spaceOverride.bgColor) else keyBgColor
            val spaceBorder = resolveEffectiveKeyBorder(spaceOverride, keyBorderColor, preferences?.areKeyBordersEnabled ?: true)
            val spaceTextColor = if (spaceOverride?.textColor != null) Color(spaceOverride.textColor) else keyTextColor.copy(alpha = 0.45f)
            val spaceWeight = (3.2f * (spaceOverride?.sizeWeight ?: 1.0f)).coerceIn(1.5f, 6.0f)
            val spaceAction = {
                if (spaceOverride != null && spaceOverride.output.isNotBlank()) {
                    onChar(spaceOverride.output)
                } else {
                    onSpace()
                }
            }

            Box(
                modifier = Modifier
                    .weight(spaceWeight)
                    .height(keyHeight)
                    .clip(keyShape)
                    .background(spaceBg)
                    .border(BorderStroke(1.dp, spaceBorder), keyShape)
                    .clickable { spaceAction() },
                contentAlignment = Alignment.Center
            ) {
                if (!spaceOverride?.galleryImagePath.isNullOrBlank()) {
                    val file = remember(spaceOverride?.galleryImagePath) { java.io.File(spaceOverride!!.galleryImagePath!!) }
                    if (file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = null,
                            contentScale = if (spaceOverride.imageFitMode == "fit") ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = spaceOverride.imageOffsetX.dp, y = spaceOverride.imageOffsetY.dp)
                                .graphicsLayer(scaleX = spaceOverride.imageScale, scaleY = spaceOverride.imageScale)
                                .alpha(spaceOverride.imageAlpha)
                        )
                    }
                }
                Text(
                    text = spaceOverride?.label?.ifBlank { "SPACE" } ?: "SPACE",
                    color = spaceTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val periodOverride = getKeyOverride(".") ?: getKeyOverride("key_period")
            KeyItem(
                text = periodOverride?.label?.ifBlank { "." } ?: ".",
                keyHeight = keyHeight,
                modifier = Modifier.weight(periodOverride?.sizeWeight ?: 0.9f),
                keyBgColor = if (periodOverride?.bgColor != null) Color(periodOverride.bgColor) else keyBgColor,
                keyTextColor = if (periodOverride?.textColor != null) Color(periodOverride.textColor) else keyTextColor,
                borderColor = resolveEffectiveKeyBorder(periodOverride, keyBorderColor, preferences?.areKeyBordersEnabled ?: true),
                keyShape = keyShape,
                fontSize = 18.sp,
                galleryImagePath = periodOverride?.galleryImagePath,
                imageAlpha = periodOverride?.imageAlpha ?: 1.0f,
                customAudioPath = periodOverride?.customAudioPath,
                audioVolume = periodOverride?.audioVolume ?: 1.0f,
                audioLoop = periodOverride?.audioLoop ?: false,
                audioOffsetMs = periodOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = { onChar(periodOverride?.output?.ifBlank { "." } ?: ".") }
            )

            val enterOverride = getKeyOverride("enter") ?: getKeyOverride("key_enter")
            val enterBg = if (enterOverride?.bgColor != null) Color(enterOverride.bgColor) else accentColor
            val enterBorder = resolveEffectiveKeyBorder(enterOverride, accentColor, preferences?.areKeyBordersEnabled ?: true)
            val enterTextColor = if (enterOverride?.textColor != null) Color(enterOverride.textColor) else Color.White
            val enterWeight = (1.3f * (enterOverride?.sizeWeight ?: 1.0f)).coerceIn(0.5f, 3.0f)
            val enterAction = {
                if (enterOverride != null && enterOverride.output.isNotBlank()) {
                    onChar(enterOverride.output)
                } else {
                    onEnter()
                }
            }

            KeyItem(
                icon = if (enterOverride != null && enterOverride.label.isNotBlank()) null else {
                    {
                        Icon(
                            imageVector = enterIcon,
                            contentDescription = "Enter",
                            tint = enterTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                text = if (enterOverride != null && enterOverride.label.isNotBlank()) enterOverride.label else null,
                keyHeight = keyHeight,
                modifier = Modifier.weight(enterWeight),
                keyBgColor = enterBg,
                borderColor = enterBorder,
                keyTextColor = enterTextColor,
                keyShape = keyShape,
                galleryImagePath = enterOverride?.galleryImagePath,
                imageAlpha = enterOverride?.imageAlpha ?: 1.0f,
                customAudioPath = enterOverride?.customAudioPath,
                audioVolume = enterOverride?.audioVolume ?: 1.0f,
                audioLoop = enterOverride?.audioLoop ?: false,
                audioOffsetMs = enterOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = enterAction
            )
        }
    }
}

@Composable
fun Symbols2KeyboardLayout(
    keyBgColor: Color,
    keyTextColor: Color,
    keyBorderColor: Color,
    accentColor: Color,
    keyShape: RoundedCornerShape,
    keyHeight: androidx.compose.ui.unit.Dp = 46.dp,
    activeFontStyleId: String = "normal",
    imeAction: Int = EditorInfo.IME_ACTION_NONE,
    isMultiLine: Boolean = false,
    preferences: KeyboardPreferences? = null,
    soundSpeechHelper: SoundAndSpeechHelper? = null,
    onChar: (String) -> Unit,
    onDelete: () -> Unit,
    onModeChange: (KeyboardMode) -> Unit,
    onSwitchKeyboard: () -> Unit = {},
    onSpace: () -> Unit,
    onEnter: () -> Unit
) {
    val enterIcon = getEnterIcon(imeAction, isMultiLine)

    val keyOverrides = remember(preferences?.customKeyOverridesJson) {
        val map = mutableMapOf<String, KeyOverrideInfo>()
        if (preferences != null) {
            try {
                val json = org.json.JSONObject(preferences.customKeyOverridesJson)
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val obj = json.getJSONObject(k)
                    val info = KeyOverrideInfo(
                        label = obj.optString("label", k),
                        output = obj.optString("output", k),
                        longPress = obj.optString("longPress", ""),
                        bgColor = if (obj.has("bgColor")) obj.getLong("bgColor") else null,
                        borderColor = if (obj.has("borderColor")) obj.getLong("borderColor") else null,
                        textColor = if (obj.has("textColor")) obj.getLong("textColor") else null,
                        sizeWeight = obj.optDouble("sizeWeight", 1.0).toFloat().coerceIn(0.4f, 3.0f),
                        shape = obj.optString("shape", "default"),
                        galleryImagePath = obj.optString("galleryImagePath", null).takeIf { !it.isNullOrBlank() },
                        imageAlpha = obj.optDouble("imageAlpha", 1.0).toFloat().coerceIn(0.1f, 1.0f),
                        imageScale = obj.optDouble("imageScale", 1.0).toFloat().coerceIn(0.5f, 3.0f),
                        imageOffsetX = obj.optDouble("imageOffsetX", 0.0).toFloat(),
                        imageOffsetY = obj.optDouble("imageOffsetY", 0.0).toFloat(),
                        imageFitMode = obj.optString("imageFitMode", "fill"),
                        targetScope = obj.optString("targetScope", "current"),
                        targetStyles = obj.optString("targetStyles", "all"),
                        borderEnabled = if (obj.has("borderEnabled")) obj.getBoolean("borderEnabled") else null
                    )
                    map[k] = info
                }
            } catch (_: Exception) {}
        }
        map
    }

    val globalBordersEnabled = preferences?.areKeyBordersEnabled ?: true

    fun getKeyOverride(key: String): KeyOverrideInfo? {
        val category = if (key.length == 1 && key[0] in '0'..'9') "digit" else "symbol"
        val keyId = if (category == "digit") "digit_$key" else "symbol_$key"
        return resolveKeyVisualOverride(keyId, category, activeFontStyleId, keyOverrides)
            ?: resolveKeyVisualOverride(key, category, activeFontStyleId, keyOverrides)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: 1 2 3 4 5 6 7 8 9 0 (Keep number row accessible on symbols layout!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            KeyboardLayoutHelper.symbols2Row1.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor.copy(alpha = 0.65f)
                val baseBorder = if (override?.borderColor != null) Color(override.borderColor) else keyBorderColor
                val finalBorder = resolveEffectiveKeyBorder(override, baseBorder, globalBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor.copy(alpha = 0.9f)
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    keyHeight = keyHeight,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 2: ~ ` | • √ π ÷ × § ∆
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            KeyboardLayoutHelper.symbols2Row2.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val baseBorder = if (override?.borderColor != null) Color(override.borderColor) else keyBorderColor
                val finalBorder = resolveEffectiveKeyBorder(override, baseBorder, globalBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    keyHeight = keyHeight,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 3: £ ¢ € ¥ ^ ° = { } \
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            KeyboardLayoutHelper.symbols2Row3.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val baseBorder = if (override?.borderColor != null) Color(override.borderColor) else keyBorderColor
                val finalBorder = resolveEffectiveKeyBorder(override, baseBorder, globalBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    keyHeight = keyHeight,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }
        }

        // Row 4: ?123 switch, % © ® ™ ✓ [ ] < >, Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyItem(
                text = "?123",
                modifier = Modifier.weight(1.3f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = accentColor,
                borderColor = if (!globalBordersEnabled) Color.Transparent else keyBorderColor,
                keyShape = keyShape,
                keyHeight = keyHeight,
                fontSize = 13.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.SYMBOLS1) }
            )

            KeyboardLayoutHelper.symbols2Row4.forEach { char ->
                val override = getKeyOverride(char)
                val display = override?.label?.ifBlank { char } ?: char
                val output = override?.output?.ifBlank { char } ?: char
                val finalBg = if (override?.bgColor != null) Color(override.bgColor) else keyBgColor
                val baseBorder = if (override?.borderColor != null) Color(override.borderColor) else keyBorderColor
                val finalBorder = resolveEffectiveKeyBorder(override, baseBorder, globalBordersEnabled)
                val finalTextColor = if (override?.textColor != null) Color(override.textColor) else keyTextColor
                val finalWeight = (override?.sizeWeight ?: 1f).coerceIn(0.5f, 2.5f)

                KeyItem(
                    text = display,
                    modifier = Modifier.weight(finalWeight),
                    keyBgColor = finalBg,
                    keyTextColor = finalTextColor,
                    borderColor = finalBorder,
                    keyShape = keyShape,
                    keyHeight = keyHeight,
                    galleryImagePath = override?.galleryImagePath,
                    imageAlpha = override?.imageAlpha ?: 1.0f,
                    customAudioPath = override?.customAudioPath,
                    audioVolume = override?.audioVolume ?: 1.0f,
                    audioLoop = override?.audioLoop ?: false,
                    audioOffsetMs = override?.audioOffsetMs ?: 0,
                    soundHelper = soundSpeechHelper,
                    onClick = { onChar(output) }
                )
            }

            val backspaceOverride = getKeyOverride("backspace") ?: getKeyOverride("key_backspace")
            val backspaceBg = if (backspaceOverride?.bgColor != null) Color(backspaceOverride.bgColor) else keyBgColor
            val backspaceBorder = resolveEffectiveKeyBorder(
                backspaceOverride,
                if (backspaceOverride?.borderColor != null) Color(backspaceOverride.borderColor) else keyBorderColor,
                globalBordersEnabled
            )
            val backspaceTextColor = if (backspaceOverride?.textColor != null) Color(backspaceOverride.textColor) else keyTextColor
            val backspaceShape = if (backspaceOverride != null) resolveCustomShape(backspaceOverride.shape, keyShape) else keyShape
            val backspaceWeight = (1.3f * (backspaceOverride?.sizeWeight ?: 1.0f)).coerceIn(0.6f, 3.0f)

            BackspaceKeyItem(
                modifier = Modifier.weight(backspaceWeight),
                keyBgColor = backspaceBg,
                borderColor = backspaceBorder,
                keyTextColor = backspaceTextColor,
                keyShape = backspaceShape,
                keyHeight = keyHeight,
                label = backspaceOverride?.label,
                is3DBubble = preferences?.is3DBubbleEnabled ?: false,
                isInvisible = preferences?.isInvisibleKeyboardEnabled ?: false,
                galleryImagePath = backspaceOverride?.galleryImagePath,
                imageAlpha = backspaceOverride?.imageAlpha ?: 1.0f,
                customAudioPath = backspaceOverride?.customAudioPath,
                audioVolume = backspaceOverride?.audioVolume ?: 1.0f,
                audioLoop = backspaceOverride?.audioLoop ?: false,
                audioOffsetMs = backspaceOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onDelete = onDelete
            )
        }

        // Row 5: ABC return, 😊, SPACE, ., Enter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyItem(
                text = "ABC",
                modifier = Modifier.weight(1.4f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = keyTextColor,
                borderColor = if (!globalBordersEnabled) Color.Transparent else keyBorderColor,
                keyShape = keyShape,
                keyHeight = keyHeight,
                fontSize = 13.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.ALPHA) }
            )

            KeyItem(
                text = "😊",
                modifier = Modifier.weight(1.1f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                keyTextColor = keyTextColor,
                borderColor = if (!globalBordersEnabled) Color.Transparent else keyBorderColor,
                keyShape = keyShape,
                keyHeight = keyHeight,
                fontSize = 17.sp,
                soundHelper = soundSpeechHelper,
                onClick = { onModeChange(KeyboardMode.EMOJI) }
            )

            // Dedicated always-visible Keyboard Switch key directly beside Spacebar
            KeyItem(
                icon = {
                    Icon(
                        imageVector = Icons.Default.Keyboard,
                        contentDescription = "Switch Keyboard",
                        tint = keyTextColor,
                        modifier = Modifier.size(19.dp)
                    )
                },
                modifier = Modifier.weight(0.9f),
                keyBgColor = keyBgColor.copy(alpha = 0.75f),
                borderColor = if (!globalBordersEnabled) Color.Transparent else keyBorderColor,
                keyShape = keyShape,
                keyHeight = keyHeight,
                soundHelper = soundSpeechHelper,
                onClick = onSwitchKeyboard
            )

            val spaceOverride = getKeyOverride("space") ?: getKeyOverride("key_space")
            val spaceBg = if (spaceOverride?.bgColor != null) Color(spaceOverride.bgColor) else keyBgColor
            val spaceBorder = resolveEffectiveKeyBorder(
                spaceOverride,
                if (spaceOverride?.borderColor != null) Color(spaceOverride.borderColor) else keyBorderColor,
                globalBordersEnabled
            )
            val spaceTextColor = if (spaceOverride?.textColor != null) Color(spaceOverride.textColor) else keyTextColor.copy(alpha = 0.45f)
            val spaceWeight = (3.4f * (spaceOverride?.sizeWeight ?: 1.0f)).coerceIn(1.5f, 6.0f)
            val spaceAction = {
                if (spaceOverride != null && spaceOverride.output.isNotBlank()) {
                    onChar(spaceOverride.output)
                } else {
                    onSpace()
                }
            }

            Box(
                modifier = Modifier
                    .weight(spaceWeight)
                    .height(keyHeight)
                    .clip(keyShape)
                    .background(spaceBg)
                    .border(BorderStroke(1.dp, spaceBorder), keyShape)
                    .clickable { spaceAction() },
                contentAlignment = Alignment.Center
            ) {
                if (!spaceOverride?.galleryImagePath.isNullOrBlank()) {
                    val file = remember(spaceOverride?.galleryImagePath) { java.io.File(spaceOverride!!.galleryImagePath!!) }
                    if (file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = null,
                            contentScale = if (spaceOverride.imageFitMode == "fit") ContentScale.Fit else ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(x = spaceOverride.imageOffsetX.dp, y = spaceOverride.imageOffsetY.dp)
                                .graphicsLayer(scaleX = spaceOverride.imageScale, scaleY = spaceOverride.imageScale)
                                .alpha(spaceOverride.imageAlpha)
                        )
                    }
                }
                Text(
                    text = spaceOverride?.label?.ifBlank { "SPACE" } ?: "SPACE",
                    color = spaceTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val periodOverride = getKeyOverride(".") ?: getKeyOverride("key_period")
            val periodBorder = resolveEffectiveKeyBorder(
                periodOverride,
                if (periodOverride?.borderColor != null) Color(periodOverride.borderColor) else keyBorderColor,
                globalBordersEnabled
            )
            KeyItem(
                text = periodOverride?.label?.ifBlank { "." } ?: ".",
                modifier = Modifier.weight(periodOverride?.sizeWeight ?: 1f),
                keyBgColor = if (periodOverride?.bgColor != null) Color(periodOverride.bgColor) else keyBgColor,
                keyTextColor = if (periodOverride?.textColor != null) Color(periodOverride.textColor) else keyTextColor,
                borderColor = periodBorder,
                keyShape = keyShape,
                keyHeight = keyHeight,
                fontSize = 18.sp,
                galleryImagePath = periodOverride?.galleryImagePath,
                imageAlpha = periodOverride?.imageAlpha ?: 1.0f,
                customAudioPath = periodOverride?.customAudioPath,
                audioVolume = periodOverride?.audioVolume ?: 1.0f,
                audioLoop = periodOverride?.audioLoop ?: false,
                audioOffsetMs = periodOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = { onChar(periodOverride?.output?.ifBlank { "." } ?: ".") }
            )

            val enterOverride = getKeyOverride("enter") ?: getKeyOverride("key_enter")
            val enterBg = if (enterOverride?.bgColor != null) Color(enterOverride.bgColor) else accentColor
            val enterBorder = resolveEffectiveKeyBorder(
                enterOverride,
                if (enterOverride?.borderColor != null) Color(enterOverride.borderColor) else accentColor,
                globalBordersEnabled
            )
            val enterTextColor = if (enterOverride?.textColor != null) Color(enterOverride.textColor) else Color.White
            val enterWeight = (1.4f * (enterOverride?.sizeWeight ?: 1.0f)).coerceIn(0.5f, 3.0f)
            val enterAction = {
                if (enterOverride != null && enterOverride.output.isNotBlank()) {
                    onChar(enterOverride.output)
                } else {
                    onEnter()
                }
            }

            KeyItem(
                icon = if (enterOverride != null && enterOverride.label.isNotBlank()) null else {
                    {
                        Icon(
                            imageVector = enterIcon,
                            contentDescription = "Enter",
                            tint = enterTextColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                text = if (enterOverride != null && enterOverride.label.isNotBlank()) enterOverride.label else null,
                modifier = Modifier.weight(enterWeight),
                keyBgColor = enterBg,
                borderColor = enterBorder,
                keyTextColor = enterTextColor,
                keyShape = keyShape,
                keyHeight = keyHeight,
                galleryImagePath = enterOverride?.galleryImagePath,
                imageAlpha = enterOverride?.imageAlpha ?: 1.0f,
                customAudioPath = enterOverride?.customAudioPath,
                audioVolume = enterOverride?.audioVolume ?: 1.0f,
                audioLoop = enterOverride?.audioLoop ?: false,
                audioOffsetMs = enterOverride?.audioOffsetMs ?: 0,
                soundHelper = soundSpeechHelper,
                onClick = enterAction
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EmojiPickerPanel(
    accentColor: Color,
    keyBgColor: Color,
    onSelectEmoji: (String) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val customRepo = remember { CustomCollectionRepository(context) }
    var recentEmojis by remember { mutableStateOf(customRepo.getRecentEmojis()) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var skinToneBaseEmoji by remember { mutableStateOf<String?>(null) }

    val categories = remember {
        listOf("All", "Recent") + EmojiRepository.categories.keys.toList()
    }

    val displayedEmojis = remember(selectedCategory, searchQuery, recentEmojis) {
        val baseList = when (selectedCategory) {
            "All" -> EmojiRepository.allEmojis
            "Recent" -> recentEmojis
            else -> EmojiRepository.categories[selectedCategory] ?: emptyList()
        }
        if (searchQuery.isBlank()) {
            baseList
        } else {
            baseList.filter { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
            // Top action bar: ABC back button, Search Field, and In-Panel Backspace
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Text("ABC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search all emojis...", fontSize = 10.sp, color = Color.Gray) },
                    modifier = Modifier.weight(1f).height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                // Dedicated In-Panel Backspace
                Surface(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF262438),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.size(38.dp, 32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "Backspace",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Category tabs row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) accentColor else keyBgColor,
                        border = BorderStroke(1.dp, if (isSelected) accentColor else Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else Color.LightGray,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Main Emoji Grid (with tap to insert & long-press for skin tone variants)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(38.dp),
                modifier = Modifier.fillMaxSize().padding(top = 2.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(displayedEmojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .combinedClickable(
                                onClick = {
                                    onSelectEmoji(emoji)
                                    customRepo.addRecentEmoji(emoji)
                                    recentEmojis = customRepo.getRecentEmojis()
                                },
                                onLongClick = {
                                    // Preserving 🕋 strictly original, skin tones for others
                                    if (emoji != "🕋" && EmojiRepository.getSkinToneVariations(emoji).size > 1) {
                                        skinToneBaseEmoji = emoji
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }
        }

        // Skin Tone Popup Modal
        if (skinToneBaseEmoji != null) {
            val variants = EmojiRepository.getSkinToneVariations(skinToneBaseEmoji ?: "")
            Popup(
                alignment = Alignment.Center,
                onDismissRequest = { skinToneBaseEmoji = null }
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E1B2E),
                    border = BorderStroke(1.dp, accentColor),
                    shadowElevation = 8.dp,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Skin Tone Variations", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            variants.forEach { varEmoji ->
                                Surface(
                                    onClick = {
                                        onSelectEmoji(varEmoji)
                                        customRepo.addRecentEmoji(varEmoji)
                                        recentEmojis = customRepo.getRecentEmojis()
                                        skinToneBaseEmoji = null
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF2C2842),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(varEmoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KaomojiPickerPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectKaomoji: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("Happy") }
    val categories = KaomojiRepository.categories.keys.toList()
    val kaomojis = KaomojiRepository.categories[selectedCategory] ?: emptyList()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(36.dp)
                    .padding(end = 6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("ABC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categories) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(110.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(kaomojis) { km ->
                Surface(
                    onClick = { onSelectKaomoji(km) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                    modifier = Modifier.height(40.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = km,
                            color = keyTextColor,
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

@Composable
fun MrXCharactersPanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectChar: (String) -> Unit,
    onBack: () -> Unit
) {
    val categoriesMap = MrXCharacterRepository.getAllCategories()
    val categoryNames = categoriesMap.keys.toList()
    var selectedCategory by remember { mutableStateOf(categoryNames.first()) }
    val characters = categoriesMap[selectedCategory] ?: emptyList()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(36.dp)
                    .padding(end = 6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("ABC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categoryNames) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(54.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(characters) { char ->
                Surface(
                    onClick = { onSelectChar(char) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.height(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            color = keyTextColor,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExclusiveUnicodePanel(
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectChar: (String) -> Unit,
    onBack: () -> Unit
) {
    val categoriesMap = ExclusiveUnicodeRepository.getAllCategories()
    val categoryNames = categoriesMap.keys.toList()
    var selectedCategory by remember { mutableStateOf(categoryNames.first()) }
    val characters = categoriesMap[selectedCategory] ?: emptyList()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier
                    .height(36.dp)
                    .padding(end = 6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text("ABC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categoryNames) { cat ->
                    val isSelected = cat == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(54.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(characters) { char ->
                Surface(
                    onClick = { onSelectChar(char) },
                    shape = RoundedCornerShape(8.dp),
                    color = keyBgColor.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.height(44.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            color = keyTextColor,
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveFontStyleBar(
    preferences: KeyboardPreferences,
    activeFontStyleId: String,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectStyle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!preferences.isFontStyleBarEnabled) return

    val context = LocalContext.current
    val visibleStyles = remember(preferences.hiddenFontStylesJson) {
        FontRepository.getVisibleStyles(context)
    }

    if (visibleStyles.isEmpty()) return

    val barHeight = preferences.fontBarHeightDp.dp
    val barAlpha = preferences.fontBarTransparency.coerceIn(0.1f, 1.0f)
    val showHighlight = preferences.isFontBarHighlightEnabled

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        color = Color.Transparent
    ) {
        LazyRow(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(visibleStyles, key = { it.id }) { style ->
                val isSelected = style.id == activeFontStyleId
                val itemBg = if (isSelected && showHighlight) {
                    accentColor.copy(alpha = (0.35f * barAlpha).coerceIn(0.2f, 1f))
                } else {
                    keyBgColor.copy(alpha = (0.75f * barAlpha).coerceIn(0.15f, 1f))
                }
                val itemBorder = if (isSelected && showHighlight) {
                    BorderStroke(1.5.dp, accentColor)
                } else {
                    BorderStroke(1.dp, keyTextColor.copy(alpha = 0.18f))
                }

                Surface(
                    onClick = { onSelectStyle(style.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = itemBg,
                    border = itemBorder,
                    modifier = Modifier.height(barHeight - 4.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val displaySample = remember(style.id) {
                            if (style.id == "normal") "Standard"
                            else {
                                val preview = style.previewText.trim()
                                if (preview.isNotBlank()) {
                                    val sb = java.lang.StringBuilder()
                                    var count = 0
                                    var i = 0
                                    while (i < preview.length && count < 6) {
                                        val cp = preview.codePointAt(i)
                                        sb.appendCodePoint(cp)
                                        i += java.lang.Character.charCount(cp)
                                        count++
                                    }
                                    sb.toString()
                                } else style.name
                            }
                        }
                        Text(
                            text = displaySample,
                            color = if (isSelected && showHighlight) accentColor else keyTextColor,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FontPickerPanel(
    activeStyle: String,
    accentColor: Color,
    keyBgColor: Color,
    keyTextColor: Color,
    onSelectStyle: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val visibleStyles = remember(context) {
        FontRepository.getVisibleStyles(context)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier
                        .height(36.dp)
                        .padding(end = 6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Done", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Text(
                    text = "Select Typing Style",
                    color = keyTextColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            Text(
                text = "${visibleStyles.size} Visible",
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 6.dp)
            )
        }

        if (visibleStyles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = keyTextColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "All font styles are currently hidden",
                        color = keyTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Standard typing remains active. Unhide styles anytime in Settings → Manage Font Visibility.",
                        color = keyTextColor.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(visibleStyles, key = { it.id }) { style ->
                    val isSelected = style.id == activeStyle
                    Surface(
                        onClick = { onSelectStyle(style.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) accentColor.copy(alpha = 0.25f) else keyBgColor.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) accentColor else Color.White.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = style.name,
                                color = if (isSelected) accentColor else keyTextColor.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1
                            )
                            Text(
                                text = if (style.previewText.isNotBlank()) style.previewText else style.name,
                                color = keyTextColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyItem(
    text: String? = null,
    icon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    keyBgColor: Color,
    keyTextColor: Color = Color.White,
    borderColor: Color = Color.Transparent,
    keyShape: RoundedCornerShape,
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
    keyHeight: androidx.compose.ui.unit.Dp = 46.dp,
    alternatives: List<String> = emptyList(),
    is3DBubble: Boolean = false,
    isInvisible: Boolean = false,
    galleryImagePath: String? = null,
    imageAlpha: Float = 1.0f,
    imageScale: Float = 1.0f,
    imageOffsetX: Float = 0.0f,
    imageOffsetY: Float = 0.0f,
    imageFitMode: String = "fill",
    customAudioPath: String? = null,
    audioVolume: Float = 1.0f,
    audioLoop: Boolean = false,
    audioOffsetMs: Int = 0,
    soundHelper: SoundAndSpeechHelper? = null,
    onSelectAlternative: ((String) -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var lastClickTime by remember { mutableLongStateOf(0L) }
    val debouncedOnClick = remember(onClick) {
        {
            val now = android.os.SystemClock.uptimeMillis()
            if (now - lastClickTime >= 65L) {
                lastClickTime = now
                onClick()
            }
        }
    }

    val borderWidth = if (is3DBubble) 2.dp else 1.dp
    val effectiveBorderColor = if (borderColor == Color.Transparent) Color.Transparent else if (is3DBubble) keyTextColor.copy(alpha = 0.35f) else borderColor

    Box(
        modifier = modifier
            .height(if (is3DBubble) (keyHeight + 2.dp) else keyHeight)
            .clip(keyShape)
            .background(keyBgColor)
            .border(BorderStroke(borderWidth, effectiveBorderColor), keyShape)
            .combinedClickable(
                onClick = debouncedOnClick,
                onLongClick = {
                    if (alternatives.isNotEmpty()) {
                        showMenu = true
                    } else {
                        onLongClick?.invoke()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!galleryImagePath.isNullOrBlank()) {
            val file = remember(galleryImagePath) { java.io.File(galleryImagePath) }
            if (file.exists()) {
                AsyncImage(
                    model = file,
                    contentDescription = null,
                    contentScale = if (imageFitMode == "fit") ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = imageOffsetX.dp, y = imageOffsetY.dp)
                        .graphicsLayer(scaleX = imageScale, scaleY = imageScale)
                        .alpha(imageAlpha)
                )
            }
        }

        if (icon != null) {
            icon()
        } else if (text != null) {
            if (isInvisible) {
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(keyTextColor.copy(alpha = 0.2f))
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = text,
                        color = keyTextColor,
                        fontSize = fontSize,
                        fontWeight = if (is3DBubble) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    if (alternatives.isNotEmpty()) {
                        Text(
                            text = alternatives.first(),
                            color = keyTextColor.copy(alpha = 0.45f),
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (showMenu && alternatives.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                onDismissRequest = { showMenu = false }
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1B192E),
                    border = BorderStroke(1.dp, Color(0xFFA855F7)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        alternatives.forEach { alt ->
                            Surface(
                                onClick = {
                                    showMenu = false
                                    onSelectAlternative?.invoke(alt) ?: onClick()
                                },
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF2A2742),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(alt, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun getEnterIcon(imeAction: Int, isMultiLine: Boolean): ImageVector {
    return when {
        isMultiLine -> Icons.Default.KeyboardReturn
        imeAction == EditorInfo.IME_ACTION_SEARCH -> Icons.Default.Search
        imeAction == EditorInfo.IME_ACTION_SEND -> Icons.AutoMirrored.Filled.Send
        imeAction == EditorInfo.IME_ACTION_GO -> Icons.AutoMirrored.Filled.ArrowForward
        imeAction == EditorInfo.IME_ACTION_DONE -> Icons.Default.Check
        imeAction == EditorInfo.IME_ACTION_NEXT -> Icons.Default.SkipNext
        else -> Icons.AutoMirrored.Filled.Send
    }
}

@Composable
fun BackspaceKeyItem(
    modifier: Modifier = Modifier,
    keyBgColor: Color,
    borderColor: Color,
    keyTextColor: Color,
    keyShape: androidx.compose.ui.graphics.Shape,
    label: String? = null,
    is3DBubble: Boolean = false,
    isInvisible: Boolean = false,
    keyHeight: androidx.compose.ui.unit.Dp = 46.dp,
    galleryImagePath: String? = null,
    imageAlpha: Float = 1.0f,
    imageScale: Float = 1.0f,
    imageOffsetX: Float = 0.0f,
    imageOffsetY: Float = 0.0f,
    imageFitMode: String = "fill",
    customAudioPath: String? = null,
    audioVolume: Float = 1.0f,
    audioLoop: Boolean = false,
    audioOffsetMs: Int = 0,
    soundHelper: SoundAndSpeechHelper? = null,
    onDelete: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            onDelete()
            delay(350)
            while (isPressed) {
                onDelete()
                delay(55)
            }
        }
    }

    val borderWidth = if (is3DBubble) 2.dp else 1.dp
    val effectiveBorderColor = if (borderColor == Color.Transparent) Color.Transparent else if (is3DBubble) keyTextColor.copy(alpha = 0.35f) else borderColor

    Box(
        modifier = modifier
            .height(if (is3DBubble) (keyHeight + 2.dp) else keyHeight)
            .clip(keyShape)
            .background(if (isInvisible) Color.Transparent else if (isPressed) keyBgColor.copy(alpha = 0.95f) else keyBgColor.copy(alpha = 0.7f))
            .border(BorderStroke(borderWidth, if (isInvisible) Color.Transparent else effectiveBorderColor), keyShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (!galleryImagePath.isNullOrBlank() && !isInvisible) {
            val file = remember(galleryImagePath) { java.io.File(galleryImagePath) }
            if (file.exists()) {
                AsyncImage(
                    model = file,
                    contentDescription = null,
                    contentScale = if (imageFitMode == "fit") ContentScale.Fit else ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(x = imageOffsetX.dp, y = imageOffsetY.dp)
                        .graphicsLayer(scaleX = imageScale, scaleY = imageScale)
                        .alpha(imageAlpha)
                )
            }
        }
        if (!isInvisible) {
            if (!label.isNullOrBlank()) {
                Text(
                    text = label,
                    color = keyTextColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Backspace",
                    tint = keyTextColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
