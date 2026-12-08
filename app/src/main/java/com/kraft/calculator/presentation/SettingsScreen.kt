package com.kraft.calculator.presentation

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import com.kraft.calculator.BuildConfig
import com.kraft.calculator.R
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.data.AppTheme
import com.kraft.calculator.domain.ConverterCategory
import com.kraft.calculator.domain.AppUpdateInfo
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcMetrics
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftIconSize
import com.kraft.ui.tokens.KraftTypeScale
import kotlinx.coroutines.delay
import java.security.MessageDigest

private object SettingsType {
    val SectionHeader = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Caption1,
        letterSpacing = KraftTypeScale.LabelSpacing,
    )
    val RowTitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body)
    val RowSubtitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val Footer = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Caption1)
}

/** Settings root: a short list of groups plus Support and About. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
    onPrivacy: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
) {
    val settings by viewModel.settings.collectAsState(initial = AppSettings())
    var subScreen by remember { mutableStateOf<String?>(null) }

    when (subScreen) {
        "calculator" -> CalculatorSettings(viewModel, settings, colors) { subScreen = null }
        "converter" -> ConverterSettings(viewModel, settings, colors) { subScreen = null }
        "general" -> GeneralSettings(viewModel, settings, colors) { subScreen = null }
        "history" -> HistorySettings(viewModel, settings, colors) { subScreen = null }
        else -> SettingsRoot(
            modifier = modifier,
            viewModel = viewModel,
            settings = settings,
            onBack = onBack,
            onPrivacy = onPrivacy,
            colors = colors,
            onOpen = { subScreen = it },
        )
    }
}

@Composable
private fun SettingsRoot(
    modifier: Modifier,
    viewModel: CalculatorViewModel,
    settings: AppSettings,
    onBack: () -> Unit,
    onPrivacy: () -> Unit,
    colors: ThemeColors,
    onOpen: (String) -> Unit,
) {
    val context = LocalContext.current
    fun openUrl(url: String) = context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    var confirmReset by remember { mutableStateOf(false) }
    var expectedChecksum by remember { mutableStateOf("") }
    var verifyMessage by remember { mutableStateOf("") }
    val verifyLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val actual = sha256Of(context, uri)
            verifyMessage = when {
                expectedChecksum.isBlank() -> "No checksum published for this release"
                actual == null -> "Could not read the selected file"
                actual.equals(expectedChecksum, ignoreCase = true) -> "Checksum matches"
                else -> "Checksum does not match"
            }
        }
    }

    SettingsScaffold("Settings", onBack, colors, modifier) {
        SettingsSectionHeader("APPEARANCE", colors)
        SettingsGroup(colors) {
            ThemePills(settings.theme, colors) { viewModel.setTheme(it) }
        }

        SettingsSectionHeader("PREFERENCES", colors)
        SettingsGroup(colors) {
            SettingsNavRow("Calculator", "Precision, format, input", Icons.Outlined.Calculate, colors) { onOpen("calculator") }
            SettingsInsetDivider(colors)
            SettingsNavRow("Unit converter", "Sorting, favourites, rates", Icons.Outlined.SwapHoriz, colors) { onOpen("converter") }
            SettingsInsetDivider(colors)
            SettingsNavRow("General", "Startup, display, haptics", Icons.Outlined.Tune, colors) { onOpen("general") }
            SettingsInsetDivider(colors)
            SettingsNavRow("History", "Saved calculations", Icons.Outlined.History, colors) { onOpen("history") }
        }

        SettingsSectionHeader("SUPPORT", colors)
        SettingsGroup(colors) {
            Column(Modifier.fillMaxWidth().padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12)) {
                Text("If you enjoy Kalc, buy me a coffee:", style = SettingsType.RowSubtitle, color = colors.textSecondary)
                BmcCard(colors) { openUrl("https://buymeacoffee.com/kedhartech") }
            }
        }

        SettingsSectionHeader("ABOUT", colors)
        SettingsGroup(colors) {
            DeveloperRow(colors)
            SettingsInsetDivider(colors)
            SettingsInfoRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", colors)
            SettingsInsetDivider(colors)
            SettingsNavRow(
                "Check for updates",
                when {
                    viewModel.updateChecking -> "Checking..."
                    viewModel.updateAvailable != null -> "Update available"
                    viewModel.updateMessage.isNotBlank() -> viewModel.updateMessage
                    else -> "Check GitHub for a newer version"
                },
                Icons.Outlined.SystemUpdate, colors,
            ) { viewModel.checkForUpdates() }
            SettingsInsetDivider(colors)
            SettingsNavRow("Privacy policy", "What Kalc does with your data", Icons.Outlined.Shield, colors, onPrivacy)
            SettingsInsetDivider(colors)
            SettingsNavRow("Source code", "github.com/kedharsairam/kalc", Icons.Outlined.Code, colors) {
                openUrl("https://github.com/kedharsairam/kalc")
            }
            SettingsInsetDivider(colors)
            SettingsNavRow("Open-source licences", "MIT licence and dependencies", Icons.Outlined.Gavel, colors) {
                openUrl("https://github.com/kedharsairam/kalc/blob/master/LICENSE")
            }
            SettingsInsetDivider(colors)
            SettingsNavRow("Reset settings", "Restore all preferences", Icons.Outlined.Restore, colors) { confirmReset = true }
        }

        Text(
            "Kalc ${BuildConfig.VERSION_NAME}",
            style = SettingsType.Footer,
            color = colors.textTertiary,
            modifier = Modifier.padding(top = KraftSpacing.Spacing24, start = KraftSpacing.Spacing4),
        )
    }

    val update = viewModel.updateAvailable
    if (update != null) {
        KalcUpdateDialog(
            info = update,
            verifyMessage = verifyMessage,
            colors = colors,
            onDownload = { openUrl(update.apkUrl); viewModel.dismissUpdate() },
            onVerify = {
                expectedChecksum = update.checksum
                verifyMessage = ""
                verifyLauncher.launch(arrayOf("*/*"))
            },
            onDismiss = { viewModel.dismissUpdate() },
        )
    }

    if (confirmReset) {
        KalcConfirmDialog(
            title = "Reset settings?",
            body = "Theme, precision, history size, and input preferences return to defaults.",
            confirmLabel = "Reset",
            colors = colors,
            onConfirm = { viewModel.resetSettings(); confirmReset = false },
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
private fun CalculatorSettings(
    vm: CalculatorViewModel,
    s: AppSettings,
    colors: ThemeColors,
    onBack: () -> Unit,
) = SettingsScaffold("Calculator", onBack, colors) {
    SettingsSectionHeader("DISPLAY", colors)
    SettingsGroup(colors) {
        SettingsSliderRow("Decimal precision", Icons.Outlined.Numbers, s.decimalPrecision.toString(),
            s.decimalPrecision.toFloat(), 2f..15f, { vm.setPrecision(it) }, colors)
        SettingsInsetDivider(colors)
        SettingsSwitchRow("Digit grouping", "Group long numbers in results", Icons.Outlined.Numbers,
            s.digitGrouping, { vm.setDigitGrouping(it) }, colors)
        SettingsInsetDivider(colors)
        SettingsSwitchRow("Middle zero", "Show 0 before a decimal", Icons.Outlined.Numbers,
            s.middleZero, { vm.setMiddleZero(it) }, colors)
        SettingsInsetDivider(colors)
        SettingsSwitchRow("Fractional output", "Show exact results as fractions", Icons.Outlined.Calculate,
            s.fractionalOutput, { vm.setFractionalOutput(it) }, colors)
    }
    SettingsSectionHeader("INPUT", colors)
    SettingsGroup(colors) {
        SettingsSegmentedRow("Default mode", listOf("BASIC" to "Basic", "SCIENTIFIC" to "Sci"), s.defaultMode, colors,
            segmentWidth = KalcMetrics.ModeSegmentWidthDp.dp) { vm.setDefaultMode(it) }
        SettingsInsetDivider(colors)
        SettingsSegmentedRow("Default angle", listOf("DEGREE" to "DEG", "RADIAN" to "RAD", "GRAD" to "GRAD"),
            s.defaultAngle, colors, segmentWidth = KalcMetrics.AngleSegmentWidthDp.dp) { vm.setDefaultAngle(it) }
        SettingsInsetDivider(colors)
        OutputFormatRow(s.outputFormat, colors) { vm.setOutputFormat(it) }
        SettingsInsetDivider(colors)
        SettingsSwitchRow("AC button", "Clear all instead of clear entry", Icons.Outlined.Backspace,
            s.acButton, { vm.setAcButton(it) }, colors)
        SettingsInsetDivider(colors)
        SettingsSegmentedRow("Decimal separator", listOf("." to ".", "," to ","), s.decimalSeparator, colors,
            preview = "1234${s.decimalSeparator}56", segmentWidth = KalcMetrics.SeparatorSegmentWidthDp.dp) { vm.setDecimalSeparator(it) }
        SettingsInsetDivider(colors)
        SettingsSegmentedRow(
            "Grouping",
            listOf("," to ",", " " to "Space", "." to ".", "IN" to "Indian"),
            s.groupingSeparator, colors,
            segmentWidth = KalcMetrics.GroupingSegmentWidthDp.dp,
            preview = formatWithGrouping(
                "1234567.89",
                decimalSeparator = s.decimalSeparator,
                groupingSeparator = s.groupingSeparator,
            ),
        ) { vm.setGroupingSeparator(it) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConverterSettings(
    vm: CalculatorViewModel,
    s: AppSettings,
    colors: ThemeColors,
    onBack: () -> Unit,
) {
    var showGroups by remember { mutableStateOf(false) }
    SettingsScaffold("Unit converter", onBack, colors) {
        SettingsSectionHeader("UNITS", colors)
        SettingsGroup(colors) {
            SettingsSegmentedRow("Unit sorting", listOf("DEFAULT" to "Default", "ALPHABETICAL" to "A–Z", "RECENT" to "Recent"),
                s.unitSorting, colors) { vm.setUnitSorting(it) }
            SettingsInsetDivider(colors)
            SettingsSwitchRow("Favourites only", "Show only starred units", Icons.Outlined.Star,
                s.favoritesOnly, { vm.setFavoritesOnly(it) }, colors)
            SettingsInsetDivider(colors)
            SettingsNavRow("Unit groups", "Choose which categories appear", Icons.Outlined.Category, colors) { showGroups = true }
        }
        SettingsSectionHeader("CURRENCY", colors)
        SettingsGroup(colors) {
            Column(Modifier.fillMaxWidth().padding(KraftSpacing.Spacing12)) {
                Text("Currency API URL", style = SettingsType.RowTitle, color = colors.textPrimary)
                Spacer(Modifier.height(KraftSpacing.Spacing8))
                BasicTextField(
                    value = s.currencyApiUrl,
                    onValueChange = { vm.setCurrencyApiUrl(it) },
                    textStyle = TextStyle(color = colors.textPrimary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().background(colors.surfaceTertiary, KalcDesign.Control)
                        .padding(KraftSpacing.Spacing12),
                )
            }
            SettingsInsetDivider(colors)
            SettingsNavRow("Refresh rates", vm.currencyStatus.ifBlank { "Fetch public exchange rates" },
                Icons.Outlined.Cached, colors) { vm.refreshCurrencyRates(s.currencyApiUrl) }
        }
    }
    if (showGroups) {
        ModalBottomSheet(
            onDismissRequest = { showGroups = false },
            containerColor = colors.surface,
            shape = KalcDesign.Sheet,
            dragHandle = {
                Box(
                    Modifier.padding(top = KraftSpacing.Spacing8, bottom = KraftSpacing.Spacing4)
                        .width(KraftSpacing.DragHandleWidth).height(KraftSpacing.Spacing6)
                        .background(colors.textTertiary.copy(alpha = 0.35f), KalcDesign.Control),
                )
            },
        ) {
            Column(Modifier.fillMaxWidth().padding(KraftSpacing.Spacing16)) {
                Text("Unit groups", style = SettingsType.RowTitle, color = colors.textPrimary)
                ConverterCategory.entries.forEach { category ->
                    val hidden = category.title in s.hiddenCategories.split(',')
                    Row(
                        Modifier.fillMaxWidth().toggleable(
                            value = !hidden,
                            role = Role.Checkbox,
                            onValueChange = { checked ->
                                val set = s.hiddenCategories.split(',').filter { it.isNotBlank() }.toMutableSet()
                                if (checked) set.remove(category.title) else set.add(category.title)
                                vm.setHiddenCategories(set.joinToString(","))
                            },
                        ).padding(vertical = KraftSpacing.Spacing8),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = !hidden, onCheckedChange = null,
                            modifier = Modifier.semantics { contentDescription = category.title })
                        Spacer(Modifier.width(KraftSpacing.Spacing8))
                        Text(category.title, color = colors.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneralSettings(
    vm: CalculatorViewModel,
    s: AppSettings,
    colors: ThemeColors,
    onBack: () -> Unit,
) = SettingsScaffold("General", onBack, colors) {
    SettingsSectionHeader("STARTUP", colors)
    SettingsGroup(colors) {
        StartingScreenRow(s.startingScreen, colors) { vm.setStartingScreen(it) }
    }
    SettingsSectionHeader("DISPLAY", colors)
    SettingsGroup(colors) {
        SettingsSwitchRow("Keep screen on", "Prevent the display from sleeping", Icons.Outlined.Lightbulb,
            s.keepScreenOn, { vm.setKeepScreenOn(it) }, colors)
        SettingsInsetDivider(colors)
        SettingsSwitchRow("Dynamic colours", "Follow Material You accents", Icons.Outlined.Palette,
            s.dynamicColor, { vm.setDynamicColor(it) }, colors)
    }
    SettingsSectionHeader("FEEDBACK", colors)
    SettingsGroup(colors) {
        SettingsSwitchRow("Vibration", "Haptic feedback on button press", Icons.Outlined.Vibration,
            s.vibrationEnabled, { vm.setVibration(it) }, colors)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HistorySettings(
    vm: CalculatorViewModel,
    s: AppSettings,
    colors: ThemeColors,
    onBack: () -> Unit,
) {
    var confirmClear by remember { mutableStateOf(false) }
    SettingsScaffold("History", onBack, colors) {
        SettingsSectionHeader("VIEW", colors)
        SettingsGroup(colors) {
            SettingsSwitchRow("Compact history", "Show fewer entries at once", Icons.Outlined.History,
                s.partialHistoryView, { vm.setPartialHistoryView(it) }, colors)
            SettingsInsetDivider(colors)
            SettingsSwitchRow("Stepped history", "Reveal entries in steps", Icons.Outlined.HistoryToggleOff,
                s.steppedHistoryView, { vm.setSteppedHistoryView(it) }, colors)
            SettingsInsetDivider(colors)
            SettingsSwitchRow("History button", "Show history in the top bar", Icons.Outlined.History,
                s.historyViewButton, { vm.setHistoryViewButton(it) }, colors)
        }
        SettingsSectionHeader("DATA", colors)
        SettingsGroup(colors) {
            SettingsNavRow("Clear history", "Remove all saved calculations", Icons.Outlined.Delete, colors) {
                confirmClear = true
            }
        }
    }
    if (confirmClear) {
        KalcConfirmDialog(
            title = "Clear history?",
            body = "All saved calculations will be removed from this device.",
            confirmLabel = "Clear",
            colors = colors,
            onConfirm = { vm.clearHistory(); confirmClear = false },
            onDismiss = { confirmClear = false },
        )
    }
}

@Composable
private fun SettingsScaffold(
    title: String,
    onBack: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    // System back (swipe/button) must follow the same path as the top-bar arrow: from a
    // sub-screen it returns to Settings root, not straight out to the calculator.
    BackHandler(enabled = true, onBack = onBack)
    Column(
        modifier = modifier.fillMaxSize().background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = KraftSpacing.Spacing16)
            .padding(bottom = KraftSpacing.Spacing32),
    ) {
        Row(Modifier.height(KraftSpacing.Spacing56), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = colors.textSecondary)
            }
            Spacer(Modifier.width(KraftSpacing.Spacing8))
            Text(title, style = SettingsType.RowTitle.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
        }
        content()
    }
}

@Composable
private fun ThemePills(theme: AppTheme, colors: ThemeColors, onSelect: (AppTheme) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(KraftSpacing.Spacing12)) {
        AppTheme.entries.forEach { option ->
            val active = option == theme
            Box(
                Modifier.height(KraftSpacing.TouchTarget).weight(1f).clip(KalcDesign.Control)
                    .background(if (active) colors.accentOrange else colors.surfaceTertiary)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when (option) {
                        AppTheme.SYSTEM -> "System"
                        AppTheme.LIGHT -> "Light"
                        AppTheme.DARK -> "Dark"
                    },
                    color = if (active) colors.onAccent else colors.textSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
            if (option != AppTheme.DARK) Spacer(Modifier.width(KraftSpacing.Spacing8))
        }
    }
}

@Composable
private fun BmcCard(colors: ThemeColors, onClick: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium,
        ),
        label = "bmcPress",
    )
    LaunchedEffect(pressed) { if (pressed) { delay(150); pressed = false } }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.bmc_button),
            contentDescription = "Support Kalc",
            modifier = Modifier.width(KalcMetrics.SupportButtonWidth)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(KalcDesign.Control)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    pressed = true
                    onClick()
                }
                .padding(vertical = KraftSpacing.Spacing8),
        )
    }
}

@Composable
private fun DeveloperRow(colors: ThemeColors) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.developer_avatar),
            contentDescription = "Developer photo",
            modifier = Modifier.size(KraftSpacing.TouchTarget).clip(KalcDesign.Control),
        )
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column {
            Text("Kedhar", style = SettingsType.RowTitle.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            Text("Developer & Designer", style = SettingsType.RowSubtitle, color = colors.textSecondary)
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, colors: ThemeColors) {
    Text(title, style = SettingsType.SectionHeader, color = colors.textTertiary,
        modifier = Modifier.padding(start = KraftSpacing.Spacing4, top = KraftSpacing.Spacing24, bottom = KraftSpacing.Spacing8))
}

@Composable
private fun SettingsGroup(colors: ThemeColors, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(KalcDesign.Card).background(colors.surface)
            .padding(vertical = KraftSpacing.Spacing4),
        content = content,
    )
}

@Composable
private fun SettingsInsetDivider(colors: ThemeColors) {
    HorizontalDivider(thickness = KalcMetrics.Hairline,
        color = colors.separator.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing64))
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    colors: ThemeColors,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = KraftSpacing.Spacing64).clickable(onClick = onClick)
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control).background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Text(title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary, maxLines = 1)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.textTertiary)
    }
}

