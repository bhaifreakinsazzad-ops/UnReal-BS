package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.AppLocale
import com.example.data.model.Catalogs
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    user: UserEntity?,
    locale: AppLocale,
    onOpenAdmin: () -> Unit
) {
    val isBn = locale == AppLocale.BN
    val scope = rememberCoroutineScope()
    val aiUsage by viewModel.aiUsage.collectAsState()
    val upgradeReq by viewModel.latestUpgradeRequest.collectAsState()
    val errorLogs by viewModel.errorLogs.collectAsState()

    var upgradeNote by remember { mutableStateOf("") }
    var upgradeFeedback by remember { mutableStateOf<String?>(null) }

    val last30DaysUsage = remember(aiUsage) {
        val cutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        aiUsage.filter { it.createdAt >= cutoff }
            .groupBy { it.modelId }
            .map { (modelId, list) ->
                val display = Catalogs.aiModelRates.firstOrNull { it.modelId == modelId }?.displayName ?: modelId
                Triple(
                    display,
                    list.size to (list.sumOf { it.inputTokens } to list.sumOf { it.outputTokens }),
                    list.sumOf { it.costBdt }
                )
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
                eyebrow = if (isBn) "অ্যাকাউন্ট সেটিংস" else "SETTINGS",
                title = if (isBn) "ওয়ার্কস্পেস ও ব্যবহার" else "Workspace & AI Usage",
                subtitle = user?.email ?: "",
                trailing = {
                    if (user?.isAdmin == true) {
                        StatusBadge(text = "ADMIN", tone = BadgeTone.Warning)
                    }
                }
            )
        }

        item {
            SectionCard {
                Text(
                    text = if (isBn) "অ্যাকাউন্ট তথ্য" else "Account Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("${if (isBn) "ব্যবসা" else "Business"}: ${user?.businessName ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                Text("Email: ${user?.email ?: "-"}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                if (user?.ghlLocationId.isNullOrBlank()) {
                    StatusBadge(text = if (isBn) "GHL সংযুক্ত নয়" else "No GHL Location Linked", tone = BadgeTone.Gray, showDot = true)
                } else {
                    StatusBadge(text = "GHL: ${user?.ghlLocationId}", tone = BadgeTone.Accent, showDot = true)
                }
                if (user?.isAdmin == true) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        modifier = Modifier.fillMaxWidth().testTag("settings_open_admin_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "অপারেটর অ্যাডমিন হাব খুলুন" else "Open Operator Admin Hub")
                    }
                }
            }
        }

        if (user?.ghlLocationId.isNullOrBlank()) {
            item {
                SectionCard(borderColor = VioletLight) {
                    Text(
                        text = if (isBn) "ডেডিকেটেড ওয়ার্কস্পেস অনুরোধ" else "Dedicated GHL Sub-Account Request",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBn) {
                            "নিজস্ব Contacts, Inbox ও Workflows চালু করতে আপনার নিজস্ব ওয়ার্কস্পেস অনুরোধ করুন।"
                        } else {
                            "Request an isolated GHL location to enable CRM contacts, WhatsApp inbox, workflows, and sites."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (upgradeReq != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusBadge(text = "Latest request: ${upgradeReq!!.status.uppercase()}", tone = BadgeTone.Warning)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = upgradeNote,
                        onValueChange = { upgradeNote = it },
                        label = { Text(if (isBn) "ব্যবসার নোট (ঐচ্ছিক)" else "Workspace Note (optional)") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_upgrade_note")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (upgradeFeedback != null) {
                        Text(upgradeFeedback!!, color = EmeraldStrong, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                val res = viewModel.submitUpgradeRequest(upgradeNote)
                                if (res != null) {
                                    upgradeNote = ""
                                    upgradeFeedback = if (isBn) "অনুরোধ জমা হয়েছে।" else "Workspace request submitted."
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_request_upgrade_button")
                    ) {
                        Text(if (isBn) "সাব-অ্যাকাউন্ট অনুরোধ পাঠান" else "Request Sub-Account")
                    }
                }
            }
        }

        item {
            SectionCard {
                Text(
                    text = if (isBn) "AI খরচ সারাংশ (গত ৩০ দিন)" else "AI Usage Summary (Last 30 Days)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (last30DaysUsage.isEmpty()) {
                    Text(
                        text = if (isBn) "এখনো কোনো পেইড AI ব্যবহার হয়নি।" else "No metered AI usage recorded in the last 30 days.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    last30DaysUsage.forEach { (modelName, stats, cost) ->
                        val (calls, tokens) = stats
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(modelName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "$calls calls • ${tokens.first} in / ${tokens.second} out tok",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            Text(Formatting.bdt(cost, decimals = 2), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = VioletPrimary)
                        }
                        HorizontalDivider(color = BorderGray)
                    }
                }
            }
        }

        if (user?.isAdmin == true) {
            item {
                SectionCard {
                    Text(
                        text = if (isBn) "সাম্প্রতিক সিস্টেম লগ" else "Recent Error Logs (Operator)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (errorLogs.isEmpty()) {
                        Text(if (isBn) "কোনো এরর লগ নেই।" else "No errors logged.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    } else {
                        errorLogs.take(10).forEach { log ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text("${log.source} • ${Formatting.formatShortTime(log.createdAt, locale)}", style = MaterialTheme.typography.labelSmall, color = DangerRed, fontWeight = FontWeight.Bold)
                                Text(log.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { viewModel.signOut() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_signout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isBn) "সাইন আউট" else "Sign Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminHubScreen(
    viewModel: MainViewModel,
    user: UserEntity?,
    locale: AppLocale
) {
    val isBn = locale == AppLocale.BN
    val scope = rememberCoroutineScope()

    if (user?.isAdmin != true) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            SectionCard {
                Text("Operator Admin Access Required", style = MaterialTheme.typography.titleLarge, color = DangerRed)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Only operator admin accounts can approve deposits, fulfill virtual cards, manage ads, or assign GHL locations.", color = TextMuted)
            }
        }
        return
    }

    val deposits by viewModel.allDepositRequests.collectAsState()
    val cardOrders by viewModel.allCardOrders.collectAsState()
    val campaigns by viewModel.allCampaigns.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val applications by viewModel.applications.collectAsState()

    var tab by remember { mutableStateOf(0) } // 0=Deposits, 1=Cards, 2=Ads, 3=Users, 4=Rates/Apps
    var banner by remember { mutableStateOf<String?>(null) }

    var fulfillingOrder by remember { mutableStateOf<VirtualCardOrderEntity?>(null) }
    var managingCampaign by remember { mutableStateOf<AdCampaignEntity?>(null) }
    var editingUserLocation by remember { mutableStateOf<UserEntity?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DarkHeroHeader(
                eyebrow = "OPERATOR ADMIN",
                title = if (isBn) "অপারেটর কন্ট্রোল হাব" else "Operator Control Hub",
                subtitle = if (isBn) {
                    "ডিপোজিট অনুমোদন, ভার্চুয়াল কার্ড ডেলিভারি, বিজ্ঞাপন পরিচালনা ও GHL সংযোগ।"
                } else {
                    "Approve customer deposits, fulfill virtual cards, update campaign metrics, and provision GHL workspaces."
                }
            )
        }

        item {
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 0.dp) {
                listOf("Deposits", "Cards", "Ads", "Users", "Rates & Apps").forEachIndexed { idx, label ->
                    Tab(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        text = { Text(label) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }
        }

        if (banner != null) {
            item {
                Surface(shape = RoundedCornerShape(12.dp), color = EmeraldLight) {
                    Text(banner!!, color = EmeraldStrong, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }
        }

        when (tab) {
            0 -> {
                if (deposits.isEmpty()) {
                    item { SectionCard { Text("No deposit requests yet.", color = TextMuted) } }
                } else {
                    items(deposits, key = { it.id }) { req ->
                        SectionCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(req.userEmail, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${req.method.uppercase()} • Paid ${Formatting.bdt(req.requestedAmountBdt)}" +
                                            if (req.bundleCreditBdt != null) " → Credits ${Formatting.bdt(req.bundleCreditBdt)}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VioletPrimary
                                    )
                                    if (!req.note.isNullOrBlank()) {
                                        Text(req.note, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    }
                                }
                                StatusBadge(
                                    text = req.status.uppercase(),
                                    tone = when (req.status) {
                                        "approved" -> BadgeTone.Accent
                                        "rejected" -> BadgeTone.Danger
                                        else -> BadgeTone.Warning
                                    }
                                )
                            }
                            if (req.status == "pending") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                viewModel.approveDeposit(req.id)
                                                    .onSuccess { banner = "Approved ${req.userEmail} deposit." }
                                                    .onFailure { banner = it.message }
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("admin_approve_deposit_${req.id}")
                                    ) { Text("Approve & Credit") }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                viewModel.rejectDeposit(req.id)
                                                    .onSuccess { banner = "Rejected deposit request." }
                                            }
                                        },
                                        modifier = Modifier.weight(1f).testTag("admin_reject_deposit_${req.id}")
                                    ) { Text("Reject") }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (cardOrders.isEmpty()) {
                    item { SectionCard { Text("No virtual card orders yet.", color = TextMuted) } }
                } else {
                    items(cardOrders, key = { it.id }) { order ->
                        SectionCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(order.userEmail, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(order.requestedNote ?: "No note provided", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                StatusBadge(
                                    text = order.status.uppercase(),
                                    tone = if (order.status == "fulfilled") BadgeTone.Accent else BadgeTone.Warning
                                )
                            }
                            if (order.status == "pending") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { fulfillingOrder = order },
                                    modifier = Modifier.fillMaxWidth().testTag("admin_assign_card_${order.id}")
                                ) {
                                    Text("Assign Card & Debit Wallet")
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (campaigns.isEmpty()) {
                    item { SectionCard { Text("No ad campaigns submitted yet.", color = TextMuted) } }
                } else {
                    items(campaigns, key = { it.id }) { c ->
                        SectionCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${c.userEmail} • Budget ${Formatting.bdt(c.totalBudgetBdt)} (Fee ${Formatting.bdt(c.setupFeeBdt)})", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                StatusBadge(text = c.status.uppercase(), tone = BadgeTone.Primary)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { managingCampaign = c },
                                modifier = Modifier.fillMaxWidth().testTag("admin_manage_campaign_${c.id}")
                            ) {
                                Text("Update Status & Reported Metrics")
                            }
                        }
                    }
                }
            }

            3 -> {
                items(users, key = { it.id }) { u ->
                    SectionCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(u.businessName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(u.email, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                Text("GHL: ${u.ghlLocationId ?: "Not connected"}", style = MaterialTheme.typography.labelSmall, color = VioletPrimary)
                            }
                            OutlinedButton(
                                onClick = { editingUserLocation = u },
                                modifier = Modifier.testTag("admin_set_ghl_${u.id}")
                            ) {
                                Text("Set GHL ID")
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    SectionCard {
                        Text("AI Rate Card (1.45x Markup)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Catalogs.aiModelRates.forEach { m ->
                            Text(
                                "${m.displayName} (${m.providerLabel}): ৳${m.inputRateBdtPer1k}/1k in • ৳${m.outputRateBdtPer1k}/1k out × ${m.markupMultiplier}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
                item {
                    SectionCard {
                        Text("Eligibility Applications (${applications.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (applications.isEmpty()) {
                            Text("No applications submitted yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            applications.forEach { app ->
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Text("${app.businessName} (${app.businessType})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text("${app.ownerName} • ${app.phone} • ${app.serviceArea}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    Text(app.mainProblem, style = MaterialTheme.typography.bodySmall)
                                }
                                HorizontalDivider(color = BorderGray)
                            }
                        }
                    }
                }
            }
        }
    }

    if (fulfillingOrder != null) {
        val order = fulfillingOrder!!
        var label by remember { mutableStateOf("Ad Spend Card") }
        var brand by remember { mutableStateOf("Visa") }
        var number by remember { mutableStateOf("4532 8810 4920 1104") }
        var expMonth by remember { mutableStateOf("12") }
        var expYear by remember { mutableStateOf("2028") }
        var cvv by remember { mutableStateOf("842") }
        var charge by remember { mutableStateOf("1000") }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { fulfillingOrder = null },
            title = { Text("Assign Virtual Card") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Order: ${order.userEmail}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Card Label") })
                    OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand (Visa/Mastercard)") })
                    OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Card Number") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = expMonth, onValueChange = { expMonth = it }, label = { Text("MM") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = expYear, onValueChange = { expYear = it }, label = { Text("YYYY") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                        OutlinedTextField(value = cvv, onValueChange = { cvv = it }, label = { Text("CVV") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    }
                    OutlinedTextField(value = charge, onValueChange = { charge = it }, label = { Text("Debit Amount (BDT)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    if (dialogError != null) Text(dialogError!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val res = viewModel.assignVirtualCard(
                            orderId = order.id,
                            label = label,
                            brand = brand,
                            cardNumber = number,
                            expiryMonth = expMonth.toIntOrNull() ?: 12,
                            expiryYear = expYear.toIntOrNull() ?: 2028,
                            cvv = cvv,
                            chargeBdt = charge.toDoubleOrNull() ?: 0.0
                        )
                        res.onSuccess {
                            banner = "Virtual card assigned to ${order.userEmail}."
                            fulfillingOrder = null
                        }.onFailure { dialogError = it.message }
                    }
                }) { Text("Assign Card") }
            },
            dismissButton = {
                TextButton(onClick = { fulfillingOrder = null }) { Text("Cancel") }
            }
        )
    }

    if (managingCampaign != null) {
        val c = managingCampaign!!
        var status by remember { mutableStateOf(c.status) }
        var note by remember { mutableStateOf(c.operatorNote.orEmpty()) }
        var rejectReason by remember { mutableStateOf(c.rejectionReason.orEmpty()) }
        var reach by remember { mutableStateOf(c.reportedReach?.toString().orEmpty()) }
        var clicks by remember { mutableStateOf(c.reportedClicks?.toString().orEmpty()) }
        var spend by remember { mutableStateOf(c.reportedSpendBdt?.toString().orEmpty()) }

        AlertDialog(
            onDismissRequest = { managingCampaign = null },
            title = { Text("Manage ${c.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Status:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("in_review", "live", "completed", "rejected").forEach { s ->
                            FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Operator Note") })
                    if (status == "rejected") {
                        OutlinedTextField(value = rejectReason, onValueChange = { rejectReason = it }, label = { Text("Rejection Reason (auto-refunds fee)") })
                    }
                    OutlinedTextField(value = reach, onValueChange = { reach = it }, label = { Text("Reported Reach") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = clicks, onValueChange = { clicks = it }, label = { Text("Reported Clicks") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = spend, onValueChange = { spend = it }, label = { Text("Reported Spend (BDT)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        viewModel.updateCampaignAdmin(
                            campaignId = c.id,
                            newStatus = status,
                            operatorNote = note,
                            rejectionReason = rejectReason,
                            reportedReach = reach.toIntOrNull(),
                            reportedClicks = clicks.toIntOrNull(),
                            reportedSpendBdt = spend.toDoubleOrNull()
                        )
                        banner = "Campaign updated ($status)."
                        managingCampaign = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { managingCampaign = null }) { Text("Cancel") }
            }
        )
    }

    if (editingUserLocation != null) {
        val u = editingUserLocation!!
        var locId by remember { mutableStateOf(u.ghlLocationId ?: "loc-${u.businessName.lowercase().filter { it.isLetterOrDigit() }.take(8)}") }
        AlertDialog(
            onDismissRequest = { editingUserLocation = null },
            title = { Text("Connect GHL Workspace") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Assign a GHL Location ID to ${u.email} (clear to disconnect).", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = locId, onValueChange = { locId = it }, label = { Text("GHL Location ID") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        viewModel.assignUserGhlLocation(u.id, locId)
                        banner = "Updated GHL Location ID for ${u.email}."
                        editingUserLocation = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingUserLocation = null }) { Text("Cancel") }
            }
        )
    }
}
