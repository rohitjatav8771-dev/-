package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LearningSection
import com.example.ui.components.BackdropStyle
import com.example.ui.components.CartoonBackdrop
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileSurfaceCard
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.CountingGreen
import com.example.ui.theme.CountingGreenDeep
import com.example.ui.theme.EnglishBlue
import com.example.ui.theme.EnglishBlueDeep
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HindiOrange
import com.example.ui.theme.HindiOrangeDeep
import com.example.ui.theme.InkDark
import com.example.ui.theme.LockSlate
import com.example.ui.theme.LockSlateDeep

@Composable
fun HomeScreen(
    isScreenPinned: Boolean,
    onSelectSection: (LearningSection) -> Unit,
    onOpenParentLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    CartoonBackdrop(
        style = BackdropStyle.HOME,
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isCompactHeight = maxHeight < 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TOP BAR: Parent Lock strictly at the very top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Subtle pinned indicator badge if kiosk mode is active
                    if (isScreenPinned) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CountingGreen.copy(alpha = 0.92f))
                                .border(2.dp, Color.White, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "📌 Kiosk",
                                color = Color.White,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    TactileButton(
                        onClick = onOpenParentLock,
                        containerColor = LockSlate,
                        lipColor = LockSlateDeep,
                        shape = RoundedCornerShape(50),
                        lipHeight = 4.dp,
                        modifier = Modifier.testTag("parent_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = stringResource(R.string.cd_parent_lock),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.parent_lock),
                            color = Color.White,
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

                // PLAYFUL APP HEADER WITH MASCOT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val mascotPreview = if (LocalInspectionMode.current) {
                        painterResource(R.drawable.img_home_mascot)
                    } else {
                        null
                    }
                    Box(
                        modifier = Modifier
                            .size(if (isCompactHeight) 68.dp else 82.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF6E0))
                            .border(4.dp, Color.White, CircleShape)
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_home_mascot,
                            contentDescription = stringResource(R.string.cd_mascot),
                            placeholder = mascotPreview,
                            error = mascotPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isCompactHeight) 28.sp else 33.sp,
                            lineHeight = if (isCompactHeight) 32.sp else 38.sp,
                            color = InkDark,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.85f))
                                .padding(horizontal = 12.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                fontFamily = Baloo2FontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = HindiOrangeDeep,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 14.dp else 22.dp))

                // ONLY THREE LARGE LEARNING OPTIONS — No bottom menu, no extra clutter!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 18.dp)
                ) {
                    HomeLearningOptionCard(
                        title = stringResource(R.string.home_section_hindi_title),
                        subtitle = stringResource(R.string.home_section_hindi_sub),
                        badgeText = "अ",
                        badgeUseEnglishFont = false,
                        imageRes = R.drawable.img_card_hindi,
                        imageDescription = stringResource(R.string.cd_hindi_card_art),
                        gradientColors = listOf(Color(0xFFFF9838), HindiOrange),
                        lipColor = HindiOrangeDeep,
                        onClick = { onSelectSection(LearningSection.HINDI) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("option_hindi_card")
                    )

                    HomeLearningOptionCard(
                        title = stringResource(R.string.home_section_english_title),
                        subtitle = stringResource(R.string.home_section_english_sub),
                        badgeText = "A",
                        badgeUseEnglishFont = true,
                        imageRes = R.drawable.img_card_english,
                        imageDescription = stringResource(R.string.cd_english_card_art),
                        gradientColors = listOf(Color(0xFF4CAFFF), EnglishBlue),
                        lipColor = EnglishBlueDeep,
                        onClick = { onSelectSection(LearningSection.ENGLISH) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("option_english_card")
                    )

                    HomeLearningOptionCard(
                        title = stringResource(R.string.home_section_counting_title),
                        subtitle = stringResource(R.string.home_section_counting_sub),
                        badgeText = "123",
                        badgeUseEnglishFont = true,
                        imageRes = R.drawable.img_card_counting,
                        imageDescription = stringResource(R.string.cd_counting_card_art),
                        gradientColors = listOf(Color(0xFF3CD984), CountingGreen),
                        lipColor = CountingGreenDeep,
                        onClick = { onSelectSection(LearningSection.COUNTING) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("option_counting_card")
                    )
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 14.dp))
            }
        }
    }
}

@Composable
private fun HomeLearningOptionCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeUseEnglishFont: Boolean,
    @DrawableRes imageRes: Int,
    imageDescription: String,
    gradientColors: List<Color>,
    lipColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }

    TactileSurfaceCard(
        onClick = onClick,
        containerColor = gradientColors.last(),
        lipColor = lipColor,
        cornerRadius = 30.dp,
        lipHeight = 8.dp,
        borderColor = Color.White.copy(alpha = 0.9f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rounded cartoon illustration thumbnail
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.92f)
                        .weight(0.43f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .border(3.dp, Color.White, RoundedCornerShape(22.dp))
                ) {
                    AsyncImage(
                        model = imageRes,
                        contentDescription = imageDescription,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Big playful Hindi/English label & badge
                Column(
                    modifier = Modifier.weight(0.57f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = badgeText,
                                fontFamily = if (badgeUseEnglishFont) FredokaFontFamily else Baloo2FontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (badgeText.length > 1) 18.sp else 24.sp,
                                color = lipColor,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = title,
                        fontFamily = Baloo2FontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 25.sp,
                        lineHeight = 30.sp,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        color = Color.White.copy(alpha = 0.94f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
