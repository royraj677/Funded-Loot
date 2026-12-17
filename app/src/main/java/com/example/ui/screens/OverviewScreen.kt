package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSection
import com.example.data.model.MarketType
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.VerificationStatus
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.RealTimeOfferTickerBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.VerificationBadge
import com.example.ui.components.formatSyncTime
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAgent
import com.example.ui.viewmodel.DashboardMetrics

@Composable
fun OverviewScreen(
    metrics: DashboardMetrics,
    firms: List<PropFirmEntity>,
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
    onNavigate: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredOffers = offers.filter { offer ->
        searchQuery.isBlank() ||
            offer.firmName.contains(searchQuery, ignoreCase = true) ||
            offer.title.contains(searchQuery, ignoreCase = true) ||
            offer.promoCode.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            DemoDataBanner()
        }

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
                title = "Command Overview",
                subtitle = "Global prop firm intelligence, verified deals & discovery pipeline",
                trailing = {
                    Button(
                        onClick = { onNavigate(AppSection.AI_AGENT) },
                        modifier = Modifier.testTag("overview_launch_agent_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLoot,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Run Agent")
                    }
                }
            )
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = when {
                    maxWidth >= 900.dp -> 5
                    maxWidth >= 560.dp -> 3
                    else -> 2
                }
                val cards = listOf(
                    KpiSpec("Total Firms", metrics.totalFirms.toString(), "60+ global catalog", CyanSignal, Icons.Outlined.AccountBalance),
                    KpiSpec("Active Offers", metrics.activeOffers.toString(), "DEMO tracked deals", GoldAmber, Icons.Outlined.LocalOffer),
                    KpiSpec("Verified Offers", metrics.verifiedOffers.toString(), "Source-checked", EmeraldLoot, Icons.Outlined.Verified),
                    KpiSpec("Expired Offers", metrics.expiredOffers.toString(), "Archived promos", CrimsonAlert, Icons.Outlined.EventBusy),
                    KpiSpec("New Discoveries", metrics.newDiscoveries.toString(), "Launches & leads", VioletAgent, Icons.Outlined.NewReleases)
                )

                val rows = cards.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { spec ->
                                KpiMetricCard(
                                    title = spec.title,
                                    value = spec.value,
                                    subtitle = spec.subtitle,
                                    accentColor = spec.color,
                                    icon = spec.icon,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 720.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MarketCoverageAnalyticsCard(
                            firms = firms,
                            modifier = Modifier.weight(1f)
                        )
                        OfferHealthAnalyticsCard(
                            offers = offers,
                            onNavigate = onNavigate,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        MarketCoverageAnalyticsCard(firms = firms)
                        OfferHealthAnalyticsCard(offers = offers, onNavigate = onNavigate)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigate(AppSection.WORKFLOW) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overview_workflow_button")
                ) {
                    Icon(Icons.Outlined.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Workflow Canvas", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onNavigate(AppSection.CONTENT_STUDIO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("overview_studio_button")
                ) {
                    Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Content Studio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        item {
            SectionHeader(
                title = "Tracked Deals & Discovery Feed",
                subtitle = "${filteredOffers.size} deals shown (all sample deals marked DEMO)",
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ElevatedCardSurface,
                        modifier = Modifier.clickable { onNavigate(AppSection.VERIFICATION) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Audit Queue",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldLoot
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "Open verification center",
                                tint = EmeraldLoot,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            )
        }

        items(filteredOffers.take(8), key = { it.id }) { offer ->
            GlassSaasCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(AppSection.VERIFICATION) }
            ) {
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
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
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
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    VerificationBadge(offer.verificationStatus)
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CODE: ${offer.promoCode}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanSignal
                    )
                    Text(
                        text = "CONF ${offer.confidenceScore}% • EXP ${offer.expiryDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${offer.liveCheckStatus} • Checked ${formatSyncTime(offer.lastCheckedMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun MarketCoverageAnalyticsCard(
    firms: List<PropFirmEntity>,
    modifier: Modifier = Modifier
) {
    val buckets = listOf(
        Triple("Forex/CFD", firms.count { it.marketType == MarketType.FOREX.name }, EmeraldLoot),
        Triple("Futures", firms.count { it.marketType == MarketType.FUTURES.name }, CyanSignal),
        Triple("Multi-Asset", firms.count { it.marketType == MarketType.MULTI_ASSET.name }, VioletAgent),
        Triple("Crypto", firms.count { it.marketType == MarketType.CRYPTO.name }, GoldAmber),
        Triple("Stocks", firms.count { it.marketType == MarketType.STOCKS.name }, Color(0xFF38BDF8))
    )
    val maxCount = (buckets.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    GlassSaasCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Worldwide Coverage by Asset Class",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = "${firms.size} prop firms indexed across global regions",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(14.dp))
        buckets.forEach { (label, count, color) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.width(86.dp)
                )
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                ) {
                    drawRoundRect(
                        color = ElevatedCardSurface,
                        cornerRadius = CornerRadius(8f, 8f),
                        size = size
                    )
                    val ratio = count.toFloat() / maxCount.toFloat()
                    drawRoundRect(
                        color = color,
                        cornerRadius = CornerRadius(8f, 8f),
                        size = Size(width = size.width * ratio, height = size.height)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun OfferHealthAnalyticsCard(
    offers: List<PropOfferEntity>,
    onNavigate: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val verified = offers.count { it.verificationStatus == VerificationStatus.VERIFIED.name }
    val pending = offers.count {
        it.verificationStatus == VerificationStatus.PENDING_REVIEW.name ||
            it.verificationStatus == VerificationStatus.UNVERIFIED.name
    }
    val expired = offers.count {
        it.verificationStatus == VerificationStatus.EXPIRED.name ||
            it.verificationStatus == VerificationStatus.REJECTED.name
    }
    val total = (verified + pending + expired).coerceAtLeast(1)

    GlassSaasCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Verification Integrity",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Strict zero-fabrication policy active",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            StatusPillBadge(
                text = "${(verified * 100) / total}% VERIFIED",
                textColor = EmeraldLoot,
                backgroundColor = EmeraldLoot.copy(alpha = 0.14f)
            )
        }
        Spacer(Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val vW = size.width * (verified.toFloat() / total)
            val pW = size.width * (pending.toFloat() / total)
            val eW = (size.width - vW - pW).coerceAtLeast(0f)
            drawRoundRect(
                color = ElevatedCardSurface,
                cornerRadius = CornerRadius(12f, 12f),
                size = size
            )
            if (vW > 0f) {
                drawRect(color = EmeraldLoot, topLeft = Offset.Zero, size = Size(vW, size.height))
            }
            if (pW > 0f) {
                drawRect(color = GoldAmber, topLeft = Offset(vW, 0f), size = Size(pW, size.height))
            }
            if (eW > 0f) {
                drawRect(color = CrimsonAlert, topLeft = Offset(vW + pW, 0f), size = Size(eW, size.height))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendItem("Verified ($verified)", EmeraldLoot)
            LegendItem("Needs Audit ($pending)", GoldAmber)
            LegendItem("Expired/Rej ($expired)", CrimsonAlert)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { onNavigate(AppSection.VERIFICATION) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Inspect Evidence & Sources")
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(8.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(color = color)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

private data class KpiSpec(
    val title: String,
    val value: String,
    val subtitle: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
