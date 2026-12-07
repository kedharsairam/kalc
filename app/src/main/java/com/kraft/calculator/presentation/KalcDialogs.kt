package com.kraft.calculator.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.kraft.calculator.ui.theme.KalcDesign
import com.kraft.calculator.ui.theme.KalcFontFamily
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale

/** Kalc-styled confirmation dialog, replacing Material's stock AlertDialog chrome. */
@Composable
fun KalcConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String = "Confirm",
    colors: ThemeColors,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = KalcDesign.Card,
            color = colors.surface,
            modifier = Modifier.fillMaxWidth().padding(KraftSpacing.Spacing16),
        ) {
            Column(Modifier.padding(KraftSpacing.Spacing24)) {
                Text(title, style = androidx.compose.ui.text.TextStyle(
                    fontFamily = KalcFontFamily, fontWeight = FontWeight.SemiBold,
                    fontSize = KraftTypeScale.Title2,
                ), color = colors.textPrimary)
                Spacer(Modifier.height(KraftSpacing.Spacing12))
                Text(body, color = colors.textSecondary)
                Spacer(Modifier.height(KraftSpacing.Spacing24))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = colors.textSecondary) }
                    Spacer(Modifier.width(KraftSpacing.Spacing8))
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentOrange,
                            contentColor = colors.onAccent,
                        ),
                    ) { Text(confirmLabel) }
                }
            }
        }
    }
}
