package com.example.keyboard

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import com.example.data.repository.KeyboardPreferences
import java.util.Locale

class SoundAndSpeechHelper(private val context: Context) : TextToSpeech.OnInitListener {

    private val preferences = KeyboardPreferences(context)
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {}
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
            tts?.language = when (preferences.activeLanguage) {
                "ur" -> Locale("ur", "PK")
                else -> Locale.US
            }
            tts?.setSpeechRate(preferences.speakVoiceSpeed)
        }
    }

    fun playKeyFeedback() {
        if (preferences.isVibrationEnabled) {
            val strength = preferences.vibrationStrength.toLong().coerceIn(10L, 80L)
            vibrator?.let {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    it.vibrate(VibrationEffect.createOneShot(strength, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    it.vibrate(strength)
                }
            }
        }

        if (preferences.isSoundEnabled) {
            val volume = preferences.keySoundVolume.coerceIn(0.1f, 1.0f)
            audioManager?.let { am ->
                val effect = when (preferences.keySoundType) {
                    "click" -> AudioManager.FX_KEY_CLICK
                    "soft_tap" -> AudioManager.FX_KEYPRESS_STANDARD
                    "mechanical" -> AudioManager.FX_KEY_CLICK
                    "bubble" -> AudioManager.FX_KEYPRESS_SPACEBAR
                    "cyber" -> AudioManager.FX_KEYPRESS_RETURN
                    "wood" -> AudioManager.FX_KEYPRESS_DELETE
                    "glass" -> AudioManager.FX_KEY_CLICK
                    "typewriter" -> AudioManager.FX_KEYPRESS_RETURN
                    "minimal" -> AudioManager.FX_KEYPRESS_STANDARD
                    else -> AudioManager.FX_KEYPRESS_STANDARD
                }
                am.playSoundEffect(effect, volume)
            }
        }
    }

    fun speakCharacter(char: String) {
        if (!preferences.isSpeakCharactersEnabled || !isTtsReady || char.isBlank()) return

        val textToSpeak = when (char) {
            " " -> "Space"
            "\n" -> "Enter"
            "ا" -> "Alif"
            "ب" -> "Bay"
            "پ" -> "Pay"
            "ت" -> "Tay"
            "ٹ" -> "Ttav"
            "ث" -> "Say"
            "ج" -> "Jeem"
            "چ" -> "Chay"
            "ح" -> "Hay"
            "خ" -> "Khay"
            "د" -> "Daal"
            "ڈ" -> "Ddaal"
            "ذ" -> "Zaal"
            "ر" -> "Ray"
            "ڑ" -> "Rray"
            "ز" -> "Zay"
            "ژ" -> "Zhay"
            "س" -> "Seen"
            "ش" -> "Sheen"
            "ص" -> "Swaad"
            "ض" -> "Zwaad"
            "ط" -> "Toy"
            "ظ" -> "Zoy"
            "ع" -> "Ain"
            "غ" -> "Ghain"
            "ف" -> "Fay"
            "ق" -> "Qaaf"
            "ک" -> "Kaaf"
            "گ" -> "Gaaf"
            "ل" -> "Laam"
            "م" -> "Meem"
            "ن" -> "Noon"
            "و" -> "Wao"
            "ہ", "ھ" -> "Choti Hay"
            "ء" -> "Hamza"
            "ی", "ے" -> "Yay"
            "1" -> "One"
            "2" -> "Two"
            "3" -> "Three"
            "4" -> "Four"
            "5" -> "Five"
            "6" -> "Six"
            "7" -> "Seven"
            "8" -> "Eight"
            "9" -> "Nine"
            "0" -> "Zero"
            else -> char
        }

        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "char_${System.currentTimeMillis()}")
    }

    private var customKeyMediaPlayer: android.media.MediaPlayer? = null

    fun startCustomKeyAudio(
        audioPath: String,
        volume: Float = 1.0f,
        loop: Boolean = false,
        offsetMs: Int = 0
    ) {
        try {
            stopCustomKeyAudio()
            if (audioPath.isBlank()) return
            val file = java.io.File(audioPath)
            if (!file.exists()) return

            val mp = android.media.MediaPlayer()
            mp.setDataSource(audioPath)
            mp.isLooping = loop
            val vol = volume.coerceIn(0f, 1.0f)
            mp.setVolume(vol, vol)
            mp.prepare()
            if (offsetMs > 0 && offsetMs < mp.duration) {
                mp.seekTo(offsetMs)
            }
            mp.start()
            customKeyMediaPlayer = mp
        } catch (_: Exception) {}
    }

    fun stopCustomKeyAudio() {
        try {
            customKeyMediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.reset()
                mp.release()
            }
        } catch (_: Exception) {} finally {
            customKeyMediaPlayer = null
        }
    }

    fun shutdown() {
        stopCustomKeyAudio()
        tts?.stop()
        tts?.shutdown()
    }
}
