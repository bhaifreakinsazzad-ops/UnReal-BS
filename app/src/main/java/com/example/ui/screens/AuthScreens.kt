package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AuthFlowScreen(
    viewModel: MainViewModel,
    initialMode: String = "login",
    prefillService: String? = null
) {
    var mode by remember { mutableStateOf(initialMode) } // "login", "signup", "apply"
    var applyService by remember { mutableStateOf(prefillService) }
    val locale by viewModel.locale.collectAsState()

    if (mode != "login") {
        BackHandler { mode = "login" }
    }

    when (mode) {
        "signup" -> SignupView(
            viewModel = viewModel,
            locale = locale,
            onGoLogin = { mode = "login" }
        )
        "apply" -> EligibilityApplyScreen(
            viewModel = viewModel,
            intent = null,
            serviceSlug = applyService,
            onBack = { mode = "login" }
        )
        else -> LoginView(
            viewModel = viewModel,
            locale = locale,
            onGoSignup = { mode = "signup" },
            onGoApply = {
                applyService = null
                mode = "apply"
            }
        )
    }
}

@Composable
private fun LoginView(
    viewModel: MainViewModel,
    locale: AppLocale,
    onGoSignup: () -> Unit,
    onGoApply: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianLoginTop, ObsidianBase, ObsidianBase)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = { viewModel.toggleLocale() },
                    modifier = Modifier.testTag("auth_locale_toggle")
                ) {
                    Text(locale.label, color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianBase.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.brand_logo),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = BrandConfig.NAME,
                style = MaterialTheme.typography.headlineMedium,
                color = SurfaceWhite
            )
            Text(
                text = "SaaS IT Agency",
                style = MaterialTheme.typography.bodyMedium,
                color = GoldAccent,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianSidebar,
                border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.10f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SECURE OPERATOR LOGIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (locale == AppLocale.BN) "আপনার ওয়ার্কস্পেসে সাইন ইন করুন" else "Sign in to your workspace",
                        style = MaterialTheme.typography.titleLarge,
                        color = SurfaceWhite
                    )
                    Text(
                        text = if (locale == AppLocale.BN) {
                            "আপনার এজেন্সি ওএস, ওয়ালেট, ইনবক্স এবং ক্লায়েন্ট টুলে প্রবেশ করতে তথ্য দিন।"
                        } else {
                            "Enter your details to reach your agency OS, wallet, inbox, and client tools."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.65f)
                    )

                    if (error != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DangerRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = error!!,
                                color = DangerLight,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        placeholder = { Text("you@company.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input"),
                        colors = darkFieldColors()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input"),
                        colors = darkFieldColors()
                    )

                    Button(
                        onClick = {
                            error = null
                            loading = true
                            scope.launch {
                                val res = viewModel.signIn(email, password)
                                loading = false
                                res.onFailure { error = it.message ?: "Sign in failed." }
                            }
                        },
                        enabled = !loading && email.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = ObsidianBase
                        )
                    ) {
                        if (loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ObsidianBase)
                        } else {
                            Text(
                                text = if (locale == AppLocale.BN) "সাইন ইন" else "Sign In",
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (locale == AppLocale.BN) "নতুন?" else "New here? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.6f)
                        )
                        TextButton(
                            onClick = onGoSignup,
                            modifier = Modifier.testTag("go_signup_button")
                        ) {
                            Text(
                                text = if (locale == AppLocale.BN) "ফ্রি অ্যাকাউন্ট খুলুন" else "Create a free account",
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.08f))

                    TextButton(
                        onClick = onGoApply,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("go_apply_button")
                    ) {
                        Text(
                            text = if (locale == AppLocale.BN) "এজেন্সি টেকওভার পাইলটের জন্য আবেদন করুন →" else "Apply for Founding Agency Pilot →",
                            color = EmeraldAccent,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Developed by BhaiSazzaD.online and ${BrandConfig.LEGAL_OPERATOR}. Powered by GoHighLevel.",
                style = MaterialTheme.typography.labelSmall,
                color = SurfaceWhite.copy(alpha = 0.45f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SignupView(
    viewModel: MainViewModel,
    locale: AppLocale,
    onGoLogin: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var businessName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianLoginTop, ObsidianBase, ObsidianBase)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(20.dp),
                color = ObsidianBase.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.brand_logo),
                    contentDescription = stringResource(R.string.cd_brand_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(BrandConfig.NAME, style = MaterialTheme.typography.headlineSmall, color = SurfaceWhite)
            Text("SaaS IT Agency", style = MaterialTheme.typography.bodySmall, color = GoldAccent)
            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = RoundedCornerShape(24.dp),
                color = ObsidianSidebar,
                border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.10f))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Text("CREATE YOUR ACCOUNT", style = MaterialTheme.typography.labelSmall, color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "শুরু করুন — Get started free",
                        style = MaterialTheme.typography.titleLarge,
                        color = SurfaceWhite
                    )
                    Text(
                        text = "Wallet, AI, client tools, and the agency OS are live on your account the moment you sign up.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceWhite.copy(alpha = 0.65f)
                    )

                    if (error != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DangerRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.4f))
                        ) {
                            Text(error!!, color = DangerLight, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }

                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Business name / ব্যবসার নাম") },
                        placeholder = { Text("করিম ট্রেডার্স") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("signup_business_input"),
                        colors = darkFieldColors()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        placeholder = { Text("you@business.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("signup_email_input"),
                        colors = darkFieldColors()
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min 10 characters)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
                        colors = darkFieldColors()
                    )
                    Text(
                        text = "This password protects a wallet that holds real money. Use at least 10 characters.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SurfaceWhite.copy(alpha = 0.5f)
                    )

                    Button(
                        onClick = {
                            error = null
                            loading = true
                            scope.launch {
                                val res = viewModel.register(businessName, email, password)
                                loading = false
                                res.onFailure { error = it.message ?: "Could not create your account." }
                            }
                        },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("signup_submit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = ObsidianBase)
                    ) {
                        if (loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ObsidianBase)
                        } else {
                            Text(if (locale == AppLocale.BN) "অ্যাকাউন্ট তৈরি করুন" else "Create account", fontWeight = FontWeight.Black)
                        }
                    }

                    listOf(
                        "Wallet & deposits via bKash / Nagad / Rocket",
                        "Metered AI, pay only for what you use",
                        "CRM-ready workspace for business follow-up"
                    ).forEach { feat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(14.dp))
                            Text(feat, style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.72f))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Already have an account?", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.6f))
                        TextButton(onClick = onGoLogin, modifier = Modifier.testTag("go_login_button")) {
                            Text("Sign in", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EligibilityApplyScreen(
    viewModel: MainViewModel,
    intent: String?,
    serviceSlug: String?,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val businessTypes = listOf("Agency", "Clinic", "Restaurant", "Education", "Real Estate", "E-commerce", "Local Service", "Other")
    val preferredContacts = listOf("WhatsApp", "Phone", "Email")

    var businessName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var businessType by remember { mutableStateOf("Agency") }
    var serviceCategory by remember { mutableStateOf(serviceSlug ?: "") }
    var serviceArea by remember { mutableStateOf("") }
    var avgOrderValue by remember { mutableStateOf("") }
    var monthlyInquiries by remember { mutableStateOf("") }
    var teamSize by remember { mutableStateOf("") }
    var mainProblem by remember { mutableStateOf("") }
    var wantsCredit by remember { mutableStateOf(if (intent == "credit") "yes" else "yes") }
    var preferredContact by remember { mutableStateOf("WhatsApp") }

    var submitting by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianHero)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack, modifier = Modifier.testTag("apply_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_navigate_back), tint = SurfaceWhite)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back to ${BrandConfig.NAME}", color = SurfaceWhite)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("AGENCY TAKEOVER ELIGIBILITY", style = MaterialTheme.typography.labelMedium, color = EmeraldAccent, fontWeight = FontWeight.Bold)
            Text("Build my SaaS IT agency system", style = MaterialTheme.typography.headlineMedium, color = SurfaceWhite)
            Text(
                "Agency OS activation ৳4,999 and managed monthly ৳6,999 founding offer. Scope CRM, funnel, AI, ads, wallet, and service delivery before activation.",
                style = MaterialTheme.typography.bodySmall,
                color = SurfaceWhite.copy(alpha = 0.72f)
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite
        ) {
            if (submitted) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(999.dp)).background(EmeraldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldStrong, modifier = Modifier.size(34.dp))
                    }
                    Text("Application received.", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text(
                        "Our team will verify eligibility and contact you through your preferred channel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = { submitted = false }, modifier = Modifier.testTag("apply_another_button")) {
                        Text("Submit another application")
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business Name *") }, modifier = Modifier.fillMaxWidth().testTag("apply_business_name"))
                    OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Owner Name *") }, modifier = Modifier.fillMaxWidth().testTag("apply_owner_name"))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().testTag("apply_phone"))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())

                    Text("Business Type *", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        businessTypes.take(4).forEach { t ->
                            FilterChip(selected = businessType == t, onClick = { businessType = t }, label = { Text(t, maxLines = 1) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        businessTypes.drop(4).forEach { t ->
                            FilterChip(selected = businessType == t, onClick = { businessType = t }, label = { Text(t, maxLines = 1) })
                        }
                    }

                    OutlinedTextField(value = serviceCategory, onValueChange = { serviceCategory = it }, label = { Text("Service Category") }, placeholder = { Text("Website, ads, clinic, etc.") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = serviceArea, onValueChange = { serviceArea = it }, label = { Text("Service Area *") }, placeholder = { Text("Dhaka, Chattogram, Bangladesh...") }, modifier = Modifier.fillMaxWidth().testTag("apply_service_area"))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = avgOrderValue, onValueChange = { avgOrderValue = it }, label = { Text("Avg Order Value") }, placeholder = { Text("৳25,000") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = teamSize, onValueChange = { teamSize = it }, label = { Text("Team Size") }, placeholder = { Text("5") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = monthlyInquiries, onValueChange = { monthlyInquiries = it }, label = { Text("Monthly Inquiries") }, placeholder = { Text("50-100") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = mainProblem,
                        onValueChange = { mainProblem = it },
                        label = { Text("Main Problem *") },
                        placeholder = { Text("Lead follow-up, staff control, missed messages...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("apply_main_problem")
                    )

                    Text("Preferred Contact", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        preferredContacts.forEach { c ->
                            FilterChip(selected = preferredContact == c, onClick = { preferredContact = c }, label = { Text(c) })
                        }
                    }

                    Text("Wants Opportunity Credit?", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("yes", "no").forEach { opt ->
                            FilterChip(selected = wantsCredit == opt, onClick = { wantsCredit = opt }, label = { Text(opt.uppercase()) })
                        }
                    }

                    if (error != null) {
                        Text(error!!, color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = {
                            error = null
                            submitting = true
                            scope.launch {
                                val res = viewModel.submitApplication(
                                    businessName, ownerName, phone, email, businessType,
                                    serviceCategory, serviceArea, avgOrderValue, monthlyInquiries,
                                    teamSize, mainProblem, wantsCredit, preferredContact,
                                    intent, serviceSlug
                                )
                                submitting = false
                                res.onSuccess { submitted = true }
                                    .onFailure { error = it.message ?: "Application could not be submitted." }
                            }
                        },
                        enabled = !submitting,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_submit_button")
                    ) {
                        if (submitting) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SurfaceWhite)
                        } else {
                            Text("Submit Eligibility Application")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = SurfaceWhite,
    unfocusedTextColor = SurfaceWhite,
    focusedBorderColor = GoldAccent,
    unfocusedBorderColor = SurfaceWhite.copy(alpha = 0.2f),
    focusedLabelColor = GoldAccent,
    unfocusedLabelColor = SurfaceWhite.copy(alpha = 0.65f),
    focusedPlaceholderColor = SurfaceWhite.copy(alpha = 0.4f),
    unfocusedPlaceholderColor = SurfaceWhite.copy(alpha = 0.35f),
    cursorColor = GoldAccent
)
