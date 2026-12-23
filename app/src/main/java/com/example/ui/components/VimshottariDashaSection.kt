package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CustomKundliChart
import com.example.data.GrahaRemedyDashaData
import com.example.ui.theme.LocalJyotishColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private enum class DashaPeriodStatus(val labelHindi: String) {
    PAST("बीता"),
    CURRENT("वर्तमान"),
    UPCOMING("आगामी"),
}

private enum class DashaViewMode(val labelHindi: String) {
    TIMELINE("कालक्रम समयरेखा"),
    EXPLORER("१२०-वर्ष अन्वेषक"),
}

private data class DatedAntardasha(
    val antarId: String,
    val antarNameHindi: String,
    val startMs: Long,
    val endMs: Long,
    val durationLabel: String,
    val relationLabel: String,
    val isChhidra: Boolean,
    val status: DashaPeriodStatus,
    val eventHeadline: String,
)

private data class DatedMahadasha(
    val dashaId: String,
    val nameHindi: String,
    val fullYears: Int,
    val displayStartMs: Long,
    val theoreticalStartMs: Long,
    val endMs: Long,
    val isBirthBalance: Boolean,
    val status: DashaPeriodStatus,
    val antardashas: List<DatedAntardasha>,
)

private const val MS_PER_DAY = 86_400_000.0
private const val DAYS_PER_YEAR = 365.2425

