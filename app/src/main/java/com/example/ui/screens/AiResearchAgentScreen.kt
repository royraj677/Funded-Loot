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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.ai.ResearchScope
import com.example.data.model.AppSection
import com.example.data.model.PropOfferEntity
import com.example.data.model.VerificationStatus
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.CyanDim
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiResearchAgentScreen(
    aiNoticeBanner: String,
    isRunning: Boolean,
    lastSummary: String?,
    offers: List<PropOfferEntity>,
    onRunSweep: (String, Set<ResearchScope>) -> Unit,
    onNavigateToVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    var targetQuery by remember { mutableStateOf("") }
    var selectedScopes by remember {
        mutableStateOf(setOf(ResearchScope.OFFICIAL_SITES, ResearchScope.DISCOUNTS))
    }

    val agentLeads = offers.filter {
        it.verificationStatus == VerificationStatus.UNVERIFIED.name ||
            it.verificationStatus == VerificationStatus.PENDING_REVIEW.name
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            FirebaseAiNoticeBanner(message = aiNoticeBanner)
        }

        item {
            SectionHeader(
                title = "AI Research Agent",
                subtitle = "Discover prop firms, scan official websites, hunt discounts, giveaways & free challenges"
            )
        }

        item {
            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Discovery Target & Scopes",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = targetQuery,
                    onValueChange = { targetQuery = it },
                    label = { Text("Firm name, domain, or discovery keyword (optional)") },
                    placeholder = { Text("e.g., FTMO, DNA Funded, Apex, or new launch") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("research_query_input")
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Research Scopes",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ResearchScope.entries.forEach { scope ->
                        val active = scope in selectedScopes
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedScopes = if (active && selectedScopes.size > 1) {
                                    selectedScopes - scope
                                } else {
                                    selectedScopes + scope
                                }
                            },
                            label = { Text(scope.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanDim,
                                selectedLabelColor = CyanSignal
                            )
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onRunSweep(targetQuery, selectedScopes) },
                    enabled = !isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("run_research_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLoot,
                        contentColor = ObsidianBg
                    )
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBg
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Running DEMO Discovery Sweep...")
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Run Discovery Sweep (DEMO Sample)")
                    }
                }
            }
        }

        if (!lastSummary.isNullOrBlank()) {
            item {
                GlassSaasCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = CyanSignal.copy(alpha = 0.5f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPillBadge(
                            text = "DEMO AGENT OUTPUT",
                            textColor = CyanSignal,
                            backgroundColor = CyanDim
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = lastSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Unverified Discovery Leads (${agentLeads.size})",
                subtitle = "Leads stay UNVERIFIED until confirmed in the Verification Center",
                trailing = {
                    OutlinedButton(onClick = onNavigateToVerify) {
                        Icon(Icons.Outlined.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verify All")
                    }
                }
            )
        }

        items(agentLeads, key = { it.id }) { offer ->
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
                            StatusPillBadge(
                                text = "DEMO",
                                textColor = GoldAmber,
                                backgroundColor = GoldDim
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = offer.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    VerificationBadge(offer.verificationStatus)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = offer.evidenceSnippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Source: ${offer.officialSourceUrl}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanSignal
                )
            }
        }
    }
}
