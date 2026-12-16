package com.example.data.model

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object BrandConfig {
    const val NAME = "UnReal Systems"
    const val SHORT_NAME = "UnReal"
    const val LEGAL_OPERATOR = "NotRealEngine, LLC"
    const val SUPPORT_AGENT_NAME = "UnReal AI"
    const val OFFER_NAME = "Agency OS"
    const val SERVICE_CATALOG_NAME = "SaaS IT Service Cloud"
    const val LOW_BALANCE_THRESHOLD_BDT = 50.0
    const val DAILY_FREE_AI_MESSAGES = 5
    const val CHEAP_CHAT_COST_BDT = 0.0592
}

enum class AppLocale(val code: String, val label: String) {
    EN("en", "EN"),
    BN("bn", "বাংলা")
}

data class AiModelRate(
    val provider: String,
    val providerLabel: String,
    val modelId: String,
    val displayName: String,
    val inputRateBdtPer1k: Double,
    val outputRateBdtPer1k: Double,
    val markupMultiplier: Double = 1.45
) {
    fun calculateCostBdt(inputTokens: Int, outputTokens: Int): Double {
        val baseCost = (inputTokens / 1000.0) * inputRateBdtPer1k +
            (outputTokens / 1000.0) * outputRateBdtPer1k
        return baseCost * markupMultiplier
    }
}

data class AiBundle(
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val taglineEn: String,
    val taglineBn: String,
    val priceBdt: Double,
    val creditBdt: Double,
    val costCapBdt: Double
) {
    val bonusBdt: Double get() = max(0.0, creditBdt - priceBdt)
    val approxQuestions: Int get() = (creditBdt / BrandConfig.CHEAP_CHAT_COST_BDT).roundToInt()
}

data class ServicePack(
    val slug: String,
    val title: String,
    val painHook: String,
    val fixes: String,
    val startingPrice: String
)

data class IntegrationItem(
    val id: String,
    val name: String,
    val descriptionBn: String,
    val descriptionEn: String,
    val categoryBn: String,
    val categoryEn: String,
    val emoji: String,
    val ghlPath: String? = null,
    val externalUrl: String? = null,
    val popular: Boolean = false
)

data class GhlSiteStep(
    val name: String,
    val pathUri: String,
    val url: String
)

data class GhlSite(
    val id: String,
    val name: String,
    val type: String, // "funnel" or "website"
    val url: String,
    val dateUpdated: String,
    val steps: List<GhlSiteStep>
)

data class GhlWorkflow(
    val id: String,
    val name: String,
    val status: String, // "published" or "draft"
    val version: Int,
    val createdAt: String
)

data class StudioAgentItem(
    val id: String,
    val name: String,
    val description: String,
    val status: String, // "active", "inactive", "archived"
    val versionsCount: Int,
    val updatedAt: String
)

data class VoiceAgentItem(
    val id: String,
    val name: String,
    val businessName: String,
    val language: String,
    val inboundNumber: String?,
    val welcomeMessage: String,
    val isBackupDisabled: Boolean
)

/**
 * Exact managed ad campaign setup fee calculation ported from lib/meta/service-fee.ts.
 * 15% of total ad spend, floored at ৳199 and capped at ৳2,999.
 * Minimum managed total ad spend is ৳1,000.
 */
object AdServiceFee {
    const val SERVICE_FEE_RATE = 0.15
    const val SERVICE_FEE_FLOOR_BDT = 199.0
    const val SERVICE_FEE_CAP_BDT = 2999.0
    const val MIN_MANAGED_SPEND_BDT = 1000.0

    fun serviceFeeBdt(totalBudgetBdt: Double): Double {
        if (totalBudgetBdt <= 0.0) return 0.0
        val raw = (totalBudgetBdt * SERVICE_FEE_RATE).roundToInt().toDouble()
        return min(SERVICE_FEE_CAP_BDT, max(SERVICE_FEE_FLOOR_BDT, raw))
    }

