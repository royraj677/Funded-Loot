package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MarketType(val label: String) {
    FOREX("Forex / CFD"),
    FUTURES("Futures"),
    CRYPTO("Crypto"),
    STOCKS("Stocks / Options"),
    MULTI_ASSET("Multi-Asset")
}

enum class FirmStatus(val label: String) {
    ACTIVE("Active"),
    NEWLY_LAUNCHED("New Launch"),
    WATCHLIST("Watchlist")
}

enum class OfferType(val label: String) {
    DISCOUNT("Discount"),
    GIVEAWAY("Giveaway"),
    FREE_CHALLENGE("Free Challenge"),
    BOGO("BOGO"),
    LAUNCH_PROMO("Launch Promo")
}

enum class VerificationStatus(val label: String) {
    VERIFIED("Verified"),
    PENDING_REVIEW("Pending Review"),
    UNVERIFIED("Unverified"),
    EXPIRED("Expired"),
    REJECTED("Rejected")
}

enum class WorkflowNodeType(val label: String, val badge: String) {
    RESEARCH("Research", "AGENT"),
    VERIFY("Verify", "AUDIT"),
    FILTER("Filter", "RULES"),
    DUPLICATE_CHECK("Duplicate Check", "DEDUPE"),
    GENERATE_CONTENT("Generate Content", "STUDIO"),
    APPROVAL("Approval", "GATE"),
    PUBLISH("Publish", "SOCIAL")
}

enum class SocialPlatform(val label: String, val shortLabel: String) {
    INSTAGRAM_POST("Instagram Post", "IG Post"),
    INSTAGRAM_REEL("Instagram Reel", "IG Reel"),
    INSTAGRAM_STORY("Instagram Story", "IG Story"),
    FACEBOOK_POST("Facebook Post", "FB Post"),
    YOUTUBE_COMMUNITY("YouTube Community", "YT Post")
}

enum class IntegrationStatus(val label: String) {
    NOT_CONFIGURED("Not Configured"),
    DEMO_LOCAL_ONLY("Local Demo Only"),
    TEST_FAILED("Not Connected")
}

@Entity(tableName = "prop_firms")
data class PropFirmEntity(
    @PrimaryKey val id: String,
    val name: String,
    val marketType: String,
    val region: String,
    val websiteUrl: String,
    val maxAllocation: String,
    val profitSplit: String,
    val trustScore: Int,
    val status: String,
    val isDemoData: Boolean = true,
    val notes: String = ""
)

@Entity(tableName = "prop_offers")
data class PropOfferEntity(
    @PrimaryKey val id: String,
    val firmId: String,
    val firmName: String,
    val title: String,
    val promoCode: String,
    val discountLabel: String,
    val offerType: String,
    val verificationStatus: String,
    val confidenceScore: Int,
    val officialSourceUrl: String,
    val evidenceSnippet: String,
    val expiryDate: String,
    val isDemoData: Boolean = true,
    val discoveredAtMillis: Long = System.currentTimeMillis(),
    val lastCheckedMillis: Long = System.currentTimeMillis(),
    val liveCheckStatus: String = "Awaiting 1m check"
)

@Entity(tableName = "workflow_nodes")
data class WorkflowNodeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val nodeType: String,
    val posX: Float,
    val posY: Float,
    val configSummary: String,
    val isEnabled: Boolean = true,
    val stepOrder: Int
)

@Entity(tableName = "workflow_edges")
data class WorkflowEdgeEntity(
    @PrimaryKey val id: String,
    val fromNodeId: String,
    val toNodeId: String
)

@Entity(tableName = "content_drafts")
data class ContentDraftEntity(
    @PrimaryKey val id: String,
    val platform: String,
    val firmName: String,
    val offerTitle: String,
    val headline: String,
    val bodyText: String,
    val hashtags: String,
    val callToAction: String,
    val isDemoOutput: Boolean = true,
    val status: String = "DEMO DRAFT",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "automation_config")
data class AutomationConfigEntity(
    @PrimaryKey val id: Int = 1,
    val scanFrequencyMinutes: Int = 1,
    val activeWindowStart: String = "00:00 UTC",
    val activeWindowEnd: String = "23:59 UTC",
    val notifyNewDiscoveries: Boolean = true,
    val notifyExpiringDeals: Boolean = true,
    val notifyVerificationAlerts: Boolean = true,
    val autoPauseUnverified: Boolean = true,
    val minConfidenceThreshold: Int = 85,
    val isSchedulerEnabled: Boolean = true
)

@Entity(tableName = "automation_logs")
data class AutomationLogEntity(
    @PrimaryKey val id: String,
    val timestampMillis: Long,
    val category: String,
    val summary: String,
    val status: String
)

@Entity(tableName = "api_integrations")
data class ApiIntegrationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val description: String,
    val envKeyName: String,
    val status: String,
    val lastTestedMessage: String
)
