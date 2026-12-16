package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AdServiceFee
import com.example.data.model.AppLocale
import com.example.data.model.Catalogs
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch

@Composable
fun AdsScreen(viewModel: MainViewModel) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    val campaigns by viewModel.campaigns.collectAsState()

    var creating by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf("") }
    var objective by remember { mutableStateOf("messages") }
    var platforms by remember { mutableStateOf(setOf("facebook")) }
    var dailyBudget by remember { mutableStateOf("200") }
    var durationDays by remember { mutableStateOf("7") }
    var audienceLocation by remember { mutableStateOf("Dhaka, Bangladesh") }
    var ageMin by remember { mutableStateOf("18") }
    var ageMax by remember { mutableStateOf("55") }
    var gender by remember { mutableStateOf("all") }
    var headline by remember { mutableStateOf("") }
    var primaryText by remember { mutableStateOf("") }
    var whatsappNumber by remember { mutableStateOf("") }
    var destinationUrl by remember { mutableStateOf("") }
    var writingAi by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }

    val dailyVal = dailyBudget.toDoubleOrNull() ?: 0.0
    val daysVal = durationDays.toIntOrNull() ?: 0
    val totalBudget = dailyVal * daysVal
    val setupFee = AdServiceFee.serviceFeeBdt(totalBudget)
    val meetsMin = AdServiceFee.meetsManagedMinimum(totalBudget)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DarkHeroHeader(
            eyebrow = if (isBn) "ফেসবুক বিজ্ঞাপন" else "Facebook Ads",
            title = if (isBn) "বিজ্ঞাপন দিন" else "Advertise your business",
            subtitle = if (isBn) {
                "Facebook ও Instagram-এ বিজ্ঞাপন চালান। কাকে দেখাতে চান আর কত খরচ করবেন বলুন — বাকিটা আমাদের টিম সেট আপ করবে।"
            } else {
                "Run ads on Facebook and Instagram. Tell us who you want to reach and your budget — our team handles setup."
            }
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BlueLight,
            border = BorderStroke(1.dp, BlueInfo.copy(alpha = 0.25f))
        ) {
            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = BlueInfo, modifier = Modifier.size(18.dp))
                Text(
                    text = if (isBn) {
                        "আমাদের টিম Meta Ads Manager-এ বিজ্ঞাপন সেট আপ করে দেবে। জমা দেওয়ার পর আমরা যোগাযোগ করব।"
                    } else {
                        "Our team sets your ad up in Meta Ads Manager for you. After submitting, we contact you to confirm budget and go live."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = BlueInfo
                )
            }
        }

        if (error != null) {
            Surface(shape = RoundedCornerShape(12.dp), color = DangerLight, border = BorderStroke(1.dp, DangerRed)) {
                Text(error!!, color = DangerRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
            }
        }

        if (!creating) {
            Button(
                onClick = { creating = true },
                modifier = Modifier.testTag("ads_new_campaign_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isBn) "নতুন বিজ্ঞাপন" else "New ad")
            }
        } else {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = VioletPrimary)
                    Text(if (isBn) "নতুন বিজ্ঞাপন" else "New ad", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(if (isBn) "আপনার ব্যবসা বা পণ্যের নাম" else "Your business or product") },
                        placeholder = { Text(if (isBn) "করিম ট্রেডার্স — শীতের কম্বল" else "Karim Traders — winter blankets") },
                        modifier = Modifier.fillMaxWidth().testTag("ads_name_input")
                    )

                    Text(if (isBn) "আপনি কী চান?" else "What do you want?", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Catalogs.adObjectives.forEach { (id, labels) ->
                        val selected = objective == id
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { objective = id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) VioletSoftBg else SurfaceWhite,
                            border = BorderStroke(1.dp, if (selected) VioletPrimary else BorderGray)
                        ) {
                            Text(
                                text = if (isBn) labels.second else labels.first,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Text(if (isBn) "কোথায় দেখাবেন" else "Where to show it", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("facebook" to "Facebook", "instagram" to "Instagram").forEach { (id, label) ->
                            FilterChip(
                                selected = platforms.contains(id),
                                onClick = {
                                    platforms = if (platforms.contains(id) && platforms.size > 1) platforms - id else platforms + id
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyBudget,
                            onValueChange = { dailyBudget = it },
                            label = { Text(if (isBn) "দৈনিক বাজেট (৳)" else "Daily budget (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("ads_daily_budget_input")
                        )
                        OutlinedTextField(
                            value = durationDays,
                            onValueChange = { durationDays = it },
                            label = { Text(if (isBn) "কত দিন" else "Days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("ads_duration_input")
                        )
                    }

                    if (totalBudget > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceMuted,
                            border = BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!meetsMin) {
                                    Text(
                                        text = if (isBn) {
                                            "মোট বিজ্ঞাপন বাজেট কমপক্ষে ${Formatting.bdt(AdServiceFee.MIN_MANAGED_SPEND_BDT)} হতে হবে।"
                                        } else {
                                            "Total ad budget must be at least ${Formatting.bdt(AdServiceFee.MIN_MANAGED_SPEND_BDT)}."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmberWarning
                                    )
                                } else {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(if (isBn) "Facebook-কে বিজ্ঞাপন খরচ" else "Ad spend paid to Facebook", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text(Formatting.bdt(totalBudget), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            "${if (isBn) "আমাদের সেটআপ ফি" else "Our setup fee"} (${AdServiceFee.serviceFeePercent(totalBudget)}%)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                        Text(Formatting.bdt(setupFee), style = MaterialTheme.typography.labelLarge, color = VioletPrimary)
                                    }
                                    HorizontalDivider(color = BorderGray)
                                    Text(
                                        text = if (isBn) {
                                            "সেটআপ ফি ${Formatting.bdt(setupFee)} ওয়ালেট থেকে কাটা হবে। বিজ্ঞাপন খরচ আলাদাভাবে Facebook-কে দিতে হবে। না চালাতে পারলে ফি সম্পূর্ণ ফেরত।"
                                        } else {
                                            "The ${Formatting.bdt(setupFee)} setup fee comes from your wallet. The ${Formatting.bdt(totalBudget)} ad spend goes to Facebook separately. Refunded in full if we cannot run your ad."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = audienceLocation,
                        onValueChange = { audienceLocation = it },
                        label = { Text(if (isBn) "কোন এলাকার মানুষকে" else "Target location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = ageMin, onValueChange = { ageMin = it }, label = { Text(if (isBn) "সর্বনিম্ন বয়স" else "Min age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = ageMax, onValueChange = { ageMax = it }, label = { Text(if (isBn) "সর্বোচ্চ বয়স" else "Max age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to (if (isBn) "সবাই" else "Everyone"), "male" to (if (isBn) "পুরুষ" else "Men"), "female" to (if (isBn) "নারী" else "Women")).forEach { (g, l) ->
                            FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(l) })
                        }
                    }

                    // Ad Copy + Write with AI
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = VioletSoftBg,
                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (isBn) "বিজ্ঞাপনের লেখা" else "Ad text", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                OutlinedButton(
                                    onClick = {
                                        if (name.isBlank()) {
                                            error = if (isBn) "আগে ব্যবসা বা পণ্যের নাম লিখুন।" else "Enter your business or product name first."
                                            return@OutlinedButton
                                        }
                                        writingAi = true
                                        error = null
                                        scope.launch {
                                            val objLabel = Catalogs.adObjectives.find { it.first == objective }?.second
                                            val prompt = "Ad copywriter prompt for \"$name\" (${objLabel?.first ?: objective}) in $audienceLocation"
                                            val reply = viewModel.sendFreeAskAi(emptyList(), prompt)
                                            val h = Regex("HEADLINE:\\s*(.+)").find(reply)?.groupValues?.get(1)?.trim()
                                            val b = Regex("BODY:\\s*([\\s\\S]+)").find(reply)?.groupValues?.get(1)?.trim()
                                            if (!h.isNullOrBlank()) headline = h
                                            if (!b.isNullOrBlank()) primaryText = b
                                            writingAi = false
                                        }
                                    },
                                    enabled = !writingAi,
                                    modifier = Modifier.testTag("ads_write_ai_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isBn) "AI দিয়ে লিখুন" else "Write with AI")
                                }
                            }
                            OutlinedTextField(
                                value = headline,
                                onValueChange = { headline = it },
                                label = { Text(if (isBn) "শিরোনাম" else "Headline") },
                                modifier = Modifier.fillMaxWidth().testTag("ads_headline_input")
                            )
                            OutlinedTextField(
                                value = primaryText,
                                onValueChange = { primaryText = it },
                                label = { Text(if (isBn) "বিজ্ঞাপনের মূল লেখা" else "Ad body") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("ads_body_input")
                            )
                        }
                    }

                    OutlinedTextField(value = whatsappNumber, onValueChange = { whatsappNumber = it }, label = { Text("WhatsApp number") }, placeholder = { Text("01XXXXXXXXX") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = destinationUrl, onValueChange = { destinationUrl = it }, label = { Text("Website link (if any)") }, placeholder = { Text("https://") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                submitting = true
                                error = null
                                scope.launch {
                                    val res = viewModel.saveOrSubmitCampaign(
                                        name, objective, platforms.toList(), dailyVal, daysVal,
                                        audienceLocation, ageMin.toIntOrNull() ?: 18, ageMax.toIntOrNull() ?: 55,
                                        gender, headline, primaryText, whatsappNumber, destinationUrl, submit = true
                                    )
                                    submitting = false
                                    res.onSuccess {
                                        creating = false
                                        name = ""; headline = ""; primaryText = ""
                                    }.onFailure { error = it.message }
                                }
                            },
                            enabled = !submitting && meetsMin,
                            modifier = Modifier.weight(1f).testTag("ads_submit_button")
                        ) {
                            Text(if (isBn) "জমা দিন — ${Formatting.bdt(setupFee)} ফি" else "Submit — ${Formatting.bdt(setupFee)} fee")
                        }
                        OutlinedButton(
                            onClick = {
                                submitting = true
                                error = null
                                scope.launch {
                                    val res = viewModel.saveOrSubmitCampaign(
                                        name, objective, platforms.toList(), dailyVal, daysVal,
                                        audienceLocation, ageMin.toIntOrNull() ?: 18, ageMax.toIntOrNull() ?: 55,
                                        gender, headline, primaryText, whatsappNumber, destinationUrl, submit = false
                                    )
                                    submitting = false
                                    res.onSuccess { creating = false }
                                        .onFailure { error = it.message }
                                }
                            },
                            enabled = !submitting,
                            modifier = Modifier.testTag("ads_draft_button")
                        ) {
                            Text(if (isBn) "খসড়া" else "Draft")
                        }
                    }
                    TextButton(onClick = { creating = false }, modifier = Modifier.align(Alignment.End)) {
                        Text(if (isBn) "বাতিল" else "Cancel")
                    }
                }
            }
        }

        // Campaigns List
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isBn) "আপনার বিজ্ঞাপন" else "Your campaigns", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                StatusBadge(text = campaigns.size.toString(), tone = BadgeTone.Gray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (campaigns.isEmpty()) {
                Text(if (isBn) "এখনো কোনো বিজ্ঞাপন নেই।" else "No campaigns yet.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    campaigns.forEach { c ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            "${Formatting.bdt(c.dailyBudgetBdt)}/day · ${c.durationDays}d · ${Formatting.bdt(c.totalBudgetBdt)} · ${c.audienceLocation}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                    val tone = when (c.status) {
                                        "live" -> BadgeTone.Accent
                                        "submitted", "in_review", "scheduled" -> BadgeTone.Blue
                                        "rejected" -> BadgeTone.Danger
                                        else -> BadgeTone.Gray
                                    }
                                    StatusBadge(text = c.status.replace("_", " ").uppercase(), tone = tone)
                                }
                                if (!c.rejectionReason.isNullOrBlank()) {
                                    Text(c.rejectionReason, style = MaterialTheme.typography.bodySmall, color = DangerRed)
                                } else if (!c.operatorNote.isNullOrBlank()) {
                                    Text(c.operatorNote, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                                if (c.status in listOf("live", "completed", "paused")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().background(SurfaceMuted, RoundedCornerShape(8.dp)).padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(c.reportedReach?.toString() ?: "—", style = MaterialTheme.typography.titleSmall)
                                            Text(if (isBn) "পৌঁছেছে" else "Reach", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(c.reportedClicks?.toString() ?: "—", style = MaterialTheme.typography.titleSmall)
                                            Text(if (isBn) "ক্লিক" else "Clicks", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(c.reportedSpendBdt?.let { Formatting.bdt(it) } ?: "—", style = MaterialTheme.typography.titleSmall)
                                            Text(if (isBn) "খরচ" else "Spent", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://adsmanager.facebook.com/adsmanager/manage/campaigns")))
            },
            modifier = Modifier.testTag("ads_open_meta_manager")
        ) {
            Text(if (isBn) "নিজে Meta Ads Manager-এ চালাতে চান?" else "Prefer to run it yourself in Meta Ads Manager?")
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
        }
    }
}
