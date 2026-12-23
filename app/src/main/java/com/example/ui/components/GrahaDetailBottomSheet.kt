package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GrahaDetailedProfile
import com.example.data.GrahaRemedyDashaData
import com.example.ui.theme.LocalJyotishColors

data class PlanetSheetContext(
    val grahaId: String,
    val rashiName: String? = null,
    val houseNumber: Int? = null,
    val dms: String? = null,
    val nakshatraLabel: String? = null,
    val isRetrograde: Boolean = false,
)

/**
 * Rich bottom sheet opened when tapping any planet (in Kundli table or Navagraha catalog).
 * Displays classical benefic/malefic results, house-specific effect, Graha Shanti, Ratna rules,
 * and Vedic/Beej Mantra Anushthana.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrahaDetailBottomSheet(
    sheetContext: PlanetSheetContext,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val jc = LocalJyotishColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val profile = remember(sheetContext.grahaId) {
        GrahaRemedyDashaData.profileFor(sheetContext.grahaId)
    }
    val planetAccent = Color(profile.colorHex)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.testTag("graha_detail_bottom_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(planetAccent.copy(alpha = 0.92f), planetAccent.copy(alpha = 0.6f)),
                            ),
                            CircleShape,
                        ),
                ) {
                    Text(
                        text = profile.symbol,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${profile.nameHindi} — फल एवं शास्त्रीय उपाय",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${profile.sanskritName} • ${profile.natureTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_graha_detail_sheet"),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "बंद करें")
                }
            }

            // Current Chart Position Pill (if opened from Kundli)
            if (sheetContext.houseNumber != null && sheetContext.rashiName != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "आपकी कुंडली में स्थिति: ${toDevanagariDigits(sheetContext.houseNumber)}वाँ भाव • ${sheetContext.rashiName}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            if (sheetContext.isRetrograde) {
                                CategoryBadge(
                                    label = "वक्री",
                                    textColor = jc.mishritAccent,
                                    containerColor = jc.mishritContainer,
                                )
                            }
                        }
                        if (!sheetContext.dms.isNullOrBlank() || !sheetContext.nakshatraLabel.isNullOrBlank()) {
                            Text(
                                text = listOfNotNull(
                                    sheetContext.dms?.let { "अंश: $it" },
                                    sheetContext.nakshatraLabel?.let { "नक्षत्र: $it" },
                                ).joinToString("  •  "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = GrahaRemedyDashaData.houseSpecificResult(profile.id, sheetContext.houseNumber),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Auspicious Results (Shubh Phala)
            SheetInfoSection(
                icon = Icons.Default.CheckCircle,
                title = "शुभ एवं बलवान स्थिति के फल",
                accent = jc.shubhAccent,
                containerColor = jc.shubhContainer.copy(alpha = 0.4f),
            ) {
                profile.shubhPhala.forEach { pt ->
                    Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Malefic / Afflicted Results (Ashubh Phala)
            SheetInfoSection(
                icon = Icons.Default.WarningAmber,
                title = "निर्बल / पीड़ित स्थिति के संकेत",
                accent = jc.mishritAccent,
                containerColor = jc.mishritContainer.copy(alpha = 0.4f),
            ) {
                profile.ashubhPhala.forEach { pt ->
                    Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Graha Shanti Remedies
            SheetInfoSection(
                icon = Icons.Default.Spa,
                title = "ग्रह शांति, दान एवं व्रत उपाय (${profile.shantiDay})",
                accent = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                KeyValueLine("आराध्य देव", profile.shantiDeity)
                KeyValueLine("दान सामग्री", profile.shantiCharity)
                KeyValueLine("व्रत / पूजा", profile.shantiVrata)
                KeyValueLine("व्यावहारिक सेवा", profile.shantiBehavior)
            }

            // Ratna Dharana
            SheetInfoSection(
                icon = Icons.Default.Diamond,
                title = "रत्न धारण विधान एवं सावधानी",
                accent = MaterialTheme.colorScheme.tertiary,
                containerColor = MaterialTheme.colorScheme.background,
            ) {
                KeyValueLine("मुख्य रत्न", profile.ratnaPrimary)
                KeyValueLine("उपरत्न", profile.ratnaSub)
                KeyValueLine("भार / धातु", "${profile.ratnaWeight} • ${profile.ratnaMetal}")
                KeyValueLine("उँगली / समय", "${profile.ratnaFinger} • ${profile.ratnaTime}")
                Surface(
                    color = jc.ashubhContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                ) {
                    Text(
                        text = "सावधानी: ${profile.ratnaCaution}",
                        style = MaterialTheme.typography.labelSmall,
                        color = jc.ashubhAccent,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }

            // Vedic & Beej Mantra Anushthana
            SheetInfoSection(
                icon = Icons.Default.AutoAwesome,
                title = "वैदिक व बीज मंत्र अनुष्ठान",
                accent = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                KeyValueLine("बीज मंत्र", profile.beejMantra)
                KeyValueLine("वैदिक मंत्र", profile.vedicMantra)
                KeyValueLine("जप संख्या", "${toDevanagariDigits(profile.japaCount)} जप (मूल शास्त्रीय मान)")
                KeyValueLine("हवन समिधा", profile.havanSamidha)
                Text(
                    text = profile.anushthanaNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Share Planet Summary Button
            OutlinedButton(
                onClick = {
                    val shareText = formatGrahaShareText(profile, sheetContext)
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "${profile.nameHindi} के फल व उपाय साझा करें"))
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_graha_detail_button"),
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${profile.nameHindi} के फल एवं उपाय साझा करें")
            }

            Text(
                text = "शास्त्रीय सूचना: रत्न धारण से पूर्व संपूर्ण कुंडली में लग्नेश व भावाधिपत्य का परीक्षण आवश्यक है। ये उपाय धार्मिक आस्था व सकारात्मक जीवन-दृष्टि के लिए हैं।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SheetInfoSection(
    icon: ImageVector,
    title: String,
    accent: Color,
    containerColor: Color,
    content: @Composable () -> Unit,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }
            content()
        }
    }
}

@Composable
private fun KeyValueLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.tertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun formatGrahaShareText(profile: GrahaDetailedProfile, ctx: PlanetSheetContext): String = buildString {
    appendLine("॥ ${profile.nameHindi} (${profile.sanskritName}) — फल एवं शास्त्रीय उपाय ॥")
    if (ctx.houseNumber != null && ctx.rashiName != null) {
        appendLine("कुंडली स्थिति: ${ctx.houseNumber}वाँ भाव • ${ctx.rashiName} ${ctx.dms.orEmpty()}")
    }
    appendLine()
    appendLine("शुभ फल:")
    profile.shubhPhala.forEach { appendLine("• $it") }
    appendLine()
    appendLine("ग्रह शांति (${profile.shantiDay}):")
    appendLine("• देवता: ${profile.shantiDeity}")
    appendLine("• दान: ${profile.shantiCharity}")
    appendLine("• व्रत: ${profile.shantiVrata}")
    appendLine()
    appendLine("रत्न विधान: ${profile.ratnaPrimary} (${profile.ratnaMetal}, ${profile.ratnaFinger})")
    appendLine("सावधानी: ${profile.ratnaCaution}")
    appendLine()
    appendLine("बीज मंत्र: ${profile.beejMantra}")
    appendLine("वैदिक मंत्र: ${profile.vedicMantra}")
    appendLine("जप संख्या: ${profile.japaCount} • समिधा: ${profile.havanSamidha}")
}.trim()
