package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CountingItem
import com.example.data.EnglishItem
import com.example.data.HindiItem
import com.example.data.LearningRepository
import com.example.data.LearningSection
import com.example.ui.components.BackdropStyle
import com.example.ui.components.CartoonBackdrop
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.CountingGreen
import com.example.ui.theme.CountingGreenDeep
import com.example.ui.theme.CreamCard
import com.example.ui.theme.EnglishBlue
import com.example.ui.theme.EnglishBlueDeep
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldStar
import com.example.ui.theme.HindiOrange
import com.example.ui.theme.HindiOrangeDeep
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.NotoDevanagariFontFamily
import com.example.ui.theme.SpeakerPurple
import com.example.ui.theme.SpeakerPurpleDeep

@Composable
fun LearningScreen(
    section: LearningSection,
    index: Int,
    isSpeaking: Boolean,
    onHome: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onReplay: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = when (section) {
        LearningSection.HINDI -> LearningRepository.hindiLetters.size
        LearningSection.ENGLISH -> LearningRepository.englishLetters.size
        LearningSection.COUNTING -> LearningRepository.countingNumbers.size
    }
    val safeIndex = index.coerceIn(0, totalCount - 1)
    val isLastItem = safeIndex == totalCount - 1
    val isFirstItem = safeIndex == 0

    val backdrop = when (section) {
        LearningSection.HINDI -> BackdropStyle.HINDI
        LearningSection.ENGLISH -> BackdropStyle.ENGLISH
        LearningSection.COUNTING -> BackdropStyle.COUNTING
    }
    val primaryColor = when (section) {
        LearningSection.HINDI -> HindiOrange
        LearningSection.ENGLISH -> EnglishBlue
        LearningSection.COUNTING -> CountingGreen
    }
    val lipColor = when (section) {
        LearningSection.HINDI -> HindiOrangeDeep
        LearningSection.ENGLISH -> EnglishBlueDeep
        LearningSection.COUNTING -> CountingGreenDeep
    }
    val sectionTitle = when (section) {
        LearningSection.HINDI -> stringResource(R.string.home_section_hindi_title)
        LearningSection.ENGLISH -> stringResource(R.string.home_section_english_title)
        LearningSection.COUNTING -> stringResource(R.string.home_section_counting_title)
    }

    val progressFraction = (safeIndex + 1).toFloat() / totalCount.toFloat()

    CartoonBackdrop(style = backdrop, modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompactHeight = maxHeight < 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TOP BAR: Home Button + Title + Counter Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TactileButton(
                        onClick = onHome,
                        containerColor = Color.White,
                        lipColor = Color(0xFFD5CCB8),
                        borderColor = primaryColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(20.dp),
                        lipHeight = 4.dp,
                        modifier = Modifier.testTag("home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.cd_home_button),
                            tint = lipColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_home),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = InkDark,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = sectionTitle,
                        fontFamily = Baloo2FontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isCompactHeight) 19.sp else 22.sp,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.92f))
                            .border(2.dp, primaryColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${safeIndex + 1}/$totalCount",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = lipColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chunky playful progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.65f))
                        .border(1.5.dp, Color.White, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction.coerceIn(0.03f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(primaryColor)
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 10.dp else 16.dp))

                // CENTER FLASHCARD — Tap anywhere on card for Next item!
                TactileSurfaceCard(
                    onClick = if (isLastItem) onRestart else onNext,
                    containerColor = CreamCard,
                    lipColor = lipColor.copy(alpha = 0.35f),
                    cornerRadius = 36.dp,
                    lipHeight = 9.dp,
                    borderColor = primaryColor.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("learning_flashcard")
                ) {
                    AnimatedContent(
                        targetState = safeIndex,
                        transitionSpec = {
                            if (targetState >= initialState) {
                                (slideInHorizontally { it / 3 } + fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (slideOutHorizontally { -it / 3 } + fadeOut(tween(140)))
                            } else {
                                (slideInHorizontally { -it / 3 } + fadeIn(tween(180)) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (slideOutHorizontally { it / 3 } + fadeOut(tween(140)))
                            }
                        },
                        label = "flashcard_transition",
                        modifier = Modifier.fillMaxSize()
                    ) { targetIdx ->
                        when (section) {
                            LearningSection.HINDI -> HindiCardBody(
                                item = LearningRepository.hindiLetters[targetIdx],
                                isLastItem = targetIdx == totalCount - 1,
                                isCompactHeight = isCompactHeight
                            )
                            LearningSection.ENGLISH -> EnglishCardBody(
                                item = LearningRepository.englishLetters[targetIdx],
                                isLastItem = targetIdx == totalCount - 1,
                                isCompactHeight = isCompactHeight
                            )
                            LearningSection.COUNTING -> CountingCardBody(
                                item = LearningRepository.countingNumbers[targetIdx],
                                isLastItem = targetIdx == totalCount - 1,
                                isCompactHeight = isCompactHeight
                            )
                        }
                    }

                    // Gentle tap hint pill at top-end or speaking indicator at top-start
                    if (isSpeaking) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(SpeakerPurple)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.voice_speaking),
                                color = Color.White,
                                fontFamily = Baloo2FontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .clip(RoundedCornerShape(50))
                                .background(primaryColor.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = lipColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.tap_for_next),
                                color = lipColor,
                                fontFamily = NotoDevanagariFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Celebration restart button on final item (especially helpful for Counting 100!)
                if (isLastItem) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TactileButton(
                        onClick = onRestart,
                        containerColor = GoldStar,
                        lipColor = Color(0xFFD98200),
                        shape = RoundedCornerShape(22.dp),
                        lipHeight = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (section == LearningSection.COUNTING) {
                                stringResource(R.string.btn_restart_one)
                            } else {
                                stringResource(R.string.btn_restart_start)
                            },
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 12.dp else 18.dp))

                // BIG CHILD-FRIENDLY BOTTOM CONTROLS: Previous | Replay Sound | Next
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Previous Button
                    TactileButton(
                        onClick = onPrevious,
                        enabled = !isFirstItem,
                        containerColor = Color.White,
                        lipColor = Color(0xFFCBC3B4),
                        borderColor = primaryColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(26.dp),
                        lipHeight = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCompactHeight) 62.dp else 70.dp)
                            .testTag("previous_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_previous_button),
                            tint = if (isFirstItem) Color.White else lipColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_previous),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = if (isFirstItem) Color.White else InkDark,
                            maxLines = 1
                        )
                    }

                    // Pulsing Replay Speaker Button
                    val pulseTransition = rememberInfiniteTransition(label = "speaker_pulse")
                    val pulseScale by pulseTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (isSpeaking) 1.1f else 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(420, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulse_scale"
                    )

                    TactileButton(
                        onClick = onReplay,
                        containerColor = SpeakerPurple,
                        lipColor = SpeakerPurpleDeep,
                        shape = CircleShape,
                        lipHeight = 6.dp,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                        modifier = Modifier
                            .size(if (isCompactHeight) 68.dp else 76.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .testTag("replay_sound_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_replay_sound),
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Next Button
                    TactileButton(
                        onClick = if (isLastItem) onRestart else onNext,
                        containerColor = primaryColor,
                        lipColor = lipColor,
                        shape = RoundedCornerShape(26.dp),
                        lipHeight = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(if (isCompactHeight) 62.dp else 70.dp)
                            .testTag("next_button")
                    ) {
                        Text(
                            text = if (isLastItem) "फिर से" else stringResource(R.string.btn_next),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastItem) Icons.Rounded.Refresh else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.cd_next_button),
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun HindiCardBody(
    item: HindiItem,
    isLastItem: Boolean,
    isCompactHeight: Boolean
) {
    val accent = Color(item.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Group chip (स्वर / व्यंजन / संयुक्त व्यंजन)
        Box(
            modifier = Modifier
                .align(Alignment.Start)
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.14f))
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = item.groupLabel,
                fontFamily = NotoDevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accent
            )
        }

        // Giant Devanagari Letter
        Text(
            text = item.letter,
            fontFamily = Baloo2FontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isCompactHeight) 112.sp else 142.sp,
            lineHeight = if (isCompactHeight) 124.sp else 156.sp,
            color = accent,
            textAlign = TextAlign.Center
        )

        // Bright Medallion with Visual Illustration Emoji
        Box(
            modifier = Modifier
                .size(if (isCompactHeight) 118.dp else 144.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f))
                .border(4.dp, accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.emoji,
                fontSize = if (isCompactHeight) 62.sp else 78.sp,
                textAlign = TextAlign.Center
            )
        }

        // Word Label (e.g., अ – अनार)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(accent.copy(alpha = 0.11f))
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${item.letter} – ${item.word}",
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isCompactHeight) 28.sp else 34.sp,
                    color = InkDark,
                    textAlign = TextAlign.Center
                )
            }
            if (isLastItem) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.hindi_done_banner),
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CountingGreenDeep
                )
            }
        }
    }
}

