package com.kraft.calculator.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.kraft.calculator.domain.AngleMode
import com.kraft.calculator.domain.CalculatorMode
import com.kraft.calculator.domain.CalculatorState
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.DisplayZone
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.LocalThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale



/** Full screens push onto a navigation stack. History stays a transient sheet. */
private enum class KalcRoute { CALCULATOR, UNITS, SETTINGS, PRIVACY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
    colors: ThemeColors? = null,
) {
    val ready by viewModel.ready.collectAsState()
    val state by viewModel.state.collectAsState()
    val settings by viewModel.settings.collectAsState(initial = com.kraft.calculator.data.AppSettings())
    val activeColors: ThemeColors = colors ?: LocalThemeColors.current
    val reduceMotion = rememberReduceMotion()

    if (!ready) {
        Box(Modifier.fillMaxSize().background(activeColors.background))
        return
    }
    var route by remember { mutableStateOf(KalcRoute.CALCULATOR) }
    var routeInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(ready, settings.startingScreen) {
        if (ready && !routeInitialized) {
            route = if (settings.startingScreen == "UNITS") KalcRoute.UNITS else KalcRoute.CALCULATOR
            routeInitialized = true
        }
    }
    var unitsSeed by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = showHistory || route != KalcRoute.CALCULATOR) {
        when {
            showHistory -> showHistory = false
            route != KalcRoute.CALCULATOR -> route = KalcRoute.CALCULATOR
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = route,
            transitionSpec = {
                if (targetState == KalcRoute.CALCULATOR) {
                    KalcDesign.popEnter(reduceMotion) togetherWith KalcDesign.popExit(reduceMotion)
                } else {
                    KalcDesign.pushEnter(reduceMotion) togetherWith KalcDesign.pushExit(reduceMotion)
                }
            },
            label = "Navigation",
        ) { current ->
            when (current) {
                KalcRoute.CALCULATOR -> CalculatorHome(
                    state = state,
                    settings = settings,
                    colors = activeColors,
                    snackbarHostState = snackbarHostState,
                    onButton = viewModel::onButtonPressed,
                    onCursorChange = viewModel::setCursor,
                    onConvert = { value -> unitsSeed = value; route = KalcRoute.UNITS },
                    onPaste = viewModel::pasteExpression,
                    onReplace = viewModel::replaceExpression,
                    onApplyFix = viewModel::applyFix,
                    onResultAction = viewModel::applyResultAction,
                    onUnits = { unitsSeed = null; route = KalcRoute.UNITS },
                    onSettings = { route = KalcRoute.SETTINGS },
                    onHistory = { showHistory = true },
                    showHistoryButton = settings.historyViewButton,
                    showHistory = showHistory,
                    sheetState = sheetState,
                    onDismissHistory = { showHistory = false },
                    onSelectEntry = { entry ->
                        viewModel.loadExpression(entry.expression)
                        showHistory = false
                    },
                    onClearHistory = viewModel::clearHistory,
                    onDeleteEntry = viewModel::deleteHistoryEntry,
                )
                KalcRoute.UNITS -> ConverterScreen(
                    onBack = { route = KalcRoute.CALCULATOR },
                    initialValue = unitsSeed,
                    colors = activeColors,
                    currencyApiUrl = settings.currencyApiUrl,
                    unitSorting = settings.unitSorting,
                    favoritesOnly = settings.favoritesOnly,
                    hiddenCategories = settings.hiddenCategories,
                    favoriteUnits = settings.favoriteUnits,
                    viewModel = viewModel,
                )
                KalcRoute.SETTINGS -> SettingsScreen(
                    viewModel = viewModel,
                    onBack = { route = KalcRoute.CALCULATOR },
                    onPrivacy = { route = KalcRoute.PRIVACY },
                    colors = activeColors,
                )
                KalcRoute.PRIVACY -> PrivacyScreen(
                    onBack = { route = KalcRoute.SETTINGS },
                    colors = activeColors,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/** Keeps the editable readout from opening the IME; native selection still works. */
private object HiddenKeyboard : SoftwareKeyboardController {
    override fun show() = Unit
    override fun hide() = Unit
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorHome(
    state: CalculatorState,
    settings: com.kraft.calculator.data.AppSettings,
    colors: ThemeColors,
    snackbarHostState: SnackbarHostState,
    onButton: (String) -> Unit,
    onCursorChange: (Int) -> Unit,
    onConvert: (String) -> Unit,
    onPaste: (String) -> Unit,
    onReplace: (String) -> Unit,
    onApplyFix: () -> Unit,
    onResultAction: (String) -> Unit,
    onUnits: () -> Unit,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
    showHistoryButton: Boolean,
    showHistory: Boolean,
    sheetState: SheetState,
    onDismissHistory: () -> Unit,
    onSelectEntry: (com.kraft.calculator.domain.CalculationEntry) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteEntry: (Long) -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            // Gesture-nav pill / nav bar: keep every key above the system gesture line.
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(Modifier.fillMaxSize()) {
            DisplayCornerControls(
                mode = state.mode,
                showHistoryButton = showHistoryButton,
                onModeChange = { onButton("MODE") },
                onUnits = onUnits,
                onHistory = onHistory,
                onSettings = onSettings,
                colors = colors,
            )

            // Status rides as an overlay inside the display now. It no longer consumes a 32dp
            // dead band in Basic, and because it is overlaid the geometry is identical in both modes.
            val status = if (state.mode == CalculatorMode.SCIENTIFIC) {
                buildList {
                    add(
                        when (state.angleMode) {
                            AngleMode.DEGREE -> "DEG"
                            AngleMode.RADIAN -> "RAD"
                            AngleMode.GRAD -> "GRAD"
                        }
                    )
                    if (state.isSecondMode) add("SHIFT")
                    if (state.isAlphaMode) add("ALPHA")
                    if (state.isHypMode) add("HYP")
                    if (state.isEngMode) add("ENG")
                    if (state.isSDMode) add("SD")
                    if (state.isDCMode) add("d/c")
                    if (state.memory.signum() != 0) add("M")
                }.joinToString(" · ")
            } else ""

            CompositionLocalProvider(LocalSoftwareKeyboardController provides HiddenKeyboard) {
            CalculatorDisplay(
                expression = state.displayExpression,
                result = state.result,
                cursor = state.cursor,
                onCursorChange = onCursorChange,
                fix = state.fix,
                onApplyFix = onApplyFix,
                precision = settings.decimalPrecision,
                grouping = settings.digitGrouping,
                decimalSeparator = settings.decimalSeparator,
                groupingSeparator = settings.groupingSeparator,
                middleZero = settings.middleZero,
                fractionalOutput = settings.fractionalOutput,
                outputFormat = settings.outputFormat,
                onConvert = onConvert,
                onPaste = onPaste,
                onReplace = onReplace,
                onResultAction = onResultAction,
                error = state.error,
                mode = state.mode,
                history = state.history,
                lastResult = state.lastResult,
                variables = state.variables,
                isSecondMode = state.isSecondMode,
                isAlphaMode = state.isAlphaMode,
                isHypMode = state.isHypMode,
                isEngMode = state.isEngMode,
                isSDMode = state.isSDMode,
                isDCMode = state.isDCMode,
                memory = state.memory,
                angleMode = state.angleMode,
                status = status,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DisplayZone.height + KraftSpacing.Spacing32),
                colors = colors,
                snackbarHostState = snackbarHostState,
            )
            }


            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val keypadHeight = maxHeight
                CompositionLocalProvider(LocalHapticsEnabled provides settings.vibrationEnabled) {
                    AnimatedContent(
                        targetState = state.mode,
                        transitionSpec = {
                            // Forward into Scientific presents from the right; back to Basic from
                            // the left. Reduce Motion collapses both to a plain crossfade.
                            if (reduceMotion) {
                                fadeIn() togetherWith fadeOut()
                            } else if (targetState == CalculatorMode.SCIENTIFIC) {
                                (slideInHorizontally { it / 6 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { -it / 6 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 6 } + fadeIn()) togetherWith
                                    (slideOutHorizontally { it / 6 } + fadeOut())
                            }
                        },
                        label = "keypadMode",
                    ) { mode ->
                        when (mode) {
                            CalculatorMode.BASIC -> BasicKeypad(
                                onButtonPressed = onButton,
                                keypadHeight = keypadHeight,
                                acLabel = if (settings.acButton) "AC" else "C",
                                colors = colors,
                            )
                            CalculatorMode.SCIENTIFIC -> ScientificKeypad(
                                onButtonPressed = onButton,
                                keypadHeight = keypadHeight,
                                isSecondMode = state.isSecondMode,
                                isAlphaMode = state.isAlphaMode,
                                isHypMode = state.isHypMode,
                                isEngMode = state.isEngMode,
                                isSDMode = state.isSDMode,
                                colors = colors,
                            )
                        }
                    }
                }
            }
        }

        if (showHistory) {
            ModalBottomSheet(
                onDismissRequest = onDismissHistory,
                sheetState = sheetState,
                containerColor = colors.background,
                shape = KalcDesign.Sheet,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = KraftSpacing.Spacing8, bottom = KraftSpacing.Spacing4)
                            .width(KraftSpacing.DragHandleWidth)
                            .height(KraftSpacing.Spacing6)
                            .background(
                                color = colors.textTertiary.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(KraftRadius.Pill),
                            ),
                    )
                },
            ) {
                HistorySheet(
                    history = state.history,
                    partial = settings.partialHistoryView,
                    stepped = settings.steppedHistoryView,
                    onClearAll = onClearHistory,
                    onDeleteEntry = onDeleteEntry,
                    onSelectEntry = onSelectEntry,
                    colors = colors,
                )
            }
        }
    }
}

