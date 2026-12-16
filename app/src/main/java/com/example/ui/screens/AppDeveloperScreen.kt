package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.AppLocale
import com.example.ui.MainViewModel
import com.example.ui.components.DarkHeroHeader
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.BadgeTone
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AppDeveloperScreen(
    viewModel: MainViewModel,
    locale: AppLocale
) {
    val isBn = locale == AppLocale.BN
    val scope = rememberCoroutineScope()

    var files by remember {
        mutableStateOf(
            linkedMapOf(
                "src/index.html" to """
                    <div class="card">
                      <span class="pill">UnReal Systems Sandbox</span>
                      <h1>Agency Client Landing Block</h1>
                      <p>Edit HTML, CSS, or JavaScript on the Editor tab and preview live.</p>
                      <button id="ctaBtn">Book Audit</button>
                      <div id="status"></div>
                    </div>
                """.trimIndent(),
                "src/styles.css" to """
                    body {
                      font-family: system-ui, sans-serif;
                      background: #f5f3ff;
                      margin: 0;
                      padding: 20px;
                    }
                    .card {
                      background: #0d0d1a;
                      color: #ffffff;
                      padding: 22px;
                      border-radius: 18px;
                    }
                    .pill {
                      background: rgba(0, 200, 117, 0.2);
                      color: #00c875;
                      padding: 4px 10px;
                      border-radius: 999px;
                      font-size: 12px;
                      font-weight: 700;
                    }
                    button {
                      background: #7c3aed;
                      color: #ffffff;
                      border: none;
                      padding: 12px 18px;
                      border-radius: 10px;
                      font-weight: 700;
                      margin-top: 8px;
                    }
                    #status { margin-top: 10px; color: #d8b86a; font-size: 14px; }
                """.trimIndent(),
                "src/app.js" to """
                    const btn = document.getElementById("ctaBtn");
                    const status = document.getElementById("status");
                    if (btn) {
                      btn.addEventListener("click", () => {
                        status.textContent = "Audit callback queued for WhatsApp follow-up.";
                      });
                    }
                """.trimIndent(),
                "package.json" to """
                    {
                      "name": "unreal-client-widget",
                      "version": "1.0.0",
                      "entry": "src/index.html"
                    }
                """.trimIndent()
            )
        )
    }

    var activeFile by remember { mutableStateOf("src/index.html") }
    var activeMode by remember { mutableStateOf(0) } // 0 = Editor, 1 = Live Preview, 2 = AI Coder
    var aiPrompt by remember { mutableStateOf("") }
    var aiReply by remember { mutableStateOf<String?>(null) }
    var aiLoading by remember { mutableStateOf(false) }

    val combinedHtml = remember(files) {
        val html = files["src/index.html"].orEmpty()
        val css = files["src/styles.css"].orEmpty()
        val js = files["src/app.js"].orEmpty()
        """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <style>$css</style>
        </head>
        <body>
          $html
          <script>$js</script>
        </body>
        </html>
        """.trimIndent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VioletSoftBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DarkHeroHeader(
            eyebrow = "APP DEVELOPER IDE",
            title = if (isBn) "অ্যাপ ডেভেলপার স্যান্ডবক্স" else "Web & Funnel Sandbox",
            subtitle = if (isBn) "ফাইল এডিট করুন, WebView-তে প্রিভিউ দেখুন এবং AI দিয়ে কোড আপডেট করুন।" else "Edit HTML/CSS/JS files, inspect live WebView output, and generate snippets with UnReal AI."
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(
                if (isBn) "এডিটর" else "Editor",
                if (isBn) "প্রিভিউ" else "Live Preview",
                if (isBn) "AI কোডার" else "AI Coder"
            ).forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = activeMode == idx,
                    onClick = { activeMode = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, 3),
                    modifier = Modifier.testTag("app_dev_mode_$idx")
                ) {
                    Text(label, maxLines = 1)
                }
            }
        }

        when (activeMode) {
            0 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    files.keys.forEach { fileName ->
                        FilterChip(
                            selected = activeFile == fileName,
                            onClick = { activeFile = fileName },
                            label = { Text(fileName, fontFamily = FontFamily.Monospace) }
                        )
                    }
                }

                SectionCard(containerColor = ObsidianBase, borderColor = ObsidianSidebar) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Code, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                            Text(activeFile, color = SurfaceWhite, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(
                            onClick = { activeMode = 1 },
                            modifier = Modifier.testTag("app_dev_run_preview")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = EmeraldAccent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "প্রিভিউ" else "Run", color = EmeraldAccent)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = files[activeFile].orEmpty(),
                        onValueChange = { updated ->
                            files = LinkedHashMap(files).apply { put(activeFile, updated) }
                        },
                        textStyle = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            color = SurfaceWhite
                        ),
                        minLines = 12,
                        modifier = Modifier.fillMaxWidth().testTag("app_dev_code_editor"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SurfaceWhite,
                            unfocusedTextColor = SurfaceWhite,
                            focusedBorderColor = VioletPrimary,
                            unfocusedBorderColor = SurfaceWhite.copy(alpha = 0.18f),
                            cursorColor = EmeraldAccent
                        )
                    )
                }
            }

            1 -> {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (isBn) "লাইভ WebView প্রিভিউ" else "Live WebView Output", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        StatusBadge(text = "SANDBOX", tone = BadgeTone.Accent, showDot = true)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                webViewClient = WebViewClient()
                                loadDataWithBaseURL(null, combinedHtml, "text/html", "UTF-8", null)
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(null, combinedHtml, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .testTag("app_dev_webview")
                    )
                }
            }

            else -> {
                SectionCard {
                    Text(
                        text = if (isBn) "UnReal AI কোড সহকারী" else "UnReal AI Code Assistant",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBn) "HTML/CSS/JS কোড তৈরি করে সরাসরি ফাইলে প্রয়োগ করুন।" else "Describe UI changes for $activeFile. Generated code blocks can be applied with one tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = aiPrompt,
                        onValueChange = { aiPrompt = it },
                        label = { Text(if (isBn) "কী তৈরি করতে চান?" else "Describe change for $activeFile") },
                        placeholder = { Text("Add a WhatsApp floating order button and pricing badge") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("app_dev_ai_prompt")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (aiPrompt.isBlank()) return@Button
                            aiLoading = true
                            scope.launch {
                                val sys = "You are a frontend assistant. Output concise code inside a fenced block (```html, ```css, or ```js) for file $activeFile."
                                aiReply = viewModel.sendFreeAskAi(emptyList(), aiPrompt, sys)
                                aiLoading = false
                            }
                        },
                        enabled = !aiLoading && aiPrompt.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("app_dev_ai_generate")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (aiLoading) "Generating..." else if (isBn) "কোড তৈরি করুন" else "Generate Code")
                    }

                    if (aiReply != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianBase,
                            border = BorderStroke(1.dp, ObsidianSidebar)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = aiReply!!,
                                    color = SurfaceWhite,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                val extracted = extractCodeBlock(aiReply!!)
                                if (extracted != null) {
                                    Button(
                                        onClick = {
                                            files = LinkedHashMap(files).apply { put(activeFile, extracted) }
                                            activeMode = 1
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("app_dev_apply_code")
                                    ) {
                                        Text(if (isBn) "$activeFile-এ প্রয়োগ ও প্রিভিউ করুন" else "Apply to $activeFile & Preview")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun extractCodeBlock(markdown: String): String? {
    val regex = Regex("```(?:html|css|js|javascript|json)?\\s*([\\s\\S]*?)```")
    return regex.find(markdown)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
}
