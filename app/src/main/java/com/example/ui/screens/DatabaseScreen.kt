package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.FirmStatus
import com.example.data.model.MarketType
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.ui.components.DemoDataBanner
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BorderSubtle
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
import com.example.ui.theme.VioletAgent
import com.example.ui.theme.VioletDim

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DatabaseScreen(
    firms: List<PropFirmEntity>,
    offers: List<PropOfferEntity>,
    searchQuery: String,
    onAddFirm: (String, String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMarket by remember { mutableStateOf<MarketType?>(null) }
    var selectedFirm by remember { mutableStateOf<PropFirmEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = firms.filter { firm ->
        val matchesMarket = selectedMarket == null || firm.marketType == selectedMarket?.name
        val matchesQuery = searchQuery.isBlank() ||
            firm.name.contains(searchQuery, ignoreCase = true) ||
            firm.region.contains(searchQuery, ignoreCase = true) ||
            firm.marketType.contains(searchQuery, ignoreCase = true)
        matchesMarket && matchesQuery
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { DemoDataBanner() }

        item {
            SectionHeader(
                title = "Prop Firm Database (${firms.size})",
                subtitle = "Worldwide proprietary trading directory + future discoveries",
                trailing = {
                    Button(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_firm_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLoot,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Firm")
                    }
                }
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedMarket == null,
                        onClick = { selectedMarket = null },
                        label = { Text("All (${firms.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDim,
                            selectedLabelColor = EmeraldLoot
                        )
                    )
                }
                items(MarketType.entries) { market ->
                    val count = firms.count { it.marketType == market.name }
                    FilterChip(
                        selected = selectedMarket == market,
                        onClick = { selectedMarket = market },
                        label = { Text("${market.label} ($count)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanDim,
                            selectedLabelColor = CyanSignal
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { firm ->
            val firmOffers = offers.filter { it.firmId == firm.id }
            val marketEnum = enumValues<MarketType>().firstOrNull { it.name == firm.marketType }
                ?: MarketType.FOREX
            val statusEnum = enumValues<FirmStatus>().firstOrNull { it.name == firm.status }
                ?: FirmStatus.ACTIVE

            GlassSaasCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedFirm = firm }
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
                                text = firm.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (firm.isDemoData) {
                                StatusPillBadge(
                                    text = "DEMO",
                                    textColor = GoldAmber,
                                    backgroundColor = GoldDim
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${marketEnum.label} • ${firm.region}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    StatusPillBadge(
                        text = statusEnum.label.uppercase(),
                        textColor = when (statusEnum) {
                            FirmStatus.ACTIVE -> EmeraldLoot
                            FirmStatus.NEWLY_LAUNCHED -> VioletAgent
                            FirmStatus.WATCHLIST -> GoldAmber
                        },
                        backgroundColor = when (statusEnum) {
                            FirmStatus.ACTIVE -> EmeraldDim.copy(alpha = 0.65f)
                            FirmStatus.NEWLY_LAUNCHED -> VioletDim.copy(alpha = 0.65f)
                            FirmStatus.WATCHLIST -> GoldDim.copy(alpha = 0.65f)
                        }
                    )
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("MAX ALLOC", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(firm.maxAllocation, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                    Column {
                        Text("SPLIT", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(firm.profitSplit, style = MaterialTheme.typography.labelLarge, color = EmeraldLoot)
                    }
                    Column {
                        Text("TRUST", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text("${firm.trustScore}/100", style = MaterialTheme.typography.labelLarge, color = CyanSignal)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("DEMO DEALS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text("${firmOffers.size}", style = MaterialTheme.typography.labelLarge, color = GoldAmber)
                    }
                }
            }
        }
    }

    if (selectedFirm != null) {
        val firm = selectedFirm!!
        AlertDialog(
            onDismissRequest = { selectedFirm = null },
            title = { Text(firm.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = CyanSignal, modifier = Modifier.size(16.dp))
                        Text(firm.websiteUrl, style = MaterialTheme.typography.labelMedium, color = CyanSignal)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = EmeraldLoot, modifier = Modifier.size(16.dp))
                        Text("Trust Score: ${firm.trustScore}/100 • Max: ${firm.maxAllocation} • Split: ${firm.profitSplit}")
                    }
                    Text(
                        text = firm.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedFirm = null }) { Text("Close") }
            }
        )
    }

    if (showAddDialog) {
        AddFirmDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, market, region, url, alloc, split ->
                onAddFirm(name, market, region, url, alloc, split)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFirmDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var market by remember { mutableStateOf(MarketType.FOREX) }
    var region by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var maxAlloc by remember { mutableStateOf("$200K") }
    var profitSplit by remember { mutableStateOf("80-90%") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Prop Firm Discovery") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Firm Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MarketType.entries.forEach { m ->
                        FilterChip(
                            selected = market == m,
                            onClick = { market = m },
                            label = { Text(m.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Region (e.g., UK, USA, UAE)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Official Website URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxAlloc,
                        onValueChange = { maxAlloc = it },
                        label = { Text("Max Alloc") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = profitSplit,
                        onValueChange = { profitSplit = it },
                        label = { Text("Profit Split") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, market.name, region, url, maxAlloc, profitSplit) },
                enabled = name.isNotBlank()
            ) {
                Text("Save Firm")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
