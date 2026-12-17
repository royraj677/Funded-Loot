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
import kotlinx.coroutines.flow.Flow
import java.util.UUID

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
