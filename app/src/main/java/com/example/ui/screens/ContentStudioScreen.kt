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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ContentDraftEntity
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.SocialPlatform
import com.example.ui.components.FirebaseAiNoticeBanner
import com.example.ui.components.GlassSaasCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentStudioScreen(
    aiNoticeBanner: String,
    firms: List<PropFirmEntity>,
    offers: List<PropOfferEntity>,
    drafts: List<ContentDraftEntity>,
    isGenerating: Boolean,
    onGenerateDraft: (SocialPlatform, String, String, String, String) -> Unit,
    onApproveDraft: (String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var selectedPlatform by remember { mutableStateOf(SocialPlatform.INSTAGRAM_POST) }
    var selectedFirmName by remember(firms) { mutableStateOf(firms.firstOrNull()?.name ?: "FTMO") }
    var offerTitle by remember { mutableStateOf("[DEMO] 20% Off Evaluation Challenge") }
    var promoCode by remember { mutableStateOf("DEMO-LOOT20") }
    var selectedTone by remember { mutableStateOf("Analytical & Risk-First") }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val tones = listOf("Analytical & Risk-First", "High-Energy Deal Alert", "Minimalist Trader Brief")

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
                title = "Content Studio",
                subtitle = "Create Instagram Posts, Reels, Stories, Facebook Posts & YouTube Community updates"
            )
        }

        item {
            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "1. Select Target Channel",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SocialPlatform.entries.forEach { platform ->
                        FilterChip(
                            selected = selectedPlatform == platform,
                            onClick = { selectedPlatform = platform },
                            label = { Text(platform.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanDim,
                                selectedLabelColor = CyanSignal
                            )
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "2. Pick Prop Firm / Offer Context",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(firms.take(12), key = { it.id }) { firm ->
                        FilterChip(
                            selected = selectedFirmName == firm.name,
                            onClick = {
                                selectedFirmName = firm.name
                                val matchedOffer = offers.firstOrNull { it.firmId == firm.id }
                                if (matchedOffer != null) {
                                    offerTitle = matchedOffer.title
                                    promoCode = matchedOffer.promoCode
                                }
                            },
                            label = { Text(firm.name) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = offerTitle,
                    onValueChange = { offerTitle = it },
                    label = { Text("Deal headline / context") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = { promoCode = it },
                    label = { Text("Promo code (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "3. Creative Tone",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tones.forEach { tone ->
                        FilterChip(
                            selected = selectedTone == tone,
                            onClick = { selectedTone = tone },
                            label = { Text(tone) }
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        onGenerateDraft(selectedPlatform, selectedFirmName, offerTitle, promoCode, selectedTone)
                    },
                    enabled = !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generate_content_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldLoot,
                        contentColor = ObsidianBg
                    )
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianBg
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Generating DEMO Draft...")
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generate ${selectedPlatform.shortLabel} (DEMO Sample)")
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Generated Drafts (${drafts.size})",
                subtitle = "Manually review and copy or connect Meta / YouTube APIs in Settings"
            )
        }

        items(drafts, key = { it.id }) { draft ->
            val platformEnum = enumValues<SocialPlatform>().firstOrNull { it.name == draft.platform }
                ?: SocialPlatform.INSTAGRAM_POST
            GlassSaasCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPillBadge(
                            text = platformEnum.label.uppercase(),
                            textColor = CyanSignal,
                            backgroundColor = CyanDim
                        )
                        StatusPillBadge(
                            text = draft.status,
                            textColor = if (draft.status.startsWith("APPROVED")) EmeraldLoot else GoldAmber,
                            backgroundColor = if (draft.status.startsWith("APPROVED")) EmeraldDim else GoldDim
                        )
                    }
                    IconButton(onClick = { onDeleteDraft(draft.id) }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete draft",
                            tint = CrimsonAlert
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = draft.headline,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = draft.bodyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "CTA: ${draft.callToAction}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldLoot
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = draft.hashtags,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(
                                AnnotatedString("${draft.headline}\n\n${draft.bodyText}\n\n${draft.callToAction}\n${draft.hashtags}")
                            )
                            copiedId = draft.id
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedId == draft.id) "Copied" else "Copy Copy")
                    }
                    Button(
                        onClick = { onApproveDraft(draft.id) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldLoot,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Approve")
                    }
                }
            }
        }
    }
}
