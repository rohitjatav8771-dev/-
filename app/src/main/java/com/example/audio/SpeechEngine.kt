package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class SpeechStatus(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val hindiAvailable: Boolean = false,
    val englishAvailable: Boolean = false
)

class SpeechEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var pendingSpeech: Pair<String, Locale>? = null
    private var currentSpeechRate: Float = 0.65f
    private var babyVoiceEnabled: Boolean = true
    private var toneGenerator: ToneGenerator? = null
    @Volatile
    private var cachedHindiVoice: Voice? = null
    @Volatile
    private var cachedEnglishVoice: Voice? = null

    private val hindiLocale = Locale.forLanguageTag("hi-IN")
    private val englishLocale = Locale.forLanguageTag("en-IN")

    private val _status = MutableStateFlow(SpeechStatus())
    val status: StateFlow<SpeechStatus> = _status.asStateFlow()

    companion object {
        // Sweet, gentle baby/child-like pitch without distortion
        private const val BABY_VOICE_PITCH = 1.38f
        private const val NORMAL_VOICE_PITCH = 1.05f
    }

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Throwable) {
            tts = null
            _status.value = SpeechStatus(isReady = false)
        }
    }

    override fun onInit(statusCode: Int) {
        val engine = tts ?: return
        if (statusCode != TextToSpeech.SUCCESS) {
            _status.value = SpeechStatus(isReady = false)
            return
        }

        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(attrs)
        } catch (_: Throwable) {
        }

        try {
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _status.value = _status.value.copy(isSpeaking = true)
                }

                override fun onDone(utteranceId: String?) {
                    _status.value = _status.value.copy(isSpeaking = false)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _status.value = _status.value.copy(isSpeaking = false)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _status.value = _status.value.copy(isSpeaking = false)
                }
            })
        } catch (_: Throwable) {
        }

        val hindiOk = isLocaleSupported(engine, hindiLocale)
        val englishOk = isLocaleSupported(engine, englishLocale) ||
            isLocaleSupported(engine, Locale.US) ||
            isLocaleSupported(engine, Locale.UK)

        // Resolve preferred sweet offline voices off the main thread
        Thread {
            cachedHindiVoice = pickSweetOfflineVoice(engine, hindiLocale)
            cachedEnglishVoice = pickSweetOfflineVoice(engine, englishLocale)
                ?: pickSweetOfflineVoice(engine, Locale.US)
        }.start()

        _status.value = SpeechStatus(
            isReady = true,
            isSpeaking = false,
            hindiAvailable = hindiOk,
            englishAvailable = englishOk
        )

        pendingSpeech?.let { (text, locale) ->
            pendingSpeech = null
            speakInternal(text, locale)
        }
    }

    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate.coerceIn(0.42f, 1.2f)
        try {
            tts?.setSpeechRate(currentSpeechRate)
        } catch (_: Throwable) {
        }
    }

    fun setBabyVoiceEnabled(enabled: Boolean) {
        babyVoiceEnabled = enabled
        try {
            tts?.setPitch(if (enabled) BABY_VOICE_PITCH else NORMAL_VOICE_PITCH)
        } catch (_: Throwable) {
        }
    }

    fun speakHindi(text: String) {
        speak(text, hindiLocale)
    }

    fun speakEnglish(text: String) {
        val engine = tts
        val chosenLocale = if (engine != null && isLocaleSupported(engine, englishLocale)) {
            englishLocale
        } else {
            Locale.US
        }
        speak(text, chosenLocale)
    }

    private fun speak(text: String, locale: Locale) {
        if (!_status.value.isReady) {
            pendingSpeech = text to locale
            return
        }
        speakInternal(text, locale)
    }

    private fun speakInternal(text: String, locale: Locale) {
        val engine = tts ?: return
        try {
            engine.stop()
            val langResult = engine.setLanguage(locale)
            val resolvedLocale = if (
                langResult == TextToSpeech.LANG_MISSING_DATA ||
                langResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                if (locale.language == "hi") {
                    Locale.forLanguageTag("hi")
                } else {
                    Locale.US
                }
            } else {
                locale
            }
            engine.setLanguage(resolvedLocale)

            if (babyVoiceEnabled) {
                val chosenVoice = if (resolvedLocale.language == "hi") {
                    cachedHindiVoice
                } else {
                    cachedEnglishVoice
                }
                if (chosenVoice != null) {
                    try {
                        engine.voice = chosenVoice
                    } catch (_: Throwable) {
                    }
                }
            }

            engine.setSpeechRate(currentSpeechRate)
            engine.setPitch(if (babyVoiceEnabled) BABY_VOICE_PITCH else NORMAL_VOICE_PITCH)

            val params = Bundle()
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, UUID.randomUUID().toString())
        } catch (_: Throwable) {
            _status.value = _status.value.copy(isSpeaking = false)
        }
    }

    private fun pickSweetOfflineVoice(engine: TextToSpeech, locale: Locale): Voice? {
        return try {
            val allVoices = engine.voices ?: return null
            val matchingLang = allVoices.filter { voice ->
                voice.locale.language.equals(locale.language, ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            }
            if (matchingLang.isEmpty()) return null

            val exactCountry = matchingLang.filter { voice ->
                voice.locale.country.equals(locale.country, ignoreCase = true)
            }.ifEmpty { matchingLang }

            exactCountry.maxByOrNull { voice ->
                val name = voice.name.lowercase(Locale.ROOT)
                var score = voice.quality
                if (name.contains("female") || name.contains("hia") || name.contains("hic") ||
                    name.contains("ena") || name.contains("ene") || name.contains("sfg") ||
                    name.contains("tpf") || name.contains("iom") || name.contains("wavenet-a") ||
                    name.contains("wavenet-c") || name.contains("local")
                ) {
                    score += 150
                }
                if (name.contains("male") && !name.contains("female")) {
                    score -= 100
                }
                score
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun playTapChime() {
        try {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 26)
            }
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
        } catch (_: Throwable) {
            // Silently ignore if audio channel is busy
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
            _status.value = _status.value.copy(isSpeaking = false)
        } catch (_: Throwable) {
        }
    }

    fun refreshAvailability() {
        val engine = tts ?: return
        if (!_status.value.isReady) return
        val hindiOk = isLocaleSupported(engine, hindiLocale)
        val englishOk = isLocaleSupported(engine, englishLocale) ||
            isLocaleSupported(engine, Locale.US) ||
            isLocaleSupported(engine, Locale.UK)
        _status.value = _status.value.copy(
            hindiAvailable = hindiOk,
            englishAvailable = englishOk
        )
    }

    private fun isLocaleSupported(engine: TextToSpeech, locale: Locale): Boolean {
        return try {
            val result = engine.isLanguageAvailable(locale)
            result == TextToSpeech.LANG_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                result == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
        } catch (_: Throwable) {
            false
        }
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
        } finally {
            tts = null
        }
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        } finally {
            toneGenerator = null
        }
    }
}
