package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch

@Composable
fun WalletScreen(viewModel: MainViewModel) {
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    val balance by viewModel.walletBalance.collectAsState()
    val ledger by viewModel.ledger.collectAsState()
    val latestDeposit by viewModel.latestDepositRequest.collectAsState()

    var activeTab by remember { mutableStateOf("deposit") } // "deposit" or "history"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Dark Header with Live Wallet Balance
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ObsidianBase, ObsidianSidebar)))
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SurfaceWhite)
                    Text(
                        text = if (isBn) "ওয়ালেট" else "Wallet",
                        style = MaterialTheme.typography.titleLarge,
                        color = SurfaceWhite
                    )
                }
                Text(
                    text = Formatting.bdt(balance, decimals = 2),
                    style = MaterialTheme.typography.displayLarge,
                    color = SurfaceWhite
                )
                Text(
                    text = if (balance <= BrandConfig.LOW_BALANCE_THRESHOLD_BDT) {
                        if (isBn) "ব্যালেন্স কম (৳৫০ বা কম)" else "Low balance (≤ ৳50)"
                    } else {
                        if (isBn) "সক্রিয় ব্যালেন্স" else "Available balance"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (balance <= BrandConfig.LOW_BALANCE_THRESHOLD_BDT) GoldAccent else EmeraldAccent
                )
            }
        }

        // Quick Action Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                Triple("deposit", Icons.Default.ArrowDownward, if (isBn) "ডিপোজিট" else "Deposit"),
                Triple("history", Icons.Default.History, if (isBn) "ইতিহাস" else "History")
            ).forEach { (key, icon, label) ->
                val selected = activeTab == key
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = key }
                        .testTag("wallet_tab_$key"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) VioletPrimary else SurfaceWhite,
                    border = BorderStroke(1.dp, if (selected) VioletPrimary else BorderGray)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(icon, contentDescription = label, tint = if (selected) SurfaceWhite else TextPrimary, modifier = Modifier.size(20.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) SurfaceWhite else TextPrimary)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (activeTab == "deposit") {
                BundlePickerCard(viewModel = viewModel, isBn = isBn)
                DepositRequestSection(viewModel = viewModel, isBn = isBn, latestDeposit = latestDeposit, locale = locale)
            } else {
                WalletHistorySection(ledger = ledger, isBn = isBn, locale = locale)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun BundlePickerCard(viewModel: MainViewModel, isBn: Boolean) {
    val scope = rememberCoroutineScope()
    var selectedBundle by remember { mutableStateOf<AiBundle?>(null) }
    var method by remember { mutableStateOf("bkash") }
    var submitting by remember { mutableStateOf(false) }
    var orderedBanner by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    SectionCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(20.dp))
            Text(if (isBn) "AI প্যাকেজ" else "AI Packages", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isBn) {
                "একবার টাকা দিন, ব্যবহার অনুযায়ী খরচ হবে। বাকি টাকা আপনার ওয়ালেটে থেকে যাবে।"
            } else {
                "Pay once, then spend as you use. Charged only for what you actually use — the rest stays in your wallet."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (orderedBanner != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldTintBg,
                border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.4f))
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = EmeraldStrong)
                    Column {
                        Text(if (isBn) "অর্ডার জমা হয়েছে" else "Order submitted", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            if (isBn) {
                                "${Formatting.bdt(orderedBanner!!.first)} পাঠান — অ্যাডমিন নিশ্চিত করলে ${Formatting.bdt(orderedBanner!!.second)} ওয়ালেটে যোগ হবে।"
                            } else {
                                "Send ${Formatting.bdt(orderedBanner!!.first)} — once confirmed, ${Formatting.bdt(orderedBanner!!.second)} is credited to your wallet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Catalogs.aiBundles.forEachIndexed { idx, b ->
                    val isSel = selectedBundle?.code == b.code
                    val isBest = idx == Catalogs.aiBundles.lastIndex
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBundle = b }
                            .testTag("bundle_card_${b.code}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSel) VioletSoftBg else SurfaceWhite,
                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) VioletPrimary else BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isBn) b.nameBn else b.nameEn, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                if (isBest) {
                                    StatusBadge(text = if (isBn) "সেরা মূল্য" else "Best value", tone = BadgeTone.Accent)
                                }
                            }
                            Text(if (isBn) b.taglineBn else b.taglineEn, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(Formatting.bdt(b.priceBdt), style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                                Text(
                                    if (isBn) "ওয়ালেটে ${Formatting.bdt(b.creditBdt)}" else "${Formatting.bdt(b.creditBdt)} in wallet",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldStrong
                                )
                                if (b.bonusBdt > 0) {
                                    Text("+${Formatting.bdt(b.bonusBdt)} bonus", style = MaterialTheme.typography.labelSmall, color = VioletPrimary)
                                }
                            }
                            Text(
                                if (isBn) "প্রায় ${b.approxQuestions}টি প্রশ্ন করা যাবে" else "About ${b.approxQuestions} questions",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            if (selectedBundle != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceMuted,
                    border = BorderStroke(1.dp, BorderGray)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isBn) "কীভাবে টাকা পাঠাবেন" else "How will you pay", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Catalogs.paymentMethods.take(3).forEach { (id, labels) ->
                                FilterChip(
                                    selected = method == id,
                                    onClick = { method = id },
                                    label = { Text(if (isBn) labels.second else labels.first) }
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Catalogs.paymentMethods.drop(3).forEach { (id, labels) ->
                                FilterChip(
                                    selected = method == id,
                                    onClick = { method = id },
                                    label = { Text(if (isBn) labels.second else labels.first) }
                                )
                            }
                        }
                        if (error != null) {
                            Text(error!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                val target = selectedBundle ?: return@Button
                                submitting = true
                                error = null
                                scope.launch {
                                    val res = viewModel.orderBundle(target, method)
                                    submitting = false
                                    res.onSuccess {
                                        orderedBanner = target.priceBdt to target.creditBdt
                                    }.onFailure {
                                        error = it.message
                                    }
                                }
                            },
                            enabled = !submitting,
                            modifier = Modifier.fillMaxWidth().testTag("bundle_order_button")
                        ) {
                            Text(if (isBn) "এই প্যাকেজ নিন" else "Get this package")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DepositRequestSection(
    viewModel: MainViewModel,
    isBn: Boolean,
    latestDeposit: com.example.data.local.DepositRequestEntity?,
    locale: AppLocale
) {
    val scope = rememberCoroutineScope()
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("bkash") }
    var note by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(20.dp))
            Text(if (isBn) "ওয়ালেটে ডিপোজিট করুন" else "Deposit to Wallet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isBn) {
                "বিকাশ, নগদ, রকেট, উপায় বা ব্যাংক ট্রান্সফারে পেমেন্ট পাঠিয়ে পরিমাণ জমা দিন — টিম নিশ্চিত করে ব্যালেন্স যোগ করবে।"
            } else {
                "Send payment via bKash, Nagad, Rocket, Upay, bank transfer, or cash, then submit the amount below — our team will confirm and credit your wallet."
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (latestDeposit?.status == "pending") {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AmberLight,
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberWarning)
                    Text(
                        text = if (isBn) {
                            "${Formatting.formatDateTime(latestDeposit.createdAt, locale)} থেকে ${Formatting.bdt(latestDeposit.requestedAmountBdt)} ডিপোজিট অপেক্ষমাণ — অ্যাডমিন ট্যাব থেকে অনুমোদন করতে পারেন।"
                        } else {
                            "Deposit of ${Formatting.bdt(latestDeposit.requestedAmountBdt)} pending since ${Formatting.formatDateTime(latestDeposit.createdAt, locale)} — approve in Admin Hub."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(if (isBn) "পরিমাণ (৳)" else "Amount (৳)") },
                    placeholder = { Text("1000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )
                Text(if (isBn) "পেমেন্ট পদ্ধতি" else "Payment method", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Catalogs.paymentMethods.take(4).forEach { (id, labels) ->
                        FilterChip(selected = method == id, onClick = { method = id }, label = { Text(if (isBn) labels.second else labels.first) })
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isBn) "নোট / TrxID (ঐচ্ছিক)" else "Note / TrxID (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_note_input")
                )
                if (error != null) {
                    Text(error!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = {
                        val amt = amount.toDoubleOrNull() ?: 0.0
                        if (amt <= 0.0) {
                            error = if (isBn) "সঠিক পরিমাণ লিখুন।" else "Enter a valid amount."
                            return@Button
                        }
                        submitting = true
                        error = null
                        scope.launch {
                            val res = viewModel.requestDeposit(amt, method, note)
                            submitting = false
                            res.onSuccess {
                                amount = ""
                                note = ""
                            }.onFailure { error = it.message }
                        }
                    },
                    enabled = !submitting,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_submit_button")
                ) {
                    Text(if (isBn) "ডিপোজিট অনুরোধ করুন" else "Request Deposit")
                }
            }
        }
    }
}

@Composable
private fun WalletHistorySection(
    ledger: List<com.example.data.local.WalletLedgerEntity>,
    isBn: Boolean,
    locale: AppLocale
) {
    if (ledger.isEmpty()) {
        SectionCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(36.dp))
                Text(if (isBn) "কোনো লেনদেন নেই" else "No transactions yet", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
        }
    } else {
        SectionCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ledger.forEachIndexed { idx, entry ->
                    val isCredit = entry.direction == "credit"
                    val kindLabel = when (entry.kind) {
                        "deposit" -> if (isBn) "ডিপোজিট" else "Deposit"
                        "card_purchase" -> if (isBn) "ভার্চুয়াল কার্ড" else "Virtual Card"
                        "card_refund", "ad_refund" -> if (isBn) "রিফান্ড" else "Refund"
                        "ai_usage" -> if (isBn) "AI ব্যবহার" else "AI Usage"
                        "ad_setup_fee" -> if (isBn) "বিজ্ঞাপন সেটআপ ফি" else "Ad Setup Fee"
                        else -> entry.kind
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCredit) EmeraldTintBg else DangerLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                contentDescription = kindLabel,
                                tint = if (isCredit) EmeraldStrong else DangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(kindLabel, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "${Formatting.formatDateTime(entry.createdAt, locale)}${entry.note?.let { " · $it" } ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (isCredit) "+" else "-"}${Formatting.bdt(entry.amountBdt, 2)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCredit) EmeraldStrong else TextPrimary
                            )
                            Text(
                                text = "${Formatting.bdt(entry.balanceAfterBdt, 2)} ${if (isBn) "ব্যালেন্স" else "bal"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                    if (idx < ledger.lastIndex) HorizontalDivider(color = BorderGray)
                }
            }
        }
    }
}
