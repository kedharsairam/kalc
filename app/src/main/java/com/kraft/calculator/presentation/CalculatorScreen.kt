package com.kraft.calculator.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.kraft.calculator.domain.AngleMode
import com.kraft.calculator.domain.CalculatorMode
import com.kraft.calculator.domain.CalculatorState
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.LocalThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing

private const val DISPLAY_WEIGHT = 0.32f
private const val KEYPAD_WEIGHT = 0.68f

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
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Column(Modifier.fillMaxSize()) {
            CalculatorTopBar(
                mode = state.mode,
                onModeChange = { onButton("MODE") },
                onTools = onTools,
                onHistory = onHistory,
                onSettings = onSettings,
                colors = colors,
                reduceMotion = reduceMotion,
            )

            if (state.mode == CalculatorMode.SCIENTIFIC) {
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
                    if (state.memory != 0.0) add("M")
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
                    .weight(DISPLAY_WEIGHT),
                colors = colors,
                snackbarHostState = snackbarHostState,
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(KEYPAD_WEIGHT),
            ) {
                val keypadHeight = maxHeight
                CompositionLocalProvider(LocalHapticsEnabled provides settings.vibrationEnabled) {
                    when (state.mode) {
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
 * The calculator header, rebuilt as one considered object rather than two floating widgets.
 *
 * A single surface carries the app mark and name on the left, and the mode control plus overflow
 * menu on the right, separated by a hairline. A bottom divider gives the bar an edge against the
 * readout below it — Structure, not decoration.
 */
@Composable
private fun CalculatorTopBar(
    mode: CalculatorMode,
    onModeChange: () -> Unit,
    onTools: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val menuInteraction = remember { MutableInteractionSource() }
    val menuPressed by menuInteraction.collectIsPressedAsState()
    val menuScale by animateFloatAsState(
        targetValue = if (menuPressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "menu press",
    )

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(KraftSpacing.Spacing64)
                .background(colors.surface)
                .padding(horizontal = KraftSpacing.Spacing16),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(KraftSpacing.Spacing32)
                        .clip(KalcDesign.Control)
                        .background(colors.accentOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "=",
                        style = TextStyle(
                            fontFamily = KalcFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = DisplayFontSizes.expressionMedium,
                        ),
                        color = colors.onAccent,
                    )
                }
                Spacer(Modifier.width(KraftSpacing.Spacing8))
                Text(
                    text = "Kalc",
                    style = TextStyle(
                        fontFamily = KalcFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = DisplayFontSizes.expressionMedium,
                    ),
                    color = colors.textPrimary,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
            ) {
                ModeSegmentedControl(
                    currentMode = mode,
                    onModeChange = {
                        haptics.performHapticFeedback(
                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove,
                        )
                        onModeChange()
                    },
                    colors = colors,
                )
                Box {
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(
                                androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove,
                            )
                            menuOpen = true
                        },
                        modifier = Modifier
                            .size(KraftSpacing.TouchTarget)
                            .graphicsLayer { scaleX = menuScale; scaleY = menuScale }
                            .clip(KalcDesign.Control)
                            .background(colors.surfaceTertiary),
                        interactionSource = menuInteraction,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "More options",
                            tint = colors.textSecondary,
                        )
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        containerColor = colors.surface,
                    ) {
                        MenuAction("Tools", Icons.Outlined.SwapHoriz, colors) {
                            menuOpen = false
                            onTools()
                        }
                        MenuAction("History", Icons.Outlined.History, colors) {
                            menuOpen = false
                            onHistory()
                        }
                        MenuAction("Settings", Icons.Outlined.Settings, colors) {
                            menuOpen = false
                            onSettings()
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = KraftSpacing.BorderWidth,
            color = colors.separator.copy(alpha = 0.5f),
        )
    }
}

@Composable
private fun MenuAction(
    label: String,
    icon: ImageVector,
    colors: ThemeColors,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        leadingIcon = {
            Icon(imageVector = icon, contentDescription = null, tint = colors.textSecondary)
        },
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
    )
}

/** Subtle Basic/Sci segmented control with a neutral thumb. */
@Composable
private fun ModeSegmentedControl(
    currentMode: CalculatorMode,
    onModeChange: () -> Unit,
    colors: ThemeColors,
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
                    .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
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
