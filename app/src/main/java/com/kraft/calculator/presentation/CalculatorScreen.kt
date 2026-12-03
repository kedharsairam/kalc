package com.kraft.calculator.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.kraft.calculator.domain.AngleMode
import com.kraft.calculator.domain.CalculatorMode
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.LocalThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing

private const val DISPLAY_WEIGHT = 0.32f
private const val KEYPAD_WEIGHT = 0.68f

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

    var showSettings by remember { mutableStateOf(false) }
    var showConverter by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = showSettings || showConverter || showHistory || showMenu) {
        when {
            showMenu -> showMenu = false
            showSettings -> showSettings = false
            showConverter -> showConverter = false
            showHistory -> showHistory = false
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = showSettings,
            transitionSpec = {
                if (targetState) {
                    KalcDesign.pushEnter(reduceMotion) togetherWith KalcDesign.pushExit(reduceMotion)
                } else {
                    KalcDesign.popEnter(reduceMotion) togetherWith KalcDesign.popExit(reduceMotion)
                }
            },
            label = "SettingsNavigation",
        ) { settingsVisible ->
            if (settingsVisible) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { showSettings = false },
                    colors = activeColors,
                )
            } else {
                CalculatorHome(
                    state = state,
                    settings = settings,
                    colors = activeColors,
                    snackbarHostState = snackbarHostState,
                    onButton = viewModel::onButtonPressed,
                    onSettings = { showSettings = true },
                    onTools = { showConverter = true },
                    onHistory = { showHistory = true },
                    showConverter = showConverter,
                    showHistory = showHistory,
                    sheetState = sheetState,
                    onDismissConverter = { showConverter = false },
                    onDismissHistory = { showHistory = false },
                    onSelectEntry = { entry ->
                        viewModel.loadExpression(entry.expression)
                        showHistory = false
                    },
                    onClearHistory = viewModel::clearHistory,
                    onDeleteEntry = viewModel::deleteHistoryEntry,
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
    state: com.kraft.calculator.domain.CalculatorState,
    settings: com.kraft.calculator.data.AppSettings,
    colors: ThemeColors,
    snackbarHostState: SnackbarHostState,
    onButton: (String) -> Unit,
    onSettings: () -> Unit,
    onTools: () -> Unit,
    onHistory: () -> Unit,
    showConverter: Boolean,
    showHistory: Boolean,
    sheetState: SheetState,
    onDismissConverter: () -> Unit,
    onDismissHistory: () -> Unit,
    onSelectEntry: (com.kraft.calculator.domain.CalculationEntry) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteEntry: (Long) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(KraftSpacing.Spacing56)
                    .padding(horizontal = KraftSpacing.Spacing16),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ModeSegmentedControl(
                    currentMode = state.mode,
                    onModeChange = { onButton("MODE") },
                    colors = colors,
                )
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "More options",
                            tint = colors.textSecondary,
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = colors.surface,
                    ) {
                        MenuAction("Tools", Icons.Outlined.SwapHoriz, colors) {
                            showMenu = false
                            onTools()
                        }
                        MenuAction("History", Icons.Outlined.History, colors) {
                            showMenu = false
                            onHistory()
                        }
                        MenuAction("Settings", Icons.Outlined.Settings, colors) {
                            showMenu = false
                            onSettings()
                        }
                    }
                }
            }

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

        if (showConverter) {
            ModalBottomSheet(
                onDismissRequest = onDismissConverter,
                sheetState = sheetState,
                containerColor = colors.surface,
                shape = KalcDesign.Sheet,
            ) {
                ConverterScreen(
                    onBack = onDismissConverter,
                    colors = colors,
                    embedded = true,
                )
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
