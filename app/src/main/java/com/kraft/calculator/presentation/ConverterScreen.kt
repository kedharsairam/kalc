package com.kraft.calculator.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.kraft.calculator.domain.ConverterCategory
import com.kraft.calculator.domain.FinanceCalculators
import com.kraft.calculator.domain.UnitConverter
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftIconSize
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale

private enum class Tool { UNITS, EMI, GST }

private object ToolType {
    val Title = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.Bold, fontSize = KraftTypeScale.LargeTitle)
    val Section = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = KraftTypeScale.Caption1, letterSpacing = KraftTypeScale.LabelSpacing)
    val RowTitle = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body)
    val Caption = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)
    val Value = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Body, fontFeatureSettings = "tnum")
    val Figure = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = DisplayFontSizes.resultReadout, fontFeatureSettings = "tnum")
    val Metric = TextStyle(fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = KraftTypeScale.Callout, fontFeatureSettings = "tnum")
}

/**
 * Tools — rebuilt from scratch as a first-party tool screen.
 *
 * A large title, a grouped tool picker and a single calm workspace per tool. No tabs, no chips,
 * no coloured controls: one neutral system surface with one orange action where it matters.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    onBack: () -> Unit,
    colors: ThemeColors,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    @Suppress("UNUSED_PARAMETER")
    val reduceMotion = rememberReduceMotion()
    var tool by remember { mutableStateOf<Tool?>(null) }
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(KraftSpacing.Spacing56)
                .padding(horizontal = KraftSpacing.Spacing16),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (tool != null) tool = null else onBack()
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

        AnimatedContent(
            targetState = tool,
            transitionSpec = {
                KalcDesign.sheetEnter(reduceMotion) togetherWith KalcDesign.sheetExit(reduceMotion)
            },
            label = "toolScreen",
        ) { active ->
            if (active == null) {
                ToolMenu(colors, haptics) { tool = it }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = KraftSpacing.Spacing20)
                        .padding(bottom = KraftSpacing.Spacing24),
                ) {
                    Text(
                        text = when (active) {
                            Tool.UNITS -> "Unit converter"
                            Tool.EMI -> "EMI calculator"
                            Tool.GST -> "GST calculator"
                        },
                        style = ToolType.Title,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(bottom = KraftSpacing.Spacing16),
                    )
                    when (active) {
                        Tool.UNITS -> UnitsContent(colors, reduceMotion)
                        Tool.EMI -> EmiContent(colors)
                        Tool.GST -> GstContent(colors, reduceMotion)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolMenu(
    colors: ThemeColors,
    haptics: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onPick: (Tool) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = KraftSpacing.Spacing20)
            .padding(bottom = KraftSpacing.Spacing24),
    ) {
        Text(text = "Tools", style = ToolType.Title, color = colors.textPrimary)
        Spacer(Modifier.height(KraftSpacing.Spacing4))
        Text(
            text = "Conversions and calculators, kept off the keypad.",
            style = ToolType.Caption,
            color = colors.textSecondary,
        )
        Spacer(Modifier.height(KraftSpacing.Spacing24))

        ToolGroup(colors) {
            ToolRow(Icons.Filled.SwapVert, "Units", "Length, area, volume, mass and more", colors) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPick(Tool.UNITS)
            }
            InsetDivider(colors)
            ToolRow(Icons.Outlined.Calculate, "EMI", "Equated monthly instalment", colors) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPick(Tool.EMI)
            }
            InsetDivider(colors)
            ToolRow(Icons.Outlined.Receipt, "GST", "Add or remove Indian GST", colors) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onPick(Tool.GST)
            }
        }
    }
}

@Composable
private fun ToolRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    colors: ThemeColors,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.Spacing64)
            .clickable(onClick = onClick, role = Role.Button, onClickLabel = title)
            .semantics { contentDescription = title }
            .padding(horizontal = KraftSpacing.Spacing16, vertical = KraftSpacing.Spacing12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(KraftSpacing.Spacing40)
                .clip(KalcDesign.Control)
                .background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(KraftIconSize.Medium))
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Text(title, style = ToolType.RowTitle, color = colors.textPrimary)
            Text(subtitle, style = ToolType.Caption, color = colors.textSecondary)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.textTertiary,
            modifier = Modifier.size(KraftIconSize.Medium),
        )
    }
}

@Composable
private fun ToolGroup(colors: ThemeColors, content: @Composable ColumnScope.() -> Unit) {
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
private fun InsetDivider(colors: ThemeColors) {
    HorizontalDivider(
        thickness = KraftSpacing.BorderWidth,
        color = colors.separator.copy(alpha = 0.5f),
        modifier = Modifier.padding(start = KraftSpacing.Spacing64),
    )
}

@Composable
private fun BigResult(
    caption: String,
    value: String,
    colors: ThemeColors,
    detail: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KalcDesign.Card)
            .background(colors.surface)
            .border(KraftSpacing.BorderWidth, colors.separator.copy(alpha = 0.5f), KalcDesign.Card)
            .padding(KraftSpacing.Spacing20),
        horizontalAlignment = Alignment.End,
    ) {
        Text(caption, style = ToolType.Caption, color = colors.textTertiary)
        Spacer(Modifier.height(KraftSpacing.Spacing4))
        Text(value, style = ToolType.Figure, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (detail != null) {
            Spacer(Modifier.height(KraftSpacing.Spacing8))
            detail()
        }
    }
}

@Composable
private fun UnitsContent(colors: ThemeColors, reduceMotion: Boolean) {
    var category by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var input by remember { mutableStateOf("1") }
    var fromIdx by remember { mutableStateOf(0) }
    var toIdx by remember { mutableStateOf(1) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(category) { fromIdx = 0; toIdx = 1 }

    val units = remember(category) { UnitConverter.unitsFor(category) }
    val labels = remember(units) { units.map { "${it.name} (${it.symbol})" } }
    val from = units.getOrElse(fromIdx) { units.first() }
    val to = units.getOrElse(toIdx) { units.getOrElse(1) { units.first() } }
    val result = remember(input, from, to) {
        val v = input.toDoubleOrNull() ?: return@remember null
        try { UnitConverter.convert(v, from, to) } catch (_: Exception) { null }
    }
    val resultText = if (result == null) "—" else {
        val r = result!!
        (if (r == r.toLong().toDouble()) r.toLong().toString()
        else "%.6g".format(r).trimEnd('0').trimEnd('.')) + " ${to.symbol}"
    }

    Spacer(Modifier.height(KraftSpacing.Spacing8))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
    ) {
        ConverterCategory.entries.forEach { cat ->
            val selected = category == cat
            Box(
                modifier = Modifier
                    .heightIn(min = KraftSpacing.TouchTarget)
                    .clip(KalcDesign.Control)
                    .background(if (selected) colors.accentOrange else colors.surfaceTertiary)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        category = cat
                    }
                    .padding(horizontal = KraftSpacing.Spacing16),
                contentAlignment = Alignment.Center,
            ) {
                Text(cat.title, style = ToolType.Caption, color = if (selected) colors.onAccent else colors.textSecondary)
            }
        }
    }
    Spacer(Modifier.height(KraftSpacing.Spacing16))
    BigResult(
        caption = "Converted value",
        value = resultText,
        colors = colors,
        detail = { Text("${from.name} → ${to.name}", style = ToolType.Caption, color = colors.textTertiary) },
    )
    Spacer(Modifier.height(KraftSpacing.Spacing16))
    ToolGroup(colors) {
        FieldRow("Value", input, { input = it.filter { c -> c.isDigit() || c == '.' || c == '-' } }, "Conversion value", KeyboardType.Decimal, colors)
        InsetDivider(colors)
        PickerRow("From", unitDisplayName(labels, fromIdx), labels, fromIdx, { fromIdx = it }, colors)
        InsetDivider(colors)
        PickerRow("To", unitDisplayName(labels, toIdx), labels, toIdx, { toIdx = it }, colors)
    }
}

private fun unitDisplayName(labels: List<String>, selected: Int): String =
    labels.getOrElse(selected) { "" }.let { if (it.endsWith(")")) it.substringBeforeLast(" (") else it }

@Composable
private fun EmiContent(colors: ThemeColors) {
    var amount by remember { mutableStateOf("100000") }
    var rate by remember { mutableStateOf("9") }
    var months by remember { mutableStateOf("12") }
    val result = remember(amount, rate, months) {
        try {
            val p = amount.toDoubleOrNull() ?: return@remember null
            val r = rate.toDoubleOrNull() ?: return@remember null
            val n = months.toIntOrNull() ?: return@remember null
            if (n <= 0) null else FinanceCalculators.emi(p, r, n)
        } catch (_: Exception) { null }
    }
    Spacer(Modifier.height(KraftSpacing.Spacing8))
    BigResult(
        caption = "Monthly EMI",
        value = if (result == null) "—" else "₹${"%,.2f".format(result.emi)}",
        colors = colors,
        detail = {
            if (result != null) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Metric("Interest", "₹${"%,.0f".format(result.totalInterest)}", colors, Alignment.Start)
                    Metric("Total", "₹${"%,.0f".format(result.totalPayment)}", colors, Alignment.End)
                }
            }
        },
    )
    Spacer(Modifier.height(KraftSpacing.Spacing16))
    ToolGroup(colors) {
        FieldRow("Loan amount (₹)", amount, { amount = it.filter { c -> c.isDigit() || c == '.' } }, "Loan amount in rupees", KeyboardType.Decimal, colors)
        InsetDivider(colors)
        FieldRow("Rate %", rate, { rate = it.filter { c -> c.isDigit() || c == '.' } }, "Annual interest rate", KeyboardType.Decimal, colors)
        InsetDivider(colors)
        FieldRow("Months", months, { months = it.filter { c -> c.isDigit() } }, "Loan term in months", KeyboardType.Number, colors)
    }
}

@Composable
private fun GstContent(colors: ThemeColors, reduceMotion: Boolean) {
    var amount by remember { mutableStateOf("1000") }
    var rate by remember { mutableStateOf("18") }
    var forward by remember { mutableStateOf(true) }
    val haptics = LocalHapticFeedback.current
    val result = remember(amount, rate, forward) {
        try {
            val a = amount.toDoubleOrNull() ?: return@remember null
            val r = rate.toDoubleOrNull() ?: return@remember null
            FinanceCalculators.gst(a, r, forward, true)
        } catch (_: Exception) { null }
    }
    Spacer(Modifier.height(KraftSpacing.Spacing8))
    Row(horizontalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8)) {
        listOf(true to "Add GST", false to "Remove GST").forEach { (value, label) ->
            val selected = forward == value
            Box(
                modifier = Modifier
                    .heightIn(min = KraftSpacing.TouchTarget)
                    .clip(KalcDesign.Control)
                    .background(if (selected) colors.accentOrange else colors.surfaceTertiary)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        forward = value
                    }
                    .padding(horizontal = KraftSpacing.Spacing16),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = ToolType.Caption, color = if (selected) colors.onAccent else colors.textSecondary)
            }
        }
    }
    Spacer(Modifier.height(KraftSpacing.Spacing16))
    BigResult(
        caption = if (forward) "Total incl. tax" else "Net amount",
        value = if (result == null) "—" else "₹${"%,.2f".format(if (forward) result.gross else result.net)}",
        colors = colors,
        detail = {
            if (result != null) {
                Text(
                    "Tax ₹${"%.2f".format(result.tax)} (CGST ₹${"%.2f".format(result.cgst)} + SGST ₹${"%.2f".format(result.sgst)})",
                    style = ToolType.Caption,
                    color = colors.textSecondary,
                )
            }
        },
    )
    Spacer(Modifier.height(KraftSpacing.Spacing16))
    ToolGroup(colors) {
        FieldRow("Amount (₹)", amount, { amount = it.filter { c -> c.isDigit() || c == '.' } }, "GST amount in rupees", KeyboardType.Decimal, colors)
        InsetDivider(colors)
        FieldRow("Rate %", rate, { rate = it.filter { c -> c.isDigit() || c == '.' } }, "GST rate in percent", KeyboardType.Decimal, colors)
    }
}

@Composable
private fun Metric(label: String, value: String, colors: ThemeColors, align: Alignment.Horizontal) {
    Column(horizontalAlignment = align) {
        Text(label, style = ToolType.Caption, color = colors.textTertiary)
        Text(value, style = ToolType.Metric, color = colors.textPrimary)
    }
}

@Composable
private fun FieldRow(
    label: String, value: String, onChange: (String) -> Unit,
    description: String, keyboard: KeyboardType, colors: ThemeColors,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = KraftSpacing.TouchTarget)
            .padding(horizontal = KraftSpacing.Spacing16, vertical = KraftSpacing.Spacing8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = ToolType.RowTitle, color = colors.textSecondary, modifier = Modifier.padding(end = KraftSpacing.Spacing12))
        Column(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
                textStyle = ToolType.Value.copy(color = colors.textPrimary, textAlign = TextAlign.End),
                keyboardOptions = KeyboardOptions(keyboardType = keyboard),
                keyboardActions = KeyboardActions(onDone = {}),
                singleLine = true,
                cursorBrush = androidx.compose.ui.graphics.SolidColor(colors.accentOrange),
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth(), Alignment.CenterEnd) {
                        if (value.isEmpty()) Text("Tap to enter", style = ToolType.Caption, color = colors.textTertiary)
                        inner()
                    }
                },
            )
            // Visible underline makes the field read as editable, not a static label.
            HorizontalDivider(
                thickness = KraftSpacing.BorderWidth,
                color = colors.accentOrange.copy(alpha = 0.6f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickerRow(
    label: String,
    display: String,
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    colors: ThemeColors,
) {
    var expanded by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = KraftSpacing.TouchTarget)
            .clickable(
                role = Role.Button,
                onClickLabel = label,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    expanded = true
                },
            )
            .semantics { contentDescription = label }
            .padding(horizontal = KraftSpacing.Spacing16, vertical = KraftSpacing.Spacing8),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = ToolType.RowTitle, color = colors.textSecondary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(display, style = ToolType.Value, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(KraftSpacing.Spacing4))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.textTertiary, modifier = Modifier.size(KraftIconSize.Small))
        }
    }

    if (expanded) {
        ModalBottomSheet(
            onDismissRequest = { expanded = false },
            sheetState = sheetState,
            containerColor = colors.surface,
            shape = KalcDesign.Sheet,
        ) {
            Column(Modifier.fillMaxWidth().padding(bottom = KraftSpacing.Spacing24)) {
                Text(
                    label,
                    style = ToolType.Section,
                    color = colors.textTertiary,
                    modifier = Modifier.padding(horizontal = KraftSpacing.Spacing20, vertical = KraftSpacing.Spacing12),
                )
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = KraftSpacing.TouchTarget)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(index)
                                expanded = false
                            }
                            .semantics { contentDescription = item }
                            .padding(horizontal = KraftSpacing.Spacing20, vertical = KraftSpacing.Spacing12),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item, style = ToolType.RowTitle, color = colors.textPrimary)
                        if (index == selected) {
                            Text("✓", style = ToolType.RowTitle, color = colors.accentOrange)
                        }
                    }
                }
            }
        }
    }
}
