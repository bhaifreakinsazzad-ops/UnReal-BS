package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import com.example.data.model.Catalogs
import com.example.ui.ChatMessageUi
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AiHubScreen(
    viewModel: MainViewModel,
    initialTab: String = "subscriptions",
    onNavigateToWallet: () -> Unit
) {
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) } // "subscriptions" or "ask_ai"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg)
    ) {
        TabRow(
            selectedTabIndex = if (activeTab == "subscriptions") 0 else 1,
            containerColor = SurfaceWhite,
            contentColor = VioletPrimary
        ) {
            Tab(
                selected = activeTab == "subscriptions",
                onClick = { activeTab = "subscriptions" },
                text = { Text(if (isBn) "AI সাবস্ক্রিপশন" else "AI Subscriptions") },
                modifier = Modifier.testTag("ai_tab_subscriptions")
            )
            Tab(
                selected = activeTab == "ask_ai",
                onClick = { activeTab = "ask_ai" },
                text = { Text(BrandConfig.SUPPORT_AGENT_NAME) },
                modifier = Modifier.testTag("ai_tab_ask_ai")
            )
        }

        if (activeTab == "subscriptions") {
            MeteredAiSubscriptionsPane(
                viewModel = viewModel,
                isBn = isBn,
                onNavigateToWallet = onNavigateToWallet
            )
        } else {
            FreeAskAiPane(
                viewModel = viewModel,
                isBn = isBn,
                locale = locale
            )
        }
    }
}

