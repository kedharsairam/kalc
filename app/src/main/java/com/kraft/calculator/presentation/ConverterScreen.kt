package com.kraft.calculator.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.kraft.calculator.domain.ConverterCategory
import com.kraft.calculator.domain.FinanceCalculators
import com.kraft.calculator.domain.UnitConverter
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale

private enum class ConverterTool { UNITS, EMI, GST }

/** Every word on these screens uses Kalc's bundled face, never the device default. */
private fun TextStyle.kalc(): TextStyle = copy(fontFamily = KalcFontFamily)

/**
 * Numeric readouts: tabular digits so a changing figure never shifts the label beside it.
 * Sizes come from the calculator's display scale, not from raw `sp` literals.
 */
@Composable
private fun readoutStyle(
    size: TextUnit = DisplayFontSizes.resultReadout,
    weight: FontWeight = FontWeight.Medium,
): TextStyle = MaterialTheme.typography.displayMedium.copy(
    fontSize = size,
    fontFamily = KalcFontFamily,
    fontWeight = weight,
    fontFeatureSettings = "tnum",
)

/** Small caption / detail line under a readout. */
@Composable
private fun captionStyle(): TextStyle = MaterialTheme.typography.bodySmall.copy(
    fontSize = KraftTypeScale.Footnote,
    fontFamily = KalcFontFamily,
    fontFeatureSettings = "tnum",
)

/**
 * Tools, rebuilt as a first-party system surface: one neutral segmented control, grouped
 * inset cards with hairline rules, and large right-aligned tabular figures. Orange appears
 * only on the swap action; there is no second accent and no Material tab/chip blue.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConverterScreen(
    onBack: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    val reduceMotion = rememberReduceMotion()
    var tool by remember { mutableStateOf(ConverterTool.UNITS) }

    val body: @Composable () -> Unit = {
        KalcSegmentedControl(
            items = listOf("Units", "EMI", "GST"),
            selectedIndex = tool.ordinal,
            onSelect = { tool = ConverterTool.entries[it] },
            colors = colors,
            reduceMotion = reduceMotion,
        )
        Spacer(Modifier.height(KraftSpacing.Spacing16))
        AnimatedContent(
            targetState = tool,
            modifier = Modifier.fillMaxWidth(),
            transitionSpec = {
                // Moving forward presents the new tool like a card; moving back slides it in.
                // Both collapse to a plain crossfade when the user asks for reduced motion.
                if (targetState.ordinal > initialState.ordinal) {
                    KalcDesign.sheetEnter(reduceMotion) togetherWith KalcDesign.sheetExit(reduceMotion)
                } else {
                    KalcDesign.rowEnter(reduceMotion) togetherWith fadeOut()
                }
            },
            label = "toolsContent",
        ) { selected ->
            when (selected) {
                ConverterTool.UNITS -> UnitsTab(colors, reduceMotion, embedded)
                ConverterTool.EMI -> EmiTab(colors, reduceMotion, embedded)
                ConverterTool.GST -> GstTab(colors, reduceMotion, embedded)
            }
        }
    }

    if (embedded) {
        // The host already supplied a modal sheet; reuse its rounded top edge instead of
        // stacking a second app bar on top of it.
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(KalcDesign.Sheet)
                .background(colors.background)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = KraftSpacing.Spacing20,
                    vertical = KraftSpacing.Spacing12,
                ),
            ) {
                Text(
                    text = "Tools",
                    style = MaterialTheme.typography.titleLarge.kalc(),
                    color = colors.textPrimary,
                )
            }
            body()
        }
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Tools",
                            style = MaterialTheme.typography.titleLarge.kalc(),
                            color = colors.textPrimary,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textSecondary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        navigationIconContentColor = colors.textSecondary,
                        titleContentColor = colors.textPrimary,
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
                    .padding(horizontal = KraftSpacing.Spacing16),
            ) {
                body()
            }
        }
    }
}

/**
 * Apple-style segmented control: a gray track, a white/gray thumb, no colour on selection.
 * Each segment springs on press and ticks the haptics, matching the keypad's feedback.
 */
