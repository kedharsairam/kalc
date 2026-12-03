package com.kraft.calculator.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.kraft.calculator.domain.CalculationEntry
import com.kraft.calculator.ui.theme.DisplayFontSizes
import com.kraft.calculator.ui.theme.HistoryRationale
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.motion.rememberReduceMotion
import com.kraft.ui.tokens.KraftIconSize
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Type for the sheet. Every size comes from the shared scale; every face is Kalc's own font.
 * Keeping this in one place makes the "no raw sp" rule trivial to honour and lets the sheet's
 * typography read as one system rather than a pile of per-call overrides.
 */
private object HistoryType {
    val Title = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = KraftTypeScale.Title1,
    )
    val Count = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Caption2,
        fontFeatureSettings = "tnum",
    )
    val Clear = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = KraftTypeScale.Subheadline,
    )
    val Expression = TextStyle(
        fontFamily = KalcFontFamily,
        fontSize = KraftTypeScale.Subheadline,
        fontFeatureSettings = "tnum",
    )
    val Result = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = DisplayFontSizes.historyResult,
        fontFeatureSettings = "tnum",
    )
    val Time = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Caption1)
    val Section = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Caption1,
        letterSpacing = androidx.compose.ui.unit.TextUnit.Unspecified,
    )
    val EmptyTitle = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Title3,
    )
    val EmptyBody = HistoryRationale.copy(fontFamily = KalcFontFamily)
    val DialogTitle = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Headline,
    )
    val DialogAction = TextStyle(
        fontFamily = KalcFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = KraftTypeScale.Footnote,
    )
}

/** One row in the grouped history list: a date section header or a calculation. */
private sealed interface HistoryRow {
    data class Section(val label: String) : HistoryRow
    data class Entry(val entry: CalculationEntry) : HistoryRow
}

private fun groupByDay(history: List<CalculationEntry>): List<HistoryRow> {
    val rows = mutableListOf<HistoryRow>()
    var lastLabel: String? = null
    for (entry in history.sortedByDescending { it.timestamp }) {
        val label = dayLabel(entry.timestamp)
        if (label != lastLabel) {
            rows += HistoryRow.Section(label)
            lastLabel = label
        }
        rows += HistoryRow.Entry(entry)
    }
    return rows
}

private fun dayLabel(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val days = TimeUnit.MILLISECONDS.toDays(now - timestamp)
    if (days <= 0) return "TODAY"
    if (days == 1L) return "YESTERDAY"
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp)).uppercase(Locale.getDefault())
}

/**
 * History presented as a first-party sheet: a large title, a count, grouped inset cards and a
 * considered empty state. Rows spring in and out, swipe or tap to delete, and long-press copies
 * the calculation. Reduce Motion collapses every one of those transitions to a plain fade/snap.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistorySheet(
    history: List<CalculationEntry>,
    onClearAll: () -> Unit,
    onDeleteEntry: (Long) -> Unit,
    onSelectEntry: (CalculationEntry) -> Unit,
    modifier: Modifier = Modifier,
    colors: ThemeColors,
) {
    val reduceMotion = rememberReduceMotion()
    val haptics = LocalHapticFeedback.current
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background, KalcDesign.Sheet)
            .padding(top = KraftSpacing.Spacing8),
    ) {
        EntranceOnce(reduceMotion = reduceMotion) {
            HistoryHeader(
                count = history.size,
                onClearAll = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    confirmClear = true
                },
                colors = colors,
                reduceMotion = reduceMotion,
            )
        }

        val groupedRows = remember(history) { groupByDay(history) }
        AnimatedContent(
            targetState = history.isEmpty(),
            transitionSpec = {
                KalcDesign.sheetEnter(reduceMotion) togetherWith KalcDesign.sheetExit(reduceMotion)
            },
            label = "history content",
        ) { isEmpty ->
            if (isEmpty) {
                HistoryEmptyState(colors = colors, reduceMotion = reduceMotion)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(
                        horizontal = KraftSpacing.Spacing16,
                        vertical = KraftSpacing.Spacing8,
                    ),
                    verticalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing8),
                ) {
                    items(
                        items = groupedRows,
                        key = { row ->
                            when (row) {
                                is HistoryRow.Section -> "section_${row.label}"
                                is HistoryRow.Entry -> "${row.entry.timestamp}_${row.entry.expression.hashCode()}"
                            }
                        },
                    ) { row ->
                        when (row) {
                            is HistoryRow.Section -> HistorySectionHeader(row.label, colors)
                            is HistoryRow.Entry -> HistoryEntryRow(
                                entry = row.entry,
                                onSelect = { onSelectEntry(row.entry) },
                                onDelete = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDeleteEntry(row.entry.timestamp)
                                },
                                colors = colors,
                                reduceMotion = reduceMotion,
                                modifier = if (reduceMotion) Modifier else Modifier.animateItem(),
                            )
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        ClearAllDialog(
            count = history.size,
            onConfirm = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClearAll()
                confirmClear = false
            },
            onDismiss = { confirmClear = false },
            colors = colors,
        )
    }
}

/** Plays a row entrance once when the sheet is first composed; fades only under Reduce Motion. */
@Composable
private fun EntranceOnce(reduceMotion: Boolean, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(visible = visible, enter = KalcDesign.rowEnter(reduceMotion)) {
        content()
    }
}

