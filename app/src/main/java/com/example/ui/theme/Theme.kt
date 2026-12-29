package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.ThemeMode

@Immutable
data class CalculatorPalette(
    val displaySurface: Color,
    val displayBorder: Color,
    val displayBorderWidth: Dp,
    val digitBg: Color,
    val digitInk: Color,
    val functionBg: Color,
    val functionInk: Color,
    val operatorBg: Color,
    val operatorInk: Color,
    val clearBg: Color,
    val clearInk: Color,
    val equalsBg: Color,
    val equalsInk: Color,
    val keyBorder: Color,
    val keyBorderWidth: Dp,
    val mutedInk: Color,
    val errorInk: Color,
    val isDark: Boolean,
    val isHighContrast: Boolean
)

private val LightCalculatorPalette = CalculatorPalette(
    displaySurface = LightDisplaySurface,
    displayBorder = LightDisplayBorder,
    displayBorderWidth = 1.dp,
    digitBg = LightDigitBg,
    digitInk = LightDigitInk,
    functionBg = LightFunctionBg,
    functionInk = LightFunctionInk,
    operatorBg = LightOperatorBg,
    operatorInk = LightOperatorInk,
    clearBg = LightClearBg,
    clearInk = LightClearInk,
    equalsBg = LightEquals,
    equalsInk = LightOnEquals,
    keyBorder = LightKeyBorder,
    keyBorderWidth = 1.dp,
    mutedInk = LightMutedInk,
    errorInk = LightError,
    isDark = false,
    isHighContrast = false
)

private val DarkCalculatorPalette = CalculatorPalette(
    displaySurface = DarkDisplaySurface,
    displayBorder = DarkDisplayBorder,
    displayBorderWidth = 1.dp,
    digitBg = DarkDigitBg,
    digitInk = DarkDigitInk,
    functionBg = DarkFunctionBg,
    functionInk = DarkFunctionInk,
    operatorBg = DarkOperatorBg,
    operatorInk = DarkOperatorInk,
    clearBg = DarkClearBg,
    clearInk = DarkClearInk,
    equalsBg = DarkEquals,
    equalsInk = DarkOnEquals,
    keyBorder = DarkKeyBorder,
    keyBorderWidth = 1.dp,
    mutedInk = DarkMutedInk,
    errorInk = DarkError,
    isDark = true,
    isHighContrast = false
)

private val HighContrastCalculatorPalette = CalculatorPalette(
    displaySurface = HcDisplaySurface,
    displayBorder = HcDisplayBorder,
    displayBorderWidth = 2.dp,
    digitBg = HcDigitBg,
    digitInk = HcDigitInk,
    functionBg = HcFunctionBg,
    functionInk = HcFunctionInk,
    operatorBg = HcOperatorBg,
    operatorInk = HcOperatorInk,
    clearBg = HcClearBg,
    clearInk = HcClearInk,
    equalsBg = HcEquals,
    equalsInk = HcOnEquals,
    keyBorder = HcKeyBorder,
    keyBorderWidth = 1.5.dp,
    mutedInk = HcMutedInk,
    errorInk = HcError,
    isDark = true,
    isHighContrast = true
)

val LocalCalculatorPalette = staticCompositionLocalOf { LightCalculatorPalette }

private val ClearCalcLightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightOperatorBg,
    onPrimaryContainer = LightOperatorInk,
    secondary = LightEquals,
    onSecondary = LightOnEquals,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedInk,
    outline = LightKeyBorder,
    error = LightError
)

private val ClearCalcDarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkOperatorBg,
    onPrimaryContainer = DarkOperatorInk,
    secondary = DarkEquals,
    onSecondary = DarkOnEquals,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkKeyBorder,
    error = DarkError
)

private val ClearCalcHighContrastScheme = darkColorScheme(
    primary = HcPrimary,
    onPrimary = HcOnPrimary,
    primaryContainer = HcOperatorBg,
    onPrimaryContainer = HcOperatorInk,
    secondary = HcEquals,
    onSecondary = HcOnEquals,
    background = HcBackground,
    onBackground = HcInk,
    surface = HcSurface,
    onSurface = HcInk,
    surfaceVariant = HcSurfaceVariant,
    onSurfaceVariant = HcMutedInk,
    outline = HcKeyBorder,
    error = HcError
)

val ClearCalcShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private fun paletteFromDynamic(scheme: ColorScheme, isDark: Boolean): CalculatorPalette =
    CalculatorPalette(
        displaySurface = scheme.surfaceContainer,
        displayBorder = scheme.outlineVariant,
        displayBorderWidth = 1.dp,
        digitBg = scheme.surfaceContainerLowest.takeIf { !isDark } ?: scheme.surfaceContainerHigh,
        digitInk = scheme.onSurface,
        functionBg = scheme.surfaceContainerHighest,
        functionInk = scheme.onSurface,
        operatorBg = scheme.primaryContainer,
        operatorInk = scheme.onPrimaryContainer,
        clearBg = scheme.errorContainer,
        clearInk = scheme.onErrorContainer,
        equalsBg = scheme.primary,
        equalsInk = scheme.onPrimary,
        keyBorder = scheme.outlineVariant,
        keyBorderWidth = 1.dp,
        mutedInk = scheme.onSurfaceVariant,
        errorInk = scheme.error,
        isDark = isDark,
        isHighContrast = false
    )

@Composable
fun ClearCalcTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.HIGH_CONTRAST -> true
    }

    val context = LocalContext.current
    val supportsDynamic = useDynamicColor &&
        themeMode != ThemeMode.HIGH_CONTRAST &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val colorScheme = when {
        themeMode == ThemeMode.HIGH_CONTRAST -> ClearCalcHighContrastScheme
        supportsDynamic && useDark -> dynamicDarkColorScheme(context)
        supportsDynamic && !useDark -> dynamicLightColorScheme(context)
        useDark -> ClearCalcDarkScheme
        else -> ClearCalcLightScheme
    }

    val calcPalette = when {
        themeMode == ThemeMode.HIGH_CONTRAST -> HighContrastCalculatorPalette
        supportsDynamic -> paletteFromDynamic(colorScheme, useDark)
        useDark -> DarkCalculatorPalette
        else -> LightCalculatorPalette
    }

    CompositionLocalProvider(LocalCalculatorPalette provides calcPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalcTypography,
            shapes = ClearCalcShapes,
            content = content
        )
    }
}