    fun meetsManagedMinimum(totalBudgetBdt: Double): Boolean {
        return totalBudgetBdt >= MIN_MANAGED_SPEND_BDT
    }

    fun serviceFeePercent(totalBudgetBdt: Double): Double {
        if (totalBudgetBdt <= 0.0) return 0.0
        return ((serviceFeeBdt(totalBudgetBdt) / totalBudgetBdt) * 1000.0).roundToInt() / 10.0
    }
}

object Catalogs {
    val aiModelRates = listOf(
        AiModelRate("openai", "OpenAI", "gpt-4o-mini", "GPT-4o mini", 0.020400, 0.081600, 1.45),
        AiModelRate("google", "Google", "gemini-3.1-flash-lite", "Gemini 3.1 Flash Lite", 0.034000, 0.204000, 1.45),
        AiModelRate("anthropic", "Anthropic", "claude-haiku-4-5", "Claude Haiku 4.5", 0.136000, 0.680000, 1.45),
        AiModelRate("openai", "OpenAI", "gpt-5.6-luna", "GPT-5.6 Luna", 0.136000, 0.816000, 1.45),
        AiModelRate("anthropic", "Anthropic", "claude-sonnet-5", "Claude Sonnet 5", 0.272000, 1.360000, 1.45)
    )

    val aiBundles = listOf(
        AiBundle(
            code = "starter",
            nameEn = "Starter",
            nameBn = "স্টার্টার",
            taglineEn = "Try AI for your business",
            taglineBn = "আপনার ব্যবসার জন্য AI চেষ্টা করুন",
            priceBdt = 699.0,
            creditBdt = 720.0,
            costCapBdt = 496.55
        ),
        AiBundle(
            code = "growth",
            nameEn = "Growth",
            nameBn = "গ্রোথ",
            taglineEn = "For a shop using AI every day",
            taglineBn = "প্রতিদিন AI ব্যবহারকারী দোকানের জন্য",
            priceBdt = 999.0,
            creditBdt = 1150.0,
            costCapBdt = 793.10
        ),
        AiBundle(
            code = "pro",
            nameEn = "Pro",
            nameBn = "প্রো",
            taglineEn = "Best value — for busy businesses",
            taglineBn = "সেরা মূল্য — ব্যস্ত ব্যবসার জন্য",
            priceBdt = 1999.0,
            creditBdt = 2600.0,
            costCapBdt = 1793.10
        )
    )

    val servicePacks = listOf(
        ServicePack("agency-os-setup", "Agency OS Setup", "Agency চালু আছে, কিন্তু delivery system নেই.", "Client workspace setup, CRM pipeline, service intake, reporting dashboard, and operator handoff.", "Starts at ৳12,000"),
        ServicePack("client-launch-sprint", "Client Launch Sprint", "New client আসে, launch process slow হয়.", "Offer page, onboarding flow, CRM capture, automation triggers, and launch checklist.", "Starts at ৳18,000"),
        ServicePack("ai-agent-operations", "AI Agent Operations", "Repeated support and admin work team time খাচ্ছে.", "AI-assisted replies, summaries, content drafts, task prompts, and agent studio setup.", "Starts at ৳10,000"),
        ServicePack("website-funnel-system", "Website & Funnel System", "Website আছে, কিন্তু lead conversion weak.", "Campaign landing page, service funnel, booking route, tracking-ready copy, and CRM handoff.", "Starts at ৳9,000"),
        ServicePack("ads-growth-ops", "Ads Growth Ops", "Ad spend চলছে, reporting and follow-up scattered.", "Meta campaign intake, budget tracking, conversion follow-up, and weekly growth review.", "Starts at ৳8,500"),
        ServicePack("premium-brand-system", "Premium Brand System", "Brand looks smaller than the agency quality.", "Brand board, service positioning, offer copy, visual polish, and customer-facing assets.", "Starts at ৳25,000"),
        ServicePack("saas-product-commerce", "SaaS Product Commerce", "Digital products sell manually and access delivery breaks.", "Product setup, checkout path, access tokens, learning delivery, and operator verification flow.", "Starts at ৳15,000"),
        ServicePack("sales-team-control", "Sales Team Control", "Staff follow-up করছে কিনা বোঝা যায় না.", "Pipeline hygiene, activity review, lead ownership, daily action list, and manager reporting.", "Starts at ৳16,000"),
        ServicePack("client-experience-portal", "Client Experience Portal", "Clients বারবার status জানতে চায়.", "Client hub, intake form, status updates, service handoff, and support escalation flow.", "Starts at ৳22,000"),
        ServicePack("agency-leak-audit", "Agency Leak Audit", "Revenue, delivery, and reporting কোথায় leak হচ্ছে পরিষ্কার না.", "Lead source audit, follow-up gaps, delivery process review, tool audit, and fix roadmap.", "Starts at ৳7,500")
    )