@Composable
private fun EnglishCardBody(
    item: EnglishItem,
    isLastItem: Boolean,
    isCompactHeight: Boolean
) {
    val accent = Color(item.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Start)
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.14f))
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = "Capital & Small",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = accent
            )
        }

        // Giant Capital + Small Pair (e.g., A  a)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = item.upper,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isCompactHeight) 114.sp else 142.sp,
                lineHeight = if (isCompactHeight) 122.sp else 150.sp,
                color = accent
            )
            Text(
                text = item.lower,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (isCompactHeight) 86.sp else 108.sp,
                lineHeight = if (isCompactHeight) 100.sp else 120.sp,
                color = InkDark.copy(alpha = 0.85f)
            )
        }

        // Vibrant Object Medallion
        Box(
            modifier = Modifier
                .size(if (isCompactHeight) 118.dp else 144.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f))
                .border(4.dp, accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.emoji,
                fontSize = if (isCompactHeight) 62.sp else 78.sp,
                textAlign = TextAlign.Center
            )
        }

        // Word Label + Hindi meaning chip
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(accent.copy(alpha = 0.11f))
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${item.upper} – ${item.word}",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompactHeight) 28.sp else 34.sp,
                    color = InkDark,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "(${item.hindiMeaning})",
                fontFamily = NotoDevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = InkMuted
            )
            if (isLastItem) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.english_done_banner),
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CountingGreenDeep
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountingCardBody(
    item: CountingItem,
    isLastItem: Boolean,
    isCompactHeight: Boolean
) {
    val accent = Color(item.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Start)
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.14f))
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = when {
                    item.number == 100 -> "1 सैकड़ा = सौ"
                    item.number < 10 -> "इकाई"
                    item.number % 10 == 0 -> "${item.number / 10} दहाई"
                    else -> "${item.number / 10} दहाई • ${item.number % 10} इकाई"
                },
                fontFamily = NotoDevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = accent
            )
        }

        // Giant Bold Number
        Text(
            text = "${item.number}",
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = when {
                item.number == 100 -> if (isCompactHeight) 104.sp else 128.sp
                else -> if (isCompactHeight) 124.sp else 156.sp
            },
            lineHeight = if (isCompactHeight) 132.sp else 160.sp,
            color = accent,
            textAlign = TextAlign.Center
        )

        // Visual Counting Beads / Abacus helper
        if (item.number <= 20) {
            val beadSize = when {
                item.number <= 5 -> 30.dp
                item.number <= 10 -> 24.dp
                else -> 19.dp
            }
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(item.number) { idx ->
                    val beadColor = when (idx % 4) {
                        0 -> accent
                        1 -> Color(0xFFFFB300)
                        2 -> Color(0xFF2693FF)
                        else -> Color(0xFFEC407A)
                    }
                    Box(
                        modifier = Modifier
                            .size(beadSize)
                            .clip(CircleShape)
                            .background(beadColor)
                            .border(2.dp, Color.White, CircleShape)
                    )
                }
            }
        } else {
            // Tens bars + Ones beads for 21..100
            val tens = item.number / 10
            val ones = item.number % 10
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    repeat(tens.coerceAtMost(10)) { barIdx ->
                        Box(
                            modifier = Modifier
                                .width(if (tens >= 8) 16.dp else 20.dp)
                                .height(if (isCompactHeight) 56.dp else 70.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (barIdx % 2 == 0) accent else accent.copy(alpha = 0.72f)
                                )
                                .border(1.5.dp, Color.White, RoundedCornerShape(8.dp))
                        )
                    }
                }
                if (ones > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(ones) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(GoldStar)
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Hindi Pronunciation Banner + English Label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            ) {
                Text(
                    text = item.hindiWord,
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (isCompactHeight) 30.sp else 36.sp,
                    color = InkDark,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.englishWord,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                color = InkMuted
            )
            if (isLastItem) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "🎉 ${stringResource(R.string.counting_done_banner)}",
                    fontFamily = Baloo2FontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CountingGreenDeep,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
