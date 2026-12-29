package com.example.ui.components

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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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

@Composable
fun MemoryBar(
    hasMemory: Boolean,
    hapticEnabled: Boolean,
    onMemoryAction: (MemoryAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val haptic = LocalHapticFeedback.current

    val items = listOf(
        Triple("MC", R.string.cd_memory_clear, MemoryAction.CLEAR) to "key_mc",
        Triple("MR", R.string.cd_memory_recall, MemoryAction.RECALL) to "key_mr",
        Triple("M+", R.string.cd_memory_add, MemoryAction.ADD) to "key_m_plus",
        Triple("M\u2212", R.string.cd_memory_subtract, MemoryAction.SUBTRACT) to "key_m_minus"
    )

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
            Surface(
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onMemoryAction(action)
                },
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                color = if (enabled) palette.functionBg.copy(alpha = 0.7f) else palette.functionBg.copy(alpha = 0.28f),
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
    val gap = if (compactHeight) 8.dp else 10.dp
    val digitSize = when {
        compactHeight && largeKeys -> 26.sp
        compactHeight -> 22.sp
        largeKeys -> 34.sp
        else -> 28.sp
    }
    val operatorSize = when {
        compactHeight && largeKeys -> 28.sp
        compactHeight -> 24.sp
        largeKeys -> 36.sp
        else -> 30.sp
    }
    val functionSize = when {
        compactHeight && largeKeys -> 21.sp
        compactHeight -> 18.sp
        largeKeys -> 25.sp
        else -> 21.sp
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
                onClick = { onOperator(CalculatorEngine.DIVIDE) },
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
                digits = listOf('7', '8', '9'),
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.MULTIPLY}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdMultiply,
                testTag = "key_mul",
                hapticEnabled = hapticEnabled,
                onClick = { onOperator(CalculatorEngine.MULTIPLY) },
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
                digits = listOf('4', '5', '6'),
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.MINUS}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdSubtract,
                testTag = "key_sub",
                hapticEnabled = hapticEnabled,
                onClick = { onOperator(CalculatorEngine.MINUS) },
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
                digits = listOf('1', '2', '3'),
                fontSize = digitSize,
                hapticEnabled = hapticEnabled,
                onDigit = onDigit
            )
            CalcKeyButton(
                label = "${CalculatorEngine.PLUS}",
                kind = KeyKind.OPERATOR,
                fontSize = operatorSize,
                contentDesc = cdAdd,
                testTag = "key_add",
                hapticEnabled = hapticEnabled,
                onClick = { onOperator(CalculatorEngine.PLUS) },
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
                onClick = { onDigit('0') },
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
                onClick = onEquals,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.DigitRow(
    digits: List<Char>,
    fontSize: TextUnit,
    hapticEnabled: Boolean,
    onDigit: (Char) -> Unit
) {
    digits.forEach { d ->
        CalcKeyButton(
            label = d.toString(),
            kind = KeyKind.DIGIT,
            fontSize = fontSize,
            contentDesc = d.toString(),
            testTag = "key_$d",
            hapticEnabled = hapticEnabled,
            onClick = { onDigit(d) },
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null
) {
    val palette = LocalCalculatorPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "key_scale"
    )

    val containerColor: Color
    val contentColor: Color
    val borderStroke: BorderStroke?
    val shape = if (kind == KeyKind.EQUALS) {
        RoundedCornerShape(26.dp)
    } else if (kind == KeyKind.OPERATOR) {
        RoundedCornerShape(24.dp)
    } else {
        RoundedCornerShape(22.dp)
    }

    when (kind) {
        KeyKind.DIGIT -> {
            containerColor = palette.digitBg
            contentColor = palette.digitInk
            borderStroke = BorderStroke(palette.keyBorderWidth, palette.keyBorder)
        }
        KeyKind.FUNCTION -> {
            containerColor = palette.functionBg
            contentColor = palette.functionInk
            borderStroke = if (palette.isHighContrast) {
                BorderStroke(palette.keyBorderWidth, palette.keyBorder)
            } else null
        }
        KeyKind.CLEAR -> {
            containerColor = palette.clearBg
            contentColor = palette.clearInk
            borderStroke = if (palette.isHighContrast) {
                BorderStroke(palette.keyBorderWidth, palette.errorInk)
            } else null
        }
        KeyKind.OPERATOR -> {
            containerColor = palette.operatorBg
            contentColor = palette.operatorInk
            borderStroke = if (palette.isHighContrast) {
                BorderStroke(palette.keyBorderWidth, palette.operatorInk)
            } else null
        }
        KeyKind.EQUALS -> {
            containerColor = palette.equalsBg
            contentColor = palette.equalsInk
            borderStroke = null
        }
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
            .scale(scale)
            .clip(shape)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = {
                    if (hapticEnabled) {
                        val feedback = if (kind == KeyKind.EQUALS) {
                            HapticFeedbackType.LongPress
                        } else {
                            HapticFeedbackType.TextHandleMove
                        }
                        haptic.performHapticFeedback(feedback)
                    }
                    onClick()
                },
                onLongClick = if (onLongClick != null) {
                    {
                        if (hapticEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onLongClick()
                    }
                } else null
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
                    KeyKind.FUNCTION -> FontWeight.Medium
                    KeyKind.DIGIT -> FontWeight.Medium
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
