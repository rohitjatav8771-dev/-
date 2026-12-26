package com.example

import android.app.ActivityManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SpeechEngine
import com.example.data.LearningSection
import com.example.data.ParentPrefsRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.ParentPinDialog
import com.example.ui.screens.ParentSettingsDialog
import com.example.ui.theme.PathshalaTheme
import com.example.ui.viewmodel.PathshalaViewModel
import com.example.ui.viewmodel.PinPurpose

class MainActivity : ComponentActivity() {

    private lateinit var speechEngine: SpeechEngine
    private lateinit var viewModel: PathshalaViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        speechEngine = SpeechEngine(applicationContext)
        val prefsRepository = ParentPrefsRepository(applicationContext)
        val factory = PathshalaViewModel.Factory(prefsRepository, speechEngine)
        viewModel = ViewModelProvider(this, factory)[PathshalaViewModel::class.java]
        viewModel.updateScreenPinnedState(isInLockTaskMode())

        setContent {
            PathshalaTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val speechStatus by viewModel.speechStatus.collectAsStateWithLifecycle()

                // Hardware Back protection:
                // - Inside learning screen -> return safely to Home
                // - Inside Parent Panel -> close panel
                // - On Home Screen -> demand Parent PIN before exiting!
                BackHandler(enabled = true) {
                    when {
                        state.showPinDialog -> viewModel.dismissPinDialog()
                        state.showParentPanel -> viewModel.closeParentPanel()
                        state.activeSection != null -> viewModel.goHome()
                        else -> viewModel.requestParentLock(PinPurpose.EXIT_APP)
                    }
                }

                AnimatedContent(
                    targetState = state.activeSection,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f)) togetherWith
                            fadeOut(tween(180))
                    },
                    label = "screen_transition",
                    modifier = Modifier.fillMaxSize()
                ) { section ->
                    if (section == null) {
                        HomeScreen(
                            isScreenPinned = state.isScreenPinned,
                            onSelectSection = { chosen -> viewModel.openSection(chosen) },
                            onOpenParentLock = {
                                viewModel.requestParentLock(PinPurpose.OPEN_SETTINGS)
                            }
                        )
                    } else {
                        val currentIndex = when (section) {
                            LearningSection.HINDI -> state.hindiIndex
                            LearningSection.ENGLISH -> state.englishIndex
                            LearningSection.COUNTING -> state.countingIndex
                        }
                        LearningScreen(
                            section = section,
                            index = currentIndex,
                            isSpeaking = speechStatus.isSpeaking,
                            onHome = { viewModel.goHome() },
                            onPrevious = { viewModel.previousItem() },
                            onNext = { viewModel.nextItem() },
                            onReplay = { viewModel.replayCurrentAudio() },
                            onRestart = { viewModel.restartCurrentSection() }
                        )
                    }
                }

                if (state.showPinDialog) {
                    ParentPinDialog(
                        purpose = state.pinPurpose,
                        isDefaultPin = state.parentSettings.isDefaultPin,
                        showError = state.pinError,
                        onSubmitPin = { pin ->
                            viewModel.submitPin(
                                pin = pin,
                                onExitApproved = { exitAppSafely() }
                            )
                        },
                        onClearError = { viewModel.clearPinError() },
                        onDismiss = { viewModel.dismissPinDialog() }
                    )
                }

                if (state.showParentPanel) {
                    ParentSettingsDialog(
                        settings = state.parentSettings,
                        speechStatus = speechStatus,
                        isScreenPinned = state.isScreenPinned,
                        pinChangeMessage = state.pinChangeMessage,
                        pinChangeError = state.pinChangeError,
                        onToggleAutoSpeak = { viewModel.setAutoSpeak(it) },
                        onToggleTapChime = { viewModel.setTapChime(it) },
                        onToggleBabyVoice = { viewModel.setBabyVoice(it) },
                        onSelectSpeed = { viewModel.setSpeechSpeed(it) },
                        onToggleScreenPinning = { toggleScreenPinning() },
                        onOpenTtsSettings = { openTtsSettings() },
                        onChangePin = { newPin, confirm -> viewModel.changePin(newPin, confirm) },
                        onExitApp = { exitAppSafely() },
                        onClose = { viewModel.closeParentPanel() }
                    )
                }
            }
        }

        window.decorView.post { enterImmersiveMode() }
    }

    override fun onResume() {
        super.onResume()
        window.decorView.post { enterImmersiveMode() }
        if (::viewModel.isInitialized) {
            viewModel.updateScreenPinnedState(isInLockTaskMode())
            viewModel.refreshVoiceStatus()
        }
    }

    override fun onDestroy() {
        if (::speechEngine.isInitialized) {
            speechEngine.release()
        }
        super.onDestroy()
    }

    private fun enterImmersiveMode() {
        try {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars())
        } catch (_: Throwable) {
        }
    }

    private fun isInLockTaskMode(): Boolean {
        return try {
            val am = getSystemService(ActivityManager::class.java)
            am != null && am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        } catch (_: Exception) {
            false
        }
    }

    private fun toggleScreenPinning() {
        try {
            if (isInLockTaskMode()) {
                stopLockTask()
                viewModel.updateScreenPinnedState(false)
            } else {
                startLockTask()
                viewModel.updateScreenPinnedState(true)
            }
        } catch (_: Exception) {
            Toast.makeText(
                this,
                getString(R.string.kiosk_unavailable),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openTtsSettings() {
        try {
            val intent = Intent("com.android.settings.TTS_SETTINGS")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
            } catch (_: Exception) {
            }
        }
    }

    private fun exitAppSafely() {
        try {
            if (isInLockTaskMode()) {
                stopLockTask()
            }
        } catch (_: Exception) {
        }
        finishAndRemoveTask()
    }
}
