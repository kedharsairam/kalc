package com.kraft.calculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.kraft.calculator.BuildConfig
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftIconSize
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import kotlin.math.roundToInt

/** Settings typography: Kalc's face on every line, all sizes from the shared scale. */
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
    val IdentityName = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = KraftTypeScale.Title2,
    )
    val IdentityTagline = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val IdentityGlyph = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = KraftTypeScale.Title1,
    )
    val Footer = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Caption1)
}

/**
 * A real Apple Settings screen: app identity, uppercase grouped sections with icon badges and
 * disclosure chevrons, a neutral switch, and thin dot-free sliders. Appearance follows the
 * system. Motion is shared-spec and collapses under Reduce Motion.
 */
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = KraftSpacing.Spacing16)
            .padding(bottom = KraftSpacing.Spacing32),
    ) {
        Row(
            modifier = Modifier.height(KraftSpacing.Spacing56),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
                modifier = Modifier.size(KraftSpacing.TouchTarget),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textSecondary,
                )
            }
        }
        Text(
            text = "Settings",
            style = SettingsType.LargeTitle,
            color = colors.textPrimary,
            modifier = Modifier.padding(
                start = KraftSpacing.Spacing4,
                bottom = KraftSpacing.Spacing16,
            ),
        )

        IdentityCard(colors)

        SettingsSectionHeader("FEEDBACK", colors)
        SettingsGroup(colors) {
            SettingsSwitchRow(
                title = "Vibration",
                subtitle = "Haptic feedback on button press",
                icon = Icons.Outlined.Vibration,
                checked = settings.vibrationEnabled,
                onCheckedChange = { viewModel.setVibration(it) },
                colors = colors,
                reduceMotion = reduceMotion,
            )
        }

        SettingsSectionHeader("CALCULATION", colors)
        SettingsGroup(colors) {
            SettingsSliderRow(
                title = "Decimal precision",
                icon = Icons.Outlined.Numbers,
                value = settings.decimalPrecision.toString(),
                valueFloat = settings.decimalPrecision.toFloat(),
                range = 2f..15f,
                onChange = { viewModel.setPrecision(it) },
                description = "Decimal precision ${settings.decimalPrecision}",
                colors = colors,
            )
            SettingsInsetDivider(colors)
            SettingsSliderRow(
                title = "History size",
                icon = Icons.Outlined.History,
                value = if (settings.historySize == 0) "Off" else settings.historySize.toString(),
                valueFloat = settings.historySize.toFloat(),
                range = 0f..200f,
                onChange = { viewModel.setHistorySize(it) },
                description = "History size ${settings.historySize}",
                colors = colors,
            )
        }

        SettingsSectionHeader("ABOUT", colors)
        SettingsGroup(colors) {
            SettingsInfoRow("Kalc", "Private calculator — no ads, no trackers", Icons.Outlined.Info, colors)
            SettingsInsetDivider(colors)
            SettingsInfoRow(
                "Version",
                "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                Icons.Outlined.Info,
                colors,
            )
            SettingsInsetDivider(colors)
            SettingsInfoRow("Developer", "Kedhar Sairam", Icons.Outlined.Person, colors)
            SettingsInsetDivider(colors)
            SettingsInfoRow("License", "MIT — open source", Icons.Outlined.Gavel, colors)
            SettingsInsetDivider(colors)
            SettingsInfoRow("Source code", "github.com/kedharsairam/kalc", Icons.Outlined.Code, colors)
        }

        Text(
            text = "Kalc ${BuildConfig.VERSION_NAME} · Built with care",
            style = SettingsType.Footer,
            color = colors.textTertiary,
            modifier = Modifier.padding(top = KraftSpacing.Spacing24, start = KraftSpacing.Spacing4),
        )
    }
}

/** The screen's point of view: an app glyph, its name, its promise and its version. */
@Composable
private fun IdentityCard(colors: ThemeColors) {
    // The navigation transition already animates the screen in; the card stays static here.
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KalcDesign.Card)
            .background(colors.surface)
            .border(KraftSpacing.BorderWidth, colors.separator.copy(alpha = 0.5f), KalcDesign.Card)
            .padding(KraftSpacing.Spacing16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(KraftSpacing.Spacing56)
                .clip(KalcDesign.Card)
                .background(colors.accentOrange),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "=", style = SettingsType.IdentityGlyph, color = colors.onAccent)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing16))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Kalc", style = SettingsType.IdentityName, color = colors.textPrimary)
            Text(
                text = "Private calculator — no ads, no trackers",
                style = SettingsType.IdentityTagline,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, colors: ThemeColors) {
    Text(
        text = title,
        style = SettingsType.SectionHeader,
        color = colors.textTertiary,
        modifier = Modifier.padding(
            start = KraftSpacing.Spacing4,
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

@Composable
private fun SettingsInsetDivider(colors: ThemeColors) {
    HorizontalDivider(
        thickness = KraftSpacing.BorderWidth,
        color = colors.separator.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing16),
    )
}

@Composable
private fun IconBadge(icon: ImageVector, colors: ThemeColors) {
    Box(
        modifier = Modifier
            .size(KraftSpacing.Spacing32)
            .clip(KalcDesign.Control)
            .background(colors.surfaceTertiary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(KraftIconSize.Small),
        )
    }
}

@Composable
private fun SettingsInfoRow(title: String, subtitle: String, icon: ImageVector, colors: ThemeColors) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.Spacing64)
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, colors)
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(text = subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(KraftIconSize.Medium),
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "row press",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.Spacing64)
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
            .semantics { contentDescription = title }
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, colors)
            Spacer(Modifier.width(KraftSpacing.Spacing12))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = SettingsType.RowTitle, color = colors.textPrimary)
                Text(text = subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(it)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accentOrange,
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
    icon: ImageVector,
    value: String,
    valueFloat: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Int) -> Unit,
    description: String,
    colors: ThemeColors,
) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, colors)
            Spacer(Modifier.width(KraftSpacing.Spacing12))
            Text(
                text = title,
                style = SettingsType.RowTitle,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(KalcDesign.Control)
                    .background(colors.surfaceTertiary)
                    .padding(horizontal = KraftSpacing.Spacing8, vertical = KraftSpacing.Spacing4),
            ) {
                Text(text = value, style = SettingsType.RowValue, color = colors.textSecondary)
            }
        }
        Spacer(Modifier.height(KraftSpacing.Spacing8))
        Slider(
            value = valueFloat,
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = range,
            steps = 0,
            colors = SliderDefaults.colors(
                thumbColor = colors.accentOrange,
                activeTrackColor = colors.accentOrange,
                inactiveTrackColor = colors.surfaceTertiary,
            ),
            onValueChangeFinished = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = KraftSpacing.TouchTarget)
                .semantics { contentDescription = description },
        )
    }
}
