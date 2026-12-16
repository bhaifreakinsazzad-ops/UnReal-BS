package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ContactEntity
import com.example.data.local.ConversationEntity
import com.example.data.model.AppLocale
import com.example.data.model.GhlWorkflow
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch

@Composable
fun CrmHubScreen(
    viewModel: MainViewModel,
    initialTab: Int = 0,
    onNavigateToSettings: () -> Unit,
    onNavigateToAdminUsers: (() -> Unit)?
) {
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    val user by viewModel.activeUser.collectAsState()
    var tab by remember(initialTab) { mutableStateOf(initialTab) } // 0: Inbox, 1: Contacts, 2: Workflows

    val locationId = user?.ghlLocationId

    Column(modifier = Modifier.fillMaxSize().background(VioletSoftBg)) {
        TabRow(
            selectedTabIndex = tab,
            containerColor = SurfaceWhite,
            contentColor = VioletPrimary
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(if (isBn) "ইনবক্স" else "Inbox") }, modifier = Modifier.testTag("crm_tab_inbox"))
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(if (isBn) "কাস্টমার" else "Customers") }, modifier = Modifier.testTag("crm_tab_contacts"))
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(if (isBn) "পাইপলাইন" else "Pipeline") }, modifier = Modifier.testTag("crm_tab_workflows"))
        }

        if (locationId.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                WorkspaceNotConnectedCard(
                    featureName = when (tab) {
                        0 -> if (isBn) "ইনবক্স" else "Inbox"
                        1 -> if (isBn) "কাস্টমার" else "Customers"
                        else -> if (isBn) "সেলস পাইপলাইন" else "Sales Pipeline"
                    },
                    isBn = isBn,
                    onOpenSettings = onNavigateToSettings,
                    onOpenAdminProvision = if (user?.isAdmin == true) onNavigateToAdminUsers else null
                )
            }
        } else {
            when (tab) {
                0 -> ConversationsPane(viewModel = viewModel, isBn = isBn, locale = locale, locationId = locationId)
                1 -> ContactsPane(viewModel = viewModel, isBn = isBn, locationId = locationId)
                else -> WorkflowsPane(isBn = isBn)
            }
        }
    }
}

