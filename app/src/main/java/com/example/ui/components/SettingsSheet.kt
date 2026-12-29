package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.domain.CalculatorPreferences
import com.example.domain.DecimalPrecision
import com.example.domain.HandednessMode
import com.example.domain.NumberFormatStyle
import com.example.domain.ThemeMode
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun SettingsSheetContent(
    preferences: CalculatorPreferences,
    onClose: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHandednessChange: (HandednessMode) -> Unit,
    onHapticChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onLargeKeysChange: (Boolean) -> Unit,
    onMemoryRowChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onNumberFormatChange: (NumberFormatStyle) -> Unit,
    onPrecisionChange: (DecimalPrecision) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            val closeCd = stringResource(R.string.cd_close)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .semantics { contentDescription = closeCd }
                    .testTag("settings_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section: Appearance
        SettingsSectionHeader(text = stringResource(R.string.settings_section_appearance))
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeOptionCard(
                label = stringResource(R.string.theme_system),
                icon = Icons.Rounded.BrightnessAuto,
                selected = preferences.themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                testTag = "theme_system",
                modifier = Modifier.weight(1f)
            )
            ThemeOptionCard(
                label = stringResource(R.string.theme_light),
                icon = Icons.Rounded.LightMode,
                selected = preferences.themeMode == ThemeMode.LIGHT,
                onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                testTag = "theme_light",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeOptionCard(
                label = stringResource(R.string.theme_dark),
                icon = Icons.Rounded.DarkMode,
                selected = preferences.themeMode == ThemeMode.DARK,
                onClick = { onThemeModeChange(ThemeMode.DARK) },
                testTag = "theme_dark",
                modifier = Modifier.weight(1f)
            )
            ThemeOptionCard(
                label = stringResource(R.string.theme_high_contrast),
                icon = Icons.Rounded.Contrast,
                selected = preferences.themeMode == ThemeMode.HIGH_CONTRAST,
                onClick = { onThemeModeChange(ThemeMode.HIGH_CONTRAST) },
                testTag = "theme_high_contrast",
                modifier = Modifier.weight(1f)
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && preferences.themeMode != ThemeMode.HIGH_CONTRAST) {
            Spacer(modifier = Modifier.height(10.dp))
            SettingsToggleRow(
                title = stringResource(R.string.settings_dynamic_color),
                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                checked = preferences.useDynamicColor,
                onCheckedChange = onDynamicColorChange,
                testTag = "toggle_dynamic_color"
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = palette.keyBorder)
        Spacer(modifier = Modifier.height(18.dp))

        // Section: One-Handed Reach
        SettingsSectionHeader(text = stringResource(R.string.settings_section_reachability))
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PillOptionButton(
                label = stringResource(R.string.handedness_left),
                selected = preferences.handednessMode == HandednessMode.LEFT_HANDED,
                useMonoNumbers = false,
                onClick = { onHandednessChange(HandednessMode.LEFT_HANDED) },
                testTag = "handedness_left",
                modifier = Modifier.weight(1f)
            )
            PillOptionButton(
                label = stringResource(R.string.handedness_centered),
                selected = preferences.handednessMode == HandednessMode.CENTERED,
                useMonoNumbers = false,
                onClick = { onHandednessChange(HandednessMode.CENTERED) },
                testTag = "handedness_centered",
                modifier = Modifier.weight(1f)
            )
            PillOptionButton(
                label = stringResource(R.string.handedness_right),
                selected = preferences.handednessMode == HandednessMode.RIGHT_HANDED,
                useMonoNumbers = false,
                onClick = { onHandednessChange(HandednessMode.RIGHT_HANDED) },
                testTag = "handedness_right",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = palette.keyBorder)
        Spacer(modifier = Modifier.height(18.dp))

        // Section: Ergonomics
        SettingsSectionHeader(text = stringResource(R.string.settings_section_ergonomics))
        Spacer(modifier = Modifier.height(6.dp))

        SettingsToggleRow(
            title = stringResource(R.string.settings_large_keys),
            subtitle = stringResource(R.string.settings_large_keys_desc),
            checked = preferences.largeKeys,
            onCheckedChange = onLargeKeysChange,
            testTag = "toggle_large_keys"
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_haptic),
            subtitle = stringResource(R.string.settings_haptic_desc),
            checked = preferences.hapticFeedback,
            onCheckedChange = onHapticChange,
            testTag = "toggle_haptic"
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_sound),
            subtitle = stringResource(R.string.settings_sound_desc),
            checked = preferences.soundEffects,
            onCheckedChange = onSoundChange,
            testTag = "toggle_sound"
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_memory_row),
            subtitle = stringResource(R.string.settings_memory_row_desc),
            checked = preferences.showMemoryRow,
            onCheckedChange = onMemoryRowChange,
            testTag = "toggle_memory_row"
        )
        SettingsToggleRow(
            title = stringResource(R.string.settings_keep_screen_on),
            subtitle = stringResource(R.string.settings_keep_screen_on_desc),
            checked = preferences.keepScreenOn,
            onCheckedChange = onKeepScreenOnChange,
            testTag = "toggle_keep_screen_on"
        )

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = palette.keyBorder)
        Spacer(modifier = Modifier.height(18.dp))

        // Section: Number Format
        SettingsSectionHeader(text = stringResource(R.string.settings_section_numbers))
        Spacer(modifier = Modifier.height(10.dp))

        val formats = listOf(
            NumberFormatStyle.US_COMMA_DOT to stringResource(R.string.format_us),
            NumberFormatStyle.SPACE_DOT to stringResource(R.string.format_space),
            NumberFormatStyle.EU_DOT_COMMA to stringResource(R.string.format_eu),
            NumberFormatStyle.PLAIN to stringResource(R.string.format_plain)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            formats.take(2).forEach { (style, label) ->
                PillOptionButton(
                    label = label,
                    selected = preferences.numberFormat == style,
                    useMonoNumbers = true,
                    onClick = { onNumberFormatChange(style) },
                    testTag = "format_${style.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            formats.drop(2).forEach { (style, label) ->
                PillOptionButton(
                    label = label,
                    selected = preferences.numberFormat == style,
                    useMonoNumbers = true,
                    onClick = { onNumberFormatChange(style) },
                    testTag = "format_${style.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.settings_precision_label),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        val precisions = listOf(
            DecimalPrecision.AUTO to stringResource(R.string.precision_auto),
            DecimalPrecision.TWO to stringResource(R.string.precision_2),
            DecimalPrecision.FOUR to stringResource(R.string.precision_4),
            DecimalPrecision.EIGHT to stringResource(R.string.precision_8)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            precisions.forEach { (prec, label) ->
                PillOptionButton(
                    label = label,
                    selected = preferences.decimalPrecision == prec,
                    useMonoNumbers = prec != DecimalPrecision.AUTO,
                    onClick = { onPrecisionChange(prec) },
                    testTag = "precision_${prec.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = palette.keyBorder)
        Spacer(modifier = Modifier.height(18.dp))

        // About ClearCalc Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.displaySurface,
            border = BorderStroke(palette.displayBorderWidth, palette.displayBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = palette.operatorInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.settings_section_about),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.about_github_note),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.operatorInk
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.titleSmall.copy(
            letterSpacing = 0.8.sp,
            fontSize = 12.sp
        ),
        color = LocalCalculatorPalette.current.operatorInk
    )
}

@Composable
private fun ThemeOptionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val bg = if (selected) palette.operatorBg else palette.digitBg
    val fg = if (selected) palette.operatorInk else MaterialTheme.colorScheme.onBackground
    val border = if (selected) {
        BorderStroke(1.5.dp, palette.operatorInk)
    } else {
        BorderStroke(palette.keyBorderWidth, palette.keyBorder)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = border,
        modifier = modifier
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PillOptionButton(
    label: String,
    selected: Boolean,
    useMonoNumbers: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalCalculatorPalette.current
    val bg = if (selected) palette.operatorBg else palette.digitBg
    val fg = if (selected) palette.operatorInk else MaterialTheme.colorScheme.onBackground
    val border = if (selected) {
        BorderStroke(1.5.dp, palette.operatorInk)
    } else {
        BorderStroke(palette.keyBorderWidth, palette.keyBorder)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = border,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = if (useMonoNumbers) SpaceGroteskFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalCalculatorPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp, horizontal = 2.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.mutedInk
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