/**
 * Mode switching as a segmented control living inside the readout area, no header,
 * no app bar. A neutral track carries a spring-sliding thumb; the selected label takes primary
 * weight. Haptics on press, and Reduce Motion snaps the thumb instead of sliding it.
 */
@Composable
private fun PolishedModeSwitch(
    mode: CalculatorMode,
    onModeChange: () -> Unit,
    colors: ThemeColors,
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val isSci = mode == CalculatorMode.SCIENTIFIC
    val basicInteraction = remember { MutableInteractionSource() }
    val sciInteraction = remember { MutableInteractionSource() }
    val basicPressed by basicInteraction.collectIsPressedAsState()
    val sciPressed by sciInteraction.collectIsPressedAsState()
    val density = LocalDensity.current
    val pressed = basicPressed || sciPressed
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "mode thumb press",
    )

    // Fixed pill geometry in both modes. Only the thumb moves; the track never changes shape.
    // 48dp matches Material3's IconButton minimum, so all four controls share one height.
    BoxWithConstraints(
        modifier = Modifier
            .width(KraftSpacing.Spacing56 * 3)
            .height(KraftSpacing.Spacing48)
            .clip(RoundedCornerShape(KraftSpacing.Spacing48 / 2))
            .background(colors.surfaceTertiary),
    ) {
        val segmentWidth = maxWidth / 2
        val thumbShape = RoundedCornerShape(KraftSpacing.Spacing40 / 2)
        // Uniform 4dp inset on every side makes the thumb concentric with the track's outline.
        // A 2dp inset on the x axis left the border uneven and read as a cheap segmented control.
        val thumbOffset by animateDpAsState(
            targetValue = KraftSpacing.Spacing4 + if (isSci) segmentWidth else 0.dp,
            animationSpec = if (reduceMotion) snap() else spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "mode thumb",
        )
        Box(
            modifier = Modifier
                .offset { IntOffset((thumbOffset.value * density.density).toInt(), (KraftSpacing.Spacing4.value * density.density).toInt()) }
                .width(segmentWidth - KraftSpacing.Spacing8)
                .height(KraftSpacing.Spacing40)
                .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
                .shadow(
                    elevation = KraftSpacing.Spacing2,
                    shape = thumbShape,
                    spotColor = Color.Black.copy(alpha = 0.35f),
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                )
                .background(colors.segmentSelected, thumbShape),
        )
        Row(modifier = Modifier.fillMaxHeight()) {
            ModeSegment("Basic", selected = !isSci, colors, basicInteraction) {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                if (isSci) onModeChange()
            }
            ModeSegment("Sci", selected = isSci, colors, sciInteraction) {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                if (!isSci) onModeChange()
            }
        }
    }
}
@Composable
private fun RowScope.ModeSegment(
    label: String,
    selected: Boolean,
    colors: ThemeColors,
    interactionSource: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val description = if (label == "Basic") {
        if (selected) "Basic mode, selected" else "Switch to Basic mode"
    } else {
        if (selected) "Scientific mode, selected" else "Switch to Scientific mode"
    }
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.onSegmentSelected else colors.textTertiary,
        animationSpec = if (rememberReduceMotion()) snap() else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "mode label color",
    )
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(
                onClick = onClick,
                role = Role.Tab,
                onClickLabel = description,
                interactionSource = interactionSource,
                indication = null,
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = KalcFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = labelColor,
        )
    }
}

