package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.PropOfferEntity
import com.example.data.model.VerificationStatus
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.RealTimeOfferTickerBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.VerificationBadge
import com.example.ui.components.formatSyncTime
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerificationCenterScreen(
    offers: List<PropOfferEntity>,
    searchQuery: String,
    isLiveSyncEnabled: Boolean,
    isSyncingOffers: Boolean,
    secondsUntilNextSync: Int,
    syncIntervalMinutes: Int,
    lastSyncMillis: Long?,
    lastSyncStatus: String?,
    onToggleLiveSync: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onUpdateStatus: (PropOfferEntity, VerificationStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<VerificationStatus?>(null) }

    val filtered = offers.filter { offer ->
        val matchesStatus = selectedFilter == null || offer.verificationStatus == selectedFilter?.name
        val matchesSearch = searchQuery.isBlank() ||
            offer.firmName.contains(searchQuery, ignoreCase = true) ||
            offer.title.contains(searchQuery, ignoreCase = true) ||
            offer.promoCode.contains(searchQuery, ignoreCase = true)
        matchesStatus && matchesSearch
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { DemoDataBanner() }

        item {
            RealTimeOfferTickerBar(
                isLiveEnabled = isLiveSyncEnabled,
                isSyncing = isSyncingOffers,
                secondsUntilNextSync = secondsUntilNextSync,
                intervalMinutes = syncIntervalMinutes,
                lastSyncMillis = lastSyncMillis,
                lastSyncStatus = lastSyncStatus,
                onToggleLive = onToggleLiveSync,
                onSyncNow = onSyncNow
            )
        }

        item {
            SectionHeader(
                title = "Offer Verification Center",
                subtitle = "Audit official URLs, evidence snippets, expiry dates & confidence scores"
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All (${offers.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDim,
                            selectedLabelColor = EmeraldLoot
                        )
                    )
                }
                items(VerificationStatus.entries) { status ->
                    val count = offers.count { it.verificationStatus == status.name }
                    FilterChip(
                        selected = selectedFilter == status,
                        onClick = { selectedFilter = status },
                        label = { Text("${status.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDim,
                            selectedLabelColor = EmeraldLoot
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { offer ->
            val confidenceColor = when {
                offer.confidenceScore >= 85 -> EmeraldLoot
                offer.confidenceScore >= 65 -> GoldAmber
                else -> CrimsonAlert
            }

            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = offer.firmName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (offer.isDemoData) {
                                StatusPillBadge(
                                    text = "DEMO",
                                    textColor = GoldAmber,
                                    backgroundColor = GoldDim
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    VerificationBadge(offer.verificationStatus)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Link,
                            contentDescription = null,
                            tint = CyanSignal,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = offer.officialSourceUrl,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanSignal
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "EXP ${offer.expiryDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Evidence: ${offer.evidenceSnippet}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Live Check: ${offer.liveCheckStatus} (${formatSyncTime(offer.lastCheckedMillis)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanSignal
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Confidence: ${offer.confidenceScore}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = confidenceColor,
                        modifier = Modifier.width(126.dp)
                    )
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                    ) {
                        drawRoundRect(
                            color = ElevatedCardSurface,
                            cornerRadius = CornerRadius(8f, 8f),
                            size = size
                        )
                        drawRoundRect(
                            color = confidenceColor,
                            cornerRadius = CornerRadius(8f, 8f),
                            size = Size(
                                width = size.width * (offer.confidenceScore.coerceIn(0, 100) / 100f),
                                height = size.height
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onUpdateStatus(offer, VerificationStatus.VERIFIED) },
                        modifier = Modifier.testTag("verify_offer_${offer.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLoot,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mark Verified")
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus(offer, VerificationStatus.EXPIRED) }
                    ) {
                        Icon(Icons.Outlined.EventBusy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Expire")
                    }
                    OutlinedButton(
                        onClick = { onUpdateStatus(offer, VerificationStatus.REJECTED) }
                    ) {
                        Icon(
                            Icons.Outlined.Block,
                            contentDescription = null,
                            tint = CrimsonAlert,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Reject", color = CrimsonAlert)
                    }
                }
            }
        }
    }
}