@Composable
private fun HistoryHeader(
    count: Int,
    onClearAll: () -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KraftSpacing.Spacing20, vertical = KraftSpacing.Spacing12),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "History", style = HistoryType.Title, color = colors.textPrimary)
            if (count > 0) {
                Spacer(Modifier.width(KraftSpacing.Spacing8))
                CountBadge(count = count, colors = colors, reduceMotion = reduceMotion)
            }
        }
        if (count > 0) {
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
                animationSpec = KalcDesign.press(reduceMotion),
                label = "clear all press",
            )
            TextButton(
                onClick = onClearAll,
                modifier = Modifier
                    .heightIn(min = KraftSpacing.TouchTarget)
                    .graphicsLayer { scaleX = scale; scaleY = scale },
                interactionSource = interactionSource,
                colors = ButtonDefaults.textButtonColors(contentColor = colors.accentRed),
                contentPadding = PaddingValues(
                    horizontal = KraftSpacing.Spacing12,
                    vertical = KraftSpacing.Spacing8,
                ),
            ) {
                Text(text = "Clear all", style = HistoryType.Clear)
            }
        }
    }
}

@Composable
private fun HistorySectionHeader(label: String, colors: ThemeColors) {
    Text(
        text = label,
        style = HistoryType.Section,
        color = colors.textTertiary,
        modifier = Modifier.padding(
            start = KraftSpacing.Spacing4,
            top = KraftSpacing.Spacing12,
            bottom = KraftSpacing.Spacing4,
        ),
    )
}

@Composable
private fun CountBadge(count: Int, colors: ThemeColors, reduceMotion: Boolean) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.6f,
        animationSpec = KalcDesign.pop(reduceMotion),
        label = "count badge",
    )
    Surface(
        shape = KalcDesign.Control,
        color = colors.surfaceTertiary,
        modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        Text(
            text = count.toString(),
            style = HistoryType.Count,
            color = colors.textSecondary,
            modifier = Modifier.padding(
                horizontal = KraftSpacing.Spacing8,
                vertical = KraftSpacing.Spacing4,
            ),
        )
    }
}

@Composable
private fun HistoryEmptyState(colors: ThemeColors, reduceMotion: Boolean) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val scale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.8f,
        animationSpec = KalcDesign.entrance(reduceMotion),
        label = "empty state icon",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KraftSpacing.Spacing32, vertical = KraftSpacing.Spacing48),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(KraftSpacing.Spacing12),
    ) {
        Box(
            modifier = Modifier
                .size(KraftSpacing.Spacing64)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(KalcDesign.Key)
                .background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                modifier = Modifier.size(KraftIconSize.Large),
                tint = colors.textSecondary,
            )
        }
        Text(
            text = "No calculations yet",
            style = HistoryType.EmptyTitle,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Results you calculate will appear here.\nTap an entry to reload it.",
            style = HistoryType.EmptyBody,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Suppress("DEPRECATION") // LocalClipboardManager: the suspend-only replacement has no text helper yet.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun HistoryEntryRow(
    entry: CalculationEntry,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val timeLabel = remember(entry.timestamp) { relativeTime(entry.timestamp) }
    val dismissState = rememberSwipeToDismissBoxState()

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        onDismiss = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDelete()
            }
        },
        backgroundContent = {
            SwipeDeleteBackground(state = dismissState, colors = colors, reduceMotion = reduceMotion)
        },
        content = {
            HistoryEntryCard(
                entry = entry,
                timeLabel = timeLabel,
                onSelect = onSelect,
                onLongPress = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    clipboard.setText(AnnotatedString("${entry.expression} = ${entry.result}"))
                },
                onDelete = onDelete,
                colors = colors,
                reduceMotion = reduceMotion,
            )
        },
    )
}

