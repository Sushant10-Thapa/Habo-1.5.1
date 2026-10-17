package com.hostel.habo_minimalhabittracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hostel.habo_minimalhabittracker.data.model.HabitOutcome
import com.hostel.habo_minimalhabittracker.ui.theme.Error
import com.hostel.habo_minimalhabittracker.ui.theme.Success
import com.hostel.habo_minimalhabittracker.ui.theme.Warning
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnBackground
import com.hostel.habo_minimalhabittracker.ui.theme.themeOnSurfaceMuted
import com.hostel.habo_minimalhabittracker.ui.theme.themeOutline
import com.hostel.habo_minimalhabittracker.ui.theme.themeSurfaceVariant

@Composable
fun OutcomeSelector(
    current: HabitOutcome,
    onSelected: (HabitOutcome) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowSuccess: Boolean = true
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(HabitOutcome.SUCCESS, HabitOutcome.SKIPPED, HabitOutcome.FAILED).forEach { outcome ->
            val color = outcomeColor(outcome)
            val selected = current == outcome
            val optionEnabled = enabled && (outcome != HabitOutcome.SUCCESS || allowSuccess || selected)
            Surface(
                color = if (selected) color.copy(alpha = .16f) else themeSurfaceVariant(),
                contentColor = if (selected) color else themeOnSurfaceMuted(),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) color.copy(alpha = .55f) else themeOutline()),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).clickable(enabled = optionEnabled) {
                    onSelected(if (selected) HabitOutcome.PENDING else outcome)
                }
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text(outcome.emoji, fontWeight = FontWeight.Black)
                    Text(" ${outcome.label}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun OutcomeDonut(
    success: Int,
    failed: Int,
    skipped: Int,
    centerValue: String,
    centerLabel: String,
    modifier: Modifier = Modifier
) {
    val total = (success + failed + skipped).coerceAtLeast(1)
    val trackColor = themeSurfaceVariant()
    Box(modifier = modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(118.dp)) {
            val stroke = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, -90f, 360f, false, style = stroke)
            var start = -90f
            listOf(success to Success, skipped to Warning, failed to Error).forEach { (value, color) ->
                if (value > 0) {
                    val sweep = value.toFloat() / total * 360f
                    drawArc(color, start, (sweep - 4f).coerceAtLeast(1f), false, style = stroke)
                    start += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerValue, style = MaterialTheme.typography.headlineSmall, color = themeOnBackground(), fontWeight = FontWeight.Black)
            Text(centerLabel, style = MaterialTheme.typography.labelSmall, color = themeOnSurfaceMuted())
        }
    }
}

@Composable
fun outcomeColor(outcome: HabitOutcome): Color = when (outcome) {
    HabitOutcome.SUCCESS -> Success
    HabitOutcome.SKIPPED -> Warning
    HabitOutcome.FAILED -> Error
    HabitOutcome.PENDING -> MaterialTheme.colorScheme.primary
}