@Composable
private fun KalcSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(KraftSpacing.Spacing56)
            .clip(KalcDesign.Control)
            .background(colors.surfaceTertiary)
            .padding(KraftSpacing.Spacing4),
        horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing4),
    ) {
        items.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
                animationSpec = KalcDesign.press(reduceMotion),
                label = "segmentPress",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(KalcDesign.Control)
                    .background(if (isSelected) colors.segmentSelected else Color.Transparent)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Tab,
                        onClickLabel = "$label tools",
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelect(index)
                    }
                    .semantics { selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = KraftTypeScale.Callout,
                        fontFamily = KalcFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (isSelected) colors.onSegmentSelected else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Grouped card: system surface, Kalc's card radius and a hairline outline. Rows inside it
 * are divided with inset rules, the way a system settings list is.
 */
@Composable
private fun ToolGroupCard(
    colors: ThemeColors,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(KalcDesign.Card)
            .background(colors.surface)
            .border(KraftSpacing.BorderWidth, colors.separator.copy(alpha = 0.55f), KalcDesign.Card),
        content = content,
    )
}

@Composable
private fun ToolInsetDivider(colors: ThemeColors) {
    HorizontalDivider(
        thickness = KraftSpacing.BorderWidth,
        color = colors.separator.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing16),
    )
}

/**
 * The hero readout: small caption above, a calm tabular figure right-aligned below, and an
 * optional detail slot. It blooms in with the shared entrance spring on first composition.
 */
@Composable
private fun ReadoutCard(
    caption: String,
    value: String,
    colors: ThemeColors,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
    details: @Composable ColumnScope.() -> Unit = {},
) {
    val entrance = remember { Animatable(if (reduceMotion) 1f else 0.94f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, KalcDesign.entrance(reduceMotion)) }

    ToolGroupCard(
        colors = colors,
        modifier = modifier.graphicsLayer { scaleX = entrance.value; scaleY = entrance.value },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = KraftSpacing.Spacing20, end = KraftSpacing.Spacing20, top = KraftSpacing.Spacing16),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = caption, style = captionStyle(), color = colors.textSecondary)
            trailing()
        }
        Text(
            text = value,
            style = readoutStyle(),
            color = colors.textPrimary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = KraftSpacing.Spacing20, vertical = KraftSpacing.Spacing8),
        )
        Column(
            modifier = Modifier.padding(
                start = KraftSpacing.Spacing20,
                end = KraftSpacing.Spacing20,
                bottom = KraftSpacing.Spacing16,
            ),
            content = details,
        )
    }
}

/** One scroll domain per tool, keyboard-safe and bounded to the sheet when embedded. */
@Composable
private fun ScrollableTool(
    embedded: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (embedded) Modifier.wrapContentHeight() else Modifier.fillMaxSize())
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing16),
        content = content,
    )
}

// ─── Units ────────────────────────────────────────────────────────────────────────────────

@Composable
private fun UnitsTab(colors: ThemeColors, reduceMotion: Boolean, embedded: Boolean) {
    var category by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var input by remember { mutableStateOf("1") }
    var fromIdx by remember { mutableStateOf(0) }
    var toIdx by remember { mutableStateOf(1) }

    LaunchedEffect(category) {
        fromIdx = 0
        toIdx = 1
    }

    val units = remember(category) { UnitConverter.unitsFor(category) }
    val unitLabels = remember(units) { units.map { "${it.name} (${it.symbol})" } }
    val from = units.getOrElse(fromIdx) { units.first() }
    val to = units.getOrElse(toIdx) { units.getOrElse(1) { units.first() } }

    val result = remember(input, from, to) {
        val v = input.toDoubleOrNull()
        if (v == null) null
        else try {
            UnitConverter.convert(v, from, to)
        } catch (_: Exception) {
            null
        }
    }
    val resultText = if (result == null) "—" else {
        val r = result!!
        (if (r == r.toLong().toDouble()) r.toLong().toString()
        else "%.6g".format(r).trimEnd('0').trimEnd('.')) + " ${to.symbol}"
    }

    val haptics = LocalHapticFeedback.current
    var swapPulse by remember { mutableStateOf(false) }
    val swapScale by animateFloatAsState(
        targetValue = if (swapPulse) KalcDesign.PressScale else 1f,
        animationSpec = KalcDesign.pop(reduceMotion),
        label = "swapPop",
        finishedListener = { if (swapPulse) swapPulse = false },
    )

    ScrollableTool(embedded) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
        ) {
            ConverterCategory.entries.forEach { cat ->
                CategoryChip(
                    label = cat.title,
                    selected = category == cat,
                    colors = colors,
                    reduceMotion = reduceMotion,
                    onClick = { category = cat },
                )
            }
        }

        ReadoutCard(
            caption = "Converted value",
            value = resultText,
            colors = colors,
            reduceMotion = reduceMotion,
            trailing = {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val tmp = fromIdx
                        fromIdx = toIdx
                        toIdx = tmp
                        swapPulse = true
                    },
                    modifier = Modifier
                        .size(KraftSpacing.TouchTarget)
                        .graphicsLayer { scaleX = swapScale; scaleY = swapScale }
                        .clip(RoundedCornerShape(KraftRadius.Pill))
                        .background(colors.accentOrange),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapVert,
                        contentDescription = "Swap units",
                        tint = colors.onAccent,
                        modifier = Modifier.size(KraftSpacing.Spacing20),
                    )
                }
            },
            details = {
                Text(
                    text = "${from.name} → ${to.name}",
                    style = captionStyle(),
                    color = colors.textTertiary,
                )
            },
        )

        ToolGroupCard(colors) {
            ToolTextFieldRow(
                label = "Value",
                value = input,
                onValueChange = { input = it.filter { c -> c.isDigit() || c == '.' || c == '-' } },
                description = "Conversion value",
                keyboardType = KeyboardType.Decimal,
                colors = colors,
            )
            ToolInsetDivider(colors)
            UnitDropdownRow(
                label = "From",
                displayName = unitDisplayName(unitLabels, fromIdx),
                items = unitLabels,
                selected = fromIdx,
                onSelect = { fromIdx = it },
                colors = colors,
            )
            ToolInsetDivider(colors)
            UnitDropdownRow(
                label = "To",
                displayName = unitDisplayName(unitLabels, toIdx),
                items = unitLabels,
                selected = toIdx,
                onSelect = { toIdx = it },
                colors = colors,
            )
        }
    }
}

