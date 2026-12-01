package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import com.example.ui.screens.*
import com.example.ui.theme.BlackDeep
import com.example.ui.theme.XKeyboardTheme

import android.view.ActionMode
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus

class MainActivity : ComponentActivity() {

    private lateinit var preferences: KeyboardPreferences
    private lateinit var themeRepository: ThemeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = KeyboardPreferences(this)
        themeRepository = ThemeRepository(this)

        setContent {
            XKeyboardTheme {
                val currentToolbar = LocalTextToolbar.current
                val safeTextToolbar = remember(currentToolbar) {
                    object : TextToolbar {
                        override val status: TextToolbarStatus
                            get() = currentToolbar.status

                        override fun showMenu(
                            rect: Rect,
                            onCopyRequested: (() -> Unit)?,
                            onPasteRequested: (() -> Unit)?,
                            onCutRequested: (() -> Unit)?,
                            onSelectAllRequested: (() -> Unit)?
                        ) {
                            try {
                                currentToolbar.showMenu(rect, onCopyRequested, onPasteRequested, onCutRequested, onSelectAllRequested)
                            } catch (_: Throwable) {}
                        }

                        override fun hide() {
                            try {
                                if (currentToolbar.status == TextToolbarStatus.Shown) {
                                    currentToolbar.hide()
                                }
                            } catch (_: Throwable) {}
                        }
                    }
                }

                CompositionLocalProvider(LocalTextToolbar provides safeTextToolbar) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = BlackDeep
                    ) {
                        AppNavigation(
                            preferences = preferences,
                            themeRepository = themeRepository
                        )
                    }
                }
            }
        }
    }

    override fun onActionModeFinished(mode: ActionMode?) {
        try {
            super.onActionModeFinished(mode)
        } catch (_: Throwable) {}
    }

    override fun onWindowStartingActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? {
        return try {
            super.onWindowStartingActionMode(callback, type)
        } catch (_: Throwable) {
            null
        }
    }
}

@Composable
fun AppNavigation(
    preferences: KeyboardPreferences,
    themeRepository: ThemeRepository
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var isOnboardingDone by remember { mutableStateOf(preferences.isOnboardingCompleted) }
    var isWizardDone by remember { mutableStateOf(preferences.isWizardCompleted) }
    var currentScreen by remember { mutableStateOf("home") }

    LaunchedEffect(currentScreen) {
        focusManager.clearFocus(force = true)
    }

    // Navigation BackHandler
    if (currentScreen != "home") {
        BackHandler {
            focusManager.clearFocus(force = true)
            currentScreen = "home"
        }
    }

    when {
        !isOnboardingDone -> {
            OnboardingScreen(
                onComplete = {
                    preferences.isOnboardingCompleted = true
                    isOnboardingDone = true
                }
            )
        }
        !isWizardDone -> {
            ActivationWizardScreen(
                preferences = preferences,
                themeRepository = themeRepository,
                onFinished = {
                    preferences.isWizardCompleted = true
                    isWizardDone = true
                }
            )
        }
        else -> {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    "home" -> {
                        HomeScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onNavigate = { route -> currentScreen = route }
                        )
                    }
                    "glass_studio" -> {
                        ThemesGalleryScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "themes" -> {
                        ThemesGalleryScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            initialTab = 0,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "animated_wallpapers" -> {
                        ThemesGalleryScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            initialTab = 1,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "custom_themes" -> {
                        CustomThemeEditorScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "fonts" -> {
                        StylishFontsScreen(
                            preferences = preferences,
                            onOpenVisibilityManager = { currentScreen = "manage_font_visibility" },
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "manage_font_visibility", "manage_fonts" -> {
                        ManageFontVisibilityScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "world_fonts" -> {
                        WorldFontLibraryScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "mr_x" -> {
                        MrXCharactersScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "emojis" -> {
                        EmojiKaomojiScreen(
                            initialTabIsEmoji = true,
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "kaomoji" -> {
                        EmojiKaomojiScreen(
                            initialTabIsEmoji = false,
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "languages" -> {
                        LanguagesScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "clipboard" -> {
                        ClipboardScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "exclusive_unicode" -> {
                        ExclusiveUnicodeScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "custom_collection" -> {
                        MyCustomCollectionScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "saved_designs" -> {
                        SavedDesignsScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "settings" -> {
                        SettingsScreen(
                            preferences = preferences,
                            onNavigateToVisibilityManager = { currentScreen = "manage_font_visibility" },
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "key_styles" -> {
                        KeyShapeStylesScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "custom_keys" -> {
                        CustomKeyEditorScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "toolbar_editor" -> {
                        ToolbarEditorScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "swipe_settings" -> {
                        SwipeGesturesScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "cyber_control_center" -> {
                        CyberControlCenterScreen(
                            preferences = preferences,
                            onNavigate = { route -> currentScreen = route },
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "unicode_explorer" -> {
                        UnicodeExplorerScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "about" -> {
                        AboutScreen(
                            onBack = { currentScreen = "home" }
                        )
                    }
                    "support" -> {
                        SupportScreen(
                            preferences = preferences,
                            onBack = { currentScreen = "home" }
                        )
                    }
                    else -> {
                        HomeScreen(
                            preferences = preferences,
                            themeRepository = themeRepository,
                            onNavigate = { route -> currentScreen = route }
                        )
                    }
                }
            }
        }
    }
}
