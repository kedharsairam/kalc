package com.kraft.calculator.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.kraft.calculator.BuildConfig
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale

/**
 * Settings type, lifted out of the composables: Kalc's font on every line and sizes only from
 * the shared scale. Numeric values use tabular figures so a changing precision does not jitter.
 */
private object SettingsType {
    val LargeTitle = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = KraftTypeScale.LargeTitle,
    )
    val SectionHeader = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Caption1,
        letterSpacing = KraftTypeScale.LabelSpacing,
    )
    val RowTitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body)
    val RowSubtitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val RowValue = TextStyle(
        fontFamily = KalcFontFamily,
        fontSize = KraftTypeScale.Body,
        fontFeatureSettings = "tnum",
    )
}

/**
 * Apple Settings in structure: a real Back button, a large title, grouped inset cards with
 * hairline dividers that stop at the text, neutral controls, and About at the bottom.
 * Appearance follows the system — there is no theme picker. Every entrance and press is
 * shared-spec motion and collapses under Reduce Motion.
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
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current

    AnimatedContent(
        targetState = Unit,
        transitionSpec = {
            KalcDesign.pushEnter(reduceMotion) togetherWith KalcDesign.pushExit(reduceMotion)
        },
        modifier = modifier,
        label = "settings screen",
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KraftSpacing.Spacing16)
                .padding(bottom = KraftSpacing.Spacing24),
        ) {
            SettingsBack(
                onBack = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
                colors = colors,
                reduceMotion = reduceMotion,
            )
            Text(
                text = "Settings",
                style = SettingsType.LargeTitle,
                color = colors.textPrimary,
                modifier = Modifier.padding(
                    start = KraftSpacing.Spacing20,
                    end = KraftSpacing.Spacing20,
                    top = KraftSpacing.Spacing8,
                    bottom = KraftSpacing.Spacing16,
                ),
            )

            EntranceOnce(reduceMotion = reduceMotion) {
                SettingsSectionHeader("Feedback", colors)
                SettingsGroup(colors) {
                    SettingsSwitchRow(
                        title = "Vibration",
                        subtitle = "Haptic feedback on button press",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = { viewModel.setVibration(it) },
                        colors = colors,
                        reduceMotion = reduceMotion,
                    )
                }
            }

            EntranceOnce(reduceMotion = reduceMotion) {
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
                        value = if (settings.historySize == 0) {
                            "Disabled"
                        } else {
                            settings.historySize.toString()
                        },
                        valueFloat = settings.historySize.toFloat(),
                        range = 0f..200f,
                        steps = 19,
                        onChange = { viewModel.setHistorySize(it.toInt()) },
                        description = "History size ${settings.historySize}",
                        colors = colors,
                    )
                }
            }

            EntranceOnce(reduceMotion = reduceMotion) {
                SettingsSectionHeader("About", colors)
                SettingsGroup(colors) {
                    SettingsInfoRow("Kalc", "Private calculator — no ads, no trackers", colors)
                    SettingsInsetDivider(colors)
                    SettingsInfoRow(
                        "Version",
                        "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        colors,
                    )
                    SettingsInsetDivider(colors)
                    SettingsInfoRow("Developer", "Kedhar Sairam", colors)
                    SettingsInsetDivider(colors)
                    SettingsInfoRow("License", "MIT — open source", colors)
                    SettingsInsetDivider(colors)
                    SettingsInfoRow("Source code", "github.com/kedharsairam/kalc", colors)
                }
            }
        }
    }
}

/** Plays a group entrance once; it is a fade only when Reduce Motion is on. */
@Composable
private fun EntranceOnce(reduceMotion: Boolean, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(visible = visible, enter = KalcDesign.rowEnter(reduceMotion)) {
        content()
    }
}

/** Shared press feedback: a subtle dip toward [KalcDesign.SheetPressScale], snapped when needed. */
@Composable
private fun rememberRowPressModifier(
    interactionSource: MutableInteractionSource,
    reduceMotion: Boolean,
): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "settings row press",
    )
}

@Composable
private fun pressLayer(scale: State<Float>): Modifier = Modifier.graphicsLayer {
    scaleX = scale.value
    scaleY = scale.value
}

@Composable
private fun SettingsBack(
    onBack: () -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberRowPressModifier(interactionSource, reduceMotion)
    IconButton(
        onClick = onBack,
        modifier = Modifier
            .size(KraftSpacing.TouchTarget)
            .padding(start = KraftSpacing.Spacing4)
            .then(pressLayer(scale))
            .semantics { contentDescription = "Back" },
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Back",
            tint = colors.accentBlue,
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String, colors: ThemeColors) {
    Text(
        text = title,
        style = SettingsType.SectionHeader,
        color = colors.textTertiary,
        modifier = Modifier.padding(
            start = KraftSpacing.Spacing20,
            end = KraftSpacing.Spacing20,
            top = KraftSpacing.Spacing16,
            bottom = KraftSpacing.Spacing8,
        ),
    )
}

@Composable
private fun SettingsGroup(colors: ThemeColors, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KalcDesign.Card)
            .background(colors.surface)
            .border(KraftSpacing.BorderWidth, colors.separator.copy(alpha = 0.5f), KalcDesign.Card),
        content = content,
    )
}

/** Inset divider: the line starts at the title, never at the card edge. */
@Composable
private fun SettingsInsetDivider(colors: ThemeColors) {
    HorizontalDivider(
        thickness = KraftSpacing.BorderWidth,
        color = colors.separator.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing16),
    )
}

@Composable
private fun SettingsInfoRow(title: String, subtitle: String, colors: ThemeColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.Spacing56)
            .padding(
                horizontal = KraftSpacing.Spacing16,
                vertical = KraftSpacing.Spacing8,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(text = subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = rememberRowPressModifier(interactionSource, reduceMotion)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.Spacing56)
            .then(pressLayer(scale))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onClickLabel = "Toggle $title",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                },
            )
            .semantics { contentDescription = title },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = KraftSpacing.Spacing16,
                    vertical = KraftSpacing.Spacing8,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = SettingsType.RowTitle, color = colors.textPrimary)
                Text(text = subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
            }
            Spacer(Modifier.width(KraftSpacing.Spacing12))
            Switch(
                checked = checked,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accentBlue,
                    uncheckedThumbColor = colors.onAccent,
                    uncheckedTrackColor = colors.surfaceTertiary,
                ),
            )
        }
    }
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
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = KraftSpacing.Spacing16,
                vertical = KraftSpacing.Spacing12,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(text = value, style = SettingsType.RowValue, color = colors.textTertiary)
        }
        Spacer(Modifier.height(KraftSpacing.Spacing4))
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
            onValueChangeFinished = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            modifier = Modifier
                .heightIn(min = KraftSpacing.TouchTarget)
                .semantics { contentDescription = description },
        )
    }
}
