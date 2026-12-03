package com.kraft.calculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing

/**
 * Apple-style Settings: grouped inset cards on the system grouped background,
 * plain rows, neutral switches and sliders. The theme picker is gone — appearance
 * follows the system; AppTheme data remains compatible but is never edited here.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
) {
    val settings by viewModel.settings.collectAsState(initial = AppSettings())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    navigationIconContentColor = colors.textSecondary,
                ),
            )
        },
        containerColor = colors.background,
        modifier = modifier,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KraftSpacing.Spacing16),
            verticalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
        ) {
            SettingsSectionHeader("Feedback", colors)
            SettingsGroup(colors) {
                SettingsSwitch(
                    title = "Vibration",
                    subtitle = "Haptic feedback on button press",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { viewModel.setVibration(it) },
                    colors = colors,
                )
            }

            SettingsSectionHeader("Calculation", colors)
            SettingsGroup(colors) {
                SettingsSliderRow(
                    title = "Decimal precision",
                    value = settings.decimalPrecision.toString(),
                    valueFloat = settings.decimalPrecision.toFloat(),
                    range = 2f..15f,
                    steps = 12,
                    onChange = { viewModel.setPrecision(it.toInt()) },
                    description = "Decimal precision ${settings.decimalPrecision}",
                    colors = colors,
                )
                SettingsInsetDivider(colors)
                SettingsSliderRow(
                    title = "History size",
                    value = if (settings.historySize == 0) "Disabled" else settings.historySize.toString(),
                    valueFloat = settings.historySize.toFloat(),
                    range = 0f..200f,
                    steps = 19,
                    onChange = { viewModel.setHistorySize(it.toInt()) },
                    description = "History size ${settings.historySize}",
                    colors = colors,
                )
            }

            SettingsSectionHeader("About", colors)
            SettingsGroup(colors) {
                SettingsInfoRow("Kalc", "Private calculator — no ads, no trackers", colors)
                SettingsInsetDivider(colors)
                SettingsInfoRow(
                    "Version",
                    "${com.kraft.calculator.BuildConfig.VERSION_NAME} (${com.kraft.calculator.BuildConfig.VERSION_CODE})",
                    colors,
                )
                SettingsInsetDivider(colors)
                SettingsInfoRow("Developer", "Kedhar Sairam", colors)
                SettingsInsetDivider(colors)
                SettingsInfoRow("License", "MIT — open source", colors)
                SettingsInsetDivider(colors)
                SettingsInfoRow("Source code", "github.com/kedharsairam/kalc", colors)
            }
            Spacer(Modifier.height(KraftSpacing.Spacing24))
        }
    }
}

/** Muted section header above each inset card. */
@Composable
private fun SettingsSectionHeader(title: String, colors: ThemeColors) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = colors.textTertiary,
        modifier = Modifier.padding(
            start = KraftSpacing.Spacing16,
            end = KraftSpacing.Spacing16,
            top = KraftSpacing.Spacing12,
            bottom = KraftSpacing.Spacing4,
        ),
    )
}

/** Grouped card: system surface, 16dp radius, hairline separator outline. */
@Composable
private fun SettingsGroup(colors: ThemeColors, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(KraftRadius.Medium))
            .background(colors.surface)
            .border(
                width = KraftSpacing.BorderWidth,
                color = colors.separator.copy(alpha = 0.55f),
                shape = RoundedCornerShape(KraftRadius.Medium),
            ),
    ) {
        content()
    }
}

/** Inset divider between grouped rows — never full-bleed. */
@Composable
private fun SettingsInsetDivider(colors: ThemeColors) {
    HorizontalDivider(
        color = colors.separator.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing16),
    )
}

@Composable
private fun SettingsInfoRow(title: String, subtitle: String, colors: ThemeColors) {
    ListItem(
        headlineContent = { Text(title, color = colors.textPrimary) },
        supportingContent = { Text(subtitle, color = colors.textSecondary) },
        colors = ListItemDefaults.colors(containerColor = colors.surface),
        modifier = Modifier.heightIn(min = KraftSpacing.Spacing56),
    )
}

@Composable
private fun SettingsSliderRow(
    title: String,
    value: String,
    valueFloat: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit,
    description: String,
    colors: ThemeColors,
) {
    Column(
        modifier = Modifier.padding(
            start = KraftSpacing.Spacing16,
            end = KraftSpacing.Spacing16,
            top = KraftSpacing.Spacing12,
            bottom = KraftSpacing.Spacing8,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = colors.textTertiary)
        }
        Slider(
            value = valueFloat,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = colors.accentBlue,
                activeTrackColor = colors.accentBlue,
                inactiveTrackColor = colors.surfaceTertiary,
            ),
            modifier = Modifier.semantics { contentDescription = description },
        )
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    colors: ThemeColors,
) {
    val haptics = LocalHapticFeedback.current
    ListItem(
        headlineContent = { Text(title, color = colors.textPrimary) },
        supportingContent = { Text(subtitle, color = colors.textSecondary) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.accentBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = colors.surfaceTertiary,
                ),
            )
        },
        colors = ListItemDefaults.colors(containerColor = colors.surface),
        modifier = Modifier
            .heightIn(min = KraftSpacing.Spacing56)
            .clickable(
                role = Role.Switch,
                onClickLabel = "Toggle $title",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                },
            ),
    )
}