@Composable
private fun SettingsInfoRow(title: String, subtitle: String, colors: ThemeColors) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = KraftSpacing.Spacing64)
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control).background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Text(title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
        }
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
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = KraftSpacing.Spacing64)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = { onCheckedChange(it) },
            )
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control).background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Text(title, style = SettingsType.RowTitle, color = colors.textPrimary)
            Text(subtitle, style = SettingsType.RowSubtitle, color = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing8))
        Switch(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.semantics { contentDescription = title },
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accentOrange,
                uncheckedThumbColor = colors.textTertiary,
                uncheckedTrackColor = colors.surfaceTertiary,
            ),
        )
    }
}

/** Binary/ternary choices: an inline segmented control, no dialog. */
@Composable
private fun SettingsSegmentedRow(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    colors: ThemeColors,
    preview: String? = null,
    segmentWidth: androidx.compose.ui.unit.Dp = KalcMetrics.SegmentWidthDp.dp,
    onSelect: (String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = KraftSpacing.Spacing64)
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = SettingsType.RowTitle, color = colors.textPrimary, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (preview != null) Text(preview, style = SettingsType.RowSubtitle, color = colors.textTertiary, maxLines = 1)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing8))
        Row(
            Modifier.width(segmentWidth * options.size)
                .height(KraftSpacing.TouchTarget)
                .clip(KalcDesign.Control).background(colors.surfaceTertiary),
        ) {
            options.forEach { (value, label) ->
                val active = value == selected
                Box(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(KalcDesign.Control)
                        .background(if (active) colors.accentOrange else Color.Transparent)
                        .clickable { onSelect(value) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, color = if (active) colors.onAccent else colors.textSecondary,
                        style = SettingsType.RowSubtitle, maxLines = 1)
                }
            }
        }
    }
}

