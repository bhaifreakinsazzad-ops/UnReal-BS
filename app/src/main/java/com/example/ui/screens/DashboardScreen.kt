package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToWallet: () -> Unit,
    onNavigateToInbox: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToAds: () -> Unit
) {
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    val user by viewModel.activeUser.collectAsState()
    val walletBalance by viewModel.walletBalance.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val conversations by viewModel.conversations.collectAsState()

    val isWorkspaceConnected = !user?.ghlLocationId.isNullOrBlank()
    val totalContacts: Int? = if (isWorkspaceConnected) contacts.size else null
    val totalConversations: Int? = if (isWorkspaceConnected) conversations.size else null
    val pipelineRevenue: Double? = if (isWorkspaceConnected) contacts.size * 12500.0 else null

    val nextBestActions = buildList {
        if (totalConversations != null && totalConversations > 0) {
            add(if (isBn) "ইনবক্সের নতুন মেসেজগুলোর উত্তর দিন" else "Reply to new messages in your inbox")
        }
        if (walletBalance <= BrandConfig.LOW_BALANCE_THRESHOLD_BDT) {
            add(if (isBn) "ওয়ালেট ব্যালেন্স কম — টপ আপ করুন" else "Wallet balance is low — top up")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DarkHeroHeader(
            eyebrow = if (isBn) "এজেন্সি অপারেটিং সিস্টেম" else BrandConfig.OFFER_NAME,
            title = if (isBn) "এজেন্সি কন্ট্রোল রুম" else "Agency Control Room",
            subtitle = if (isBn) {
                "লিড, ডেলিভারি, অটোমেশন, AI, ওয়ালেট, রিপোর্ট — একটি সংযুক্ত এজেন্সি অপারেটিং সিস্টেম।"
            } else {
                "Leads, delivery, automation, AI, wallet, and reporting — one connected agency operating system."
            }
        )

        // Next Best Action Hero Callout
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onNavigateToInbox)
                .testTag("dashboard_open_inbox_callout"),
            shape = RoundedCornerShape(16.dp),
            color = EmeraldTintBg,
            border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isBn) "পরবর্তী সেরা পদক্ষেপ" else "Next Best Action",
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldStrong
                    )
                    Text(
                        text = if (isBn) "আজকের সর্বোচ্চ প্রভাবশালী কাজ দিয়ে শুরু করুন।" else "Start with the highest-impact moves today.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isBn) "ইনবক্স খুলুন" else "Open Inbox",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldDeep
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = GoldDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 2x2 KPI Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiStatCard(
                label = if (isBn) "নতুন লিড" else "New Leads",
                value = totalContacts?.toString() ?: "—",
                helper = if (totalContacts == null) {
                    if (isBn) "ওয়ার্কস্পেস সংযুক্ত নয়" else "Workspace not connected"
                } else {
                    if (isBn) "GHL কন্টাক্ট মোট" else "GHL contact total"
                },
                icon = Icons.Default.People,
                iconBg = EmeraldTintBg,
                iconTint = EmeraldStrong,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                label = if (isBn) "কনভার্সেশন" else "Conversations",
                value = totalConversations?.toString() ?: "—",
                helper = if (totalConversations == null) {
                    if (isBn) "ওয়ার্কস্পেস সংযুক্ত নয়" else "Workspace not connected"
                } else {
                    if (isBn) "ইনবক্সে মোট থ্রেড" else "Total inbox threads"
                },
                icon = Icons.Default.Inbox,
                iconBg = VioletLight,
                iconTint = VioletHover,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiStatCard(
                label = if (isBn) "ওপেন পাইপলাইন" else "Open Pipeline",
                value = pipelineRevenue?.let { Formatting.bdt(it) } ?: "—",
                helper = if (pipelineRevenue == null) {
                    if (isBn) "ওয়ার্কস্পেস সংযুক্ত নয়" else "Workspace not connected"
                } else {
                    if (isBn) "সব খোলা সুযোগের মূল্য" else "Open opportunities value"
                },
                icon = Icons.AutoMirrored.Filled.ShowChart,
                iconBg = BlueLight,
                iconTint = BlueInfo,
                modifier = Modifier.weight(1f)
            )
            KpiStatCard(
                label = if (isBn) "ওয়ালেট ব্যালেন্স" else "Wallet Balance",
                value = Formatting.bdt(walletBalance),
                helper = if (isBn) "তাৎক্ষণিক ব্যালেন্স" else "Live balance",
                icon = Icons.Default.AccountBalanceWallet,
                iconBg = GoldTintBg,
                iconTint = GoldDeep,
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onNavigateToWallet)
                    .testTag("dashboard_wallet_kpi")
            )
        }

        // Next Best Action List
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "পরবর্তী সেরা পদক্ষেপ" else "Next Best Action",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                StatusBadge(text = if (isBn) "আজ" else "Today", tone = BadgeTone.Primary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (nextBestActions.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceMuted)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldStrong, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (isBn) "এই মুহূর্তে জরুরি কিছু নেই।" else "Nothing needs your attention right now.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    nextBestActions.forEachIndexed { idx, action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceMuted)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VioletPrimary,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Text(
                                text = action,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Direct Actions
        SectionCard {
            Text(
                text = if (isBn) "ডিরেক্ট অ্যাকশন" else "Direct Actions",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            val actions = listOf(
                Triple(if (isBn) "ওয়ালেট দেখুন" else "Open Wallet", Icons.Default.CreditCard, onNavigateToWallet),
                Triple(if (isBn) "ইনবক্স খুলুন" else "Open Inbox", Icons.Default.Message, onNavigateToInbox),
                Triple(if (isBn) "ফেসবুক বিজ্ঞাপন" else "Facebook Ads", Icons.Default.Campaign, onNavigateToAds),
                Triple(if (isBn) "সার্ভিস দেখুন" else "View Services", Icons.Default.VerifiedUser, onNavigateToServices)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEachIndexed { index, (label, icon, action) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = action)
                            .testTag("dashboard_direct_action_$index"),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceMuted
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VioletLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = label, tint = VioletPrimary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = TextSubtle,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Agency OS Status
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBn) "এজেন্সি ওএস স্ট্যাটাস" else "Agency OS Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                StatusBadge(text = if (isBn) "প্রস্তুত" else "Ready", tone = BadgeTone.Accent, showDot = true)
            }
            Spacer(modifier = Modifier.height(12.dp))
            val statusItems = if (isBn) {
                listOf(
                    "পাবলিক ল্যান্ডিং এজেন্সি টেকওভার চাহিদা সংগ্রহ করে।",
                    "GHL রেকর্ডের মূল সিস্টেম হিসেবে থাকে।",
                    "ওয়ালেট লাইভ ব্যালেন্স দেখায়।",
                    "Managed SaaS IT সার্ভিস ক্যাটালগ অনবোর্ডিংয়ের জন্য প্রস্তুত।"
                )
            } else {
                listOf(
                    "Public intake captures agency takeover demand.",
                    "GHL remains the system of record.",
                    "Wallet shows live balance data.",
                    "Managed SaaS IT service catalog is ready for onboarding."
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                statusItems.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceMuted)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldStrong, modifier = Modifier.size(16.dp))
                        Text(item, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }
    }
}
