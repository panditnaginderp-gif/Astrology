package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.example.data.YogaCategory
import com.example.ui.theme.LocalJyotishColors

/**
 * Subtle classical diamond-and-line manuscript ornament divider.
 */
@Composable
fun ManuscriptDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalJyotishColors.current.goldAccent.copy(alpha = 0.55f),
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp),
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondSize = 5.dp.toPx()

        drawLine(
            color = color.copy(alpha = 0.4f),
            start = Offset(0f, midY),
            end = Offset(midX - diamondSize * 2.2f, midY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = color.copy(alpha = 0.4f),
            start = Offset(midX + diamondSize * 2.2f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx(),
        )
        val path = Path().apply {
            moveTo(midX, midY - diamondSize)
            lineTo(midX + diamondSize, midY)
            lineTo(midX, midY + diamondSize)
            lineTo(midX - diamondSize, midY)
            close()
        }
        drawPath(path, color = color)
        drawCircle(color = color.copy(alpha = 0.6f), radius = 1.8.dp.toPx(), center = Offset(midX - diamondSize * 1.8f, midY))
        drawCircle(color = color.copy(alpha = 0.6f), radius = 1.8.dp.toPx(), center = Offset(midX + diamondSize * 1.8f, midY))
    }
}

@Composable
fun yogaCategoryColors(category: YogaCategory): Pair<Color, Color> {
    val jc = LocalJyotishColors.current
    return when (category) {
        YogaCategory.SHUBH -> jc.shubhAccent to jc.shubhContainer
        YogaCategory.ASHUBH -> jc.ashubhAccent to jc.ashubhContainer
        YogaCategory.MISHRIT -> jc.mishritAccent to jc.mishritContainer
    }
}

@Composable
fun CategoryBadge(
    label: String,
    textColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(99.dp),
        modifier = modifier,
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 22.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
                )
                androidx.compose.foundation.layout.Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        trailing?.invoke()
    }
}