/** Half-width fields clip a suffixed symbol, so the menu shows "name (symbol)" and the
 * collapsed row shows only the name. `beforeLast` keeps qualifiers like "Gallons (US)". */
private fun unitDisplayName(labels: List<String>, selected: Int): String =
    labels.getOrElse(selected) { "" }.let { full ->
        if (full.endsWith(")")) full.substringBeforeLast(" (") else full
    }

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    colors: ThemeColors,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "categoryPress",
    )
    Box(
        modifier = Modifier
            .heightIn(min = KraftSpacing.TouchTarget)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(KalcDesign.Control)
            .background(if (selected) colors.surfaceTertiary else colors.surfaceSecondary)
            .border(
                width = KraftSpacing.BorderWidth,
                color = if (selected) colors.separator.copy(alpha = 0.6f) else Color.Transparent,
                shape = KalcDesign.Control,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = "Select $label category",
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = KraftSpacing.Spacing16),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = KraftTypeScale.Footnote,
                fontFamily = KalcFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) colors.textPrimary else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UnitDropdownRow(
    label: String,
    displayName: String,
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    colors: ThemeColors,
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = KraftSpacing.TouchTarget)
                .clickable(role = Role.Button, onClickLabel = "Choose $label unit") {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = true
                }
                .padding(horizontal = KraftSpacing.Spacing16, vertical = KraftSpacing.Spacing8),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.kalc(),
                color = colors.textSecondary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = KraftSpacing.Spacing12),
            ) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.bodyLarge.kalc(),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(KraftSpacing.Spacing8))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = colors.textTertiary,
                    modifier = Modifier.size(KraftSpacing.Spacing20),
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.clip(KalcDesign.Control),
        ) {
            items.forEachIndexed { index, name ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyLarge.kalc(),
                            color = colors.textPrimary,
                            maxLines = 1,
                        )
                    },
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(index)
                        expanded = false
                    },
                )
            }
        }
    }
}

// ─── EMI ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun EmiTab(colors: ThemeColors, reduceMotion: Boolean, embedded: Boolean) {
    var loanAmt by remember { mutableStateOf("100000") }
    var loanRate by remember { mutableStateOf("9") }
    var loanMonths by remember { mutableStateOf("12") }
    val emiResult = remember(loanAmt, loanRate, loanMonths) {
        try {
            val p = loanAmt.toDoubleOrNull() ?: return@remember null
            val r = loanRate.toDoubleOrNull() ?: return@remember null
            val n = loanMonths.toIntOrNull() ?: return@remember null
            if (n <= 0) return@remember null
            FinanceCalculators.emi(p, r, n)
        } catch (_: Exception) {
            null
        }
    }

    ScrollableTool(embedded) {
        ReadoutCard(
            caption = "Monthly EMI",
            value = if (emiResult == null) "—" else "₹${"%,.2f".format(emiResult.emi)}",
            colors = colors,
            reduceMotion = reduceMotion,
            details = {
                if (emiResult != null) {
                    HorizontalDivider(
                        thickness = KraftSpacing.BorderWidth,
                        color = colors.separator.copy(alpha = 0.55f),
                        modifier = Modifier.padding(vertical = KraftSpacing.Spacing12),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        ReadoutMetric(
                            label = "Interest",
                            value = "₹${"%,.0f".format(emiResult.totalInterest)}",
                            colors = colors,
                        )
                        ReadoutMetric(
                            label = "Total",
                            value = "₹${"%,.0f".format(emiResult.totalPayment)}",
                            colors = colors,
                            align = Alignment.End,
                        )
                    }
                }
            },
        )

        ToolGroupCard(colors) {
            ToolTextFieldRow(
                label = "Loan amount (₹)",
                value = loanAmt,
                onValueChange = { loanAmt = it.filter { c -> c.isDigit() || c == '.' } },
                description = "Loan amount in rupees",
                keyboardType = KeyboardType.Decimal,
                colors = colors,
            )
            ToolInsetDivider(colors)
            ToolTextFieldRow(
                label = "Rate %",
                value = loanRate,
                onValueChange = { loanRate = it.filter { c -> c.isDigit() || c == '.' } },
                description = "Annual interest rate in percent",
                keyboardType = KeyboardType.Decimal,
                colors = colors,
            )
            ToolInsetDivider(colors)
            ToolTextFieldRow(
                label = "Months",
                value = loanMonths,
                onValueChange = { loanMonths = it.filter { c -> c.isDigit() } },
                description = "Loan term in months",
                keyboardType = KeyboardType.Number,
                colors = colors,
            )
        }
    }
}

