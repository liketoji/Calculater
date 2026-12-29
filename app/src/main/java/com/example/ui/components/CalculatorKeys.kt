package com.example.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CalculatorEngine
import com.example.domain.MemoryAction
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyKind {
    DIGIT,
    FUNCTION,
    CLEAR,
    OPERATOR,
    EQUALS
}

private val DigitShape = RoundedCornerShape(20.dp)
private val OperatorShape = RoundedCornerShape(22.dp)
private val EqualsShape = RoundedCornerShape(24.dp)
private val MemoryShape = RoundedCornerShape(14.dp)

private val KeyPressSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessHigh
)

fun performKeyFeedback(
    view: View,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    isStrong: Boolean = false
) {
    if (soundEnabled) {
        view.playSoundEffect(SoundEffectConstants.CLICK)
    }
    if (hapticEnabled) {
        val constant = if (isStrong && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.KEYBOARD_TAP
        }
        view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }
}

@Composable
fun MemoryBar(
    hasMemory: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onMemoryAction: (MemoryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val view = LocalView.current

    val items = remember {
        listOf(
            Triple("MC", R.string.cd_memory_clear, MemoryAction.CLEAR) to "key_mc",
            Triple("MR", R.string.cd_memory_recall, MemoryAction.RECALL) to "key_mr",
            Triple("M+", R.string.cd_memory_add, MemoryAction.ADD) to "key_m_plus",
            Triple("M\u2212", R.string.cd_memory_subtract, MemoryAction.SUBTRACT) to "key_m_minus"
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (triple, tag) ->
            val (label, cdRes, action) = triple
            val enabled = when (action) {
                MemoryAction.CLEAR, MemoryAction.RECALL -> hasMemory
                MemoryAction.ADD, MemoryAction.SUBTRACT -> true
            }
            val cd = stringResource(cdRes)
            val onPress = remember(view, hapticEnabled, soundEnabled, onMemoryAction, action) {
                {
                    performKeyFeedback(view, hapticEnabled, soundEnabled)
                    onMemoryAction(action)
                }
            }
            Surface(
                onClick = onPress,
                enabled = enabled,
                shape = MemoryShape,
                color = if (enabled) palette.functionBg.copy(alpha = 0.72f) else palette.functionBg.copy(alpha = 0.28f),
                border = if (palette.isHighContrast) BorderStroke(1.dp, palette.keyBorder) else null,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = cd }
                    .testTag(tag)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = if (enabled) palette.functionInk else palette.mutedInk.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun CalculatorKeypad(
    decimalSymbol: String,
    largeKeys: Boolean,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    compactHeight: Boolean,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onParenthesis: () -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onClearAll: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = if (compactHeight) 7.dp else 9.dp
    val digitSize = when {
        compactHeight && largeKeys -> 24.sp
        compactHeight -> 21.sp
        largeKeys -> 31.sp
        else -> 26.sp
    }
    val operatorSize = when {
        compactHeight && largeKeys -> 26.sp
        compactHeight -> 22.sp
        largeKeys -> 33.sp
        else -> 28.sp
    }
    val functionSize = when {
        compactHeight && largeKeys -> 20.sp
        compactHeight -> 17.sp
        largeKeys -> 23.sp
        else -> 20.sp
    }

    val cdClear = stringResource(R.string.cd_clear_all)
    val cdParen = stringResource(R.string.cd_parentheses)
    val cdPercent = stringResource(R.string.cd_percent)
    val cdDivide = stringResource(R.string.cd_divide)
    val cdMultiply = stringResource(R.string.cd_multiply)
    val cdSubtract = stringResource(R.string.cd_subtract)
    val cdAdd = stringResource(R.string.cd_add)
    val cdToggleSign = stringResource(R.string.cd_toggle_sign)
    val cdDecimal = stringResource(R.string.cd_decimal)
    val cdEquals = stringResource(R.string.cd_equals)

    // Pre-remember operator and digit lambdas to eliminate allocations on recomposition
    val onDivide = remember(onOperator) { { onOperator(CalculatorEngine.DIVIDE) } }
    val onMultiply = remember(onOperator) { { onOperator(CalculatorEngine.MULTIPLY) } }
    val onSubtract = remember(onOperator) { { onOperator(CalculatorEngine.MINUS) } }
    val onAdd = remember(onOperator) { { onOperator(CalculatorEngine.PLUS) } }
    val onZero = remember(onDigit) { { onDigit('0') } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Row 1: AC  ( )  %  ÷
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalcKeyButton(
                label = "AC",
                kind = KeyKind.CLEAR,
                fontSize = functionSize,
                contentDesc = cdClear,
                testTag = "key_ac",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onClearAll,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = "( )",
                kind = KeyKind.FUNCTION,
                fontSize = functionSize,
                contentDesc = cdParen,
                testTag = "key_paren",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onParenthesis,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = "%",
                kind = KeyKind.FUNCTION,
                fontSize = (functionSize.value + 2f).sp,
                contentDesc = cdPercent,
                testTag = "key_percent",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onPercent,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = "${CalculatorEngine.DIVIDE}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdDivide,
                testTag = "key_div",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onDivide,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 2: 7  8  9  ×
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitRow(
                digits = Row789,
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.MULTIPLY}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdMultiply,
                testTag = "key_mul",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onMultiply,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 3: 4  5  6  −
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitRow(
                digits = Row456,
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.MINUS}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdSubtract,
                testTag = "key_sub",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onSubtract,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 4: 1  2  3  +
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitRow(
                digits = Row123,
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.PLUS}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdAdd,
                testTag = "key_add",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onAdd,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        // Row 5: ±  0  .  =
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalcKeyButton(
                label = "\u00B1",
                kind = KeyKind.DIGIT,
                fontSize = (digitSize.value - 1f).sp,
                contentDesc = cdToggleSign,
                testTag = "key_sign",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onToggleSign,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = "0",
                kind = KeyKind.DIGIT,
                fontSize = digitSize,
                contentDesc = "0",
                testTag = "key_0",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onZero,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = decimalSymbol,
                kind = KeyKind.DIGIT,
                fontSize = (digitSize.value + 2f).sp,
                contentDesc = cdDecimal,
                testTag = "key_dot",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onDecimal,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            CalcKeyButton(
                label = "=",
                kind = KeyKind.EQUALS,
                fontSize = (operatorSize.value + 2f).sp,
                contentDesc = cdEquals,
                testTag = "key_eq",
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                onClick = onEquals,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

private val Row789 = listOf('7', '8', '9')
private val Row456 = listOf('4', '5', '6')
private val Row123 = listOf('1', '2', '3')

@Composable
private fun RowScope.DigitRow(
    digits: List<Char>,
    fontSize: TextUnit,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onDigit: (Char) -> Unit
) {
    digits.forEach { d ->
        val label = remember(d) { d.toString() }
        val tag = remember(d) { "key_$d" }
        val clickAction = remember(onDigit, d) { { onDigit(d) } }
        CalcKeyButton(
            label = label,
            kind = KeyKind.DIGIT,
            fontSize = fontSize,
            contentDesc = label,
            testTag = tag,
            hapticEnabled = hapticEnabled,
            soundEnabled = soundEnabled,
            onClick = clickAction,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalcKeyButton(
    label: String,
    kind: KeyKind,
    fontSize: TextUnit,
    contentDesc: String,
    testTag: String,
    hapticEnabled: Boolean,
    soundEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null
) {
    val palette = LocalCalculatorPalette.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scaleState = animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = KeyPressSpring,
        label = "key_scale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderStroke: BorderStroke?
    val shape = when (kind) {
        KeyKind.EQUALS -> EqualsShape
        KeyKind.OPERATOR -> OperatorShape
        else -> DigitShape
    }

    when (kind) {
        KeyKind.DIGIT -> {
            containerColor = palette.digitBg
            contentColor = palette.digitInk
            borderStroke = remember(palette.keyBorderWidth, palette.keyBorder) {
                BorderStroke(palette.keyBorderWidth, palette.keyBorder)
            }
        }
        KeyKind.FUNCTION -> {
            containerColor = palette.functionBg
            contentColor = palette.functionInk
            borderStroke = if (palette.isHighContrast) {
                remember(palette.keyBorderWidth, palette.keyBorder) {
                    BorderStroke(palette.keyBorderWidth, palette.keyBorder)
                }
            } else null
        }
        KeyKind.CLEAR -> {
            containerColor = palette.clearBg
            contentColor = palette.clearInk
            borderStroke = if (palette.isHighContrast) {
                remember(palette.keyBorderWidth, palette.errorInk) {
                    BorderStroke(palette.keyBorderWidth, palette.errorInk)
                }
            } else null
        }
        KeyKind.OPERATOR -> {
            containerColor = palette.operatorBg
            contentColor = palette.operatorInk
            borderStroke = if (palette.isHighContrast) {
                remember(palette.keyBorderWidth, palette.operatorInk) {
                    BorderStroke(palette.keyBorderWidth, palette.operatorInk)
                }
            } else null
        }
        KeyKind.EQUALS -> {
            containerColor = palette.equalsBg
            contentColor = palette.equalsInk
            borderStroke = null
        }
    }

    val handleClick = remember(view, hapticEnabled, soundEnabled, kind, onClick) {
        {
            performKeyFeedback(
                view = view,
                hapticEnabled = hapticEnabled,
                soundEnabled = soundEnabled,
                isStrong = kind == KeyKind.EQUALS
            )
            onClick()
        }
    }

    val handleLongClick = remember(view, hapticEnabled, soundEnabled, onLongClick) {
        if (onLongClick != null) {
            {
                performKeyFeedback(
                    view = view,
                    hapticEnabled = hapticEnabled,
                    soundEnabled = soundEnabled,
                    isStrong = true
                )
                onLongClick()
            }
        } else null
    }

    Surface(
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = borderStroke,
        tonalElevation = if (kind == KeyKind.DIGIT && !palette.isDark) 1.dp else 0.dp,
        shadowElevation = if (kind == KeyKind.EQUALS && !palette.isHighContrast) 2.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .clip(shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = handleClick,
                onLongClick = handleLongClick
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = when (kind) {
                    KeyKind.EQUALS, KeyKind.OPERATOR, KeyKind.CLEAR -> FontWeight.SemiBold
                    KeyKind.FUNCTION, KeyKind.DIGIT -> FontWeight.Medium
                },
                fontSize = fontSize,
                maxLines = 1,
                softWrap = false,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFeatureSettings = "tnum"
                )
            )
        }
    }
}
