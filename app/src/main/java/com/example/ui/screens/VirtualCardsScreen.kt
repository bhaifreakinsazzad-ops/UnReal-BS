package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.VirtualCardEntity
import com.example.data.model.AppLocale
import com.example.ui.MainViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.Formatting
import kotlinx.coroutines.launch

@Composable
fun VirtualCardsScreen(viewModel: MainViewModel) {
    val scope = rememberCoroutineScope()
    val locale by viewModel.locale.collectAsState()
    val isBn = locale == AppLocale.BN
    val cards by viewModel.virtualCards.collectAsState()
    val latestOrder by viewModel.latestCardOrder.collectAsState()

    var revealTarget by remember { mutableStateOf<VirtualCardEntity?>(null) }
    var verifyPassword by remember { mutableStateOf("") }
    var verifyError by remember { mutableStateOf<String?>(null) }
    var revealedCredential by remember { mutableStateOf<Pair<String, String>?>(null) }

    var note by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }
    var orderError by remember { mutableStateOf<String?>(null) }

    if (revealTarget != null) {
        AlertDialog(
            onDismissRequest = {
                revealTarget = null
                verifyPassword = ""
                verifyError = null
            },
            title = { Text(if (isBn) "পাসওয়ার্ড যাচাই" else "Verify password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isBn) "কার্ডের তথ্য দেখার আগে আপনার পাসওয়ার্ড লিখুন।" else "Re-enter your password before revealing this card credential.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = verifyPassword,
                        onValueChange = { verifyPassword = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("card_reverify_password_input")
                    )
                    if (verifyError != null) {
                        Text(verifyError!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val card = revealTarget ?: return@Button
                        scope.launch {
                            val res = viewModel.revealVirtualCard(card.id, verifyPassword)
                            res.onSuccess { cred ->
                                revealedCredential = card.id to cred
                                revealTarget = null
                                verifyPassword = ""
                                verifyError = null
                            }.onFailure { err ->
                                verifyError = err.message
                            }
                        }
                    },
                    modifier = Modifier.testTag("card_reverify_confirm_button")
                ) {
                    Text(if (isBn) "দেখুন" else "Reveal")
                }
            },
            dismissButton = {
                TextButton(onClick = { revealTarget = null; verifyPassword = ""; verifyError = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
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
            eyebrow = if (isBn) "ভার্চুয়াল কার্ড" else "Virtual Cards",
            title = if (isBn) "ভার্চুয়াল কার্ড" else "Virtual Cards",
            subtitle = if (isBn) {
                "যেকোনো জায়গায় অনলাইনে খরচ করার জন্য একটি প্রিপেইড ভার্চুয়াল কার্ড অর্ডার করুন, আপনার ওয়ালেট থেকে ফান্ড করা হবে।"
            } else {
                "Order a prepaid virtual card for spending anywhere online, funded from your wallet balance."
            }
        )

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CreditCard, contentDescription = null, tint = VioletPrimary)
                Text(if (isBn) "আমার কার্ড" else "My Cards", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (cards.isEmpty()) {
                Text(
                    if (isBn) "এখনো কোনো কার্ড দেওয়া হয়নি — নিচে একটি অর্ডার করুন।" else "No cards assigned yet — order one below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cards.forEach { card ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderGray)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${card.cardBrand} •••• ${card.last4}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            "${card.label} · ${if (isBn) "মেয়াদ" else "exp"} ${card.expiryMonth}/${card.expiryYear}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                    if (card.revealed) {
                                        StatusBadge(text = if (isBn) "দেখানো হয়েছে" else "Revealed", tone = BadgeTone.Gray)
                                    } else {
                                        OutlinedButton(
                                            onClick = { revealTarget = card },
                                            modifier = Modifier.testTag("reveal_card_${card.id}")
                                        ) {
                                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (isBn) "দেখুন" else "Reveal")
                                        }
                                    }
                                }
                                if (revealedCredential?.first == card.id) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AmberLight,
                                        border = BorderStroke(1.dp, AmberWarning)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = revealedCredential!!.second,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                if (isBn) "আপনি এটি একবারই দেখতে পারবেন — নিরাপদ জায়গায় সংরক্ষণ করুন।" else "You can only view this once — save it somewhere safe.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberWarning
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CreditCard, contentDescription = null, tint = VioletPrimary)
                Text(if (isBn) "ভার্চুয়াল কার্ড অর্ডার করুন" else "Order a Virtual Card", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (isBn) "একটি অনুরোধ জমা দিন এবং আমাদের টিম আপনাকে একটি কার্ড দেবে, আপনার ওয়ালেট থেকে চার্জ করা হবে।" else "Submit a request and our team will assign you a card, charged to your wallet balance.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (latestOrder?.status == "pending") {
                Surface(shape = RoundedCornerShape(12.dp), color = AmberLight, border = BorderStroke(1.dp, AmberWarning)) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberWarning)
                        Text(
                            if (isBn) {
                                "${Formatting.formatDateTime(latestOrder!!.createdAt, locale)} থেকে অর্ডার অপেক্ষমাণ — অ্যাডমিন থেকে অ্যাসাইন করা হবে।"
                            } else {
                                "Order pending since ${Formatting.formatDateTime(latestOrder!!.createdAt, locale)} — our team will assign your card shortly."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(if (isBn) "নোট (ঐচ্ছিক)" else "Note (optional)") },
                        placeholder = { Text(if (isBn) "পছন্দের কার্ডের ধরন, খরচের পরিমাণ..." else "Preferred card type, spend amount...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("card_order_note_input")
                    )
                    if (orderError != null) {
                        Text(orderError!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            submitting = true
                            orderError = null
                            scope.launch {
                                val res = viewModel.requestVirtualCard(note)
                                submitting = false
                                res.onSuccess { note = "" }.onFailure { orderError = it.message }
                            }
                        },
                        enabled = !submitting,
                        modifier = Modifier.fillMaxWidth().testTag("card_order_submit_button")
                    ) {
                        Text(if (isBn) "কার্ডের জন্য অনুরোধ করুন" else "Request a Card")
                    }
                }
            }
        }
    }
}
