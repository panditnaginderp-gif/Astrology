package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.ui.theme.LocalJyotishColors
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari

enum class KundaliChartStyle(val labelHindi: String, val testKey: String) {
    NORTH_INDIAN("उत्तर भारतीय", "north"),
    SOUTH_INDIAN("दक्षिण भारतीय", "south"),
    BOTH("दोनों चक्र", "both"),
}

internal data class HouseGeometry(
    val house: Int,
    val polygon: List<Pair<Float, Float>>,
    val labelCenter: Pair<Float, Float>,
    val rashiPos: Pair<Float, Float>,
    val houseBadgePos: Pair<Float, Float>,
)

internal val NorthIndianHouses = listOf(
    HouseGeometry(1, listOf(0.5f to 0f, 0.75f to 0.25f, 0.5f to 0.5f, 0.25f to 0.25f), 0.50f to 0.25f, 0.50f to 0.425f, 0.50f to 0.085f),
    HouseGeometry(2, listOf(0f to 0f, 0.5f to 0f, 0.25f to 0.25f), 0.26f to 0.115f, 0.25f to 0.20f, 0.155f to 0.042f),
    HouseGeometry(3, listOf(0f to 0f, 0.25f to 0.25f, 0f to 0.5f), 0.095f to 0.27f, 0.195f to 0.25f, 0.058f to 0.135f),
    HouseGeometry(4, listOf(0f to 0.5f, 0.25f to 0.25f, 0.5f to 0.5f, 0.25f to 0.75f), 0.255f to 0.50f, 0.42f to 0.50f, 0.085f to 0.50f),
    HouseGeometry(5, listOf(0f to 0.5f, 0.25f to 0.75f, 0f to 1f), 0.095f to 0.73f, 0.195f to 0.75f, 0.058f to 0.865f),
    HouseGeometry(6, listOf(0f to 1f, 0.25f to 0.75f, 0.5f to 1f), 0.26f to 0.885f, 0.25f to 0.80f, 0.155f to 0.958f),
    HouseGeometry(7, listOf(0.5f to 0.5f, 0.75f to 0.75f, 0.5f to 1f, 0.25f to 0.75f), 0.50f to 0.75f, 0.50f to 0.575f, 0.50f to 0.915f),
    HouseGeometry(8, listOf(0.5f to 1f, 0.75f to 0.75f, 1f to 1f), 0.74f to 0.885f, 0.75f to 0.80f, 0.845f to 0.958f),
    HouseGeometry(9, listOf(1f to 1f, 0.75f to 0.75f, 1f to 0.5f), 0.905f to 0.73f, 0.805f to 0.75f, 0.942f to 0.865f),
    HouseGeometry(10, listOf(0.5f to 0.5f, 0.75f to 0.25f, 1f to 0.5f, 0.75f to 0.75f), 0.745f to 0.50f, 0.58f to 0.50f, 0.915f to 0.50f),
    HouseGeometry(11, listOf(1f to 0.5f, 0.75f to 0.25f, 1f to 0f), 0.905f to 0.27f, 0.805f to 0.25f, 0.942f to 0.135f),
    HouseGeometry(12, listOf(1f to 0f, 0.75f to 0.25f, 0.5f to 0f), 0.74f to 0.115f, 0.75f to 0.20f, 0.845f to 0.042f),
)

// Fixed clockwise Rashi grid positions in the classic 4×4 South Indian chart (1 = Aries..12 = Pisces)
internal data class SouthRashiCell(
    val rashiNumber: Int,
    val rashiShortHindi: String,
    val col: Int,
    val row: Int,
)

