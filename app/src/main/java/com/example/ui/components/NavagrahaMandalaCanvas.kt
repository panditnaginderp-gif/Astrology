package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrahaInfo
import com.example.data.NocturneInteractiveData
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Interactive Navagraha celestial mandala ported from the attached Nocturne HTML treatise.
 * Tapping any planet node selects it and updates its brass spoke & classical notes.
 */
@Composable
fun NavagrahaMandalaCanvas(
    grahas: List<GrahaInfo>,
    selectedGrahaId: String,
    onSelectGraha: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()

    val outerRingColor = colorScheme.outlineVariant
    val innerRingColor = colorScheme.outline
    val brassColor = colorScheme.primary
    val brassContainer = colorScheme.primaryContainer
    val centerFill = colorScheme.surfaceContainer
    val nodeFill = colorScheme.surfaceContainerLow
    val textPrimary = colorScheme.onSurface
    val textMuted = colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("navagraha_mandala_canvas")
            .semantics { contentDescription = "नवग्रह आकाशीय मंडल आरेख" }
            .pointerInput(grahas) {
                detectTapGestures { offset ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val minDim = minOf(size.width, size.height).toFloat()
                    val orbitR = minDim * 0.34f
                    val hitRadius = minDim * 0.11f

                    grahas.forEach { graha ->
                        val meta = NocturneInteractiveData.mandalaPlanets[graha.id] ?: return@forEach
                        val rad = Math.toRadians(meta.angleDeg.toDouble())
                        val px = cx + (orbitR * cos(rad)).toFloat()
                        val py = cy + (orbitR * sin(rad)).toFloat()
                        if (hypot(offset.x - px, offset.y - py) <= hitRadius) {
                            onSelectGraha(graha.id)
                            return@detectTapGestures
                        }
                    }
                }
            },
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val minDim = size.minDimension
        val outerR = minDim * 0.42f
        val midR = minDim * 0.34f
        val innerR = minDim * 0.25f
        val hubR = minDim * 0.135f

        // Outer dashed orbital ring
        drawCircle(
            color = outerRingColor,
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(
                width = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
            ),
        )
        // Inner orbital ring
        drawCircle(
            color = innerRingColor,
            radius = innerR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx()),
        )

        // Spokes from hub to each planet node
        grahas.forEach { graha ->
            val meta = NocturneInteractiveData.mandalaPlanets[graha.id] ?: return@forEach
            val rad = Math.toRadians(meta.angleDeg.toDouble())
            val px = cx + (midR * cos(rad)).toFloat()
            val py = cy + (midR * sin(rad)).toFloat()
            val isSelected = graha.id == selectedGrahaId
            drawLine(
                color = if (isSelected) brassColor else outerRingColor,
                start = Offset(cx, cy),
                end = Offset(px, py),
                strokeWidth = if (isSelected) 2.dp.toPx() else 1.dp.toPx(),
                pathEffect = if (isSelected) null else PathEffect.dashPathEffect(floatArrayOf(7f, 7f), 0f),
            )
        }

        // Center Lagna Hub
        drawCircle(color = centerFill, radius = hubR, center = Offset(cx, cy))
        drawCircle(
            color = brassColor,
            radius = hubR,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6.dp.toPx()),
        )

        val hubTitle = textMeasurer.measure(
            text = "लग्न",
            style = TextStyle(
                fontFamily = NotoSerifDevanagari,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = brassColor,
                textAlign = TextAlign.Center,
            ),
        )
        val hubSub = textMeasurer.measure(
            text = "केंद्र",
            style = TextStyle(
                fontFamily = NotoSansDevanagari,
                fontSize = 10.sp,
                color = textMuted,
                textAlign = TextAlign.Center,
            ),
        )
        drawText(
            textLayoutResult = hubTitle,
            topLeft = Offset(cx - hubTitle.size.width / 2f, cy - hubTitle.size.height * 0.72f),
        )
        drawText(
            textLayoutResult = hubSub,
            topLeft = Offset(cx - hubSub.size.width / 2f, cy + 2.dp.toPx()),
        )

        // Draw 9 Planet Nodes
        grahas.forEach { graha ->
            val meta = NocturneInteractiveData.mandalaPlanets[graha.id] ?: return@forEach
            val rad = Math.toRadians(meta.angleDeg.toDouble())
            val px = cx + (midR * cos(rad)).toFloat()
            val py = cy + (midR * sin(rad)).toFloat()
            val isSelected = graha.id == selectedGrahaId
            val nodeR = if (isSelected) minDim * 0.088f else minDim * 0.07f
            val accent = Color(meta.accentHex)

            drawCircle(
                color = if (isSelected) brassContainer else nodeFill,
                radius = nodeR,
                center = Offset(px, py),
            )
            drawCircle(
                color = if (isSelected) brassColor else accent,
                radius = nodeR,
                center = Offset(px, py),
                style = Stroke(width = if (isSelected) 2.5.dp.toPx() else 1.4.dp.toPx()),
            )

            val label = textMeasurer.measure(
                text = graha.name,
                style = TextStyle(
                    fontFamily = NotoSansDevanagari,
                    fontSize = if (isSelected) 11.5.sp else 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) brassColor else textPrimary,
                    textAlign = TextAlign.Center,
                ),
            )
            drawText(
                textLayoutResult = label,
                topLeft = Offset(px - label.size.width / 2f, py - label.size.height / 2f),
            )
        }
    }
}
