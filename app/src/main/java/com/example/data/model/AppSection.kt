package com.example.data.model

enum class AppSection(
    val shortLabel: String,
    val fullTitle: String,
    val subtitle: String
) {
    OVERVIEW("Overview", "Overview Dashboard", "Global prop firm deal intelligence & analytics"),
    AI_AGENT("AI Agent", "AI Research Agent", "Automated discovery & deal hunting controls"),
    VERIFICATION("Verify", "Offer Verification Center", "Source URLs, evidence logs & confidence audit"),
    WORKFLOW("Workflow", "Visual Workflow Builder", "Drag-and-drop deal automation pipeline"),
    CONTENT_STUDIO("Studio", "Content Studio", "Multi-platform social creative generator"),
    DATABASE("Database", "Prop Firm Database", "60+ worldwide firms & new discoveries"),
    AUTOMATION("Automation", "Automation & Logs", "Scan frequency, schedules & run history"),
    SETTINGS("Settings", "Settings & API Integrations", "Credentials, webhooks & connection diagnostics")
}