/** Output format is the one choice worth explaining, so it gets a proper described sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OutputFormatRow(selected: String, colors: ThemeColors, onSelect: (String) -> Unit) {
    var show by remember { mutableStateOf(false) }
    val label = when (selected) {
        "SCIENTIFIC" -> "Scientific"
        "ENGINEERING" -> "Engineering"
        else -> "Normal"
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = KraftSpacing.Spacing64).clickable { show = true }
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Output format", style = SettingsType.RowTitle, color = colors.textPrimary, modifier = Modifier.weight(1f))
        Text(label, style = SettingsType.RowSubtitle, color = colors.textSecondary)
        Spacer(Modifier.width(KraftSpacing.Spacing8))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.textTertiary)
    }
    if (show) {
        ModalBottomSheet(
            onDismissRequest = { show = false },
            containerColor = colors.surface,
            shape = KalcDesign.Sheet,
            dragHandle = {
                Box(
                    Modifier.padding(top = KraftSpacing.Spacing8, bottom = KraftSpacing.Spacing4)
                        .width(KraftSpacing.DragHandleWidth).height(KraftSpacing.Spacing6)
                        .background(colors.textTertiary.copy(alpha = 0.35f), KalcDesign.Control),
                )
            },
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = KraftSpacing.Spacing20, vertical = KraftSpacing.Spacing8)) {
                Text("Output format", style = SettingsType.RowTitle.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                listOf(
                    "NORMAL" to ("Normal" to "12345"),
                    "SCIENTIFIC" to ("Scientific" to "1.2345e4"),
                    "ENGINEERING" to ("Engineering" to "12.345e3"),
                ).forEach { (value, pair) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(value); show = false }
                            .padding(vertical = KraftSpacing.Spacing12),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(pair.first, style = SettingsType.RowTitle,
                                color = if (value == selected) colors.accentOrange else colors.textPrimary)
                            Text(pair.second, style = SettingsType.RowSubtitle, color = colors.textTertiary)
                        }
                        if (value == selected) Icon(Icons.Outlined.Check, "Selected", tint = colors.accentOrange)
                    }
                }
            }
        }
    }
}

/** Starting screen is the one choice with long labels and distinct destinations,
 *  it gets its own stacked layout: a full title above two equal icon-bearing tiles. */