private fun buildChronologicalTimeline(
    birthYear: Int,
    birthMonth: Int,
    birthDay: Int,
    startingLordHindi: String,
    balanceLabel: String,
    todayMs: Long,
): List<DatedMahadasha> {
    val startId = GrahaRemedyDashaData.idForHindiName(startingLordHindi)
    val startIdx = GrahaRemedyDashaData.vimshottariOrder.indexOf(startId).takeIf { it >= 0 } ?: 0

    val nums = Regex("\\d+").findAll(balanceLabel).mapNotNull { it.value.toIntOrNull() }.toList()
    val balY = nums.getOrElse(0) { GrahaRemedyDashaData.dashaInfoFor(startId).years }
    val balM = nums.getOrElse(1) { 0 }
    val balD = nums.getOrElse(2) { 0 }
    val balanceDays = balY * DAYS_PER_YEAR + balM * 30.437 + balD

    val birthCal = Calendar.getInstance().apply {
        set(birthYear, (birthMonth - 1).coerceIn(0, 11), birthDay.coerceIn(1, 28), 12, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val birthMs = birthCal.timeInMillis

    var curStartMs = birthMs
    return (0 until 9).map { step ->
        val mId = GrahaRemedyDashaData.vimshottariOrder[(startIdx + step) % 9]
        val mInfo = GrahaRemedyDashaData.dashaInfoFor(mId)
        val fullDays = mInfo.years * DAYS_PER_YEAR
        val spanDays = if (step == 0) balanceDays.coerceAtLeast(30.0) else fullDays
        val endMs = curStartMs + (spanDays * MS_PER_DAY).toLong()
        val theoreticalStartMs = if (step == 0) endMs - (fullDays * MS_PER_DAY).toLong() else curStartMs

        val mStatus = when {
            todayMs < curStartMs -> DashaPeriodStatus.UPCOMING
            todayMs > endMs -> DashaPeriodStatus.PAST
            else -> DashaPeriodStatus.CURRENT
        }

        // Build all 9 chronological Antardashas within this Mahadasha
        val aStartIdx = GrahaRemedyDashaData.vimshottariOrder.indexOf(mId).takeIf { it >= 0 } ?: 0
        var aCursorMs = theoreticalStartMs
        val datedAntars = (0 until 9).mapNotNull { aOffset ->
            val aId = GrahaRemedyDashaData.vimshottariOrder[(aStartIdx + aOffset) % 9]
            val aInfo = GrahaRemedyDashaData.dashaInfoFor(aId)
            val aDays = (mInfo.years * aInfo.years) / 120.0 * DAYS_PER_YEAR
            val aEndMs = aCursorMs + (aDays * MS_PER_DAY).toLong()
            val rawStart = aCursorMs
            aCursorMs = aEndMs

            // Hide Antardashas that completely ended before birth
            if (step == 0 && aEndMs <= birthMs) return@mapNotNull null

            val shownStart = if (step == 0 && rawStart < birthMs) birthMs else rawStart
            val aStatus = when {
                todayMs < shownStart -> DashaPeriodStatus.UPCOMING
                todayMs > aEndMs -> DashaPeriodStatus.PAST
                else -> DashaPeriodStatus.CURRENT
            }
            val totalRounded = ((mInfo.years * aInfo.years) / 10.0 * 30.0).roundToInt()
            val dy = totalRounded / 360
            val dm = (totalRounded % 360) / 30
            val dd = totalRounded % 30
            val durStr = buildString {
                if (dy > 0) append("${dy}व ")
                if (dm > 0) append("${dm}मा ")
                if (dd > 0) append("${dd}दि")
            }.trim()

            DatedAntardasha(
                antarId = aId,
                antarNameHindi = aInfo.nameHindi.removeSuffix(" महादशा"),
                startMs = shownStart,
                endMs = aEndMs,
                durationLabel = durStr,
                relationLabel = GrahaRemedyDashaData.relationLabel(mId, aId),
                isChhidra = aOffset == 8,
                status = aStatus,
                eventHeadline = aInfo.themeHeadline,
            )
        }

        val item = DatedMahadasha(
            dashaId = mId,
            nameHindi = mInfo.nameHindi,
            fullYears = mInfo.years,
            displayStartMs = curStartMs,
            theoreticalStartMs = theoreticalStartMs,
            endMs = endMs,
            isBirthBalance = step == 0,
            status = mStatus,
            antardashas = datedAntars,
        )
        curStartMs = endMs
        item
    }
}

private fun formatShortDate(ms: Long): String {
    val sdf = SimpleDateFormat("MMM yyyy", Locale.US)
    return sdf.format(ms)
}

/**
 * Detailed chronological Vimshottari Mahadasha & Antardasha timeline view showing
 * Past, Current (highlighted), and Upcoming periods with significant life events.
 */
@Composable
fun VimshottariDashaSection(
    chart: CustomKundliChart? = null,
    birthYear: Int? = null,
    birthMonth: Int? = null,
    birthDay: Int? = null,
    onOpenFullArticle: (() -> Unit)? = null,
    onInspectPlanet: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val jc = LocalJyotishColors.current
    val todayMs = remember { System.currentTimeMillis() }

    val timeline = remember(chart?.panchanga, birthYear, birthMonth, birthDay) {
        val p = chart?.panchanga
        if (p != null && birthYear != null && birthMonth != null && birthDay != null) {
            buildChronologicalTimeline(
                birthYear = birthYear,
                birthMonth = birthMonth,
                birthDay = birthDay,
                startingLordHindi = p.moonNakshatraLord,
                balanceLabel = p.dashaBalanceLabel,
                todayMs = todayMs,
            )
        } else {
            null
        }
    }

    var viewMode by remember(timeline) {
        mutableStateOf(if (timeline != null) DashaViewMode.TIMELINE else DashaViewMode.EXPLORER)
    }

    // Default expanded Mahadasha = CURRENT period (if available), else first
    var expandedMahaId by remember(timeline) {
        mutableStateOf(
            timeline?.find { it.status == DashaPeriodStatus.CURRENT }?.dashaId
                ?: timeline?.firstOrNull()?.dashaId
                ?: "jupiter",
        )
    }
    var selectedExplorerMahaId by remember { mutableStateOf("jupiter") }
    val explorerAntars = remember(selectedExplorerMahaId) {
        GrahaRemedyDashaData.computeAntardashas(selectedExplorerMahaId)
    }
    var selectedExplorerAntarId by remember(selectedExplorerMahaId) {
        mutableStateOf(explorerAntars.firstOrNull()?.antarId ?: selectedExplorerMahaId)
    }
    var selectedDatedAntarKey by remember { mutableStateOf<String?>(null) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("vimshottari_dasha_section"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "१२० वर्षीय काल-चक्र • भूत, वर्तमान एवं भविष्य",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = "विंशोत्तरी महादशा एवं अंतर्दशा समयरेखा",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (timeline != null) {
                            "बीती, वर्तमान व आगामी सभी महादशाएँ और अंतर्दशाएँ — प्रमुख जीवन घटनाओं सहित"
                        } else {
                            "महादशा व अंतर्दशा चुनकर १२०-वर्षीय जीवन घटनाओं का विश्लेषण देखें"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Current Active Highlight Banner (when timeline is generated)
            val currentMaha = timeline?.find { it.status == DashaPeriodStatus.CURRENT }
            val currentAntar = currentMaha?.antardashas?.find { it.status == DashaPeriodStatus.CURRENT }
            if (currentMaha != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "वर्तमान सक्रिय दशा (आज)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = currentMaha.nameHindi + (currentAntar?.let { " • ${it.antarNameHindi} अंतर्दशा" } ?: ""),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (currentAntar != null) {
                                "अंतर्दशा अवधि: ${formatShortDate(currentAntar.startMs)} – ${formatShortDate(currentAntar.endMs)} • ${currentAntar.eventHeadline}"
                            } else {
                                "महादशा अवधि: ${formatShortDate(currentMaha.displayStartMs)} – ${formatShortDate(currentMaha.endMs)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // View Mode Switcher (only shown if we have live birth timeline)
            if (timeline != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DashaViewMode.entries.forEach { mode ->
                        FilterChip(
                            selected = viewMode == mode,
                            onClick = { viewMode = mode },
                            label = { Text(mode.labelHindi) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.weight(1f).testTag("dasha_mode_${mode.name.lowercase()}"),
                        )
                    }
                }
            }

            if (viewMode == DashaViewMode.TIMELINE && timeline != null) {
                // ======== CHRONOLOGICAL VERTICAL TIMELINE ========
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    timeline.forEach { maha ->
                        val isExpanded = expandedMahaId == maha.dashaId
                        val info = GrahaRemedyDashaData.dashaInfoFor(maha.dashaId)
                        val (statusColor, statusBg) = when (maha.status) {
                            DashaPeriodStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerHigh
                            DashaPeriodStatus.CURRENT -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
                            DashaPeriodStatus.UPCOMING -> jc.shubhAccent to jc.shubhContainer
                        }

                        Surface(
                            color = if (maha.status == DashaPeriodStatus.CURRENT) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.background
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (maha.status == DashaPeriodStatus.CURRENT) 1.5.dp else 1.dp,
                                color = if (maha.status == DashaPeriodStatus.CURRENT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("timeline_maha_${maha.dashaId}"),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Mahadasha Header Row (Clickable to Expand Antardashas)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedMahaId = if (isExpanded) "" else maha.dashaId
                                        }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    // Timeline Dot Indicator
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(statusColor, CircleShape),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = maha.nameHindi + if (maha.isBirthBalance) " (जन्म शेष)" else "",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            CategoryBadge(
                                                label = maha.status.labelHindi,
                                                textColor = statusColor,
                                                containerColor = statusBg,
                                            )
                                        }
                                        Text(
                                            text = "${formatShortDate(maha.displayStartMs)} – ${formatShortDate(maha.endMs)} • ${info.themeHeadline}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isExpanded) "बंद करें" else "अंतर्दशा देखें",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                // Expanded Life Events + Chronological Antardashas
                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        // Significant Life Events Summary
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = "प्रमुख संभावित जीवन घटनाएँ",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                    if (onInspectPlanet != null) {
                                                        Text(
                                                            text = "ग्रह उपाय देखें ›",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.tertiary,
                                                            modifier = Modifier
                                                                .clickable { onInspectPlanet(maha.dashaId) }
                                                                .padding(horizontal = 4.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                }
                                                info.majorLifeEvents.forEach { ev ->
                                                    Text(
                                                        text = "• $ev",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                }
                                                Text(
                                                    text = "उपाय: ${info.remedyTip}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = jc.shubhAccent,
                                                )
                                            }
                                        }

                                        // Chronological Antardashas List
                                        Text(
                                            text = "अंतर्दशा (भुक्ति) क्रम:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.tertiary,
                                        )
                                        maha.antardashas.forEach { antar ->
                                            val key = "${maha.dashaId}_${antar.antarId}"
                                            val isAntarSel = selectedDatedAntarKey == key
                                            val (aCol, aBg) = when (antar.status) {
                                                DashaPeriodStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerHigh
                                                DashaPeriodStatus.CURRENT -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
                                                DashaPeriodStatus.UPCOMING -> jc.shubhAccent to jc.shubhContainer
                                            }
                                            Surface(
                                                color = if (antar.status == DashaPeriodStatus.CURRENT) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(
                                                    width = if (isAntarSel || antar.status == DashaPeriodStatus.CURRENT) 1.2.dp else 0.7.dp,
                                                    color = if (antar.isChhidra) jc.ashubhAccent.copy(alpha = 0.55f) else if (antar.status == DashaPeriodStatus.CURRENT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        selectedDatedAntarKey = if (isAntarSel) null else key
                                                    },
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Text(
                                                            text = "${maha.nameHindi.removeSuffix(" महादशा")}-${antar.antarNameHindi}" +
                                                                if (antar.isChhidra) " (छिद्र)" else "",
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                        CategoryBadge(
                                                            label = antar.status.labelHindi,
                                                            textColor = aCol,
                                                            containerColor = aBg,
                                                        )
                                                    }
                                                    Text(
                                                        text = "${formatShortDate(antar.startMs)} – ${formatShortDate(antar.endMs)} • ${antar.durationLabel} • संबंध: ${antar.relationLabel}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                    AnimatedVisibility(visible = isAntarSel || antar.status == DashaPeriodStatus.CURRENT) {
                                                        Text(
                                                            text = GrahaRemedyDashaData.combinationInsight(maha.dashaId, antar.antarId, antar.isChhidra),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.padding(top = 3.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ======== 120-YEAR INTERACTIVE EXPLORER ========
                val mahaInfo = GrahaRemedyDashaData.dashaInfoFor(selectedExplorerMahaId)
                val selectedAntar = explorerAntars.find { it.antarId == selectedExplorerAntarId } ?: explorerAntars.first()

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    GrahaRemedyDashaData.vimshottariOrder.chunked(3).forEach { rowIds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowIds.forEach { id ->
                                val info = GrahaRemedyDashaData.dashaInfoFor(id)
                                val isSel = selectedExplorerMahaId == id
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedExplorerMahaId = id },
                                    label = { Text("${info.nameHindi.removeSuffix(" महादशा")} (${toDevanagariDigits(info.years)}व)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    modifier = Modifier.weight(1f).testTag("maha_chip_$id"),
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Text(
                            text = "${mahaInfo.nameHindi} (${toDevanagariDigits(mahaInfo.years)} वर्ष)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = mahaInfo.themeHeadline,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        mahaInfo.majorLifeEvents.forEach { ev ->
                            Text("• $ev", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            text = "शुभ फल: ${mahaInfo.shubhEffects}",
                            style = MaterialTheme.typography.bodySmall,
                            color = jc.shubhAccent,
                        )
                        Text(
                            text = "अशुभ फल: ${mahaInfo.ashubhEffects}",
                            style = MaterialTheme.typography.bodySmall,
                            color = jc.mishritAccent,
                        )
                        Text(
                            text = "${mahaInfo.careerMarriageHealth}\nउपाय: ${mahaInfo.remedyTip}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Antardasha Picker Grid
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    explorerAntars.chunked(3).forEach { rowAnt ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowAnt.forEach { ant ->
                                val isSel = ant.antarId == selectedExplorerAntarId
                                Surface(
                                    color = if (isSel) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (ant.isChhidra) jc.ashubhAccent.copy(alpha = 0.55f) else if (isSel) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedExplorerAntarId = ant.antarId },
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
                                        Text(
                                            text = ant.antarNameHindi + if (ant.isChhidra) "*" else "",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = ant.formatDuration(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = GrahaRemedyDashaData.combinationInsight(selectedExplorerMahaId, selectedAntar.antarId, selectedAntar.isChhidra),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (onOpenFullArticle != null) {
                OutlinedButton(
                    onClick = onOpenFullArticle,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_vimshottari_article_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("विंशोत्तरी दशा का पूरा शास्त्रीय अध्याय पढ़ें")
                }
            }
        }
    }
}
