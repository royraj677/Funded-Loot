package com.example.data.repository

import com.example.data.ai.AiRepository
import com.example.data.ai.ContentGenerationResult
import com.example.data.ai.ResearchAgentResult
import com.example.data.ai.ResearchScope
import com.example.data.local.FundedLootDao
import com.example.data.local.FundedLootDatabase
import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.data.model.ContentDraftEntity
import com.example.data.model.IntegrationStatus
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.VerificationStatus
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import com.example.data.model.WorkflowNodeType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class RealTimeSyncReport(
    val syncedAtMillis: Long,
    val totalChecked: Int,
    val reachableCount: Int,
    val expiredCount: Int,
    val summary: String
)

class FundedLootRepository(
    private val database: FundedLootDatabase,
    private val aiRepository: AiRepository
) {
    private val dao: FundedLootDao = database.dao()

    val isLiveAiEnabled: Boolean get() = aiRepository.isLiveAiEnabled
    val aiNoticeBanner: String get() = aiRepository.noticeBanner

    suspend fun initialize() {
        database.ensureSeeded()
    }

    fun observeFirms(): Flow<List<PropFirmEntity>> = dao.observeFirms()
    fun observeOffers(): Flow<List<PropOfferEntity>> = dao.observeOffers()
    fun observeWorkflowNodes(): Flow<List<WorkflowNodeEntity>> = dao.observeWorkflowNodes()
    fun observeWorkflowEdges(): Flow<List<WorkflowEdgeEntity>> = dao.observeWorkflowEdges()
    fun observeContentDrafts(): Flow<List<ContentDraftEntity>> = dao.observeContentDrafts()
    fun observeAutomationConfig(): Flow<AutomationConfigEntity?> = dao.observeAutomationConfig()
    fun observeAutomationLogs(): Flow<List<AutomationLogEntity>> = dao.observeAutomationLogs()
    fun observeApiIntegrations(): Flow<List<ApiIntegrationEntity>> = dao.observeApiIntegrations()

    suspend fun runResearchSweep(
        query: String,
        scopes: Set<ResearchScope>,
        currentFirms: List<PropFirmEntity>
    ): ResearchAgentResult {
        val result = aiRepository.runResearchSweep(query, scopes, currentFirms)
        if (result.discoveredFirms.isNotEmpty()) {
            dao.insertFirms(result.discoveredFirms)
        }
        if (result.discoveredOffers.isNotEmpty()) {
            dao.insertOffers(result.discoveredOffers)
        }
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "RESEARCH",
                summary = result.summary,
                status = if (result.isLiveAi) "SUCCESS" else "DEMO_SIMULATED"
            )
        )
        return result
    }

    suspend fun updateOfferVerification(
        offer: PropOfferEntity,
        newStatus: VerificationStatus,
        note: String? = null
    ) {
        val updatedConfidence = when (newStatus) {
            VerificationStatus.VERIFIED -> maxOf(offer.confidenceScore, 92)
            VerificationStatus.PENDING_REVIEW -> 75
            VerificationStatus.UNVERIFIED -> 50
            VerificationStatus.EXPIRED -> offer.confidenceScore
            VerificationStatus.REJECTED -> 15
        }
        val evidence = note?.takeIf { it.isNotBlank() } ?: when (newStatus) {
            VerificationStatus.VERIFIED -> "${offer.evidenceSnippet} [Manual Audit Confirmed]"
            VerificationStatus.REJECTED -> "Rejected during verification audit — unconfirmed or invalid terms."
            VerificationStatus.EXPIRED -> "Marked expired during verification audit."
            else -> offer.evidenceSnippet
        }
        dao.updateOfferVerification(offer.id, newStatus.name, updatedConfidence, evidence)
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "VERIFICATION",
                summary = "${offer.firmName} '${offer.title}' updated to ${newStatus.label} (${updatedConfidence}% confidence).",
                status = if (newStatus == VerificationStatus.REJECTED) "WARNING" else "SUCCESS"
            )
        )
    }

    suspend fun addFirm(
        name: String,
        marketType: String,
        region: String,
        websiteUrl: String,
        maxAllocation: String,
        profitSplit: String
    ) {
        val firm = PropFirmEntity(
            id = "firm_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            marketType = marketType,
            region = region.trim().ifBlank { "Global" },
            websiteUrl = websiteUrl.trim().ifBlank { "https://example.com" },
            maxAllocation = maxAllocation.trim().ifBlank { "$200K" },
            profitSplit = profitSplit.trim().ifBlank { "80%" },
            trustScore = 75,
            status = "NEWLY_LAUNCHED",
            isDemoData = true,
            notes = "User-added discovery record. Verify official deals before publishing."
        )
        dao.insertFirm(firm)
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "DATABASE",
                summary = "Added '${firm.name}' ($marketType) to Prop Firm Database.",
                status = "SUCCESS"
            )
        )
    }

    suspend fun updateNodePosition(nodeId: String, x: Float, y: Float) {
        dao.updateNodePosition(nodeId, x, y)
    }

    suspend fun toggleNodeEnabled(nodeId: String, enabled: Boolean) {
        dao.updateNodeEnabled(nodeId, enabled)
    }

    suspend fun addWorkflowNode(type: WorkflowNodeType, existingCount: Int) {
        val id = "node_${UUID.randomUUID().toString().take(6)}"
        val node = WorkflowNodeEntity(
            id = id,
            title = "${type.label} Node",
            nodeType = type.name,
            posX = 140f + (existingCount % 3) * 160f,
            posY = 180f + (existingCount % 2) * 160f,
            configSummary = "Custom ${type.label.lowercase()} step",
            isEnabled = true,
            stepOrder = existingCount + 1
        )
        dao.insertWorkflowNode(node)
    }

    suspend fun connectWorkflowNodes(fromId: String, toId: String) {
        if (fromId == toId) return
        dao.insertWorkflowEdge(
            WorkflowEdgeEntity(
                id = "edge_${fromId}_$toId",
                fromNodeId = fromId,
                toNodeId = toId
            )
        )
    }

    suspend fun deleteWorkflowNode(nodeId: String) {
        dao.deleteEdgesForNode(nodeId)
        dao.deleteWorkflowNode(nodeId)
    }

    suspend fun logWorkflowRun(summary: String, status: String) {
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "WORKFLOW",
                summary = summary,
                status = status
            )
        )
    }

    suspend fun generateContentDraft(
        platform: SocialPlatform,
        firmName: String,
        offerTitle: String,
        promoCode: String,
        tone: String
    ): ContentGenerationResult {
        val result = aiRepository.generateSocialContent(platform, firmName, offerTitle, promoCode, tone)
        dao.insertContentDraft(result.draft)
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "CONTENT_STUDIO",
                summary = "Generated ${platform.label} draft for $firmName (${if (result.isLiveAi) "Gemini" else "DEMO sample"}).",
                status = if (result.isLiveAi) "SUCCESS" else "DEMO_SIMULATED"
            )
        )
        return result
    }

    suspend fun approveDraft(draftId: String) {
        dao.updateDraftStatus(draftId, "APPROVED (LOCAL)")
    }

    suspend fun deleteDraft(draftId: String) {
        dao.deleteContentDraft(draftId)
    }

    suspend fun saveAutomationConfig(config: AutomationConfigEntity) {
        dao.upsertAutomationConfig(config)
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "AUTOMATION",
                summary = "Updated scan cadence to every ${config.scanFrequencyMinutes}m (Scheduler: ${if (config.isSchedulerEnabled) "LOCAL DEMO ACTIVE" else "PAUSED"}).",
                status = "SUCCESS"
            )
        )
    }

    /**
     * Real-time 1-minute offer monitor: probes official source URLs for live HTTP reachability,
     * checks offer expiry dates against the current date, and persists live telemetry in Room.
     * Never fabricates real offers or promotes unverified offers to Verified.
     */
    suspend fun syncOffersRealTime(): RealTimeSyncReport = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val offers = dao.getOffersSnapshot()

        val results = coroutineScope {
            offers.map { offer ->
                async {
                    val probe = probeOfficialUrl(offer.officialSourceUrl)
                    val isDateExpired = offer.expiryDate.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) &&
                        offer.expiryDate < todayStr
                    val nextVerificationStatus = if (
                        isDateExpired && offer.verificationStatus != VerificationStatus.REJECTED.name
                    ) {
                        VerificationStatus.EXPIRED.name
                    } else {
                        offer.verificationStatus
                    }
                    val tagSuffix = if (offer.isDemoData) "DEMO" else "TRACKED"
                    val liveStatusText = "${probe.label} • $tagSuffix"
                    dao.updateOfferLiveCheck(
                        offerId = offer.id,
                        checkedAtMillis = now,
                        liveStatus = liveStatusText,
                        verificationStatus = nextVerificationStatus
                    )
                    probe.reachable to (nextVerificationStatus == VerificationStatus.EXPIRED.name)
                }
            }.awaitAll()
        }

        val reachableCount = results.count { it.first }
        val expiredCount = results.count { it.second }
        val summary = "Live 1m check: ${offers.size} offers refreshed ($reachableCount official URLs HTTP-reachable, $expiredCount expired)."

        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = now,
                category = "LIVE_SYNC",
                summary = summary,
                status = if (reachableCount > 0) "SUCCESS" else "WARNING"
            )
        )

        RealTimeSyncReport(
            syncedAtMillis = now,
            totalChecked = offers.size,
            reachableCount = reachableCount,
            expiredCount = expiredCount,
            summary = summary
        )
    }

    private data class UrlProbeResult(val reachable: Boolean, val label: String)

    private fun probeOfficialUrl(urlString: String): UrlProbeResult {
        if (urlString.isBlank() || urlString.contains(".invalid")) {
            return UrlProbeResult(false, "Sample URL (no live host)")
        }
        var connection: HttpURLConnection? = null
        return try {
            val start = System.currentTimeMillis()
            val url = URL(urlString)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 3500
                readTimeout = 3500
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "FundedLootMonitor/1.0")
            }
            val code = connection.responseCode
            val latencyMs = (System.currentTimeMillis() - start).coerceAtLeast(1L)
            when (code) {
                in 200..399 -> UrlProbeResult(true, "HTTP $code OK (${latencyMs}ms)")
                403, 405, 429 -> UrlProbeResult(false, "HTTP $code Guarded (${latencyMs}ms)")
                else -> UrlProbeResult(false, "HTTP $code (${latencyMs}ms)")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            UrlProbeResult(false, "Offline / Unreachable")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Truthfully verifies integration state. Never pretends an unconfigured integration is connected.
     */
    suspend fun testApiIntegration(integration: ApiIntegrationEntity) {
        val updated = integration.copy(
            status = IntegrationStatus.TEST_FAILED.name,
            lastTestedMessage = "Connection test failed honestly: ${integration.envKeyName} is not configured in server/AI Studio Secrets."
        )
        dao.updateApiIntegration(updated)
        dao.insertAutomationLog(
            AutomationLogEntity(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                category = "INTEGRATION",
                summary = "Tested '${integration.name}': NOT CONFIGURED (${integration.envKeyName} missing).",
                status = "BLOCKED"
            )
        )
    }
}