@Composable
private fun ConversationsPane(
    viewModel: MainViewModel,
    isBn: Boolean,
    locale: AppLocale,
    locationId: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val conversations by viewModel.conversations.collectAsState()
    var activeConv by remember { mutableStateOf<ConversationEntity?>(null) }
    var channelFilter by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }
    var showNewDialog by remember { mutableStateOf(false) }

    if (activeConv != null) {
        BackHandler { activeConv = null }
        ConversationDetailView(
            conv = activeConv!!,
            viewModel = viewModel,
            isBn = isBn,
            locale = locale,
            locationId = locationId,
            onBack = { activeConv = null }
        )
        return
    }

    if (showNewDialog) {
        var name by remember { mutableStateOf("") }
        var channel by remember { mutableStateOf("TYPE_WHATSAPP") }
        var firstMsg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text(if (isBn) "নতুন কনভার্সেশন" else "New Conversation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(if (isBn) "কাস্টমারের নাম" else "Contact Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("TYPE_WHATSAPP" to "WhatsApp", "TYPE_SMS" to "SMS", "TYPE_FB" to "Facebook").forEach { (ch, l) ->
                            FilterChip(selected = channel == ch, onClick = { channel = ch }, label = { Text(l) })
                        }
                    }
                    OutlinedTextField(value = firstMsg, onValueChange = { firstMsg = it }, label = { Text(if (isBn) "প্রথম মেসেজ" else "First message") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val created = viewModel.createConversationAndMessage(name, channel, firstMsg)
                        showNewDialog = false
                        if (created != null) activeConv = created
                    }
                }) { Text(if (isBn) "শুরু করুন" else "Start") }
            },
            dismissButton = { TextButton(onClick = { showNewDialog = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }

    val channels = listOf(
        "all" to (if (isBn) "সব" else "All"),
        "TYPE_WHATSAPP" to "WhatsApp",
        "TYPE_SMS" to "SMS",
        "TYPE_FB" to "Facebook",
        "TYPE_EMAIL" to (if (isBn) "ইমেইল" else "Email"),
        "TYPE_INSTAGRAM" to "Instagram"
    )

    val filtered = conversations.filter { c ->
        (channelFilter == "all" || c.channelType == channelFilter) &&
            (search.isBlank() || c.contactName.contains(search, ignoreCase = true) || c.lastMessageBody.contains(search, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderGray)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (isBn) "কনভার্সেশন" else "Conversations", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("${conversations.size} ${if (isBn) "টি থ্রেড" else "threads"}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://app.gohighlevel.com/location/$locationId/conversations")))
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.cd_open_external), tint = VioletPrimary)
                        }
                        IconButton(
                            onClick = { showNewDialog = true },
                            modifier = Modifier.testTag("inbox_new_thread_button")
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = stringResource(R.string.cd_add_new), tint = VioletPrimary)
                        }
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(if (isBn) "কনভার্সেশন খুঁজুন..." else "Search conversations...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    channels.forEach { (id, label) ->
                        FilterChip(
                            selected = channelFilter == id,
                            onClick = { channelFilter = id },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Message, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(40.dp))
                    Text(if (isBn) "কোনো কনভার্সেশন নেই" else "No conversations found", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    Button(onClick = { showNewDialog = true }) {
                        Text(if (isBn) "নতুন মেসেজ" else "New Message")
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { conv ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { activeConv = conv }.testTag("conv_item_${conv.id}"),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(CircleShape).background(VioletLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(conv.contactName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = VioletPrimary)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(conv.contactName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(Formatting.formatShortTime(conv.lastMessageDate, locale), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Text(
                                    "${conv.channelType.removePrefix("TYPE_")} · ${conv.lastMessageBody.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationDetailView(
    conv: ConversationEntity,
    viewModel: MainViewModel,
    isBn: Boolean,
    locale: AppLocale,
    locationId: String,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val messages by viewModel.observeMessages(conv.id).collectAsState(initial = emptyList())
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(SurfaceMuted)) {
        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderGray)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("conv_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_navigate_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(conv.contactName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(conv.channelType.removePrefix("TYPE_"), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                TextButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://app.gohighlevel.com/location/$locationId/conversations/${conv.id}")))
                }) {
                    Text("GHL →")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { m ->
                val out = m.direction == "outbound"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (out) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        modifier = Modifier.widthIn(max = 280.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = if (out) VioletPrimary else SurfaceWhite,
                        border = if (out) null else BorderStroke(1.dp, BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(m.body, style = MaterialTheme.typography.bodyMedium, color = if (out) SurfaceWhite else TextPrimary)
                            Text(
                                Formatting.formatShortTime(m.dateAdded, locale),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (out) SurfaceWhite.copy(alpha = 0.7f) else TextMuted
                            )
                        }
                    }
                }
            }
        }

        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderGray)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isBn) "মেসেজ লিখুন..." else "Type a message...") },
                    modifier = Modifier.weight(1f).testTag("conv_composer_input")
                )
                IconButton(
                    onClick = {
                        val txt = draft
                        sending = true
                        scope.launch {
                            val res = viewModel.sendConversationMessage(conv, txt)
                            sending = false
                            if (res.isSuccess) draft = ""
                        }
                    },
                    enabled = draft.isNotBlank() && !sending,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(VioletPrimary).testTag("conv_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.cd_send_message), tint = SurfaceWhite)
                }
            }
        }
    }
}

