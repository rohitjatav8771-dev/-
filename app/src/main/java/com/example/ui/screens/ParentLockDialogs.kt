package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.audio.SpeechStatus
import com.example.data.ParentSettings
import com.example.data.SpeechSpeed
import com.example.ui.components.TactileButton
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.CountingGreen
import com.example.ui.theme.CountingGreenDeep
import com.example.ui.theme.CreamCard
import com.example.ui.theme.DangerCoral
import com.example.ui.theme.DangerCoralDeep
import com.example.ui.theme.EnglishBlue
import com.example.ui.theme.EnglishBlueDeep
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HindiOrange
import com.example.ui.theme.HindiOrangeDeep
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LockSlate
import com.example.ui.theme.LockSlateDeep
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.WarmBorder
import com.example.ui.viewmodel.PinPurpose

@Composable
fun ParentPinDialog(
    purpose: PinPurpose,
    isDefaultPin: Boolean,
    showError: Boolean,
    onSubmitPin: (String) -> Unit,
    onClearError: () -> Unit,
    onDismiss: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(showError) {
        if (showError) {
            enteredPin = ""
            repeat(3) {
                shakeOffset.animateTo(16f, tween(45))
                shakeOffset.animateTo(-16f, tween(45))
            }
            shakeOffset.animateTo(0f, tween(45))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .widthIn(max = 400.dp)
                .graphicsLayer { translationX = shakeOffset.value }
                .clip(RoundedCornerShape(32.dp))
                .background(CreamCard)
                .border(3.dp, LockSlate.copy(alpha = 0.35f), RoundedCornerShape(32.dp))
                .padding(22.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(LockSlate.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = LockSlate,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = if (purpose == PinPurpose.EXIT_APP) {
                                stringResource(R.string.parent_pin_exit_title)
                            } else {
                                stringResource(R.string.parent_pin_title)
                            },
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = InkDark
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pin_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_close),
                            tint = InkMuted
                        )
                    }
                }

                if (isDefaultPin) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.parent_pin_default_hint),
                        fontFamily = NotoDevanagariFontFamily,
                        fontSize = 13.sp,
                        color = LockSlate,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4 PIN Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { i ->
                        val filled = i < enteredPin.length
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        showError -> DangerCoral
                                        filled -> LockSlate
                                        else -> Color(0xFFE3E0D7)
                                    }
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (filled) LockSlateDeep else Color(0xFFCFCAC0),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                if (showError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.parent_pin_error),
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = DangerCoral,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Spacer(modifier = Modifier.height(22.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tactile Numeric Keypad (1-9, C, 0, Backspace)
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            row.forEach { digit ->
                                KeypadDigitButton(
                                    label = digit,
                                    onClick = {
                                        onClearError()
                                        if (enteredPin.length < 4) {
                                            val updated = enteredPin + digit
                                            enteredPin = updated
                                            if (updated.length == 4) {
                                                onSubmitPin(updated)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pin_key_$digit")
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TactileButton(
                            onClick = {
                                onClearError()
                                enteredPin = ""
                            },
                            containerColor = Color(0xFFF3EFE6),
                            lipColor = Color(0xFFD6CEC0),
                            shape = RoundedCornerShape(18.dp),
                            lipHeight = 4.dp,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("pin_key_clear")
                        ) {
                            Text(
                                text = "C",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = InkMuted
                            )
                        }

                        KeypadDigitButton(
                            label = "0",
                            onClick = {
                                onClearError()
                                if (enteredPin.length < 4) {
                                    val updated = enteredPin + "0"
                                    enteredPin = updated
                                    if (updated.length == 4) {
                                        onSubmitPin(updated)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pin_key_0")
                        )

                        TactileButton(
                            onClick = {
                                onClearError()
                                if (enteredPin.isNotEmpty()) {
                                    enteredPin = enteredPin.dropLast(1)
                                }
                            },
                            containerColor = Color(0xFFF3EFE6),
                            lipColor = Color(0xFFD6CEC0),
                            shape = RoundedCornerShape(18.dp),
                            lipHeight = 4.dp,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .testTag("pin_key_backspace")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Delete digit",
                                tint = InkDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TactileButton(
        onClick = onClick,
        containerColor = Color.White,
        lipColor = Color(0xFFD5CEBE),
        borderColor = WarmBorder,
        shape = RoundedCornerShape(18.dp),
        lipHeight = 4.dp,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
        modifier = modifier.height(56.dp)
    ) {
        Text(
            text = label,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = InkDark
        )
    }
}

@Composable
fun ParentSettingsDialog(
    settings: ParentSettings,
    speechStatus: SpeechStatus,
    isScreenPinned: Boolean,
    pinChangeMessage: String?,
    pinChangeError: String?,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onToggleTapChime: (Boolean) -> Unit,
    onToggleBabyVoice: (Boolean) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onToggleScreenPinning: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onChangePin: (String, String) -> Unit,
    onExitApp: () -> Unit,
    onClose: () -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }

    LaunchedEffect(pinChangeMessage) {
        if (pinChangeMessage == "saved") {
            newPin = ""
            confirmPin = ""
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(CreamCard)
                .border(3.dp, LockSlate.copy(alpha = 0.35f), RoundedCornerShape(32.dp))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LockSlate)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.parent_panel_title),
                        fontFamily = Baloo2FontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 21.sp,
                        color = Color.White
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("parent_panel_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.btn_close),
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Kiosk Mode / Screen Pinning Section
                ParentSectionBox(
                    title = stringResource(R.string.parent_kiosk_title),
                    icon = Icons.Rounded.PushPin,
                    accent = CountingGreenDeep
                ) {
                    Text(
                        text = if (isScreenPinned) {
                            stringResource(R.string.parent_kiosk_on)
                        } else {
                            stringResource(R.string.parent_kiosk_off)
                        },
                        fontFamily = NotoDevanagariFontFamily,
                        fontSize = 14.sp,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TactileButton(
                        onClick = onToggleScreenPinning,
                        containerColor = if (isScreenPinned) HindiOrange else CountingGreen,
                        lipColor = if (isScreenPinned) HindiOrangeDeep else CountingGreenDeep,
                        shape = RoundedCornerShape(18.dp),
                        lipHeight = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("toggle_screen_pin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isScreenPinned) {
                                stringResource(R.string.parent_unpin_screen)
                            } else {
                                stringResource(R.string.parent_pin_screen)
                            },
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }

                // 2. Audio & Speech Speed Section
                ParentSectionBox(
                    title = stringResource(R.string.parent_sound_title),
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    accent = EnglishBlueDeep
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.parent_auto_speak),
                            fontFamily = NotoDevanagariFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InkDark,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.autoSpeak,
                            onCheckedChange = onToggleAutoSpeak,
                            colors = SwitchDefaults.colors(checkedTrackColor = EnglishBlue),
                            modifier = Modifier.testTag("switch_auto_speak")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.parent_tap_chime),
                            fontFamily = NotoDevanagariFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InkDark,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.tapChimeEnabled,
                            onCheckedChange = onToggleTapChime,
                            colors = SwitchDefaults.colors(checkedTrackColor = EnglishBlue),
                            modifier = Modifier.testTag("switch_tap_chime")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.parent_baby_voice),
                            fontFamily = NotoDevanagariFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = InkDark,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = settings.babyVoiceEnabled,
                            onCheckedChange = onToggleBabyVoice,
                            colors = SwitchDefaults.colors(checkedTrackColor = EnglishBlue),
                            modifier = Modifier.testTag("switch_baby_voice")
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.parent_speed_label),
                        fontFamily = NotoDevanagariFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            SpeechSpeed.SLOW to stringResource(R.string.speed_slow),
                            SpeechSpeed.NORMAL to stringResource(R.string.speed_normal),
                            SpeechSpeed.FAST to stringResource(R.string.speed_fast)
                        ).forEach { (speed, label) ->
                            val selected = settings.speechSpeed == speed
                            TactileButton(
                                onClick = { onSelectSpeed(speed) },
                                containerColor = if (selected) EnglishBlue else Color.White,
                                lipColor = if (selected) EnglishBlueDeep else WarmBorder,
                                shape = RoundedCornerShape(16.dp),
                                lipHeight = 3.dp,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("speed_${speed.name.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = Baloo2FontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (selected) Color.White else InkDark,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = WarmBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Offline TTS Voice Status
                    VoiceStatusRow(
                        label = if (speechStatus.hindiAvailable) {
                            stringResource(R.string.parent_tts_hindi_ok)
                        } else {
                            stringResource(R.string.parent_tts_hindi_missing)
                        },
                        ok = speechStatus.hindiAvailable
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    VoiceStatusRow(
                        label = if (speechStatus.englishAvailable) {
                            stringResource(R.string.parent_tts_english_ok)
                        } else {
                            stringResource(R.string.parent_tts_english_missing)
                        },
                        ok = speechStatus.englishAvailable
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TactileButton(
                        onClick = onOpenTtsSettings,
                        containerColor = Color.White,
                        lipColor = WarmBorder,
                        borderColor = EnglishBlue.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp),
                        lipHeight = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_tts_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = EnglishBlueDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.parent_open_tts),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EnglishBlueDeep
                        )
                    }
                }

                // 3. Change Parent PIN
                ParentSectionBox(
                    title = stringResource(R.string.parent_change_pin_title),
                    icon = Icons.Rounded.Lock,
                    accent = LockSlate
                ) {
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { value ->
                            if (value.length <= 4 && value.all { it.isDigit() }) {
                                newPin = value
                            }
                        },
                        label = { Text(stringResource(R.string.parent_new_pin_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_pin_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { value ->
                            if (value.length <= 4 && value.all { it.isDigit() }) {
                                confirmPin = value
                            }
                        },
                        label = { Text(stringResource(R.string.parent_confirm_pin_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("confirm_pin_input")
                    )

                    if (pinChangeError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (pinChangeError == "mismatch") {
                                stringResource(R.string.parent_pin_mismatch)
                            } else {
                                stringResource(R.string.parent_pin_invalid)
                            },
                            fontFamily = NotoDevanagariFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DangerCoral
                        )
                    }
                    if (pinChangeMessage == "saved") {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.parent_pin_saved),
                            fontFamily = NotoDevanagariFontFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CountingGreenDeep
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TactileButton(
                        onClick = { onChangePin(newPin, confirmPin) },
                        containerColor = LockSlate,
                        lipColor = LockSlateDeep,
                        shape = RoundedCornerShape(16.dp),
                        lipHeight = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_pin_button")
                    ) {
                        Text(
                            text = stringResource(R.string.parent_save_pin),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }

                // 4. Exit App & Back to Kids Mode
                TactileButton(
                    onClick = onExitApp,
                    containerColor = DangerCoral,
                    lipColor = DangerCoralDeep,
                    shape = RoundedCornerShape(20.dp),
                    lipHeight = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("parent_exit_app_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.parent_exit_app),
                        fontFamily = Baloo2FontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }

                TactileButton(
                    onClick = onClose,
                    containerColor = HindiOrange,
                    lipColor = HindiOrangeDeep,
                    shape = RoundedCornerShape(20.dp),
                    lipHeight = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("back_to_kids_button")
                ) {
                    Text(
                        text = stringResource(R.string.parent_back_kids),
                        fontFamily = Baloo2FontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentSectionBox(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .border(2.dp, WarmBorder, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = InkDark
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun VoiceStatusRow(
    label: String,
    ok: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (ok) CountingGreenDeep else HindiOrangeDeep,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontFamily = NotoDevanagariFontFamily,
            fontSize = 13.sp,
            color = InkDark
        )
    }
}