internal val SouthIndianCells = listOf(
    SouthRashiCell(12, "मीन", 0, 0),
    SouthRashiCell(1, "मेष", 1, 0),
    SouthRashiCell(2, "वृष", 2, 0),
    SouthRashiCell(3, "मिथु", 3, 0),
    SouthRashiCell(4, "कर्क", 3, 1),
    SouthRashiCell(5, "सिंह", 3, 2),
    SouthRashiCell(6, "कन्या", 3, 3),
    SouthRashiCell(7, "तुला", 2, 3),
    SouthRashiCell(8, "वृश्चि", 1, 3),
    SouthRashiCell(9, "धनु", 0, 3),
    SouthRashiCell(10, "मकर", 0, 2),
    SouthRashiCell(11, "कुंभ", 0, 1),
)

internal val RashiShortNames = listOf(
    "मेष", "वृष", "मिथुन", "कर्क", "सिंह", "कन्या",
    "तुला", "वृश्चिक", "धनु", "मकर", "कुंभ", "मीन",
)

private fun isPointInPolygon(px: Float, py: Float, polygon: List<Pair<Float, Float>>): Boolean {
    var inside = false
    var j = polygon.lastIndex
    for (i in polygon.indices) {
        val (xi, yi) = polygon[i]
        val (xj, yj) = polygon[j]
        val intersect = ((yi > py) != (yj > py)) &&
            (px < (xj - xi) * (py - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

fun toDevanagariDigits(num: Int): String {
    val map = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return num.toString().map { ch ->
        if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
}

/**
 * Interactive style switcher + legend + North/South/Both Kundali chart renderer.
 */
@Composable
fun AdaptiveKundaliChart(
    style: KundaliChartStyle,
    onStyleChange: (KundaliChartStyle) -> Unit,
    lagnaRashiNumber: Int,
    housePlanets: Map<Int, List<String>>,
    modifier: Modifier = Modifier,
    primaryHighlights: Set<Int> = emptySet(),
    secondaryHighlights: Set<Int> = emptySet(),
    selectedHouse: Int? = null,
    axisPair: Pair<Int, Int>? = null,
    axisColor: Color? = null,
    centerTitle: String = "राशि चक्र",
    onHouseClick: ((Int) -> Unit)? = null,
    contentDesc: String = "जन्मकुंडली चक्र",
) {
    val jc = LocalJyotishColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Style Toggle Row (48dp touch targets via FilterChip)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            KundaliChartStyle.entries.forEach { option ->
                FilterChip(
                    selected = style == option,
                    onClick = { onStyleChange(option) },
                    label = {
                        Text(
                            text = option.labelHindi,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (style == option) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("chart_style_${option.testKey}"),
                )
            }
        }

        // Animated Chart Area
        Crossfade(
            targetState = style,
            animationSpec = tween(durationMillis = 260),
            label = "kundali_style_switch",
        ) { activeStyle ->
            when (activeStyle) {
                KundaliChartStyle.NORTH_INDIAN -> {
                    NorthIndianKundaliChart(
                        lagnaRashiNumber = lagnaRashiNumber,
                        housePlanets = housePlanets,
                        primaryHighlights = primaryHighlights,
                        secondaryHighlights = secondaryHighlights,
                        selectedHouse = selectedHouse,
                        axisPair = axisPair,
                        axisColor = axisColor,
                        showHouseNumbers = true,
                        onHouseClick = onHouseClick,
                        modifier = Modifier.widthIn(max = 326.dp),
                        contentDesc = "$contentDesc (उत्तर भारतीय)",
                    )
                }

                KundaliChartStyle.SOUTH_INDIAN -> {
                    SouthIndianKundaliChart(
                        lagnaRashiNumber = lagnaRashiNumber,
                        housePlanets = housePlanets,
                        primaryHighlights = primaryHighlights,
                        secondaryHighlights = secondaryHighlights,
                        selectedHouse = selectedHouse,
                        axisPair = axisPair,
                        axisColor = axisColor,
                        centerTitle = centerTitle,
                        showHouseNumbers = true,
                        onHouseClick = onHouseClick,
                        modifier = Modifier.widthIn(max = 326.dp),
                        contentDesc = "$contentDesc (दक्षिण भारतीय)",
                    )
                }

                KundaliChartStyle.BOTH -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val sideBySide = maxWidth >= 560.dp
                        if (sideBySide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                LabeledChartFrame(
                                    title = "उत्तर भारतीय (हीरा चक्र)",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    NorthIndianKundaliChart(
                                        lagnaRashiNumber = lagnaRashiNumber,
                                        housePlanets = housePlanets,
                                        primaryHighlights = primaryHighlights,
                                        secondaryHighlights = secondaryHighlights,
                                        selectedHouse = selectedHouse,
                                        axisPair = axisPair,
                                        axisColor = axisColor,
                                        showHouseNumbers = true,
                                        onHouseClick = onHouseClick,
                                        contentDesc = "$contentDesc (उत्तर भारतीय)",
                                    )
                                }
                                LabeledChartFrame(
                                    title = "दक्षिण भारतीय (वर्ग चक्र)",
                                    modifier = Modifier.weight(1f),
                                ) {
                                    SouthIndianKundaliChart(
                                        lagnaRashiNumber = lagnaRashiNumber,
                                        housePlanets = housePlanets,
                                        primaryHighlights = primaryHighlights,
                                        secondaryHighlights = secondaryHighlights,
                                        selectedHouse = selectedHouse,
                                        axisPair = axisPair,
                                        axisColor = axisColor,
                                        centerTitle = centerTitle,
                                        showHouseNumbers = true,
                                        onHouseClick = onHouseClick,
                                        contentDesc = "$contentDesc (दक्षिण भारतीय)",
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                LabeledChartFrame(
                                    title = "उत्तर भारतीय (हीरा चक्र)",
                                    modifier = Modifier.widthIn(max = 310.dp),
                                ) {
                                    NorthIndianKundaliChart(
                                        lagnaRashiNumber = lagnaRashiNumber,
                                        housePlanets = housePlanets,
                                        primaryHighlights = primaryHighlights,
                                        secondaryHighlights = secondaryHighlights,
                                        selectedHouse = selectedHouse,
                                        axisPair = axisPair,
                                        axisColor = axisColor,
                                        showHouseNumbers = true,
                                        onHouseClick = onHouseClick,
                                        contentDesc = "$contentDesc (उत्तर भारतीय)",
                                    )
                                }
                                LabeledChartFrame(
                                    title = "दक्षिण भारतीय (वर्ग चक्र)",
                                    modifier = Modifier.widthIn(max = 310.dp),
                                ) {
                                    SouthIndianKundaliChart(
                                        lagnaRashiNumber = lagnaRashiNumber,
                                        housePlanets = housePlanets,
                                        primaryHighlights = primaryHighlights,
                                        secondaryHighlights = secondaryHighlights,
                                        selectedHouse = selectedHouse,
                                        axisPair = axisPair,
                                        axisColor = axisColor,
                                        centerTitle = centerTitle,
                                        showHouseNumbers = true,
                                        onHouseClick = onHouseClick,
                                        contentDesc = "$contentDesc (दक्षिण भारतीय)",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clear Legend Row
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendSwatch(color = jc.goldAccent, label = "१–१२ राशि")
                LegendSwatch(color = MaterialTheme.colorScheme.tertiary, label = "भा = भाव संख्या")
                if (primaryHighlights.isNotEmpty()) {
                    LegendSwatch(color = jc.shubhAccent, label = "मुख्य भाव")
                }
            }
        }
    }
}

@Composable
private fun LabeledChartFrame(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.tertiary,
        )
        content()
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Interactive North-Indian diamond birth chart (उत्तर भारतीय जन्मकुंडली).
 * Displays both the Rashi number (inner vertex) and clear house number badges (भा१–भा१२).
 */
@Composable
fun NorthIndianKundaliChart(
    modifier: Modifier = Modifier,
    lagnaRashiNumber: Int = 9, // Default Dhanu Lagna (9)
    housePlanets: Map<Int, List<String>> = emptyMap(),
    primaryHighlights: Set<Int> = emptySet(),
    secondaryHighlights: Set<Int> = emptySet(),
    selectedHouse: Int? = null,
    axisPair: Pair<Int, Int>? = null,
    axisColor: Color? = null,
    compact: Boolean = false,
    showHouseNumbers: Boolean = true,
    onHouseClick: ((Int) -> Unit)? = null,
    contentDesc: String = "उत्तर भारतीय जन्मकुंडली चक्र",
) {
    val colorScheme = MaterialTheme.colorScheme
    val jyotish = LocalJyotishColors.current
    val textMeasurer = rememberTextMeasurer()

    val boardBg = colorScheme.surfaceContainerLowest
    val borderStroke = jyotish.goldAccent
    val innerStroke = jyotish.goldAccent.copy(alpha = 0.68f)
    val primaryFill = jyotish.shubhContainer.copy(alpha = if (jyotish.isDark) 0.85f else 0.9f)
    val secondaryFill = colorScheme.secondaryContainer.copy(alpha = if (jyotish.isDark) 0.52f else 0.62f)
    val selectedFill = colorScheme.primaryContainer.copy(alpha = 0.88f)
    val rashiTextColor = jyotish.goldAccent.copy(alpha = 0.92f)
    val houseBadgeBg = colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)
    val houseBadgeBorder = colorScheme.tertiary.copy(alpha = 0.45f)
    val houseBadgeText = colorScheme.tertiary
    val planetTextColor = colorScheme.onSurface
    val finalAxisColor = axisColor ?: jyotish.goldAccent

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("kundali_chart_canvas")
            .semantics { contentDescription = contentDesc }
            .then(
                if (onHouseClick != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val nx = (offset.x / size.width).coerceIn(0f, 1f)
                            val ny = (offset.y / size.height).coerceIn(0f, 1f)
                            NorthIndianHouses.firstOrNull { isPointInPolygon(nx, ny, it.polygon) }
                                ?.let { onHouseClick(it.house) }
                        }
                    }
                } else {
                    Modifier
                }
            ),
    ) {
        val w = size.width
        val h = size.height
        val pad = 4.dp.toPx()
        val innerW = w - pad * 2
        val innerH = h - pad * 2

        fun pt(fx: Float, fy: Float) = Offset(pad + fx * innerW, pad + fy * innerH)

        // Background
        drawRect(color = boardBg, topLeft = Offset(pad, pad), size = Size(innerW, innerH))

        // Fill highlighted / selected houses
        NorthIndianHouses.forEach { houseGeo ->
            val fill = when {
                houseGeo.house == selectedHouse -> selectedFill
                houseGeo.house in primaryHighlights -> primaryFill
                houseGeo.house in secondaryHighlights -> secondaryFill
                else -> null
            }
            if (fill != null) {
                val path = Path().apply {
                    val first = pt(houseGeo.polygon.first().first, houseGeo.polygon.first().second)
                    moveTo(first.x, first.y)
                    houseGeo.polygon.drop(1).forEach { (fx, fy) ->
                        val p = pt(fx, fy)
                        lineTo(p.x, p.y)
                    }
                    close()
                }
                drawPath(path = path, color = fill)
            }
        }

        // Optional connecting axis line
        if (axisPair != null) {
            val hA = NorthIndianHouses.find { it.house == axisPair.first }
            val hB = NorthIndianHouses.find { it.house == axisPair.second }
            if (hA != null && hB != null) {
                drawLine(
                    color = finalAxisColor,
                    start = pt(hA.labelCenter.first, hA.labelCenter.second),
                    end = pt(hB.labelCenter.first, hB.labelCenter.second),
                    strokeWidth = (if (compact) 2.dp else 2.4.dp).toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                )
            }
        }

        // Structural frame lines (outer double border + diagonals + inner diamond)
        val outerStrokeWidth = (if (compact) 1.5.dp else 2.2.dp).toPx()
        val innerStrokeWidth = (if (compact) 1.dp else 1.35.dp).toPx()

        drawRect(
            color = borderStroke,
            topLeft = Offset(pad, pad),
            size = Size(innerW, innerH),
            style = Stroke(width = outerStrokeWidth),
        )
        if (!compact) {
            val inset = 3.dp.toPx()
            drawRect(
                color = borderStroke.copy(alpha = 0.35f),
                topLeft = Offset(pad + inset, pad + inset),
                size = Size(innerW - inset * 2, innerH - inset * 2),
                style = Stroke(width = 0.9.dp.toPx()),
            )
        }
        // Diagonals
        drawLine(innerStroke, pt(0f, 0f), pt(1f, 1f), strokeWidth = innerStrokeWidth)
        drawLine(innerStroke, pt(1f, 0f), pt(0f, 1f), strokeWidth = innerStrokeWidth)
        // Inner diamond
        val diamond = Path().apply {
            moveTo(pt(0.5f, 0f).x, pt(0.5f, 0f).y)
            lineTo(pt(1f, 0.5f).x, pt(1f, 0.5f).y)
            lineTo(pt(0.5f, 1f).x, pt(0.5f, 1f).y)
            lineTo(pt(0f, 0.5f).x, pt(0f, 0.5f).y)
            close()
        }
        drawPath(diamond, color = innerStroke, style = Stroke(width = innerStrokeWidth))

        val rashiStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = if (compact) 8.5.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            color = rashiTextColor,
            textAlign = TextAlign.Center,
        )
        val badgeStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            color = houseBadgeText,
            textAlign = TextAlign.Center,
        )
        val planetStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = if (compact) 9.sp else 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = planetTextColor,
            textAlign = TextAlign.Center,
            lineHeight = if (compact) 11.sp else 14.sp,
        )

        NorthIndianHouses.forEach { houseGeo ->
            // Rashi Number (inner diamond vertex)
            val rashiNum = ((lagnaRashiNumber - 1 + (houseGeo.house - 1)) % 12) + 1
            val rLayout = textMeasurer.measure(toDevanagariDigits(rashiNum), style = rashiStyle)
            val rPos = pt(houseGeo.rashiPos.first, houseGeo.rashiPos.second)
            drawText(
                textLayoutResult = rLayout,
                topLeft = Offset(rPos.x - rLayout.size.width / 2f, rPos.y - rLayout.size.height / 2f),
            )

            // Clear House Number Badge (भा१..भा१२, with लग्न marker on House 1)
            if (showHouseNumbers && !compact) {
                val badgeLabel = if (houseGeo.house == 1) "लग्न · भा१" else "भा${toDevanagariDigits(houseGeo.house)}"
                val bLayout = textMeasurer.measure(badgeLabel, style = badgeStyle)
                val bPos = pt(houseGeo.houseBadgePos.first, houseGeo.houseBadgePos.second)
                val hp = 3.5.dp.toPx()
                val vp = 1.dp.toPx()
                val pillW = bLayout.size.width + hp * 2
                val pillH = bLayout.size.height + vp * 2
                val topLeft = Offset(bPos.x - pillW / 2f, bPos.y - pillH / 2f)
                drawRoundRect(
                    color = if (houseGeo.house == 1) colorScheme.primaryContainer.copy(alpha = 0.92f) else houseBadgeBg,
                    topLeft = topLeft,
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
                drawRoundRect(
                    color = if (houseGeo.house == 1) colorScheme.primary.copy(alpha = 0.65f) else houseBadgeBorder,
                    topLeft = topLeft,
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = 0.7.dp.toPx()),
                )
                drawText(
                    textLayoutResult = bLayout,
                    topLeft = Offset(topLeft.x + hp, topLeft.y + vp),
                )
            }

            // Planets inside house (compact stacking for 3+ planets)
            val planets = housePlanets[houseGeo.house].orEmpty()
            if (planets.isNotEmpty()) {
                val pText = if (planets.size >= 4 && !compact) {
                    planets.chunked(2).joinToString("\n") { it.joinToString(" ") }
                } else {
                    planets.joinToString("\n")
                }
                val dynStyle = if (planets.size >= 4 && !compact) {
                    planetStyle.copy(fontSize = 9.5.sp, lineHeight = 12.sp)
                } else {
                    planetStyle
                }
                val pLayout = textMeasurer.measure(pText, style = dynStyle)
                val pPos = pt(houseGeo.labelCenter.first, houseGeo.labelCenter.second)
                drawText(
                    textLayoutResult = pLayout,
                    topLeft = Offset(pPos.x - pLayout.size.width / 2f, pPos.y - pLayout.size.height / 2f),
                )
            }
        }
    }
}

/**
 * Interactive South-Indian square birth chart (दक्षिण भारतीय राशि चक्र).
 * Fixed clockwise signs (Pisces top-left -> Aquarius middle-left), open 2×2 center courtyard,
 * classic diagonal Lagna slash mark, and explicit house number badges (भा१–भा१२).
 */
@Composable
fun SouthIndianKundaliChart(
    modifier: Modifier = Modifier,
    lagnaRashiNumber: Int = 9,
    housePlanets: Map<Int, List<String>> = emptyMap(),
    primaryHighlights: Set<Int> = emptySet(),
    secondaryHighlights: Set<Int> = emptySet(),
    selectedHouse: Int? = null,
    axisPair: Pair<Int, Int>? = null,
    axisColor: Color? = null,
    centerTitle: String = "राशि चक्र",
    compact: Boolean = false,
    showHouseNumbers: Boolean = true,
    onHouseClick: ((Int) -> Unit)? = null,
    contentDesc: String = "दक्षिण भारतीय राशि चक्र",
) {
    val colorScheme = MaterialTheme.colorScheme
    val jyotish = LocalJyotishColors.current
    val textMeasurer = rememberTextMeasurer()

    val boardBg = colorScheme.surfaceContainerLowest
    val borderStroke = jyotish.goldAccent
    val gridStroke = jyotish.goldAccent.copy(alpha = 0.65f)
    val primaryFill = jyotish.shubhContainer.copy(alpha = if (jyotish.isDark) 0.85f else 0.9f)
    val secondaryFill = colorScheme.secondaryContainer.copy(alpha = if (jyotish.isDark) 0.52f else 0.62f)
    val selectedFill = colorScheme.primaryContainer.copy(alpha = 0.88f)
    val centerBg = colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
    val finalAxisColor = axisColor ?: jyotish.goldAccent

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("south_indian_kundali_chart")
            .semantics { contentDescription = contentDesc }
            .then(
                if (onHouseClick != null) {
                    Modifier.pointerInput(lagnaRashiNumber) {
                        detectTapGestures { offset ->
                            val col = ((offset.x / size.width) * 4f).toInt().coerceIn(0, 3)
                            val row = ((offset.y / size.height) * 4f).toInt().coerceIn(0, 3)
                            val cell = SouthIndianCells.firstOrNull { it.col == col && it.row == row }
                            if (cell != null) {
                                val house = ((cell.rashiNumber - lagnaRashiNumber + 12) % 12) + 1
                                onHouseClick(house)
                            }
                        }
                    }
                } else {
                    Modifier
                }
            ),
    ) {
        val pad = 4.dp.toPx()
        val inner = size.width - pad * 2
        val cellW = inner / 4f
        val cellH = (size.height - pad * 2) / 4f

        fun houseForRashi(rashiNum: Int): Int = ((rashiNum - lagnaRashiNumber + 12) % 12) + 1

        // Full board background
        drawRect(
            color = boardBg,
            topLeft = Offset(pad, pad),
            size = Size(inner, size.height - pad * 2),
        )

        // Fill each perimeter sign cell based on its house number
        SouthIndianCells.forEach { cell ->
            val house = houseForRashi(cell.rashiNumber)
            val fill = when {
                house == selectedHouse -> selectedFill
                house in primaryHighlights -> primaryFill
                house in secondaryHighlights -> secondaryFill
                else -> null
            }
            val topLeft = Offset(pad + cell.col * cellW, pad + cell.row * cellH)
            if (fill != null) {
                drawRect(color = fill, topLeft = topLeft, size = Size(cellW, cellH))
            }
        }

        // Open 2×2 center courtyard
        val centerTopLeft = Offset(pad + cellW, pad + cellH)
        val centerSize = Size(cellW * 2f, cellH * 2f)
        drawRect(color = centerBg, topLeft = centerTopLeft, size = centerSize)

        // Optional connecting axis line between cell centers
        if (axisPair != null) {
            val cA = SouthIndianCells.firstOrNull { houseForRashi(it.rashiNumber) == axisPair.first }
            val cB = SouthIndianCells.firstOrNull { houseForRashi(it.rashiNumber) == axisPair.second }
            if (cA != null && cB != null) {
                drawLine(
                    color = finalAxisColor.copy(alpha = 0.78f),
                    start = Offset(pad + (cA.col + 0.5f) * cellW, pad + (cA.row + 0.5f) * cellH),
                    end = Offset(pad + (cB.col + 0.5f) * cellW, pad + (cB.row + 0.5f) * cellH),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                )
            }
        }

        // Draw grid lines (outer double border + inner cell divisions)
        val outerStroke = (if (compact) 1.5.dp else 2.2.dp).toPx()
        val innerStroke = (if (compact) 1.dp else 1.25.dp).toPx()

        drawRect(
            color = borderStroke,
            topLeft = Offset(pad, pad),
            size = Size(inner, size.height - pad * 2),
            style = Stroke(width = outerStroke),
        )
        // Perimeter cell borders
        SouthIndianCells.forEach { cell ->
            drawRect(
                color = gridStroke,
                topLeft = Offset(pad + cell.col * cellW, pad + cell.row * cellH),
                size = Size(cellW, cellH),
                style = Stroke(width = innerStroke),
            )
        }
        // Center 2×2 ornate inner frame
        val inset = 4.dp.toPx()
        drawRect(
            color = borderStroke.copy(alpha = 0.45f),
            topLeft = Offset(centerTopLeft.x + inset, centerTopLeft.y + inset),
            size = Size(centerSize.width - inset * 2, centerSize.height - inset * 2),
            style = Stroke(width = 1.dp.toPx()),
        )

        val rashiLabelStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = if (compact) 7.sp else 9.sp,
            fontWeight = FontWeight.Medium,
            color = jyotish.goldAccent.copy(alpha = 0.9f),
        )
        val houseBadgeStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = if (compact) 7.sp else 8.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.tertiary,
        )
        val planetStyle = TextStyle(
            fontFamily = NotoSansDevanagari,
            fontSize = if (compact) 8.sp else 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
            lineHeight = if (compact) 10.sp else 13.sp,
        )

        SouthIndianCells.forEach { cell ->
            val house = houseForRashi(cell.rashiNumber)
            val isLagna = house == 1
            val cx = pad + cell.col * cellW
            val cy = pad + cell.row * cellH

            // Classic South Indian double diagonal slash in the top-left corner of the Lagna sign
            if (isLagna) {
                val slashColor = colorScheme.primary
                drawLine(slashColor, Offset(cx + 2.dp.toPx(), cy + cellH * 0.24f), Offset(cx + cellW * 0.24f, cy + 2.dp.toPx()), strokeWidth = 1.6.dp.toPx())
                drawLine(slashColor, Offset(cx + 2.dp.toPx(), cy + cellH * 0.34f), Offset(cx + cellW * 0.34f, cy + 2.dp.toPx()), strokeWidth = 1.2.dp.toPx())
            }

            // Top-left Rashi name + number
            val rText = "${cell.rashiShortHindi} ${toDevanagariDigits(cell.rashiNumber)}"
            val rLayout = textMeasurer.measure(rText, style = rashiLabelStyle)
            drawText(
                textLayoutResult = rLayout,
                topLeft = Offset(cx + if (isLagna) 9.dp.toPx() else 4.dp.toPx(), cy + 3.dp.toPx()),
            )

            // Bottom-right clear House Number badge (भा१..भा१२)
            if (showHouseNumbers) {
                val hText = if (isLagna) "लग्न·भा१" else "भा${toDevanagariDigits(house)}"
                val hLayout = textMeasurer.measure(hText, style = houseBadgeStyle)
                val hp = 2.5.dp.toPx()
                val vp = 0.8.dp.toPx()
                val pillW = hLayout.size.width + hp * 2
                val pillH = hLayout.size.height + vp * 2
                val pTopLeft = Offset(cx + cellW - pillW - 3.dp.toPx(), cy + cellH - pillH - 3.dp.toPx())
                drawRoundRect(
                    color = if (isLagna) colorScheme.primaryContainer.copy(alpha = 0.92f) else colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                    topLeft = pTopLeft,
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                )
                drawRoundRect(
                    color = if (isLagna) colorScheme.primary.copy(alpha = 0.65f) else colorScheme.tertiary.copy(alpha = 0.45f),
                    topLeft = pTopLeft,
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                    style = Stroke(width = 0.6.dp.toPx()),
                )
                drawText(
                    textLayoutResult = hLayout,
                    topLeft = Offset(pTopLeft.x + hp, pTopLeft.y + vp),
                )
            }

            // Planets centered inside the cell
            val planets = housePlanets[house].orEmpty()
            if (planets.isNotEmpty()) {
                val pText = if (planets.size >= 3) {
                    planets.chunked(2).joinToString("\n") { it.joinToString(" ") }
                } else {
                    planets.joinToString("\n")
                }
                val dynStyle = if (planets.size >= 3 && !compact) {
                    planetStyle.copy(fontSize = 9.sp, lineHeight = 11.5.sp)
                } else {
                    planetStyle
                }
                val pLayout = textMeasurer.measure(pText, style = dynStyle)
                val centerX = cx + cellW / 2f
                val centerY = cy + cellH * 0.50f
                drawText(
                    textLayoutResult = pLayout,
                    topLeft = Offset(centerX - pLayout.size.width / 2f, centerY - pLayout.size.height / 2f),
                )
            }
        }

        // Render Center 2×2 Title & Lagna Summary
        val lagnaName = RashiShortNames.getOrElse((lagnaRashiNumber - 1).coerceIn(0, 11)) { "" }
        val titleLayout = textMeasurer.measure(
            centerTitle,
            style = TextStyle(
                fontFamily = NotoSerifDevanagari,
                fontSize = if (compact) 11.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                color = jyotish.goldAccent,
                textAlign = TextAlign.Center,
            ),
        )
        val subLayout = textMeasurer.measure(
            "दक्षिण भारतीय\nलग्न: $lagnaName (${toDevanagariDigits(lagnaRashiNumber)})",
            style = TextStyle(
                fontFamily = NotoSansDevanagari,
                fontSize = if (compact) 8.sp else 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = if (compact) 11.sp else 15.sp,
            ),
        )
        val midX = centerTopLeft.x + centerSize.width / 2f
        val midY = centerTopLeft.y + centerSize.height / 2f
        val totalH = titleLayout.size.height + 4.dp.toPx() + subLayout.size.height
        val startY = midY - totalH / 2f
        drawText(titleLayout, topLeft = Offset(midX - titleLayout.size.width / 2f, startY))
        drawText(subLayout, topLeft = Offset(midX - subLayout.size.width / 2f, startY + titleLayout.size.height + 4.dp.toPx()))
    }
}