    val integrations = listOf(
        IntegrationItem("whatsapp", "WhatsApp Business", "ব্যবসায়িক হোয়াটসঅ্যাপ থেকে সরাসরি মেসেজ পাঠান", "Send messages directly via WhatsApp Business", "মেসেজিং", "Messaging", "📱", ghlPath = "integration/whatsapp", popular = true),
        IntegrationItem("facebook", "Facebook", "Facebook পেজ ও Messenger ইন্টিগ্রেশন", "Facebook Page & Messenger integration", "মেসেজিং", "Messaging", "📘", ghlPath = "integration/facebook", popular = true),
        IntegrationItem("instagram", "Instagram", "Instagram DM ও কমেন্ট ম্যানেজমেন্ট", "Instagram DM & comment management", "মেসেজিং", "Messaging", "📸", ghlPath = "integration/instagram"),
        IntegrationItem("gmail", "Gmail", "Gmail দিয়ে ইমেইল পাঠান ও গ্রহণ করুন", "Send and receive emails with Gmail", "মেসেজিং", "Messaging", "📧", ghlPath = "integration/gmail", popular = true),
        IntegrationItem("stripe", "Stripe", "আন্তর্জাতিক কার্ড পেমেন্ট গ্রহণ করুন", "Accept international card payments", "পেমেন্ট", "Payments", "💳", ghlPath = "payment/stripe", popular = true),
        IntegrationItem("paypal", "PayPal", "PayPal দিয়ে পেমেন্ট গ্রহণ করুন", "Accept payments via PayPal", "পেমেন্ট", "Payments", "🅿️", ghlPath = "payment/paypal"),
        IntegrationItem("bkash", "bKash", "বাংলাদেশের সবচেয়ে জনপ্রিয় মোবাইল ব্যাংকিং", "Bangladesh's leading mobile banking rail", "পেমেন্ট", "Payments", "🟣", externalUrl = "https://www.bkash.com/business", popular = true),
        IntegrationItem("nagad", "Nagad", "ডাক বিভাগের ডিজিটাল আর্থিক সেবা", "Bangladesh Postal Department digital finance", "পেমেন্ট", "Payments", "🟠", externalUrl = "https://nagad.com.bd"),
        IntegrationItem("sslcommerz", "SSLCommerz", "বাংলাদেশের সেরা পেমেন্ট গেটওয়ে", "Bangladesh's premier payment gateway", "পেমেন্ট", "Payments", "🔒", externalUrl = "https://sslcommerz.com", popular = true),
        IntegrationItem("google_business", "Google Business", "Google My Business রিভিউ ও মেসেজ", "Google Business Profile reviews & messages", "গুগল", "Google", "🗺️", ghlPath = "integration/gmb", popular = true),
        IntegrationItem("google_analytics", "Google Analytics", "ওয়েবসাইট ট্র্যাফিক অ্যানালিটিক্স", "Website traffic analytics", "গুগল", "Google", "📊", externalUrl = "https://analytics.google.com"),
        IntegrationItem("google_ads", "Google Ads", "Google বিজ্ঞাপন ক্যাম্পেইন", "Google Ads campaigns", "গুগল", "Google", "🎯", externalUrl = "https://ads.google.com"),
        IntegrationItem("zoom", "Zoom", "ভিডিও কল ও মিটিং", "Video calls and meetings", "প্রোডাক্টিভিটি", "Productivity", "📹", ghlPath = "integration/zoom"),
        IntegrationItem("google_calendar", "Google Calendar", "অ্যাপয়েন্টমেন্ট ও ক্যালেন্ডার সিঙ্ক", "Appointments and calendar sync", "প্রোডাক্টিভিটি", "Productivity", "📅", ghlPath = "integration/google-calendar", popular = true),
        IntegrationItem("slack", "Slack", "টিম নোটিফিকেশন ও কমিউনিকেশন", "Team notifications and communication", "প্রোডাক্টিভিটি", "Productivity", "💬", externalUrl = "https://slack.com"),
        IntegrationItem("notion", "Notion", "নোট, ডক্স ও টিম উইকি একসাথে রাখুন", "Notes, docs, and team wiki in one place", "প্রোডাক্টিভিটি", "Productivity", "📓", externalUrl = "https://www.notion.so", popular = true),
        IntegrationItem("hubspot", "HubSpot", "CRM, মার্কেটিং ও সেলস টুলস", "CRM, marketing, and sales tools", "প্রোডাক্টিভিটি", "Productivity", "🧡", externalUrl = "https://www.hubspot.com"),
        IntegrationItem("shopify", "Shopify", "Shopify স্টোরের অর্ডার ও গ্রাহক সিঙ্ক", "Sync Shopify orders and customers", "ই-কমার্স", "eCommerce", "🛍️", externalUrl = "https://shopify.com"),
        IntegrationItem("woocommerce", "WooCommerce", "WordPress WooCommerce স্টোর", "WordPress WooCommerce store", "ই-কমার্স", "eCommerce", "🛒", externalUrl = "https://woocommerce.com"),
        IntegrationItem("youtube", "YouTube", "YouTube চ্যানেল কানেক্ট করুন", "Connect your YouTube channel", "সোশ্যাল", "Social", "▶️", ghlPath = "integration/youtube"),
        IntegrationItem("tiktok", "TikTok", "TikTok বিজ্ঞাপন ও কনটেন্ট", "TikTok ads and content", "সোশ্যাল", "Social", "🎵", ghlPath = "integration/tiktok"),
        IntegrationItem("linkedin", "LinkedIn", "B2B লিড জেনারেশন ও পোস্টিং", "B2B lead generation and posting", "সোশ্যাল", "Social", "💼", externalUrl = "https://linkedin.com")
    )

    val paymentMethods = listOf(
        "bkash" to ("bKash" to "বিকাশ"),
        "nagad" to ("Nagad" to "নগদ"),
        "rocket" to ("Rocket" to "রকেট"),
        "upay" to ("Upay" to "উপায়"),
        "bank" to ("Bank Transfer" to "ব্যাংক ট্রান্সফার"),
        "cash" to ("Cash" to "নগদ টাকা")
    )

    val adObjectives = listOf(
        "messages" to ("Get WhatsApp messages" to "WhatsApp মেসেজ পান"),
        "leads" to ("Collect customer details" to "কাস্টমারের তথ্য সংগ্রহ করুন"),
        "traffic" to ("Send people to my website" to "ওয়েবসাইটে ভিজিটর আনুন"),
        "sales" to ("Sell a product" to "পণ্য বিক্রি করুন"),
        "engagement" to ("Get likes and comments" to "লাইক ও কমেন্ট পান"),
        "awareness" to ("Let more people know my shop" to "দোকানের পরিচিতি বাড়ান")
    )
}
