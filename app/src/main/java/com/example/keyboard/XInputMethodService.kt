package com.example.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.text.InputType
import android.view.ActionMode
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.model.KeyboardTheme
import com.example.data.repository.KeyboardPreferences
import com.example.data.repository.ThemeRepository
import org.json.JSONObject

private val noOpTextToolbar = object : TextToolbar {
    override val status: TextToolbarStatus
        get() = TextToolbarStatus.Hidden
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {}
    override fun hide() {}
}

private class SafeWindowCallback(private val wrapped: Window.Callback) : Window.Callback by wrapped {
    override fun onWindowStartingActionMode(callback: ActionMode.Callback?): ActionMode? = null
    override fun onWindowStartingActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? = null
}

class XInputMethodService : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    private lateinit var preferences: KeyboardPreferences
    private lateinit var themeRepository: ThemeRepository
    private var soundAndSpeechHelper: SoundAndSpeechHelper? = null

    // VIP FIX (performance): keystroke/word counters live in memory and are
    // flushed to SharedPreferences once per input session, not on every keystroke.
    private var pendingKeystrokes: Long = 0L
    private var pendingWords: Long = 0L

    private fun flushCounters() {
        if (pendingKeystrokes == 0L && pendingWords == 0L) return
        try {
            preferences.keystrokeCount += pendingKeystrokes
            preferences.wordsTypedCount += pendingWords
        } catch (_: Exception) {}
        pendingKeystrokes = 0L
        pendingWords = 0L
    }

    private val currentEditorInfoState = mutableStateOf<EditorInfo?>(null)
    private val activeThemeState = mutableStateOf<KeyboardTheme?>(null)

    private val prefChangeListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        updateActiveThemeForPackage(currentEditorInfoState.value?.packageName)
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private fun initWindowOwners() {
        val decor = window?.window?.decorView ?: return
        decor.setViewTreeLifecycleOwner(this)
        decor.setViewTreeViewModelStoreOwner(this)
        decor.setViewTreeSavedStateRegistryOwner(this)
    }

    override fun onConfigureWindow(win: Window, isFullscreen: Boolean, isCandidatesOnly: Boolean) {
        super.onConfigureWindow(win, isFullscreen, isCandidatesOnly)
        win.decorView.setViewTreeLifecycleOwner(this)
        win.decorView.setViewTreeViewModelStoreOwner(this)
        win.decorView.setViewTreeSavedStateRegistryOwner(this)

        // TRUE TRANSPARENT KEYBOARD MODE WINDOW SETUP
        win.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        win.decorView.setBackgroundColor(Color.TRANSPARENT)

        // Prevent unexpected FloatingActionMode in IME dialog window
        val originalCallback = win.callback
        if (originalCallback != null && originalCallback !is SafeWindowCallback) {
            win.callback = SafeWindowCallback(originalCallback)
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(Bundle())
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        preferences = KeyboardPreferences(this)
        themeRepository = ThemeRepository(this)
        soundAndSpeechHelper = SoundAndSpeechHelper(this)

        preferences.registerListener(prefChangeListener)
        updateActiveThemeForPackage(null)
        initWindowOwners()
    }

    override fun onDestroy() {
        flushCounters()
        super.onDestroy()
        preferences.unregisterListener(prefChangeListener)
        soundAndSpeechHelper?.shutdown()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        // Never cover the entire screen in landscape or large fields
        return false
    }

    override fun onEvaluateInputViewShown(): Boolean {
        super.onEvaluateInputViewShown()
        return true
    }

    override fun onCreateInputView(): View {
        initWindowOwners()

        if (lifecycleRegistry.currentState == Lifecycle.State.INITIALIZED ||
            lifecycleRegistry.currentState == Lifecycle.State.CREATED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@XInputMethodService)
            setViewTreeViewModelStoreOwner(this@XInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@XInputMethodService)

            setContent {
                CompositionLocalProvider(LocalTextToolbar provides noOpTextToolbar) {
                    val activeTheme = activeThemeState.value ?: themeRepository.getThemeById(preferences.activeThemeId)

                    KeyboardView(
                        theme = activeTheme,
                        preferences = preferences,
                        editorInfo = currentEditorInfoState.value,
                        onTextInput = { text ->
                            currentInputConnection?.commitText(text, 1)

                            // Key sound & haptic feedback (Speech pronunciation disabled per spec)
                            soundAndSpeechHelper?.playKeyFeedback()

                            val info = currentEditorInfoState.value
                            val inputType = info?.inputType ?: 0
                            val cls = inputType and InputType.TYPE_MASK_CLASS
                            val variation = inputType and InputType.TYPE_MASK_VARIATION
                            val isSensitive = (cls == InputType.TYPE_CLASS_TEXT && (
                                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                            )) || (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)

                            if (!preferences.isIncognitoMode && !isSensitive) {
                                pendingKeystrokes += text.length
                                if (text == " " || text == "\n") {
                                    pendingWords += 1
                                }
                            }
                        },
                        onDelete = {
                            soundAndSpeechHelper?.playKeyFeedback()
                            currentInputConnection?.let { ic ->
                                val selected = ic.getSelectedText(0)
                                if (!selected.isNullOrEmpty()) {
                                    ic.commitText("", 1)
                                    return@let
                                }

                                val before = ic.getTextBeforeCursor(64, 0)
                                if (!before.isNullOrEmpty()) {
                                    val str = before.toString()
                                    val len = str.length

                                    val charsToDelete = if (len >= 2 && Character.isSurrogatePair(str[len - 2], str[len - 1])) {
                                        val it = java.text.BreakIterator.getCharacterInstance()
                                        it.setText(str)
                                        val last = it.last()
                                        val prev = it.previous()
                                        if (prev != java.text.BreakIterator.DONE && (last - prev) >= 2) {
                                            last - prev
                                        } else {
                                            2
                                        }
                                    } else if (len >= 1) {
                                        val lastCodePoint = str.codePointBefore(len)
                                        val charCount = Character.charCount(lastCodePoint)
                                        val type = Character.getType(lastCodePoint)
                                        if (type == Character.NON_SPACING_MARK.toInt() ||
                                            type == Character.COMBINING_SPACING_MARK.toInt() ||
                                            type == Character.ENCLOSING_MARK.toInt()
                                        ) {
                                            charCount
                                        } else {
                                            val it = java.text.BreakIterator.getCharacterInstance()
                                            it.setText(str)
                                            val last = it.last()
                                            val prev = it.previous()
                                            if (prev != java.text.BreakIterator.DONE && (last - prev) > 0) {
                                                last - prev
                                            } else {
                                                charCount
                                            }
                                        }
                                    } else {
                                        1
                                    }

                                    // CRITICAL: Never delete only 1 code unit if the last char is a surrogate!
                                    val safeCount = if (len >= 2 && Character.isLowSurrogate(str[len - 1]) && charsToDelete < 2) {
                                        2
                                    } else {
                                        charsToDelete
                                    }

                                    val deleted = ic.deleteSurroundingText(safeCount, 0)
                                    if (!deleted) {
                                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                                        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
                                    }
                                } else {
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
                                }
                            }
                        },
                        onEnter = {
                            soundAndSpeechHelper?.playKeyFeedback()
                            currentInputConnection?.let { ic ->
                                val info = currentInputEditorInfo
                                val action = when {
                                    info == null -> 0
                                    info.actionId != 0 -> info.actionId
                                    (info.imeOptions and EditorInfo.IME_MASK_ACTION) != EditorInfo.IME_ACTION_NONE ->
                                        info.imeOptions and EditorInfo.IME_MASK_ACTION
                                    else -> 0
                                }
                                val isMultiLine = info != null && (info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0

                                if (action != 0 && !isMultiLine) {
                                    ic.performEditorAction(action)
                                } else {
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                                }
                            }
                        },
                        onSpace = {
                            soundAndSpeechHelper?.playKeyFeedback()
                            currentInputConnection?.commitText(" ", 1)
                        },
                        onCursorMove = { direction ->
                            currentInputConnection?.let { ic ->
                                val extracted = ic.getExtractedText(android.view.inputmethod.ExtractedTextRequest(), 0)
                                if (extracted != null) {
                                    val cur = extracted.selectionStart
                                    val newPos = (cur + direction).coerceIn(0, extracted.text.length)
                                    ic.setSelection(newPos, newPos)
                                }
                            }
                        },
                        onUndo = {
                            currentInputConnection?.let { ic ->
                                ic.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON))
                                ic.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON))
                            }
                        },
                        onRedo = {
                            currentInputConnection?.let { ic ->
                                ic.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON))
                                ic.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_Z, 0, KeyEvent.META_CTRL_ON or KeyEvent.META_SHIFT_ON))
                            }
                        },
                        onSelectAll = {
                            currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
                        },
                        onCut = {
                            currentInputConnection?.performContextMenuAction(android.R.id.cut)
                        },
                        onCopy = {
                            currentInputConnection?.performContextMenuAction(android.R.id.copy)
                        },
                        onPaste = {
                            currentInputConnection?.performContextMenuAction(android.R.id.paste)
                        }
                    )
                }
            }
        }

        return composeView
    }

    // VIP FIX: Android's input-method subtype picker (Urdu/Arabic/English) now
    // actually switches the keyboard layout language.
    override fun onCurrentInputMethodSubtypeChanged(newSubtype: android.view.inputmethod.InputMethodSubtype) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        val locale = try { newSubtype.locale } catch (_: Exception) { "" }
        val lang = when {
            locale.startsWith("ur", ignoreCase = true) -> "ur"
            locale.startsWith("ar", ignoreCase = true) -> "ar"
            locale.startsWith("en", ignoreCase = true) -> "en"
            else -> null
        }
        if (lang != null && ::preferences.isInitialized && preferences.activeLanguage != lang) {
            preferences.activeLanguage = lang
            try { setInputView(onCreateInputView()) } catch (_: Exception) {}
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        initWindowOwners()
        if (lifecycleRegistry.currentState == Lifecycle.State.CREATED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        currentEditorInfoState.value = info
        updateActiveThemeForPackage(info?.packageName)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        flushCounters()
        super.onFinishInputView(finishingInput)
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
    }

    /**
     * Automatic per-application theme selection (PART 36) & Time-Based Theme Automation
     */
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        updateActiveThemeForPackage(null)
    }

    private fun updateActiveThemeForPackage(packageName: String?) {
        try {
            val appThemesRaw = preferences.appThemesJson
            val json = JSONObject(appThemesRaw)
            if (packageName != null && json.has(packageName)) {
                val assignedThemeId = json.getString(packageName)
                activeThemeState.value = themeRepository.getThemeById(assignedThemeId)
                return
            }
        } catch (_: Exception) {}


        // Fallback to active theme
        activeThemeState.value = themeRepository.getThemeById(preferences.activeThemeId)
    }
}
