package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.IntegrationStatus
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonDim
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsIntegrationsScreen(
    integrations: List<ApiIntegrationEntity>,
    onTestIntegration: (ApiIntegrationEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Settings & API Integrations",
                subtitle = "Zero-trust secret hygiene: integrations show Not Configured until verified"
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = EmeraldDim.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, EmeraldLoot.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = "Security policy",
                        tint = EmeraldLoot,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Frontend Secret Protection Active",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldLoot,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "No API keys or OAuth tokens are stored in client code. Gemini AI features require enabling Firebase AI Logic; external social/scraper APIs must be configured server-side or via AI Studio Secrets before testing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        items(integrations, key = { it.id }) { integration ->
            val statusEnum = enumValues<IntegrationStatus>().firstOrNull { it.name == integration.status }
                ?: IntegrationStatus.NOT_CONFIGURED
            val (badgeColor, badgeBg) = when (statusEnum) {
                IntegrationStatus.NOT_CONFIGURED -> GoldAmber to GoldDim
                IntegrationStatus.DEMO_LOCAL_ONLY -> CyanSignal to BorderSubtle
                IntegrationStatus.TEST_FAILED -> CrimsonAlert to CrimsonDim
            }

            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = integration.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = integration.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    StatusPillBadge(
                        text = statusEnum.label.uppercase(),
                        textColor = badgeColor,
                        backgroundColor = badgeBg.copy(alpha = 0.7f),
                        icon = Icons.Outlined.WarningAmber
                    )
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = integration.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Required Credential: ${integration.envKeyName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanSignal
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = integration.lastTestedMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { onTestIntegration(integration) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_integration_${integration.id}")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test Connection")
                }
            }
        }
    }
}