/**
 * No header surface. The Basic/Sci switch and the action buttons sit in the display's
 * top corners, so the calculator is just readout and keypad.
 */
@Composable
private fun DisplayCornerControls(
    mode: CalculatorMode,
    showHistoryButton: Boolean,
    onModeChange: () -> Unit,
    onUnits: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    colors: ThemeColors,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KraftSpacing.Spacing16)
            .padding(top = KraftSpacing.Spacing8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PolishedModeSwitch(mode, onModeChange, colors)

        // Three direct actions, no overflow menu, no extra tap.
        Row(horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8)) {
            DirectAction(Icons.Outlined.Straighten, "Units", colors, onUnits)
            if (showHistoryButton) DirectAction(Icons.Outlined.History, "History", colors, onHistory)
            DirectAction(Icons.Outlined.Settings, "Settings", colors, onSettings)
        }
    }
}

@Composable
private fun DirectAction(
    icon: ImageVector,
    label: String,
    colors: ThemeColors,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(KraftSpacing.TouchTarget)
            .clip(RoundedCornerShape(KraftSpacing.TouchTarget / 2))
            .background(colors.surfaceTertiary),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = colors.textSecondary)
    }
}

/** Subtle Basic/Sci segmented control with a neutral thumb. */
@Composable
private fun ModeSegmentedControl(
    currentMode: CalculatorMode,
    onModeChange: () -> Unit,
    colors: ThemeColors,
    compact: Boolean = false,
) {
    Row(
        modifier = Modifier
            .background(
                color = colors.surfaceTertiary,
                shape = KalcDesign.Control,
            )
            .padding(KraftSpacing.Spacing4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (mode in CalculatorMode.entries) {
            val isSelected = currentMode == mode
            val label = if (mode == CalculatorMode.BASIC) "Basic" else "Sci"
            val description = if (mode == CalculatorMode.BASIC) {
                if (isSelected) "Basic mode, selected" else "Switch to Basic mode"
            } else {
                if (isSelected) "Scientific mode, selected" else "Switch to Scientific mode"
            }

            Box(
                modifier = Modifier
                    .defaultMinSize(
                        minWidth = KraftSpacing.TouchTarget,
                        minHeight = KraftSpacing.TouchTarget,
                    )
                    .clip(KalcDesign.Control)
                    .selectable(
                        selected = isSelected,
                        onClick = { if (!isSelected) onModeChange() },
                        role = Role.Tab,
                    )
                    .semantics { contentDescription = description }
                    .background(
                        color = if (isSelected) colors.segmentSelected else Color.Transparent,
                        shape = KalcDesign.Control,
                    )
                    .padding(
                        horizontal = if (compact) KraftSpacing.Spacing8 else KraftSpacing.Spacing12,
                        vertical = KraftSpacing.Spacing8,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) colors.onSegmentSelected else colors.textSecondary,
                )
            }
        }
    }
}
