package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CalcErrorType
import com.example.domain.HandednessMode
import com.example.ui.FeedbackToast
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

private val DisplayCardShape = RoundedCornerShape(28.dp)
private val BackspaceShape = RoundedCornerShape(16.dp)
private val BackspaceSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessHigh
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorDisplayCard(
    formattedExpression: String,
    lastSolvedExpression: String,
    submittedError: CalcErrorType?,
    justEvaluated: Boolean,
    canUndo: Boolean,
    hasMemory: Boolean,
    hasHistory: Boolean,
    largeKeys: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    handednessMode: HandednessMode,
    feedback: FeedbackToast?,
    showHistoryButton: Boolean,
    showHandednessToggle: Boolean,
    onHistoryClick: () -> Unit,
    onUndoClick: () -> Unit,
    onCopyClick: () -> Unit,
    onHandednessCycle: () -> Unit,
    onSettingsClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearAllLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val view = LocalView.current
    val scrollState = rememberScrollState()

    val displayText = formattedExpression.ifEmpty { "0" }
    val isEmptyZero = formattedExpression.isEmpty()

    // Smoothly auto-scroll expression to the latest digit on the right
    LaunchedEffect(displayText) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val errorText = submittedError?.let { errorType ->
        stringResource(
            when (errorType) {
                CalcErrorType.DIVIDE_BY_ZERO -> R.string.error_divide_by_zero
                CalcErrorType.OVERFLOW -> R.string.error_overflow
                CalcErrorType.INVALID -> R.string.error_invalid
                CalcErrorType.SYNTAX -> R.string.error_syntax
            }
        )
    }

    val displayBorder = remember(palette.displayBorderWidth, palette.displayBorder) {
        BorderStroke(palette.displayBorderWidth, palette.displayBorder)
    }

    Surface(
        shape = DisplayCardShape,
        color = palette.displaySurface,
        border = displayBorder,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row inside the display well (clean, generous 48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (showHistoryButton) {
                        val historyCd = stringResource(R.string.cd_history_button)
                        Box(contentAlignment = Alignment.TopEnd) {
                            IconButton(
                                onClick = onHistoryClick,
                                modifier = Modifier
                                    .semantics { contentDescription = historyCd }
                                    .testTag("history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            if (hasHistory) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 9.dp, end = 9.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.equalsBg)
                                )
                            }
                        }
                    }

                    // Active Memory Badge
                    AnimatedVisibility(visible = hasMemory) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.operatorBg,
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.memory_indicator),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.operatorInk,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Animated inline feedback pill ("Copied", "Right-handed mode", etc.)
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = feedback,
                        transitionSpec = {
                            (fadeIn() + slideInVertically { -it / 2 }) togetherWith
                                (fadeOut() + slideOutVertically { it / 2 })
                        },
                        label = "feedback_pill"
                    ) { toast ->
                        if (toast != null) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(toast.messageRes),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val undoCd = stringResource(R.string.cd_undo)
                    IconButton(
                        onClick = {
                            performKeyFeedback(view, hapticEnabled, soundEnabled)
                            onUndoClick()
                        },
                        enabled = canUndo,
                        modifier = Modifier
                            .semantics { contentDescription = undoCd }
                            .testTag("undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = null,
                            tint = if (canUndo) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    val copyCd = stringResource(R.string.cd_copy_result)
                    IconButton(
                        onClick = {
                            performKeyFeedback(view, hapticEnabled, soundEnabled)
                            onCopyClick()
                        },
                        modifier = Modifier
                            .semantics { contentDescription = copyCd }
                            .testTag("copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    if (showHandednessToggle) {
                        val reachCd = stringResource(R.string.cd_handedness_toggle)
                        val reachIcon = when (handednessMode) {
                            HandednessMode.LEFT_HANDED -> Icons.AutoMirrored.Rounded.FormatAlignLeft
                            HandednessMode.CENTERED -> Icons.Rounded.FormatAlignCenter
                            HandednessMode.RIGHT_HANDED -> Icons.AutoMirrored.Rounded.FormatAlignRight
                        }
                        val isOneHanded = handednessMode != HandednessMode.CENTERED
                        IconButton(
                            onClick = {
                                performKeyFeedback(view, hapticEnabled, soundEnabled)
                                onHandednessCycle()
                            },
                            modifier = Modifier
                                .semantics { contentDescription = reachCd }
                                .testTag("handedness_toggle_button")
                        ) {
                            Icon(
                                imageVector = reachIcon,
                                contentDescription = null,
                                tint = if (isOneHanded) {
                                    palette.operatorInk
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    val settingsCd = stringResource(R.string.cd_settings_button)
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .semantics { contentDescription = settingsCd }
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Main Expression readout (no live preview while typing — answers appear ONLY after '=')
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                // Show the completed expression softly above the final answer right after pressing '='
                AnimatedVisibility(visible = lastSolvedExpression.isNotEmpty() && submittedError == null) {
                    Text(
                        text = lastSolvedExpression,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (largeKeys) 22.sp else 19.sp,
                        color = palette.mutedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .testTag("display_solved_expression")
                    )
                }

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    val exprFontSize = adaptiveDisplayFontSize(
                        textLength = displayText.length,
                        largeMode = largeKeys,
                        maxWidthDp = maxWidth.value
                    )
                    val copyInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .horizontalScroll(scrollState)
                            .clickable(
                                enabled = !isEmptyZero,
                                indication = null,
                                interactionSource = copyInteraction,
                                onClick = {
                                    performKeyFeedback(view, hapticEnabled, soundEnabled)
                                    onCopyClick()
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayText,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = if (justEvaluated) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = exprFontSize,
                            lineHeight = exprFontSize * 1.12f,
                            color = when {
                                submittedError != null -> palette.errorInk
                                isEmptyZero -> palette.mutedInk.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.onBackground
                            },
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.testTag("display_expression")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom bar inside display well: error/hint on left, unmistakable Backspace pill on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        when {
                            errorText != null -> {
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.errorInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("display_error")
                                )
                            }
                            justEvaluated && !isEmptyZero -> {
                                Text(
                                    text = stringResource(R.string.tap_to_copy_hint),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk.copy(alpha = 0.65f),
                                    maxLines = 1
                                )
                            }
                            else -> Unit
                        }
                    }

                    // Prominent Backspace (⌫) button — crisp, visible pill with GPU press animation
                    BackspacePillButton(
                        enabled = !isEmptyZero || submittedError != null,
                        hapticEnabled = hapticEnabled,
                        soundEnabled = soundEnabled,
                        onClick = onBackspaceClick,
                        onLongClick = onClearAllLongPress
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BackspacePillButton(
    enabled: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalCalculatorPalette.current
    val view = LocalView.current
    val backspaceCd = stringResource(R.string.cd_backspace)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleState = animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = BackspaceSpring,
        label = "backspace_scale"
    )

    val containerColor = if (enabled) {
        palette.operatorBg
    } else {
        palette.functionBg.copy(alpha = 0.55f)
    }
    val iconTint = if (enabled) {
        palette.operatorInk
    } else {
        palette.mutedInk.copy(alpha = 0.45f)
    }
    val border = remember(enabled, palette.isHighContrast, palette.operatorInk, palette.keyBorder) {
        if (palette.isHighContrast) {
            BorderStroke(1.5.dp, if (enabled) palette.operatorInk else palette.keyBorder)
        } else if (enabled) {
            BorderStroke(1.dp, palette.operatorInk.copy(alpha = 0.25f))
        } else {
            BorderStroke(1.dp, palette.keyBorder.copy(alpha = 0.6f))
        }
    }

    val handleClick = remember(view, hapticEnabled, soundEnabled, onClick) {
        {
            performKeyFeedback(view, hapticEnabled, soundEnabled)
            onClick()
        }
    }

    val handleLongClick = remember(view, hapticEnabled, soundEnabled, onLongClick) {
        {
            performKeyFeedback(view, hapticEnabled, soundEnabled, isStrong = true)
            onLongClick()
        }
    }

    Surface(
        shape = BackspaceShape,
        color = containerColor,
        border = border,
        modifier = Modifier
            .widthIn(min = 60.dp)
            .heightIn(min = 48.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(BackspaceShape)
            .combinedClickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = handleClick,
                onLongClick = handleLongClick
            )
            .semantics { contentDescription = backspaceCd }
            .testTag("key_backspace")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

private fun adaptiveDisplayFontSize(
    textLength: Int,
    largeMode: Boolean,
    maxWidthDp: Float
): TextUnit {
    val widthBonus = if (maxWidthDp > 420f) 6f else 0f
    val modeBonus = if (largeMode) 6f else 0f
    val base = when {
        textLength <= 7 -> 56f
        textLength <= 10 -> 48f
        textLength <= 13 -> 40f
        textLength <= 17 -> 34f
        else -> 28f
    }
    return (base + widthBonus + modeBonus).coerceIn(26f, 64f).sp
}
