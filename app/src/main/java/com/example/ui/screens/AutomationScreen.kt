package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDim
import com.example.ui.theme.CyanDim
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationScreen(
    config: AutomationConfigEntity,
    logs: List<AutomationLogEntity>,
    onSaveConfig: (AutomationConfigEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf(config) }
    LaunchedEffect(config) { draft = config }

    val frequencies = listOf(1 to "1m (Live)", 15 to "15m", 30 to "30m", 60 to "1h", 360 to "6h", 1440 to "24h")
    val formatter = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.US) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Automation & Logs",
                subtitle = "Configure real-time 1-minute offer checks, safety thresholds & audit logs"
            )
        }

        item {
            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Real-Time Offer Monitor",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Probes official offer URLs & expiry dates every ${draft.scanFrequencyMinutes} minute(s) while active",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = draft.isSchedulerEnabled,
                        onCheckedChange = { draft = draft.copy(isSchedulerEnabled = it) }
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text("Scanning Frequency", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    frequencies.forEach { (minutes, label) ->
                        FilterChip(
                            selected = draft.scanFrequencyMinutes == minutes,
                            onClick = { draft = draft.copy(scanFrequencyMinutes = minutes) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanDim,
                                selectedLabelColor = CyanSignal
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Active Window: ${draft.activeWindowStart} — ${draft.activeWindowEnd}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanSignal
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Minimum Verification Confidence: ${draft.minConfidenceThreshold}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Slider(
                    value = draft.minConfidenceThreshold.toFloat(),
                    onValueChange = { draft = draft.copy(minConfidenceThreshold = it.roundToInt()) },
                    valueRange = 50f..95f
                )

                ToggleSettingRow(
                    title = "Auto-Pause Unverified Offers",
                    subtitle = "Strict safeguard preventing unverified deals from entering Publish queues",
                    checked = draft.autoPauseUnverified,
                    onCheckedChange = { draft = draft.copy(autoPauseUnverified = it) }
                )
                ToggleSettingRow(
                    title = "Notify on New Discoveries",
                    subtitle = "Log alerts when newly launched firms or promos are spotted",
                    checked = draft.notifyNewDiscoveries,
                    onCheckedChange = { draft = draft.copy(notifyNewDiscoveries = it) }
                )
                ToggleSettingRow(
                    title = "Notify on Expiring Deals",
                    subtitle = "Flag offers within 48h of official expiry date",
                    checked = draft.notifyExpiringDeals,
                    onCheckedChange = { draft = draft.copy(notifyExpiringDeals = it) }
                )
                ToggleSettingRow(
                    title = "Verification Audit Alerts",
                    subtitle = "Highlight confidence drops or source URL mismatches",
                    checked = draft.notifyVerificationAlerts,
                    onCheckedChange = { draft = draft.copy(notifyVerificationAlerts = it) }
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSaveConfig(draft) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_automation_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLoot,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text("Save Automation Settings")
                }
            }
        }

        item {
            SectionHeader(
                title = "Execution & Audit Logs (${logs.size})",
                subtitle = "Chronological log of research sweeps, verifications, workflow runs & API checks"
            )
        }

        items(logs, key = { it.id }) { log ->
            val (color, bg) = when (log.status) {
                "SUCCESS" -> EmeraldLoot to EmeraldDim
                "DEMO_SIMULATED" -> CyanSignal to CyanDim
                "WARNING" -> GoldAmber to GoldDim
                else -> CrimsonAlert to CrimsonDim
            }

            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPillBadge(
                        text = "${log.category} • ${log.status}",
                        textColor = color,
                        backgroundColor = bg.copy(alpha = 0.7f)
                    )
                    Text(
                        text = formatter.format(Date(log.timestampMillis)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = log.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
