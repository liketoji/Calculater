package com.example.domain

import androidx.compose.runtime.Immutable
import java.math.BigDecimal

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    HIGH_CONTRAST
}

enum class HandednessMode {
    CENTERED,
    LEFT_HANDED,
    RIGHT_HANDED
}

enum class NumberFormatStyle(
    val groupingSeparator: Char?,
    val decimalSeparator: Char
) {
    US_COMMA_DOT(',', '.'),
    SPACE_DOT(' ', '.'),
    EU_DOT_COMMA('.', ','),
    PLAIN(null, '.')
}

enum class DecimalPrecision(val maxFractionDigits: Int?) {
    AUTO(null),
    TWO(2),
    FOUR(4),
    EIGHT(8)
}

@Immutable
data class CalculatorPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val hapticFeedback: Boolean = true,
    val soundEffects: Boolean = true,
    val largeKeys: Boolean = false,
    val showMemoryRow: Boolean = false,
    val keepScreenOn: Boolean = false,
    val handednessMode: HandednessMode = HandednessMode.CENTERED,
    val numberFormat: NumberFormatStyle = NumberFormatStyle.US_COMMA_DOT,
    val decimalPrecision: DecimalPrecision = DecimalPrecision.AUTO
)

@Immutable
data class HistoryItem(
    val id: Long,
    val expression: String,
    val rawResult: String,
    val timestampMillis: Long
)

enum class CalcErrorType {
    DIVIDE_BY_ZERO,
    OVERFLOW,
    INVALID,
    SYNTAX
}

sealed interface EvalResult {
    data class Success(val value: BigDecimal, val rawString: String) : EvalResult
    data class Error(val type: CalcErrorType) : EvalResult
}

enum class MemoryAction {
    CLEAR,
    RECALL,
    ADD,
    SUBTRACT
}
