package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.data.model.*
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

private data class MoreMenuItem(
    val route: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val bgColor: Color,
    val tintColor: Color,
    val badge: String? = null
)

@Composable
fun MoreHubScreen(
    user: UserEntity?,
    locale: AppLocale,
    onNavigate: (String) -> Unit
) {
    val isBn = locale == AppLocale.BN
    val items = remember(user?.isAdmin) {
        buildList {
            add(MoreMenuItem("ads", "Facebook & IG Ads", "ফেসবুক ও ইনস্টা বিজ্ঞাপন", "Managed campaigns & ৳199–৳2,999 fee", "ম্যানেজড ক্যাম্পেইন ও ফি", Icons.Default.Campaign, BlueLight, BlueInfo, "Live"))
            add(MoreMenuItem("virtual_cards", "Virtual Cards", "ভার্চুয়াল কার্ড", "Order cards & one-time reveal", "কার্ড অর্ডার ও প্রদর্শন", Icons.Default.CreditCard, VioletLight, VioletPrimary))
            add(MoreMenuItem("services", "SaaS IT Services", "SaaS IT সার্ভিস", "10 Agency OS delivery packs", "১০টি এজেন্সি ডেলিভারি প্যাক", Icons.Default.Handshake, EmeraldLight, EmeraldStrong, "10"))
            add(MoreMenuItem("sites", "Sites & Funnels", "সাইট ও ফানেল", "GHL websites & landing funnels", "GHL ওয়েবসাইট ও ফানেল", Icons.Default.Web, VioletLight, VioletPrimary))
            add(MoreMenuItem("ai_agents", "Voice AI Agents", "ভয়েস AI এজেন্ট", "Inbound receptionist & call agents", "ইনবাউন্ড কল এজেন্ট", Icons.Default.RecordVoiceOver, EmeraldLight, EmeraldStrong))
            add(MoreMenuItem("agent_studio", "Agent Studio", "এজেন্ট স্টুডিও", "Custom knowledge agents & versions", "কাস্টম এজেন্ট ও ভার্সন", Icons.Default.Psychology, AmberLight, AmberWarning))
            add(MoreMenuItem("social_market", "Social Market", "সোশ্যাল মার্কেট", "Post composer & connected channels", "পোস্ট কম্পোজার ও চ্যানেল", Icons.Default.Share, BlueLight, BlueInfo))
            add(MoreMenuItem("integrations", "Integrations", "ইন্টিগ্রেশন", "22 WhatsApp, bKash, Stripe & CRM apps", "২২টি পেমেন্ট ও মেসেজিং অ্যাপ", Icons.Default.Extension, VioletLight, VioletPrimary, "22"))
            add(MoreMenuItem("app_developer", "App Developer", "অ্যাপ ডেভেলপার", "HTML/CSS/JS editor + WebView + AI", "কোড এডিটর, লাইভ প্রিভিউ ও AI", Icons.Default.Code, ObsidianHero, GoldAccent, "IDE"))
            add(MoreMenuItem("coming_soon/agentic_hq", "Agentic HQ", "এজেন্টিক HQ", "Autonomous multi-agent operations", "অটোনোমাস অপারেশন হাব", Icons.Default.Hub, SurfaceMuted, TextMuted, "Preview"))
            add(MoreMenuItem("coming_soon/meetally", "MeetAlly", "মিটঅ্যালি", "Partner & freelance marketplaces", "ফ্রিল্যান্স মার্কেটপ্লেস লিংক", Icons.Default.Storefront, SurfaceMuted, TextMuted, "Links"))
            add(MoreMenuItem("coming_soon/opportunities", "Opportunities", "অপরচুনিটি", "Managed deal pipeline stages", "সেলস পাইপলাইন ও ডিল", Icons.AutoMirrored.Filled.TrendingUp, SurfaceMuted, TextMuted, "Preview"))
            add(MoreMenuItem("coming_soon/credit_center", "Credit Center", "ক্রেডিট সেন্টার", "Working capital & ad credit line", "বিজনেস ক্রেডিট লাইন", Icons.Default.AccountBalance, SurfaceMuted, TextMuted, "Preview"))
            add(MoreMenuItem("apply/general", "Founding Pilot Apply", "পাইলট আবেদন", "Apply for Agency OS takeover", "এজেন্সি টেকওভার আবেদন", Icons.Default.AssignmentTurnedIn, EmeraldLight, EmeraldStrong))
            add(MoreMenuItem("settings", "Settings & AI Usage", "সেটিংস ও ব্যবহার", "Workspace request & 30d AI spend", "ওয়ার্কস্পেস ও ৩০ দিনের খরচ", Icons.Default.Settings, SurfaceMuted, TextPrimary))
            if (user?.isAdmin == true) {
                add(MoreMenuItem("admin", "Operator Admin Hub", "অপারেটর অ্যাডমিন হাব", "Approve deposits, cards, ads, GHL", "ডিপোজিট, কার্ড ও বিজ্ঞাপন অনুমোদন", Icons.Default.AdminPanelSettings, AmberLight, AmberWarning, "ADMIN"))
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = if (isBn) "ইকোসিস্টেম" else "ECOSYSTEM HUB",
                title = if (isBn) "সব টুলস ও অপারেশন" else "All Agency Tools",
                subtitle = if (isBn) {
                    "বিজ্ঞাপন, ভার্চুয়াল কার্ড, SaaS সার্ভিস, কোড স্টুডিও এবং অ্যাডমিন নিয়ন্ত্রণ।"
                } else {
                    "Managed ads, virtual cards, SaaS IT delivery packs, App Developer IDE, and operator tools."
                }
            )
        }

        items(items, key = { it.route }) { item ->
            Surface(
                onClick = { onNavigate(item.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("more_item_${item.route.replace("/", "_")}"),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(item.bgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = if (isBn) item.titleBn else item.titleEn,
                            tint = item.tintColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isBn) item.titleBn else item.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.badge != null) {
                                StatusBadge(
                                    text = item.badge,
                                    tone = if (item.badge == "ADMIN") BadgeTone.Warning else BadgeTone.Primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isBn) item.subtitleBn else item.subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ServicesScreen(
    locale: AppLocale,
    onApplyService: (String) -> Unit
) {
    val isBn = locale == AppLocale.BN
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = BrandConfig.SERVICE_CATALOG_NAME,
                title = if (isBn) "SaaS IT সার্ভিস ক্লাউড" else "10 Agency Delivery Packs",
                subtitle = if (isBn) {
                    "প্রতিটি প্রজেক্ট স্কোপ ও এলিজিবিলিটি রিভিউয়ের পর শুরু হয়।"
                } else {
                    "Productized IT & Agency OS delivery packs. Request scope review and founding pricing."
                }
            )
        }

        items(Catalogs.servicePacks, key = { it.slug }) { pack ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pack.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(text = pack.startingPrice, tone = BadgeTone.Accent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberLight.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = pack.painHook,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pack.fixes,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onApplyService(pack.slug) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("service_apply_${pack.slug}")
                ) {
                    Text(if (isBn) "স্কোপ আবেদন করুন" else "Request Delivery Pack")
                }
            }
        }
    }
}

@Composable
fun SitesScreen(
    user: UserEntity?,
    locale: AppLocale,
    onOpenSettings: () -> Unit,
    onOpenAdmin: (() -> Unit)?
) {
    val isBn = locale == AppLocale.BN
    val sampleSites = remember {
        listOf(
            GhlSite(
                id = "site-agency-os",
                name = "Agency OS Landing Funnel",
                type = "funnel",
                url = "https://unrealsystems.app/agency-os",
                dateUpdated = "Synced with GHL",
                steps = listOf(
                    GhlSiteStep("Founding Offer Hero", "/offer", "https://unrealsystems.app/offer"),
                    GhlSiteStep("Eligibility Intake Form", "/apply", "https://unrealsystems.app/apply"),
                    GhlSiteStep("Onboarding Confirmation", "/confirmed", "https://unrealsystems.app/confirmed")
                )
            ),
            GhlSite(
                id = "site-main-store",
                name = "SaaS IT Services Showcase",
                type = "website",
                url = "https://unrealsystems.app/services",
                dateUpdated = "Synced with GHL",
                steps = listOf(
                    GhlSiteStep("Service Packs Home", "/services", "https://unrealsystems.app/services"),
                    GhlSiteStep("Book Strategy Audit", "/audit", "https://unrealsystems.app/audit")
                )
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = if (isBn) "ওয়েব ও ফানেল" else "SITES & FUNNELS",
                title = if (isBn) "সাইট ও ল্যান্ডিং ফানেল" else "Sites & Funnels",
                subtitle = if (isBn) "আপনার সংযুক্ত ওয়ার্কস্পেসের ফানেল স্টেপ দেখুন" else "Inspect funnels, websites, and step URLs connected to your sub-account."
            )
        }

        if (user?.ghlLocationId.isNullOrBlank()) {
            item {
                WorkspaceNotConnectedCard(
                    featureName = if (isBn) "সাইট ও ফানেল" else "Sites & Funnels",
                    isBn = isBn,
                    onOpenSettings = onOpenSettings,
                    onOpenAdminProvision = onOpenAdmin
                )
            }
        } else {
            items(sampleSites, key = { it.id }) { site ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(site.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(site.url, style = MaterialTheme.typography.bodySmall, color = VioletPrimary)
                        }
                        StatusBadge(
                            text = site.type.uppercase(),
                            tone = if (site.type == "funnel") BadgeTone.Primary else BadgeTone.Accent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    site.steps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SurfaceMuted
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(step.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(step.pathUri, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiAgentsScreen(
    user: UserEntity?,
    locale: AppLocale,
    onOpenSettings: () -> Unit,
    onOpenAdmin: (() -> Unit)?
) {
    val isBn = locale == AppLocale.BN
    var agents by remember {
        mutableStateOf(
            listOf(
                VoiceAgentItem(
                    id = "va-1",
                    name = "Front Desk Bangla & EN Receptionist",
                    businessName = user?.businessName ?: "Agency Workspace",
                    language = "bn-BD / en-US",
                    inboundNumber = "+880 1XXX-XXXXXX",
                    welcomeMessage = "আসসালামু আলাইকুম! আমি UnReal Systems থেকে বলছি। কীভাবে সাহায্য করতে পারি?",
                    isBackupDisabled = false
                ),
                VoiceAgentItem(
                    id = "va-2",
                    name = "After-Hours Lead Qualifier",
                    businessName = user?.businessName ?: "Agency Workspace",
                    language = "en-US",
                    inboundNumber = null,
                    welcomeMessage = "Thanks for calling! Share your business type and preferred WhatsApp number.",
                    isBackupDisabled = true
                )
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = "VOICE AI",
                title = if (isBn) "ভয়েস AI এজেন্ট" else "Voice AI Agents",
                subtitle = if (isBn) "ইনবাউন্ড কল হ্যান্ডলিং ও ব্যাকআপ অটোমেশন" else "Manage inbound AI receptionists and after-hours qualification."
            )
        }

        if (user?.ghlLocationId.isNullOrBlank()) {
            item {
                WorkspaceNotConnectedCard(
                    featureName = if (isBn) "ভয়েস AI এজেন্ট" else "Voice AI Agents",
                    isBn = isBn,
                    onOpenSettings = onOpenSettings,
                    onOpenAdminProvision = onOpenAdmin
                )
            }
        } else {
            items(agents, key = { it.id }) { agent ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(agent.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${agent.businessName} • ${agent.language}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(
                            checked = !agent.isBackupDisabled,
                            onCheckedChange = { enabled ->
                                agents = agents.map {
                                    if (it.id == agent.id) it.copy(isBackupDisabled = !enabled) else it
                                }
                            },
                            modifier = Modifier.testTag("voice_agent_toggle_${agent.id}")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "\"${agent.welcomeMessage}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(
                            text = if (!agent.isBackupDisabled) "Active" else "Paused",
                            tone = if (!agent.isBackupDisabled) BadgeTone.Accent else BadgeTone.Gray,
                            showDot = true
                        )
                        StatusBadge(
                            text = agent.inboundNumber ?: "No number linked",
                            tone = BadgeTone.Blue
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgentStudioScreen(
    user: UserEntity?,
    locale: AppLocale,
    onOpenSettings: () -> Unit,
    onOpenAdmin: (() -> Unit)?
) {
    val isBn = locale == AppLocale.BN
    var studioAgents by remember {
        mutableStateOf(
            listOf(
                StudioAgentItem("st-1", "WhatsApp Closer Agent", "Handles price questions, COD confirmation, and delivery timeline.", "active", 3, "Synced"),
                StudioAgentItem("st-2", "Meta Ad Copy Strategist", "Generates bilingual Bangla + English Facebook campaign hooks.", "active", 2, "Synced"),
                StudioAgentItem("st-3", "Support Escalation Triage", "Tags urgent client requests and assigns owner follow-up.", "inactive", 1, "Draft")
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = "AGENT STUDIO",
                title = if (isBn) "কাস্টম এজেন্ট স্টুডিও" else "Agent Studio",
                subtitle = if (isBn) "কাস্টম নলেজ এজেন্ট ও পাবলিশড ভার্সন" else "Inspect workspace agents, prompt versions, and active deployment state."
            )
        }

        if (user?.ghlLocationId.isNullOrBlank()) {
            item {
                WorkspaceNotConnectedCard(
                    featureName = if (isBn) "এজেন্ট স্টুডিও" else "Agent Studio",
                    isBn = isBn,
                    onOpenSettings = onOpenSettings,
                    onOpenAdminProvision = onOpenAdmin
                )
            }
        } else {
            items(studioAgents, key = { it.id }) { agent ->
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(agent.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(agent.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        StatusBadge(
                            text = agent.status.uppercase(),
                            tone = if (agent.status == "active") BadgeTone.Accent else BadgeTone.Gray,
                            showDot = true
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("v${agent.versionsCount} • ${agent.updatedAt}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        OutlinedButton(
                            onClick = {
                                studioAgents = studioAgents.map {
                                    if (it.id == agent.id) {
                                        it.copy(status = if (it.status == "active") "inactive" else "active")
                                    } else it
                                }
                            },
                            modifier = Modifier.testTag("studio_toggle_${agent.id}")
                        ) {
                            Text(if (agent.status == "active") "Deactivate" else "Activate")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SocialMarketScreen(
    viewModel: MainViewModel,
    locale: AppLocale,
    onOpenIntegrations: () -> Unit
) {
    val isBn = locale == AppLocale.BN
    val scope = rememberCoroutineScope()
    var caption by remember { mutableStateOf("") }
    var selectedChannel by remember { mutableStateOf("Facebook Page") }
    var generating by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val channels = listOf("Facebook Page", "Instagram", "LinkedIn", "TikTok")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = if (isBn) "সোশ্যাল মার্কেট" else "SOCIAL MARKET",
                title = if (isBn) "পোস্ট ও সোশ্যাল চ্যানেল" else "Social Channels & Composer",
                subtitle = if (isBn) {
                    "চ্যানেল সংযুক্ত না থাকলে মিথ্যা স্ট্যাটাস দেখানো হয় না; এখানে ড্রাফট তৈরি ও AI ক্যাপশন লিখতে পারেন।"
                } else {
                    "Channels show honest disconnected status until linked in Integrations. Draft bilingual posts with AI below."
                }
            )
        }

        item {
            SectionCard {
                Text(
                    text = if (isBn) "চ্যানেল স্ট্যাটাস" else "Connected Social Channels",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                channels.forEach { ch ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ch, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        StatusBadge(
                            text = if (isBn) "সংযুক্ত নয়" else "Not Connected",
                            tone = BadgeTone.Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenIntegrations,
                    modifier = Modifier.fillMaxWidth().testTag("social_connect_integrations_button")
                ) {
                    Text(if (isBn) "ইন্টিগ্রেশন থেকে চ্যানেল সংযুক্ত করুন" else "Connect Accounts in Integrations")
                }
            }
        }

        item {
            SectionCard {
                Text(
                    text = if (isBn) "পোস্ট ড্রাফট কম্পোজার" else "Post Draft Composer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    channels.forEach { ch ->
                        FilterChip(
                            selected = selectedChannel == ch,
                            onClick = { selectedChannel = ch },
                            label = { Text(ch) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(if (isBn) "পোস্ট ক্যাপশন" else "Post Caption") },
                    placeholder = { Text(if (isBn) "আপনার অফার বা পোস্ট লিখুন..." else "Write your social post or generate one with AI...") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("social_caption_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (statusBanner != null) {
                    Text(statusBanner!!, style = MaterialTheme.typography.bodySmall, color = EmeraldStrong)
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            generating = true
                            scope.launch {
                                val prompt = if (isBn) {
                                    "$selectedChannel-এর জন্য একটি আকর্ষণীয় বাংলা ও ইংরেজি মিশ্র মার্কেটিং পোস্ট লিখো।"
                                } else {
                                    "Write a high-converting $selectedChannel marketing post with a clear WhatsApp CTA."
                                }
                                caption = viewModel.sendFreeAskAi(emptyList(), prompt)
                                generating = false
                            }
                        },
                        enabled = !generating,
                        modifier = Modifier.weight(1f).testTag("social_ai_draft_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (generating) "..." else if (isBn) "AI ক্যাপশন" else "AI Caption")
                    }
                    Button(
                        onClick = {
                            statusBanner = if (isBn) {
                                "$selectedChannel ড্রাফট সেভ হয়েছে। পাবলিশ করতে আগে ইন্টিগ্রেশন সংযুক্ত করুন।"
                            } else {
                                "Draft prepared for $selectedChannel. Connect channel in Integrations to publish live."
                            }
                        },
                        enabled = caption.isNotBlank(),
                        modifier = Modifier.weight(1f).testTag("social_save_draft_button")
                    ) {
                        Text(if (isBn) "ড্রাফট সেভ" else "Save Draft")
                    }
                }
            }
        }
    }
}

@Composable
fun IntegrationsScreen(
    locale: AppLocale
) {
    val isBn = locale == AppLocale.BN
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val categories = remember(isBn) {
        listOf("All") + Catalogs.integrations.map { if (isBn) it.categoryBn else it.categoryEn }.distinct()
    }

    val filtered = remember(query, selectedCategory, isBn) {
        Catalogs.integrations.filter { item ->
            val cat = if (isBn) item.categoryBn else item.categoryEn
            val matchesCat = selectedCategory == "All" || cat == selectedCategory
            val q = query.trim().lowercase()
            val matchesQ = q.isBlank() ||
                item.name.lowercase().contains(q) ||
                item.descriptionEn.lowercase().contains(q) ||
                item.descriptionBn.lowercase().contains(q)
            matchesCat && matchesQ
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = if (isBn) "অ্যাপ ও পেমেন্ট" else "22 INTEGRATIONS",
                title = if (isBn) "ইন্টিগ্রেশন ও গেটওয়ে" else "Integrations Directory",
                subtitle = if (isBn) {
                    "WhatsApp, bKash, Nagad, SSLCommerz, Stripe এবং আরও অনেক কিছু।"
                } else {
                    "Connect messaging rails, local Bangladesh payment gateways, Google tools, and eCommerce."
                }
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (isBn) "ইন্টিগ্রেশন খুঁজুন..." else "Search WhatsApp, bKash, Stripe...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("integrations_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
            if (infoMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(12.dp), color = VioletLight) {
                    Text(
                        text = infoMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = VioletPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceMuted),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.emoji, style = MaterialTheme.typography.titleLarge)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (item.popular) {
                                StatusBadge(text = if (isBn) "জনপ্রিয়" else "Popular", tone = BadgeTone.Accent)
                            }
                        }
                        Text(
                            text = if (isBn) item.descriptionBn else item.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = if (isBn) item.categoryBn else item.categoryEn, tone = BadgeTone.Gray)
                    OutlinedButton(
                        onClick = {
                            if (item.externalUrl != null) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.externalUrl)))
                                }
                            } else {
                                infoMessage = if (isBn) {
                                    "${item.name} আপনার GHL ওয়ার্কস্পেস (${item.ghlPath}) সংযুক্ত হলে কনফিগার করা যাবে।"
                                } else {
                                    "${item.name} connects via your GHL sub-account (${item.ghlPath}). Request workspace in Settings."
                                }
                            }
                        },
                        modifier = Modifier.testTag("integration_action_${item.id}")
                    ) {
                        Text(
                            if (item.externalUrl != null) {
                                if (isBn) "ওয়েবসাইট খুলুন" else "Open Portal"
                            } else {
                                if (isBn) "সংযুক্ত করুন" else "Configure"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ComingSoonScreen(
    featureKey: String,
    locale: AppLocale,
    onApplyCredit: () -> Unit,
    onBack: () -> Unit
) {
    val isBn = locale == AppLocale.BN
    val context = LocalContext.current
    var notifyRequested by remember { mutableStateOf(false) }

    val (eyebrow, title, description) = when (featureKey) {
        "meetally" -> Triple(
            "MARKETPLACE PARTNER",
            "MeetAlly Marketplaces",
            if (isBn) "আন্তর্জাতিক ও বাংলাদেশি এজেন্সি অপারেটরদের জন্য ভেরিফায়েড মার্কেটপ্লেস লিংক।" else "Direct links to trusted global freelance & agency partner networks."
        )
        "opportunities" -> Triple(
            "SALES PIPELINE",
            if (isBn) "অপরচুনিটি পাইপলাইন" else "Opportunities Pipeline",
            if (isBn) "লিড থেকে ক্লোজড ডিল পর্যন্ত কাস্টম পাইপলাইন স্টেজ ও ভ্যালু ট্র্যাকিং।" else "Dedicated deal stages, pipeline value tracking, and team follow-up controls."
        )
        "credit_center" -> Triple(
            "WORKING CAPITAL",
            if (isBn) "ক্রেডিট সেন্টার" else "Credit Center",
            if (isBn) "যাচাইকৃত এজেন্সির জন্য অ্যাড ও ডেলিভারি ক্রেডিট লাইন প্রোগ্রাম।" else "Operator working-capital and ad credit evaluation for qualifying agencies."
        )
        else -> Triple(
            "AUTONOMOUS OPS",
            "Agentic HQ",
            if (isBn) "একাধিক AI এজেন্ট, অটোমেশন ও রিপোর্টিং এক কেন্দ্রীয় কন্ট্রোল রুমে।" else "Unified command center for multi-agent workflows, QA checks, and daily deliverables."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(eyebrow = eyebrow, title = title, subtitle = description)
        }

        if (featureKey == "meetally") {
            item {
                SectionCard {
                    Text(
                        text = if (isBn) "পার্টনার মার্কেটপ্লেস" else "Partner Marketplaces",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    listOf(
                        "Upwork Agency Network" to "https://www.upwork.com",
                        "Fiverr Pro & Studio" to "https://www.fiverr.com",
                        "LinkedIn Services Marketplace" to "https://www.linkedin.com/services"
                    ).forEach { (label, url) ->
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("meetally_link_${label.lowercase().replace(" ", "_")}")
                        ) {
                            Text(label, modifier = Modifier.weight(1f))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        } else {
            item {
                SectionCard {
                    StatusBadge(text = if (isBn) "রোলআউট হচ্ছে" else "ROLLING OUT", tone = BadgeTone.Primary, showDot = true)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isBn) "এই মডিউলটি আপনার অ্যাকাউন্টের জন্য প্রস্তুত হচ্ছে।" else "This module is enabled per verified agency workspace.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (featureKey == "credit_center") {
                        Button(
                            onClick = onApplyCredit,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("credit_apply_button")
                        ) {
                            Text(if (isBn) "ক্রেডিট এলিজিবিলিটি আবেদন" else "Apply for Opportunity Credit")
                        }
                    } else {
                        Button(
                            onClick = { notifyRequested = true },
                            enabled = !notifyRequested,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("coming_soon_notify_button")
                        ) {
                            Text(
                                if (notifyRequested) {
                                    if (isBn) "অগ্রাধিকার তালিকায় যুক্ত হয়েছে" else "Added to rollout list"
                                } else {
                                    if (isBn) "চালু হলে জানান" else "Notify me when enabled"
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isBn) "ফিরে যান" else "Go Back")
                    }
                }
            }
        }
    }
}