@Composable
private fun SwipeDeleteBackground(
    state: SwipeToDismissBoxState,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    val target = if (state.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
        colors.accentRed
    } else {
        colors.surfaceTertiary
    }
    val background by animateColorAsState(
        targetValue = target,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium,
            )
        },
        label = "swipe delete background",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(KalcDesign.Card)
            .background(background)
            .padding(horizontal = KraftSpacing.Spacing20),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(KraftIconSize.Large),
            tint = colors.onAccent,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryEntryCard(
    entry: CalculationEntry,
    timeLabel: String,
    onSelect: () -> Unit,
    onLongPress: () -> Unit,
    onDelete: () -> Unit,
    colors: ThemeColors,
    reduceMotion: Boolean,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) KalcDesign.SheetPressScale else 1f,
        animationSpec = KalcDesign.press(reduceMotion),
        label = "history row press",
    )

    Surface(
        shape = KalcDesign.Card,
        color = colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(KraftSpacing.BorderWidth, colors.separator.copy(alpha = 0.5f), KalcDesign.Card)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onSelect,
                onLongClick = onLongPress,
            )
            .semantics {
                contentDescription = "${entry.expression} equals ${entry.result}. Tap to reload."
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = KraftSpacing.Spacing16,
                    end = KraftSpacing.Spacing8,
                    top = KraftSpacing.Spacing16,
                    bottom = KraftSpacing.Spacing16,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.expression,
                    style = HistoryType.Expression,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(KraftSpacing.Spacing4))
                Text(
                    text = formatHistoryResult(entry.result),
                    style = HistoryType.Result,
                    color = colors.textPrimary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(KraftSpacing.Spacing4))
                Text(text = timeLabel, style = HistoryType.Time, color = colors.textTertiary)
            }
            Spacer(Modifier.width(KraftSpacing.Spacing8))
            IconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDelete()
                },
                modifier = Modifier
                    .size(KraftSpacing.TouchTarget)
                    .semantics { contentDescription = "Delete ${entry.expression}" },
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete ${entry.expression}",
                    modifier = Modifier.size(KraftIconSize.Medium),
                    tint = colors.textTertiary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClearAllDialog(
    count: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    colors: ThemeColors,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = KalcDesign.Card,
        containerColor = colors.surface,
        titleContentColor = colors.textPrimary,
        textContentColor = colors.textSecondary,
        title = {
            Text(text = "Clear all history?", style = HistoryType.DialogTitle)
        },
        text = {
            Text(
                text = "This removes $count saved calculation${if (count == 1) "" else "s"}. " +
                    "This cannot be undone.",
                style = HistoryType.EmptyBody,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = KraftSpacing.TouchTarget),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.accentRed),
            ) {
                Text(text = "Clear", style = HistoryType.DialogAction)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = KraftSpacing.TouchTarget),
                colors = ButtonDefaults.textButtonColors(contentColor = colors.textSecondary),
            ) {
                Text(text = "Cancel", style = HistoryType.DialogAction)
            }
        },
    )
}

private fun formatHistoryResult(result: String): String {
    // Add thousand separators for display (engine output stays clean).
    return try {
        if (!result.matches(Regex("""^−?\d+(\.\d+)?$"""))) return result
        val isNeg = result.startsWith("−")
        val abs = if (isNeg) result.drop(1) else result
        val parts = abs.split(".")
        val intVal = parts[0].toLongOrNull() ?: return result
        if (intVal < 1000) return result
        val grouped = "%,d".format(Locale.US, intVal)
        val out = if (parts.size > 1) "$grouped.${parts[1]}" else grouped
        if (isNeg) "−$out" else out
    } catch (_: Exception) {
        result
    }
}

private fun relativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    if (diff < 0) return "just now"
    val mins = TimeUnit.MILLISECONDS.toMinutes(diff)
    if (mins < 1) return "just now"
    if (mins < 60) return "${mins}m ago"
    val hours = TimeUnit.MILLISECONDS.toHours(diff)
    if (hours < 24) return "${hours}h ago"
    val days = TimeUnit.MILLISECONDS.toDays(diff)
    if (days < 7) return "${days}d ago"
    return SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
}