@Composable
private fun ReadoutMetric(
    label: String,
    value: String,
    colors: ThemeColors,
    align: Alignment.Horizontal = Alignment.Start,
) {
    Column(horizontalAlignment = align) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.kalc(),
            color = colors.textTertiary,
        )
        Text(
            text = value,
            style = readoutStyle(DisplayFontSizes.historyResult, FontWeight.SemiBold),
            color = colors.textPrimary,
        )
    }
}

// ─── GST ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun GstTab(colors: ThemeColors, reduceMotion: Boolean, embedded: Boolean) {
    var gstAmt by remember { mutableStateOf("1000") }
    var gstRate by remember { mutableStateOf("18") }
    var gstForward by remember { mutableStateOf(true) }
    val gstResult = remember(gstAmt, gstRate, gstForward) {
        try {
            val a = gstAmt.toDoubleOrNull() ?: return@remember null
            val r = gstRate.toDoubleOrNull() ?: return@remember null
            FinanceCalculators.gst(a, r, gstForward, true)
        } catch (_: Exception) {
            null
        }
    }

    ScrollableTool(embedded) {
        KalcSegmentedControl(
            items = listOf("Add GST", "Remove GST"),
            selectedIndex = if (gstForward) 0 else 1,
            onSelect = { gstForward = it == 0 },
            colors = colors,
            reduceMotion = reduceMotion,
        )

        ReadoutCard(
            caption = if (gstForward) "Total incl. tax" else "Net amount",
            value = if (gstResult == null) "—"
            else "₹${"%,.2f".format(if (gstForward) gstResult.gross else gstResult.net)}",
            colors = colors,
            reduceMotion = reduceMotion,
            details = {
                if (gstResult != null) {
                    Text(
                        text = "Tax ₹${"%.2f".format(gstResult.tax)} " +
                            "(CGST ₹${"%.2f".format(gstResult.cgst)} + SGST ₹${"%.2f".format(gstResult.sgst)})",
                        style = captionStyle(),
                        color = colors.textSecondary,
                    )
                }
            },
        )

        ToolGroupCard(colors) {
            ToolTextFieldRow(
                label = "Amount (₹)",
                value = gstAmt,
                onValueChange = { gstAmt = it.filter { c -> c.isDigit() || c == '.' } },
                description = "GST amount in rupees",
                keyboardType = KeyboardType.Decimal,
                colors = colors,
            )
            ToolInsetDivider(colors)
            ToolTextFieldRow(
                label = "Rate %",
                value = gstRate,
                onValueChange = { gstRate = it.filter { c -> c.isDigit() || c == '.' } },
                description = "GST rate in percent",
                keyboardType = KeyboardType.Decimal,
                colors = colors,
            )
        }
    }
}

// ─── Shared input row ─────────────────────────────────────────────────────────────────────

@Composable
private fun ToolTextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    description: String,
    keyboardType: KeyboardType,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.TouchTarget)
            .padding(horizontal = KraftSpacing.Spacing16, vertical = KraftSpacing.Spacing8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.kalc(),
            color = colors.textSecondary,
            modifier = Modifier.padding(end = KraftSpacing.Spacing12),
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = description },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = KalcFontFamily,
                color = colors.textPrimary,
                textAlign = TextAlign.End,
                fontFeatureSettings = "tnum",
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.bodyLarge.kalc(),
                            color = colors.textTertiary,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
