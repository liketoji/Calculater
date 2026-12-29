package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.ui.CalculatorUiState
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorDisplayCard(
    state: CalculatorUiState,
    showHistoryButton: Boolean,
    onHistoryClick: () -> Unit,
    onUndoClick: () -> Unit,
    onCopyClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearAllLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    val displayText = state.formattedExpression.ifEmpty { "0" }
    val isEmptyZero = state.formattedExpression.isEmpty()

    // Smoothly auto-scroll expression to the latest digit on the right
    LaunchedEffect(displayText) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val activeError = state.submittedError ?: state.previewError
    val errorText = activeError?.let { errorType ->
        stringResource(
            when (errorType) {
                CalcErrorType.DIVIDE_BY_ZERO -> R.string.error_divide_by_zero
                CalcErrorType.OVERFLOW -> R.string.error_overflow
                CalcErrorType.INVALID -> R.string.error_invalid
                CalcErrorType.SYNTAX -> R.string.error_syntax
            }
        )
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = palette.displaySurface,
        border = BorderStroke(palette.displayBorderWidth, palette.displayBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row inside the display well (clean, calm, generous 48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            if (state.history.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 8.dp, end = 8.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(palette.equalsBg)
                                )
                            }
                        }
                    }

                    // Active Memory Badge
                    AnimatedVisibility(visible = state.hasMemory) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.operatorBg,
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.memory_indicator),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.operatorInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Animated inline feedback pill ("Copied", "Saved to memory", etc.)
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = state.feedback,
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
                        onClick = onUndoClick,
                        enabled = state.canUndo,
                        modifier = Modifier
                            .semantics { contentDescription = undoCd }
                            .testTag("undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = null,
                            tint = if (state.canUndo) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    val copyCd = stringResource(R.string.cd_copy_result)
                    IconButton(
                        onClick = onCopyClick,
                        modifier = Modifier
                            .semantics { contentDescription = copyCd }
                            .testTag("copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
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
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Main Expression & Live Preview readout
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    val exprFontSize = adaptiveDisplayFontSize(
                        textLength = displayText.length,
                        largeMode = state.preferences.largeKeys,
                        maxWidthDp = maxWidth.value
                    )
                    Row(
                        modifier = Modifier
                            .horizontalScroll(scrollState)
                            .clickable(
                                enabled = !isEmptyZero,
                                indication = null,
                                interactionSource = null,
                                onClick = onCopyClick
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = displayText,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = if (state.justEvaluated) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = exprFontSize,
                            lineHeight = exprFontSize * 1.12f,
                            color = when {
                                state.submittedError != null -> palette.errorInk
                                isEmptyZero -> palette.mutedInk.copy(alpha = 0.55f)
                                state.justEvaluated -> MaterialTheme.colorScheme.onBackground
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

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom row: Preview / Error message on left-to-right, Backspace key anchored cleanly on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clickable(
                                enabled = state.previewResult.isNotEmpty(),
                                onClick = onCopyClick
                            ),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        when {
                            errorText != null -> {
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = palette.errorInk,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("display_error")
                                )
                            }
                            state.previewResult.isNotEmpty() -> {
                                Text(
                                    text = state.previewResult,
                                    fontFamily = SpaceGroteskFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (state.preferences.largeKeys) 26.sp else 23.sp,
                                    color = palette.mutedInk,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    modifier = Modifier.testTag("display_preview")
                                )
                            }
                            state.justEvaluated && !isEmptyZero -> {
                                Text(
                                    text = stringResource(R.string.tap_to_copy_hint),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk.copy(alpha = 0.6f),
                                    maxLines = 1
                                )
                            }
                            else -> {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    val backspaceCd = stringResource(R.string.cd_backspace)
                    val canBackspace = state.expression.isNotEmpty() || state.submittedError != null
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .combinedClickable(
                                enabled = canBackspace,
                                indication = ripple(bounded = true),
                                interactionSource = null,
                                onClick = {
                                    if (state.preferences.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onBackspaceClick()
                                },
                                onLongClick = {
                                    if (state.preferences.hapticFeedback) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    onClearAllLongPress()
                                }
                            )
                            .semantics { contentDescription = backspaceCd }
                            .testTag("key_backspace"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = null,
                            tint = if (canBackspace) {
                                palette.operatorInk
                            } else {
                                palette.mutedInk.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            }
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