@Composable
private fun ContactsPane(
    viewModel: MainViewModel,
    isBn: Boolean,
    locationId: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val contacts by viewModel.contacts.collectAsState()
    var search by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var showCreate by remember { mutableStateOf(false) }
    var activeContact by remember { mutableStateOf<ContactEntity?>(null) }

    if (showCreate) {
        var first by remember { mutableStateOf("") }
        var last by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("lead") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text(if (isBn) "নতুন কন্টাক্ট" else "New Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = first, onValueChange = { first = it }, label = { Text(if (isBn) "নামের প্রথম অংশ" else "First Name") })
                    OutlinedTextField(value = last, onValueChange = { last = it }, label = { Text(if (isBn) "শেষ অংশ" else "Last Name") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(if (isBn) "ফোন" else "Phone") })
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("lead", "customer", "prospect").forEach { t ->
                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.replaceFirstChar { it.uppercase() }) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val res = viewModel.createContact(first, last, phone, email, type)
                        if (res.isSuccess) showCreate = false
                    }
                }, modifier = Modifier.testTag("contact_create_confirm")) { Text(if (isBn) "সেভ করুন" else "Save") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text(if (isBn) "বাতিল" else "Cancel") } }
        )
    }

    if (activeContact != null) {
        val c = activeContact!!
        AlertDialog(
            onDismissRequest = { activeContact = null },
            title = { Text(c.fullName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(text = c.type.uppercase(), tone = BadgeTone.Primary)
                    if (c.phone.isNotBlank()) Text("📞 ${c.phone}", style = MaterialTheme.typography.bodyMedium)
                    if (c.email.isNotBlank()) Text("✉️ ${c.email}", style = MaterialTheme.typography.bodyMedium)
                    if (c.tagsCsv.isNotBlank()) Text("🏷️ ${c.tagsCsv}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://app.gohighlevel.com/location/$locationId/contacts/detail/${c.id}")))
                }) { Text(if (isBn) "GHL-এ দেখুন" else "View in GHL") }
            },
            dismissButton = { TextButton(onClick = { activeContact = null }) { Text(if (isBn) "বন্ধ" else "Close") } }
        )
    }

    val filtered = contacts.filter {
        search.isBlank() || it.fullName.contains(search, ignoreCase = true) ||
            it.phone.contains(search, ignoreCase = true) || it.email.contains(search, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderGray)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(if (isBn) "কন্টাক্টস" else "Contacts", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("${contacts.size} ${if (isBn) "টি কন্টাক্ট" else "total contacts"}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Button(onClick = { showCreate = true }, modifier = Modifier.testTag("contacts_add_button")) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBn) "নতুন" else "New")
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(if (isBn) "নাম, ফোন বা ইমেইল খুঁজুন..." else "Search name, phone, or email...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selectedIds.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(VioletLight).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${selectedIds.size} selected", style = MaterialTheme.typography.labelLarge, color = VioletPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = {
                                scope.launch {
                                    viewModel.tagContacts(selectedIds.toList(), "VIP")
                                    selectedIds = emptySet()
                                }
                            }) { Text(if (isBn) "VIP ট্যাগ" else "+VIP Tag") }
                            TextButton(onClick = {
                                scope.launch {
                                    viewModel.deleteContacts(selectedIds.toList())
                                    selectedIds = emptySet()
                                }
                            }) { Text(if (isBn) "মুছুন" else "Delete", color = DangerRed) }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.People, contentDescription = null, tint = TextSubtle, modifier = Modifier.size(40.dp))
                    Text(if (isBn) "কোনো কন্টাক্ট পাওয়া যায়নি" else "No contacts found", color = TextMuted)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { c ->
                    val checked = selectedIds.contains(c.id)
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { activeContact = c },
                        shape = RoundedCornerShape(14.dp),
                        color = if (checked) VioletSoftBg else SurfaceWhite,
                        border = BorderStroke(1.dp, if (checked) VioletPrimary else BorderGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedIds = if (it) selectedIds + c.id else selectedIds - c.id
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.fullName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                if (c.phone.isNotBlank()) Text(c.phone, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            StatusBadge(text = c.type.uppercase(), tone = BadgeTone.Primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkflowsPane(isBn: Boolean) {
    var builderOpen by remember { mutableStateOf(false) }
    var trigger by remember { mutableStateOf<Pair<String, String>?>(null) }
    var steps by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val triggerOptions = listOf(
        "New Contact" to "নতুন কন্টাক্ট",
        "Message Received" to "মেসেজ আসলে",
        "Tag Added" to "ট্যাগ যোগ হলে",
        "Payment Received" to "পেমেন্ট হলে",
        "Scheduled Time" to "নির্দিষ্ট সময়ে",
        "Form Submitted" to "ফর্ম সাবমিট"
    )
    val actionOptions = listOf(
        "Send WhatsApp" to "WhatsApp পাঠাও",
        "Send SMS" to "SMS পাঠাও",
        "Send Email" to "ইমেইল পাঠাও",
        "Apply Tag" to "ট্যাগ লাগাও",
        "Wait" to "অপেক্ষা করো",
        "Run Agent" to "এজেন্ট চালাও"
    )

    // Real GHL workflows list starts empty until fetched/created in GHL (zero fabricated workflows)
    val workflows = remember { emptyList<GhlWorkflow>() }

    if (builderOpen) {
        BackHandler { builderOpen = false }
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { builderOpen = false }) { Text("← ${if (isBn) "ফিরে যান" else "Back"}") }
                StatusBadge(text = if (isBn) "প্রিভিউ — সেভ হয় না" else "Preview — not saved", tone = BadgeTone.Warning)
            }
            SectionCard(borderColor = if (trigger != null) EmeraldAccent else BorderGray) {
                Text(if (isBn) "যখন..." else "When...", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(
                    text = trigger?.let { if (isBn) it.second else it.first } ?: (if (isBn) "ট্রিগার বাছুন" else "Choose trigger"),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    triggerOptions.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { opt ->
                                FilterChip(
                                    selected = trigger == opt,
                                    onClick = { trigger = opt },
                                    label = { Text(if (isBn) opt.second else opt.first) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
            steps.forEachIndexed { idx, step ->
                SectionCard(containerColor = VioletLight, borderColor = VioletPrimary.copy(alpha = 0.25f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(if (isBn) "তাহলে..." else "Then...", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(if (isBn) step.second else step.first, style = MaterialTheme.typography.titleSmall, color = VioletPrimary)
                        }
                        IconButton(onClick = { steps = steps.filterIndexed { i, _ -> i != idx } }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_close))
                        }
                    }
                }
            }
            SectionCard {
                Text(if (isBn) "কাজ যোগ করুন" else "Add Action", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    actionOptions.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { opt ->
                                OutlinedButton(
                                    onClick = { steps = steps + opt },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isBn) opt.second else opt.first, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if (isBn) "ওয়ার্কফ্লো" else "Workflows", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(if (isBn) "স্বয়ংক্রিয় কাজগুলো পরিচালনা করুন" else "Manage automated business processes.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Button(onClick = { builderOpen = true }, modifier = Modifier.testTag("workflows_new_button")) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "নতুন" else "New")
                }
            }
            if (workflows.isEmpty()) {
                SectionCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(40.dp))
                        Text(if (isBn) "এখনো কোনো ওয়ার্কফ্লো নেই" else "No workflows yet", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (isBn) "GHL-এ ওয়ার্কফ্লো তৈরি করলে এখানে দেখাবে, অথবা স্থানীয় ড্রাফট প্রিভিউ বানান।" else "Workflows created in GHL will appear here, or build a local preview draft.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Button(onClick = { builderOpen = true }) {
                            Text(if (isBn) "প্রথম ওয়ার্কফ্লো তৈরি করুন" else "Create first workflow")
                        }
                    }
                }
            }
        }
    }
}
