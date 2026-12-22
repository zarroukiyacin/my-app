package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ClockUiState
import com.example.R
import com.example.ui.theme.ClockTrackBg
import com.example.ui.theme.ClockWhite
import com.example.ui.theme.ClockWhiteMuted
import com.example.ui.theme.ControlActiveBg
import com.example.ui.theme.ControlActiveBorder
import com.example.ui.theme.ControlPillBg
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ClockScreen(
    uiState: ClockUiState,
    onToggleFormat: () -> Unit,
    onToggleSeconds: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleControls: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spokenDescription = stringResource(
        id = R.string.clock_content_description,
        uiState.spokenTime
    )

    val animatedColonAlpha by animateFloatAsState(
        targetValue = if (!uiState.showSeconds || uiState.isColonVisible) 1f else 0.32f,
        animationSpec = tween(durationMillis = 220),
        label = "colon_alpha"
    )

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.secondsProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "seconds_progress"
    )

    val tapInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = tapInteraction,
                indication = null,
                onClick = onToggleControls
            )
            .testTag("clock_screen_canvas")
    ) {
        // Full-bleed atmospheric radial crimson canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = maxOf(size.width, size.height) * 0.78f
            val center = Offset(size.width / 2f, size.height * 0.45f)
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to CrimsonBright,
                        0.58f to CrimsonCore,
                        1.0f to CrimsonDeep
                    ),
                    center = center,
                    radius = radius
                )
            )
        }

        // Main responsive clock content
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            val availableWidthDp = maxWidth.value
            val availableHeightDp = maxHeight.value

            // Dynamically scale numerals so they fill the red screen cleanly without wrapping
            val mainDigitSize: TextUnit = remember(availableWidthDp, availableHeightDp, uiState.showSeconds, isLandscape) {
                val widthFactor = if (uiState.showSeconds && isLandscape) 0.19f else 0.23f
                val heightFactor = if (isLandscape) 0.46f else 0.20f
                minOf(availableWidthDp * widthFactor, availableHeightDp * heightFactor)
                    .coerceIn(52f, 168f)
                    .sp
            }
            val secondsSize: TextUnit = (mainDigitSize.value * 0.36f).coerceIn(22f, 54f).sp
            val amPmSize: TextUnit = (mainDigitSize.value * 0.18f).coerceIn(13f, 24f).sp
            val dateSize: TextUnit = if (isLandscape) 20.sp else 18.sp

            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = spokenDescription
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isLandscape) {
                    LandscapeClockDigits(
                        uiState = uiState,
                        mainDigitSize = mainDigitSize,
                        secondsSize = secondsSize,
                        amPmSize = amPmSize,
                        colonAlpha = animatedColonAlpha
                    )
                } else {
                    PortraitClockDigits(
                        uiState = uiState,
                        mainDigitSize = mainDigitSize,
                        secondsSize = secondsSize,
                        amPmSize = amPmSize,
                        colonAlpha = animatedColonAlpha
                    )
                }

                Spacer(modifier = Modifier.height(if (isLandscape) 20.dp else 28.dp))

                // Subtle hairline progress bar tracking seconds within the current minute
                if (uiState.showSeconds) {
                    SecondsProgressLine(
                        progress = animatedProgress,
                        modifier = Modifier
                            .widthIn(max = 260.dp)
                            .fillMaxWidth(0.58f)
                            .height(3.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = uiState.formattedDate,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = dateSize,
                        color = ClockWhiteMuted,
                        letterSpacing = 0.6.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("clock_date_text")
                )
            }
        }

        // Minimal translucent bottom controls bar (tap screen to toggle)
        AnimatedVisibility(
            visible = uiState.areControlsVisible,
            enter = fadeIn(tween(220)) + slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(180)) + slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = tween(180)
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(ControlPillBg)
                        .border(
                            width = 1.dp,
                            color = ControlActiveBorder.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToggleTextChip(
                        label = stringResource(
                            if (uiState.is24HourFormat) R.string.action_toggle_format_24h
                            else R.string.action_toggle_format_12h
                        ),
                        contentDesc = stringResource(R.string.action_toggle_format_desc),
                        isActive = true,
                        onClick = onToggleFormat,
                        testTag = "toggle_format_button"
                    )

                    ToggleTextChip(
                        label = stringResource(R.string.action_toggle_seconds),
                        contentDesc = stringResource(R.string.action_toggle_seconds_desc),
                        isActive = uiState.showSeconds,
                        onClick = onToggleSeconds,
                        testTag = "toggle_seconds_button"
                    )

                    ToggleIconChip(
                        isActive = uiState.keepScreenOn,
                        contentDesc = stringResource(R.string.action_keep_screen_on_desc),
                        onClick = onToggleKeepScreenOn,
                        testTag = "toggle_keep_screen_on_button"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.controls_hint),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        color = ClockWhiteMuted.copy(alpha = 0.65f)
                    )
                )
            }
        }
    }
}

