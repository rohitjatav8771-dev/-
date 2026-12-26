package com.example.data

import android.content.Context
import java.security.MessageDigest

enum class SpeechSpeed(val rate: Float, val labelIndex: Int) {
    SLOW(0.50f, 0),
    NORMAL(0.65f, 1),
    FAST(0.82f, 2)
}

data class ParentSettings(
    val autoSpeak: Boolean = true,
    val tapChimeEnabled: Boolean = true,
    val babyVoiceEnabled: Boolean = true,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val isDefaultPin: Boolean = true
)

class ParentPrefsRepository(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("pathshala_parent_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN_HASH = "pin_hash_v1"
        private const val KEY_IS_DEFAULT_PIN = "is_default_pin"
        private const val KEY_AUTO_SPEAK = "auto_speak"
        private const val KEY_TAP_CHIME = "tap_chime"
        private const val KEY_BABY_VOICE = "baby_voice_v1"
        private const val KEY_SPEECH_SPEED = "speech_speed_v3"
        private const val DEFAULT_PIN = "1234"
        private const val SALT = "pathshala_offline_salt_v1_"
    }

    init {
        if (!prefs.contains(KEY_PIN_HASH)) {
            prefs.edit()
                .putString(KEY_PIN_HASH, hashPin(DEFAULT_PIN))
                .putBoolean(KEY_IS_DEFAULT_PIN, true)
                .apply()
        }
    }

    fun getSettings(): ParentSettings {
        val speedOrdinal = prefs.getInt(KEY_SPEECH_SPEED, SpeechSpeed.NORMAL.ordinal)
            .coerceIn(0, SpeechSpeed.entries.lastIndex)
        return ParentSettings(
            autoSpeak = prefs.getBoolean(KEY_AUTO_SPEAK, true),
            tapChimeEnabled = prefs.getBoolean(KEY_TAP_CHIME, true),
            babyVoiceEnabled = prefs.getBoolean(KEY_BABY_VOICE, true),
            speechSpeed = SpeechSpeed.entries[speedOrdinal],
            isDefaultPin = prefs.getBoolean(KEY_IS_DEFAULT_PIN, true)
        )
    }

    fun verifyPin(candidate: String): Boolean {
        if (candidate.length != 4 || candidate.any { !it.isDigit() }) return false
        val savedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return savedHash == hashPin(candidate)
    }

    fun updatePin(newPin: String): Boolean {
        if (newPin.length != 4 || newPin.any { !it.isDigit() }) return false
        prefs.edit()
            .putString(KEY_PIN_HASH, hashPin(newPin))
            .putBoolean(KEY_IS_DEFAULT_PIN, false)
            .apply()
        return true
    }

    fun setAutoSpeak(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK, enabled).apply()
    }

    fun setTapChimeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TAP_CHIME, enabled).apply()
    }

    fun setBabyVoiceEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BABY_VOICE, enabled).apply()
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        prefs.edit().putInt(KEY_SPEECH_SPEED, speed.ordinal).apply()
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((SALT + pin).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