@Composable
private fun MeteredAiSubscriptionsPane(
    viewModel: MainViewModel,
    isBn: Boolean,
    onNavigateToWallet: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val balance by viewModel.walletBalance.collectAsState()
    val freeRemaining by viewModel.freeRemainingToday.collectAsState()

    val models = Catalogs.aiModelRates
    var selectedModel by remember { mutableStateOf(models.first()) }
    var modelMenuOpen by remember { mutableStateOf(false) }

    var messages by remember { mutableStateOf<List<ChatMessageUi>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var insufficientBalance by remember { mutableStateOf(false) }
    var chatError by remember { mutableStateOf<String?>(null) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DarkHeroHeader(
                    eyebrow = if (isBn) "AI সাবস্ক্রিপশন" else "AI Subscriptions",
                    title = if (isBn) "মিটার্ড AI চ্যাট" else "AI Subscriptions",
                    subtitle = if (isBn) {
                        "OpenAI, Anthropic, Google মডেলগুলোর সাথে চ্যাট করুন — আসল টোকেন খরচে (১.৪৫x) আপনার ওয়ালেট থেকে বিল করা হয়।"
                    } else {
                        "Chat with OpenAI, Anthropic, and Google models billed at real token cost (1.45x markup) from your wallet."
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionCard(modifier = Modifier.weight(1f)) {
                        Text(if (isBn) "ওয়ালেট ব্যালেন্স" else "Wallet Balance", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(Formatting.bdt(balance, 2), style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }
                    Box(modifier = Modifier.weight(1.2f)) {
                        SectionCard(
                            modifier = Modifier
                                .clickable { modelMenuOpen = true }
                                .testTag("ai_model_selector")
                        ) {
                            Text(if (isBn) "মডেল" else "Model", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedModel.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VioletPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextMuted)
                            }
                        }
                        DropdownMenu(expanded = modelMenuOpen, onDismissRequest = { modelMenuOpen = false }) {
                            models.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("${m.providerLabel} · ${m.displayName}", fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "In ৳${"%.4f".format(m.inputRateBdtPer1k)} / Out ৳${"%.4f".format(m.outputRateBdtPer1k)} per 1k",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedModel = m
                                        modelMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (balance <= BrandConfig.LOW_BALANCE_THRESHOLD_BDT) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberLight,
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isBn) "ব্যালেন্স কম — টপ আপ করুন।" else "Your balance is low — top up to keep chatting.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onNavigateToWallet, modifier = Modifier.testTag("ai_topup_button")) {
                                Text(if (isBn) "টপ আপ" else "Top up")
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldTintBg,
                    border = BorderStroke(1.dp, EmeraldAccent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldStrong, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isBn) {
                                "আজ আরও $freeRemaining টি ফ্রি মেসেজ বাকি (GPT-4o mini-তে চলে)।"
                            } else {
                                "$freeRemaining free messages left today (runs on GPT-4o mini)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldStrong
                        )
                    }
                }
            }

            if (messages.isEmpty()) {
                item {
                    SectionCard {
                        Text(
                            text = if (isBn) {
                                "উপর থেকে একটি মডেল বেছে চ্যাট শুরু করুন। প্রতিটি রিপ্লাই আসল টোকেন খরচে আপনার ওয়ালেট থেকে বিল করা হয়।"
                            } else {
                                "Pick a model above and start chatting. Each reply is billed to your wallet at real token cost."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg, isBn = isBn)
            }

            if (insufficientBalance) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberLight,
                        border = BorderStroke(1.dp, AmberWarning)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                if (isBn) "অপর্যাপ্ত ব্যালেন্স। টপ আপ করুন।" else "Insufficient balance. Top up to continue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onNavigateToWallet) {
                                Text(if (isBn) "টপ আপ" else "Top up")
                            }
                        }
                    }
                }
            }

            if (chatError != null) {
                item {
                    Text(chatError!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        ChatComposerBar(
            value = input,
            onValueChange = { input = it },
            placeholder = if (isBn) "প্রশ্ন করুন..." else "Ask a question...",
            sending = sending,
            onSend = {
                val content = input.trim()
                if (content.isBlank() || sending) return@ChatComposerBar
                insufficientBalance = false
                chatError = null
                val next = messages + ChatMessageUi(id = "${System.currentTimeMillis()}_u", role = "user", content = content)
                messages = next
                input = ""
                sending = true
                scope.launch {
                    val res = viewModel.sendMeteredAiChat(
                        model = selectedModel,
                        history = next.dropLast(1).map { it.role to it.content },
                        userMessage = content
                    )
                    sending = false
                    res.onSuccess { out ->
                        messages = messages + ChatMessageUi(
                            id = "${System.currentTimeMillis()}_a",
                            role = "assistant",
                            content = out.reply
                        )
                    }.onFailure { err ->
                        if (err.message == "INSUFFICIENT_BALANCE") {
                            insufficientBalance = true
                        } else {
                            chatError = err.message ?: "Request failed."
                        }
                    }
                }
            },
            tagPrefix = "metered_ai"
        )
    }
}

@Composable
private fun FreeAskAiPane(
    viewModel: MainViewModel,
    isBn: Boolean,
    locale: AppLocale
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var ttsReady by remember { mutableStateOf(false) }
    var speakingId by remember { mutableStateOf<String?>(null) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose { tts.shutdown() }
    }

    val welcomeText = if (isBn) {
        "আমি ${BrandConfig.SUPPORT_AGENT_NAME}।\n\nAgency delivery, মার্কেটিং, সেলস, কাস্টমার সার্ভিস, প্রাইসিং বা অপারেশন নিয়ে যেকোনো প্রশ্ন করুন।"
    } else {
        "I am ${BrandConfig.SUPPORT_AGENT_NAME}.\n\nAsk anything about agency delivery, marketing, sales, customer service, pricing, workflows, or business operations."
    }

    var messages by remember(isBn) {
        mutableStateOf(listOf(ChatMessageUi(id = "welcome", role = "assistant", content = welcomeText)))
    }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val quickPrompts = if (isBn) {
        listOf(
            "📈 আমার ব্যবসার বিক্রয় বাড়ানোর উপায় বলুন",
            "💬 কাস্টমার সার্ভিস স্ক্রিপ্ট লিখে দিন",
            "📱 WhatsApp মার্কেটিং মেসেজ তৈরি করুন",
            "💰 প্রাইসিং স্ট্র্যাটেজি কী হওয়া উচিত?"
        )
    } else {
        listOf(
            "📈 Give me practical ways to increase sales this week",
            "💬 Write a customer service script for a new lead",
            "📱 Create a WhatsApp marketing message",
            "💰 Suggest a better pricing strategy"
        )
    }

    fun send(textOverride: String? = null) {
        val content = (textOverride ?: input).trim()
        if (content.isBlank() || sending) return
        val snapshot = messages
        messages = messages + ChatMessageUi(id = "${System.currentTimeMillis()}_u", role = "user", content = content)
        if (textOverride == null) input = ""
        sending = true
        scope.launch {
            val reply = viewModel.sendFreeAskAi(
                history = snapshot.map { it.role to it.content },
                userMessage = content
            )
            sending = false
            messages = messages + ChatMessageUi(id = "${System.currentTimeMillis()}_a", role = "assistant", content = reply)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar with Clear button
        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderGray)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(VioletPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(BrandConfig.SUPPORT_AGENT_NAME, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(if (isBn) "প্রস্তুত · ফ্রি মোড" else "Ready · Free advisor", style = MaterialTheme.typography.labelSmall, color = EmeraldStrong)
                    }
                }
                IconButton(
                    onClick = {
                        messages = listOf(ChatMessageUi(id = "welcome_${System.currentTimeMillis()}", role = "assistant", content = welcomeText))
                    },
                    modifier = Modifier.testTag("ask_ai_clear_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.cd_clear_chat), tint = TextMuted)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ChatBubble(msg = msg, isBn = isBn)
                    if (msg.role == "assistant" && msg.id != "welcome") {
                        Row(
                            modifier = Modifier.padding(start = 42.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(msg.content))
                                    copiedId = msg.id
                                },
                                modifier = Modifier.testTag("copy_msg_${msg.id}")
                            ) {
                                Icon(
                                    imageVector = if (copiedId == msg.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_text),
                                    tint = if (copiedId == msg.id) EmeraldStrong else TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (ttsReady) {
                                IconButton(
                                    onClick = {
                                        if (speakingId == msg.id) {
                                            tts.stop()
                                            speakingId = null
                                        } else {
                                            tts.language = if (locale == AppLocale.BN) Locale("bn", "BD") else Locale.US
                                            tts.speak(msg.content, TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                            speakingId = msg.id
                                        }
                                    },
                                    modifier = Modifier.testTag("speak_msg_${msg.id}")
                                ) {
                                    Icon(
                                        imageVector = if (speakingId == msg.id) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = if (speakingId == msg.id) stringResource(R.string.cd_stop_reading) else stringResource(R.string.cd_read_aloud),
                                        tint = if (speakingId == msg.id) VioletPrimary else TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (messages.size == 1) {
                item {
                    Text(
                        text = if (isBn) "দ্রুত শুরু করুন" else "Quick start",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickPrompts.forEachIndexed { idx, prompt ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { send(prompt) }
                                    .testTag("ask_ai_quick_prompt_$idx"),
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceWhite,
                                border = BorderStroke(1.dp, BorderGray)
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ChatComposerBar(
            value = input,
            onValueChange = { input = it },
            placeholder = if (isBn) "UnReal AI-কে জিজ্ঞেস করুন..." else "Ask ${BrandConfig.SUPPORT_AGENT_NAME}...",
            sending = sending,
            onSend = { send() },
            tagPrefix = "ask_ai"
        )
    }
}

@Composable
private fun ChatBubble(msg: ChatMessageUi, isBn: Boolean) {
    val isUser = msg.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VioletPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = RoundedCornerShape(
                topStart = if (isUser) 16.dp else 4.dp,
                topEnd = if (isUser) 4.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            color = if (isUser) VioletPrimary else SurfaceWhite,
            border = if (isUser) null else BorderStroke(1.dp, BorderGray)
        ) {
            Text(
                text = msg.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) SurfaceWhite else TextPrimary,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun ChatComposerBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    sending: Boolean,
    onSend: () -> Unit,
    tagPrefix: String
) {
    Surface(
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder) },
                maxLines = 4,
                modifier = Modifier
                    .weight(1f)
                    .testTag("${tagPrefix}_input"),
                shape = RoundedCornerShape(16.dp)
            )
            IconButton(
                onClick = onSend,
                enabled = value.isNotBlank() && !sending,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (value.isNotBlank() && !sending) VioletPrimary else VioletLight)
                    .testTag("${tagPrefix}_send_button")
            ) {
                if (sending) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SurfaceWhite)
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = stringResource(R.string.cd_send_message), tint = SurfaceWhite)
                }
            }
        }
    }
}
