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
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
private enum class KalcRoute { CALCULATOR, TOOLS, SETTINGS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier,
    colors: ThemeColors? = null,
) {
    val state by viewModel.state.collectAsState()
    val settings by viewModel.settings.collectAsState(initial = com.kraft.calculator.data.AppSettings())
    val activeColors: ThemeColors = colors ?: LocalThemeColors.current
    val reduceMotion = rememberReduceMotion()

    var route by remember { mutableStateOf(KalcRoute.CALCULATOR) }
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
                    onTools = { route = KalcRoute.TOOLS },
                    onSettings = { route = KalcRoute.SETTINGS },
                    onHistory = { showHistory = true },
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
                KalcRoute.TOOLS -> ConverterScreen(
                    onBack = { route = KalcRoute.CALCULATOR },
                    colors = activeColors,
                )
                KalcRoute.SETTINGS -> SettingsScreen(
                    viewModel = viewModel,
                    onBack = { route = KalcRoute.CALCULATOR },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorHome(
    state: CalculatorState,
    settings: com.kraft.calculator.data.AppSettings,
    colors: ThemeColors,
    snackbarHostState: SnackbarHostState,
    onButton: (String) -> Unit,
    onTools: () -> Unit,
    onSettings: () -> Unit,
    onHistory: () -> Unit,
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
                onModeChange = { onButton("MODE") },
                onTools = onTools,
                onHistory = onHistory,
                onSettings = onSettings,
                colors = colors,
            )

            // Fixed slot reserved in BOTH modes. Scientific fills it with DEG/etc; Basic leaves
            // it empty. Reserving it unconditionally keeps the display and keypad at identical
            // positions across a switch — no jump, not even a few pixels.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KraftSpacing.Spacing32),
                contentAlignment = Alignment.CenterEnd,
            ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
            ) {
            AnimatedVisibility(
                visible = state.mode == CalculatorMode.SCIENTIFIC,
                enter = if (reduceMotion) fadeIn() else fadeIn() + slideInHorizontally { it / 12 },
                exit = if (reduceMotion) fadeOut() else fadeOut() + slideOutHorizontally { it / 12 },
            ) {
                val status = buildList {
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
                }
                Text(
                    text = status.joinToString(" · "),
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = DisplayFontSizes.status,
                    color = colors.textTertiary,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = KraftSpacing.Spacing20,
                            vertical = KraftSpacing.Spacing4,
                        )
                        .semantics {
                            contentDescription = "Calculator status: ${status.joinToString(", ")}"
                        },
                )
            }
            }
            }

            CalculatorDisplay(
                expression = state.expression,
                result = state.result,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DisplayZone.height),
                colors = colors,
                snackbarHostState = snackbarHostState,
            )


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
                                colors = colors,
                            )
                            CalculatorMode.SCIENTIFIC -> ScientificKeypad(
                                onButtonPressed = onButton,
                                keypadHeight = keypadHeight,
                                angleMode = state.angleMode,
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
 * Mode switching as a first-party segmented control living inside the readout area — no header,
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

    // The control morphs from a pill in Basic to a sharp rectangle in Scientific.
    val trackRadius by animateDpAsState(
        targetValue = if (isSci) KraftSpacing.Spacing12 else KraftSpacing.Spacing24,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "mode track radius",
    )
    BoxWithConstraints(
        modifier = Modifier
            .width(KraftSpacing.Spacing56 * 3)
            .clip(RoundedCornerShape(trackRadius))
            .background(colors.surfaceTertiary)
            .padding(KraftSpacing.Spacing4),
    ) {
        val segmentWidth = maxWidth / 2
        val thumbOffset by animateDpAsState(
            targetValue = if (isSci) segmentWidth else 0.dp,
            animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.6f, stiffness = 500f),
            label = "mode thumb",
        )
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .height(KraftSpacing.TouchTarget)
                .clip(RoundedCornerShape(trackRadius))
                .background(colors.segmentSelected),
        )
        Row(modifier = Modifier.height(KraftSpacing.TouchTarget)) {
            ModeSegment("Basic", selected = !isSci, colors) {
                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                if (isSci) onModeChange()
            }
            ModeSegment("Sci", selected = isSci, colors) {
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
    onClick: () -> Unit,
) {
    val description = if (label == "Basic") {
        if (selected) "Basic mode, selected" else "Switch to Basic mode"
    } else {
        if (selected) "Scientific mode, selected" else "Switch to Scientific mode"
    }
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.onSegmentSelected else colors.textSecondary,
        animationSpec = if (rememberReduceMotion()) snap() else spring(stiffness = 400f),
        label = "mode label color",
    )
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick, role = Role.Tab, onClickLabel = description)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = KalcFontFamily),
            color = labelColor,
        )
    }
}

/**
 * No header surface at all. The Basic/Sci switch and the menu are quiet typography in the
 * display's top corners — the calculator is just readout and keypad, as a first-party tool would
 * be. Both controls keep the same content descriptions, so behaviour and tests are unchanged.
 */
@Composable
private fun DisplayCornerControls(
    mode: CalculatorMode,
    onModeChange: () -> Unit,
    onTools: () -> Unit,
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

        // Three direct actions — no overflow menu, no extra tap.
        Row(horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8)) {
            val scientific = mode == CalculatorMode.SCIENTIFIC
            DirectAction(Icons.Outlined.SwapHoriz, "Tools", colors, scientific, onTools)
            DirectAction(Icons.Outlined.History, "History", colors, scientific, onHistory)
            DirectAction(Icons.Outlined.Settings, "Settings", colors, scientific, onSettings)
        }
    }
}

@Composable
private fun DirectAction(
    icon: ImageVector,
    label: String,
    colors: ThemeColors,
    scientific: Boolean,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val radius by animateDpAsState(
        targetValue = if (scientific) KraftSpacing.Spacing12 else KraftSpacing.TouchTarget / 2,
        animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.7f, stiffness = 400f),
        label = "action radius",
    )
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(KraftSpacing.TouchTarget)
            .clip(RoundedCornerShape(radius))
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