@Composable
private fun PortraitClockDigits(
    uiState: ClockUiState,
    mainDigitSize: TextUnit,
    secondsSize: TextUnit,
    amPmSize: TextUnit,
    colonAlpha: Float,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.testTag("clock_time_display")
    ) {
        Text(
            text = uiState.hours,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            letterSpacing = (-2).sp,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = mainDigitSize,
                fontFeatureSettings = "tnum"
            )
        )
        Text(
            text = ":",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            modifier = Modifier
                .alpha(colonAlpha)
                .padding(bottom = 6.dp)
        )
        Text(
            text = uiState.minutes,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            letterSpacing = (-2).sp,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = mainDigitSize,
                fontFeatureSettings = "tnum"
            )
        )
    }

    if (uiState.showSeconds || !uiState.is24HourFormat) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.showSeconds) {
                Text(
                    text = ":${uiState.seconds}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = secondsSize,
                    color = ClockWhiteMuted,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = secondsSize,
                        letterSpacing = 2.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.testTag("clock_seconds_text")
                )
            }
            if (!uiState.is24HourFormat) {
                Text(
                    text = stringResource(if (uiState.isAm) R.string.am_label else R.string.pm_label),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = amPmSize,
                        color = ClockWhite,
                        letterSpacing = 2.sp
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ControlActiveBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("clock_ampm_badge")
                )
            }
        }
    }
}

@Composable
private fun LandscapeClockDigits(
    uiState: ClockUiState,
    mainDigitSize: TextUnit,
    secondsSize: TextUnit,
    amPmSize: TextUnit,
    colonAlpha: Float,
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.testTag("clock_time_display")
    ) {
        Text(
            text = uiState.hours,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = mainDigitSize,
                fontFeatureSettings = "tnum"
            )
        )
        Text(
            text = ":",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            modifier = Modifier
                .alpha(colonAlpha)
                .padding(bottom = 8.dp)
        )
        Text(
            text = uiState.minutes,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = mainDigitSize,
            lineHeight = mainDigitSize,
            color = ClockWhite,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = mainDigitSize,
                fontFeatureSettings = "tnum"
            )
        )

        if (uiState.showSeconds || !uiState.is24HourFormat) {
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                if (!uiState.is24HourFormat) {
                    Text(
                        text = stringResource(if (uiState.isAm) R.string.am_label else R.string.pm_label),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = amPmSize,
                            color = ClockWhite,
                            letterSpacing = 1.5.sp
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ControlActiveBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .testTag("clock_ampm_badge")
                    )
                }
                if (uiState.showSeconds) {
                    Text(
                        text = uiState.seconds,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = secondsSize,
                        color = ClockWhiteMuted,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = secondsSize,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.testTag("clock_seconds_text")
                    )
                }
            }
        }
    }
}

@Composable
private fun SecondsProgressLine(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = ClockTrackBg,
            size = size,
            cornerRadius = corner
        )
        val filledWidth = (size.width * progress.coerceIn(0f, 1f)).coerceAtLeast(size.height)
        drawRoundRect(
            color = ClockWhite,
            size = Size(filledWidth, size.height),
            cornerRadius = corner
        )
    }
}

@Composable
private fun ToggleTextChip(
    label: String,
    contentDesc: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isActive) ControlActiveBg else Color.Transparent,
        modifier = Modifier
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 48.dp)
                .then(
                    if (isActive) {
                        Modifier.border(1.dp, ControlActiveBorder, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) ClockWhite else ClockWhiteMuted
            )
        }
    }
}

@Composable
private fun ToggleIconChip(
    isActive: Boolean,
    contentDesc: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isActive) ControlActiveBg else Color.Transparent,
        modifier = Modifier
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .then(
                    if (isActive) {
                        Modifier.border(1.dp, ControlActiveBorder, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isActive) Icons.Filled.WbSunny else Icons.Outlined.WbSunny,
                contentDescription = null,
                tint = if (isActive) ClockWhite else ClockWhiteMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
