package com.kraft.calculator.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SquareFoot
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.MotionPhotosAuto
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected as selectedSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kraft.calculator.domain.ConverterCategory
import com.kraft.calculator.domain.ConverterUnit
import com.kraft.calculator.domain.UnitConverter
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.DisplayZone
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcMetrics
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftIconSize
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import java.math.BigDecimal
import java.math.MathContext

private object ToolType {
    val Title = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.Bold, fontSize = KraftTypeScale.LargeTitle)
    val Section = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = KraftTypeScale.Caption1, letterSpacing = KraftTypeScale.LabelSpacing)
    val RowTitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body)
    val Caption = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val Value = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body, fontFeatureSettings = "tnum")
    val Figure = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = DisplayFontSizes.resultReadout, fontFeatureSettings = "tnum")
    val Hero = TextStyle(fontFamily = KalcFontFamily, fontSize = DisplayFontSizes.heroResult, fontFeatureSettings = "tnum")
    val ConverterHero = TextStyle(fontFamily = KalcFontFamily, fontSize = DisplayFontSizes.heroResult, fontFeatureSettings = "tnum")
    val UnitLabel = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val Metric = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = KraftTypeScale.Callout, fontFeatureSettings = "tnum")
}

/**
 * Unit converter with grouped pickers.
 *
 * Two right-aligned values, quiet unit labels, and a keypad for the source value. No tabs, no chips,
 * no coloured controls: one neutral system surface with one orange action where it matters.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    onBack: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    initialValue: String? = null,
    currencyApiUrl: String = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json",
    unitSorting: String = "DEFAULT",
    favoritesOnly: Boolean = false,
    hiddenCategories: String = "",
    favoriteUnits: String = "",
    viewModel: CalculatorViewModel,
) {
    @Suppress("UNUSED_PARAMETER")
    val reduceMotion = rememberReduceMotion()
    val category by viewModel.converterCategory.collectAsState()
    LaunchedEffect(initialValue) { if (initialValue != null) viewModel.setConverterInput(initialValue) }
    var categoryOpen by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(KraftSpacing.Spacing56)
                .padding(horizontal = KraftSpacing.Spacing16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val backInteraction = remember { MutableInteractionSource() }
            val backPressed by backInteraction.collectIsPressedAsState()
            val backScale by animateFloatAsState(
                targetValue = if (backPressed) KalcDesign.SheetPressScale else 1f,
                animationSpec = KalcDesign.press(reduceMotion),
                label = "back press",
            )
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onBack()
                },
                interactionSource = backInteraction,
                modifier = Modifier
                    .size(KraftSpacing.TouchTarget)
                    .graphicsLayer { scaleX = backScale; scaleY = backScale },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.textSecondary,
                )
            }
            Spacer(Modifier.width(KraftSpacing.Spacing8))
            Text(
                text = "Unit converter",
                style = ToolType.RowTitle.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                modifier = Modifier.padding(start = KraftSpacing.Spacing4),
            )
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(KraftSpacing.Spacing16))
            Box(modifier = Modifier.widthIn(max = KalcMetrics.PickerColumnMax)) {
                val categoryInteraction = remember { MutableInteractionSource() }
                val categoryPressed by categoryInteraction.collectIsPressedAsState()
                val categoryScale by animateFloatAsState(
                    targetValue = if (categoryPressed) KalcDesign.SheetPressScale else 1f,
                    animationSpec = KalcDesign.press(reduceMotion),
                    label = "category press",
                )
                val chevronRotation by animateFloatAsState(
                    targetValue = if (categoryOpen) -90f else 90f,
                    animationSpec = if (reduceMotion) snap() else spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "category chevron",
                )
                Row(
                    modifier = Modifier
                        .graphicsLayer { scaleX = categoryScale; scaleY = categoryScale }
                        .clip(KalcDesign.Control)
                        .background(colors.surfaceTertiary)
                        .clickable(
                            interactionSource = categoryInteraction,
                            indication = null,
                            role = Role.Button,
                            onClickLabel = "Unit category",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                categoryOpen = true
                            },
                        )
                        .semantics { contentDescription = "Unit category" }
                        .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        categoryIcon(category.title),
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(KraftIconSize.Small),
                    )
                    Spacer(Modifier.width(KraftSpacing.Spacing4))
                    Text(
                        category.title,
                        style = ToolType.Caption,
                        color = colors.textSecondary,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(KraftSpacing.Spacing4))
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        null,
                        tint = colors.textTertiary,
                        modifier = Modifier.size(KraftIconSize.Small).graphicsLayer { rotationZ = chevronRotation },
                    )
                }
            }
        }

        if (categoryOpen) {
            PickerSheet(
                title = "Unit category",
                items = ConverterCategory.entries.map { it.title }
                    .filter { it !in hiddenCategories.split(',') },
                selected = ConverterCategory.entries.indexOf(category),
                colors = colors,
                reduceMotion = reduceMotion,
                iconFor = { categoryIcon(it) },
                onSelect = { index -> viewModel.setConverterCategory(ConverterCategory.entries[index]) },
                onDismiss = { categoryOpen = false },
            )
        }

        UnitsContent(colors, reduceMotion, category, currencyApiUrl, unitSorting, favoritesOnly, favoriteUnits, viewModel)
    }
}
/**
 * Unit results stay in plain decimal for any readable magnitude (1 am -> nm is 0.000000001,
 * not 1.00000e-09). Only values whose plain form runs past 18 characters fall back to a compact
 * exponent, with no trailing-zero noise.
 */
