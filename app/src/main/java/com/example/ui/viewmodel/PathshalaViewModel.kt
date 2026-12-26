package com.example.ui.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.audio.SpeechEngine
import com.example.audio.SpeechStatus
import com.example.data.LearningRepository
import com.example.data.LearningSection
import com.example.data.ParentPrefsRepository
import com.example.data.ParentSettings
import com.example.data.SpeechSpeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class PinPurpose {
    OPEN_SETTINGS,
    EXIT_APP
}

@Immutable
data class PathshalaUiState(
    val activeSection: LearningSection? = null,
    val hindiIndex: Int = 0,
    val englishIndex: Int = 0,
    val countingIndex: Int = 0,
    val showPinDialog: Boolean = false,
    val pinPurpose: PinPurpose = PinPurpose.OPEN_SETTINGS,
    val pinError: Boolean = false,
    val showParentPanel: Boolean = false,
    val isScreenPinned: Boolean = false,
    val parentSettings: ParentSettings = ParentSettings(),
    val pinChangeMessage: String? = null,
    val pinChangeError: String? = null
)

class PathshalaViewModel(
    private val prefsRepository: ParentPrefsRepository,
    private val speechEngine: SpeechEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PathshalaUiState(parentSettings = prefsRepository.getSettings())
    )
    val uiState: StateFlow<PathshalaUiState> = _uiState.asStateFlow()

    val speechStatus: StateFlow<SpeechStatus> = speechEngine.status

    init {
        val initialSettings = _uiState.value.parentSettings
        speechEngine.setSpeechRate(initialSettings.speechSpeed.rate)
        speechEngine.setBabyVoiceEnabled(initialSettings.babyVoiceEnabled)
    }

    fun openSection(section: LearningSection) {
        playChimeIfEnabled()
        _uiState.update { it.copy(activeSection = section) }
        if (_uiState.value.parentSettings.autoSpeak) {
            speakCurrentItem(section)
        }
    }

    fun goHome() {
        playChimeIfEnabled()
        speechEngine.stopSpeaking()
        _uiState.update { it.copy(activeSection = null) }
    }

    fun nextItem() {
        val state = _uiState.value
        val section = state.activeSection ?: return
        playChimeIfEnabled()

        val updated = when (section) {
            LearningSection.HINDI -> {
                val max = LearningRepository.hindiLetters.lastIndex
                val next = if (state.hindiIndex >= max) 0 else state.hindiIndex + 1
                state.copy(hindiIndex = next)
            }
            LearningSection.ENGLISH -> {
                val max = LearningRepository.englishLetters.lastIndex
                val next = if (state.englishIndex >= max) 0 else state.englishIndex + 1
                state.copy(englishIndex = next)
            }
            LearningSection.COUNTING -> {
                val max = LearningRepository.countingNumbers.lastIndex
                val next = if (state.countingIndex >= max) 0 else state.countingIndex + 1
                state.copy(countingIndex = next)
            }
        }
        _uiState.value = updated
        if (updated.parentSettings.autoSpeak) {
            speakCurrentItem(section)
        }
    }

    fun previousItem() {
        val state = _uiState.value
        val section = state.activeSection ?: return
        playChimeIfEnabled()

        val updated = when (section) {
            LearningSection.HINDI -> {
                val prev = if (state.hindiIndex <= 0) 0 else state.hindiIndex - 1
                state.copy(hindiIndex = prev)
            }
            LearningSection.ENGLISH -> {
                val prev = if (state.englishIndex <= 0) 0 else state.englishIndex - 1
                state.copy(englishIndex = prev)
            }
            LearningSection.COUNTING -> {
                val prev = if (state.countingIndex <= 0) 0 else state.countingIndex - 1
                state.copy(countingIndex = prev)
            }
        }
        _uiState.value = updated
        if (updated.parentSettings.autoSpeak) {
            speakCurrentItem(section)
        }
    }

    fun restartCurrentSection() {
        val section = _uiState.value.activeSection ?: return
        playChimeIfEnabled()
        _uiState.update { state ->
            when (section) {
                LearningSection.HINDI -> state.copy(hindiIndex = 0)
                LearningSection.ENGLISH -> state.copy(englishIndex = 0)
                LearningSection.COUNTING -> state.copy(countingIndex = 0)
            }
        }
        if (_uiState.value.parentSettings.autoSpeak) {
            speakCurrentItem(section)
        }
    }

    fun replayCurrentAudio() {
        val section = _uiState.value.activeSection ?: return
        speakCurrentItem(section)
    }

    private fun speakCurrentItem(section: LearningSection) {
        val state = _uiState.value
        when (section) {
            LearningSection.HINDI -> {
                val item = LearningRepository.hindiLetters[state.hindiIndex]
                speechEngine.speakHindi(item.speechText)
            }
            LearningSection.ENGLISH -> {
                val item = LearningRepository.englishLetters[state.englishIndex]
                speechEngine.speakEnglish(item.speechText)
            }
            LearningSection.COUNTING -> {
                val item = LearningRepository.countingNumbers[state.countingIndex]
                speechEngine.speakHindi(item.speechText)
            }
        }
    }

    private fun playChimeIfEnabled() {
        if (_uiState.value.parentSettings.tapChimeEnabled) {
            speechEngine.playTapChime()
        }
    }

    // --- Parent Lock & Settings ---

    fun requestParentLock(purpose: PinPurpose) {
        playChimeIfEnabled()
        _uiState.update {
            it.copy(
                showPinDialog = true,
                pinPurpose = purpose,
                pinError = false
            )
        }
    }

    fun dismissPinDialog() {
        _uiState.update { it.copy(showPinDialog = false, pinError = false) }
    }

    fun submitPin(pin: String, onExitApproved: () -> Unit) {
        if (prefsRepository.verifyPin(pin)) {
            val purpose = _uiState.value.pinPurpose
            _uiState.update {
                it.copy(
                    showPinDialog = false,
                    pinError = false,
                    pinChangeMessage = null,
                    pinChangeError = null,
                    showParentPanel = purpose == PinPurpose.OPEN_SETTINGS
                )
            }
            if (purpose == PinPurpose.EXIT_APP) {
                onExitApproved()
            } else {
                speechEngine.refreshAvailability()
            }
        } else {
            _uiState.update { it.copy(pinError = true) }
        }
    }

    fun clearPinError() {
        if (_uiState.value.pinError) {
            _uiState.update { it.copy(pinError = false) }
        }
    }

    fun closeParentPanel() {
        _uiState.update {
            it.copy(
                showParentPanel = false,
                pinChangeMessage = null,
                pinChangeError = null
            )
        }
    }

    fun setAutoSpeak(enabled: Boolean) {
        prefsRepository.setAutoSpeak(enabled)
        _uiState.update {
            it.copy(parentSettings = it.parentSettings.copy(autoSpeak = enabled))
        }
    }

    fun setTapChime(enabled: Boolean) {
        prefsRepository.setTapChimeEnabled(enabled)
        _uiState.update {
            it.copy(parentSettings = it.parentSettings.copy(tapChimeEnabled = enabled))
        }
    }

    fun setBabyVoice(enabled: Boolean) {
        prefsRepository.setBabyVoiceEnabled(enabled)
        speechEngine.setBabyVoiceEnabled(enabled)
        _uiState.update {
            it.copy(parentSettings = it.parentSettings.copy(babyVoiceEnabled = enabled))
        }
        speechEngine.speakHindi("नमस्ते, बच्चों")
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        prefsRepository.setSpeechSpeed(speed)
        speechEngine.setSpeechRate(speed.rate)
        _uiState.update {
            it.copy(parentSettings = it.parentSettings.copy(speechSpeed = speed))
        }
        speechEngine.speakHindi("नमस्ते बच्चों")
    }

    fun changePin(newPin: String, confirmPin: String) {
        when {
            newPin.length != 4 || newPin.any { !it.isDigit() } -> {
                _uiState.update {
                    it.copy(
                        pinChangeError = "invalid",
                        pinChangeMessage = null
                    )
                }
            }
            newPin != confirmPin -> {
                _uiState.update {
                    it.copy(
                        pinChangeError = "mismatch",
                        pinChangeMessage = null
                    )
                }
            }
            else -> {
                prefsRepository.updatePin(newPin)
                _uiState.update {
                    it.copy(
                        parentSettings = it.parentSettings.copy(isDefaultPin = false),
                        pinChangeError = null,
                        pinChangeMessage = "saved"
                    )
                }
            }
        }
    }

    fun updateScreenPinnedState(pinned: Boolean) {
        _uiState.update { it.copy(isScreenPinned = pinned) }
    }

    fun refreshVoiceStatus() {
        speechEngine.refreshAvailability()
    }

    override fun onCleared() {
        speechEngine.stopSpeaking()
        super.onCleared()
    }

    class Factory(
        private val prefsRepository: ParentPrefsRepository,
        private val speechEngine: SpeechEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PathshalaViewModel(prefsRepository, speechEngine) as T
        }
    }
}
