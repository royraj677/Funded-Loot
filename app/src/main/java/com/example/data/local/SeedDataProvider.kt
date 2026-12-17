package com.example.data.local

import com.example.data.model.ApiIntegrationEntity
import com.example.data.model.AutomationConfigEntity
import com.example.data.model.AutomationLogEntity
import com.example.data.model.ContentDraftEntity
import com.example.data.model.FirmStatus
import com.example.data.model.IntegrationStatus
import com.example.data.model.MarketType
import com.example.data.model.OfferType
import com.example.data.model.PropFirmEntity
import com.example.data.model.PropOfferEntity
import com.example.data.model.SocialPlatform
import com.example.data.model.VerificationStatus
import com.example.data.model.WorkflowEdgeEntity
import com.example.data.model.WorkflowNodeEntity
import com.example.data.model.WorkflowNodeType

object SeedDataProvider {

    fun buildPropFirms(): List<PropFirmEntity> {
        val raw = listOf(
            // 1-20: Leading Global Forex / CFD & Multi-Asset Firms
            Triple("ftmo", "FTMO", MarketType.FOREX) to listOf("Czechia", "https://ftmo.com", "$200K", "80-90%", "98", FirmStatus.ACTIVE.name),
            Triple("fundingpips", "FundingPips", MarketType.FOREX) to listOf("UAE", "https://fundingpips.com", "$300K", "80-100%", "95", FirmStatus.ACTIVE.name),
            Triple("the5ers", "The5ers", MarketType.FOREX) to listOf("Israel / UK", "https://the5ers.com", "$4M Scale", "80-100%", "97", FirmStatus.ACTIVE.name),
            Triple("e8markets", "E8 Markets", MarketType.MULTI_ASSET) to listOf("USA", "https://e8markets.com", "$1M", "80-100%", "94", FirmStatus.ACTIVE.name),
            Triple("fundednext", "FundedNext", MarketType.FOREX) to listOf("UAE", "https://fundednext.com", "$300K", "80-95%", "94", FirmStatus.ACTIVE.name),
            Triple("alpha_capital", "Alpha Capital Group", MarketType.FOREX) to listOf("UK", "https://alphacapitalgroup.uk", "$2M Scale", "80%", "93", FirmStatus.ACTIVE.name),
            Triple("maven", "Maven Trading", MarketType.FOREX) to listOf("Canada", "https://maventrading.com", "$200K", "80%", "90", FirmStatus.ACTIVE.name),
            Triple("brightfunded", "BrightFunded", MarketType.MULTI_ASSET) to listOf("Netherlands", "https://brightfunded.com", "$400K", "80-100%", "91", FirmStatus.ACTIVE.name),
            Triple("blueberry_funded", "Blueberry Funded", MarketType.FOREX) to listOf("Australia", "https://blueberryfunded.com", "$400K", "80-90%", "92", FirmStatus.ACTIVE.name),
            Triple("thinkcapital", "ThinkCapital", MarketType.FOREX) to listOf("UK / Global", "https://thinkcapital.com", "$300K", "80-90%", "91", FirmStatus.ACTIVE.name),
            Triple("oanda_prop", "OANDA Prop Trader", MarketType.FOREX) to listOf("Global", "https://proptrader.oanda.com", "$500K", "80-90%", "96", FirmStatus.ACTIVE.name),
            Triple("axi_select", "Axi Select", MarketType.FOREX) to listOf("Australia", "https://axi.com/select", "$1M", "Up to 90%", "95", FirmStatus.ACTIVE.name),
            Triple("fxify", "FXIFY", MarketType.FOREX) to listOf("UK", "https://fxify.com", "$400K", "75-90%", "90", FirmStatus.ACTIVE.name),
            Triple("lark_funding", "Lark Funding", MarketType.FOREX) to listOf("Canada", "https://larkfunding.com", "$400K", "80-90%", "89", FirmStatus.ACTIVE.name),
            Triple("aquafunded", "AquaFunded", MarketType.FOREX) to listOf("UAE", "https://aquafunded.com", "$400K", "80-95%", "88", FirmStatus.ACTIVE.name),
            Triple("city_traders_imperium", "City Traders Imperium", MarketType.FOREX) to listOf("UAE / UK", "https://citytradersimperium.com", "$2M Scale", "80-100%", "92", FirmStatus.ACTIVE.name),
            Triple("fintokei", "Fintokei", MarketType.FOREX) to listOf("Czechia / Japan", "https://fintokei.com", "$400K", "80-95%", "91", FirmStatus.ACTIVE.name),
            Triple("audacity_capital", "Audacity Capital", MarketType.FOREX) to listOf("UK", "https://audacitycapital.co.uk", "$240K", "75-85%", "89", FirmStatus.ACTIVE.name),
            Triple("dna_funded", "DNA Funded", MarketType.FOREX) to listOf("Australia", "https://dnafunded.com", "$600K", "80-90%", "90", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("ic_funded", "IC Funded", MarketType.FOREX) to listOf("Global", "https://icfunded.com", "$500K", "75-80%", "90", FirmStatus.ACTIVE.name),

            // 21-40: Futures Prop Firms
            Triple("topstep", "Topstep", MarketType.FUTURES) to listOf("USA", "https://topstep.com", "$150K x5", "90%", "97", FirmStatus.ACTIVE.name),
            Triple("apex_trader", "Apex Trader Funding", MarketType.FUTURES) to listOf("USA", "https://apextraderfunding.com", "$300K x20", "90-100%", "92", FirmStatus.ACTIVE.name),
            Triple("myfundedfutures", "MyFundedFutures", MarketType.FUTURES) to listOf("USA", "https://myfundedfutures.com", "$600K", "90%", "94", FirmStatus.ACTIVE.name),
            Triple("takeprofittrader", "Take Profit Trader", MarketType.FUTURES) to listOf("USA", "https://takeprofittrader.com", "$150K x5", "80-90%", "93", FirmStatus.ACTIVE.name),
            Triple("tradeify", "Tradeify", MarketType.FUTURES) to listOf("USA", "https://tradeify.co", "$150K x5", "90%", "91", FirmStatus.ACTIVE.name),
            Triple("bulenox", "Bulenox", MarketType.FUTURES) to listOf("USA", "https://bulenox.com", "$250K x11", "90%", "89", FirmStatus.ACTIVE.name),
            Triple("earn2trade", "Earn2Trade", MarketType.FUTURES) to listOf("USA", "https://earn2trade.com", "$400K", "80%", "92", FirmStatus.ACTIVE.name),
            Triple("leeloo_trading", "Leeloo Trading", MarketType.FUTURES) to listOf("USA", "https://leelootrading.com", "$300K", "80-90%", "87", FirmStatus.ACTIVE.name),
            Triple("tickticktrader", "TickTickTrader", MarketType.FUTURES) to listOf("USA", "https://tickticktrader.com", "$100K x3", "90%", "88", FirmStatus.ACTIVE.name),
            Triple("uprofit", "UProfit Trader", MarketType.FUTURES) to listOf("USA", "https://uprofit.com", "$200K", "80%", "86", FirmStatus.ACTIVE.name),
            Triple("elite_trader_funding", "Elite Trader Funding", MarketType.FUTURES) to listOf("USA", "https://elitetraderfunding.com", "$300K", "90%", "88", FirmStatus.ACTIVE.name),
            Triple("blusky_trading", "BluSky Trading", MarketType.FUTURES) to listOf("USA", "https://blusky.pro", "$250K", "90%", "90", FirmStatus.ACTIVE.name),
            Triple("alpha_futures", "Alpha Futures", MarketType.FUTURES) to listOf("UK / USA", "https://alpha-futures.com", "$450K", "90%", "92", FirmStatus.ACTIVE.name),
            Triple("fundednext_futures", "FundedNext Futures", MarketType.FUTURES) to listOf("UAE / Global", "https://fundednext.com/futures", "$300K", "90%", "91", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("lucid_trading", "Lucid Trading", MarketType.FUTURES) to listOf("USA", "https://lucidtrading.com", "$150K x5", "90%", "85", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("purdia_capital", "Purdia Capital", MarketType.FUTURES) to listOf("USA", "https://purdia.com", "$150K", "90%", "89", FirmStatus.ACTIVE.name),
            Triple("daytraders_com", "DayTraders.com", MarketType.FUTURES) to listOf("USA", "https://daytraders.com", "$300K", "90-100%", "86", FirmStatus.WATCHLIST.name),
            Triple("fast_track_trading", "Fast Track Trading", MarketType.FUTURES) to listOf("USA", "https://fasttracktrading.net", "$300K", "90%", "78", FirmStatus.WATCHLIST.name),
            Triple("oneup_trader", "OneUp Trader", MarketType.FUTURES) to listOf("USA", "https://oneuptrader.com", "$250K", "90%", "88", FirmStatus.ACTIVE.name),
            Triple("traders_with_edge", "Traders With Edge", MarketType.MULTI_ASSET) to listOf("Hong Kong", "https://traderswithedge.com", "$3M Scale", "80%", "85", FirmStatus.ACTIVE.name),

            // 41-54: Crypto & Multi-Asset Firms
            Triple("breakout_prop", "Breakout Prop", MarketType.CRYPTO) to listOf("Global", "https://breakoutprop.com", "$200K", "80-90%", "92", FirmStatus.ACTIVE.name),
            Triple("hyrotrader", "HyroTrader", MarketType.CRYPTO) to listOf("Czechia", "https://hyrotrader.com", "$200K", "70-90%", "90", FirmStatus.ACTIVE.name),
            Triple("crypto_fund_trader", "Crypto Fund Trader", MarketType.CRYPTO) to listOf("Switzerland", "https://cryptofundtrader.com", "$200K", "80%", "87", FirmStatus.ACTIVE.name),
            Triple("bitfunded", "BitFunded", MarketType.CRYPTO) to listOf("Global", "https://bitfunded.com", "$100K", "80%", "84", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("hashhedge", "HashHedge", MarketType.CRYPTO) to listOf("UAE", "https://hashhedge.com", "$100K", "80%", "83", FirmStatus.WATCHLIST.name),
            Triple("forfx", "ForFX", MarketType.FOREX) to listOf("Cyprus", "https://forfx.com", "$200K", "80%", "86", FirmStatus.ACTIVE.name),
            Triple("seacrest_markets", "Seacrest Funded", MarketType.FOREX) to listOf("South Africa", "https://seacrestfunded.io", "$400K", "80-90%", "88", FirmStatus.ACTIVE.name),
            Triple("goat_funded", "Goat Funded Trader", MarketType.FOREX) to listOf("Spain / Global", "https://goatfundedtrader.com", "$400K", "80-95%", "87", FirmStatus.ACTIVE.name),
            Triple("instant_funding", "Instant Funding", MarketType.FOREX) to listOf("UK", "https://instantfunding.io", "$1.25M", "80-90%", "89", FirmStatus.ACTIVE.name),
            Triple("fx_funded_365", "Funded Trading Plus", MarketType.FOREX) to listOf("UK", "https://fundedtradingplus.com", "$2.5M", "80-100%", "93", FirmStatus.ACTIVE.name),
            Triple("fidelcrest", "Fidelcrest", MarketType.FOREX) to listOf("Estonia", "https://fidelcrest.com", "$2M", "80-90%", "82", FirmStatus.WATCHLIST.name),
            Triple("lux_trading", "Lux Trading Firm", MarketType.MULTI_ASSET) to listOf("UK", "https://luxtradingfirm.com", "$10M Scale", "75%", "88", FirmStatus.ACTIVE.name),
            Triple("sabiotrade", "SabioTrade", MarketType.MULTI_ASSET) to listOf("Ireland", "https://sabiotrade.com", "$650K", "80-90%", "86", FirmStatus.ACTIVE.name),
            Triple("toptier_trader", "TopTier Trader", MarketType.FOREX) to listOf("USA / Global", "https://toptiertrader.com", "$600K", "80-90%", "85", FirmStatus.ACTIVE.name),

            // 55-64: Stocks / Options & Newer Global Entrants
            Triple("trade_the_pool", "Trade The Pool", MarketType.STOCKS) to listOf("Israel / Global", "https://tradethepool.com", "$260K", "70-80%", "94", FirmStatus.ACTIVE.name),
            Triple("maverick_trading", "Maverick Trading", MarketType.STOCKS) to listOf("USA", "https://mavericktrading.com", "$400K", "70-80%", "91", FirmStatus.ACTIVE.name),
            Triple("smb_capital_eval", "Vanquish Trader", MarketType.STOCKS) to listOf("USA", "https://vanquishtrader.com", "$200K", "80%", "86", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("ment_funding", "Ment Funding", MarketType.MULTI_ASSET) to listOf("USA", "https://mentfunding.com", "$2M", "75-90%", "85", FirmStatus.ACTIVE.name),
            Triple("bespoke_funding", "WeGetFunded", MarketType.FOREX) to listOf("UAE", "https://wegetfunded.com", "$300K", "80%", "81", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("nordic_funder", "Nordic Funder", MarketType.FOREX) to listOf("Sweden", "https://nordicfunder.com", "$200K", "80-90%", "83", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("pipfarm", "PipFarm", MarketType.FOREX) to listOf("Singapore", "https://pipfarm.com", "$300K", "70-95%", "89", FirmStatus.ACTIVE.name),
            Triple("tx3_funding", "TX3 Funding", MarketType.FOREX) to listOf("USA / Global", "https://tx3funding.com", "$300K", "80-90%", "86", FirmStatus.ACTIVE.name),
            Triple("funded_squad", "FundedSquad", MarketType.FOREX) to listOf("UAE", "https://fundedsquad.com", "$200K", "80%", "80", FirmStatus.NEWLY_LAUNCHED.name),
            Triple("atlas_funded", "Atlas Funded", MarketType.FOREX) to listOf("UK", "https://atlasfunded.com", "$400K", "80-90%", "84", FirmStatus.NEWLY_LAUNCHED.name)
        )

        return raw.map { (key, meta) ->
            PropFirmEntity(
                id = key.first,
                name = key.second,
                marketType = key.third.name,
                region = meta[0],
                websiteUrl = meta[1],
                maxAllocation = meta[2],
                profitSplit = meta[3],
                trustScore = meta[4].toInt(),
                status = meta[5],
                isDemoData = true,
                notes = "DEMO catalog metadata for ${key.second}. Verify live terms on official site before publishing."
            )
        }
    }

    fun buildDemoOffers(): List<PropOfferEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            PropOfferEntity(
                id = "demo_offer_1",
                firmId = "fundingpips",
                firmName = "FundingPips",
                title = "[DEMO] 20% Off 2-Step Pro Evaluation",
                promoCode = "DEMO-LOOT20",
                discountLabel = "20% OFF",
                offerType = OfferType.DISCOUNT.name,
                verificationStatus = VerificationStatus.VERIFIED.name,
                confidenceScore = 96,
                officialSourceUrl = "https://fundingpips.com/promotions",
                evidenceSnippet = "[DEMO EVIDENCE] Sample verification snapshot matching official promotional banner terms & checkout code validation.",
                expiryDate = "2026-12-31",
                isDemoData = true,
                discoveredAtMillis = now - 1_800_000L
            ),
            PropOfferEntity(
                id = "demo_offer_2",
                firmId = "topstep",
                firmName = "Topstep",
                title = "[DEMO] $49 50K Trading Combine Launch Rate",
                promoCode = "DEMO-COMBINE49",
                discountLabel = "$49 ENTRY",
                offerType = OfferType.DISCOUNT.name,
                verificationStatus = VerificationStatus.VERIFIED.name,
                confidenceScore = 94,
                officialSourceUrl = "https://topstep.com/pricing",
                evidenceSnippet = "[DEMO EVIDENCE] Sample pricing page snapshot checked against published Combine fee schedule.",
                expiryDate = "2026-12-28",
                isDemoData = true,
                discoveredAtMillis = now - 3_600_000L
            ),
            PropOfferEntity(
                id = "demo_offer_3",
                firmId = "fundednext",
                firmName = "FundedNext",
                title = "[DEMO] 15% Off + 150% Fee Refund Perk",
                promoCode = "DEMO-NEXT15",
                discountLabel = "15% + REFUND",
                offerType = OfferType.LAUNCH_PROMO.name,
                verificationStatus = VerificationStatus.PENDING_REVIEW.name,
                confidenceScore = 79,
                officialSourceUrl = "https://fundednext.com",
                evidenceSnippet = "[DEMO EVIDENCE] Detected in sample sweep. Awaiting secondary checkout validation before marking Verified.",
                expiryDate = "2026-12-25",
                isDemoData = true,
                discoveredAtMillis = now - 5_400_000L
            ),
            PropOfferEntity(
                id = "demo_offer_4",
                firmId = "the5ers",
                firmName = "The5ers",
                title = "[DEMO] High Stakes $5K Challenge Giveaway",
                promoCode = "NO CODE (DEMO)",
                discountLabel = "GIVEAWAY",
                offerType = OfferType.GIVEAWAY.name,
                verificationStatus = VerificationStatus.VERIFIED.name,
                confidenceScore = 91,
                officialSourceUrl = "https://the5ers.com/community",
                evidenceSnippet = "[DEMO EVIDENCE] Sample official community giveaway rules & end date parsed from announcement.",
                expiryDate = "2026-12-24",
                isDemoData = true,
                discoveredAtMillis = now - 7_200_000L
            ),
            PropOfferEntity(
                id = "demo_offer_5",
                firmId = "myfundedfutures",
                firmName = "MyFundedFutures",
                title = "[DEMO] No Activation Fee Starter Promo",
                promoCode = "DEMO-NOFEE",
                discountLabel = "$0 ACTIVATION",
                offerType = OfferType.DISCOUNT.name,
                verificationStatus = VerificationStatus.VERIFIED.name,
                confidenceScore = 93,
                officialSourceUrl = "https://myfundedfutures.com/plans",
                evidenceSnippet = "[DEMO EVIDENCE] Sample verified plan table showing waived activation fee on Starter tier.",
                expiryDate = "2026-12-30",
                isDemoData = true,
                discoveredAtMillis = now - 9_000_000L
            ),
            PropOfferEntity(
                id = "demo_offer_6",
                firmId = "dna_funded",
                firmName = "DNA Funded",
                title = "[DEMO] New Launch Free $10K Trial Challenge",
                promoCode = "DEMO-DNATRIAL",
                discountLabel = "FREE TRIAL",
                offerType = OfferType.FREE_CHALLENGE.name,
                verificationStatus = VerificationStatus.UNVERIFIED.name,
                confidenceScore = 62,
                officialSourceUrl = "https://dnafunded.com",
                evidenceSnippet = "[DEMO EVIDENCE] Unverified discovery lead. Do NOT publish until official terms and eligibility are manually confirmed.",
                expiryDate = "2026-12-22",
                isDemoData = true,
                discoveredAtMillis = now - 10_800_000L
            ),
            PropOfferEntity(
                id = "demo_offer_7",
                firmId = "apex_trader",
                firmName = "Apex Trader Funding",
                title = "[DEMO] 80% Off Evaluation Recurring Discount",
                promoCode = "DEMO-APEX80",
                discountLabel = "80% OFF",
                offerType = OfferType.DISCOUNT.name,
                verificationStatus = VerificationStatus.EXPIRED.name,
                confidenceScore = 95,
                officialSourceUrl = "https://apextraderfunding.com",
                evidenceSnippet = "[DEMO EVIDENCE] Sample promo window ended; automatically archived to Expired queue.",
                expiryDate = "2026-12-10",
                isDemoData = true,
                discoveredAtMillis = now - 86_400_000L
            ),
            PropOfferEntity(
                id = "demo_offer_8",
                firmId = "breakout_prop",
                firmName = "Breakout Prop",
                title = "[DEMO] BOGO $25K Crypto Evaluation",
                promoCode = "DEMO-BOGO25",
                discountLabel = "BOGO 1+1",
                offerType = OfferType.BOGO.name,
                verificationStatus = VerificationStatus.PENDING_REVIEW.name,
                confidenceScore = 74,
                officialSourceUrl = "https://breakoutprop.com",
                evidenceSnippet = "[DEMO EVIDENCE] Sample promo detected in community changelog; needs official domain confirmation.",
                expiryDate = "2026-12-29",
                isDemoData = true,
                discoveredAtMillis = now - 14_400_000L
            ),
            PropOfferEntity(
                id = "demo_offer_9",
                firmId = "fundednext_futures",
                firmName = "FundedNext Futures",
                title = "[DEMO] Launch Week 30% Off Futures Rapid",
                promoCode = "DEMO-FNF30",
                discountLabel = "30% OFF",
                offerType = OfferType.LAUNCH_PROMO.name,
                verificationStatus = VerificationStatus.UNVERIFIED.name,
                confidenceScore = 58,
                officialSourceUrl = "https://fundednext.com/futures",
                evidenceSnippet = "[DEMO EVIDENCE] Newly discovered launch banner sample; requires human or live scraper check.",
                expiryDate = "2026-12-27",
                isDemoData = true,
                discoveredAtMillis = now - 4_000_000L
            ),
            PropOfferEntity(
                id = "demo_offer_10",
                firmId = "trade_the_pool",
                firmName = "Trade The Pool",
                title = "[DEMO] 10% Off Unlimited Buying Power Plan",
                promoCode = "DEMO-STOCKS10",
                discountLabel = "10% OFF",
                offerType = OfferType.DISCOUNT.name,
                verificationStatus = VerificationStatus.EXPIRED.name,
                confidenceScore = 90,
                officialSourceUrl = "https://tradethepool.com",
                evidenceSnippet = "[DEMO EVIDENCE] Expired seasonal discount sample retained for historical analytics.",
                expiryDate = "2026-12-05",
                isDemoData = true,
                discoveredAtMillis = now - 172_800_000L
            )
        )
    }

    fun buildDefaultWorkflowNodes(): List<WorkflowNodeEntity> = listOf(
        WorkflowNodeEntity(
            id = "node_research",
            title = "AI Research Agent",
            nodeType = WorkflowNodeType.RESEARCH.name,
            posX = 40f,
            posY = 60f,
            configSummary = "Scan 64 firm domains for discounts, giveaways & launches",
            isEnabled = true,
            stepOrder = 1
        ),
        WorkflowNodeEntity(
            id = "node_verify",
            title = "Source Verification",
            nodeType = WorkflowNodeType.VERIFY.name,
            posX = 360f,
            posY = 60f,
            configSummary = "Require official URL + evidence + >=85% confidence",
            isEnabled = true,
            stepOrder = 2
        ),
        WorkflowNodeEntity(
            id = "node_filter",
            title = "Deal Quality Filter",
            nodeType = WorkflowNodeType.FILTER.name,
            posX = 680f,
            posY = 60f,
            configSummary = "Trust >= 85, non-expired, exclude watchlist firms",
            isEnabled = true,
            stepOrder = 3
        ),
        WorkflowNodeEntity(
            id = "node_dedupe",
            title = "Duplicate Check",
            nodeType = WorkflowNodeType.DUPLICATE_CHECK.name,
            posX = 680f,
            posY = 290f,
            configSummary = "Hash firmId + promoCode against active 14d window",
            isEnabled = true,
            stepOrder = 4
        ),
        WorkflowNodeEntity(
            id = "node_content",
            title = "Generate Content",
            nodeType = WorkflowNodeType.GENERATE_CONTENT.name,
            posX = 360f,
            posY = 290f,
            configSummary = "Draft IG Post, Reel script, Story, FB & YT Community",
            isEnabled = true,
            stepOrder = 5
        ),
        WorkflowNodeEntity(
            id = "node_approval",
            title = "Human Approval Gate",
            nodeType = WorkflowNodeType.APPROVAL.name,
            posX = 40f,
            posY = 290f,
            configSummary = "Manual review required before external social publish",
            isEnabled = true,
            stepOrder = 6
        ),
        WorkflowNodeEntity(
            id = "node_publish",
            title = "Publish Channels",
            nodeType = WorkflowNodeType.PUBLISH.name,
            posX = 40f,
            posY = 510f,
            configSummary = "Paused until Meta & YouTube APIs are configured",
            isEnabled = false,
            stepOrder = 7
        )
    )

    fun buildDefaultWorkflowEdges(): List<WorkflowEdgeEntity> = listOf(
        WorkflowEdgeEntity("e1", "node_research", "node_verify"),
        WorkflowEdgeEntity("e2", "node_verify", "node_filter"),
        WorkflowEdgeEntity("e3", "node_filter", "node_dedupe"),
        WorkflowEdgeEntity("e4", "node_dedupe", "node_content"),
        WorkflowEdgeEntity("e5", "node_content", "node_approval"),
        WorkflowEdgeEntity("e6", "node_approval", "node_publish")
    )

    fun buildDemoContentDrafts(): List<ContentDraftEntity> = listOf(
        ContentDraftEntity(
            id = "demo_draft_ig",
            platform = SocialPlatform.INSTAGRAM_POST.name,
            firmName = "FundingPips",
            offerTitle = "[DEMO] 20% Off 2-Step Pro Evaluation",
            headline = "[DEMO] Save 20% on FundingPips 2-Step Pro",
            bodyText = "[DEMO SAMPLE DRAFT] Looking to scale a funded FX account? Check the verified promo details directly on FundingPips' official promotions page before checkout.\n\nCode: DEMO-LOOT20 | Valid through 2026-12-31 (Sample Data).",
            hashtags = "#PropTrading #FundedTrader #ForexDeals #FundedLoot #DemoData",
            callToAction = "Verify terms via official link in bio before entering.",
            isDemoOutput = true,
            status = "DEMO DRAFT"
        ),
        ContentDraftEntity(
            id = "demo_draft_yt",
            platform = SocialPlatform.YOUTUBE_COMMUNITY.name,
            firmName = "Topstep",
            offerTitle = "[DEMO] $49 50K Trading Combine Launch Rate",
            headline = "[DEMO] Futures Deal Breakdown: Topstep 50K Rate",
            bodyText = "[DEMO SAMPLE DRAFT] Quick futures prop update: Topstep's sample 50K Combine entry rate is tracked at $49 in our DEMO catalog. Always confirm live reset & activation rules on topstep.com.",
            hashtags = "#FuturesTrading #Topstep #PropFirmDeals #Demo",
            callToAction = "Which futures firm should the Research Agent audit next?",
            isDemoOutput = true,
            status = "DEMO DRAFT"
        )
    )

    fun buildDefaultAutomationConfig(): AutomationConfigEntity = AutomationConfigEntity(
        id = 1,
        scanFrequencyMinutes = 60,
        activeWindowStart = "06:00 UTC",
        activeWindowEnd = "22:00 UTC",
        notifyNewDiscoveries = true,
        notifyExpiringDeals = true,
        notifyVerificationAlerts = true,
        autoPauseUnverified = true,
        minConfidenceThreshold = 85,
        isSchedulerEnabled = false
    )

    fun buildInitialLogs(): List<AutomationLogEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            AutomationLogEntity(
                id = "log_1",
                timestampMillis = now - 600_000L,
                category = "DATABASE",
                summary = "Seeded 64 worldwide prop firms & 10 DEMO offer records into local workspace.",
                status = "DEMO_SIMULATED"
            ),
            AutomationLogEntity(
                id = "log_2",
                timestampMillis = now - 420_000L,
                category = "VERIFICATION",
                summary = "Flagged 2 unverified DEMO discovery leads (DNA Funded, FundedNext Futures) — blocked from auto-publish.",
                status = "WARNING"
            ),
            AutomationLogEntity(
                id = "log_3",
                timestampMillis = now - 180_000L,
                category = "INTEGRATION",
                summary = "Firebase AI Logic disabled (user declined setup). AI Research Agent & Content Studio running in DEMO sample mode.",
                status = "BLOCKED"
            )
        )
    }

    fun buildApiIntegrations(): List<ApiIntegrationEntity> = listOf(
        ApiIntegrationEntity(
            id = "int_firebase_ai",
            name = "Gemini via Firebase AI Logic",
            category = "AI & Research",
            description = "Powers live AI Research Agent discovery & Content Studio generation without exposing API keys in client code.",
            envKeyName = "Firebase Project + App Check",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Firebase setup was declined. Currently returning clearly labeled DEMO sample AI output."
        ),
        ApiIntegrationEntity(
            id = "int_web_scraper",
            name = "Official Site Monitor / Firecrawl",
            category = "Discovery & Verification",
            description = "Server-side headless verification of prop firm promo pages, checkout codes, and expiry banners.",
            envKeyName = "FIRECRAWL_API_KEY (Server Secret)",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Not configured. Do not embed scraper keys in mobile/frontend code."
        ),
        ApiIntegrationEntity(
            id = "int_instagram",
            name = "Instagram Graph API (Meta)",
            category = "Social Publishing",
            description = "Publishes approved Posts, Reels, and Stories via Meta Business Graph API.",
            envKeyName = "META_GRAPH_ACCESS_TOKEN (Server Secret)",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Not configured. Publish node remains gated."
        ),
        ApiIntegrationEntity(
            id = "int_facebook",
            name = "Facebook Pages API",
            category = "Social Publishing",
            description = "Publishes approved deal alerts to managed Facebook Pages.",
            envKeyName = "FB_PAGE_TOKEN (Server Secret)",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Not configured."
        ),
        ApiIntegrationEntity(
            id = "int_youtube",
            name = "YouTube Data API v3",
            category = "Social Publishing",
            description = "Prepares & schedules YouTube Community posts and Shorts metadata.",
            envKeyName = "YOUTUBE_OAUTH_CLIENT (Server OAuth)",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Not configured."
        ),
        ApiIntegrationEntity(
            id = "int_alerts_webhook",
            name = "Discord / Telegram Alert Webhook",
            category = "Notifications",
            description = "Sends real-time verified deal & expiry alerts to internal team channels.",
            envKeyName = "TEAM_ALERT_WEBHOOK_URL (Server Secret)",
            status = IntegrationStatus.NOT_CONFIGURED.name,
            lastTestedMessage = "Not configured. Local in-app logs active."
        )
    )
}
