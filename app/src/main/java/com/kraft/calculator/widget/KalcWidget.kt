package com.kraft.calculator.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.DayNightColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.kraft.calculator.MainActivity
import com.kraft.ui.tokens.KraftColors
import com.kraft.calculator.ui.theme.WidgetOrangeDay
import com.kraft.calculator.ui.theme.WidgetOnOrange
import com.kraft.ui.tokens.KraftRadius
import com.kraft.ui.tokens.KraftSpacing
import com.kraft.ui.tokens.KraftTypeScale

/*
 * The widget is a launcher, not a second engine. Its readout is an idle "0": nothing on the
 * home screen pretends to have calculated anything. Everything below is system-appearance
 * driven — surfaces, text and the hairline come from GlanceTheme, which follows light/dark.
 * Only the single action carries colour, the same orange accent the app uses for its keys.
 */
private val WidgetOrange = DayNightColorProvider(
    day = WidgetOrangeDay,
    night = KraftColors.AuroraOrange,
)


class KalcWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent()
            }
        }
    }

    @Composable
    private fun WidgetContent() {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .cornerRadius(KraftRadius.Standard)
                .padding(KraftSpacing.Spacing8)
                .semantics { contentDescription = "Kalc widget. Opens the calculator app." },
            verticalAlignment = Alignment.Vertical.Top,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Text(
                    text = "Kalc",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = KraftTypeScale.WidgetBody,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                // A compact clickable box instead of Glance's stock Button: the Button's fixed
                // height eats most of a 110dp-tall widget and clips the readout at 2x text.
                Box(
                    modifier = GlanceModifier
                        .background(WidgetOrange)
                        .cornerRadius(KraftRadius.Small)
                        .padding(horizontal = KraftSpacing.Spacing8, vertical = KraftSpacing.Spacing4)
                        .clickable(actionStartActivity<MainActivity>())
                        .semantics { contentDescription = "Open Kalc" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Open",
                        style = TextStyle(
                            color = ColorProvider(WidgetOnOrange),
                            fontSize = KraftTypeScale.Caption1,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(KraftSpacing.Spacing4))
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .height(KraftSpacing.BorderWidth)
                    .background(GlanceTheme.colors.outline),
            ) {}

            Spacer(modifier = GlanceModifier.height(KraftSpacing.Spacing4))
            Box(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .background(GlanceTheme.colors.surfaceVariant)
                    .cornerRadius(KraftRadius.Small)
                    .padding(horizontal = KraftSpacing.Spacing8),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "0",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = KraftTypeScale.Title3,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.End,
                    ),
                    modifier = GlanceModifier.fillMaxWidth(),
                    maxLines = 1,
                )
            }
        }
    }
}

class KalcWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KalcWidget()
}
