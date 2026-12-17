package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.model.AppSection
import com.example.ui.components.StatusPillBadge
import com.example.ui.screens.AiResearchAgentScreen
import com.example.ui.screens.AutomationScreen
import com.example.ui.screens.ContentStudioScreen
import com.example.ui.screens.DatabaseScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.SettingsIntegrationsScreen
import com.example.ui.screens.VerificationCenterScreen
import com.example.ui.screens.VisualWorkflowScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyanSignal
import com.example.ui.theme.ElevatedCardSurface
import com.example.ui.theme.EmeraldDim
import com.example.ui.theme.EmeraldLoot
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldDim
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SidebarSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DashboardMetrics
import com.example.ui.viewmodel.FundedLootViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FundedLootAppShell(
    viewModel: FundedLootViewModel = viewModel()
) {
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val searchQuery by viewModel.globalSearchQuery.collectAsStateWithLifecycle()
    val firms by viewModel.firms.collectAsStateWithLifecycle()
    val offers by viewModel.offers.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    val workflowNodes by viewModel.workflowNodes.collectAsStateWithLifecycle()
    val workflowEdges by viewModel.workflowEdges.collectAsStateWithLifecycle()
    val activeWorkflowNodeId by viewModel.activeWorkflowNodeId.collectAsStateWithLifecycle()
    val selectedWorkflowNodeId by viewModel.selectedWorkflowNodeId.collectAsStateWithLifecycle()
    val isWorkflowRunning by viewModel.isWorkflowRunning.collectAsStateWithLifecycle()
    val contentDrafts by viewModel.contentDrafts.collectAsStateWithLifecycle()
    val isContentGenerating by viewModel.isContentGenerating.collectAsStateWithLifecycle()
    val automationConfig by viewModel.automationConfig.collectAsStateWithLifecycle()
    val automationLogs by viewModel.automationLogs.collectAsStateWithLifecycle()
    val apiIntegrations by viewModel.apiIntegrations.collectAsStateWithLifecycle()
    val isResearchRunning by viewModel.isResearchRunning.collectAsStateWithLifecycle()
    val lastResearchSummary by viewModel.lastResearchSummary.collectAsStateWithLifecycle()
    val isSyncingOffers by viewModel.isSyncingOffers.collectAsStateWithLifecycle()
    val secondsUntilNextSync by viewModel.secondsUntilNextSync.collectAsStateWithLifecycle()
    val lastSyncMillis by viewModel.lastSyncMillis.collectAsStateWithLifecycle()
    val lastSyncStatusText by viewModel.lastSyncStatusText.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showMobileSearch by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    if (currentSection != AppSection.OVERVIEW) {
        BackHandler {
            viewModel.selectSection(AppSection.OVERVIEW)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isExpandedDesktop = maxWidth >= 840.dp

        if (isExpandedDesktop) {
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarNavigationContent(
                    currentSection = currentSection,
                    metrics = metrics,
                    onSelectSection = { viewModel.selectSection(it) },
                    modifier = Modifier
                        .width(256.dp)
                        .fillMaxHeight()
                        .background(SidebarSurface)
                        .statusBarsPadding()
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(BorderSubtle)
                )
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        DesktopTopHeader(
                            section = currentSection,
                            searchQuery = searchQuery,
                            onSearchChange = viewModel::updateSearchQuery
                        )
                    }
                ) { innerPadding ->
                    SectionRouter(
                        section = currentSection,
                        viewModel = viewModel,
                        metrics = metrics,
                        firms = firms,
                        offers = offers,
                        searchQuery = searchQuery,
                        workflowNodes = workflowNodes,
                        workflowEdges = workflowEdges,
                        activeWorkflowNodeId = activeWorkflowNodeId,
                        selectedWorkflowNodeId = selectedWorkflowNodeId,
                        isWorkflowRunning = isWorkflowRunning,
                        contentDrafts = contentDrafts,
                        isContentGenerating = isContentGenerating,
                        automationConfig = automationConfig,
                        automationLogs = automationLogs,
                        apiIntegrations = apiIntegrations,
                        isResearchRunning = isResearchRunning,
                        lastResearchSummary = lastResearchSummary,
                        isSyncingOffers = isSyncingOffers,
                        secondsUntilNextSync = secondsUntilNextSync,
                        lastSyncMillis = lastSyncMillis,
                        lastSyncStatusText = lastSyncStatusText,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        } else {
            val mobileNavSections = listOf(
                AppSection.OVERVIEW,
                AppSection.AI_AGENT,
                AppSection.VERIFICATION,
                AppSection.WORKFLOW,
                AppSection.DATABASE
            )

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = SidebarSurface,
                        drawerContentColor = TextPrimary,
                        modifier = Modifier.width(280.dp)
                    ) {
                        SidebarNavigationContent(
                            currentSection = currentSection,
                            metrics = metrics,
                            onSelectSection = { section ->
                                viewModel.selectSection(section)
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Column(modifier = Modifier.background(CharcoalSurface)) {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = CharcoalSurface,
                                    titleContentColor = TextPrimary
                                ),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_sidebar_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Menu,
                                            contentDescription = "Open navigation sidebar"
                                        )
                                    }
                                },
                                title = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "FUNDED LOOT",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        StatusPillBadge(
                                            text = "DEMO",
                                            textColor = GoldAmber,
                                            backgroundColor = GoldDim
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { showMobileSearch = !showMobileSearch },
                                        modifier = Modifier.testTag("toggle_search_button")
                                    ) {
                                        Icon(
                                            imageVector = if (showMobileSearch) Icons.Outlined.Close else Icons.Outlined.Search,
                                            contentDescription = "Search deals and firms"
                                        )
                                    }
                                }
                            )
                            AnimatedVisibility(visible = showMobileSearch) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = viewModel::updateSearchQuery,
                                    placeholder = { Text("Search 64+ firms, promo codes, deals...") },
                                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .testTag("global_search_input")
                                )
                            }
                            HorizontalDivider(color = BorderSubtle)
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = CharcoalSurface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            mobileNavSections.forEach { section ->
                                val selected = currentSection == section
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectSection(section) },
                                    icon = {
                                        Icon(
                                            imageVector = sectionIcon(section),
                                            contentDescription = section.fullTitle
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = section.shortLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldLoot,
                                        selectedTextColor = EmeraldLoot,
                                        indicatorColor = EmeraldDim.copy(alpha = 0.6f),
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_${section.name.lowercase()}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    SectionRouter(
                        section = currentSection,
                        viewModel = viewModel,
                        metrics = metrics,
                        firms = firms,
                        offers = offers,
                        searchQuery = searchQuery,
                        workflowNodes = workflowNodes,
                        workflowEdges = workflowEdges,
                        activeWorkflowNodeId = activeWorkflowNodeId,
                        selectedWorkflowNodeId = selectedWorkflowNodeId,
                        isWorkflowRunning = isWorkflowRunning,
                        contentDrafts = contentDrafts,
                        isContentGenerating = isContentGenerating,
                        automationConfig = automationConfig,
                        automationLogs = automationLogs,
                        apiIntegrations = apiIntegrations,
                        isResearchRunning = isResearchRunning,
                        lastResearchSummary = lastResearchSummary,
                        isSyncingOffers = isSyncingOffers,
                        secondsUntilNextSync = secondsUntilNextSync,
                        lastSyncMillis = lastSyncMillis,
                        lastSyncStatusText = lastSyncStatusText,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopTopHeader(
    section: AppSection,
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Column(modifier = Modifier.background(CharcoalSurface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = section.fullTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = section.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search firms, codes, deals...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .width(300.dp)
                    .testTag("desktop_search_input")
            )
            Spacer(Modifier.width(12.dp))
            StatusPillBadge(
                text = "DEMO WORKSPACE",
                textColor = GoldAmber,
                backgroundColor = GoldDim
            )
        }
        HorizontalDivider(color = BorderSubtle)
    }
}

@Composable
private fun SidebarNavigationContent(
    currentSection: AppSection,
    metrics: DashboardMetrics,
    onSelectSection: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_funded_loot_foreground_1797495080011),
                contentDescription = "Funded Loot logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, EmeraldLoot.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = "FUNDED LOOT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Prop Deal Intelligence",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldLoot
                )
            }
        }

        HorizontalDivider(color = BorderSubtle)
        Spacer(Modifier.height(6.dp))

        Text(
            text = "PLATFORM MODULES",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )

        AppSection.entries.forEach { section ->
            val selected = currentSection == section
            val badgeText = when (section) {
                AppSection.DATABASE -> metrics.totalFirms.toString()
                AppSection.VERIFICATION -> if (metrics.unverifiedOrPending > 0) "${metrics.unverifiedOrPending}" else null
                else -> null
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectSection(section) }
                    .testTag("sidebar_${section.name.lowercase()}"),
                color = if (selected) ElevatedCardSurface else SidebarSurface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = sectionIcon(section),
                            contentDescription = null,
                            tint = if (selected) EmeraldLoot else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = section.fullTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) TextPrimary else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (badgeText != null) {
                        StatusPillBadge(
                            text = badgeText,
                            textColor = if (section == AppSection.VERIFICATION) GoldAmber else CyanSignal,
                            backgroundColor = CardSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionRouter(
    section: AppSection,
    viewModel: FundedLootViewModel,
    metrics: DashboardMetrics,
    firms: List<com.example.data.model.PropFirmEntity>,
    offers: List<com.example.data.model.PropOfferEntity>,
    searchQuery: String,
    workflowNodes: List<com.example.data.model.WorkflowNodeEntity>,
    workflowEdges: List<com.example.data.model.WorkflowEdgeEntity>,
    activeWorkflowNodeId: String?,
    selectedWorkflowNodeId: String?,
    isWorkflowRunning: Boolean,
    contentDrafts: List<com.example.data.model.ContentDraftEntity>,
    isContentGenerating: Boolean,
    automationConfig: com.example.data.model.AutomationConfigEntity,
    automationLogs: List<com.example.data.model.AutomationLogEntity>,
    apiIntegrations: List<com.example.data.model.ApiIntegrationEntity>,
    isResearchRunning: Boolean,
    lastResearchSummary: String?,
    isSyncingOffers: Boolean,
    secondsUntilNextSync: Int,
    lastSyncMillis: Long?,
    lastSyncStatusText: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (section) {
            AppSection.OVERVIEW -> OverviewScreen(
                metrics = metrics,
                firms = firms,
                offers = offers,
                searchQuery = searchQuery,
                isLiveSyncEnabled = automationConfig.isSchedulerEnabled,
                isSyncingOffers = isSyncingOffers,
                secondsUntilNextSync = secondsUntilNextSync,
                syncIntervalMinutes = automationConfig.scanFrequencyMinutes,
                lastSyncMillis = lastSyncMillis,
                lastSyncStatus = lastSyncStatusText,
                onToggleLiveSync = viewModel::toggleRealTimeSync,
                onSyncNow = viewModel::syncOffersNow,
                onNavigate = viewModel::selectSection
            )
            AppSection.AI_AGENT -> AiResearchAgentScreen(
                aiNoticeBanner = viewModel.aiNoticeBanner,
                isRunning = isResearchRunning,
                lastSummary = lastResearchSummary,
                offers = offers,
                onRunSweep = viewModel::runResearchAgent,
                onNavigateToVerify = { viewModel.selectSection(AppSection.VERIFICATION) }
            )
            AppSection.VERIFICATION -> VerificationCenterScreen(
                offers = offers,
                searchQuery = searchQuery,
                isLiveSyncEnabled = automationConfig.isSchedulerEnabled,
                isSyncingOffers = isSyncingOffers,
                secondsUntilNextSync = secondsUntilNextSync,
                syncIntervalMinutes = automationConfig.scanFrequencyMinutes,
                lastSyncMillis = lastSyncMillis,
                lastSyncStatus = lastSyncStatusText,
                onToggleLiveSync = viewModel::toggleRealTimeSync,
                onSyncNow = viewModel::syncOffersNow,
                onUpdateStatus = { offer, status -> viewModel.updateOfferVerification(offer, status) }
            )
            AppSection.WORKFLOW -> VisualWorkflowScreen(
                nodes = workflowNodes,
                edges = workflowEdges,
                activeNodeId = activeWorkflowNodeId,
                selectedNodeId = selectedWorkflowNodeId,
                isWorkflowRunning = isWorkflowRunning,
                onSelectNode = viewModel::selectWorkflowNode,
                onMoveNode = viewModel::moveWorkflowNode,
                onToggleNode = viewModel::toggleWorkflowNode,
                onAddNode = viewModel::addWorkflowNode,
                onConnectNodes = viewModel::connectWorkflowNodes,
                onDeleteNode = viewModel::deleteWorkflowNode,
                onSimulateRun = viewModel::simulateWorkflowRun
            )
            AppSection.CONTENT_STUDIO -> ContentStudioScreen(
                aiNoticeBanner = viewModel.aiNoticeBanner,
                firms = firms,
                offers = offers,
                drafts = contentDrafts,
                isGenerating = isContentGenerating,
                onGenerateDraft = viewModel::generateSocialDraft,
                onApproveDraft = viewModel::approveContentDraft,
                onDeleteDraft = viewModel::deleteContentDraft
            )
            AppSection.DATABASE -> DatabaseScreen(
                firms = firms,
                offers = offers,
                searchQuery = searchQuery,
                onAddFirm = viewModel::addFirm
            )
            AppSection.AUTOMATION -> AutomationScreen(
                config = automationConfig,
                logs = automationLogs,
                onSaveConfig = viewModel::updateAutomationConfig
            )
            AppSection.SETTINGS -> SettingsIntegrationsScreen(
                integrations = apiIntegrations,
                onTestIntegration = viewModel::testIntegration
            )
        }
    }
}

private fun sectionIcon(section: AppSection): ImageVector = when (section) {
    AppSection.OVERVIEW -> Icons.Outlined.Dashboard
    AppSection.AI_AGENT -> Icons.Outlined.AutoAwesome
    AppSection.VERIFICATION -> Icons.Outlined.FactCheck
    AppSection.WORKFLOW -> Icons.Outlined.Hub
    AppSection.CONTENT_STUDIO -> Icons.Outlined.EditNote
    AppSection.DATABASE -> Icons.Outlined.Storage
    AppSection.AUTOMATION -> Icons.Outlined.Schedule
    AppSection.SETTINGS -> Icons.Outlined.Settings
}
