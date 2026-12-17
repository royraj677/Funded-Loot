package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.DemoAiRepository
import com.example.data.ai.ResearchScope
import com.example.data.local.FundedLootDatabase
import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.AppSection
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.data.model.ContentDraftEntity
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.VerificationStatus
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import com.example.data.model.WorkflowNodeType
import com.example.data.repository.FundedLootRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardMetrics(
    val totalFirms: Int = 0,
    val activeOffers: Int = 0,
    val verifiedOffers: Int = 0,
    val expiredOffers: Int = 0,
    val newDiscoveries: Int = 0,
    val unverifiedOrPending: Int = 0
)

class FundedLootViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = FundedLootRepository(
        database = FundedLootDatabase.getInstance(application),
        aiRepository = DemoAiRepository()
    )

    val isLiveAiEnabled: Boolean = repository.isLiveAiEnabled
    val aiNoticeBanner: String = repository.aiNoticeBanner

    private val _currentSection = MutableStateFlow(AppSection.OVERVIEW)
    val currentSection: StateFlow<AppSection> = _currentSection.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _isResearchRunning = MutableStateFlow(false)
    val isResearchRunning: StateFlow<Boolean> = _isResearchRunning.asStateFlow()

    private val _lastResearchSummary = MutableStateFlow<String?>(null)
    val lastResearchSummary: StateFlow<String?> = _lastResearchSummary.asStateFlow()

    private val _isContentGenerating = MutableStateFlow(false)
    val isContentGenerating: StateFlow<Boolean> = _isContentGenerating.asStateFlow()

    private val _activeWorkflowNodeId = MutableStateFlow<String?>(null)
    val activeWorkflowNodeId: StateFlow<String?> = _activeWorkflowNodeId.asStateFlow()

    private val _isWorkflowRunning = MutableStateFlow(false)
    val isWorkflowRunning: StateFlow<Boolean> = _isWorkflowRunning.asStateFlow()

    private val _selectedWorkflowNodeId = MutableStateFlow<String?>(null)
    val selectedWorkflowNodeId: StateFlow<String?> = _selectedWorkflowNodeId.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSyncingOffers = MutableStateFlow(false)
    val isSyncingOffers: StateFlow<Boolean> = _isSyncingOffers.asStateFlow()

    private val _secondsUntilNextSync = MutableStateFlow(60)
    val secondsUntilNextSync: StateFlow<Int> = _secondsUntilNextSync.asStateFlow()

    private val _lastSyncMillis = MutableStateFlow<Long?>(null)
    val lastSyncMillis: StateFlow<Long?> = _lastSyncMillis.asStateFlow()

    private val _lastSyncStatusText = MutableStateFlow<String?>(null)
    val lastSyncStatusText: StateFlow<String?> = _lastSyncStatusText.asStateFlow()

    val firms: StateFlow<List<PropFirmEntity>> = repository.observeFirms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val offers: StateFlow<List<PropOfferEntity>> = repository.observeOffers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val metrics: StateFlow<DashboardMetrics> = repository.observeOffers()
        .map { offerList ->
            val currentFirms = firms.value
            val verified = offerList.count { it.verificationStatus == VerificationStatus.VERIFIED.name }
            val expired = offerList.count { it.verificationStatus == VerificationStatus.EXPIRED.name }
            val active = offerList.count {
                it.verificationStatus == VerificationStatus.VERIFIED.name ||
                    it.verificationStatus == VerificationStatus.PENDING_REVIEW.name
            }
            val unverified = offerList.count {
                it.verificationStatus == VerificationStatus.UNVERIFIED.name ||
                    it.verificationStatus == VerificationStatus.PENDING_REVIEW.name
            }
            val discoveries = offerList.count {
                it.verificationStatus == VerificationStatus.UNVERIFIED.name ||
                    it.offerType == "LAUNCH_PROMO"
            } + currentFirms.count { it.status == "NEWLY_LAUNCHED" }
            DashboardMetrics(
                totalFirms = currentFirms.size,
                activeOffers = active,
                verifiedOffers = verified,
                expiredOffers = expired,
                newDiscoveries = discoveries,
                unverifiedOrPending = unverified
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DashboardMetrics())

    val workflowNodes: StateFlow<List<WorkflowNodeEntity>> = repository.observeWorkflowNodes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val workflowEdges: StateFlow<List<WorkflowEdgeEntity>> = repository.observeWorkflowEdges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val contentDrafts: StateFlow<List<ContentDraftEntity>> = repository.observeContentDrafts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val automationConfig: StateFlow<AutomationConfigEntity> = repository.observeAutomationConfig()
        .map { it ?: AutomationConfigEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AutomationConfigEntity())

    val automationLogs: StateFlow<List<AutomationLogEntity>> = repository.observeAutomationLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val apiIntegrations: StateFlow<List<ApiIntegrationEntity>> = repository.observeApiIntegrations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.initialize()
            runOfferSyncCycle(showToast = false)
            startRealTimeOfferTicker()
        }
    }

    private fun startRealTimeOfferTicker() {
        viewModelScope.launch {
            var remainingSeconds = (automationConfig.value.scanFrequencyMinutes.coerceAtLeast(1)) * 60
            var lastConfiguredInterval = automationConfig.value.scanFrequencyMinutes
            _secondsUntilNextSync.value = remainingSeconds
            while (true) {
                delay(1000L)
                val cfg = automationConfig.value
                if (cfg.scanFrequencyMinutes != lastConfiguredInterval) {
                    lastConfiguredInterval = cfg.scanFrequencyMinutes
                    remainingSeconds = cfg.scanFrequencyMinutes.coerceAtLeast(1) * 60
                }
                if (!cfg.isSchedulerEnabled) {
                    _secondsUntilNextSync.value = cfg.scanFrequencyMinutes.coerceAtLeast(1) * 60
                    continue
                }
                remainingSeconds -= 1
                if (remainingSeconds <= 0) {
                    runOfferSyncCycle(showToast = false)
                    remainingSeconds = cfg.scanFrequencyMinutes.coerceAtLeast(1) * 60
                }
                _secondsUntilNextSync.value = remainingSeconds
            }
        }
    }

    fun syncOffersNow() {
        viewModelScope.launch {
            runOfferSyncCycle(showToast = true)
            _secondsUntilNextSync.value = automationConfig.value.scanFrequencyMinutes.coerceAtLeast(1) * 60
        }
    }

    fun toggleRealTimeSync(enabled: Boolean) {
        val updated = automationConfig.value.copy(isSchedulerEnabled = enabled)
        updateAutomationConfig(updated)
        if (enabled) {
            syncOffersNow()
        }
    }

    private suspend fun runOfferSyncCycle(showToast: Boolean) {
        if (_isSyncingOffers.value) return
        _isSyncingOffers.value = true
        try {
            val report = repository.syncOffersRealTime()
            _lastSyncMillis.value = report.syncedAtMillis
            _lastSyncStatusText.value = report.summary
            if (showToast) {
                _toastMessage.value = report.summary
            }
        } finally {
            _isSyncingOffers.value = false
        }
    }

    fun selectSection(section: AppSection) {
        _currentSection.value = section
    }

    fun updateSearchQuery(query: String) {
        _globalSearchQuery.value = query
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun runResearchAgent(query: String, scopes: Set<ResearchScope>) {
        if (_isResearchRunning.value) return
        viewModelScope.launch {
            _isResearchRunning.value = true
            try {
                val result = repository.runResearchSweep(query, scopes, firms.value)
                _lastResearchSummary.value = result.summary
                _toastMessage.value = "DEMO sweep complete: 1 UNVERIFIED sample lead queued for verification."
            } finally {
                _isResearchRunning.value = false
            }
        }
    }

    fun updateOfferVerification(offer: PropOfferEntity, status: VerificationStatus, note: String? = null) {
        viewModelScope.launch {
            repository.updateOfferVerification(offer, status, note)
            _toastMessage.value = "${offer.firmName} offer marked ${status.label}"
        }
    }

    fun addFirm(
        name: String,
        marketType: String,
        region: String,
        websiteUrl: String,
        maxAllocation: String,
        profitSplit: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addFirm(name, marketType, region, websiteUrl, maxAllocation, profitSplit)
            _toastMessage.value = "Added $name to Prop Firm Database"
        }
    }

    fun selectWorkflowNode(nodeId: String?) {
        _selectedWorkflowNodeId.value = nodeId
    }

    fun moveWorkflowNode(nodeId: String, newX: Float, newY: Float) {
        viewModelScope.launch {
            repository.updateNodePosition(nodeId, newX.coerceIn(10f, 1100f), newY.coerceIn(10f, 900f))
        }
    }

    fun toggleWorkflowNode(node: WorkflowNodeEntity) {
        viewModelScope.launch {
            repository.toggleNodeEnabled(node.id, !node.isEnabled)
        }
    }

    fun addWorkflowNode(type: WorkflowNodeType) {
        viewModelScope.launch {
            repository.addWorkflowNode(type, workflowNodes.value.size)
            _toastMessage.value = "Added ${type.label} node to canvas"
        }
    }

    fun connectWorkflowNodes(fromId: String, toId: String) {
        viewModelScope.launch {
            repository.connectWorkflowNodes(fromId, toId)
            _toastMessage.value = "Connected workflow nodes"
        }
    }

    fun deleteWorkflowNode(nodeId: String) {
        viewModelScope.launch {
            repository.deleteWorkflowNode(nodeId)
            if (_selectedWorkflowNodeId.value == nodeId) {
                _selectedWorkflowNodeId.value = null
            }
        }
    }

    fun simulateWorkflowRun() {
        if (_isWorkflowRunning.value) return
        val enabledNodes = workflowNodes.value.filter { it.isEnabled }.sortedBy { it.stepOrder }
        if (enabledNodes.isEmpty()) {
            _toastMessage.value = "Enable at least one workflow node first."
            return
        }
        viewModelScope.launch {
            _isWorkflowRunning.value = true
            try {
                for (node in enabledNodes) {
                    _activeWorkflowNodeId.value = node.id
                    delay(480)
                }
                val publishActive = enabledNodes.any { it.nodeType == WorkflowNodeType.PUBLISH.name }
                val summary = if (publishActive) {
                    "DEMO workflow dry-run finished (${enabledNodes.size} nodes). Publish halted: external social APIs not configured."
                } else {
                    "DEMO workflow dry-run finished (${enabledNodes.size} active nodes). Stopped cleanly at Human Approval Gate."
                }
                repository.logWorkflowRun(summary, "DEMO_SIMULATED")
                _toastMessage.value = summary
            } finally {
                _activeWorkflowNodeId.value = null
                _isWorkflowRunning.value = false
            }
        }
    }

    fun generateSocialDraft(
        platform: SocialPlatform,
        firmName: String,
        offerTitle: String,
        promoCode: String,
        tone: String
    ) {
        if (_isContentGenerating.value) return
        viewModelScope.launch {
            _isContentGenerating.value = true
            try {
                repository.generateContentDraft(platform, firmName, offerTitle, promoCode, tone)
                _toastMessage.value = "Generated DEMO ${platform.shortLabel} draft for $firmName"
            } finally {
                _isContentGenerating.value = false
            }
        }
    }

    fun approveContentDraft(draftId: String) {
        viewModelScope.launch {
            repository.approveDraft(draftId)
            _toastMessage.value = "Draft marked Approved (Local). Configure social APIs to publish."
        }
    }

    fun deleteContentDraft(draftId: String) {
        viewModelScope.launch {
            repository.deleteDraft(draftId)
        }
    }

    fun updateAutomationConfig(config: AutomationConfigEntity) {
        viewModelScope.launch {
            repository.saveAutomationConfig(config)
            _toastMessage.value = "Automation schedule saved locally"
        }
    }

    fun testIntegration(integration: ApiIntegrationEntity) {
        viewModelScope.launch {
            repository.testApiIntegration(integration)
            _toastMessage.value = "${integration.name}: Not configured (no secret set)"
        }
    }
}