private fun formatConverted(value: Double?): String {
    if (value == null || value.isNaN() || value.isInfinite()) return "—"
    if (value == 0.0) return "0"
    val plain = BigDecimal.valueOf(value)
        .round(MathContext(12))
        .stripTrailingZeros()
        .toPlainString()
    if (plain.length <= 18) return plain
    return BigDecimal.valueOf(value)
        .round(MathContext(6))
        .stripTrailingZeros()
        .toString()
        .replace("E+", "e")
        .replace("E", "e")
}

/**
 * One half of the unit display. The number is measured against the half's own width and height
 * and takes the largest size that fits; the unit symbol sits at the bottom corner and is laid out
 * separately, so a longer number never nudges it or the divider between the halves.
 */
@Composable
private fun ColumnScope.ConverterReadout(
    text: String,
    symbol: String,
    colors: ThemeColors,
    isInput: Boolean = false,
    onInputChange: (String) -> Unit = {},
) {
    val keyboard = LocalSoftwareKeyboardController.current
    Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
        val numberHeight = (DisplayZone.height - KraftSpacing.Spacing24 - KraftSpacing.BorderWidth) / 2 - KraftSpacing.Spacing24
        val shown = if (isInput && text.isEmpty()) "0" else text
        // Each half sizes its own number by character count. The ladder is monotone and capped,
        // so even a 30-digit conversion stays inside the half without moving the pinned symbol.
        val fitted = when (shown.length) {
            in 0..3 -> KalcMetrics.ConverterFit1
            in 4..5 -> KalcMetrics.ConverterFit2
            in 6..7 -> KalcMetrics.ConverterFit3
            in 8..9 -> KalcMetrics.ConverterFit4
            in 10..12 -> KalcMetrics.ConverterFit5
            in 13..16 -> KalcMetrics.ConverterFit6
            in 17..20 -> KalcMetrics.ConverterFit7
            else -> KalcMetrics.ConverterFit8
        }
        val style = ToolType.ConverterHero.copy(fontSize = fitted, textAlign = TextAlign.End)

        Box(modifier = Modifier.fillMaxWidth().height(numberHeight), contentAlignment = Alignment.CenterEnd) {
            if (isInput) {
                BasicTextField(
                    value = text,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .semantics { contentDescription = "Conversion value" }
                        .onFocusEvent { state -> if (state.isFocused) keyboard?.hide() },
                    textStyle = style.copy(color = colors.textPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.accentOrange),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
                            if (text.isEmpty()) Text("0", style = style, color = colors.textTertiary)
                            inner()
                        }
                    },
                )
            } else {
                SelectionContainer {
                    Text(
                        text,
                        style = style.copy(color = colors.textPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Text(
            symbol,
            style = ToolType.UnitLabel,
            color = colors.textTertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = KraftSpacing.Spacing8),
        )
    }
}

/**
 * Unit converter: two right-aligned values, each with a quiet unit label underneath, two pill
 * selectors with a swap between them, and a keypad for entering the source value.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitsContent(
    colors: ThemeColors,
    reduceMotion: Boolean,
    category: ConverterCategory,
    currencyApiUrl: String,
    unitSorting: String,
    favoritesOnly: Boolean,
    favoriteUnits: String,
    viewModel: CalculatorViewModel,
) {
    val input by viewModel.converterInput.collectAsState()
    val fromIdx by viewModel.converterFrom.collectAsState()
    val toIdx by viewModel.converterTo.collectAsState()
    var swapPivot by remember { mutableStateOf(false) }
    var pickerSide by remember { mutableStateOf<String?>(null) }
    val haptics = LocalHapticFeedback.current

    val units = remember(category, unitSorting, favoritesOnly, favoriteUnits) {
        val favorites = favoriteUnits.split(',').filter { it.isNotBlank() }.toSet()
        var list = UnitConverter.unitsFor(category)
        if (favoritesOnly) list = list.filter { it.id in favorites }
        when (unitSorting) {
            "ALPHABETICAL" -> list.sortedBy { it.name }
            "RECENT" -> list.sortedByDescending { it.id in favorites }
            else -> list
        }
    }
    val from = units.getOrElse(fromIdx) { units.first() }
    val to = units.getOrElse(toIdx) { units.getOrElse(1) { units.first() } }
    // Number entry only, the shared keypad edits this value directly; no expression engine.
    val numeric = input.toDoubleOrNull()
    val rates = viewModel.currencyRates
    LaunchedEffect(category, currencyApiUrl) {
        if (category == ConverterCategory.CURRENCY && rates.isEmpty()) viewModel.loadCurrencyRates(currencyApiUrl)
    }
    val converted = remember(numeric, from, to, category, rates) {
        if (numeric == null || numeric.isInfinite() || numeric.isNaN()) null
        else try {
            if (category == ConverterCategory.CURRENCY) {
                if (rates.isEmpty()) null else UnitConverter.convertCurrency(numeric, from, to, rates)
            } else UnitConverter.convert(numeric, from, to)
        } catch (_: Exception) { null }
    }
    val resultText = if (category == ConverterCategory.NUMBER_BASE) {
        UnitConverter.convertNumberBase(input, from, to) ?: "—"
    } else formatConverted(converted)

    Column(modifier = Modifier.fillMaxSize()) {
        // Two independent display halves, split by a thin rule. Each number is measured and
        // sized inside its own half; the unit label is pinned to the corner and never moves.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KraftSpacing.Spacing16)
                .height(
                    DisplayZone.height + KraftSpacing.Spacing32
                        - KeypadSizing.GridGap - KraftSpacing.Spacing48
                ),
        ) {
            ConverterReadout(
                text = input,
                symbol = unitDisplaySymbol(from),
                colors = colors,
                isInput = true,
                onInputChange = { value ->
                    viewModel.setConverterInput(
                        value.filterIndexed { index, c ->
                            c.isDigit() || c == '.' || (c == '-' && index == 0)
                        }
                    )
                },
            )
            HorizontalDivider(
                thickness = KraftSpacing.BorderWidth,
                color = colors.separator.copy(alpha = 0.5f),
            )
            ConverterReadout(
                text = resultText,
                symbol = unitDisplaySymbol(to),
                colors = colors,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(KraftSpacing.Spacing48)
                .padding(horizontal = KeypadSizing.GridGap + KraftSpacing.Spacing4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
        ) {
            UnitPill(unitDisplayName(from), colors, { reduceMotion }) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                pickerSide = "From"
            }
            val swapInteraction = remember { MutableInteractionSource() }
            val swapPressed by swapInteraction.collectIsPressedAsState()
            val rotation by animateFloatAsState(
                targetValue = if (swapPivot) 180f else 0f,
                animationSpec = if (reduceMotion) snap() else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "swap rotation",
            )
            val swapScale by animateFloatAsState(
                targetValue = if (swapPressed) KalcDesign.PressScale else 1f,
                animationSpec = KalcDesign.press(reduceMotion),
                label = "swap press",
            )
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val old = fromIdx; viewModel.setConverterFrom(toIdx); viewModel.setConverterTo(old)
                    swapPivot = !swapPivot
                },
                interactionSource = swapInteraction,
                modifier = Modifier
                    .size(KraftSpacing.TouchTarget)
                    .clip(KalcDesign.Key)
                    .background(colors.accentOrange)
                    .graphicsLayer {
                        rotationZ = rotation
                        scaleX = swapScale
                        scaleY = swapScale
                    },
            ) {
                Icon(Icons.Filled.SwapHoriz, "Swap units", tint = colors.onAccent, modifier = Modifier.size(KraftIconSize.Medium))
            }
            UnitPill(unitDisplayName(to), colors, { reduceMotion }) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                pickerSide = "To"
            }
        }

        Spacer(Modifier.height(KeypadSizing.GridGap))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            BasicKeypad(
                onButtonPressed = { key ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    viewModel.setConverterInput(when (key) {
                        "AC" -> ""
                        "⌫" -> input.dropLast(1)
                        "±" -> if (input.startsWith("-")) input.drop(1) else "-$input"
                        "." -> if (input.contains(".")) input else "$input."
                        in setOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9") -> {
                            if (input == "0") key else input + key
                        }
                        // Operator and equals keys are inert here, this keypad only edits a number.
                        else -> input
                    })
                },
                keypadHeight = maxHeight,
                colors = colors,
            )
        }
    }

    if (pickerSide != null) {
        val side = pickerSide!!
        PickerSheet(
            title = side,
            items = units.map(::unitDisplayName),
            unitIds = units.map { it.id },
            favorites = favoriteUnits.split(',').filter { it.isNotBlank() }.toSet(),
            onToggleFavorite = { id ->
                val current = favoriteUnits.split(',').filter { it.isNotBlank() }.toMutableSet()
                if (!current.add(id)) current.remove(id)
                viewModel.setFavoriteUnits(current.joinToString(","))
            },
            selected = if (side == "From") fromIdx else toIdx,
            colors = colors,
            reduceMotion = reduceMotion,
            iconFor = { categoryIcon(category.title) },
            showIcons = false,
            onSelect = { index ->
                if (side == "From") viewModel.setConverterFrom(index) else viewModel.setConverterTo(index)
            },
            onDismiss = { pickerSide = null },
        )
    }
}

/** Currency symbols carry the same mangled prefix as their names. */
private fun unitDisplaySymbol(unit: ConverterUnit): String =
    if (unit.symbol.startsWith("URRENCY_")) unit.symbol.removePrefix("URRENCY_") else unit.symbol

/** Currency names came out of the reference data with their leading C stripped. */
private fun unitDisplayName(unit: ConverterUnit): String =
    if (unit.name.startsWith("URRENCY_")) unit.name.removePrefix("URRENCY_") else unit.name

/** One icon per category so the pill grid never repeats a glyph. */
private fun categoryIcon(title: String): ImageVector = when (title) {
    "Length" -> Icons.Outlined.Straighten
    "Area" -> Icons.Outlined.SquareFoot
    "Volume" -> Icons.Outlined.LocalDrink
    "Mass" -> Icons.Outlined.Scale
    "Temperature" -> Icons.Outlined.DeviceThermostat
    "Time" -> Icons.Outlined.Schedule
    "Speed" -> Icons.Outlined.Speed
    "Pressure" -> Icons.Outlined.Air
    "Energy" -> Icons.Outlined.Bolt
    "Acceleration" -> Icons.Outlined.MotionPhotosAuto
    "Angle" -> Icons.Outlined.TrendingUp
    "Currency" -> Icons.Outlined.Payments
    "Data" -> Icons.Outlined.Storage
    "Data transfer" -> Icons.Outlined.SwapHoriz
    "Electrostatic capacitance" -> Icons.Outlined.BatteryChargingFull
    "Flow rate" -> Icons.Outlined.WaterDrop
    "Flux" -> Icons.Outlined.Waves
    "Force" -> Icons.Outlined.FitnessCenter
    "Fuel consumption" -> Icons.Outlined.LocalGasStation
    "Luminance" -> Icons.Outlined.WbSunny
    "Number base" -> Icons.Outlined.Numbers
    "Power" -> Icons.Outlined.PowerSettingsNew
    "Prefix" -> Icons.Outlined.TextFields
    "Torque" -> Icons.Outlined.RotateRight
    else -> Icons.Outlined.Straighten
}

/**
 * A pill grid instead of a long list: categories (24) and units (up to 33) wrap into a compact
 * grid so the whole picker fits with little or no scrolling. Scroll is still standard.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PickerSheet(
    title: String,
    items: List<String>,
    selected: Int,
    colors: ThemeColors,
    reduceMotion: Boolean,
    iconFor: (String) -> ImageVector,
    showIcons: Boolean = true,
    unitIds: List<String>? = null,
    favorites: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    val visible = items.mapIndexed { index, item -> index to item }
        .filter { query.isBlank() || it.second.contains(query, ignoreCase = true) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        shape = KalcDesign.Sheet,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = KraftSpacing.Spacing8, bottom = KraftSpacing.Spacing4)
                    .width(KraftSpacing.DragHandleWidth)
                    .height(KraftSpacing.Spacing6)
                    .background(colors.textTertiary.copy(alpha = 0.35f), RoundedCornerShape(KraftRadius.Pill)),
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = KraftSpacing.Spacing20)
                .padding(bottom = KraftSpacing.Spacing24),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = KraftSpacing.Spacing12),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control)
                        .background(colors.surfaceTertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(iconFor(items.firstOrNull() ?: title), null, tint = colors.textSecondary,
                        modifier = Modifier.size(KraftIconSize.Medium))
                }
                Spacer(Modifier.width(KraftSpacing.Spacing12))
                Column(Modifier.weight(1f)) {
                    Text(title, style = ToolType.RowTitle, color = colors.textPrimary)
                    Text("${visible.size} of ${items.size}", style = ToolType.Caption, color = colors.textTertiary)
                }
            }
            if (unitIds != null) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = ToolType.Caption.copy(color = colors.textPrimary),
                    modifier = Modifier.fillMaxWidth().clip(KalcDesign.Control)
                        .background(colors.surfaceTertiary)
                        .padding(KraftSpacing.Spacing12)
                        .semantics { contentDescription = "Search units" },
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth()) {
                            if (query.isEmpty()) Text("Search units", style = ToolType.Caption, color = colors.textTertiary)
                            inner()
                        }
                    },
                )
                Spacer(Modifier.height(KraftSpacing.Spacing12))
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
                verticalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
            ) {
                visible.forEach { (index, item) ->
                    val isSelected = index == selected
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
                        animationSpec = KalcDesign.press(reduceMotion),
                        label = "pill press",
                    )
                    Row(
                        modifier = Modifier
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(KalcDesign.Control)
                            .background(if (isSelected) colors.accentOrange else colors.surfaceTertiary)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Button,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                    onDismiss()
                                },
                            )
                            .semantics {
                                contentDescription = item
                                selectedSemantics = isSelected
                            }
                            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing8),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
                    ) {
                        if (showIcons) {
                            Icon(
                                iconFor(item),
                                contentDescription = null,
                                tint = if (isSelected) colors.onAccent else colors.textSecondary,
                                modifier = Modifier.size(KraftIconSize.Small),
                            )
                        }
                        if (unitIds != null) {
                            val id = unitIds[index]
                            val fav = id in favorites
                            Icon(
                                if (fav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (fav) "Remove favourite" else "Add favourite",
                                tint = if (fav) colors.accentOrange
                                    else if (isSelected) colors.onAccent else colors.textTertiary,
                                modifier = Modifier
                                    .size(KraftIconSize.Small)
                                    .clickable { onToggleFavorite(id) },
                            )
                        }
                        Text(
                            item,
                            style = ToolType.Caption,
                            color = if (isSelected) colors.onAccent else colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun RowScope.UnitPill(
    label: String,
    colors: ThemeColors,
    reduceMotion: () -> Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = KraftSpacing.TouchTarget)
            .clip(CircleShape)
            .background(colors.surfaceTertiary)
            .clickable(onClick = onClick, role = Role.Button, onClickLabel = label)
            .semantics { contentDescription = label }
            .padding(horizontal = KraftSpacing.Spacing8),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = {
                if (reduceMotion()) fadeIn() togetherWith fadeOut()
                else (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                    (fadeOut() + slideOutHorizontally { -it / 4 })
            },
            label = "unit pill label",
        ) { shown ->
            Text(shown, style = ToolType.Caption, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