@Composable
private fun StartingScreenRow(value: String, colors: ThemeColors, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12)) {
        Text("Starting screen", style = SettingsType.RowTitle, color = colors.textPrimary)
        Spacer(Modifier.height(KraftSpacing.Spacing12))
        Row(
            Modifier.fillMaxWidth().height(KraftSpacing.TouchTarget).clip(KalcDesign.Control)
                .background(colors.surfaceTertiary),
        ) {
            listOf(
                Triple("CALCULATOR", "Calculator", Icons.Outlined.Calculate),
                Triple("UNITS", "Units", Icons.Outlined.SwapHoriz),
            ).forEach { (option, label, icon) ->
                val active = option == value
                Row(
                    Modifier.weight(1f).fillMaxHeight()
                        .clip(KalcDesign.Control)
                        .background(if (active) colors.accentOrange else Color.Transparent)
                        .clickable { onSelect(option) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(icon, null, tint = if (active) colors.onAccent else colors.textSecondary,
                        modifier = Modifier.size(KraftIconSize.Small))
                    Spacer(Modifier.width(KraftSpacing.Spacing8))
                    Text(label, color = if (active) colors.onAccent else colors.textSecondary,
                        style = SettingsType.RowSubtitle, maxLines = 1)
                }
            }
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
    colors: ThemeColors,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control).background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = SettingsType.RowTitle, color = colors.textPrimary, modifier = Modifier.weight(1f))
                Text(value, style = SettingsType.RowSubtitle, color = colors.textSecondary)
            }
            Slider(
                value = valueFloat,
                onValueChange = { onChange(it.toInt()) },
                valueRange = range,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accentOrange,
                    activeTrackColor = colors.accentOrange,
                    inactiveTrackColor = colors.surfaceTertiary,
                ),
            )
        }
    }
}
@Composable
private fun KalcUpdateDialog(
    info: AppUpdateInfo,
    verifyMessage: String,
    colors: ThemeColors,
    onDownload: () -> Unit,
    onVerify: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = KalcDesign.Card,
            color = colors.surface,
            modifier = Modifier.fillMaxWidth().padding(KraftSpacing.Spacing16),
        ) {
            Column(Modifier.padding(KraftSpacing.Spacing24)) {
                Text("Update available", style = SettingsType.RowTitle.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary)
                Spacer(Modifier.height(KraftSpacing.Spacing12))
                Text(
                    "Version ${info.version} is available.",
                    style = SettingsType.RowSubtitle, color = colors.textSecondary,
                )
                val summary = info.notes.lineSequence()
                    .map { it.trim() }
                    .filter { it.isNotBlank() && !it.startsWith("#") && !it.startsWith("```") }
                    .map { it.replace(Regex("\\*\\*|`"), "") }
                    .take(3)
                    .joinToString("\n")
                if (summary.isNotBlank()) {
                    Spacer(Modifier.height(KraftSpacing.Spacing8))
                    Text(summary, style = SettingsType.RowSubtitle, color = colors.textTertiary)
                }
                if (verifyMessage.isNotBlank()) {
                    Spacer(Modifier.height(KraftSpacing.Spacing12))
                    Text(verifyMessage, style = SettingsType.RowSubtitle, color = colors.accentOrange)
                }
                Spacer(Modifier.height(KraftSpacing.Spacing24))
                Button(
                    onClick = onDownload,
                    modifier = Modifier.fillMaxWidth().heightIn(min = KraftSpacing.TouchTarget),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentOrange, contentColor = colors.onAccent,
                    ),
                ) { Text("Download APK") }
                Spacer(Modifier.height(KraftSpacing.Spacing8))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onVerify) { Text("Verify downloaded file", color = colors.textSecondary) }
                    TextButton(onClick = onDismiss) { Text("Later", color = colors.textSecondary) }
                }
            }
        }
    }
}

private fun sha256Of(context: android.content.Context, uri: Uri): String? {
    return try {
        val digest = MessageDigest.getInstance("SHA-256")
        val stream = context.contentResolver.openInputStream(uri) ?: return null
        stream.use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (_: Exception) {
        null
    }
}
