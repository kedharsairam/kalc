package com.kraft.calculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcMetrics
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale
import com.kraft.ui.tokens.KraftIconSize

private val PrivacyTitle = TextStyle(
    fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold, fontSize = KraftTypeScale.Body,
)
private val PrivacyBody = TextStyle(fontFamily = KalcFontFamily, fontSize = KraftTypeScale.Footnote)

/** Local privacy summary, the full policy also lives in PRIVACY.md in the repository. */
@Composable
fun PrivacyScreen(onBack: () -> Unit, colors: ThemeColors) {
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = KraftSpacing.Spacing16)
            .padding(bottom = KraftSpacing.Spacing32),
    ) {
        Row(
            Modifier.height(KraftSpacing.Spacing56),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBack()
            }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = colors.textSecondary)
            }
            Spacer(Modifier.width(KraftSpacing.Spacing8))
            Text("Privacy", style = PrivacyTitle.copy(fontSize = KraftTypeScale.Title2), color = colors.textPrimary)
        }
        Spacer(Modifier.height(KraftSpacing.Spacing16))
        Column(
            Modifier.fillMaxSize().clip(KalcDesign.Card).background(colors.surface)
                .padding(vertical = KraftSpacing.Spacing4),
        ) {
            PrivacyItem(Icons.Outlined.Lock, "On your device",
                "Expressions, results, settings, and encrypted history are stored locally.", colors)
            HorizontalDivider(thickness = KalcMetrics.Hairline,
                color = colors.separator.copy(alpha = 0.5f),
                modifier = Modifier.padding(start = KraftSpacing.Spacing64))
            PrivacyItem(Icons.Outlined.Link, "Two network requests",
                "The Currency converter fetches public exchange rates from jsDelivr. Check for updates asks GitHub for the latest release. Both are user initiated and send nothing personal.", colors)
            HorizontalDivider(thickness = KalcMetrics.Hairline,
                color = colors.separator.copy(alpha = 0.5f),
                modifier = Modifier.padding(start = KraftSpacing.Spacing64))
            PrivacyItem(Icons.Outlined.PersonOff, "No accounts or analytics",
                "Kalc has no sign-in, no tracking, no ads, and no crash reporting.", colors)
            HorizontalDivider(thickness = KalcMetrics.Hairline,
                color = colors.separator.copy(alpha = 0.5f),
                modifier = Modifier.padding(start = KraftSpacing.Spacing64))
            PrivacyItem(Icons.Outlined.Link, "Support links",
                "Opening GitHub or Buy Me a Coffee launches your browser; Kalc itself does not contact them.", colors)
            HorizontalDivider(thickness = KalcMetrics.Hairline,
                color = colors.separator.copy(alpha = 0.5f),
                modifier = Modifier.padding(start = KraftSpacing.Spacing64))
            PrivacyItem(Icons.Outlined.CloudOff, "Backups",
                "Android backup rules exclude app data. Your history is encrypted on device.", colors)
        }
        Spacer(Modifier.height(KraftSpacing.Spacing16))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Info, null, tint = colors.textTertiary, modifier = Modifier.size(KraftIconSize.Small))
            Spacer(Modifier.width(KraftSpacing.Spacing4))
            Text("Full policy: PRIVACY.md in the repository", style = PrivacyBody, color = colors.textTertiary)
        }
    }
}

@Composable
private fun PrivacyItem(icon: ImageVector, title: String, body: String, colors: ThemeColors) {
    Row(
        Modifier.fillMaxSize().heightIn(min = KraftSpacing.Spacing64)
            .padding(horizontal = KraftSpacing.Spacing12, vertical = KraftSpacing.Spacing12),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(KraftSpacing.Spacing40).clip(KalcDesign.Control).background(colors.surfaceTertiary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = colors.textSecondary)
        }
        Spacer(Modifier.width(KraftSpacing.Spacing12))
        Column(Modifier.weight(1f)) {
            Text(title, style = PrivacyTitle, color = colors.textPrimary)
            Spacer(Modifier.height(KraftSpacing.Spacing4))
            Text(body, style = PrivacyBody, color = colors.textSecondary)
        }
    }
}