package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.data.model.ContentDraftEntity
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FundedLootDao {
    // Prop Firms
    @Query("SELECT * FROM prop_firms ORDER BY trustScore DESC, name ASC")
    fun observeFirms(): Flow<List<PropFirmEntity>>

    @Query("SELECT COUNT(*) FROM prop_firms")
    suspend fun countFirms(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFirms(firms: List<PropFirmEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFirm(firm: PropFirmEntity)

    // Offers
    @Query("SELECT * FROM prop_offers ORDER BY discoveredAtMillis DESC")
    fun observeOffers(): Flow<List<PropOfferEntity>>

    @Query("SELECT * FROM prop_offers")
    suspend fun getOffersSnapshot(): List<PropOfferEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<PropOfferEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: PropOfferEntity)

    @Query("UPDATE prop_offers SET verificationStatus = :status, confidenceScore = :confidence, evidenceSnippet = :evidence WHERE id = :offerId")
    suspend fun updateOfferVerification(offerId: String, status: String, confidence: Int, evidence: String)

    @Query("UPDATE prop_offers SET lastCheckedMillis = :checkedAtMillis, liveCheckStatus = :liveStatus, verificationStatus = :verificationStatus WHERE id = :offerId")
    suspend fun updateOfferLiveCheck(
        offerId: String,
        checkedAtMillis: Long,
        liveStatus: String,
        verificationStatus: String
    )

    // Workflow Nodes & Edges
    @Query("SELECT * FROM workflow_nodes ORDER BY stepOrder ASC")
    fun observeWorkflowNodes(): Flow<List<WorkflowNodeEntity>>

    @Query("SELECT * FROM workflow_edges")
    fun observeWorkflowEdges(): Flow<List<WorkflowEdgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowNodes(nodes: List<WorkflowNodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowNode(node: WorkflowNodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowEdges(edges: List<WorkflowEdgeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflowEdge(edge: WorkflowEdgeEntity)

    @Query("UPDATE workflow_nodes SET posX = :x, posY = :y WHERE id = :nodeId")
    suspend fun updateNodePosition(nodeId: String, x: Float, y: Float)

    @Query("UPDATE workflow_nodes SET isEnabled = :enabled WHERE id = :nodeId")
    suspend fun updateNodeEnabled(nodeId: String, enabled: Boolean)

    @Query("DELETE FROM workflow_nodes WHERE id = :nodeId")
    suspend fun deleteWorkflowNode(nodeId: String)

    @Query("DELETE FROM workflow_edges WHERE fromNodeId = :nodeId OR toNodeId = :nodeId")
    suspend fun deleteEdgesForNode(nodeId: String)

    // Content Studio Drafts
    @Query("SELECT * FROM content_drafts ORDER BY createdAtMillis DESC")
    fun observeContentDrafts(): Flow<List<ContentDraftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentDrafts(drafts: List<ContentDraftEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentDraft(draft: ContentDraftEntity)

    @Query("UPDATE content_drafts SET status = :status WHERE id = :draftId")
    suspend fun updateDraftStatus(draftId: String, status: String)

    @Query("DELETE FROM content_drafts WHERE id = :draftId")
    suspend fun deleteContentDraft(draftId: String)

    // Automation Config & Logs
    @Query("SELECT * FROM automation_config WHERE id = 1")
    fun observeAutomationConfig(): Flow<AutomationConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAutomationConfig(config: AutomationConfigEntity)

    @Query("SELECT * FROM automation_logs ORDER BY timestampMillis DESC LIMIT 60")
    fun observeAutomationLogs(): Flow<List<AutomationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutomationLogs(logs: List<AutomationLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutomationLog(log: AutomationLogEntity)

    // API Integrations
    @Query("SELECT * FROM api_integrations ORDER BY category ASC, name ASC")
    fun observeApiIntegrations(): Flow<List<ApiIntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApiIntegrations(integrations: List<ApiIntegrationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateApiIntegration(integration: ApiIntegrationEntity)
}
